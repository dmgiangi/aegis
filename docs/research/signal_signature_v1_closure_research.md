# **Collaborative Deep Research: SignalSignature V1 Closure**

The convergence of distributed systems observability requires mathematical rigor, architectural stability, and semantic consistency. The proposing team has established a highly defensible philosophical baseline within the current \`\` observational domain, successfully defining the epistemological boundaries of what an observed event represents. The objective of this joint research analysis is to evaluate this baseline, deconstruct fragile or underdefined assumptions, and synthesize a closure-ready V1 architecture for SignalSignature. The analysis systematically addresses the topology component, the role of log-derived information, candidate architectural shapes, and the mandatory validation requirements necessary to promote the concept toward a release-candidate status.

## **Preservation of the Baseline Core**

The proposing team has invested significant effort in decoupling the logical occurrence of an event from the ephemeral telemetry payloads that record it. Several core concepts within the current baseline are exceptionally strong, align with advanced distributed tracing and telemetry principles, and must be preserved as the immutable foundation of the V1 architecture.

The most critical achievement of the draft is the conclusion that SignalSignature must fingerprint the logical observed event rather than the category of the telemetry payload.1 In contemporary microservice architectures, an identical logical failure might manifest simultaneously as an OpenTelemetry span, an unhandled exception log in a Java Virtual Machine (JVM), or an event on a message broker. Binding the signature to the transport mechanism or payload category introduces immediate fragmentation, defeating the purpose of cross-modal observability. The draft accurately resolves this by defining the signature as the canonical logical fingerprint situated at the root of an ObservedEpisode.1

Equally sound is the explicit exclusion of runtime-instantiated identifiers. The draft mandates the removal of identifiers such as traceId, spanId, resourceId, and relationId, alongside infrastructure identities like pod names, container IDs, and IP addresses.1 The inclusion of these data points would inject runtime-cardinality noise into the signature, causing the fingerprint space to scale linearly with system throughput. By aggressively stripping these values, the baseline ensures that the signature remains stable and structurally comparable across repeated occurrences of the same propagated failure.1

Furthermore, the architectural decision to anchor the ObservedEpisode to a signatureGenerationVersion represents a highly mature design choice.1 Observability taxonomies, canonical mappings, and graph-reduction rules are evolutionary by nature. Generating a signature without a version contract renders historical data obsolete upon the next methodology update. Embedding the version directly within the episode guarantees backward compatibility and deterministic recalculation during retrospective anomaly analysis.

The semantic separation of the interaction dimension from the deviation dimension is another powerful concept to preserve.1 It is conceptually dangerous to conflate the logical mode of behavior (the interaction) with the anomalous outcome (the deviation). Maintaining a bipartite taxonomy prevents failure semantics from polluting the operational baseline, allowing the system to accurately map multiple distinct deviations occurring over the same logical edge. Finally, the mandate that the signature must remain strictly observational, rather than evaluative or diagnostic, serves as a necessary safeguard against forcing premature causal inference into the data collection tier.1

| Baseline Concept | Architectural Status | Justification for Preservation |
| :---- | :---- | :---- |
| Logical Event Fingerprinting | Immutable Core | Decouples the signature from transient telemetry payload formats, enabling multi-modal correlation across traces, logs, and metrics. |
| Runtime-Cardinality Stripping | Immutable Core | Prevents unbounded signature space explosion by eliminating transient variables like traceId, pod names, and timestamps. |
| signatureGenerationVersion | Immutable Core | Ensures deterministic historical querying and safeguards against breaking changes in canonical mapping rules over time. |
| Bipartite Semantic Dimensions | Immutable Core | Separates the normalized action (interaction) from the anomalous outcome (deviation), preserving semantic clarity. |
| Strict Observational Nature | Immutable Core | Prevents the injection of diagnostic bias or causal inference during the initial materialization window. |

## **Deconstruction of Fragile Assumptions**

While the baseline possesses a robust foundation, certain topological and terminological directions currently marked as \`\` are mathematically fragile, operationally unstable, or philosophically misaligned with a bounded observational context. These elements remain too weak for immediate closure and must be deconstructed to reach a better result.

The primary vulnerability in the current draft revolves around the topological boundary concepts referred to as the "Observational Epicenter" and the "Observational Surface".1 The draft relies on these terms to describe a bounded local topology delimited by observational boundaries within the local slice. However, the adoption of this terminology and the underlying boundary-based topology approach introduces severe instability.

The term "epicenter" is borrowed from seismology, denoting the point on the Earth's surface directly above the focal point (hypocenter) of an earthquake.2 In software engineering, this metaphor implies a preliminary blast-radius or causal root analysis, inherently drifting into evaluative territory.2 In a highly concurrent, asynchronous distributed system suffering from degraded telemetry, an observational node cannot reliably compute whether it is the true epicenter of a failure or merely an intermediary relaying an upstream cascade.4 A boundary-based approach requires global, or at least highly deterministic, state knowledge that a local observational slice fundamentally lacks.

Furthermore, defining a signature by an "Observational Surface" (the perimeter of the local topology) creates extreme sensitivity to trace degradation. Modern cloud-native architectures utilize aggressive tail-based sampling, and network telemetry frequently suffers from dropped packets or missing instrumentation spans.6 If a boundary-based signature expects a structural depth of four hops to define its surface, but the fourth hop is dropped due to sampling, the computed boundary shifts to the third hop. The resulting signature would appear entirely distinct from previous occurrences of the exact same logical failure, fracturing the anomaly group and generating false negatives in correlation algorithms.9

The baseline notes that raw logs are too variable to serve as primary comparison anchors and suggests that conditioned log-derived signals may become primary normalization inputs.1 While promising, this area remains severely underdefined. Without strict parameters on how logs are conditioned, the architecture risks reintroducing the exact runtime cardinality it seeks to avoid. Permitting arbitrary log templates to drive the signature invites vocabulary sprawl and undermines structural comparability.

| Fragile Concept | Failure Mechanism | Required Architectural Shift |
| :---- | :---- | :---- |
| Observational Epicenter | Implies causal inference and global state awareness; violates the strict observational constraint. | Abandon the epicenter metaphor. Topology must be defined strictly by the focal node and its mathematical neighborhood. |
| Observational Surface | Highly sensitive to telemetry degradation. Dropped spans arbitrarily shift the boundary, breaking signature comparability. | Shift from a perimeter-bounding model to an iterative, outward-radiating neighborhood model. |
| Ambiguous Log Conditioning | Unconstrained log templates introduce vocabulary sprawl and high cardinality, defeating logical equivalence. | Restrict log-derived inputs to explicitly mapped, bounded semantic conventions via a deterministic pre-processing pipeline. |

## **The Topological Dimension: Neighborhood vs. Boundary**

The main decision problem regarding the structural dimension of the V1 SignalSignature is defining the topology component. The baseline requires going beyond the immediate TopologyFocus (focal node plus one relation) while avoiding the complexity of exact full-graph equality.1 The options present a choice between a boundary-based shape, a neighborhood-based shape, or a hybrid.

The analysis definitively concludes that the V1 architecture must exclusively utilize a **neighborhood-based shape**.

Boundary-based and hybrid shapes fail because they attempt to enclose a graph based on its furthest observable edges.11 As established, the perimeter of an observed execution graph is the most volatile part of the telemetry payload. A neighborhood-based approach, conversely, anchors on the focal node and iteratively expands outward, ensuring that the core structure remains mathematically stable even if distant edges are lost in transit.

To operationalize this neighborhood-based structural direction, the architecture must adopt the Weisfeiler-Lehman (WL) Graph Isomorphism Algorithm.14 The WL algorithm, and its derivatives used in graph kernel machine learning, provides a mathematically proven mechanism to generate structurally comparable signatures for graphs with discrete node labels.16

The 1-dimensional Weisfeiler-Lehman (1-WL) algorithm operates through a discrete, iterative process of neighborhood aggregation and hashing.16 The process maps the original graph into a sequence of compressed labels that capture both topological and label information.19 The methodology aligns perfectly with the requirements of the SignalSignature generation contract.

During the initialization phase (Iteration 0), the algorithm assigns a baseline canonical label to each node within the observed local slice. In the context of SignalSignature, this initial label is the normalized logical identity of the resource, explicitly stripped of runtime identifiers and infrastructure intermediaries.1 This yields the 0-hop hash, representing the focal node in isolation.

In the subsequent iteration (Iteration 1), the algorithm gathers the multiset of the labels of all immediate upstream and downstream neighbors connected to the focal node. It concatenates the focal node's current label with this sorted multiset, and passes the concatenated string through a deterministic, collision-resistant hash function (such as Blake2b or Murmur3).16 The result is a highly compressed, fixed-length signature representing the exact structure of the 1-hop neighborhood. This process can be repeated for higher values of ![][image1] (e.g., 2-hop, 3-hop).14

The WL algorithm delivers several critical advantages that justify its selection for V1. First, it scales linearly ![][image2], where ![][image3] is the number of iterations and ![][image4] is the number of edges.19 This guarantees that the signature generation remains computationally feasible for a bounded, high-throughput observational pipeline. Second, by emitting a sequence of hashes (e.g., an array containing the 0-hop, 1-hop, and 2-hop hashes), the signature achieves structural comparability without requiring absolute graph isomorphism.24 If two observed events yield signatures that match on the 0-hop and 1-hop hashes, but diverge on the 2-hop hash, the correlation engine mathematically proves that the events share identical immediate local topologies but diverge at the periphery. This gracefully tolerates degraded observation without collapsing into unusable fragmentation.1

| Topological Approach | Algorithmic Mechanism | Degradation Tolerance | Architectural Viability for V1 |
| :---- | :---- | :---- | :---- |
| Boundary-Based | Defines signature by perimeter edges (Surface). | Extremely Poor. Dropped tail spans change the boundary, causing false negatives in correlation. | Rejected. Too fragile for distributed tracing realities. |
| Exact Full-Graph | Checks total isomorphism across the entire trace. | Poor. Minor infrastructure deviations or missing spans invalidate the signature. | Rejected. Overfits to perfect traces and ignores logical equivalence. |
| WL-Neighborhood | Computes iterative hashes (![][image5]) radiating from the focal node. | Excellent. Core ![][image6] and ![][image7] hashes remain perfectly stable even if ![][image8] edges are dropped. | Recommended. Provides mathematically sound structural comparability at ![][image2] complexity. |

## **Log-Derived Information and Log-to-Topology Projection**

The current baseline assumes that while raw logs are not primary comparison anchors, conditioned log-derived signals may become primary normalization inputs.1 To evaluate this, the research must assess the strongest technically grounded argument for including log-derived normalized information, determine the viability of Log-to-Topology projection, and define the exact reduced role of logs if projection is discarded.

Log-to-Topology projection involves the algorithmic reconstruction of execution flow graphs, service dependencies, and causal relationships entirely from unstructured or semi-structured application logs.26 The technical foundations for this approach exist in advanced academic literature and specialized profiling tools. Systems like lprof 26 and TraceWeaver 30 represent the state of the art in this domain. lprof utilizes offline static binary analysis to extract Control Flow Graphs (CFGs) from source code, deploying MapReduce jobs to stitch dispersed log messages together into causal directed acyclic graphs without intruding on the application runtime.26 TraceWeaver injects metadata onto TCP packet headers to maintain protocol correctness across host boundaries, reconstructing dependencies by analyzing network delays.30 Similarly, other frameworks leverage deep learning and Natural Language Processing (NLP), such as Long Short-Term Memory (LSTM) networks or Graph Neural Networks (GNNs), to infer topological dependencies from sequence models.34

Despite the existence of these technical foundations, the strongest argument against Log-to-Topology projection is its absolute incompatibility with a real-time, bounded observational pipeline. The computational overhead of continuous static binary analysis, TCP header injection, or real-time NLP inference introduces unacceptable latency. The SignalSignature must be generated at the edge or within a lightweight telemetry collector (e.g., an OpenTelemetry Collector). Imposing heavy offline processing or complex machine learning models directly into the materialization window violates the core constraints of the architecture. Therefore, **Log-to-Topology Projection is explicitly not viable for V1.**

Consequently, log-derived information must assume a strictly reduced, highly constrained role in the V1 signature. The most defensible approach is to utilize logs solely to populate the interaction and deviation dimensions, and only when the logs have been mapped through a deterministic, pre-observational semantic conditioning pipeline.

To achieve this without introducing vocabulary sprawl, the architecture must bind log interpretation to established semantic conventions, such as the OpenTelemetry (OTel) Semantic Conventions.37 When a JVM framework emits an exception log, a pre-processor can extract the precise exception class (e.g., java.net.UnknownHostException).39 This extracted string is mapped directly to the deviation.type field. Simultaneously, log attributes indicating the action (e.g., a REST controller log) map to the interaction.type (e.g., http.method or rpc.method).39

By restricting logs to this conditioning pipeline, the SignalSignature successfully leverages the deep semantic precision that logs provide without attempting to infer structure from unstructured text. All raw log messages, varying timestamps, inline thread IDs, and framework-specific noise are aggressively stripped prior to signature generation.1 The log simply acts as a telemetry source populating bounded canonical fields.

| Log Integration Method | Technical Foundation | Computational Overhead | V1 Viability |
| :---- | :---- | :---- | :---- |
| Log-to-Topology Projection | Static binary analysis (CFG), NLP, TCP header injection (lprof, TraceWeaver). | Extreme. Requires offline processing, MapReduce, or heavy machine learning inference. | Explicitly Excluded. Violates the bounds of a lightweight observational pipeline. |
| Unconstrained Log Templates | Regex masking of raw log strings into templated categories. | Moderate, but introduces high cardinality and vocabulary sprawl, breaking equivalence. | Explicitly Excluded. Fails to preserve stable structural comparability. |
| Canonical Semantic Extraction | Deterministic mapping of log attributes to strict OpenTelemetry Semantic Conventions. | Minimal. Standardized collector processors map known fields to interaction and deviation. | Mandatory for V1. Safely utilizes log precision without structural inference. |

## **Candidate V1 Shapes for SignalSignature**

Based on the rejection of boundary-based topologies, the adoption of neighborhood hashing, and the strict constraints on log-derived information, we propose three candidate V1 shapes for the SignalSignature. These candidates scale from the most robust to the most simplistic.

### **Candidate A: The WL-Neighborhood Structural Array \+ Strict OTel Semantics**

This shape fuses the discrete mathematics of the Weisfeiler-Lehman algorithm with the governed vocabularies of OpenTelemetry. It represents the topology as an array of hashes, capturing the focal node and its radiating environment. The action and failure states are explicitly codified.

* **Topology Dimension:** An array of hashes \[H\_0, H\_1, H\_2\] generated via the WL algorithm. H\_0 represents the normalized focal node. H\_1 aggregates the 1-hop neighbors (after collapsing transient proxies). H\_2 aggregates the 2-hop neighbors.  
* **Interaction Dimension:** A bounded string mapped strictly to established semantic conventions (e.g., http.method=POST or rpc.method=com.example.Service/Process).  
* **Deviation Dimension:** A bounded string representing the canonical error taxonomy (e.g., error.type=java.net.SocketTimeoutException or HTTP\_503).  
* **Graph Reduction Mechanism:** Deterministic rules execute before hashing, collapsing uninteresting intermediaries like service mesh sidecars into direct logical edges.

### **Candidate B: Focus-Edge Tuple \+ Telemetry-Agnostic Vocabulary**

This shape attempts to simplify the topological requirement by focusing solely on the immediate localized graph relation, discarding the complexity of neighborhood hashing.

* **Topology Dimension:** A simple string tuple representing (SourceNode, EdgeRelation, TargetNode).  
* **Interaction Dimension:** A generalized internal string defining the action, decoupled from external standards (e.g., READ\_OPERATION, WRITE\_OPERATION).  
* **Deviation Dimension:** A generalized string defining the result category (e.g., LATENCY\_BREACH, RESOURCE\_FAULT).  
* **Graph Reduction Mechanism:** Minimal to none. Relies entirely on whatever the immediate telemetry spans dictate, risking pollution from uncollapsed infrastructure.

### **Candidate C: Flat Semantic Hash**

This shape abandons structural comparability entirely in favor of processing speed, merging all available data into a single, opaque identifier.

* **Topology Dimension:** Excluded entirely. The signature relies solely on the service name of the reporting node.  
* **Interaction / Deviation Dimensions:** Concatenated together with the service name and hashed into a single 64-bit opaque string.  
* **Graph Reduction Mechanism:** None. Assumes downstream systems will manually correlate opaque hashes.

### **Ranking the Candidates**

1. **Candidate A (Strongest):** This is the only shape that fully satisfies the baseline requirements.1 The WL array guarantees structural comparability and degradation tolerance.21 Using OTel semantics ensures the canonical vocabularies remain bounded and stable.37  
2. **Candidate B (Moderate):** While easier to implement, this shape is highly fragile. A simple Focus-Edge tuple breaks down instantly if an uncollapsed proxy sits between the source and target nodes.41 Furthermore, it violates the baseline requirement that the topology component must go beyond the immediate local relation.1  
3. **Candidate C (Weakest):** This shape completely violates the foundational rule that the signature must not collapse into a purely opaque hash.1 It eliminates the possibility of structural querying and provides no insight into the local graph.

## **Recommended Closure-Ready V1 Architecture**

This analysis formally recommends **Candidate A: The WL-Neighborhood Structural Array \+ Strict OTel Semantics** as the closure-ready V1 architecture for SignalSignature.

This shape is technically and architecturally defensible because it utilizes existing, mathematically proven algorithms (Weisfeiler-Lehman 1-WL) that operate within strict ![][image2] bounds, ensuring feasibility for high-throughput pipelines.19 It explicitly rejects speculative technologies like log-to-topology deep learning and avoids the fragility of boundary-based epicenter modeling. By adopting standard semantic conventions for the interaction and deviation dimensions, the architecture prevents vocabulary sprawl and ensures the signature remains grounded in observational reality.

To standardize this implementation, the SignalSignature schema must differentiate between fields that are mandatory, optional, and explicitly excluded in V1.

| Dimension / Field | Status | Architectural Definition |
| :---- | :---- | :---- |
| version | **Mandatory** | The signatureGenerationVersion defining the canonical mapping and graph reduction rules utilized at the time of generation.1 |
| interaction.type | **Mandatory** | The normalized logical action, mapped to a strict semantic taxonomy (e.g., rpc.method, messaging.operation).37 |
| deviation.type | **Mandatory** | The normalized anomaly, mapped to a discrete taxonomy (e.g., error.type, specific exception class, or normalized status code).39 |
| topology.wl\_hash\_0 | **Mandatory** | The 0-hop WL hash, representing the canonical, infrastructure-stripped identity of the focal node generating the event.16 |
| topology.wl\_hash\_1 | **Mandatory** | The 1-hop WL hash, aggregating the focal node with its immediate logical upstream and downstream neighbors.21 |
| topology.wl\_hash\_2 | **Optional** | The 2-hop WL hash. Included only if the telemetry provides sufficient depth. Its absence does not invalidate the comparison of the 1-hop hash. |
| logical\_actor | **Optional** | The logical "who" or "where" 1, strictly limited to statically intrinsic event identities (e.g., a system daemon), never dynamic user IDs. |

### **Explicit Exclusions from V1**

To safeguard the stability of the signature space, the following elements must be explicitly excluded from the V1 architecture, enforced by the signature-generation contract:

* **Runtime Infrastructural Topologies:** Any node or dimension representing a specific physical host, IP address, pod name, container runtime, or deployment instance.1  
* **Runtime Identifiers:** High-cardinality values including traceId, spanId, resourceId, and transactionId.1  
* **Temporal Metadata:** Timestamps, execution durations, and observedAt values.1  
* **Raw Telemetry Payloads:** Unparsed log strings, raw stack traces, JSON blobs, and arbitrary span attributes.  
* **Boundary Metaphors:** The Observational Epicenter and Observational Surface fields are entirely excised from the schema and canonical vocabulary.

## **Scenario Checks and Validation**

To rigorously prove the defensibility of the recommended V1 architecture (Candidate A), the reasoning must be tested against the specific operational scenarios requested by the proposing team. The architecture must preserve logical equivalence where intended and differentiate uniquely anomalous behavior without fracturing under degradation.

**Scenario 1: Repeated occurrences of the same logical failure across different pods and instances.** The signature generation contract dictates a deterministic graph reduction phase prior to Weisfeiler-Lehman hashing. During this phase, all runtime-instantiated infrastructure identities (e.g., pod-a-123, pod-b-456, dynamic IP addresses) are stripped, leaving only the normalized logical service identity (e.g., payment-service).1 Consequently, the focal node (wl\_hash\_0) and the 1-hop neighborhood (wl\_hash\_1) are computed identically across all instances. The interaction.type and deviation.type remain constant. The resulting SignalSignature is a 100% exact match, correctly grouping the repeated occurrences into a single unified anomaly narrative.

**Scenario 2: The same failure observed once with full local topology and once with degraded partial observation.** In the occurrence with full telemetry, the signature generates the complete topological array: \[wl\_hash\_0, wl\_hash\_1, wl\_hash\_2\]. In the degraded occurrence, an aggressive tail-based sampling rule or network partition drops the spans necessary to compute the 2-hop periphery.6 The generation logic computes only \[wl\_hash\_0, wl\_hash\_1\]. When the downstream correlation engine evaluates the signatures, it executes a prefix or index-based match. Because the interaction, deviation, wl\_hash\_0, and wl\_hash\_1 values are mathematically identical in both arrays, the engine successfully correlates the events. The architecture seamlessly tolerates degraded observation without collapsing into unusable fragmentation.1

**Scenario 3: The same logical failure observed through span data and through framework/JVM log signals.** An identical logical failure is recorded by an OpenTelemetry distributed trace and simultaneously caught by an unhandled exception logger in the JVM. The span data naturally provides the semantic conventions necessary to populate interaction.type and deviation.type. The JVM log is intercepted by the pre-observational conditioning pipeline, which extracts the bounded exception string (e.g., java.net.UnknownHostException) 39 and maps it to deviation.type, while discarding the raw stack trace and timestamp. Both modalities arrive at the signature generation phase possessing the exact same bounded semantics and the identical logical focal node identity. The resulting SignalSignature is identical, successfully decoupling logical identity from the telemetry payload category.1

**Scenario 4: Two failures on the same logical edge with different deviations.** Service A (Order) invokes Service B (Inventory). In the first occurrence, the request times out due to network congestion. In the second occurrence, the request is actively rejected due to missing authentication credentials. The topological hashes (wl\_hash\_0, wl\_hash\_1) are identical because the logical graph structure is unchanged. However, the first occurrence maps its deviation to HTTP\_504\_GATEWAY\_TIMEOUT, while the second maps to HTTP\_401\_UNAUTHORIZED. The signatures diverge precisely on the deviation.type dimension. This proves the architecture's capacity to semantically distinguish the anomalous outcome from the structural topology, preventing the dangerous conflation of distinct failure modes.1

**Scenario 5: Service-mesh or proxy intermediaries present in one occurrence and absent in another.** In a hybrid cloud deployment, a logical interaction between frontend-service and backend-service routes through an Envoy service mesh proxy in one cluster, but routes directly in a legacy cluster. The signatureGenerationVersion contract enforces deterministic, versioned graph reduction rules.1 The generation pipeline identifies the Envoy proxy as a transient infrastructural intermediary and logically collapses the edge, drawing a direct mathematical link between the frontend and backend services. The subsequent Weisfeiler-Lehman hashing generates the identical wl\_hash\_1 string for both occurrences, proving the signature's resilience to deployment topology variations and infrastructural noise.

**Scenario 6: A case where logs provide the clearest deviation signal but topology remains only partially resolved.**

A severe database deadlock generates a rich, highly specific exception log, but the tracing agent fails to capture the upstream span context, leaving the topology unresolved. The semantic conditioning pipeline extracts the precise error class for the deviation.type. Because the upstream graph is absent, the WL algorithm cannot compute wl\_hash\_1. It successfully computes wl\_hash\_0 based on the database service identity. The signature is emitted containing the interaction, deviation, and solely the 0-hop hash. The architecture accepts this valid subset of data. When another deadlock occurs under identical conditions, the signature will match on the deviation and the 0-hop hash, enabling accurate correlation despite the missing relational graph data.

| Scenario Evaluated | Challenge Presented | Architectural Resolution (Candidate A) |
| :---- | :---- | :---- |
| **1\. Multi-Pod Failure** | High cardinality from infrastructure instances. | Graph reduction strips runtime IPs/Pods before WL hashing. |
| **2\. Degraded Telemetry** | Missing peripheral edges shift boundaries. | WL-Neighborhood arrays match on inner hashes (H\_0, H\_1) despite missing H\_2. |
| **3\. Span vs. Log** | Differing telemetry payload structures. | Semantic conditioning maps both payloads to identical interaction and deviation strings. |
| **4\. Same Edge, Diff Error** | Conflation of discrete failure modes. | Bipartite taxonomy ensures signatures diverge on deviation.type. |
| **5\. Proxy Intermediaries** | Structural noise from service meshes. | Versioned graph reduction rules logically collapse transient proxies before hashing. |
| **6\. Log Deviation / No Graph** | Precise error data, missing topology context. | Signature emits safely with wl\_hash\_0, correlating accurately on focal node and deviation. |

## **Boundaries of V1: Explicit Deferrals**

To protect the integrity of the V1 release and prevent scope creep, several concepts that are promising but highly speculative must remain explicitly outside the architecture. Treating incompleteness as a deliberate boundary protects the system from premature complexity.1

1. **Causal Graph Inference:** The architecture must not attempt to deduce root cause or map the global blast radius of a failure within the SignalSignature generation logic. The signature must remain strictly observational.1 Causal inference belongs entirely in downstream, offline analytical tiers.  
2. **Real-Time Log-to-Topology Extraction:** As established, reconstructing execution graphs from unstructured logs via static binary analysis or complex NLP is too computationally heavy for an observational pipeline.26 This remains explicitly deferred.  
3. **Boundary-Based Descriptors:** The terminologies of "Epicenter" and "Surface" must be entirely excised from the canonical schema fields. While they may survive as abstract design philosophy in upstream documentation, they have no place in the data structure.  
4. **Metric-Driven Signatures:** Pure metric-driven anomalies (e.g., a sustained 95% CPU utilization spike without a corresponding discrete event or log) are deferred.1 Attempting to force continuous timeseries data into a discrete, topology-anchored signature model requires a completely different normalization paradigm that is not yet mature.

## **State Promotion and Future Validation**

Based on the synthesis of the baseline constraints and the introduction of the WL-Neighborhood topology array coupled with strict semantic conditioning, this research concludes that the proposed architecture satisfies the requirements for closure.

**The recommended V1 shape is sufficient to move SignalSignature from to.**

It is not yet mature enough for a direct promotion to Release Candidate (). Moving to requires the theoretical architecture to be validated against empirical operational data. Before promoting SignalSignature further, the collaborating teams must perform the following explicit validation exercises:

1. **Graph Reduction Rule Verification:** The teams must document and simulate the exact programmatic rules for collapsing transient infrastructural intermediaries. This requires testing rules against real-world traces to ensure WL hashes remain stable across diverse service meshes.  
2. **Vocabulary Bounding:** The teams must publish the exact, bounded canonical vocabularies permitted for interaction.type and deviation.type. Adopting a strict, agreed-upon subset of the OpenTelemetry Semantic Conventions is necessary to avoid taxonomy reinvention.37  
3. **WL Hashing Collision Testing:** The teams must implement the 1-hop and 2-hop WL hashing logic using a standard cryptographic digest (e.g., a truncated SHA-256 or Murmur3 algorithm) 21 and run it against historical trace datasets to verify that mathematically distinct logical topologies do not produce unintended hash collisions.  
4. **Log Conditioning Latency Analysis:** The teams must define the specific, lightweight parsing rules allowed for extracting semantics from logs. They must measure the computational latency of this pipeline to ensure it does not violate the performance constraints of the bounded observational context.

By executing these validation steps, the teams will cement the SignalSignature as a highly resilient, degradation-tolerant fingerprint capable of supporting advanced, multi-modal distributed systems observability.

#### **Bibliografia**

1. OBSERVATIONAL-DOMAIN-CANONICAL-DRAFT.tmp.md  
2. Full text of "Introduction To Geophysics" \- Internet Archive, accesso eseguito il giorno aprile 12, 2026, [https://archive.org/stream/in.ernet.dli.2015.177120/2015.177120.Introduction-To-Geophysics\_djvu.txt](https://archive.org/stream/in.ernet.dli.2015.177120/2015.177120.Introduction-To-Geophysics_djvu.txt)  
3. (PDF) Change Impact Analysis: An Earthquake Metaphor \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/224251013\_Change\_Impact\_Analysis\_An\_Earthquake\_Metaphor](https://www.researchgate.net/publication/224251013_Change_Impact_Analysis_An_Earthquake_Metaphor)  
4. Major California faults are smooth across multiple scales at seismogenic depth \- Seismica, accesso eseguito il giorno aprile 12, 2026, [https://seismica.library.mcgill.ca/article/view/324/1085](https://seismica.library.mcgill.ca/article/view/324/1085)  
5. ISRS 2026 Technical Program (Draft), accesso eseguito il giorno aprile 12, 2026, [https://www.rssj.or.jp/isrs2026/program\_April\_6.html](https://www.rssj.or.jp/isrs2026/program_April_6.html)  
6. Distributed Tracing in Microservices: How It Actually Works \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/what-is-distributed-tracing](https://www.dash0.com/knowledge/what-is-distributed-tracing)  
7. Complete Guide to Distributed Tracing \- New Relic, accesso eseguito il giorno aprile 12, 2026, [https://newrelic.com/blog/apm/distributed-tracing-guide](https://newrelic.com/blog/apm/distributed-tracing-guide)  
8. What Are Traces? A Developer's Guide to Distributed Tracing \- Honeycomb, accesso eseguito il giorno aprile 12, 2026, [https://www.honeycomb.io/blog/what-are-traces](https://www.honeycomb.io/blog/what-are-traces)  
9. Traces vs Logs for Debugging Distributed Systems \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/traces-vs-logs](https://www.dash0.com/knowledge/traces-vs-logs)  
10. What is Distributed Tracing? How It Works with OpenTelemetry | Uptrace, accesso eseguito il giorno aprile 12, 2026, [https://uptrace.dev/opentelemetry/distributed-tracing](https://uptrace.dev/opentelemetry/distributed-tracing)  
11. CVPR 2013 Accepted Papers \- Colin Lea, accesso eseguito il giorno aprile 12, 2026, [http://colinlea.com/guides/cvpr2013.html](http://colinlea.com/guides/cvpr2013.html)  
12. Contour-based Corner Detection and Robust Geometric Point Matching Techniques, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/303812476\_Contour-based\_Corner\_Detection\_and\_Robust\_Geometric\_Point\_Matching\_Techniques](https://www.researchgate.net/publication/303812476_Contour-based_Corner_Detection_and_Robust_Geometric_Point_Matching_Techniques)  
13. Untitled \- National Academic Digital Library of Ethiopia, accesso eseguito il giorno aprile 12, 2026, [https://www.ndl.ethernet.edu.et/bitstream/123456789/14290/1/140.pdf](https://www.ndl.ethernet.edu.et/bitstream/123456789/14290/1/140.pdf)  
14. The Weisfeiler-Lehman Isomorphism Test \- David Bieber, accesso eseguito il giorno aprile 12, 2026, [https://davidbieber.com/post/2019-05-10-weisfeiler-lehman-isomorphism-test/](https://davidbieber.com/post/2019-05-10-weisfeiler-lehman-isomorphism-test/)  
15. Weisfeiler-Lehman algorithm \- YY Ahn, accesso eseguito il giorno aprile 12, 2026, [https://yyahn.com/wiki/Weisfeiler-Lehman%20algorithm/](https://yyahn.com/wiki/Weisfeiler-Lehman%20algorithm/)  
16. Weisfeiler-lehman Test: A Comprehensive Guide for 2025 \- Schattenkodierer \- Shadecoder, accesso eseguito il giorno aprile 12, 2026, [https://www.shadecoder.com/de/topics/weisfeiler-lehman-test-a-comprehensive-guide-for-2025](https://www.shadecoder.com/de/topics/weisfeiler-lehman-test-a-comprehensive-guide-for-2025)  
17. The Weisfeiler-Lehman (WL) algorithm can be used to generate... \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/figure/The-Weisfeiler-Lehman-WL-algorithm-can-be-used-to-generate-structure-based-labels-for\_fig5\_334547270](https://www.researchgate.net/figure/The-Weisfeiler-Lehman-WL-algorithm-can-be-used-to-generate-structure-based-labels-for_fig5_334547270)  
18. Weisfeiler Leman graph isomorphism test \- Wikipedia, accesso eseguito il giorno aprile 12, 2026, [https://en.wikipedia.org/wiki/Weisfeiler\_Leman\_graph\_isomorphism\_test](https://en.wikipedia.org/wiki/Weisfeiler_Leman_graph_isomorphism_test)  
19. Weisfeiler-Lehman Graph Kernels \- Journal of Machine Learning Research, accesso eseguito il giorno aprile 12, 2026, [https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf](https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf)  
20. Weisfeiler-Lehman Graph Kernels \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/228929800\_Weisfeiler-Lehman\_Graph\_Kernels](https://www.researchgate.net/publication/228929800_Weisfeiler-Lehman_Graph_Kernels)  
21. weisfeiler\_lehman\_graph\_hash — NetworkX 3.6.1 documentation, accesso eseguito il giorno aprile 12, 2026, [https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph\_hashing.weisfeiler\_lehman\_graph\_hash.html](https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph_hashing.weisfeiler_lehman_graph_hash.html)  
22. Fingerprint filter plugin | Logstash Plugins \- Elastic, accesso eseguito il giorno aprile 12, 2026, [https://www.elastic.co/docs/reference/logstash/plugins/plugins-filters-fingerprint](https://www.elastic.co/docs/reference/logstash/plugins/plugins-filters-fingerprint)  
23. (PDF) A generalized Weisfeiler-Lehman graph kernel \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/360231896\_A\_generalized\_Weisfeiler-Lehman\_graph\_kernel](https://www.researchgate.net/publication/360231896_A_generalized_Weisfeiler-Lehman_graph_kernel)  
24. Discrete Graph Hashing \- Google Research, accesso eseguito il giorno aprile 12, 2026, [https://research.google.com/pubs/archive/43145.pdf](https://research.google.com/pubs/archive/43145.pdf)  
25. Weisfeiler Lehman Framework — GraKeL 0.1.8 documentation, accesso eseguito il giorno aprile 12, 2026, [https://ysig.github.io/GraKeL/0.1a8/kernels/weisfeiler\_lehman.html](https://ysig.github.io/GraKeL/0.1a8/kernels/weisfeiler_lehman.html)  
26. lprof: A Non-intrusive Request Flow Profiler for Distributed Systems | USENIX, accesso eseguito il giorno aprile 12, 2026, [https://www.usenix.org/system/files/conference/osdi14/osdi14-paper-zhao.pdf](https://www.usenix.org/system/files/conference/osdi14/osdi14-paper-zhao.pdf)  
27. Extracting Microservice Dependencies Using Log Analysis \- Scholarship@Western, accesso eseguito il giorno aprile 12, 2026, [https://ir.lib.uwo.ca/etd/8886/](https://ir.lib.uwo.ca/etd/8886/)  
28. lprof: A Non-intrusive Request-Flow Profiler for Distributed Systems \- The Morning Paper, accesso eseguito il giorno aprile 12, 2026, [https://blog.acolyer.org/2015/10/08/lprof-a-non-intrusive-request-flow-profiler-for-distributed-systems/](https://blog.acolyer.org/2015/10/08/lprof-a-non-intrusive-request-flow-profiler-for-distributed-systems/)  
29. Non-Intrusive Performance Profiling for Entire Software Stacks Based on the Flow Reconstruction Principle \- USENIX, accesso eseguito il giorno aprile 12, 2026, [https://www.usenix.org/system/files/conference/osdi16/osdi16-zhao.pdf](https://www.usenix.org/system/files/conference/osdi16/osdi16-zhao.pdf)  
30. TraceWeaver: Distributed Request Tracing for Microservices Without Application Modification \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/382865103\_TraceWeaver\_Distributed\_Request\_Tracing\_for\_Microservices\_Without\_Application\_Modification](https://www.researchgate.net/publication/382865103_TraceWeaver_Distributed_Request_Tracing_for_Microservices_Without_Application_Modification)  
31. TraceWeaver: Distributed Request Tracing for Microservices Without Application Modification \- Stanford Computer Science, accesso eseguito il giorno aprile 12, 2026, [https://cs.stanford.edu/\~keithw/sigcomm2024/sigcomm24-final674-acmpaginated.pdf](https://cs.stanford.edu/~keithw/sigcomm2024/sigcomm24-final674-acmpaginated.pdf)  
32. Sharpening Kubernetes Audit Logs with Context Awareness \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/pdf/2506.16328](https://arxiv.org/pdf/2506.16328)  
33. Retrofitting Service Dependency Discovery in Distributed Systems \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2510.15490v1](https://arxiv.org/html/2510.15490v1)  
34. Automatic Log Analysis using Machine Learning \- Diva-portal.org, accesso eseguito il giorno aprile 12, 2026, [https://www.diva-portal.org/smash/get/diva2:667650/FULLTEXT01.pdf](https://www.diva-portal.org/smash/get/diva2:667650/FULLTEXT01.pdf)  
35. A Novel GPT-Based Framework for Anomaly Detection in System Logs \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2510.16044v1](https://arxiv.org/html/2510.16044v1)  
36. Detecting Anomalies in Logs by Combining NLP features with Embedding or TF-IDF \- TechRxiv, accesso eseguito il giorno aprile 12, 2026, [https://www.techrxiv.org/doi/pdf/10.36227/techrxiv.19498769](https://www.techrxiv.org/doi/pdf/10.36227/techrxiv.19498769)  
37. OpenTelemetry Semantic Conventions: An Explainer \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/otel-semantic-conventions-explainer](https://www.dash0.com/knowledge/otel-semantic-conventions-explainer)  
38. Semantic Conventions \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/concepts/semantic-conventions/](https://opentelemetry.io/docs/concepts/semantic-conventions/)  
39. Semantic conventions for RPC metrics \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/rpc/rpc-metrics/](https://opentelemetry.io/docs/specs/semconv/rpc/rpc-metrics/)  
40. Semantic conventions for messaging spans \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/](https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/)  
41. The path to distributed tracing: an OpenShift Observability adventure part II: A twist in the myth \- Red Hat, accesso eseguito il giorno aprile 12, 2026, [https://www.redhat.com/en/blog/path-distributed-tracing-openshift-observability-adventure-part-ii-twist-myth](https://www.redhat.com/en/blog/path-distributed-tracing-openshift-observability-adventure-part-ii-twist-myth)  
42. Missing-Aware Multimodal Fusion for Unified Microservice Incident Management \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2603.25538v1](https://arxiv.org/html/2603.25538v1)  
43. Robust Failure Diagnosis of Microservice System through Multimodal Data \- IEEE Xplore, accesso eseguito il giorno aprile 12, 2026, [https://ieeexplore.ieee.org/iel7/4629386/4629387/10165686.pdf](https://ieeexplore.ieee.org/iel7/4629386/4629387/10165686.pdf)

[image1]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAsAAAAZCAYAAADnstS2AAAAt0lEQVR4XmNgGEFAE4i/A/F/IC5Ek8MKHgDxZyBmRxPHCkCmbkQXxAVAinPRBXEBkGJ1KFsFiGcD8RwgZoargAIjIF4ExDJAvAqI+YFYmQHiaXEkdWBQBMQrgHgGEHMiifshseFgCwPEGSANBUDMjSqNAKxA/AGIJYA4C4h/A/FuFBVIwIYBYioMgIIPxJcC4kYGNFs2M0BMgwGQB99D2cVI4mCwhwESEjCgD8RPgfg0ktgooBMAAJv8H3niU3WVAAAAAElFTkSuQmCC>

[image2]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADsAAAAZCAYAAACPQVaOAAADAklEQVR4Xu2XWaiNURTHl/FFpkLIcBUpiQyFZE4ULyRD0i1XHqRImRKlCCVDHlBEyIPCAxKSmyIyR4ZSlMgU4kGS+P+ttd11l+8cHu53DnV+9e+e/V/77LO//e2197oiFSr8DSuh49EsEY2g89CWGMiLJ1DbaJaQrtDbaOZBZ6g6mmVgGdQxmn9iPnQYegV9h15DU+r1qM9OqHk0wUbR71NjQywPWkLbopnFAOg2dDcGjEuik54Z/BnmF2KwFI83NPytFdH09BR9i1RV/dAvZokOxNz0HILeB8+zXEr7sB+hk9H0XBGd0MQYcPSWui3ZxfkPobOuHTknpX3Y09AnqHEMJDiZi9EM9Je6hx1lXmtr70qdAi2gz6KpcQG6DF2Ddlgs0Qc6BW0SvUYGQrWi/Zn3TaE20HXRdOICMn2y2C46p6rg/2Qp9E104sXYLzrIG+eNNI93bBabReO8AxNDzTtobS7cGftMnw/IByM9zPsKTTePHDA/i4WisXExQLjit6KZAXOBg2xw3gTzFjjPc1M03s5588xbZ+3h0Bj7TL+bfSaTzdvtPMI3XOhh09kyLQYI87VoQhsc4Lno8Z4Ybf4S5yV49zLGbec5av6I4HNbPwgeKyL29W+1k3ncAVlUi8anxgDZJ5rUxeBqc4C5we9n/trgkzmisfXOY4XFHH4qmpueSfJ77qed0cF5i8zj3yxSPHMbL4ZeQM1iwGBFwm2Ttp2HJRoH3hoDYK9ozBcTXCx6q609zMWY3/HQYV/+toftL1B70QIiLtoa0e/xfs8kFQw8aJpAQ0Tf1kvohGjBUQieos+iKToev+vhm2I1RljaJfjG2T8S39B481aJngODXCxxB7oXTQ9Xh3nBE/KR6CS5+t19pwLwh7MmyruuJng8cD5A90VP90Rf6J1rJ7iIvgzl7jsieiNcdb6HJzevn1xgscGr61+BC897OzeORaOM1EYjD8r1j7tnjxQpExsS/sc0O5olhHX942jmRS/RAsXfiaWiFXRDit8aFSr87/wAwESynY7W+3AAAAAASUVORK5CYII=>

[image3]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAsAAAAbCAYAAACqenW9AAAArUlEQVR4XmNgGEFAG4j/Q3EhmhxWcJABotgYXQIbeALEr4GYEV0CGwCZuhhdEBcAKU5CF8QGmID4FxBfBuIYIGYGYncgrkFWBAMgT4HcrIokpgjEi5D4cFAExNFoYn5A3IomBgbrgVgCTWwyEDuiiYGD6gMWsccMEL+gABMGSEggAyckMWcg1oVJlCBJwMAUJLFzQKwEk9gHxHthHCgwA+LnQLwQiHnR5EbBYAEATgUdg/oUAUUAAAAASUVORK5CYII=>

[image4]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABEAAAAZCAYAAADXPsWXAAAA10lEQVR4XmNgGAWjgM5AG4hvAHEnEDMCsQkQnwTio0DcBsRMQCwMxGeA+AgQ7wbiILBOKLAH4p1A3ATE/6GK+KFyalCxXwyomlZAxeHAmgFi0H6ohBySXABUbCqSGAhcgYpjAJBtV9HEJjFAFCO7AmQJSAxkKQbAZuMlqDgoPGCgDCqWgSQGByCJUCS+FFTsGJIYCFwG4m9ALADEfcgSQkB8CFkACBYwQAwBhRcMeEPFSoFYHIh1keTAnCJkASCYAcR3gZgVSYwDiDcA8UsGTBeOglGAFwAAbwItqzivAe4AAAAASUVORK5CYII=>

[image5]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFkAAAAZCAYAAABaU4LDAAADCUlEQVR4Xu2YS6hNURjHPxkgilCYUJRXigwUAwkxkFfJm4G8UrpKCQNlQHkPZKJIXhORvMMEIUSKImJggGKghJD4/vdbq73u/6y979nuOndy96/+tdf3P/v7n7PO3muvc0QqKioqKio6MGtUfyM6rBql+h3xbjefmYaTUtsfWqZaHalDO5rPTENRPuB6m/L3q65w0bFBrHknNhLySLWFi46zYvnH2UgI8pERI1k+QtZx0XFN8t9ACvqI9cedw3RRfRXzl5KXCp8f+4zJ8n3IIDaUHqqfEn8DqZgj+f2nSzYBA8hLhc9/xYYkzJ8v+R/Se3l+Cg5Kfn/vPWUjIT5jLxuSMP+dWKNJEX1y3j68sAEME+v/S2qzlzsPmo0XN4Awf4rUvock+aPFmmAXwQyVLGQmeeNVu1QnVBPJK8N6sf732VBWinl/VD3JA/1Uk7lYkqJ8kJe/U/WNarlsFGv0gA1lrWTfcvegPlj12R1jncJx/8wuxXmxjNitekrMu0P1vmK7oSOqBeSVpSgfxPI9OLcusG1DI7xpxu8hb1B9t+peMMZxUzCuFzy5v4hlzCUPvBfztrHhwGQv4mJJivJBXj62szi3VXB14ipFo3nkgY9i3maq31RdCsYXpcS3GoA1EP2h3uQB701gw5FikovyR0h+/jgxr1X2iL3wGRsOePgSOlP9hepMMMbxy2AMMP6h6kb1kIdiGYfYELtS4F1nIwCTvJCLykDJJq81ivLx+yAv/6rqmGqGarFYnxbPh+GuyAK4hb9HPOyVPXdV54IxjnlNXyF2u+NqYFZJbX+fj4co16FwefJgkvEBY2Dr9ZaLjrz8o1JfflexC+iCG+N51NY7qgY0xzfpuSwtlw/PLbEtUqMommQQPqxT4pc5/IfxP8+iusB/DI+D8RPV1mDs+SCN/b8Dk7yEiwFTuZCI7arX7hiT3Uts3caWMinYQ2NNx/ZmLHlgiGokFxOBD4UdD27hN+6YJxST/5xqqcAE+/X3tOqAalZmtx/TuNDObFKN4WJFRUVFRcfjH4on/ihLH7Z5AAAAAElFTkSuQmCC>

[image6]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABgAAAAZCAYAAAArK+5dAAABLUlEQVR4XmNgGAUjDiQD8X8seCEQqwHxLyxy58A6SQRdQLwHXRAK0hkgBrOgS5ACjgNxAbogFKxngFhANuAF4t9ArIwuAQQcQPyZgUILghhwG+DHgAh7ssE9BogBDljwY6jcdJBCcoAOA24XijEg5MLR5CSAuB+I5zJAEgFOAIpYkAFn0SWAIIEBYQE/kjgrA2pSPQXEAUh8FLCZAWLAJHQJIJjDAJE7iibuDRWHgVYg3oDEhwN2IP7KAFEcgSYHAo8YIHKNaOK1QPwTiV8ExN+Q+HAAylwgA66hS0ABLHg40cSnAfEHJH4WA1ocqkMF0DEIMAPxRyxyyAa0QdXAQD4DmgWUgmIGSMaEgVIGSJlFNWDFgOpiUFDvRuJTBXABcScQ7wfiJDS5UTDcAQCHHFW9gSP//AAAAABJRU5ErkJggg==>

[image7]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABgAAAAZCAYAAAArK+5dAAABC0lEQVR4XmNgGAUjDiQD8X8seCEQqwHxLyxy58A6SQRdQLwHXRAK0hkgBrOgS5ACjgNxAbogFKxngFhANuAF4t9ArIwuAQQcQPyZgUILghhwG+DHgAh7ssE9BogBDljwY6jcdJBCcoAOA24XijEg5MLR5EAgA4iL0AXRAShiQQacRZcAggQGhAX8qFIMlQwQ381AE8cAmxkgBkxClwCCOQwQuaPoElBwBohnogsiA3Yg/soAMSQCTQ4EHjFA5BrRJaCAoAWgzAUy4Bq6BBTAgocTXQIKTjPgCCJ1BoRmZAwCzED8EYscTB4ZgHwwC12QmoAuFsxGF6QWAKUwUPECKkZ2A3EZqvQoGNYAAKyrTs51SCqJAAAAAElFTkSuQmCC>

[image8]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABgAAAAZCAYAAAArK+5dAAABJ0lEQVR4XmNgGAUjDiQD8X8seCEQqwHxLyxy58A6SQRdQLwHXRAK0hkgBrOgS5ACjgNxAbogFKxngFhANuAF4t9ArIwuAQQcQPyZgUILghhwG+DHgAh7ssE9BogBDljwY6jcdJBCcoAOA24XijEg5MLR5OSA+CgQHwPiJDQ5FACKWJABZ9ElgCCBAWEBP5I4JxCvhbJBhoPkYxHSqGAzA0TBJHQJIJjDAJEDuRQZgHxzDYl/GYgvIPHhgB2IvzJADIlAkwOBRwwQuUY0cQ+oOAwcBuKXSHw4AGUukEJk1yADWPCAggQXaGeAONIEWVCdAaEZGYMAMxB/xCKH7GIYsAHiZ0BsiS5BLQDyuR66ILUAFxDbIvEXI7EpBrCkiYwno6gYBcMbAADwZlQROZ1kUAAAAABJRU5ErkJggg==>