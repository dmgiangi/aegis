# **Collaborative Research Report: Implementation-Oriented Generation Contract for SignalSignature V1**

## **1\. Architectural Convergence and Baseline Assessment**

The shared objective of this research is the stabilization of an implementation-oriented generation contract for SignalSignature v1. The focus is explicitly restricted to the transition from a canonical domain shape to a bounded, deterministically generated technical artifact. The proposing team has successfully established a highly defensible boundary by restricting topology to neighborhood-based models and rejecting exact-path or full-graph equivalence. This report works from that established model, refining the underspecified areas of the generation pipeline, delineating the boundaries of the Observational Bounded Context, and proposing a definitive, actionable generation contract.

### **1.1 Distinction Between Canonical Domain Shape and Generation Contract**

To ensure absolute clarity, a rigid distinction must be drawn between the canonical domain shape and the implementation-oriented generation contract. The domain shape represents the structural schema—the specific data fields, types, and hierarchical relationships that constitute the final SignalSignature object (e.g., the presence of wl\_hash\_0, interaction.type, and deviation.type). It is the "what" of the architecture.

Conversely, the implementation-oriented generation contract is the "how." It is the precise, deterministic sequence of operations, algorithms, and topological transformations required to derive that domain object from a raw, distributed telemetry stream. A robust domain shape is entirely useless if the generation contract allowing systems to populate it is non-deterministic, highly sensitive to string formatting, or susceptible to race conditions. The proposing team has closed the domain shape; this report defines the contract.

### **1.2 Validated and Preserved Architectural Decisions**

The following elements from the current direction exhibit profound architectural soundness. They represent strong prior reasoning and must be fully preserved as the unshakeable foundation for the V1 contract:

* **Neighborhood-Based Topology over Exact-Path Equivalence:** The decision to abandon exact-path equality in favor of localized, neighborhood-based equivalence is correct and must be preserved. Exact-path models in distributed microservice architectures inevitably lead to state explosion. Transient retries, asynchronous fan-outs, probabilistic routing, and minor orchestration variations create a virtually infinite number of unique trace paths.1 Neighborhoods provide structural stability by anchoring the signature to localized interactions rather than brittle global traversals.  
* **The Tripartite Hash Structure (wl\_hash\_0, wl\_hash\_1, wl\_hash\_2):** Utilizing the Weisfeiler-Lehman (WL) graph kernel methodology for distinct depth iterations provides an exceptionally scalable grading scale for similarity.3 It enables downstream systems to match exact local contexts without requiring full-graph isomorphism, which is computationally expensive and operationally fragile.5  
* **Versioned, Deterministic Graph Reduction:** The commitment to treating normalization as a logical projection governed by explicit, versioned rules prevents the silent corruption of observability data. Heuristic or machine-learning-based graph reductions are appropriately relegated to non-goals for V1, as they introduce probabilistic variance into what must be a deterministic signature.7  
* **Decoupling Logs from Topology:** Establishing that V1 does not use "Log-to-Topology Projection" is a critical architectural safeguard. While logs are rich in semantic context, treating them as structural edges introduces unacceptable non-determinism into the dependency graph due to their unstructured nature and asynchronous delivery pipelines.8

### **1.3 Underspecified and Fragile Assumptions**

While the domain shape is mature, the implementation pathway contains several areas that remain either underspecified or conceptually fragile. Left unresolved, these will cause contract-breaking behaviors in production environments.

* **Node Label Generation Mechanics:** The contract assumes that a node can be hashed to form wl\_hash\_0, but it fails to define the exact string, byte-array composition, or cardinality of the node's initial label before neighborhood hashing begins. If two services use slightly different instrumentation labeling schemes (e.g., payment-service vs. PaymentService), the initial hashes will diverge permanently, corrupting all subsequent neighborhood iterations.10  
* **Placeholder Injection Rules for Sparse Observation:** The assumption that wl\_hash\_1 can be "placeholder-aware" under degraded observation is conceptually promising but implementationally hazardous. Uncontrolled imputation of missing data forces anomalous instances into "pseudo-normal" clusters, creating cross-modal interference that suppresses actual diagnostic signals.12 A rigorous, deterministic mechanism for representing missing data must be defined.  
* **Operational Definition of the Bounded Context:** The boundary between what constitutes "pre-conditioning" (cleaning and normalizing telemetry) and the actual "generation contract" (computing the signature) remains too porous. This ambiguity will lead to duplicated logic across edge agents and stream processors, resulting in distributed state misalignment.13  
* **Log-Derived Signal Authority:** The exact mechanism by which logs "contribute semantically" to interaction.type and deviation.type is dangerously vague. If logs are evaluated out-of-band and merged with trace data asynchronously, the generation contract loses its determinism due to race conditions.15

## ---

**2\. The Observational Bounded Context and Pre-Conditioning Boundaries**

To achieve a strictly deterministic generation contract, a rigid boundary must be drawn between the systems responsible for cleaning and preparing telemetry (Pre-Conditioning) and the system executing the contract (The Observational Bounded Context). The generation contract must operate under the assumption that it receives pristine, standardized, and correlated data. If the contract is forced to handle raw, malformed telemetry, its cyclomatic complexity will explode, and determinism will be lost.

### **2.1 Outside the Observational Bounded Context (Pre-Conditioning)**

Pre-conditioning encompasses all operations that mutate, sanitize, enrich, or aggregate raw telemetry before it is evaluated for signature generation. This logic strictly belongs in edge collectors (e.g., OpenTelemetry Collectors, Observability Pipelines) or dedicated stream-processing enrichment jobs prior to the signature generation phase.13 The generation contract expects the output of this phase to be normalized and immutable.

The following operations must remain explicitly **outside** the generation contract:

* **PII and Sensitive Data Redaction:** Masking user IDs, cryptographic tokens, or financial data must occur at the edge. The generation contract must not contain regular expressions or logic for identifying sensitive data.  
* **Unified Service Tagging and Nomenclature Normalization:** Standardizing resource attributes across disparate infrastructure environments is a pre-conditioning requirement. For example, mapping Kubernetes-specific tags (k8s.deployment.name) or cloud-provider tags to the canonical OpenTelemetry service.name attribute.10 The contract assumes service.name is already authoritative.  
* **Conditioned Log-to-Metric/Event Extraction:** The derivation of structured signals from unstructured text logs (e.g., extracting an OutOfMemoryError from a Java stack trace to create a structured event attribute) is a heavy text-processing operation.15 The generation contract must consume these as pre-parsed, standard attributes on the span or metric, not as raw log streams.20  
* **Trace Context Propagation Enforcement:** Ensuring that trace\_id and span\_id are correctly injected into distributed payloads and logs. The generation contract assumes this correlation has already been enforced by the infrastructure layer and operates purely on the provided graph edges.19

### **2.2 Inside the Observational Bounded Context (The V1 Contract)**

The Observational Bounded Context begins the exact moment a complete (or definitively fragmented, timed-out) telemetry window is sealed and handed to the signature generation engine. The system inside this boundary takes the pre-conditioned graph and applies the deterministic generation rules without any further external data lookups.

The following operations must reside **strictly inside** the generation contract:

* **Node Label Synthesis:** The deterministic construction of the byte-array that defines a node's baseline identity, utilizing a strict subset of standardized telemetry attributes.  
* **Graph Reduction Rule Application:** The execution of the explicit, versioned catalog that collapses intermediaries (e.g., sidecars, load balancers) to extract the core business logic topology.  
* **Weisfeiler-Lehman Hash Computation:** The multi-stage, iterative hashing algorithm yielding wl\_hash\_0, wl\_hash\_1, and wl\_hash\_2.  
* **Semantic Attribute Derivation:** The final, rules-based mapping of normalized telemetry into the canonical interaction.type and deviation.type enumerations.  
* **Signature Version Tagging:** The attachment of the signatureGenerationVersion to the final output object, signaling the specific rule catalog and algorithmic implementation used to derive the hashes.

## ---

**3\. Node Label Synthesis and Semantic Derivation**

Before a neighborhood hash can be computed, every node (and relevant edge) must be assigned a deterministic baseline label. If this baseline label varies due to unpredictable metadata (e.g., timestamp injection, host IP addresses, or dynamic request payloads), the graph hashing algorithm will fail to recognize identical topological structures. The generation contract must construct this label using a minimal, strictly standardized subset of OpenTelemetry Semantic Conventions.11

### **3.1 Minimal Data Required for Topology Levels**

To compute the topology levels consistently across highly heterogeneous microservice environments, the generation pipeline requires a rigidly enforced baseline tuple for every node. Relying on arbitrary, high-cardinality tags guarantees hash fragmentation. The minimal data requirement for a node label in V1 is defined by the following structured tuple:

![][image1]  
Notice that dynamic data—such as latency, instance IDs, container IPs, and raw error messages—are explicitly excluded from the base node label to preserve topological grouping.

### **3.2 Deriving interaction.type In-Stream**

The interaction.type is not natively provided as a single string by standard telemetry; rather, it must be derived from a combination of OpenTelemetry span attributes and span kinds in-stream.10 This derivation translates low-level network protocols into a taxonomy of microservice interaction patterns.23

The generation contract mandates the following mapping rules to compute the interaction.type:

| Derived interaction.type | Required Telemetry Attributes (OpenTelemetry Semantics) | Structural Meaning |
| :---- | :---- | :---- |
| HTTP\_SERVER | span.kind \= SERVER, url.scheme exists, http.request.method exists | Inbound synchronous REST/GraphQL API request.22 |
| HTTP\_CLIENT | span.kind \= CLIENT, url.scheme exists, server.address exists | Outbound synchronous HTTP API call.11 |
| RPC\_SERVER | span.kind \= SERVER, rpc.system exists (e.g., grpc, thrift) | Inbound synchronous Remote Procedure Call. |
| RPC\_CLIENT | span.kind \= CLIENT, rpc.system exists | Outbound synchronous Remote Procedure Call. |
| MESSAGING\_PUBLISH | span.kind \= PRODUCER, messaging.system exists (e.g., kafka) | Asynchronous fire-and-forget or queue dispatch.25 |
| MESSAGING\_CONSUME | span.kind \= CONSUMER, messaging.system exists | Asynchronous queue pull or stream subscription.25 |
| DATASTORE\_QUERY | span.kind \= CLIENT, db.system exists (e.g., postgresql, redis) | Synchronous state execution (SQL, NoSQL, Cache).11 |
| INTERNAL\_COMPUTATION | span.kind \= INTERNAL | In-process execution logic without external I/O. |

### **3.3 Deriving deviation.type In-Stream**

Similarly, the deviation.type distills the operational state of the node into a low-cardinality categorization. The generation contract must explicitly forbid the hashing of raw error messages or stack traces into the base node label, as these frequently contain high-cardinality data (e.g., timestamped exception strings, unique pointer addresses) that will break the Weisfeiler-Lehman isomorphism test.26

The generation contract mandates the following mapping rules to compute the deviation.type:

| Derived deviation.type | Required Telemetry Attributes | Definition |
| :---- | :---- | :---- |
| NORMAL | error.type is null, http.status\_code \< 400 | Expected operational execution without anomalies. |
| DEGRADED\_4XX | http.status\_code \>= 400 AND \< 500 | Client-side logical error, invalid payload, or misconfiguration. |
| DEGRADED\_5XX | http.status\_code \>= 500 | Server-side execution failure or internal crash. |
| FAULT\_EXCEPTION | error.type exists, exception.type exists | Code-level crash, unhandled exception, or panic.26 |
| FAULT\_TIMEOUT | error.type \= timeout OR conditioned attribute indicates timeout | Network partition or upstream processing delay exceeding thresholds.27 |

### **3.4 The Role of Conditioned Log-Derived Signals**

A critical mandate for the V1 contract is clarifying the technically sound role of log-derived signals. Logs are inherently unstructured, high-volume, and frequently suffer from asynchronous delivery delays.8 If the generation contract attempts to use raw log streams to discover hidden topology or construct structural edges, the architecture will inevitably collapse under race conditions and distributed state misalignment.

Therefore, the role of log-derived signals within this contract is strictly confined to **attribute enrichment for deviation states**.15

The pre-conditioning pipeline (e.g., a Log-to-Metrics processor or an OpenTelemetry Collector log-bridge) is responsible for parsing the text logs, extracting critical state indicators (e.g., java.lang.OutOfMemoryError), and attaching them as structured metadata attributes (e.g., exception.type) directly to the corresponding distributed trace span.18

Once inside the generation contract, the pipeline evaluates the span object. If the span contains the exception.type attribute (which was derived previously from a log), the contract categorizes the deviation.type as FAULT\_EXCEPTION. The generation contract itself never accesses a log file, never executes a regular expression against unstructured text, and never utilizes a log to draw an edge between two microservices. The log's semantic value is securely ported into the domain via standardized span attributes.19

## ---

**4\. Deterministic Graph Reduction Strategy**

Modern microservice topologies are saturated with operational intermediaries: service mesh sidecars (e.g., Envoy, Linkerd), API gateways (e.g., Kong, Istio Ingress), cloud load balancers (e.g., ALB), and managed message brokers.29 These components are crucial for traffic management, but they obscure the underlying business logic graph.

If these intermediaries are hashed directly into the Weisfeiler-Lehman signature, the signature becomes unacceptably brittle. A minor infrastructure update—such as shifting from a local Envoy sidecar to a global load balancer—would fundamentally alter the graph structure and break the wl\_hash\_1 signature, despite the core microservice business logic remaining identical.33

To preserve the utility of the signature across infrastructure variations, the generation contract must employ a deterministic graph reduction catalog.

### **4.1 Candidates for Reduction in V1**

The following categories of intermediaries are realistic and necessary candidates for topological reduction in V1:

1. **Service Mesh Sidecars:** Deployed alongside application containers, sidecars (e.g., Envoy) intercept all inbound and outbound traffic, generating span.kind=CLIENT and span.kind=SERVER spans that artificially duplicate the application's native spans.33 These must be collapsed to prevent structural bloat.  
2. **API Gateways & Ingress Controllers:** Components that act as the boundary entry point (e.g., Nginx, HAProxy) often route traffic without altering the semantic payload.30 Depending on the organizational need, these can be reduced to streamline the graph.  
3. **L7 Load Balancers:** Cloud-provider application load balancers that inject trace headers but serve no distinct business logic domain.35  
4. **Transparent Messaging Queues:** Message brokers (e.g., Kafka, Amazon SQS) facilitate asynchronous handoffs.36 However, unlike proxies, they represent a temporal and durability boundary and must be handled with specific retention rules rather than blind reduction.

### **4.2 Deterministic Reduction Execution**

Graph reduction is permitted *only* through explicit, deterministic, versioned rules.7 The reduction phase must occur *after* the initial data normalization but strictly *before* the node label synthesis and Weisfeiler-Lehman hashing.

The reduction algorithm operates as a topological edge-collapse mechanism. When a node is targeted for reduction based on the rule catalog, its incoming edges are directly grafted onto its downstream target, and the intermediary node is permanently excised from the computation graph.

**V1 Contract Reduction Ruleset (Catalog Version 1.0):**

* **Rule R1 (Sidecar Collapse):**  
  * *Condition:* IF node A calls node B, AND node B possesses the attribute telemetry.sdk.name \= envoy (or equivalent sidecar identifier), AND node B forwards traffic to node C where node A and node C share the identical host.name or k8s.pod.id attribute.  
  * *Action:* Collapse node B. Graft the directed edge from A directly to C.  
* **Rule R2 (Ingress Pass-through):**  
  * *Condition:* IF node A is identified as an Ingress Gateway (service.name \= istio-ingressgateway), AND A performs no data transformation (evident by identical payload signatures or specific routing tags), AND A maintains exactly one downstream edge to node B within the current trace context.  
  * *Action:* Retain node A as a boundary marker, but assign it a special interaction.type \= PASSTHROUGH so downstream analytics can filter it, effectively preserving the root context without polluting the core business logic topology.  
* **Rule R3 (Asynchronous Linkage Retention):**  
  * *Condition:* IF node A is a PRODUCER writing to queue Q, AND node B is a CONSUMER reading from queue Q.25  
  * *Action:* Retain Q as a shared conceptual node representing the broker, mapping the topology as ![][image2]. Do not collapse the queue, as it represents a critical temporal boundary that fundamentally alters the nature of the transaction.36

These rules must be maintained in a static, version-controlled reduction catalog. If, in the future, Rule R1 is modified to include a new type of proxy (e.g., an eBPF-based transparent proxy 37), the signatureGenerationVersion must be explicitly incremented, as it alters the resulting topology.

## ---

**5\. Candidate Implementation Strategies for Generation**

The core computational challenge of the generation contract is calculating wl\_hash\_0, wl\_hash\_1, and optionally wl\_hash\_2 securely, rapidly, and with absolute determinism across distributed nodes. The Weisfeiler-Lehman (WL) algorithm operates by iteratively updating node labels through the aggregation of the multiset of adjacent node labels.3

Four implementation strategies have been evaluated for the V1 Generation Contract. They are ranked below from weakest to strongest based on the stringent requirements of distributed systems observability.

### **5.1 Strategy A: Probabilistic Locality-Sensitive Hashing (LSH) WL (Weakest)**

This strategy is frequently utilized in binary function analysis and malware detection, where exact matching is impossible due to compilation variations.38

* **Mechanism:** Represents a node's topological neighborhood as a high-dimensional "bag-of-words" vector. It employs random hyperplanes to partition the space, allowing nodes with *similar* but not completely identical neighborhoods to generate the exact same hash.38  
* **Pros:** Highly resilient to minor instrumentation variations, missing tags, or trivial structural mutations.  
* **Cons:** Radically non-deterministic for architectural contracts. It intentionally introduces uncontrolled collisions (false positives). The "pseudo-normal" masking effect makes it entirely unsuited for precise observability contracts where exact topologies must be tracked and versioned.12

### **5.2 Strategy B: Condensation Merkle Hashing via SCC DFS (Weak)**

An algorithm designed specifically for hashing directed graphs containing complex cyclic dependencies.40

* **Mechanism:** Decomposes the directed graph into Strongly Connected Components (SCCs), creates an acyclic condensation graph, and processes a Merkle-tree hash from the leaf nodes upward to the root.40  
* **Pros:** Handles deep cyclic dependencies flawlessly and provides a mathematically perfect global hash for the entire directed graph structure.  
* **Cons:** Overly complex and computationally heavy for localized neighborhood hashing. wl\_hash\_1 and wl\_hash\_2 are intentionally constrained depth bounds, making global SCC condensation unnecessary, computationally wasteful, and counterproductive to the goal of isolated neighborhood evaluation.

### **5.3 Strategy C: Standard String Concatenation WL (Strong)**

This is the traditional, academic implementation of the 1-WL test, often found in libraries like NetworkX.3

* **Mechanism:** For the first iteration, the algorithm collects the string labels of a node's immediate neighbors, sorts them lexicographically, concatenates them into a single long string along with the node's own label, and hashes the resulting string using an algorithm like SHA-256.41  
* **Pros:** Highly established, extensively documented, and mathematically proven to guarantee non-isomorphism in structural matching.4  
* **Cons:** Naive string concatenation is memory intensive at scale. More critically, it is highly sensitive to serialization formats, character encoding variations (e.g., UTF-8 vs. ASCII), and minor parsing errors, which can introduce frustratingly opaque hash divergences across different language runtimes (e.g., Go vs. Java agents).

### **5.4 Strategy D: Structurally-Typed Multiset WL with BLAKE2b (Strongest)**

A high-performance variant optimized specifically for the strict demands of distributed systems, big data pipelines, and byte-level determinism.5

* **Mechanism:** Instead of raw string concatenation, the initial node labels and the subsequent neighbor multisets are encoded into a strictly ordered, language-agnostic binary format (such as Protocol Buffers or a rigid byte array). The multiset is sorted at the byte level, and the aggregation is hashed using the BLAKE2b cryptographic hash function.3  
* **Pros:** BLAKE2b significantly outperforms SHA-256 in software implementations, which is crucial for telemetry pipelines processing millions of spans per second.42 Binary sorting completely eliminates string encoding edge-cases. Furthermore, BLAKE2b supports variable digest sizes, allowing the contract to mandate a highly compact 16-byte output 3, vastly reducing database storage costs compared to standard 32-byte SHA-256 hashes.  
* **Cons:** Requires strict adherence to byte-ordering protocols across all generating agents, demanding rigorous unit testing during the implementation phase.

## ---

**6\. Primary V1 Recommendation and Generation Pipeline**

**Recommendation:** The generation contract must adopt **Strategy D: Structurally-Typed Multiset WL with BLAKE2b** as the canonical implementation mechanism.

This represents an **incremental refinement** of the proposing team's current direction, shifting it from conceptual mathematics to a highly performant, byte-deterministic operational protocol. The selection of BLAKE2b over SHA-256 is a pivotal technical choice; it provides superior throughput, built-in resistance to length extension attacks, and a 16-byte digest optimal for UUID-style database indexing.43

### **6.1 Step-by-Step Generation Pipeline**

The generation contract dictates the following rigid sequence of operations once a telemetry window is locked inside the Observational Bounded Context:

**Step 1: Graph Reduction Application**

* Ingest the raw, pre-conditioned distributed trace graph.  
* Apply the versioned Graph Reduction Catalog (e.g., Rules R1, R2, R3).  
* Mutate the edges to bypass the reduced intermediaries. Nodes removed in this step are discarded and do not participate in any subsequent hashing iterations.

**Step 2: Node Label Initialization (Iteration 0\)**

* For every remaining node ![][image3] in the graph, extract the minimal required tuple: \[service.name, interaction.type, deviation.type\].  
* Serialize the tuple into a strict byte array using a predefined delimiter (e.g., 0x00).  
* Hash the byte array using BLAKE2b (configured for a 16-byte output digest).  
* The resulting 16-byte hex string is ![][image4]. This value is explicitly exposed in the domain shape as **wl\_hash\_0**.

**Step 3: Neighborhood Aggregation (Iteration 1\)**

* For every node ![][image3], identify the set of all adjacent downstream nodes ![][image5].  
* Gather the ![][image6] hashes of all nodes in ![][image5] to form the multiset ![][image7].  
* Sort ![][image7] using a strict lexicographical byte-level sort. (Sorting is mathematically mandatory to guarantee permutation invariance and ensure the hash is independent of the order in which telemetry arrived).4  
* Serialize the concatenation of the node's own hash ![][image4] and the sorted multiset ![][image7] into a new byte array.  
* Hash the resulting array using BLAKE2b-16.  
* The resulting 16-byte hex string is ![][image8]. This is explicitly exposed in the domain shape as **wl\_hash\_1**.

**Step 4: Extended Neighborhood Aggregation (Iteration 2 \- Optional but Canonical)**

* Repeat the logic of Step 3, but this time use the ![][image9] hashes of the neighboring nodes to form the new multiset ![][image10].  
* Combine ![][image4] with the sorted multiset ![][image10], and hash via BLAKE2b-16 to produce ![][image11].  
* This is exposed as **wl\_hash\_2**, successfully capturing the topological structure of the neighbors' neighbors, providing a wider radius of situational awareness.

**Step 5: Signature Assembly**

* Construct the final SignalSignature domain object comprising the newly derived hashes (wl\_hash\_0, wl\_hash\_1, wl\_hash\_2), the semantic types (interaction.type, deviation.type), and append the hardcoded signatureGenerationVersion defining this exact procedural execution.

## ---

**7\. Sparse Observation and Deterministic Placeholders**

A pervasive operational risk in distributed systems observability is fragmented telemetry. A parent service may emit a trace indicating an outbound call, but the child service drops the corresponding span due to aggressive sampling algorithms, network failures, or simply lacking instrumentation.45

The proposing team correctly identified that wl\_hash\_1 must be "placeholder-aware" under degraded observation. However, naive data imputation (e.g., substituting an empty node, a zero-value hash, or utilizing statistical mean-filling) is a critical contract violation. It forces anomalous, broken trace instances to map mathematically into healthy, normal clusters—a systemic failure termed "pseudo-normal signal interference".12

### **7.1 The Structural Null Generation Strategy**

To incorporate deterministic placeholders without producing uncontrolled collisions, the generation contract must utilize **Structural Nulls**. A Structural Null is a specifically crafted, hardcoded node label that explicitly identifies the precise *type* of missing data, ensuring it never collides with a valid operational state.47

When the telemetry data indicates a directed edge exists originating from node ![][image12], but the target node ![][image13] is unobservable, the generation contract executes the following logic:

1. **Contextual Assessment:** Determine the root cause of the missing node ![][image13] by evaluating the available attributes on node ![][image12]'s outbound span.  
   * Did ![][image12] log a network timeout before ![][image13] could respond?  
   * Is ![][image13] a known, uninstrumented third-party SaaS API?  
   * Was ![][image13]'s telemetry likely dropped due to infrastructure sampling?  
2. **Structural Null Assignment:** Instead of an empty label or skipping the node, instantiate a virtual node ![][image14] with a specifically reserved service.name and corresponding deviation.type.  
   * *External API Call:* \`\`  
   * *Timeout Failure:* \`\`  
3. **Hash Participation:** Hash the tuple for ![][image14] into ![][image15] exactly as if it were a normal, healthy node. During the Iteration 1 aggregation phase for node ![][image12], this placeholder hash becomes a deterministic participant in ![][image12]'s downstream multiset.

**The Accepted Tradeoff:** By adopting Structural Nulls, the proposing team accepts a fundamental reality: a microservice topology with dropped telemetry will inevitably yield a *different* wl\_hash\_1 than a topologically identical interaction with perfect telemetry. This is not a flaw; it is the correct, intended behavior. A degraded observation represents a distinct operational reality from a complete observation. Attempting to artificially bridge them at the hash generation level destroys the mathematical integrity of the signature.49 Downstream analytics platforms must handle the correlation of degraded vs. healthy hashes; the generation contract must only guarantee that the degradation is tracked deterministically.

## ---

**8\. Operational Boundaries, Artifacts, and Versioning**

To maintain strict auditability and ensure cross-team alignment, the generation contract relies heavily on tightly controlled operational boundaries, explicitly published auxiliary artifacts, and strict semantic versioning rules.

### **8.1 Triggers for signatureGenerationVersion Changes**

The signatureGenerationVersion is the anchor of trust for all downstream systems and machine learning models.50 If a downstream anomaly detection system relies on a signature baseline, it must be explicitly notified if the underlying calculation logic has shifted.

The version tag (e.g., v1.0.0) must be treated as immutable data. It should follow strict semantic versioning principles, triggered exclusively by the following implementation-contract changes:

| Change Category | Trigger Threshold | Version Impact |
| :---- | :---- | :---- |
| **Hashing Algorithm** | Switching from BLAKE2b to another algorithm (e.g., SHA-3), or altering the digest output byte length.52 | **Major Release** (v2.0.0) \- All previous historical hashes are invalidated. |
| **WL Iteration Logic** | Modifying how multisets are sorted, concatenated, padded, or how iterations are chained.3 | **Major Release** (v2.0.0) \- The fundamental structural generation math is altered. |
| **Reduction Rule Catalog** | Adding, modifying, or removing a topological reduction rule (e.g., adding logic to collapse a newly deployed database proxy type). | **Minor Release** (v1.1.0) \- Existing hashes may shift based on new proxy collapses, but the underlying mathematics remains valid. |
| **Placeholder Semantics** | Introducing a new Structural Null classification to better describe a specific type of missing data. | **Minor Release** (v1.1.0) \- Expands the vocabulary without invalidating existing successful traces. |
| **OTel Semantic Mapping** | Updating the mapping table to route a newly introduced OpenTelemetry attribute to an existing interaction.type.10 | **Patch Release** (v1.0.1) \- Non-breaking telemetry enhancement; expands capture scope. |

### **8.2 Implementation Artifacts**

The generation contract cannot exist merely as compiled source code buried in an agent. To be auditable, evolvable, and deployable across diverse infrastructure (e.g., Go-based collectors, Python-based analytics), it must be accompanied by the following static implementation artifacts 50:

1. **Reduction Rule Catalog (JSON/YAML):** A centrally managed, machine-readable definition of all active graph reduction rules, detailing the exact match parameters and collapse logic for every supported intermediary.  
2. **Semantic Mapping Matrix:** A static configuration table mapping the vast, evolving landscape of OpenTelemetry Semantic Conventions (e.g., rpc.system, http.status\_code, messaging.operation) directly to the canonical V1 interaction.type and deviation.type enumerations.11  
3. **Structural Null Vocabulary Registry:** A documented, public registry of all reserved string prefixes (e.g., \_\_UNINSTRUMENTED\_\_, \_\_DROPPED\_TELEMETRY\_\_) used exclusively for degraded observation placeholders.  
4. **Reference Implementation Test Suite:** A suite of synthetic, JSON-formatted graph payloads demonstrating the exact expected 16-byte BLAKE2b hash outputs for known edge cases (e.g., deep cyclic dependencies, Structural Null injections, proxy reduction bypasses). This ensures that any team building a compatible generator can mathematically verify their implementation against the contract.

## ---

**9\. Failure Modes, Contract Exclusions, and Open Horizons**

To fiercely protect the scope and reliability of the V1 contract, certain methodologies must be explicitly identified and rejected, even if they appear theoretically attractive. Concurrently, areas that require further research before V2 can be cataloged.

### **9.1 Main Failure Modes and Operational Risks**

Even with a mathematically sound contract, operational execution at the edge introduces specific risks that must be actively monitored 37:

* **Failure Mode 1: High-Cardinality State Explosion in wl\_hash\_0:** If dynamic parameters (e.g., REST path variables like /users/1234 instead of parameterized routes like /users/{id}) are accidentally permitted to bleed into the service.name or interaction.type extraction, the initial node label will be unique for every single HTTP request. This defeats the purpose of structural signatures. **Mitigation:** The pre-conditioning pipeline must guarantee strict URL parameter normalization before the generation contract ingests the data.10  
* **Failure Mode 2: Multi-Threading Non-Determinism:** If the array of neighbor hashes (![][image7]) is not strictly and consistently sorted using a deterministic, byte-level lexicographical algorithm, the exact same topological graph will produce varying hashes across different runtime architectures or multi-threaded executions. **Mitigation:** Enforce strict byte-level sorting of multisets prior to BLAKE2b ingestion in all software implementations.41  
* **Failure Mode 3: Clock Skew Causality Inversion:** If distributed system clocks are highly skewed, timestamp-based parent-child span relationships may appear inverted, causing the graph reduction engine to collapse topological edges backward. **Mitigation:** The contract must rely exclusively on deterministic span\_id and parent\_span\_id linkages to determine directionality, entirely ignoring temporal timestamps for structural edge construction.19

### **9.2 Explicitly NOT to be Implemented in V1**

The following elements must remain explicitly excluded from the V1 Generation Contract to prevent scope creep and fragility:

1. **ML-Based Imputation or Heuristic Node Inference:** Utilizing deep learning, structure-attribute transformers (SAT), or statistical approximation to "guess" missing topology nodes.47 V1 must remain strictly deterministic. If a node is missing, it receives a Structural Null. It is never probabilistically guessed.  
2. **Global Full-Graph Hashing (wl\_hash\_infinity or Condensation Graphs):** Attempting to hash the entire distributed trace into a single universal signature. This approach scales poorly, introduces massive fragility (a single dropped span at the edge invalidates the whole trace), and provides extremely low utility for localized root-cause analysis.40  
3. **Payload-Derived Signatures:** Including the actual data payload (e.g., the JSON body of an HTTP POST request or SQL query text) in the hash. This creates infinite cardinality, breaches data privacy boundaries, and violates the definition of a topological signature.  
4. **Log-to-Topology Edge Creation:** Constructing structural graph edges based on sequential text logs rather than explicit trace context linkages.

### **9.3 Acceptable vs. Contract-Breaking Collision Behavior**

* **Acceptable Collision:** Two structurally identical neighborhood subgraphs belonging to completely different enterprise applications (e.g., a simple API calling a database) result in the exact same wl\_hash\_1. This is an acceptable and correct collision; the Weisfeiler-Lehman algorithm determines structural isomorphism, not global uniqueness.4 Global uniqueness is achieved downstream by pairing the topological hash with the specific service.name and the overarching trace ID.  
* **Contract-Breaking Collision:** A neighborhood executing a successful database commit generates the exact same wl\_hash\_1 as a neighborhood where the database connection timed out, because the deviation.type was not properly integrated into the Iteration 0 baseline label. This invalidates the operational utility of the signature, masks failures, and fundamentally violates the contract.

### **9.4 Areas for Future Investigation (Post-V1)**

While the V1 contract is now closure-ready and implementable, the following areas remain explicitly open for future research by the joint teams:

1. **Dynamic Iteration Depth Adjustments:** Investigating whether the depth of the WL algorithm (transitioning to wl\_hash\_3 or higher) could be dynamically triggered based on the specific density of the microservice cluster. Highly dense meshes may require higher iterations to find distinguishability compared to simple fan-out topologies.57  
2. **Continuous Subgraph Kernels and Embeddings:** Exploring the transition from discrete cryptographic hashes to continuous vector spaces (Reproducing Kernel Hilbert Spaces) for similarity grading.38 While V1 demands discrete hashes for exact, deterministic matching, future V2 systems might benefit from continuous vector embeddings that allow for "fuzzy" similarity matching of degraded graphs.58  
3. **Automated Reduction Rule Discovery:** Researching offline analytical systems that can process massive trace volumes to automatically suggest new graph reduction rules (e.g., identifying uncataloged transparent proxies based on consistent pass-through latency patterns).60 These discovered rules would then be reviewed by engineers and appended to future versioned catalogs.

By adopting this rigorously defined implementation-oriented generation contract—anchored by structurally-typed BLAKE2b hashing, deterministic graph reduction, the utilization of Structural Nulls, and strict separation from pre-conditioning pipelines—the collaborative teams will successfully transition the canonical domain shape into a highly performant, auditable, and resilient architectural artifact ready for production deployment.

#### **Bibliografia**

1. CRISP: Critical Path Analysis for Microservice Architectures \- Uber, accesso eseguito il giorno aprile 12, 2026, [https://www.uber.com/us/en/blog/crisp-critical-path-analysis-for-microservice-architectures/](https://www.uber.com/us/en/blog/crisp-critical-path-analysis-for-microservice-architectures/)  
2. Joint Deployment and Request Routing for Microservice Call Graphs in Data Centers, accesso eseguito il giorno aprile 12, 2026, [https://www.computer.org/csdl/journal/td/2023/11/10247200/1Qmh3yX23dK](https://www.computer.org/csdl/journal/td/2023/11/10247200/1Qmh3yX23dK)  
3. weisfeiler\_lehman\_graph\_hash — NetworkX 3.6.1 documentation, accesso eseguito il giorno aprile 12, 2026, [https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph\_hashing.weisfeiler\_lehman\_graph\_hash.html](https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph_hashing.weisfeiler_lehman_graph_hash.html)  
4. Weisfeiler and Leman go Machine Learning: The Story so far, accesso eseguito il giorno aprile 12, 2026, [http://jmlr.org/papers/volume24/22-0240/22-0240.pdf](http://jmlr.org/papers/volume24/22-0240/22-0240.pdf)  
5. Weisfeiler-Lehman Graph Kernels \- Journal of Machine Learning Research, accesso eseguito il giorno aprile 12, 2026, [https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf](https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf)  
6. The Weisfeiler-Lehman Isomorphism Test \- David Bieber, accesso eseguito il giorno aprile 12, 2026, [https://davidbieber.com/post/2019-05-10-weisfeiler-lehman-isomorphism-test/](https://davidbieber.com/post/2019-05-10-weisfeiler-lehman-isomorphism-test/)  
7. USING TOPOLOGICAL FEATURES OF MICROSERVICE CALL GRAPHS TO PREDICT THE RESPONSE TIME VARIATION A THESIS SUBMITTED TO THE GRADUATE, accesso eseguito il giorno aprile 12, 2026, [https://open.metu.edu.tr/bitstream/handle/11511/108868/Baris\_Findik\_MSc\_Thesis.pdf](https://open.metu.edu.tr/bitstream/handle/11511/108868/Baris_Findik_MSc_Thesis.pdf)  
8. What is Cloud Logging? Meaning, Architecture, Examples, Use, accesso eseguito il giorno aprile 12, 2026, [https://devsecopsschool.com/blog/cloud-logging/](https://devsecopsschool.com/blog/cloud-logging/)  
9. Why would someone buy Sumo Logic if they already have New Relic or AppDynamics?, accesso eseguito il giorno aprile 12, 2026, [https://www.quora.com/Why-would-someone-buy-Sumo-Logic-if-they-already-have-New-Relic-or-AppDynamics](https://www.quora.com/Why-would-someone-buy-Sumo-Logic-if-they-already-have-New-Relic-or-AppDynamics)  
10. OpenTelemetry Semantic Conventions: An Explainer \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/otel-semantic-conventions-explainer](https://www.dash0.com/knowledge/otel-semantic-conventions-explainer)  
11. How to Use OpenTelemetry Semantic Conventions for Standardized Telemetry \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-07-opentelemetry-semantic-conventions/view](https://oneuptime.com/blog/post/2026-01-07-opentelemetry-semantic-conventions/view)  
12. Missing-Aware Multimodal Fusion for Unified Microservice Incident Management \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2603.25538v1](https://arxiv.org/html/2603.25538v1)  
13. Observability Pipelines \- Datadog Docs, accesso eseguito il giorno aprile 12, 2026, [https://docs.datadoghq.com/observability\_pipelines/](https://docs.datadoghq.com/observability_pipelines/)  
14. Best Practices for Scaling Observability Pipelines \- Datadog Docs, accesso eseguito il giorno aprile 12, 2026, [https://docs.datadoghq.com/observability\_pipelines/scaling\_and\_performance/best\_practices\_for\_scaling\_observability\_pipelines/](https://docs.datadoghq.com/observability_pipelines/scaling_and_performance/best_practices_for_scaling_observability_pipelines/)  
15. How to Use Logs-to-Metrics Pipelines in the OpenTelemetry Collector to Generate, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-02-06-logs-to-metrics-opentelemetry-collector/view](https://oneuptime.com/blog/post/2026-02-06-logs-to-metrics-opentelemetry-collector/view)  
16. OpenTelemetry Signals Overview: Logs vs Metrics vs Traces \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/logs-metrics-and-traces-observability](https://www.dash0.com/knowledge/logs-metrics-and-traces-observability)  
17. The complete guide to observability pipelines: Transform your telemetry strategy \- Chronosphere, accesso eseguito il giorno aprile 12, 2026, [https://chronosphere.io/learn/the-complete-guide-to-observability-pipelines-transform-your-telemetry-strategy/](https://chronosphere.io/learn/the-complete-guide-to-observability-pipelines-transform-your-telemetry-strategy/)  
18. OpenTelemetry Logs, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/concepts/signals/logs/](https://opentelemetry.io/docs/concepts/signals/logs/)  
19. Correlating OpenTelemetry Traces and Logs \- Datadog Docs, accesso eseguito il giorno aprile 12, 2026, [https://docs.datadoghq.com/tracing/other\_telemetry/connect\_logs\_and\_traces/opentelemetry/](https://docs.datadoghq.com/tracing/other_telemetry/connect_logs_and_traces/opentelemetry/)  
20. ClimateAgent: Multi-Agent Orchestration for Complex Cli- mate Data Science Workflows \- OpenReview, accesso eseguito il giorno aprile 12, 2026, [https://openreview.net/pdf/1592dff81b579eadf113bd4124a6fdd2677720a1.pdf](https://openreview.net/pdf/1592dff81b579eadf113bd4124a6fdd2677720a1.pdf)  
21. Semantic Conventions \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/concepts/semantic-conventions/](https://opentelemetry.io/docs/concepts/semantic-conventions/)  
22. How to Trace User Interactions in React with OpenTelemetry Spans \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-15-trace-react-user-interactions-opentelemetry/view](https://oneuptime.com/blog/post/2026-01-15-trace-react-user-interactions-opentelemetry/view)  
23. Microservices Observability: 3 Pillars and 6 Patterns \- Dash0, accesso eseguito il giorno aprile 12, 2026, [https://www.dash0.com/knowledge/microservices-observability](https://www.dash0.com/knowledge/microservices-observability)  
24. A taxonomy of microservice integration techniques \- DiVA portal, accesso eseguito il giorno aprile 12, 2026, [https://www.diva-portal.org/smash/get/diva2:1951764/FULLTEXT01.pdf](https://www.diva-portal.org/smash/get/diva2:1951764/FULLTEXT01.pdf)  
25. Semantic conventions for messaging spans \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/](https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/)  
26. Semantic conventions for exceptions \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/exceptions/](https://opentelemetry.io/docs/specs/semconv/exceptions/)  
27. Istio / Traffic Management, accesso eseguito il giorno aprile 12, 2026, [https://istio.io/latest/docs/concepts/traffic-management/](https://istio.io/latest/docs/concepts/traffic-management/)  
28. Observability in Distributed Systems: Logs, Metrics, and Traces | by Sruthi Sree Kumar | Big Data Processing | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/big-data-processing/observability-in-distributed-systems-logs-metrics-and-traces-ee260c60d697](https://medium.com/big-data-processing/observability-in-distributed-systems-logs-metrics-and-traces-ee260c60d697)  
29. Istio Ingress Gateway: The Basics and a Quick Tutorial | Solo.io, accesso eseguito il giorno aprile 12, 2026, [https://www.solo.io/topics/istio/istio-ingress-gateway](https://www.solo.io/topics/istio/istio-ingress-gateway)  
30. Sidecar Pattern vs. Ingress and Egress: Understanding the Differences | by anuj pandey, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@anujp2206/sidecar-pattern-vs-ingress-and-egress-understanding-the-differences-4abf6195ad91](https://medium.com/@anujp2206/sidecar-pattern-vs-ingress-and-egress-understanding-the-differences-4abf6195ad91)  
31. Kong Ingress Controller and Service Mesh: Setting up Ingress to Istio on Kubernetes, accesso eseguito il giorno aprile 12, 2026, [https://kubernetes.io/blog/2020/03/18/kong-ingress-controller-and-istio-service-mesh/](https://kubernetes.io/blog/2020/03/18/kong-ingress-controller-and-istio-service-mesh/)  
32. Sidecar Pattern: Enhancing Microservices with Ease | by Mohamed Hassan | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@m.hassan.def/sidecar-pattern-enhancing-microservices-with-ease-442ed6071654](https://medium.com/@m.hassan.def/sidecar-pattern-enhancing-microservices-with-ease-442ed6071654)  
33. Sidecar Pattern \- Azure Architecture Center | Microsoft Learn, accesso eseguito il giorno aprile 12, 2026, [https://learn.microsoft.com/en-us/azure/architecture/patterns/sidecar](https://learn.microsoft.com/en-us/azure/architecture/patterns/sidecar)  
34. Selecting a service mesh implementation for managing microservices \- Aaltodoc, accesso eseguito il giorno aprile 12, 2026, [https://aaltodoc.aalto.fi/bitstreams/d2afbb6b-e6ac-4f61-8358-2bc996248060/download](https://aaltodoc.aalto.fi/bitstreams/d2afbb6b-e6ac-4f61-8358-2bc996248060/download)  
35. Load Balancing in Microservices: How It Works, Algorithms, and Modern Best Practices, accesso eseguito il giorno aprile 12, 2026, [https://www.splunk.com/en\_us/blog/learn/microservices-load-balancing.html](https://www.splunk.com/en_us/blog/learn/microservices-load-balancing.html)  
36. Application integration patterns for microservices: Fan-out strategies | AWS Compute Blog, accesso eseguito il giorno aprile 12, 2026, [https://aws.amazon.com/blogs/compute/application-integration-patterns-for-microservices-fan-out-strategies/](https://aws.amazon.com/blogs/compute/application-integration-patterns-for-microservices-fan-out-strategies/)  
37. Bridging Observability and Security: A Graph-Based Arbitration and Adaptive Sensing Approach via eBPF \- IEEE Xplore, accesso eseguito il giorno aprile 12, 2026, [https://ieeexplore.ieee.org/iel8/6287639/11323511/11366217.pdf](https://ieeexplore.ieee.org/iel8/6287639/11323511/11366217.pdf)  
38. Weisfeiler-Lehman Graph Kernel for Binary Function Analysis ..., accesso eseguito il giorno aprile 12, 2026, [https://blog.quarkslab.com/weisfeiler-lehman-graph-kernel-for-binary-function-analysis.html](https://blog.quarkslab.com/weisfeiler-lehman-graph-kernel-for-binary-function-analysis.html)  
39. Complexity at Scale: A Quantitative Analysis of an Alibaba Microservice Deployment \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2504.13141v1](https://arxiv.org/html/2504.13141v1)  
40. Directed Graph Hashing, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/pdf/2002.06653](https://arxiv.org/pdf/2002.06653)  
41. A. Weisfeiler-Lehman Test B. Proofs of Theorems, accesso eseguito il giorno aprile 12, 2026, [http://proceedings.mlr.press/v139/balcilar21a/balcilar21a-supp.pdf](http://proceedings.mlr.press/v139/balcilar21a/balcilar21a-supp.pdf)  
42. SHA-256 vs Blake2b | Compare Top Cryptographic Hashing Algorithms \- MojoAuth, accesso eseguito il giorno aprile 12, 2026, [https://mojoauth.com/compare-hashing-algorithms/sha-256-vs-blake2b](https://mojoauth.com/compare-hashing-algorithms/sha-256-vs-blake2b)  
43. Benchmarking Hash and Signature Algorithms | by Michael Zochowski | Logos Network, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/logos-network/benchmarking-hash-and-signature-algorithms-6079735ce05](https://medium.com/logos-network/benchmarking-hash-and-signature-algorithms-6079735ce05)  
44. SHA-256 vs Blake2b | Compare Leading Cryptographic Hashing Algorithms \- SSOJet, accesso eseguito il giorno aprile 12, 2026, [https://ssojet.com/compare-hashing-algorithms/sha-256-vs-blake2b](https://ssojet.com/compare-hashing-algorithms/sha-256-vs-blake2b)  
45. What Is Distributed Tracing? Benefits & Best Practices for Modern Architectures \- MinIO, accesso eseguito il giorno aprile 12, 2026, [https://www.min.io/learn/distributed-tracing](https://www.min.io/learn/distributed-tracing)  
46. Mastering Distributed tracing: data volume challenges, and Datadog's approach to efficient sampling, accesso eseguito il giorno aprile 12, 2026, [https://www.datadoghq.com/architecture/mastering-distributed-tracing-data-volume-challenges-and-datadogs-approach-to-efficient-sampling/](https://www.datadoghq.com/architecture/mastering-distributed-tracing-data-volume-challenges-and-datadogs-approach-to-efficient-sampling/)  
47. Learning on Attribute-Missing Graphs \- PubMed, accesso eseguito il giorno aprile 12, 2026, [https://pubmed.ncbi.nlm.nih.gov/33074805/](https://pubmed.ncbi.nlm.nih.gov/33074805/)  
48. \[2201.07083\] A Short Tutorial on The Weisfeiler-Lehman Test And Its Variants \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/abs/2201.07083](https://arxiv.org/abs/2201.07083)  
49. \[2309.09068\] Recovering Missing Node Features with Local Structure-based Embeddings, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/abs/2309.09068](https://arxiv.org/abs/2309.09068)  
50. How to Implement Data Governance in Your Data Pipelines \- Acceldata, accesso eseguito il giorno aprile 12, 2026, [https://www.acceldata.io/blog/implementing-data-governance-across-modern-data-pipelines](https://www.acceldata.io/blog/implementing-data-governance-across-modern-data-pipelines)  
51. Workflow Versioning \- Microsoft Entra ID Governance, accesso eseguito il giorno aprile 12, 2026, [https://learn.microsoft.com/en-us/entra/id-governance/lifecycle-workflow-versioning](https://learn.microsoft.com/en-us/entra/id-governance/lifecycle-workflow-versioning)  
52. Should I use SHA256 or Blake2 to checksum and sign scrypt headers?, accesso eseguito il giorno aprile 12, 2026, [https://crypto.stackexchange.com/questions/45127/should-i-use-sha256-or-blake2-to-checksum-and-sign-scrypt-headers](https://crypto.stackexchange.com/questions/45127/should-i-use-sha256-or-blake2-to-checksum-and-sign-scrypt-headers)  
53. Best Practices for Data Versioning for Building Successful ML Models \- Encord, accesso eseguito il giorno aprile 12, 2026, [https://encord.com/blog/data-versioning/](https://encord.com/blog/data-versioning/)  
54. Data Versioning: Best Practices And Tools For Data Teams \- Monte Carlo, accesso eseguito il giorno aprile 12, 2026, [https://www.montecarlodata.com/blog-data-versioning-guide/](https://www.montecarlodata.com/blog-data-versioning-guide/)  
55. ST-GraphRCA: A Root Cause Analysis Model for Spatio-Temporal Graph Propagation in IoT Edge Computing \- PMC, accesso eseguito il giorno aprile 12, 2026, [https://pmc.ncbi.nlm.nih.gov/articles/PMC12987278/](https://pmc.ncbi.nlm.nih.gov/articles/PMC12987278/)  
56. A Short Tutorial on The Weisfeiler-Lehman Test And Its Variants \- ResearchGate, accesso eseguito il giorno aprile 12, 2026, [https://www.researchgate.net/publication/352170780\_A\_Short\_Tutorial\_on\_The\_Weisfeiler-Lehman\_Test\_And\_Its\_Variants](https://www.researchgate.net/publication/352170780_A_Short_Tutorial_on_The_Weisfeiler-Lehman_Test_And_Its_Variants)  
57. An Empirical Study on How Architectural Topology Affects Microservice Performance and Energy Usage \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2604.00080v1](https://arxiv.org/html/2604.00080v1)  
58. Generalizing Weisfeiler-Lehman Kernels to Subgraphs \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2412.02181v1](https://arxiv.org/html/2412.02181v1)  
59. Wasserstein Weisfeiler-Lehman Graph Kernels \- ETH Research Collection, accesso eseguito il giorno aprile 12, 2026, [https://www.research-collection.ethz.ch/bitstreams/9cd77962-b767-4200-8e3b-60fa825c4c90/download](https://www.research-collection.ethz.ch/bitstreams/9cd77962-b767-4200-8e3b-60fa825c4c90/download)  
60. A Microservice Graph Generator with Production Characteristics \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2412.19083v1](https://arxiv.org/html/2412.19083v1)  
61. Generating Microservice Graphs with Production Characteristics for Efficient Resource Scaling \- GitHub Pages, accesso eseguito il giorno aprile 12, 2026, [https://hpcrl.github.io/ICS2025-webpage/program/Proceedings\_ICS25/ics25-22.pdf](https://hpcrl.github.io/ICS2025-webpage/program/Proceedings_ICS25/ics25-22.pdf)

[image1]: <data:image/png;base64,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>

[image2]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAGoAAAAZCAYAAADZl7v4AAADD0lEQVR4Xu2YWahNYRiGX2OSeShTTi6UKdwopIxFEi6UUIikRHEhF4eQoVCipEw3hktDhhvjkRLFhSRyKGUIF4ZcCInv9a3dWd6z9tlrnb1OLfmfemvv7/3X2v+0v/9bCwgEAoFA4N+mjemABgPFY63pnAYLyBbTLdMP0y/TflP/eIOC0Avev3Ji/++ZVpQuSMMZU53pucSLQCvTZtM30xXxyFi499LUSbwiMNX0TIMRu+CLloq5pmumOaav4uXFDNNCDaakNJjrpvbilbgLb1OrRpVsMA3XYEa2mfZpMOI4Ui4Ud2C9aaRpHPyi7n+1yIdJpssaTAn7xD52ViPGMXi7i2pUySbTRg1m5IZpsgaNUfBM8F6NJPaa9kSfB8EHO6TBzg2mrxfwDZGFgfA+LZW4shve7pEaVVJjeqXBDHSBn0Us1OLwXOICnYKPsUk4eRMkxsHOl1ieXDJ102AZ2pk+ovKObmv6Au/7DvHygBlmu6m1Gik4iOTUdsT03XQI3v8mWa0B+E3XaDBHOsDT2GI03mXKFHh/pqkhzIO3+2kaIV5e3IefkbqxK8GxJi0UN+FruMdquyx94LuVDVU8/CoxBl6BNUf8jcfwezTFTHjbAWoId+DtDquRwHI07k8aPYH/xlVTD6RjMPyaD2pE3IT7p9WIc9K0TINIP+DmwuKlFunSSOnMHK2GwDafTH3VyJF6+MbJwip43y6oEfEO7pd9yTDb9ADJk8ULz2swJ7hIdRqsAA/cpdHnrvCcfwKeQgkrJ+5YPku1FCyuJmowBWfh87lODfj96FHTxfuTF7m6fFYaKh7pB7+QK91RvGph4cKHvt5qpICFAgfNfg2DTxwXh2dSS/77SY3poQZTwLOMc8m5jhcLTJsrI28nEs5pNiitYNJKHk3w38T8auHTOdNtc+B5uhV+VnDRbsMrpvhjRFIazwP+Lic2C8xWOpdxPUXCv6gojEf2iqkcPeEDnhV9X2Ra32DnygJULmYCZSgt1Gf4qxk+kBbxHV/AWAJPzW+RkOcDgUAgEAgE/kt+A8WQw6I1hZFvAAAAAElFTkSuQmCC>

[image3]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAoAAAAaCAYAAACO5M0mAAAAiklEQVR4XmNgGAUDAjiBuA+I1wGxCpJ4PBBbIPEZNgBxORD/B+IJSOJHgLgbxrEG4mNQNkhhBUwCCEyBuAbGCQNibygbpFAVJgEFvmh8sIYSNDFDND4YzAZiSzSxyWh8MJgPxEpIfBsgPoHEh4MkIM6EsjWB+AYDpnvhAOT7XUDcCsTSaHKjgAoAAIYJE3mDg3ozAAAAAElFTkSuQmCC>

[image4]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAZCAYAAABOxhwiAAACUElEQVR4Xu2XS6hNYRiGX3KLkAFyDUmEzNwKpVBSQkJSJwPKGSiRzIgoiRBKSsjAQGJAYaLcBoqBmYGRcktJEiXer2/9+vbr3/ustfc5O+U89dT632+ds7/zX9Y6G/gP6Ucv0DP0EB1YW/43GUp/hPF6+jqMlb30hoYlOIBunpCl9FeDcWQx/I8aoYUS2Kpe0bAVNqC2UWsu1/hY+pZu1UIF7Peu1VDZDr8xZ2SzZAtlnLD9/44O0EIF7tLntK8Wcpyj1zQMzEO5rWLZbA2b4CO9rWGOl7RTw8Ag+imMN8G3hPIZJWeqC+xgf4Hv+bqMgs/UDC0Iu8K1HaDdYZy4r0GT7IP3NF8LkQ7klz3HEXqTHqN9pDacnpcsYYf2Mr1Ex4Tczs7yME6sg/fUIfkf7MM/oHzjjVgEnynFVupscW2fsy3U5tDTYZyYCb/XXnRZ0qHrjsZX0B0awl8q04pre4mNDDUj9+gcDe/JnlJZ0l56pgX4atihHayFOixBft8n7Azd0pBM1oBMhPd1SguJe/Abcsu1kl7VsAH2GDyoYWA/3SLZdBknbAvV3SpD6Hf4DRulZjyhyzRswHh6UsPAQ/g9keMyTtjqWV97tGCcgBcfFeNJdAFdBW/6cJFX4b0GgaN0dXE9i75C/Rm3CbDeJsRwShF2pd1XFfs52585+tOn9A78wI6rLdfwAH6+2sZP+P8/rWBv3m90pxZ6kuv0sYYVWUO/0mFa6GkuorkvEYk3qH27tg37BvMCfz/6ymANz9WwnUyFP5mq0spK9dKL8RskSXkWCl5xKAAAAABJRU5ErkJggg==>

[image5]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACsAAAAZCAYAAACo79dmAAACYUlEQVR4Xu2WS6gPYRjGX4SIXDoppIhS5LJQbimsXCIrK1EsbJRLcil1QmJBpAilsxAL5VKWiAVWpORSSmzcZWFhI/E83vmad54zc86c6fwX6v+rX5153u+b+f7zXeaYtfm/GAhvw81a6IUB8J6GreYIvKFhTSbBjRq2ilXwF5yohT7wA3ZoqOyGf4JbimWbGmrJU6HOaXwLL4esCRzscQ2ruAR/mg9mjdTISnhfQ3AOftCwAfPMn71TC2XwgRfMO3CjKFyTBzQEH+FVDRvADcq3e00Lymz4GM60fKoXFlqYPYCLJCNsu0/DhvAlfTcfeCU74LHs71vmA7iel20M/AIHhSzBtus1zOD6vwM3hGwc7ArXkbPm9xuvhQQH8A0ODdkz807ns2uuy615uQDbzZdsOHwHJ8DB8HWo8a2xz7CQJXaZ15ZoIbHMuq/RTeaduOHIG/NToQy2my7ZNNiZ/b0WHg018kSuE+m5ZRv8H4fgfsmGwPfmHbmOXxXLBdhmroaBK3COZCflOsFlw/ut1kLiIVygIdhr3nEPPC21CNss1TBjhOWzE1msQUY680uXATfOVyvfOKPNjxLKqayCN6+qM2c9MkWuI4fN28/SAjfUI/M3y6nml0jhOr2rocAf06VhBr/5rPPefB436olCiyIvrWQ9c43xF0QPFlrkbNdA4OZ8qmGAJ8VzeNF8LZa9FMKZ5Dhqf3KbwCPtt/U8vXVYbj7YqlOnX+CZ+smqZ6YuZ6z7EdoSRsIXcJsW+gD3Ro+f2f5kBvwMJ0tehxVwrIatZh28qWEvjDL/J6pNmyr+AmK8eXDF6WxIAAAAAElFTkSuQmCC>

[image6]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABUAAAAZCAYAAADe1WXtAAAA7klEQVR4XmNgGGSABYjnAPEUIG4EYnZUadIBLxD/QuKHAvF9JD5ZwAmI/+PhkwXCGVANsUPjo4BMBogkNqyBpC4aKgYD1mh8rGA6EC9HF0QC5gyohrig8bGCqwwQV+MCHED8DokfBcTPkfgYQIwBYqs6ugQaKEZiLwbiIiQ+BkhkIMIrUNAJxBuBuAeIGdHk4AAk8ZqBeEOJAhYMiNimGqhigBh4Gl0CCq4wQCKJJLCXAWLoZHQJKABFCEmAB4h/MkAMBeUYdAAKb1B2JAlMZIAYeATKVwBiSyD2AeKTUDmigRIDInII4VEwCoYNAACgqjrta9Ec1gAAAABJRU5ErkJggg==>

[image7]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAAZCAYAAAB6v90+AAACxElEQVR4Xu2XSciNURzGH/M8ZoxkIRLKvEKGjUyFSD5sbAwbkZCNZCwhhQVJmcpGbJAiWZFk3FCyoCQLKUoS/+f+z/nuOf/7vt+9503uTfdXT989z3Pe7wz3DO8FmhTirKiPNf8HfosGWNPQX/RGNMkGVRgi+mTNf0W1gbUX3RHtskGNLED6hPwVqg1sn+gtdIBFeWaNLFZCO+N1N44rOIy4/vE4rjqwX6Jt1kyEbayyZh5cGt+gD/UwmacLdCCscz6OWmE20JoBV61RgM3QdmYbP5NboufQB6aYzLNF9ARap8VkHmaDrOkYLdpuzQJMhraz2waW7qLPouvQB5bHcYlRoo0oL8GhcdwKs8HWdHAy5lizANyfX6FfRpvMF90QHYN2bGsco53oqPvL/Gkcl5gLPe2YP3af7X12RDTCeKST6IDooWhW4E8UvQjKIY9E76xpYUfGiRZBO3YtyMYgXj7MlwblFG5aA7qsXkInbYLocpD1hi79LC5B+9LTBh5eeh/c5/HQytxrhI2dEXV05ZEu7+vKqdy3hrAMejITfmssh+TtyRPQvmStgBLrROfc527Qyt+hg9oAXQ6e9aIHQTmV29YI6CB6L+pqfN57WZxG23sdF0RrgjIvTz4wDJX3zUXRHuOlcAX5FzP3KNsN4WBfG8/D/8X6PPgqYCN89wpHzQuaD8yA3lsefoMfRTMDLxXOct5VcBCVA1sMncwsuF9/WpNw3/B454xMhc4O2QltYL8rc/A8QE46f7jzizBdtMmajoUoD6yf6J5obTmO4GnLuvwlEcFZYxDKn0ZcEnwX41rvJfqRUTfruK8FTiYPozxWQPfwKeS/JJB50H6stkE94Qmct89qZQf0hSLcKnWHM73EmonwbjtkzXozVvQFut+K0Fm015qNAt9FX0E7mQpPT57QDQt/JqUup2nQd8QmTRqZP0p9j+HE3l+VAAAAAElFTkSuQmCC>

[image8]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAZCAYAAABOxhwiAAACRklEQVR4Xu2XS0hVURSGV9EDDIoGFpqJSYRR4UxroI40kEAsAiEEaVCggyIScVYUDgoK84VOIqVBgwgcKPQYBFqBvQbNGjQKzJpERCiE/Yt1duz7s8+951z1QuQHH5zzry2uu8/e+9wr8p9yGt7k8F9gCL7hMEAPfMRhAq7CrRyuBkkar4ef4E4uJGATnOBwNcjVeCmch2e5kIJleJJD5rzYwJAhBuEchx76wb7ALVxIwWP4Dm7kQogR+IDDANrYWw499AMf4TAPvsEpDkN8gF0cBtDGdTbi+C4JZyoHurF/iK35WHaJzdRBLgTQxt9z6PGUgzzpFevpKBd8OiR+TftcFNt4v+EzOJpZlh1wjDKHbtpxeA+WePkZ2OTdO06J9dRB+V82wK+SrPFc1InNFHMJDkfX+n/OebVqOODdOw6Jjb3OBUetZD9F0nAcdnIo9lI5EF0vwWKvpoSOzt1iPenSDOLW0msuiD0N3bRFXIihAV7m0EP30CSHYB8HoFysrztccDwRGxB6XM3wPodZ0GPwGoceV2A7ZVV079AlFLtUtsFFsQFtVFNewkYOs1AG+zn0mBEb43OL7h369LSvbi4ot8WKs9F9BTwGT4g13RflaVjgwOMGbImuD8OPEj/jOgHa214/rIzCXOq4tOjf6foMsRm+gtNiG3ZPZjmD52L7q2DoGa/ff1aCvnl/wQtcWEsewhccpqQV/oTbubDW3JX8fkQ4Pkvm27Vg6C8Y/T7DR18StOEaDgvJfrGTKS0reVLrrKP8Aauyc7MvkAU2AAAAAElFTkSuQmCC>

[image9]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABUAAAAZCAYAAADe1WXtAAAAzUlEQVR4XmNgGIQgFIi70QUpBdOA+Ay6IKVg4AzNBOL/OLAGkjoYmArEp9EFcYHpQLwcXRALALn0LLogLnCVAeJqQgBk6Dl0QWxAjAHiXXV0CSwAZOh5dEFsIJEBYighUADEL4H4LxDvBeIZqNIIwAjErxmIM5RoYMGAiG2qgSoGiIG4kskVIOZAFyQEQGEDMnQyugQULEYXIAR4gPgnA8TQcDQ5EACFtxO6ICEwkQFi4BEoXwGILYHYB4hPQuWIBkoMmFkSFx4Fo2DYAAC/UjWLvxFtYAAAAABJRU5ErkJggg==>

[image10]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAAZCAYAAAB6v90+AAAC6ElEQVR4Xu2XW6hNURSGf/f79UFE8iASyv0JuZTkVohcDh68uLy4JCQluZaQwgNJuZUX4QEpklIkuT4g8kBJHqQoSfz/HnOdPdfYax97bXS2Ol/9nTXHmOvMOceeY465gCZys5Z6Th2n+jjff8tDak94Xkb9pKYU3Sm6Uy+p4d7xG3pSH7zxX3OHuhGe58AWpgV6mlPXqc3eUSHTkD8gf40DsIUN8g6yg3oNW2C1PPKGLObDJpEoiXo59iLd/2DaXcitL7A8y+IHtd4bc6JxF3hjObQ1NCG91MH5EtrAFqI+J9Oueo54g+O8N1TBatgcJjh7Jlepx7AXRjpfwhrqAazPYucTS1DcYjOphZFPDKA2OFs1jIDNYYt3eNpTH6mLsBfmpt0F+lMrUdyCvdLuQjBeUVuDLgdbjIIx0dmqQcH7DPsxGmQqdQnFpF+XdqMZtT/8lV9Hu+cN0rkndY47kH1UX2cTrahd1F1qfGQfRj2J2jH3YGM2yH1qMDUDNqELkW8g0ttH/tlROw9XvAG2rZ7CgjaUOhv5FBht/SzOwObS0TsSVPTehechsM7KNaHBjlEtQ7tf8HcN7bzc8gZYzdPJLPSrqR1TLicPweaStQMKLKVOhOd2sM5fYYtaAdsOCcup21E7L9e8IaIF9ZZq6+yqe1kcRXau13OKqovaKp56oTdK681papuz5eEcyhfmSbBxY7TYF86WoP+l/jr4StAgunvFq1aB1gtjYXUrQb/ge2pcZMuLotzDGwO7UbowlQwFMwvl63dvFMobHe+KyChYdMQm2AA7Q1uL1wFyONj/5NY+hlrljYHpKC6sG3UTVhez6ALrW3K7UdTkiJWcRtoSuotpr3eivmX0zTruK0HB1GFUjnmwHNbtxdfAmMmweSzyjsZEJ3C5PKuUjbALRZwqjY4iPcsbc6Lalnz71Qz6lPkEy7dqaE1t98ZaQXfRZ7BJ5kWnp07omkWfSXm302jYHbGJJmqZX4q4mSSzipVyAAAAAElFTkSuQmCC>

[image11]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAZCAYAAABOxhwiAAACWklEQVR4Xu2XS6hNURzG/+RRFBl4XY+QRMgMd4ARSkoeA4W6GVAMlEgGRGRgQAhlImRgIGXg1mWi3MtAHmVmYCDlFUkSJb7P2kv//Vn77L3vPfek3F/9aq/vv05nnbXXWnsfs/+QkfAOfAQPwuH58r/JePjBtS/Bz66t7IM3NKzAYWvyhEyAH137NPzp2p6l8AUco4UKDIFXNGwmT+FLDUEbfA23aqEGnJB1GirbLXRMWcQGC/XNWgBn4Rs4TAs16IKP4WAtpDgPr2mY4B7cqKGDP2i+hr3gPbylYYpncKeGCXa46xPuOvLJKs5UCdzY3Pxc84WMszBTc7Qg8IcdcN7Pl3/D47IZ7LcwpsVa8HRY4zVN+KN+WH4PcNl4RsMLkkW4aS9bOEYnunwTXOHakfUWvqND8j8Mgu+sfOBVWGJhppTd8Fx2ze/Z5moL4BnXjsy10PeoFiKLrPwUqcpKy++BCB8qs7Lr73Csq5HU0ckHHsfEUypJXEsPtWDhbnDTjtBCAcvgHg0dXG43NQTTNQBTLYyLD7okty10SN2uVfCqhg3gMXhEQ8chuEWy2dKOcAkVLhW+NH2z0CF1NvPUWK5hAybDUxo6uJnZx5M6UgnvHse1VwvkpIVid9aeBtvhaguDPpbldXirgeM4XJNdz4PPrXjGOQEc2xQfzsjCMtmvLvwc12eKofAB7LSwYSflyznuWthfLYNnPd9/+gKfvF/hLi30J9dhj4Y1WQu/wFFa6G8uWu/+REReWf7p2jL4D+aJ/X30VYEDXqhhK5lp6ZewMvpypwYYgPwCjoN5yf/+9a8AAAAASUVORK5CYII=>

[image12]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA8AAAAZCAYAAADuWXTMAAAAy0lEQVR4XmNgGAW4gDMQ/wdiaXQJQoAViK8zQDSbo8kRBCCNNxkgmhNQpQiDOCDeygDRXIYmhxe4ATETEM9ngGjuRpXGDdiA+BqU3cMA0bwALosHSDBA/MkP5aczQDSfg6vAAxYDcSgSP4wBovkZkhhWYMUAUYgN/wViRoRSVMAMxBeAWANNXJkBYYAkmhwcVALxPHRBBojfYZoN0OQY2IHYEoivArEImhzINXZA/IkBojkHWVIKKgjDv4FYCEn+F5o8CPsjyY+CYQ4AW/Qv0Ynf/6IAAAAASUVORK5CYII=>

[image13]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABAAAAAYCAYAAADzoH0MAAAAvUlEQVR4XmNgGAU0Ay5A/B6IRZHEGIE4AYj/QzFeUAnEy9EFoWAnAxEGgBTFogtCwSUGAgawAvFnIBZAl2CAGArSfBVdAhl0MiD8iYwPA7Ekkjqc4BwDdifuB+IPDJDwwQlANoA0g2IAHSgzIFzjhCYHB4sZIAqw2SLLgDAgHU0ODEDx/JIBosAcTQ4E8hggcj+BWAVNDgxMGSAKQP5kQZMDge8MEPk0dAkJIP7LgBnqyPg0EOvCNIyCUYAOAH8zMjAvbbeMAAAAAElFTkSuQmCC>

[image14]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADoAAAAZCAYAAABggz2wAAACUklEQVR4Xu2XS4hOYRjH/3JvCJNLZodxiWZGZCELC2pqMihZSlKINJqmpBlKyYKQy8pC05jV1MxmDBsWSjZsSLlsKIkiSSEm8f/3vO93Xk/fJ33zqTl1fvXre8/zfOfynPdyzgEKCgoKxiE76a+/+JneoeviDnnnFL3qg4EnsKKv+0QeuUu3+CCZQt/BCj3rcrljBv1Bp/oEOQor8h6tc7nc0Q4rxnOBfqCnUf4m5I7nKF/oQ/qW7vWJPLIEVqQK8myA5X7S5S5Xicv0hg/+Z77Qlz7o2Q8rZsAnSD2yx8y/9mo3bfXBChzygSrpo4M+6FGBKuSIT8CenbHQNperBc98oEpe004fTJkIW2xUSIvLCT1blftEZ7vcWGlE+XWhGipdf4njsD+NuPgyeo6+p9tcbiVsHsahopvQTOfCVmkdb3XInaePYcefTr+HuOgPinn0Cl2A7IJ3wN7KJtM5sOM0hZzOsTa0xbWk/QcNsAUmDkvvKL1PF8UdEnRiLVy7wvYtOo2uokvpCzoh5HSxOt7msL0v/Aq9hMTtuG8Hsn0vIlvUeunN0BYfYaMxsjtp1ww9c7/RmWFbC0HKSbf9FfZ2lbICdgM0clIeJO1HsJcVoZFwIMkNJW31crkOGTMajreTbX0URFSATqqFK/bMcJYuoZ58FdpxkZuFbM4uDO31dHtop0NVPa9zaZ4fhJ1ra5KvCfNh8+USPexyeqxonmpOiUl0cZYusYk+pV0u3gNbAPfQN7CPiDWw/+nDopeegPXoMdsFG+kZ2JQqKCgoGH/8BsY2fBDR+TyMAAAAAElFTkSuQmCC>

[image15]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAF4AAAAZCAYAAAC4j5m6AAAED0lEQVR4Xu2Za6iNWRjHH3fSGDQo0cg9CZG7mTkjjRhGZtzlHhFyi4amTpIQzcSIZprG0aiJXBJGIQkhl5BLPqBTbpGSD0z4MJ7/PGvNXud/3neft7P3OWe2s3/176z1PHu/a7/r8qxnrSOSJ+f4WfW7+7uefHkqiCaq4UF9pKpmUGd6qu6y8QOnhuo4GzOlQNU3qA8Q69womqruqz5nRzWgtWouGzNhvJTs6D6qEUHdg1WAUf+THdWI12IDkJZZqn9iFDJJ1SOo93I2ZozYd3uzw/GjlG4n1DPVbknww//HPFVtZ2Mcm1UH2BiAMDMwqH8mNutDmqneqRaTPYqTUnpwwUeSGoRl5MsVOov9/kJ2RHFNtYSNAfVVo4P6t6p6QR3MFGswHKAoGqreSnTHd5RUx08mXy7xXBJstNgM8aLd2UH8FlP2bBOb8Q3YQQwRay/qhyHMwPerWJaQq+xXvVHVZkfIBImefQxWxEbVPtVP5APnVffYGME6sfYWkr2NqliynBVUERvE3hFhJ5YnkqzjywKzPWoWh7QUa+sx2TG7v1LdVn1JvlzEJy0470SCTMXH1EzBM/aykZgq9jmElCjgQ2bD+0ccl1Qr2VjBvJLSE4fBfoh3mU72/0DmgA/cZIfjgli2kgTM+CNsJHaKtbeUHQ4/CeIOZwz2mvZsjCFbZ4si1UE2EuPE3mMKOzxHxT7wCzuUfqq/2JiGR6qzbCR8WMOzo/Ad34IdGdJKsrOqwQPVCjYSc8Ta+4YdANnH3xK/JBCvkTYm5YZTOtAWUq1a7HDAf46NWWC6WAjLBklWJAYGn/uCHWCTmPOyq38qNhOHqU6rtjp7UhA+8Lx0aSn8YUzGpoq8f4/zhadj0FVKHu5eiJ2asWmNVb10duDD2PdiG3Q4w7Ea57lyc7HUF6sKzwKjxCYhziu4EMS5ppvz4TnhCkU7ZYEQXWofaCupJZ1O3AllgR+H780gu493ccJmhZPsGv+FgDqqh2KbMjgsdgDDPRFy5B3O3kg1WOxgBv/HqmnO10WsHZ/aYTA7qBZI6qyAq4xjrlwkFoI9GOwwH+f3Y5AYIIePOutUCLgguyPxGUt5wEzES6Bjwa7A11g1NKiDE1QHs8UGj7kYlLHqV7kyBm9+4DsUlLEK2gX1KHBPhYHuz46KBMsZ2U3STKgsMBPDs8HEoIwOxWB/HdgQZpg/JBUeMNuBvxMCn7jyILEQhrIPQQCZH64yOknq0IcJEQcOT1fZWBl8JzbDcBWRKYjH11VbVIvIV+jkQcdF/XNmueqUpGa0B/W1YqGjWGw14eIPHX1LLOSsFttffvj3G/Y/Bpze67p6FGfEQmSVgI5Ksgl9aBRI9lZ7ucCI46KoOoF96Aob8+TJk6cSeQ/FJ+Zvf4q2pQAAAABJRU5ErkJggg==>