# **Architectural Research Report: Resolving the Topology Component of SignalSignature in Observational Bounded Contexts**

## **1\. Affirmation of the Baseline Model: Sound Concepts and Strong Assumptions**

The foundational work establishing the definitions of the ObservedEpisode and the SignalSignature provides a highly rigorous, structurally sound baseline for the evolution of distributed system observability. In modern microservice architectures, failures propagate across ephemeral infrastructure where container instances, network paths, and runtime variables are in constant flux, creating an overwhelming volume of interconnected telemetry data. Addressing this complexity requires a disciplined architectural boundary. A critical evaluation of the existing model reveals several exceptionally strong assumptions that must be explicitly preserved to ensure the architecture does not regress into the failure modes characteristic of legacy application performance monitoring (APM) and traditional centralized logging systems.

### **1.1 The Necessity of Excluding Runtime Cardinality**

The decision to explicitly exclude runtime-instantiated identifiers from the SignalSignature is mathematically and architecturally essential. In distributed systems, a single logical event—such as a specific failure in a payment processing pipeline—will execute across dynamically allocated infrastructure, generating highly unique telemetry for every occurrence. Identifiers such as traceId, spanId, resourceId, pod IP addresses, and user session tokens are critical for operational debugging but represent absolute cardinality noise when attempting to fingerprint the logical nature of an error.

If the topological fingerprint includes physical-layer routing or dynamic runtime identifiers, the signature space will experience a catastrophic cardinality explosion. By strictly separating logical topology—which describes how data flows and how services interact structurally—from physical topology—which describes the specific hardware, nodes, and cables involved—the proposed model guarantees the stable equivalence of repeated logical failures across distributed environments. This separation aligns with established network engineering principles, wherein the physical layer is abstracted to allow higher-level reasoning about the network's logical flow. Fingerprinting the logical identity rather than the physical manifestation ensures that when an ephemeral pod is destroyed and recreated, the logical failure it participates in continues to map to the exact same canonical signature.

### **1.2 The Principle of Strict Observational Constraint**

The mandate that the SignalSignature must remain strictly observational, avoiding evaluative or causal inference at the materialization stage, is another profound strength of the current model. Root cause analysis and deterministic fault localization are inherently probabilistic endeavors in complex systems. They often require historical training data, active system probing, anomaly correlation graphs, and global state knowledge that simply do not exist within a localized telemetry stream.

By restricting the ObservedEpisode to a "materialized observed fact," the architecture correctly limits the responsibilities of the telemetry consumer. It delegates causal inference, blast radius computation, and root cause identification to downstream analytical engines, causal AI platforms, or dedicated incident correlation systems. This enforces a clean and necessary separation of concerns: the SignalSignature establishes *structural identity* (what happened and where it was seen in the local slice), while downstream systems establish *causality* (why it happened and where it originated globally). Attempting to embed causal logic into the initial telemetry fingerprint would inextricably couple the data ingestion pipeline to the analytics engine, violating core principles of decoupled domain-driven design.

### **1.3 The Imperative of Structural Comparability Over Opaque Hashing**

The requirement that the topology component must remain structurally comparable and not collapse prematurely into a purely opaque hash is paramount to the success of the system. Cryptographic hashes, such as SHA-256 or MD5, provide perfect collision resistance for identical inputs; however, they exhibit absolute brittleness. A single altered bit, an inverted array order, or a missing metadata tag in the topological slice will completely destroy the match, resulting in two entirely distinct hashes.

In the realm of distributed tracing, partial observation, dropped spans, asynchronous queue delays, and telemetry sampling mean that identical logical failures rarely produce identical trace graphs in the physical telemetry stream. Structural comparability allows for partial subgraph isomorphism, similarity-based clustering, and distance metrics—capabilities that are fundamentally impossible with opaque cryptographic hashing. The network security domain's use of "Community ID" flow hashing provides a useful precedent for deterministic, protocol-aware signature generation, but the SignalSignature must elevate this concept significantly. While Community ID handles bidirectional network flows, the observability pipeline must accommodate complex, multi-hop directed acyclic graphs (DAGs). The preservation of structural context within the signature is the only mechanism that will allow downstream systems to recognize that two episodes sharing ninety percent of their topological structure are likely symptoms of the same underlying condition.

## **2\. Deconstruction of Unstable Assumptions and Current Tensions**

While the baseline boundary definitions and exclusions are highly robust, the current theoretical approaches for representing the topology component within the SignalSignature exhibit specific vulnerabilities. The proposing team has identified three competing directions for this representation. Each of these directions carries inherent architectural risks, semantic limitations, or conceptual drifts that must be rigorously deconstructed and addressed to achieve a stable convergence.

### **2.1 The Insufficiency of "Focus \+ Immediate Relation"**

The current local baseline, which proposes restricting the topology component to the TopologyFocus and its immediate relation, is highly computable and locally robust but ultimately semantically impoverished. This approach essentially relies on a 1-hop neighborhood logic to define the structural identity of the failure.

The core problem with this approach is its inability to distinguish contextual impact in deep, highly reused microservice call graphs. In modern architectures, foundational infrastructure components—such as centralized authentication services, shared database proxies, or message brokers—act as the immediate relation for dozens or hundreds of distinct upstream failure paths. If a shared authorization service degrades, a fingerprint relying solely on the combination of a focal entity and its immediate relation will collapse vastly different business impacts into a single logical signature. For example, a failure in a user checkout flow and a failure in a backend administrative reporting batch job would both yield the identical signature if they both terminate at the same failing authentication service.

This failure mode renders the canonical fingerprint insufficiently precise for downstream correlation. It forces incident response systems to re-query the raw telemetry data and rebuild the execution path to distinguish the actual business impact, entirely defeating the purpose of emitting a pre-materialized canonical fingerprint. While this 1-hop logic serves as an acceptable temporary approximation during early development, it must be discarded as the final standard for the topology component due to its profound lack of expressiveness.

### **2.2 The Semantic Ambiguity of "Source \+ Target \+ Focal Entity"**

The "source \+ target \+ focal entity" approach attempts to rectify the semantic weakness of the 1-hop baseline by explicitly defining the directionality of the interaction within the topology. However, as noted in the preliminary research, this mechanism introduces a severe semantic ambiguity regarding relation direction, propagation direction, and the emergence of the failure itself.

In standard distributed tracing models, such as the OpenTelemetry specification, spans define a caller (the source) and a callee (the target). This represents the execution flow of the system. However, when a cascading failure occurs, the fault generally propagates in the reverse direction of the initial call graph. The callee experiences a failure condition, which bubbles up as an error back to the caller. This creates an immediate conceptual tension: should the SignalSignature encode the direction of the intended network request, or the direction of the error propagation?

Furthermore, in asynchronous event-driven architectures involving message queues or decoupled brokers, the "source" of a message (the publishing service) may not be the "source" of the failure (the consuming service's inability to process the payload). Encoding "source" and "target" natively into the signature without strict, universally applied topological rules for these asynchronous boundaries will result in identical logical failures receiving wildly different fingerprints, depending entirely on which node the telemetry agent happened to instrument first. The mixing of execution semantics with failure semantics makes this direction too brittle for a universal canonical standard.

### **2.3 The Interpretive Risk of "Epicenter \+ Surface" Conceptual Drift**

The "epicenter and surface" direction is identified by the proposing team as the most promising conceptual model for the overall problem shape. It offers a powerful spatial metaphor for understanding how failures exist within a distributed system. However, there is a heavily recognized risk of this paradigm drifting into causal inference if it is adopted prematurely or defined loosely.

This conceptual tension requires a deep analysis of the metaphor's origin in seismology. In earthquake mechanics, the *hypocenter* (or focus) is the exact subterranean point of physical rock rupture—the absolute root cause of the seismic event. The *epicenter* is the point on the Earth's surface directly above the hypocenter, where the effects of the rupture first become observable to surface instrumentation. Seismic waves and resulting damage then propagate outward from the epicenter across the surface.

When mapped to software observability, the "hypocenter" represents the true root cause of a system failure—such as an exhausted thread pool, a memory leak, or a corrupted database index. Critically, this hypocenter is frequently unobservable from the network or trace layer; it is an internal state failure. The "epicenter," therefore, represents the precise location where this internal failure first breaches the observable domain, emitting an anomalous telemetry signal (e.g., an HTTP 500 status code or a severe latency spike). The "surface" in this metaphor represents the furthest extent of the observable blast radius, typically the edge of the system where the error becomes visible to the end-user or the upstream calling client.

The failure mode of this direction arises if the observability pipeline attempts to algorithmically determine the "true" epicenter by exhaustively traversing the trace graph to find the earliest timestamp or the deepest possible node. Doing so transitions the system from passive observation to active diagnosis. Distributed clocks suffer from inherent skew, network jitter alters arrival times, and asynchronous boundaries routinely break trace continuity. Attempting to pinpoint an absolute, globally valid epicenter within a degraded, partial trace graph will inevitably lead to highly unstable signature generation. To utilize this spatial metaphor successfully, the definitions of epicenter and surface must be strictly constrained to the boundaries of the observed data slice, explicitly abandoning any claim to global causality.

## **3\. Defining the Fundamental Representation of the Topology Component**

To resolve the open architectural questions and move the model forward, it is necessary to explicitly and rigorously define what the topology component of the SignalSignature must represent. The shared goal is to reach the strongest possible architecture that balances stable equivalence across repeated logical failures, tolerance to degraded observation, and bounded local computability.

The topology component must fundamentally represent **the localized structural subgraph of the materialized episode, canonically ordered, and strictly bounded by the observable ingress and egress points of the anomalous signal.**

It should definitively encode a combination of local relation structure and the observable boundary. It must explicitly *not* encode theoretical failure emergence, root cause localization, or execution intent.

### **3.1 Bounding the Slice: Observational Ingress and Egress**

To utilize the promising concepts of "epicenter" and "surface" while keeping them strictly observational rather than causal, they must be redefined as topological boundary conditions relative *only* to the specific Bounded Context of the ObservedEpisode materialization window. They must make no claims about the global state of the distributed system.

* **The Observational Epicenter (Ingress Boundary):** This is defined purely as the most deeply nested topological node *within the captured trace slice* that exhibits a defined signal deviation (such as an error status, an unhandled exception, or a predefined latency threshold breach). This definition makes no assertions regarding whether this node is the actual root cause of the incident. It simply provides an observational fact: according to the localized telemetry data available within this specific materialization window, this is the deepest point at which the anomaly entered the visible topology.  
* **The Observational Surface (Egress Boundary):** This is defined as the highest topological node (the node closest to the system boundary, user interface, or external API gateway) *within the captured trace slice* that exhibits the propagated deviation. This defines the maximum observed blast radius of the specific episode, representing where the failure exited the observed subsystem.

By constraining these definitions exclusively to the observedTopologySlice, the architecture completely avoids the trap of global causal inference. The signature remains purely descriptive, recording the geometric boundaries of the failure as it was witnessed, regardless of whether the trace was complete or fragmented.

### **3.2 Prioritizing Logical Identity over Physical Implementation**

For the topology component to achieve stable equivalence across repeated occurrences of the same failure, the entities within the topology must be abstracted from their physical manifestations. Network topology is an application of graph theory wherein communicating devices are modeled as nodes and connections as edges. Physical topology concerns the actual layout of hardware, virtual machines, container orchestration pods, and network cables. Logical topology illustrates how data flows within the network at a higher, functional level.

Distributed systems orchestrated by platforms like Kubernetes frequently destroy and recreate physical nodes. A single logical microservice (e.g., Inventory\_Validation\_Service) may be backed by fifty distinct physical pods over the course of a day. If the topology signature incorporates the physical IP addresses or pod identifiers, it will generate fifty distinct signatures for the exact same logical failure. Therefore, the topology component must exclusively utilize canonical logical service names, logical endpoint definitions, and abstract component roles. The physical reality of the execution environment must be entirely discarded during the generation of the SignalSignature.

### **3.3 The Requirement for Graph Canonicalization**

A distributed trace is fundamentally a directed acyclic graph (DAG) where nodes represent logical services and edges represent the causal execution links between them. To ensure that the topology component satisfies the requirement for structural comparability, this execution graph must be canonicalized.

Graph canonicalization, or canonical labeling, is the algorithmic process of generating a unique representation for a graph such that any isomorphic graph (a graph with the exact same topological structure and identical node labels) yields the identical representation. If the SignalSignature is generated merely by serializing the topology nodes in the arbitrary order they were received from the telemetry stream, the resulting signature will be useless. Network latency, packet loss, and telemetry agent jitter will result in different string representations for identical topologies, breaking the fingerprinting mechanism. A canonical labeling or structural hashing algorithm must be applied to ensure that the logical identity of the topology is perfectly deterministic, completely immune to physical ingestion order or parsing variances.

## **4\. Candidate Topology-Shape Approaches**

The research indicates four distinct architectural shapes for the SignalSignature topology component. Each candidate builds upon the current model's assumptions, attempting to resolve the tensions between local computability, semantic expressiveness, and stability under the inevitable reality of partial observability.

### **Candidate A: The Lexicographically Canonicalized Path**

**Description:**

This approach represents the topology as a linear execution path from the Observational Epicenter to the Observational Surface. It attempts to isolate the critical failure path from the broader, noisier trace graph. To handle concurrency, parallel execution, and branching within the trace, the isolated path is reduced to a set of canonicalized edge transitions, discarding un-involved branches.

**Mechanism:**

1. Identify the Observational Epicenter and the Observational Surface within the materialized trace slice.  
2. Extract the shortest logical path between these two boundary nodes using a standard pathfinding algorithm.  
3. Format each transition along this path as a canonical string vector: \-\>.  
4. Lexicographically sort the resulting list of transition vectors to eliminate any time-based or ingestion-based ordering biases, producing a flat, deterministic path signature.

**Evaluation:**

* *Stability:* High for simple, synchronous microservice chains where execution paths are strictly linear.  
* *Degraded Observation:* Extremely poor. This is a path-based fault signature. If a single intermediary span is dropped by the telemetry collector due to sampling limits or network failure, the contiguous path breaks. The algorithm will either fail to connect the Epicenter to the Surface, or it will generate a completely divergent signature, treating it as a novel failure path.  
* *Computability:* Highly efficient. Sorting algorithms operate in ![][image1] time, making this perfectly suitable for bounded local computability inside the Observational Bounded Context.  
* *Partial Comparison:* Weak. Two paths that share eighty percent of their nodes but differ slightly due to a dropped span cannot be easily correlated without downstream systems applying complex string-distance algorithms (e.g., Levenshtein distance). This violates the requirement that the fingerprint itself should natively support structural comparability.  
* *Classification:* Incremental Refinement of the current model.

### **Candidate B: The Exact Canonical Labeling Subgraph**

**Description:**

This approach maps the entire observedTopologySlice into a small, unweighted, directed graph and applies an exact mathematical canonical labeling algorithm. Tools such as Nauty (No Automorphisms, Yes?) or Traces are designed to generate a universally unique string representation of a graph's complete structure, regardless of how the data is inputted.

**Mechanism:**

1. Construct a formal adjacency matrix using the logical identities of all nodes involved in the ObservedEpisode.  
2. Apply a symmetry-breaking canonical labeling algorithm to find the lexicographically smallest adjacency matrix in the graph's entire isomorphism class.  
3. The resulting minimal matrix string becomes the topology component of the SignalSignature.

**Evaluation:**

* *Stability:* Perfect for mathematically identical topologies. It guarantees the exact same signature for the exact same logical graph, fulfilling the strictest definition of canonicalization.  
* *Degraded Observation:* Catastrophic failure. Canonical labeling algorithms are designed to solve the exact graph isomorphism problem. They demand perfection. The loss of a single edge or node—a routine occurrence in distributed telemetry due to UDP packet loss or agent rate-limiting—results in a completely different canonical label.  
* *Computability:* The general graph isomorphism problem is computationally NP-hard. However, for the small, sparse graphs typically found in localized observability slices (usually fewer than 50 nodes), highly optimized algorithms like Nauty compute the canonical label in near constant time.  
* *Partial Comparison:* Zero. Exact canonical labels are fundamentally rigid. They cannot be partially matched or compared for similarity. If two graphs differ by one edge, their canonical labels are entirely distinct, acting much like an opaque cryptographic hash. This fails the primary research requirements.  
* *Classification:* Structural Replacement.

### **Candidate C: The Boundary Vector Projection**

**Description:**

This approach abandons the attempt to fingerprint the entire internal routing topology of the episode. Recognizing that intermediate trace spans are highly volatile, this candidate defines the topology strictly by its entry and exit points within the Observational Bounded Context, creating a lightweight, heavily abstracted boundary vector.

**Mechanism:**

1. Identify the Observational Epicenter (![][image2]) and Observational Surface (![][image3]) strictly by their topological boundaries within the slice, as defined in Section 3.1.  
2. Extract the canonical logical identity of ![][image2] and ![][image3].  
3. The topology component is represented simply as a structured, unvarying tuple: \`\`.

**Evaluation:**

* *Stability:* Very high, assuming the outer boundaries of the Bounded Context are stable and well-instrumented.  
* *Degraded Observation:* Moderate. As long as the extreme ends of the trace slice are successfully ingested, the internal loss of spans does not affect the signature at all. However, if the telemetry for the true surface span is dropped, a lower-level node will be artificially designated as the surface, shifting the boundary and altering the signature.  
* *Computability:* Exceptionally fast. Requires only an ![][image4] scan of the trace to identify the boundary markers, making it the most locally computable option available.  
* *Partial Comparison:* High, but abstract. Downstream systems can easily query all episodes emerging from Epicenter ![][image2] regardless of the Surface, or all impacts to Surface ![][image3] regardless of the Epicenter.  
* *Semantic Expressiveness:* May be too weak. It ignores the internal routing path entirely. In complex architectures, distinct failure modes may share the same start and end points but take entirely different routes through the system. This approach would dangerously collapse these distinct problems into the same fingerprint.  
* *Classification:* Conceptual Reframing.

### **Candidate D: The Weisfeiler-Lehman (WL) Subtree Kernel**

**Description:**

This approach leverages the mathematical power of graph kernels—specifically the Weisfeiler-Lehman (WL) subtree kernel—to generate a signature that deeply captures the structural identity of the topology while natively supporting inexact, partial comparability. Instead of seeking rigid, exact isomorphism like Nauty, the WL kernel algorithm iteratively aggregates the neighborhood structure of each node into a multiset of structural labels. This provides a detailed topological fingerprint that degrades gracefully when telemetry is lost.

**Mechanism:**

1. Initialize each node in the observedTopologySlice with an initial label representing its canonical logical service identity.  
2. For ![][image5] iterations (where ![][image5] represents the neighborhood traversal depth, practically limited to ![][image6] or ![][image7] for localized observability context), update each node's label by hashing its current label concatenated with a lexicographically sorted multiset of the labels of all its immediate neighbors.  
3. The SignalSignature topology component becomes the histogram (or a canonically sorted array) of all the node labels generated during these iterations.

**Evaluation:**

* *Stability:* Extremely high. The WL test deterministically produces the exact same set of labels for graphs with identical neighborhood structures, fulfilling the need for a canonical fingerprint.  
* *Degraded Observation:* Highly resilient. This is the defining advantage of a neighborhood-based kernel over a path-based or exact-isomorphism approach. If a node is missing from the telemetry, only the WL subtrees that directly intersect that specific missing node are altered. The vast majority of the label histogram remains mathematically identical, allowing the signature to gracefully degrade rather than shatter.  
* *Computability:* The algorithm operates in linear time complexity ![][image8], where ![][image2] is the number of edges in the graph. This makes it exceptionally fast and highly suitable for localized real-time stream processing within strict materialization windows.  
* *Partial Comparison:* Excellent. Two distinct episodes can be structurally compared downstream simply by computing the Jaccard intersection of their WL label sets. A 90% overlap in WL labels mathematically guarantees a highly similar structural topology, allowing downstream AIOps systems to cluster related incidents seamlessly.  
* *Classification:* Conceptual Reframing and Structural Replacement.

### ---

**Comparative Matrix of Candidate Architectures**

The following table synthesizes the architectural tradeoffs of each candidate against the primary research constraints outlined by the proposing team.

| Characteristic | Candidate A (Lexicographical Path) | Candidate B (Nauty Canonical Label) | Candidate C (Boundary Vector) | Candidate D (WL Subtree Kernel) |
| :---- | :---- | :---- | :---- | :---- |
| **Primary Mechanism** | String sorting of execution path | Exact structural isomorphism | Bipartite entry/exit projection | Neighborhood label aggregation |
| **Resilience to Trace Degradation** | Poor (Path breakage) | Very Poor (Isomorphism failure) | Moderate (Boundary reliance) | **Excellent** (Localized label degradation) |
| **Support for Partial Comparison** | Weak | None | High (but lacks depth) | **Excellent** (Jaccard similarity) |
| **Semantic Expressiveness** | Moderate | High | Low | **High** |
| **Local Computability (Time)** | **![][image1]** | **![][image9]** (NP-hard, but fast for small ![][image10]) | ![][image4] | ![][image8] |
| **Risk of Causal Drift** | High (Implies directional flow) | Low (Strictly structural) | Moderate | **Low** (Strictly structural) |

## **5\. Recommended Direction: The Hybrid Structural Kernel**

Based on an exhaustive analysis of the explicit requirements—balancing stable equivalence, high tolerance to degraded observation, bounded local computability, and deep usefulness for downstream correlation—the strongest architecture is a **Hybrid Structural Replacement: The Weisfeiler-Lehman Subtree Kernel bounded by the Observational Epicenter and Surface.**

The proposing team must abandon the "focus \+ immediate relation" paradigm entirely, as it is fundamentally too fragile and semantically weak to support a modern AIOps correlation engine. The architecture should likewise reject the strict "path motif" (Candidate A) and exact canonical labeling (Candidate B), as both definitively fail the critical requirement to behave gracefully under conditions of degraded or partial observation.

The topology component of the SignalSignature must be generated by calculating a 1-hop Weisfeiler-Lehman label multiset across the nodes localized between the rigorously defined Observational Epicenter and the Observational Surface.

### **5.1 Operationalizing the WL Kernel within Bounded Contexts**

Implementing the WL Kernel within the TelemetryStreamConsumer satisfies the core constraints of the Bounded Context. The WL algorithm operates purely on the structural properties of the graph exactly as it is presented in the materialization window. It does not attempt to traverse external boundaries, probe missing systems, or infer global causality, thereby perfectly satisfying the requirement to separate observation from diagnostic evaluation.

By seeding the WL initialization exclusively with the logical identities of the resources (e.g., Service: PaymentGateway) and explicitly stripping physical identities (e.g., Pod: 10.0.4.5 or Container: a8f99b), the algorithm inherently limits cardinality. Scaling events, infrastructure shifts, or Kubernetes pod evictions will not mutate the generated signature. The output of this process is a canonically sorted array of structural subtree labels, ensuring that the fingerprint prevents hash collapse and remains structurally comparable for downstream systems.

### **5.2 Behavior Under Degraded Observation**

Real-world telemetry is inherently lossy. Network partitions, agent resource constraints, and aggressive telemetry sampling ensure that the ObservedEpisode will rarely contain the "perfect" trace graph. The WL Kernel uniquely excels in this environment. Because a 1-hop WL test characterizes nodes strictly by their immediate neighborhood structure, the loss of a distant node only impacts the localized labels in that specific sector of the graph.

If a 50-node topology drops 2 nodes, the exact canonical label (Candidate B) would change entirely. The path-based approach (Candidate A) might split into two uncorrelatable fragments. However, the WL Kernel will still output an array where 48 of the structural labels are mathematically identical to the baseline perfect trace. This allows the system to degrade with unparalleled grace.

### **5.3 Supporting Partial Comparison Downstream**

The goal of the SignalSignature is not merely uniqueness, but utility for downstream incident correlation. Advanced AIOps platforms utilize vertex entropy, graph kernels, and causal AI to cluster alerts and determine blast radius. By outputting a multiset of WL labels alongside the boundary identifiers, the SignalSignature empowers these downstream engines to perform highly efficient partial comparisons.

Downstream systems can simply calculate the intersection over union (Jaccard similarity) of two distinct SignalSignatures. If Signature A and Signature B share 85% of their WL labels, the downstream correlation engine can algorithmically deduce that they represent the same logical failure mode manifesting with slight topological variations, and automatically cluster them into a single aggregate anomaly or problem ticket.

### **5.4 Implementation Structure of the Topology Component**

To maximize interoperability and clarity, the recommended SignalSignature topology object should be serialized using a structured, easily parsed format. The actual hashes utilized in the multiset should be deterministic, non-cryptographic hashes (such as MurmurHash3 or CityHash) to ensure bounded local computability without the overhead of cryptographic security, which is unnecessary in this context.

JSON

{  
  "topologySignature": {  
    "epicenterIdentity": "Logical\_ID\_of\_Ingress\_Node",  
    "surfaceIdentity": "Logical\_ID\_of\_Egress\_Node",  
    "wlSubtreeMultiset":  
  }  
}

## **6\. Tradeoffs and Failure Modes of the Recommended Architecture**

Adopting the Weisfeiler-Lehman Subtree Kernel combined with an Epicenter-Surface boundary represents a massive leap in capability over the current baseline. However, it introduces specific architectural tradeoffs and failure modes that the proposing team must explicitly accept and document.

### **6.1 The "Isomorphism Sibling" Collapse**

Because the 1-hop WL test characterizes nodes by aggregating their immediate neighborhood structure, it suffers from a known mathematical blind spot regarding highly symmetrical regular graphs. It cannot always distinguish between parallel branches that are structurally identical.

For example, if a microservice architecture contains a perfectly symmetrical parallel fan-out—such as a load balancer broadcasting identically to three identical logical validation services, which all independently return identical logical errors—the WL kernel will assign all three branches identical signature tokens. While this correctly identifies the structural equivalence of the work being performed, it collapses the specific parallel paths into a single unified representation in the multiset. The proposing team must accept this slight loss of fine-grained parallel visibility in exchange for the overwhelming benefit of resilience against trace degradation.

### **6.2 Boundary Shifting under Severe Telemetry Degradation**

While the WL multiset degrades gracefully within the graph's interior, the epicenterIdentity and surfaceIdentity act as discrete single points of failure at the graph's extremes. If the actual egress node's telemetry fails to reach the TelemetryStreamConsumer before the materialization window closes, a lower-level internal node will be falsely recorded as the surfaceIdentity.

*The Tradeoff:* Under severe degradation at the edge of the trace, the signature's recorded surface boundary will artificially shift inward. Downstream incident correlation engines must be programmed to anticipate this. They should be configured to weigh the wlSubtreeMultiset similarity heavily, rather than relying on a strict equality check of the boundary identities, to prevent a single dropped edge span from fracturing the correlation of logically identical episodes.

### **6.3 Computability Edge Cases in Unbounded Retry Loops**

While the theoretical time complexity of ![][image8] is highly efficient, pathological system behaviors can threaten local computability. In scenarios involving "thundering herd" failures or unbounded retry loops within a microservice, a single logical trace can balloon to contain tens of thousands of redundant edges within a single episode.

To maintain strict bounded local computability inside the Observational Bounded Context, the materialization logic must enforce a defensive cutoff. The system must either truncate the graph analysis at a maximum node depth, deduplicate identical cyclical edges prior to label generation, or hard-cap the WL iteration at ![][image6]. Failing to implement these defensive processing limits will result in the TelemetryStreamConsumer becoming a bottleneck during severe cascading outages, paradoxically causing the observability system to fail precisely when it is most needed.

## **7\. Unresolved Areas and Future Stabilization**

To ensure immediate convergence, the teams should stabilize the topology representation on the WL/Boundary model detailed above. This provides a robust, mathematically sound baseline. However, to prevent premature ossification, the architecture must deliberately leave the following complex areas open for subsequent research phases and downstream implementation design.

### **7.1 Normalization of Transient Framework Proxies**

Modern cloud-native environments are heavily mediated by infrastructure meshes, such as Envoy proxies, API gateways, and sidecar containers. The presence of these transient framework nodes in the telemetry stream is often inconsistent, depending heavily on the sampling rate, the specific network routing path, and the instrumentation depth of the given cluster.

*Open Question:* How should the canonicalization layer handle these transient nodes? Subsequent research must determine if sidecars and proxies should be universally stripped from the observedTopologySlice prior to WL label generation to prevent signature fracturing, or if they should be conditionally included based on whether their specific logical role contributed to the anomaly (e.g., an Envoy proxy explicitly throwing a 503 error).

### **7.2 Temporal Proximity vs. Topological Proximity**

The current topology framework relies purely on the static structural graph observed during the materialization window. However, distributed traces inherently carry temporal latency data—the exact time span between a caller invoking a service and the callee responding.

*Open Question:* Should the topology signature be weighted or modified by the temporal distance between nodes? There is a significant semantic difference between an immediate, synchronous cascading failure and a slow, delayed timeout cascade that spans multiple minutes. Whether this temporal dimension belongs in the structural topology signature or should be relegated to a separate temporal fingerprint dimension remains an open architectural problem requiring further testing.

### **7.3 Boundary Definition in Decoupled Messaging Systems**

In synchronous HTTP/gRPC architectures, defining the boundaries of a trace is relatively straightforward. However, in heavily asynchronous, decoupled environments leveraging message brokers like Apache Kafka, RabbitMQ, or AWS EventBridge, the definition of an "Observational Surface" becomes highly complex. The trace context may be deferred for hours, processed by batch consumers, or broken into entirely separate asynchronous episodes.

*Open Question:* Establishing the exact rules for when a message queue acts as an absolute surface boundary (terminating the current topology slice) versus acting as a simple topological intermediary (linking the publisher directly to the consumer in the WL graph) is required before the model can be fully stabilized for enterprise-wide deployment.

By adopting the Weisfeiler-Lehman structural kernel, rigorously bounded by strictly observational epicenter and surface definitions, the architecture successfully navigates the critical tension between brittle exact-path matching and semantically weak local relations. This evolution provides a highly resilient, computationally bounded, and richly correlatable canonical fingerprint capable of supporting next-generation automated observability and incident response.

[image1]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAGEAAAAZCAYAAAAhd0APAAAEiUlEQVR4Xu2Za6hmYxTHF7nfL6NGrjHlgxDGKLekfCCSSEyNeykRMxhk0qFp8omQS27lXuSSRLnNUOMyMy6DQUM6SXL74BKFxPqdtZ9znv0/z97vjvc9vfL+6t9591p7P3vv57LWevYxGzFiRP85yPWZazt1/I/ZwPWi6051DIIdXJ+7jlBHH7na9ZjrLXUMObNd36hxEDDaj6qxz1zhWun6Sx3/AS5x7abGXpzlesD1pcVLP+s6p3ZGHc45TI0Z+HMp6r+p7p5klpWvHzQXWP35xmreCDv6Djmbu+4SW5F9XWtcn6rD4iZPWjR+lfh2ci0SW4m3XZdbtHGA+GC+63k1Ctva9BecKZgYS13fWvkZdnH97NpEHRVcw/WN7OH6yvWDax/xJZjpNMSNcs51HSk2ZWfXd66NXK+67qm7J7jNdZkaha2s3AEzwQeug13XWzzDhnW3ne56Wmw59O9yNea8ZtHwqerI2MzKS43OY7m1scD1YPX7JNdvFgOfs861v9iUrW36/RMrXH+43nfdWHdNQPV2r+tD17jrRIs89o5F6O3FF9VfVv6vrjMyH9zhukhsOU9YvDf9WIQXIxS1QQVUGoQ35bjEfa4zq98pft4y5Z4YkPSSbTSthCtd57u2d+3uus4ir+UwQLdbdOKuFu3QkddUv3txd/abkvNdi3dJEMabogjcYHGf/dQBCy2cJL02lll5EHi5XjDbcijZaIfOAmYkOaEXOgh0AjNfnwmwPSPHxO38mBDZBe5DPsrh+leyY1ZCG4RtrjlFHUB5yRJtgyU0btHII5mdGF/qAEXDwxKL6xgMQsyP1m2Tp4OwV3X8S2ZLYP9ajg+RY8JwF8gFCtejw6vjYudmEIY5/zx1wOuuF9QoLLZogJi2Z93VaSUcJ8c7un6yaPNSi/q/CzoItJueS0mdlAaX3ykEbmzx3PpcTbBHUdKehVi/qcVkaoN8y/lni30CklW+rEp8b9HAmNiBvUQbPOCWanRutmjzE4uKows6CKliy20JbL9brFZ4yKJWH7coM4+t7F0oTdLUqX/a9PxTgpzF+SerAy62iI10VolUm5NctSwDYnIbx6ihYm+LF6Dto8TXhO4TtrEIRU2D8Fx2zIbrn0AopnRX6IuPLe7Dqu5F2iM19cdkiTpmMXPmWlQN466XJs8qQ2I/UI0WHXS8RRtULCUOtXIHluClT7A4P78foYWQwEYo3YfzNNFz3QqLHIj4CkB1VJpYwKZrnsU171m9EkpsYbGqunwbesNir9AKieN+10cWM4jKZU7tjDJ0JJk/50KbChNJp9XOmOJlNTTAB8K8vacyHxOHYzpjvdXLyURaMSpK81IU0PNurbsnGbNuX0nJW0STgcBMelyNQwbVDZtKPpeQV4DQdq1FB+unmEHAfVIlNRCoNNgEDSus6qad6irrtuH8t7C5GyjUyNTk7KqHFSo8ckD6wMb/PtZaxHzdiPUbdurkroHDhuxhNQ4RfCviGxHVHB8h+SpMLmv66tkvjrYoTmYEkiO5gQQ/IqBCXG31nfqIESNGDCN/A8mRGfEQ85JPAAAAAElFTkSuQmCC>

[image2]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA8AAAAbCAYAAACjkdXHAAAA4UlEQVR4XmNgGAUUgYlA/J9I7ADRggr4gXgdA0TBBqgYOxDLALE+EHtB5VSgchjgKgNEQRq6BBT8BWI2dEEQUGBAOA1kGwzoIbHvI7FRQDwDRONJJDFuIH4CxMxQPihssIJbDJiBA8JFyIqwAXkGiML3QMzEAPFXKlTMGEkdVgBz8lYkMUkgfsUAMQwGpJHYcLCAAaK5BknMGogXI/F5gZgTiQ8Hjxggmp3RJZBALroADIA0/gZiHnQJKACJgyzACkCaT6ALQgErEK8E4n3IgkYMmNGCC4MCjgOibRSMAiIAABfxPSiWmbbZAAAAAElFTkSuQmCC>

[image3]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA0AAAAZCAYAAADqrKTxAAAAyElEQVR4Xu2RMQtBYRSGDzL5BbKYLCZJWZXRZGchfoCZX2FQTGaLUga7okg2g8kPsCvxfM693XsP2ZWnnuW8573fvfcT+fOVBHbwjhdcYQ7X4SWfDJ5xiymTDbBtZi9G+MCKDaAo+tA3jqKlsg2gYAc+B9HSDEsms68boSfBib4nzIZ2PhLDPM4lKE4iGx5pO/AYipZ2NnA07cDDfZsrLWzgaNiBR1e0VLdBCze4xJrofcRFL3kc2oswxST2cY9XvGFV9Kf8+UGeLjslEszRL80AAAAASUVORK5CYII=>

[image4]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAZCAYAAAB3oa15AAAChUlEQVR4Xu2WS8hNURzFlzdfKM/4xMRASpHXTJ+UMjDxmpLnDCmFYuKViJEyUEJ5lGIgUoq8IiIppIQSEcWEwoC1+t/TOWfd/d0r93wT3V+twVlr733O2Wfv/9lAm/+L6dQraqQHLdCLuupmTzCcek3N86ACxlAb3KwazdI5NyvkJzXezUYsp05Qb6nf1GVqXalFGbWZ42YB5UU5n1HOX5RjfKSOmVfHZOoeYh2nOI0YfKf5o6jN5qU4RO1BPEyq/TDqBzXYAzIRcW/1TzKBekd9RbxIimmIQb6bv5LqMi/FY2o2tR0xSX3LMRai8YZ9T91wM0OBHm6ZBwX6IGbIl8BhapB5zjjEzPemRiDGWFVqARyktppXRHtM9x/ogdCAj9w0OpBew3ftOoW+0vHCtcZ4ipiUDH0hleLu2IvoN9WDjbWg0wNjB9Iv4EsqxSfEXsk4ixjnQe1aX+NkHidZgeiz1AOtu+duGv2pl4gBLhZ8zaC/UAr/urOQT4b+HWcQla8R2iNqv9aDO2i8eYR+JOr8i5pkmbxmHHADcU+NeYn6gvhhNWIRov1qD45S1900tAHVeb8H5I0bCRa4gXxGpfuWpdAyU9u6QrMesUYHeFBjCKLjKZQ3XcZDNwxVjVTl0DnnCWJsbdBmbEK0ne+BuIkId1P9qBnUNsT55lqhXQotL7V3tG9U9/V1VTlUQh1Nmuq77tmM24g/drcsRpQ6lbcr1C7Ur/cU2pBrzJuCfHlkOlJqkbPFjQR6wW9oXqn+CS2F825WzEzEJHR5UBWqRGPdrJB91DM3q2QJ9YEa7UFF3MLf7ZOW0GnzgpsVMBflv3iPodOlDlx1dboFhiI/brRpUzV/AIEVjaE4iZmMAAAAAElFTkSuQmCC>

[image5]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAAZCAYAAAA8CX6UAAAA1klEQVR4XmNgGAUDBuqA+D8WnIqk5jiaXAmSHAZYwwBRhA4sgXgPEDuhS2ADTED8jgHTIEYg3gTE4mjiOIEhA8SQv0hi3AwQV5IEihggBh2F8o2A+BAQ68FVEAE4gfg7A8SgQCDuBuKPUD4oIogGrgyI2DgLFeuD8h/DFBEDOhggmk4CsQhUTAkqhh74eMFpBoiGYjTxlVBxUMwRBKBohdmMHrAWUHFPNHGsYDYDRPEGdAko6GSAyDugicMByHaYS5Dxfqg8KxD/RJMDpTEhqPwoGAVUAwD3sTvoM8J4HQAAAABJRU5ErkJggg==>

[image6]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADUAAAAZCAYAAACRiGY9AAABR0lEQVR4Xu2WvUoDURCFRywELYRUooitYGGp7yCCpfiX3ipgI2gjxEKw0EqsLGz0BRQLKwWxEMU6VUjjE4iI6LnMHXY4hLggZK9wP/gI95yB3QnLJiKZTOYPLMEpDv8zTfgFl7nwbMLvLp66mT3qXlzXL+5Er/0WP3suZRzDWw7BOLyEu1xUxJXoUitcdOMZ7lC2AO/hHOVVUnqpmujgvMsG4AkcdlkKlF4qPJ9hcDCeJ+B1USdF6aU6ooNn8AI+xXOK2FKrXHhmpXirNWJWj+dpG0oIW2qNC8+W6FDLZUOwDc9dlgq21DoXnhvRoSPKt+EnnKS8amypDS6MEfguOhRe357RmB9Q/hvhTfohxSNdxp7fOmFL1bkwDkUHHrmI2EX3uaiQV9F7Cj83Y76YiQXreaCO+34T/tXw/QQX/VAmk8lkMinyA2adZJ1QP5r5AAAAAElFTkSuQmCC>

[image7]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADUAAAAZCAYAAACRiGY9AAABhUlEQVR4Xu2WvytGURjHHyRCKWUhZmVgUJTVpswWKaNJLIrFYBCKSTIYRJRNkqSXUjKIP8CEZDdIEt/Hc899n/PcV68M9151PvUZ7vc5977n3Ht+vESBQOAPtMIn+AAPYZdf/n/0kwxoCC7CD/jmtVCMw88Srqs2c6Z2q2ppUAGv4azKxkj60qyyBKvw1IagBe6R/8C0mSQZwL7JT2DBZB43cMZkg/AC9po8beapOEs0vK7OTBbTRHJDn8r4k6/BOpVlRTd8gdsm5zW2YbKYYZJBVUXXvMscFcu5ZICSH8LjkaTBJtwlWZT2U+cJXhbcvwNbcPBe7+brRJSNRtcdrlGOaIfP8BzWmlrMFMkA7lRWA+/hlsryAh8nvHk12ILmmGRQKyafhu+wzeRZUknS33qV8XnlwcVXkkHxPNU0RvmCycvBOymf9G5K/8aR7zvLw32pNtmOuaYlkode2UKE+1E+J7Kkh35+UfEL6SxRZDWXpmbrabJMyb44s/5jEAgEAoFAWb4ArL9uIiwvXH4AAAAASUVORK5CYII=>

[image8]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFcAAAAZCAYAAABEmrJwAAADd0lEQVR4Xu2YachNQRjH/8iWLaRsH+wSUogUikIICSl8UWTLGiGEUj5ISbYoIvlAsqSQJckaQkqI3veLNZGEkHj+73OOO+e5Z+5y3Nur995f/eue/8ycM+c5M8/MXKBMmTLACtEJa9Zwaom2WbMYVIiaW7MEeCuaZc1C0hZFfsB/zDLRV1FrW+CDgTosei36LTopmhqpEWWXqJ41HY5B7+NqcqRGenl1YPvg046wgdBE9EG00/HS6CO6L3psC4Q6ogvQG9sRyqDnEoyH0HqrbYEwRDTcmtVEBbSfi2xBwG2kD7Te0DbrjF9FR9Eb0XtRJ1MWMgZ6A47m2o5/SPTJufYRfvWBjsf7bBQdd7xcOWgNwypr5EBPpPrZ2fG7iRoGv68h+g6E78HYnTd+FTehNxxnCxzaIPVgdiKEI52jOhts9w66wpKW0KDO/lsjP3rA39+VoqvWzIEF0H7eM/4DUffgNz9qC6cs5LToszUJb3jDmoYuSAU3fKlmwfXesFIGWO+Ic31F1NW5TsIr0QDjLYSmoCQ7l6PQfm5wvK2iSufaB+uxbQSudjRb2QLDbmi9b0ilhcGBtyas5CHMSUNFt0SbguulbqWEjIKmqr6iF6IOkdL8YJ84vfl+daEpkt4Mt5KHuYgJ7mXRI2saOAr4UDbe7vgjA4+jJRMM4k/o7GCACdsxpbj5OykToCnHt17kCvtkD0JfEN1m+RbeKYgJLvPtOWsaNkMbfkR0hDNQ9Hk6y8QZaKcbOR7bUdMdLykToZt5dxFKAvtjF0LONBcOqDimISa4+5E9uPx6bLjY+L0Cn9PcR31o+/HGvwhty+3fv+CmhedInhYaQPsTzqw4uF0NF2TLfMQEdwl0G8YcEwdHKhvFnaHbQcvcVGEZAa3T2PijA58aZspyhfd+KeofXM8RPYX2K1/Gir5Dg+wj066I+/e04JLr0IK10AMD93HroR0/69SL4xQ03/m4C89DhT1IBThfuBWzsyEkyVaMM2iLNYX2SO0i2F8ffM9n1gyZBD0QPIHmSAY3lwWCOSouOGHQXB3IUP4L2XcsLjyeZ2K5NWKYh/R+ZFI/bZYGDxg/oDuqgsIPwMCUMoOgwQ/TU0HhtClleICwu4qCki0311T2iS5B16qicUc005olQCXi/2soKMy9PIHxD55SoSn8i1yZMmXKuPwB1EjiRX2vJ0AAAAAASUVORK5CYII=>

[image9]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADQAAAAZCAYAAAB+Sg0DAAACp0lEQVR4Xu2XS8hNURiGP/dLScklRC4DKQMRGZAiJYkiE0kpTISSEjFBKUqREQPkMnD9/5TI5Y8S5TKTiVDIdSADJQPet2+trPOe1badf+9/dJ56O2e/37fXWWvvb12OWZta2AH9ht5C/YO3DPoa/PfB63FmQK+g4RoowRzoM9SVeGuhlcl1ZA80SM2qGQa9hhZooCS9oUPmb2RS8I6bt6sw9xLUSwNVcgu6qGZJBofPieYD2heuL4TPHMxbo2YRfN2nzeuaN1+HNjZkNMKceWqWZGHyvQP6AI2Ejia+0gm9gPpoIGUq9Mh8HuQ4b97xveKPgLaL9z/cSL6zjJ5DJ80HVQT7eV/NyHjz1eSb+cByTDcf0A/x10HzxSvLEOiyeFugh+LlOAv9ggZqgNwz7+wqDSTw9f40z0s5Zq2vOlyed4k3FDoiXg4OnH1ZpAHCwDM1BU5e5umAyjzNE9Bj6A50G5psvpB8svw+k1uulcXmfdmsga0hMEYDAtf/3IC0BCNcXlnjaf6mcN038VplgnlbTW+TT4orRhHcwV+aN3At8VmGOsDIavMYyznCib4tue4OnH9s/4wGHpgPqohYr5yEUyRGL8cT83s2aKAiuOmyfW4vDbC+u9QUWOu8+aAGwBs1wFj7W55cQeuA85DtN+1XnFRfoAEaCMRXe87yG9lTNcyXft7DB1EXM81/I54sGoiTdz/Uzzx5p/n57G6Sl4PlyHxlqXk5cs5wgZht3ua7NKkbHDDv8zQNRFZAp8x3au7eHLnOlxyzoPVqBpabH2c+mp9C2IlRDRmtc9O83PmwKoXHlStq9gDfod1qVgVLa7SaNbLE/DerettNcGdnWf3rQFkV/K1xalbNYeiqmjXA0/1cNeuAxxn+ySs64FZBq38k27Spmj/WCIqc0plMWwAAAABJRU5ErkJggg==>

[image10]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAAZCAYAAAA8CX6UAAAA9ElEQVR4Xu2SMQtBURiGv6IMBmVhtRiUxIjJwGCTzR+QMmFQ5AdgNVooIwurTEryE0xSMpBdvMc5t3vPdzEpy33q6Z7zvud+3VOXyOFvtODDYkGvKWPpDMvaCcYMNkkeTLFOUIFDHnLc8AL9JAdN9PrFGJZ4yEnDlVobnx826xdHGGSZjbZSsCY5aGDWFINby/4tXniGLrUX19yTHNZR2Rzm1PojeThlWY3koBP0wKt6fqUHqyzzkXxZDMvChV6/ZwejPAR9koO6sME6GwF44KEiBO/wBhOs0xB33sAljLDOIAlHPLQSJ/tvX9dOmBR54ODwS57c/TLi4awD6AAAAABJRU5ErkJggg==>