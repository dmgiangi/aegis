# **Observational Generation Contract Closure: V1 Architecture Synthesis**

## **1\. Architectural Foundation Assessment**

The architectural baseline established by the proposing team presents a highly defensible foundation for the V1 Observational Generation Contract.1 The decision to pivot away from exact-path and exact full-graph primary models toward a neighborhood-based topology, specifically leveraging Weisfeiler-Lehman (WL) iterative hashing, reflects a nuanced understanding of distributed systems observability. Exact-path models exhibit extreme fragility in modern microservice architectures; they are easily disrupted by transient network conditions, auto-scaling jitter, and asynchronous execution paths.1 By anchoring the architecture on canonical SignalSignature shapes equipped with wl\_hash\_0, wl\_hash\_1, and optional wl\_hash\_2 dimensions, the model successfully localizes topological identity without requiring full global trace completeness.1

Furthermore, the explicit exclusion of log-to-topology projection in V1 and the reliance on deterministic graph reduction through explicit versioned rules isolate the signature generation pipeline from the inherent volatility of unstructured log data.1 The decision to manage degraded observations via "structural nulls" rather than probabilistic imputation guarantees that missing telemetry results in mathematically distinct, yet fully predictable, neighborhood hashes.5

These foundational assumptions are exceptionally strong and must be preserved without modification. The remaining objective is to close the specific technical Work In Progress (WIP) areas regarding byte-level determinism, semantic sequencing, and catalog minimization to achieve a viable Release Candidate (RC) status for V1 implementation planning.1 The analysis below provides explicit closure parameters for the remaining technical gaps, ensuring convergence toward the most resilient architecture possible.

## **2\. Generation Pipeline Sequencing and Semantic Derivation**

A critical unresolved tension exists regarding the optimal sequencing of the generation pipeline, specifically whether semantic derivation—the process of finalizing the canonical interaction.type and deviation.type—should occur as a distinct phase or be coupled with iteration-0 node label construction.1

### **2.1 The Case for Decoupled Semantic Derivation**

The analysis indicates that interaction.type and deviation.type must be fully derived and resolved prior to the construction of the iteration-0 baseline tuple (wl\_hash\_0), and certainly before any graph reduction or hashing occurs. The generation pipeline must follow a strict sequence: Ingestion ![][image1] Semantic Derivation ![][image1] Slice Assembly & Reduction ![][image1] Label Construction ![][image1] Weisfeiler-Lehman Hashing.

The rationale for this sequencing is driven by the dependency structure of deterministic graph reduction.8 Deterministic graph reduction rules—such as collapsing a service mesh sidecar proxy into its parent workload—rely inherently on knowing the precise operational mode of the node.10 If label construction and semantic derivation are tightly coupled, the reduction engine cannot evaluate topology slice structures without duplicating derivation logic, leading to implementation drift across different SDKs.

Furthermore, telemetry signals arriving at the TelemetryStreamConsumer, such as OpenTelemetry (OTel) spans, possess high-cardinality, system-specific attributes (e.g., db.system=postgresql, messaging.system=kafka, http.url=...).12 Hashing these raw attributes directly destroys the semantic equivalence class. The ingestion policy must map raw telemetry into the canonical V1 vocabulary first, allowing the iteration-0 tuple to consist exclusively of stable, normalized dimensions.

### **2.2 The Sealed Telemetry Window**

Operating the pipeline sequentially ensures that the "sealed telemetry window" acts as a pure, pre-processed directed graph where all nodes natively possess canonical V1 attributes before structural manipulation begins.1 This approach enforces a rigid separation of concerns: derivation standardizes the vocabulary, reduction standardizes the structure, and hashing computes the immutable identity.

The tradeoff accepted by the proposing team in adopting this decoupled direction is a marginal increase in memory allocation during the materialization window. The pipeline requires an intermediary in-memory representation of the graph, fully annotated with derived types, before the final hashing pass can consume it. However, this is a necessary cost to guarantee derivation consistency across complex, asynchronously assembled topology slices.

## **3\. Cryptographic and Serialization Primitives**

Cross-runtime determinism is the most fragile aspect of distributed signature generation. If a Python backend, a Rust processing agent, and a Go pipeline serialize the same logical JSON payload differently, the resulting wl\_hash\_n values will inevitably collide or fork inappropriately, destroying the core premise of the Observational Generation Contract.14

### **3.1 Byte-Level Serialization Format**

The V1 contract must explicitly define the serialization strategy used before hashing to guarantee byte-level determinism across all future implementations.1

The primary closure recommendation for serialization is the JSON Canonicalization Scheme (JCS) as defined in RFC 8785\.15 While Protocol Buffers offer strict schema enforcement, they do not natively guarantee deterministic byte-level serialization across different language implementations without rigorous, manual field-ordering and omission controls; undefined fields or differing map internal representations can yield varying byte arrays.16 Standard JSON is inherently non-deterministic due to object key order, number formatting, and whitespace variability.14 However, under RFC 8785, JSON becomes a perfectly deterministic serialization layer.14

RFC 8785 enforces a strict set of rules that eliminate runtime variations:

1. Lexicographical sorting of JSON keys based on UTF-16 code units, overriding language-specific hash map iterations.15  
2. Strict ECMAScript-compatible IEEE 754 double-precision number formatting, preventing arbitrary trailing zeros or exponent notations from altering the payload bytes.15  
3. Rejection of duplicate property names and absolute constraint to the I-JSON subset.15

A critical implementation constraint must be established for V1: the architecture must specify the use of an infrastructure-grade, strict RFC 8785 parser that rejects invalid input immediately rather than attempting lenient normalization.14 Normalizers introduce uncontrolled variability; a system that signs, hashes, or compares JSON by its raw bytes treats leniency as a correctness failure.

### **3.2 Hashing Primitive**

The proposing team recognized the need for an exact hashing primitive to replace the placeholder BLAKE2b assumption.1 The analysis evaluated xxHash, SHA-256, and BLAKE3.20

The recommended hashing primitive for all iteration levels (wl\_hash\_0, wl\_hash\_1, wl\_hash\_2) and the final derived hash is BLAKE3.24

Non-cryptographic hashing algorithms, such as xxHash, are engineered for high-speed, in-memory table lookups.20 However, in massive observability deployments, highly repetitive auto-generated topologies (such as recursive GraphQL resolutions or deep gRPC fan-outs) present an unacceptable risk of collision when using non-cryptographic primitives. Conversely, SHA-256 and SHA-3 provide robust cryptographic security but incur high computational overhead unsuited for the high-throughput stream processing required by a TelemetryStreamConsumer.22

BLAKE3 resolves this tension. It is a cryptographic hash function that leverages a Merkle-tree internal structure to enable extreme parallelization via SIMD (Single Instruction, Multiple Data) instructions.22 It significantly outperforms both SHA-256 and its predecessor BLAKE2b in throughput, provides stable C ABI bindings ensuring cross-language execution stability 26, and guarantees mathematical cryptographic collision resistance.24 By adopting BLAKE3, the architecture secures the integrity of the topology signatures without sacrificing ingestion speed.

### **3.3 Digest Length**

The V1 contract must specify a digest length that is strong enough to prevent collisions without creating unnecessary storage or transport costs.1

The recommended closure is a split-digest architecture: 16 bytes (128-bit) for internal Weisfeiler-Lehman hashes (wl\_hash\_0, wl\_hash\_1, wl\_hash\_2), and 32 bytes (256-bit) for the final episode SignalSignature.hash.

During the Weisfeiler-Lehman iterative aggregation, the hash function continually compresses multisets of neighbor hashes.2 Foundational graph mathematical libraries, such as NetworkX, default to a 16-byte digest for WL hashing to balance memory footprint and state tracking during iteration.4 A 128-bit digest provides cryptographic collision resistance up to ![][image2] unique nodes before the Birthday Paradox becomes relevant, a threshold infinitely beyond the scope of any single localized topological slice.

However, the final SignalSignature.hash represents the global identity of the materialized episode across the entire observability domain. This global identifier must survive across years of retention and billions of discrete episodes. Utilizing BLAKE3's native 32-byte (256-bit) output for the final episode signature ensures absolute global uniqueness without requiring additional padding, truncation computation, or risk of long-term collision.23

## **4\. Iteration-0 Node Label Synthesis**

The V1 contract requires an exact baseline tuple for the starting state (iteration-0) of the Weisfeiler-Lehman algorithm.1 The proposing team's current WIP tuple is (service.name, interaction.type, deviation.type).1

This current tuple is insufficiently granular for comprehensive V1 topology tracking. While service.name accurately identifies application workloads (e.g., checkout-service), modern infrastructure nodes—such as external databases, third-party APIs, or message queues—often lack a unified service.name and are instead identified by semantic attributes like db.system, messaging.system, or server.address combined with server.port.12 Relying solely on service.name will result in massive topology collisions where all queries to entirely different MySQL clusters reduce to an identical hash because their service.name evaluates to a default or null value.28

### **4.1 Proposed Baseline Tuple**

The iteration-0 label must be the serialized, RFC 8785-compliant JSON representation of the following four-dimensional tuple:

\[ canonical\_identity, interaction.type, deviation.type, structural\_role \]

1. **canonical\_identity**: The uniquely resolved identifier of the node. For instrumented applications, this remains service.name.27 For infrastructure or uninstrumented dependencies, it is a deterministic composition of the technology and its addressable coordinate (e.g., kafka::broker-cluster-1:9092 or postgresql::payments-db.internal).12  
2. **interaction.type**: The canonical normalized logical mode of the observed behavior (e.g., DATA\_STORE\_QUERY), resolved during the semantic derivation phase.1  
3. **deviation.type**: The canonical normalized anomalous outcome of the observed behavior (e.g., FAULT\_TIMEOUT), resolved during the semantic derivation phase.1  
4. **structural\_role**: A new required marker denoting the architectural nature of the node. This resolves the critical ambiguity between an application pod and an ingress gateway that happen to share a generic host label. The acceptable enum values are WORKLOAD, GATEWAY, BROKER, DATA\_STORE, and STRUCTURAL\_NULL.

### **4.2 Weisfeiler-Lehman Sequence Mechanics**

The generation sequence for the hashes operates on the serialized byte representation of these attributes.

* **Iteration 0:** The initial hash is computed purely on the node's own state.  
  ![][image3]  
* **Iteration 1:** The node aggregates the iteration-0 hashes of its immediate neighbors.3 Crucially, because Observational Domain graphs are directed (caller vs. callee), the WL algorithm must distinguish between incoming and outgoing edges to avoid structural collisions.4 The multiset of neighbors ![][image4] must prefix the neighbor's hash with a direction marker (e.g., IN:: or OUT::) prior to lexicographical sorting. ![][image5]

This exact mechanism is derivable from existing practice in network topology analysis and guarantees that the localized structural properties of the slice are captured flawlessly.

## **5\. Semantic Derivation: V1 Canonical Vocabularies**

The implementation contract requires strict governance for mapping native telemetry signals to V1 canonical representations.1 High-cardinality OpenTelemetry (OTel) attributes must be deterministically squashed into low-cardinality V1 models to ensure that the WL algorithm converges efficiently.30

### **5.1 Minimal V1 interaction.type Vocabulary**

The smallest viable catalog for interaction.type, derived directly from stable OpenTelemetry semantic conventions, isolates the exact transport mechanism and behavioral intent without leaking vendor-specific implementations.34

| Canonical V1 interaction.type | Telemetry Signatures & Resolution Heuristics | Status | Rationale |
| :---- | :---- | :---- | :---- |
| HTTP\_SERVER | span.kind=SERVER, url.scheme exists, http.request.method exists 37 | RC | Represents primary synchronous ingress traffic. |
| HTTP\_CLIENT | span.kind=CLIENT, url.scheme exists, http.request.method exists 37 | RC | Represents synchronous outbound dependencies. |
| RPC\_SERVER | span.kind=SERVER, rpc.system exists (e.g., grpc, connectrpc) 35 | RC | Delineates RPC frameworks from standard HTTP endpoints. |
| RPC\_CLIENT | span.kind=CLIENT, rpc.system exists 35 | RC | Captures high-performance internal remote calls. |
| MESSAGING\_PUBLISH | span.kind=PRODUCER, messaging.system exists 12 | RC | Identifies asynchronous fire-and-forget topologies. |
| MESSAGING\_RECEIVE | span.kind=CONSUMER or SERVER, messaging.system exists 12 | RC | Identifies queue consumers and subscriber backends. |
| DATA\_STORE\_QUERY | span.kind=CLIENT, db.system exists (e.g., redis, postgresql) 39 | RC | Isolates stateful boundary interactions. |
| INTERNAL\_PROCESS | span.kind=INTERNAL | RC | Captures localized assertions, background threads, and batch loops.40 |

### **5.2 Minimal V1 deviation.type Vocabulary**

Classifying deviations requires abstracting away from raw HTTP status codes or individual language exception traces. Relying strictly on HTTP status codes is inadequate, as exceptions are routinely thrown before a response code can be generated, and status codes fail to capture the nuance of infrastructure drops.37 The V1 contract standardizes a minimal vocabulary mapping OTel error.type 30 and HTTP status to a unified failure domain.

| Canonical V1 deviation.type | Telemetry Signatures & Resolution Rules | Status | Rationale |
| :---- | :---- | :---- | :---- |
| NORMAL | span.status=OK, HTTP 2xx/3xx, or unset status 43 | RC | Represents successful baseline execution. |
| FAULT\_TIMEOUT | error.type=timeout, DEADLINE\_EXCEEDED, or TimeoutException variants 41 | RC | Tracks cascading latency exhaustion. |
| FAULT\_DISCONNECT | error.type=channel-error, java.net.UnknownHostException, abrupt TCP drops 31 | RC | Tracks infrastructure severing and routing failures. |
| FAULT\_RESOURCE | error.type=429, QuotaExceeded, OutOfMemory, hw.state=degraded 42 | RC | Isolates starvation, throttling, and capacity limits. |
| FAULT\_UNAUTHORIZED | error.type=401, error.type=403, PermissionDenied | RC | Tracks security policy blocks and identity failures. |
| FAULT\_INTERNAL | span.status=ERROR combined with HTTP \>= 500, unhandled code exceptions 37 | RC | Represents fatal application logic or server panics. |
| UNKNOWN\_FAULT | span.status=ERROR with no attached status code, error.type=\_OTHER 30 | RC | Fallback for non-compliant telemetry instrumentation. |

### **5.3 Precedence Rules for Multiple Signals**

When multiple anomaly signals occur within a single observational window or transaction—for instance, an underlying java.net.SocketTimeoutException is caught, wrapped, and eventually returned as a generic HTTP 500—the contract must establish deterministic precedence to prevent the derivation engine from producing conflicting outcomes.1

The V1 derivation engine must apply a strict, deterministic hierarchy to classify the deviation.type. OpenTelemetry semantics establish that explicit code-level error states must take precedence over implicit or broadly scoped network states.38 The V1 contract enforces the following precedence hierarchy, from highest to lowest:

1. **Explicit Exception Typology:** If the telemetry's error.type contains a canonical exception name or class (e.g., java.net.SocketTimeoutException), evaluate this first to derive FAULT\_TIMEOUT or FAULT\_DISCONNECT. Code-level exceptions represent the purest truth of the failure mechanism before masking occurs.  
2. **Domain-Specific Explicit Errors:** Protocol-level explicit errors, such as a gRPC RESOURCE\_EXHAUSTED mapped to FAULT\_RESOURCE or a messaging amqp:decode-error.  
3. **HTTP/RPC 5xx Status Codes:** Broad server-side framework failures (e.g., an HTTP 500 mapped to FAULT\_INTERNAL).  
4. **HTTP/RPC 4xx Status Codes:** Client-driven routing or security failures (e.g., an HTTP 403 mapped to FAULT\_UNAUTHORIZED).  
5. **Implicit/Fallback Errors:** Generic spans marked span.status=ERROR without detailed context mapped to UNKNOWN\_FAULT.  
6. **Normal Execution:** Unset status or span.status=OK defaults to NORMAL.

By enforcing this precedence, the proposing team accepts a specific tradeoff: if an Out of Memory (FAULT\_RESOURCE) error causes a downstream service to return a 500 to an upstream client, the upstream client will record FAULT\_INTERNAL (due to receiving the 500 status code), while the downstream service records FAULT\_RESOURCE. This is the correct outcome. The topology slice handles this natively; the graph edges will connect FAULT\_INTERNAL ![][image1] FAULT\_RESOURCE, accurately modeling the cascade across the system boundary.

## **6\. Graph Reduction Contract**

Modern cloud-native microservice architectures introduce a vast array of sidecar proxies, load balancers, and gateways that artificially clutter logical topologies.8 If these intermediary components are not deterministically identified and reduced, an application deployed with an Istio service mesh will yield an entirely divergent wl\_hash signature compared to the exact same application deployed without the mesh.49 The graph reduction catalog must enforce equivalence.

### **6.1 Exact V1 Rule Categories**

The V1 contract must distinguish precisely between nodes that should be collapsed into their parent workloads, nodes that represent actual boundaries, and nodes that act as pass-through entities.1

| Intermediary Category | Match Condition | V1 Resolution Strategy | Status | Rationale |
| :---- | :---- | :---- | :---- | :---- |
| SIDECAR\_PROXY | span.kind=CLIENT/SERVER, component=envoy or linkerd. Shares identical host.name, pod namespace, or IP with the core application container.10 | **Collapse** (Absorb into the logical application node) | RC | Sidecars duplicate network hops within the same logical identity. Eliminating them normalizes the topology graph across environments.9 |
| API\_GATEWAY | component=istio-ingressgateway, kong, nginx. Resides at the edge of the mesh routing to disparate downstream services.53 | **Retain** as an explicit pass-through boundary node (structural\_role=GATEWAY) | RC | Gateways enforce cross-cluster routing and authentication. They represent a hard topological dependency that shapes the slice. |
| LOAD\_BALANCER | L4/L7 load balancing hardware/software separating major network tiers. Often uninstrumented or partially instrumented.56 | **Retain as Pass-Through** | RC | Retained strictly to preserve the structural boundary between distinct service tiers. |
| MESSAGE\_BROKER | messaging.system evaluates to kafka, rabbitmq, etc. Handles asynchronous decoupling.34 | **Retain** as an explicit terminating node (structural\_role=BROKER) | RC | Brokers persist state and decouple execution timing. They serve as fundamental architectural anchors in the slice. |

## **7\. Structural Null Strategy for Degraded Observations**

Distributed tracing telemetry is frequently incomplete.5 Observational spans may be dropped due to dynamic sampling limits, local buffer overruns, or UDP transport layer failures.59 The architecture mandates that missing telemetry must result in a deterministic state rather than relying on speculative or probabilistic imputation models.1

### **7.1 Structural Null Categories and Injection Mechanics**

When the pipeline assembles the topology graph from the raw traces, it routinely identifies broken references (e.g., a span.parent\_id points to a non-existent span, or a client span lacks a corresponding server span on the receiving end). The V1 contract resolves this by injecting explicit virtual nodes—Structural Nulls—to stabilize the graph array before executing the Weisfeiler-Lehman hashing algorithm.5

| Structural Null Category | Injection Condition |
| :---- | :---- |
| NULL\_ROOT | A trace is received with no definitive root span (no span has an empty parent\_id), but the existing spans point to an unresolved upstream parent\_id.5 |
| NULL\_DOWNSTREAM\_PEER | An application contains an HTTP\_CLIENT or RPC\_CLIENT span, but no corresponding server span is found downstream to attach to the target edge.58 |
| NULL\_UPSTREAM\_PEER | An application contains an HTTP\_SERVER or RPC\_SERVER span, but no upstream client span exists in the captured materialization window. |

**Integration with wl\_hash\_0:** These structural nulls are not merely cosmetic placeholders; they *must* participate dynamically in the Weisfeiler-Lehman hashing.1 A injected NULL\_DOWNSTREAM\_PEER receives a synthetic iteration-0 tuple: \`\`.

When the upstream application node hashes its neighborhood to compute wl\_hash\_1, the inclusion of this structural null definitively alters the signature. This behavior is mathematically correct: an application communicating with a failed, missing, or uninstrumented downstream dependency operates in a topologically distinct observational state compared to the same application communicating with an active, fully instrumented dependency. The signature generation seamlessly natively captures this degradation.

## **8\. Explicit Out-of-Scope Items and Acceptable WIP**

To prevent scope creep and ensure swift progression to implementation planning, the proposing team must strictly delineate what remains outside the V1 contract and what WIP areas can be safely deferred without compromising architectural integrity.

### **8.1 Explicitly Rejected for V1**

1. **Machine-Learning Imputation:** Attempting to synthesize or guess missing telemetry data using Gaussian Process Regression or neural networks must be explicitly rejected.6 Imputation compromises byte-level determinism and introduces non-reproducible graph structures that violate the core premise of the generation contract.  
2. **Exact Isomorphism Fallbacks:** Utilizing alternative comparison models such as Graph Edit Distance (GED) as a fallback when WL fails to distinguish graphs is rejected.62 The Weisfeiler-Lehman algorithm operates with linear runtime complexity, whereas GED is NP-complete. V1 must optimize for high-throughput stream processing, accepting minor WL topological collisions in favor of systemic performance.  
3. **Dynamic Significance Scoring:** The exact mathematical verdict model for telemetry admission should be excluded from V1.1 Admission should rely strictly on static thresholding or binary Promoted/Rejected rules for the first iteration. Dynamic scoring models require baseline historical telemetry data that V1 will be responsible for collecting in the first place.

### **8.2 Acceptable WIP (Deferred for Parallel Implementation)**

1. **Artifact Governance:** The exact file formats, repository ownership models, and publication workflows for the reduction rule catalogs.1 This is an operational and deployment concern that does not block the core mathematical development of the generation pipeline codebase.  
2. **TelemetryStreamConsumer Concurrency Model:** Thread-pooling mechanics, memory buffering limits, and short-lived retention store abstractions.1 These are language-specific SDK implementation details that vary between a Rust agent and a Java backend; they are not fundamental architectural properties of the generation contract itself.  
3. **Fixture and Replay Diff Policies:** How replay packs manage version bumps in regression testing can evolve in parallel with the implementation of the pipeline.1

### **8.3 Recommended Implementation-Closure Order**

To transition smoothly into implementation planning, the proposing team should execute the finalized decisions in the following sequence:

1. **Serialization & Hashing Primitives:** Establish the JCS and BLAKE3 foundation to ensure deterministic byte management.  
2. **Canonical Vocabularies:** Lock in the canonical interaction.type and deviation.type enumerations as code-level constants.  
3. **Precedence Logic:** Implement the signal derivation sequence and hierarchy rules.  
4. **Reduction Rules:** Build the explicit proxy/sidecar collapsing logic into the graph assembly phase.  
5. **WL Graph Construction:** Assemble the iteration matrices, inject structural nulls, and execute the final hashing logic.

## **9\. Concrete Execution Examples**

The V1 architecture is best validated through concrete execution models applying the established rules to realistic distributed systems scenarios.

### **9.1 Iteration-0 Label Synthesis**

**Scenario:** A PostgreSQL database cluster returns a timeout during a complex query initiated by a payment processing service.

* **Raw OpenTelemetry Attributes:** span.kind=CLIENT, db.system=postgresql, peer.service=payments-db-cluster, error.type=timeout.  
* **Canonical Mapping Execution:**  
  * canonical\_identity: Synthesized as postgresql::payments-db-cluster  
  * interaction.type: Mapped to DATA\_STORE\_QUERY  
  * deviation.type: Mapped to FAULT\_TIMEOUT  
  * structural\_role: Marked as DATA\_STORE  
* **Iteration-0 Tuple:** \`\`  
* **JCS Serialization:** The JSON Canonicalization Scheme enforces strict UTF-16 lexicographical key sorting and exact UTF-8 encoded byte array generation.  
* **Final Hash (wl\_hash\_0):** BLAKE3\_16(JCS\_bytes) ![][image1] e3b0c44298fc1c149afbf4c8996fb924

### **9.2 Reduced Proxy / Sidecar Path**

**Scenario:** A frontend web service (frontend-app) calls an internal backend service (backend-app) over an Istio service mesh. The raw telemetry captures four discrete spans representing the network hops:

1. frontend-app (Client Span)  
2. istio-proxy (Envoy Sidecar, Client-side egress)  
3. istio-proxy (Envoy Sidecar, Server-side ingress)  
4. backend-app (Server Span)  
* **Reduction Rule Execution:** The graph reduction engine evaluates the topology slice. It detects that nodes 2 and 3 feature component=envoy and their IP/hostname metadata matches the application namespaces.10 The SIDECAR\_PROXY reduction condition is met.9  
* **Result:** The graph is deterministically collapsed. Nodes 2 and 3 are purged from the topological slice. The directed edge connects frontend-app directly to backend-app. The WL algorithm computes the neighborhood hash as if the proxies never existed, ensuring the signature remains mathematically identical whether the mesh is enabled or disabled.

### **9.3 Degraded Observation Using a Structural Null**

**Scenario:** A distributed trace is ingested where frontend-app initiates an RPC call to backend-app (evidenced by a client span with a specific parent\_id), but the materialization window closes before the server span generated by backend-app arrives at the collector.

* **Injection Execution:** The graph assembler identifies the dangling structural edge. It injects a NULL\_DOWNSTREAM\_PEER virtual node to anchor the graph.5  
* **WL Computation:** frontend-app calculates its wl\_hash\_1 by hashing its own wl\_hash\_0 combined with the synthetic wl\_hash\_0 of the NULL\_DOWNSTREAM\_PEER. This guarantees the resulting topology signature accurately reflects the degraded nature of the observation without discarding the valid frontend-app telemetry data.

### **9.4 Precedence Resolution**

**Scenario:** A Java service drops a connection to a Redis cache cluster. The high-cardinality telemetry contains both an explicit code-level error.type=java.net.SocketTimeoutException and an attached internal span status mapping to an HTTP 500 server error.

* **Resolution Engine Execution:**  
  1. The semantic derivation phase checks for Explicit Exception Typology. It identifies java.net.SocketTimeoutException.  
  2. The engine immediately maps this to the canonical FAULT\_TIMEOUT deviation type.  
  3. Because the highest precedence rule was satisfied, the engine halts evaluation of lower-priority signals (the generic HTTP 500 status code is intentionally ignored for the derivation process).  
* **Result:** The baseline tuple's deviation.type is set strictly and consistently to FAULT\_TIMEOUT.

## **10\. Technical Failure Modes of the Closure**

While this closure provides a highly defensible and structurally sound V1 contract, the proposing team must acknowledge the engineering tradeoffs and technical failure modes inherent to this design:

1. **Hash Collision in Massive Isomorphic Topologies:** The Weisfeiler-Lehman algorithm is mathematically known to fail on highly symmetrical graphs (e.g., perfect tori or perfectly symmetric ring topologies) where all nodes share identical iteration-0 labels and identical neighborhood degrees.3 If an observational slice consists of a massively replicated actor-model framework where 50 identical anonymous workers communicate in a perfect ring, WL will converge to identical labels for all nodes, failing to distinguish their individual structural positioning. The V1 architecture accepts this limitation as a negligible risk in standard microservice architectures.  
2. **Serialization CPU Overhead:** Enforcing RFC 8785 JSON canonicalization requires allocating new in-memory structures and performing UTF-16 lexicographical sorting on all keys prior to BLAKE3 hashing.14 In ultra-high-throughput data ingestion systems, this stringent string manipulation overhead can become a CPU bottleneck compared to hashing raw, un-sorted byte buffers.  
3. **Loss of High-Cardinality Telemetry for Diagnosis:** By squashing highly precise code-level error traces (e.g., java.net.UnknownHostException) into abstract canonical buckets (e.g., FAULT\_DISCONNECT), the resulting SignalSignature cannot be used directly to diagnose the exact root cause of an outage.1 It functions strictly as a correlative identity marker for pattern matching, shifting diagnostic responsibilities to downstream log-retention platforms.  
4. **Gateway Boundary Truncation Risks:** Retaining API Gateways as pass-through boundaries means the topological signature relies heavily on the gateway's internal routing stability.53 If an infrastructure team reconfigures the gateway to split traffic invisibly behind the scenes, the downstream topological shift will irrevocably alter the wl\_hash signatures, potentially breaking upstream historical correlation baselines.

## **11\. Final Decision Matrix**

The following matrix represents the definitive technical closure recommendations to transition the V1 Generation Contract from Work In Progress (WIP) to Release Candidate (RC), facilitating immediate implementation planning.

| Topic | Recommended Decision | Status | Rationale |
| :---- | :---- | :---- | :---- |
| **Pipeline Sequencing** | Semantic Derivation before Label Synthesis & Hashing | RC | Ensures node equivalence classes are stabilized before multiset aggregation. Eliminates duplicate mapping rules in the structural reduction phase. |
| **Byte-Level Serialization** | JSON Canonicalization Scheme (RFC 8785\) | RC | Provides infrastructure-grade, strict, zero-dependency, byte-identical JSON sorting and float formatting.14 Solves native Protobuf determinism flaws. |
| **Hashing Primitive** | BLAKE3 | RC | Cryptographic collision resistance prevents adversarial or auto-generated payload collisions.21 Massive SIMD parallelism vastly outperforms SHA-256.22 |
| **Digest Length** | 16 bytes (Internal WL Iterations), 32 bytes (Final Signature) | RC | 16-byte internal saves memory and guarantees adequate ![][image2] resistance (sufficient for local graphs).4 32-byte final ensures absolute global uniqueness. |
| **Iteration-0 Tuple** | \[canonical\_identity, interaction.type, deviation.type, structural\_role\] | RC | Replaces service.name with a broader semantic identity accommodating uninstrumented infra (e.g., database hosts). Adds structural role for WL topological clarity. |
| **Interaction Vocab** | 8 canonical OTel-aligned types (HTTP, RPC, MSG, DB, etc.) | RC | Reduces massive protocol fragmentation into deterministic behavioral intent.34 |
| **Deviation Vocab** | 7 canonical states (NORMAL, TIMEOUT, DISCONNECT, RESOURCE, INTERNAL, UNAUTHORIZED, UNKNOWN) | RC | Squashes infinite exception classes and HTTP codes into manageable, stable fault domains.30 |
| **Precedence Rules** | Strict Hierarchy: Exception ![][image1] Domain Explicit ![][image1] 5xx ![][image1] 4xx ![][image1] Unset | RC | Guarantees deterministic state derivation when multiple telemetry spans or attributes conflict within a sealed window.43 |
| **Reduction Rules** | Collapse Sidecars; Retain Gateways, Load Balancers, & Brokers | RC | Normalizes the graph regardless of underlying Service Mesh implementation, isolating application architecture from infrastructure noise.9 |
| **Structural Nulls** | Inject NULL\_ROOT, NULL\_DOWNSTREAM, NULL\_UPSTREAM | RC | Ensures missing telemetry deterministically alters the WL hash without failing the entire computation.5 |
| **Concurrency & Store** | Defer exact SDK threading / retention buffer limits | WIP | SDK-specific operational detail that varies by language; does not block abstract architectural closure.1 |
| **Anomaly Scoring** | Reject mathematical/ML significance scoring for V1 | Rejected | ML imputation destroys byte-level determinism.6 V1 strictly requires static topology structures. |

#### **Bibliografia**

1. OBSERVATIONAL-DOMAIN-IMPLEMENTATION-CONTRACT-DRAFT.tmp.md  
2. Weisfeiler-lehman Test: A Comprehensive Guide for 2025 \- Schattenkodierer \- Shadecoder, accesso eseguito il giorno aprile 12, 2026, [https://www.shadecoder.com/de/topics/weisfeiler-lehman-test-a-comprehensive-guide-for-2025](https://www.shadecoder.com/de/topics/weisfeiler-lehman-test-a-comprehensive-guide-for-2025)  
3. The Weisfeiler-Leman algorithm and estimation on graphs \- Alex Smola, accesso eseguito il giorno aprile 12, 2026, [http://alex.smola.org/posts/27-weisfeiler-lehman/](http://alex.smola.org/posts/27-weisfeiler-lehman/)  
4. weisfeiler\_lehman\_graph\_hash — NetworkX 3.6.1 documentation, accesso eseguito il giorno aprile 12, 2026, [https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph\_hashing.weisfeiler\_lehman\_graph\_hash.html](https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.graph_hashing.weisfeiler_lehman_graph_hash.html)  
5. Common Issues with Data in Honeycomb, accesso eseguito il giorno aprile 12, 2026, [https://docs.honeycomb.io/troubleshoot/common-issues/data-in-honeycomb](https://docs.honeycomb.io/troubleshoot/common-issues/data-in-honeycomb)  
6. Handling missing data in research \- PMC \- NIH, accesso eseguito il giorno aprile 12, 2026, [https://pmc.ncbi.nlm.nih.gov/articles/PMC11101000/](https://pmc.ncbi.nlm.nih.gov/articles/PMC11101000/)  
7. DETECTING MISSING TELEMETRY DATA COLLECTED FROM AN INSTRUMENTED APPLICATION \- Technical Disclosure Commons, accesso eseguito il giorno aprile 12, 2026, [https://www.tdcommons.org/cgi/viewcontent.cgi?article=8071\&context=dpubs\_series](https://www.tdcommons.org/cgi/viewcontent.cgi?article=8071&context=dpubs_series)  
8. Service Mesh: Benefits, Challenges, and 7 Key Concepts \- Tigera, accesso eseguito il giorno aprile 12, 2026, [https://www.tigera.io/learn/guides/service-mesh/](https://www.tigera.io/learn/guides/service-mesh/)  
9. Topology | Kiali, accesso eseguito il giorno aprile 12, 2026, [https://kiali.io/docs/features/topology/](https://kiali.io/docs/features/topology/)  
10. Understanding Sidecar and Service Mesh: A Beginner's Guide to Kubernetes Patterns | by Dinesh Arney | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@dinesharney/understanding-sidecar-and-service-mesh-a-beginners-guide-to-kubernetes-patterns-787c6d90a96e](https://medium.com/@dinesharney/understanding-sidecar-and-service-mesh-a-beginners-guide-to-kubernetes-patterns-787c6d90a96e)  
11. Performance and Scalability \- Istio, accesso eseguito il giorno aprile 12, 2026, [https://istio.io/latest/docs/ops/deployment/performance-and-scalability/](https://istio.io/latest/docs/ops/deployment/performance-and-scalability/)  
12. Semantic conventions for messaging client metrics \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/messaging/messaging-metrics/](https://opentelemetry.io/docs/specs/semconv/messaging/messaging-metrics/)  
13. Semantic conventions for Kafka \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/messaging/kafka/](https://opentelemetry.io/docs/specs/semconv/messaging/kafka/)  
14. json-canon: A Strict RFC 8785 Implementation in Go for Deterministic JSON, accesso eseguito il giorno aprile 12, 2026, [https://dev.to/lenny321/json-canon-a-strict-rfc-8785-implementation-in-go-for-deterministic-json-3mfg](https://dev.to/lenny321/json-canon-a-strict-rfc-8785-implementation-in-go-for-deterministic-json-3mfg)  
15. RFC 8785: JSON Canonicalization Scheme (JCS), accesso eseguito il giorno aprile 12, 2026, [https://www.rfc-editor.org/rfc/rfc8785](https://www.rfc-editor.org/rfc/rfc8785)  
16. Protobuf vs JSON: Performance, Efficiency & API Speed \- Gravitee, accesso eseguito il giorno aprile 12, 2026, [https://www.gravitee.io/blog/protobuf-vs-json](https://www.gravitee.io/blog/protobuf-vs-json)  
17. RFC 8785: JSON Canonicalisation Scheme · nlohmann json · Discussion \#2612 \- GitHub, accesso eseguito il giorno aprile 12, 2026, [https://github.com/nlohmann/json/discussions/2612](https://github.com/nlohmann/json/discussions/2612)  
18. RFC 8785 \- JSON Canonicalization Scheme (JCS) \- IETF Datatracker, accesso eseguito il giorno aprile 12, 2026, [https://datatracker.ietf.org/doc/rfc8785/](https://datatracker.ietf.org/doc/rfc8785/)  
19. The JSON Canonicalisation Scheme (RFC 8785\) in action and how to secure JSON objects with HMAC \- Connect2id, accesso eseguito il giorno aprile 12, 2026, [https://connect2id.com/blog/how-to-secure-json-objects-with-hmac](https://connect2id.com/blog/how-to-secure-json-objects-with-hmac)  
20. SHA3-256 vs xxHash | Compare Leading Cryptographic Hashing Algorithms \- SSOJet, accesso eseguito il giorno aprile 12, 2026, [https://ssojet.com/compare-hashing-algorithms/sha3-256-vs-xxhash](https://ssojet.com/compare-hashing-algorithms/sha3-256-vs-xxhash)  
21. BLAKE3 is just as secure as SHA256 but an order of magnitude faster Is this not... | Hacker News, accesso eseguito il giorno aprile 12, 2026, [https://news.ycombinator.com/item?id=45370472](https://news.ycombinator.com/item?id=45370472)  
22. Performance Evaluation of Hashing Algorithms on Commodity Hardware \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2407.08284v1](https://arxiv.org/html/2407.08284v1)  
23. BLAKE3 in Dart | Hashing and Validation Across Programming Languages \- MojoAuth, accesso eseguito il giorno aprile 12, 2026, [https://mojoauth.com/hashing/blake3-in-dart](https://mojoauth.com/hashing/blake3-in-dart)  
24. the official Rust and C implementations of the BLAKE3 cryptographic hash function \- GitHub, accesso eseguito il giorno aprile 12, 2026, [https://github.com/BLAKE3-team/BLAKE3](https://github.com/BLAKE3-team/BLAKE3)  
25. The BLAKE3 Hashing Framework \- IETF, accesso eseguito il giorno aprile 12, 2026, [https://www.ietf.org/archive/id/draft-aumasson-blake3-00.html](https://www.ietf.org/archive/id/draft-aumasson-blake3-00.html)  
26. BLAKE-3: a secure, fast, and parallelizable cryptographic hash function : r/rust \- Reddit, accesso eseguito il giorno aprile 12, 2026, [https://www.reddit.com/r/rust/comments/1dt409t/blake3\_a\_secure\_fast\_and\_parallelizable/](https://www.reddit.com/r/rust/comments/1dt409t/blake3_a_secure_fast_and_parallelizable/)  
27. Semantic Conventions \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/otel/semantic-conventions/](https://opentelemetry.io/docs/specs/otel/semantic-conventions/)  
28. How to Fix 'Resource Attributes Missing' in OpenTelemetry \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-24-opentelemetry-resource-attributes-missing/view](https://oneuptime.com/blog/post/2026-01-24-opentelemetry-resource-attributes-missing/view)  
29. Weisfeiler-Lehman Graph Kernels \- Journal of Machine Learning Research, accesso eseguito il giorno aprile 12, 2026, [https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf](https://www.jmlr.org/papers/volume12/shervashidze11a/shervashidze11a.pdf)  
30. Error | OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/registry/attributes/error/](https://opentelemetry.io/docs/specs/semconv/registry/attributes/error/)  
31. Semantic conventions for OpenTelemetry SDK metrics, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/otel/sdk-metrics/](https://opentelemetry.io/docs/specs/semconv/otel/sdk-metrics/)  
32. Observability by Design: Unlocking Consistency with OpenTelemetry Weaver, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/blog/2025/otel-weaver/](https://opentelemetry.io/blog/2025/otel-weaver/)  
33. OpenTelemetry Semantic Conventions and How to Avoid Broken Observability \- USENIX, accesso eseguito il giorno aprile 12, 2026, [https://www.usenix.org/conference/srecon25americas/presentation/gurumurthy](https://www.usenix.org/conference/srecon25americas/presentation/gurumurthy)  
34. Messaging | OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/registry/attributes/messaging/](https://opentelemetry.io/docs/specs/semconv/registry/attributes/messaging/)  
35. Semantic conventions for RPC spans \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/rpc/rpc-spans/](https://opentelemetry.io/docs/specs/semconv/rpc/rpc-spans/)  
36. Semantic conventions for messaging spans \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/](https://opentelemetry.io/docs/specs/semconv/messaging/messaging-spans/)  
37. Semantic conventions for HTTP spans \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/http/http-spans/](https://opentelemetry.io/docs/specs/semconv/http/http-spans/)  
38. Semantic conventions for HTTP metrics | OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/http/http-metrics/](https://opentelemetry.io/docs/specs/semconv/http/http-metrics/)  
39. How to Use OpenTelemetry Semantic Conventions for Standardized Telemetry \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-07-opentelemetry-semantic-conventions/view](https://oneuptime.com/blog/post/2026-01-07-opentelemetry-semantic-conventions/view)  
40. Configuring Custom Attributes for Traces, Spans and Metrics \- Broadcom TechDocs, accesso eseguito il giorno aprile 12, 2026, [https://techdocs.broadcom.com/us/en/ca-enterprise-software/layer7-api-management/api-gateway/11-2/install-configure-upgrade/configuring-opentelemetry-for-the-gateway/configuring-custom-attributes-for-traces-spans-and-metrics.html](https://techdocs.broadcom.com/us/en/ca-enterprise-software/layer7-api-management/api-gateway/11-2/install-configure-upgrade/configuring-opentelemetry-for-the-gateway/configuring-custom-attributes-for-traces-spans-and-metrics.html)  
41. Semantic conventions for CICD metrics \- OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/cicd/cicd-metrics/](https://opentelemetry.io/docs/specs/semconv/cicd/cicd-metrics/)  
42. Semantic conventions for network metrics | OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/hardware/network/](https://opentelemetry.io/docs/specs/semconv/hardware/network/)  
43. \`Span\#setStatus()\` does not enforce StatusCode precedence rules per specification · Issue \#6455 · open-telemetry/opentelemetry-js \- GitHub, accesso eseguito il giorno aprile 12, 2026, [https://github.com/open-telemetry/opentelemetry-js/issues/6455](https://github.com/open-telemetry/opentelemetry-js/issues/6455)  
44. How to Fix 'Timeout' Errors in OpenTelemetry Export \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-24-opentelemetry-timeout-errors/view](https://oneuptime.com/blog/post/2026-01-24-opentelemetry-timeout-errors/view)  
45. Handling error rate in OpenTelemetry and New Relic, accesso eseguito il giorno aprile 12, 2026, [https://newrelic.com/blog/observability/error-rate-opentelemetry-and-new-relic](https://newrelic.com/blog/observability/error-rate-opentelemetry-and-new-relic)  
46. General attributes | OpenTelemetry, accesso eseguito il giorno aprile 12, 2026, [https://opentelemetry.io/docs/specs/semconv/general/attributes/](https://opentelemetry.io/docs/specs/semconv/general/attributes/)  
47. Detecting Anomalies in Systems for AI Using Hardware Telemetry \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2510.26008v2](https://arxiv.org/html/2510.26008v2)  
48. Technical Report: Performance Comparison of Service Mesh Frameworks: the MTLS Test Case \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2411.02267v1](https://arxiv.org/html/2411.02267v1)  
49. Chapter 2: Istio & Envoy \- Kubernetes Guides \- Apptio, accesso eseguito il giorno aprile 12, 2026, [https://www.apptio.com/topics/kubernetes/devops-tools/istio-envoy/](https://www.apptio.com/topics/kubernetes/devops-tools/istio-envoy/)  
50. Topology Mapping Overview | LogicMonitor, accesso eseguito il giorno aprile 12, 2026, [https://www.logicmonitor.com/support/forecasting/topology-mapping/topology-mapping-overview](https://www.logicmonitor.com/support/forecasting/topology-mapping/topology-mapping-overview)  
51. Topology in ArcGIS—ArcGIS Pro | Documentation, accesso eseguito il giorno aprile 12, 2026, [https://pro.arcgis.com/en/pro-app/latest/help/data/topologies/topology-in-arcgis.htm](https://pro.arcgis.com/en/pro-app/latest/help/data/topologies/topology-in-arcgis.htm)  
52. Connect | Kiali, accesso eseguito il giorno aprile 12, 2026, [https://kiali.io/docs/tutorials/travels/05-connect/](https://kiali.io/docs/tutorials/travels/05-connect/)  
53. Chapter 1\. Service Mesh 2.x | Service Mesh | OpenShift Container Platform | 4.8 | Red Hat Documentation, accesso eseguito il giorno aprile 12, 2026, [https://docs.redhat.com/en/documentation/openshift\_container\_platform/4.8/html/service\_mesh/service-mesh-2-x](https://docs.redhat.com/en/documentation/openshift_container_platform/4.8/html/service_mesh/service-mesh-2-x)  
54. From edge to multi-cluster mesh: Deploy globally distributed applications through GKE Gateway and Cloud Service Mesh | Cloud Architecture Center | Google Cloud Documentation, accesso eseguito il giorno aprile 12, 2026, [https://docs.cloud.google.com/architecture/build-apps-using-gateway-and-cloud-service/deployment](https://docs.cloud.google.com/architecture/build-apps-using-gateway-and-cloud-service/deployment)  
55. Enterprise Service Mesh: Reference Architecture with OpenShift & Istio | Kong Inc., accesso eseguito il giorno aprile 12, 2026, [https://konghq.com/blog/engineering/service-mesh-reference-architecture-openshift-istio-kong](https://konghq.com/blog/engineering/service-mesh-reference-architecture-openshift-istio-kong)  
56. Setting up service graph \- Product Documentation \- NetScaler, accesso eseguito il giorno aprile 12, 2026, [https://docs.netscaler.com/en-us/netscaler-console-service/application-analytics-and-management/service-graph/service-graph-begin.html](https://docs.netscaler.com/en-us/netscaler-console-service/application-analytics-and-management/service-graph/service-graph-begin.html)  
57. Service Graph Design with Cisco ACI (Updated to Cisco APIC Release 5.2) White Paper, accesso eseguito il giorno aprile 12, 2026, [https://www.cisco.com/c/en/us/solutions/collateral/data-center-virtualization/application-centric-infrastructure/white-paper-c11-2491213.html](https://www.cisco.com/c/en/us/solutions/collateral/data-center-virtualization/application-centric-infrastructure/white-paper-c11-2491213.html)  
58. How to Debug Missing Spans in OpenTelemetry Distributed Traces \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-02-06-debug-missing-spans-opentelemetry-distributed-traces/view](https://oneuptime.com/blog/post/2026-02-06-debug-missing-spans-opentelemetry-distributed-traces/view)  
59. How to Implement OpenTelemetry Span Limits \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-30-opentelemetry-span-limits/view](https://oneuptime.com/blog/post/2026-01-30-opentelemetry-span-limits/view)  
60. Navigating Missing Data: A Practical Guide to Handling Null Values in Your Dataset | by Pranav Khairnar | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@pranavkhairnar/navigating-missing-data-a-practical-guide-to-handling-null-values-in-your-dataset-df8032a09db6](https://medium.com/@pranavkhairnar/navigating-missing-data-a-practical-guide-to-handling-null-values-in-your-dataset-df8032a09db6)  
61. \[2306.14206\] Weisfeiler-Lehman Graph Kernel Method: A New Approach to Weak Chemical Tagging \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/abs/2306.14206](https://arxiv.org/abs/2306.14206)  
62. Binary Hashing: Motivations and Algorithms \- River Loop Security, accesso eseguito il giorno aprile 12, 2026, [https://riverloopsecurity.com/blog/2019/11/binary-hashing-intro/](https://riverloopsecurity.com/blog/2019/11/binary-hashing-intro/)  
63. Beyond Weisfeiler–Lehman with Local Ego-Network Encodings \- MDPI, accesso eseguito il giorno aprile 12, 2026, [https://www.mdpi.com/2504-4990/5/4/63](https://www.mdpi.com/2504-4990/5/4/63)

[image1]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABEAAAAUCAYAAABroNZJAAAAaElEQVR4XmNgGAWjACuYDMSc6IKkgplA7IkuSCqwBOId6ILkACkgjkQWUAZiBzLwKyBeyAAFVUC8mwz8HIh/M1AIjgOxOrogsYAFiK+iC5IKgoG4D12QVLARiE3RBUkFhUDMjC448AAA55UXrgFu2bsAAAAASUVORK5CYII=>

[image2]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABUAAAAUCAYAAABiS3YzAAABKUlEQVR4Xu2TsStFcRTHjxRlYTAYxC4pgywIf4Cyslj1oshiMEksSqw2i6SwWhUlk4ESeaVMFv4BPuf9zu/d46T0Xm+ST32695zv7fT73fu7In+VNxy0+zsfGLd45RsTeILveI8dPjS27dqMLz4wbvDSN55xAWfwDB+x0+VDOOnqSDfuiFtpD45W48QnHrt6CedxA49w02XKgYShuu2VapzQoWrur+NwEVeGNJmn2CZh6AW+5sKIQ/XV9Bax7GMLzuGs9b4N1W0t58LIQ6es7se+Iq6sVNnDNfMay/mBn9CBZUmryZTs2irp+EQOJXx9z66k7TaMaUmrbBgD+IFbMaiXLnzCVdcbwxFX18w5jgcfJP1JdbEoxRGKtrvnakLPVxymxh/in9/5Av2wRTNRonb4AAAAAElFTkSuQmCC>

[image3]: <data:image/png;base64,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>

[image4]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACgAAAAZCAYAAABD2GxlAAACaUlEQVR4Xu2XS6hOYRSGX/fcI5SBkgG5DBAliZIyMXYZuUQpM5SiTFyS5JaUUqJkoBgQUkoUkpQBBm6FEQqJksT7/uvf/157/d+3z9/pnAycp97Ov9/1fXuv/V3Wtw/Qx79lFLWfekSNDjFdP6UWBT/FBGpNNOuYTe2OZmAa9YL601S/ahjXqD3Bq+M7NT+aOU5Sz6IZuEP9ph5Qh0NMvKcGR9MxKVxfpJ5T/YOf5CZsVKbGgOMDNTmaTcZTO6PpWEz9pIY4bx7smeudl0TroZi2GyHmWRYNx5NodMgG2HOXx4BnCcoE9ZZjquEGWqODotlkCqxvd5gO67s3Bjybqbcok9RbRXZFw7EK3U9QfKJuR9NzjDqLMsnr1XCDu9FwHEQ+wdWw3a2ylEP31vpOMhF285nUjOZvaYtroxF66K4jV5FOUDtUm0Ll6BU1shpucRrp/g00ne/c9T1YY5+QbrDPXUduUV+jSdY1/y5FTQKonwFcgDUo2IRyFAvewMpEDo3gr2g6zqMmAVhNTcYHwN58ofOGU99QdlBdVMUf2GrRzjlkHkDGUT9gR2COM8j019C/RPuRdQLWYSy1kbpSDbdxBJkHkK2w2HZqLTWnGm5wCaH/ZWoubOeoSKc4Chvdj9SCEIuoRuYS/EI9hs1AqlQNhfXVUmtRrLED3gzo6FKbrqZX6CxVLUuhY0zFX5svhda2nqOZalEkOMybCXRjTUsnnEL+pKlDS0AzVcllFrXDGz2APsVWRrMD7lPHo9lbfIZtvE7RB8ahaPYmK6jX1IgYyKAjtaNvwZ5kG+xs7wp9C8Z/Gfr4P/gLunqD5h2ak4gAAAAASUVORK5CYII=>

[image5]: <data:image/png;base64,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>