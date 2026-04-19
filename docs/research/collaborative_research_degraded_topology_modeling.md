# **Observational Bounded Context: Degraded-Topology Closure and Deterministic Comparability**

## **1\. What is already strong and should be preserved**

The foundational principles driving the current architectural model demonstrate a highly sophisticated understanding of distributed observability constraints. Several structural choices within the existing proposal exhibit robust theoretical grounding and must be preserved to ensure the absolute integrity of the Observational Bounded Context. The proposing team has successfully identified the core tensions in modeling partial failures within complex, dynamic systems, and their initial axioms provide an excellent platform for subsequent refinement.

### **1.1 Strict Separation of Exact Identity from Diagnostic Correlation**

The foremost strength of the current direction is the unwavering insistence that the SignalSignature must remain an exact, factual identity artifact for the materialized observation, independent of any assumptions regarding missing data. In many conventional distributed systems, exact architectural identity is frequently and dangerously conflated with probabilistic correlation or heuristic diagnostic grouping. By strictly maintaining that a complete observation and a degraded observation must not collapse into the same exact signature under any circumstances, the architecture preserves the fundamental rule of factual observability: an observation records what was actually seen, not what was supposed to be seen.

If an external system requires anomaly grouping, trend analysis, or probabilistic correlation, that capability belongs in an entirely separate analytical bounded context, not within the core factual emission of the SignalSignature.1 Preserving this strict separation prevents the pollution of the foundational data layer with subjective or context-dependent interpretations. This design choice correctly treats the observational output as an immutable ledger of system state traversal, ensuring that any subsequent diagnostic or analytical operations are built upon an unassailable factual foundation.

### **1.2 Rejection of Probabilistic and Machine Learning-Driven Imputation**

The explicit exclusion of fuzzy, probabilistic, machine learning-driven, or heuristic similarity mechanisms from the core domain model is a critical architectural victory that must be defended against future scope creep. Complex network analysis and structural graph topology research consistently indicate that applying probabilistic algorithms or neural network embeddings to structural integrity problems introduces non-deterministic state drift and destroys reproducibility.1

If degraded observations were handled via silent omission or best-effort statistical imputation—such as attempting to guess the missing subgraph based on historical patterns—the architecture would surrender its core mandate of determinism. By ruling out these modalities entirely, the proposing team correctly prioritizes topological correctness and mathematical reproducibility over superficial data completeness. This decision aligns with rigorous mathematical approaches to temporal networks and multidimensional conceptual views, where the factual representation of the network topology at a specific point in time is paramount, and any imputation represents a corruption of that temporal reality.1

### **1.3 Explicit Governed Placeholder Mechanics**

The decision to represent degraded topologies through explicit governed placeholder mechanics, rather than silent omission, aligns perfectly with advanced multidimensional modeling methodologies and structural graph theory.3 In complex structural graphs, a missing node (silent omission) creates an unresolvable mathematical ambiguity: it becomes logically impossible to distinguish between a node that legitimately does not exist within the system and a node that simply could not be observed due to a transient failure, timeout, or permission boundary.

The commitment to a formalized Structural Null ensures that the absence of data is treated as a deterministic, recorded event rather than an implicit processing failure.5 This guarantees that degraded closure remains fully governed and that the topology of the failure itself becomes a first-class citizen within the observability model. In multidimensional modeling, the concept of the structural null is essential when dependencies within the data imply that certain values cannot exist or cannot be reached, effectively preventing the generation of confusing or invalid analytical results downstream.7 By adopting this concept, the proposing team ensures that the boundaries of observability are explicitly mapped.

### **1.4 Adjacency of Deterministic Comparability**

The hypothesis that deterministic similarity should live as an adjacent comparison contract, rather than as a fuzzy grouping algorithm baked inside the emitted object, is architecturally sound and elegantly decouples two distinct operational concerns. This separation ensures that the SignalSignature remains lightweight, performant, and mathematically pure—acting as a strict cryptographic representation of the observed topology—while the high computational complexity of sub-graph isomorphism or partial graph matching is offloaded to a specialized domain service or comparability payload.1

This architectural pattern mirrors the separation between basic cryptographic identity (the hash) and advanced structural signature proofs (the verification of subsets) seen in secure data publishing and redactable graph hashing.9 By keeping the comparability mechanics adjacent, the system can evolve its querying and matching algorithms without necessitating breaking changes to the core SignalSignature generation logic.

## **2\. What is still underdefined**

While the high-level objectives and boundaries of the proposed model are highly defensible, the mechanical transition from degraded-boundary metadata to deterministic topological representation contains several critical ambiguities. These areas require rigorous mathematical and structural stabilization before the architecture can be considered mature and ready for implementation.

### **2.1 The Topographical Bounds of the Structural Null**

The current model proposes a Structural Null but leaves its exact topological boundaries underdefined. It is not currently clear whether a Structural Null represents a single missing entity, a missing collection of entities, an unresolvable relation, or an entirely inaccessible subgraph. In graph theory and logical model theory, a structural null must possess a definitive and unambiguous scope to maintain the structural integrity of the wider graph.6

For example, if a traversal degrades at a parent node due to a timeout, does the Structural Null stand in for the parent itself, or does it stand in for the specific edge connecting the origin to the parent? Furthermore, if the system was expecting to retrieve a list of children but failed, does the system generate one Structural Null for the collection, or does it generate a Structural Null for each expected child? The architecture must explicitly define whether the Structural Null operates as a terminal leaf node (a logical "virtual node") or an edge-terminating boundary condition, as this distinction fundamentally alters the resulting graph hash and affects all downstream comparability operations.3

### **2.2 Handling of Nested, Concurrent, and Intersecting Degradations**

Distributed observability graphs frequently encounter cascading failures or multi-vector degradations, where multiple issues occur simultaneously or sequentially within the same traversal path. The documentation currently does not define the deterministic behavior when multiple degraded boundaries intersect or nest within one another.

Consider a scenario where a traversal encounters a predefined maximum depth limit, but simultaneously encounters a strict permission denial at that exact boundary. Which boundary condition takes precedence in the resulting metadata? Is it recorded as a depth truncation or a security truncation? Without a deterministic hierarchy of degradation types and strict precedence rules, the system risks race conditions in the generation of the SignalSignature. This would lead to non-reproducible hashes for identical underlying system states, violating the core determinism constraint.

### **2.3 The Semantic Scope and Stability of the depth Metric**

The proposed depth field in the exploratory DegradedBoundaryMarker shape is conceptually promising as a metadata point, but practically ambiguous and highly fragile in execution. Does depth refer to the logical depth of the graph traversal relative to an arbitrary root node, or the physical network depth of the remote procedure calls?

If the observed graph contains cyclic references, bidirectional relations, or highly interconnected nodes—common in temporal networks and social or biological modeling—the concept of "depth" becomes mathematically unstable without a rigorously defined spanning tree or Directed Acyclic Graph (DAG) projection.12 A node might be reached via a path of length two in one traversal and a path of length four in another, depending on the network routing or caching behavior. If depth is included in the signature hash, identical structural subgraphs could yield different hashes simply because they were discovered via different traversal lengths. The precise metric governing depth must be explicitly codified, or alternatively, replaced with a more stable topological identifier to prevent structural variations caused by temporal routing accidents.

### **2.4 Mechanics of the Comparability Contract**

The assertion that deterministic comparability should exist as an "adjacent comparison contract" is correct in principle but completely lacking in structural definition. It remains unclear how this contract will be invoked, where its payloads will be stored, and crucially, how it avoids requiring the total retention of massive, pre-hashed structural tuples.

If the comparability contract requires loading the full, unhashed observation into memory to perform subgraph matching or isomorphism checks, it will create severe memory bloat, high latency, and computational bottlenecks during high-throughput ingestion. Graph matching is notoriously expensive, often bordering on NP-complete for general unconstrained graphs.4 The architecture must define a mechanism for comparability that operates exclusively on efficient mathematical proofs or hash structures, rather than raw data reconstruction.

## **3\. What is likely wrong or too risky**

Several elements currently under exploration by the proposing team introduce unacceptable levels of risk, primarily by threatening the core invariants of absolute determinism and strict exact identity. These elements represent a divergence from the factual mandate of the Bounded Context and must be stripped or fundamentally reframed to protect the architectural integrity of the system.

### **3.1 Speculative Identity: The Danger of expectedRelation and selectorFamily**

The inclusion of expectedRelation and selectorFamily within the exploratory DegradedBoundaryMarker is highly dangerous and architecturally flawed. These fields implicitly suggest that the degraded boundary should attempt to record what *should* have been present, rather than strictly what *was* present. This introduces several critical failure vectors:

1. **Violation of Factuality**: The Observational Bounded Context is explicitly mandated to remain factual and deterministic. Recording an "expected" relation or a speculative selector family introduces hypothesis, prediction, and state-inference into what must remain a purely factual artifact.  
2. **Schema Coupling and Temporal Fragility**: Expectations are inherently bound to a specific point-in-time schema. If the system schema evolves—for example, if a specific entity relationship is deprecated or renamed—the expectedRelation recorded in historical degraded boundaries will suddenly become invalid or semantically meaningless. This breaks deterministic comparability across different versions of the system, rendering historical SignalSignatures orphaned or incomparable.  
3. **Non-Determinism via Polymorphism**: In highly dynamic or polymorphic distributed systems, the identity of a missing node might be conditional based on runtime state. Guessing the selectorFamily of an unreached node introduces runtime accidents. If the system guesses incorrectly, it emits a false factual record.

The Structural Null must represent the undeniable *fact* of the boundary limitation, completely agnostic to the unobserved, speculative territory beyond that boundary.

### **3.2 Raw Unhashed Structural Tuples as Comparison Payloads**

The current proposal to retain pre-hashed structural tuples to facilitate the comparability contract is far too heavy and scales extremely poorly. Storing raw structural tuples alongside the SignalSignature drastically bloats the storage requirements of the observability pipeline and shifts an immense computational burden onto the read-path.

Furthermore, retaining raw tuples bypasses the privacy, confidentiality, and boundary encapsulation guarantees provided by cryptographic hashing. In systems managing sensitive or heavily redacted data structures, exposing the raw tuples of the graph defeats the purpose of emitting a condensed signature.9 As previously noted, subgraph isomorphism and partial graph matching on raw data is a computationally intensive problem 15; attempting to perform these comparability checks on raw structural tuples in real-time represents a fundamental optimization failure that will degrade system performance under load.

### **3.3 Edit-Distance and Hamming-Distance Comparability Modalities**

If the proposing team is considering any form of edit-distance, Levenshtein distance, or Hamming-distance approach over the generated cryptographic digests to establish deterministic similarity, this direction must be categorically rejected.

Cryptographic hash functions (such as SHA-256, BLAKE3, or standard Keccak variants) rely on the strict avalanche effect, a property designed to ensure that even a single bit change in the input data results in a fundamentally different, uncorrelated hash output.16 Consequently, analyzing the Hamming distance between two standard cryptographic hashes provides absolutely zero information regarding the structural similarity or the edit-distance of the underlying graphs.18 Deterministic comparability cannot rely on measuring the bitwise distance between monolithic hashes; it must rely entirely on the structured, logical composition of the sub-hashes themselves.

### **3.4 Implicit Ordering in Signature Generation**

Any mechanism that generates a SignalSignature without explicitly enforcing the absolute canonical sorting of all edges, child nodes, and metadata is fatally flawed. Distributed systems naturally exhibit non-deterministic response times, network jitter, and variable execution latencies.

If node A and node B are queried in parallel during an observation, and both subsequently degrade due to timeouts, the order in which their respective Structural Nulls are appended to the graph representation must not depend on which timeout resolved first. If the architecture allows timing accidents to perturb the topological sequence, then the hash of ![][image1] could arbitrarily flip to ![][image2]. This would result in completely different SignalSignatures being generated for the exact same underlying degraded topology, utterly failing the reproducibility constraint.20

## **4\. Recommended design direction**

To successfully resolve the inherent tensions between strict exact identity, deterministic degraded closure, and sound mathematical comparability, the architecture must abandon the monolithic hash approach. Instead, the team should adopt a **Structural Signature framework built upon a Merkle-based Directed Acyclic Graph (DAG)**.9

This recommended direction represents a **conceptual reframing** of how signatures and their corresponding comparability payloads are generated, while acting as an **incremental refinement** to the proposed boundary metadata mechanics.

### **4.1 The Bipartite Identity Architecture**

Instead of treating the SignalSignature as a single hash of a flat, ordered string representing the entire observation, the system must treat the observed episode natively as a logical, hierarchical tree. The output architecture should be divided into two distinct but mathematically linked artifacts:

1. **The Factual Root Hash (SignalSignature)**: A single, exact cryptographic hash representing the ultimate Merkle root of the observed structural topology.24 This root hash satisfies the strict requirement for factual identity. Because a Merkle root is dependent on all child hashes, a degraded observation and a complete observation will flawlessly yield entirely different root hashes, fulfilling the exact identity mandate without requiring probabilistic logic.  
2. **The Structural Comparison Payload (The Merkle Frontier)**: An adjacent payload that contains the intermediate node hashes and the explicit Structural Null markers. This provides the exact mathematical basis required for deterministic comparability, entirely eliminating the need to store raw, pre-hashed domain tuples.9

### **4.2 Redactable Graph Equivalency**

By utilizing a Merkle-based structural signature approach, a degraded observation is mathematically and logically treated as a "redacted" version of a complete observation.9 In advanced cryptographic literature, redactable signatures allow a verifier to explicitly confirm that a given subgraph is a valid, structurally identical subset of a larger supergraph, without ever needing access to the raw data of the missing or redacted nodes.

When an observation inevitably degrades, the instantiated Structural Null serves as the precise redaction boundary. Deterministic comparability is then achieved by mathematically evaluating whether the exact hash of the Structural Null (including its governed metadata) aligns perfectly with the subset hash of the complete observation at that identical topological coordinate.12 This eliminates guesswork and ensures governed, mathematically provable similarity.

### **4.3 Deterministic Subgraph Isomorphism via Posets**

With the Bipartite Identity Architecture in place, comparability should be modeled strictly as a Partially Ordered Set (Poset).26 In this advanced mathematical model, comparability is never treated as a fuzzy percentage (e.g., "these graphs are 92% similar"). Instead, it is evaluated as a strict, deterministic subset relation.

Graph ![][image3] (the degraded observation) is considered definitively comparable to Graph ![][image4] (the complete observation) if and only if ![][image5]. Because the underlying graphs are canonically ordered and hashed via the Merkle tree structure, checking ![][image5] becomes a highly efficient, deterministic array operation: the comparison contract simply requires that the corresponding node hashes in ![][image4] equal the node hashes in ![][image3], up to the exact boundary where ![][image3] terminates in a Structural Null. If the hashes match up to the boundary, the structural subset is proven.

## **5\. Minimum sound degraded-boundary metadata shape**

To preserve absolute deterministic behavior and prevent the introduction of speculative identity, the DegradedBoundaryMarker must be aggressively stripped to its minimum governed shape. The goal is to record the precise mathematical and operational conditions of the boundary itself, nothing more.

### **5.1 Required Fields**

The following fields represent the minimum viable payload necessary to guarantee determinism without violating the factual constraints of the Bounded Context.

| Field Name | Data Type | Purpose & Justification |
| :---- | :---- | :---- |
| boundaryKind | Enum | Defines the topological nature of the degradation (e.g., TRUNCATED\_DEPTH, UNRESOLVED\_REFERENCE, ACCESS\_DENIED, CIRCUIT\_OPEN). This ensures that a transient network timeout does not generate the same exact signature as a hard security rejection, fulfilling the factual observability mandate by accurately describing the *shape* of the boundary.28 |
| closureReason | String (Enum Constant) | A strict, governed, deterministic code indicating the precise system trigger of the closure (e.g., TIMEOUT\_EXCEEDED\_500MS, RATE\_LIMITED\_GLOBAL). This must map to a static set of system constants, not arbitrary diagnostic text or stack traces, to ensure absolute hash reproducibility across identical failure states.28 |
| topologicalCoordinate | String | This critically replaces the ambiguous depth field. It is a canonical dot-notation path (e.g., root.user.invoices.metadata) defining exactly where in the graph the degradation occurred. This provides a robust, unambiguous topological vector regardless of the graph's overall dynamic shape or the traversal algorithm used. |

### **5.2 Rejected Fields**

The following fields must be explicitly banned from the metadata shape due to the severe risks they pose to determinism, schema stability, and factual integrity.

| Field Name | Reason for Exclusion | Architectural Risk |
| :---- | :---- | :---- |
| expectedRelation | Introduces speculative hypothesis. | Violates the factual mandate. Creates extreme fragility against schema evolution. Two identical degradations across different software versions would hash differently if expectations diverge, destroying historical comparability. |
| selectorFamily | Implies unseen structural knowledge. | Assumes knowledge of the remote system's internal routing that could not be validated due to the degradation. Leads directly to runtime accidents and speculative identity. |
| depth (as Integer) | Ambiguous contextual routing. | An integer depth of 3 carries no semantic meaning without knowing the specific traversal path. It introduces identical markers for entirely different branches, leading to catastrophic hash collisions for structurally distinct degradations. |

### **5.3 Optional but Safe Fields**

* **schemaVersion**: A string indicating the specific version of the schema contract active at the exact moment of degradation. This is a purely factual attribute of the boundary and assists the adjacent comparison contract in matching subset rules across long-term schema migrations without breaking determinism.

## **6\. Structural Null semantics and instantiation rules**

The Structural Null cannot be treated casually; it must be rigorously constrained by strict topological rules. It is not an empty JSON value, nor is it a traditional relational database NULL indicating a missing attribute. It is a specific, active topological entity that serves a distinct mathematical purpose in the graph.

### **6.1 Semantic Definition**

The Structural Null must operate exclusively as a **Terminal Virtual Node**.6

* **It is not a missing-node stand-in**: It does not take the place of the domain entity that failed to load.  
* **It is not a missing-relation stand-in**: It does not represent the edge or the traversal line.  
* **It is a topological placeholder**: It represents the definitive, factual termination of a specific traversal path due to explicit external constraints. Semantically, it communicates to the system: *"The observational traversal successfully reached this coordinate and proved definitively that it could proceed no further due to \[boundaryKind\]."*

### **6.2 Instantiation Rules**

To ensure that the Structural Null behaves deterministically under all system conditions, the following instantiation rules must be rigidly enforced by the ingestion engine:

1. **Absolute Terminality**: A Structural Null cannot, under any circumstances, possess child nodes, subsequent relations, or outgoing edges. Once a Structural Null is instantiated at a given topologicalCoordinate, that specific branch of the observation is completely, mathematically, and factually closed.  
2. **Strict Metadata Encapsulation**: The Structural Null must exclusively contain the DegradedBoundaryMarker metadata. It may not carry partial domain data, best-effort fallback values, cached state from previous observations, or diagnostic logging strings. Any deviation from the strict metadata shape corrupts the hash.  
3. **Equivalent Cryptographic Participation**: The Structural Null must participate in the SignalSignature Merkle tree generation exactly like a standard, successfully resolved node. Its metadata is serialized, canonically sorted alongside siblings, and hashed. The resulting hash represents the unique "Identity of the Boundary."  
4. **No Extrapolative Imputation**: If a parent node dictates that it should contain exactly 5 expected child relations, and the traversal fails at the parent level before querying any of the children, the system must instantiate a *single* Structural Null attached to the parent. It must *not* generate 5 separate Structural Nulls for the expected children. Creating multiple nulls requires speculative knowledge of the schema beyond the boundary, violating the factual mandate.

## **7\. Mandatory determinism invariants**

To ensure that the exact same degraded-boundary state yields the exact same placeholder state across infinite retries, and that comparability remains mathematically sound, the architecture must explicitly enforce the following invariants in the implementation contract.

### **7.1 The Canonical Ordering Invariant**

Before any hashing or payload generation occurs, all nodes, relations, and Structural Nulls at a given depth level must be sorted using a strict, universally applied lexicographical ordering of their identifiers and coordinate paths.21

* *Rationale*: Network jitter, retry order, and timing accidents will inevitably cause parallel sub-routines to return degraded boundaries in variable sequences. Without strict canonical sorting, a graph resolving nodes A and C, with a degradation at B, might hash as ![][image6] on one pass, and ![][image7] on the next. This would yield completely different SignalSignatures for the exact same topological state, destroying determinism.

### **7.2 The Idempotent Degradation Invariant**

Degradation must be treated architecturally as a definitive end-state, not a temporal event. Multiple retry attempts resulting in the same failure condition must map to a single Structural Null instantiation.

* *Rationale*: If an observability agent retries a connection three times and fails on all three attempts, the resulting Structural Null must not record a "retry count" or instantiate three times within the graph. The topology simply terminates at that coordinate. This guarantees that temporal execution accidents and local retry policies do not perturb the static graph topology recorded in the Bounded Context.

### **7.3 The Scope Isolation Invariant**

Placeholder instantiation must be strictly and inextricably scoped to its absolute topological coordinate. A Structural Null instantiated at the path root.account.billing must mathematically differ in its hash from a Structural Null at root.account.profile, even if both degradations were caused by the exact same TIMEOUT\_EXCEEDED closure reason.

* *Rationale*: Incorporating the precise topologicalCoordinate into the Structural Null pre-hash serialization prevents massive hash collisions between structurally distinct but procedurally identical failures across different branches of the graph.

### **7.4 The Deterministic Sub-graph Invariant**

If a complete Graph ![][image8] degrades at node ![][image9] during a subsequent observation, the hashes of all nodes *preceding* ![][image9] in the tree must remain identical to what their hashes would have been if ![][image9] had resolved successfully.9

* *Rationale*: This is the absolute mathematical cornerstone of deterministic comparability via Merkle trees. If the degradation of a child node dynamically alters the internal properties or serialization of its parent node (other than the parent's aggregate Merkle root hash recalculation), subset comparability becomes mathematically impossible. Parent nodes must remain ignorant of their children's degradation status during their own localized serialization.

## **8\. Sound deterministic comparability modalities**

The proposing team is correct to aggressively evaluate deterministic similarity support, provided it operates strictly within mathematical boundaries. Based on structural graph theory, partially ordered sets, and redactable cryptography, the following modalities outline what is architecturally sound and what must be fiercely rejected.

### **8.1 Rejected Modalities**

As previously mandated, the following approaches are structurally hazardous, computationally destructive, and mathematically unsound for exact identity architectures:

* **Edit-Distance / Graph Edit Distance (GED)**: Attempting to calculate the structural distance between two graphs by counting node insertions, deletions, and edge modifications is computationally prohibitive (NP-Hard for general unconstrained graphs) and fundamentally non-deterministic when dealing with large, dynamic schema variations.4  
* **Hamming-Distance over Digests**: Cryptographic hashes are mathematically designed to maximize entropy. A single 1-bit change in the graph topology alters roughly 50% of the resulting hash bits due to the avalanche effect.19 Measuring the Hamming distance between two signatures provides zero utility and is a fundamental misuse of cryptographic primitives.  
* **Heuristic / ML Embeddings / Vector Similarity**: Using AI-driven embeddings to group "similar" topologies introduces unacceptable levels of probability and hallucination, totally destroying the strict factual integrity of the Observational Bounded Context.

### **8.2 Sound Modality 1: Exact Equality Only (The Baseline)**

The simplest, fastest, and most unassailable sound modality is absolute exact equality of the SignalSignature.

* *Operation*: ![][image10].  
* *Utility*: This operation mathematically proves that two observed episodes experienced the exact same system conditions, resolved the exact same domain data, and experienced the exact same degraded boundaries at the exact same topological coordinates. This ![][image11] check must remain the primary, default identity check for the architecture.

### **8.3 Sound Modality 2: Strict Subset Relations (Is-Subgraph-Of)**

This is the only mathematically robust approach to deterministic degraded comparability.26 It treats the relationship between a complete signature and a degraded signature purely as a Poset (Partially Ordered Set) inclusion problem.12

* *Operation*: Graph ![][image3] (a degraded observation) is mathematically defined as a valid subset of Graph ![][image4] (a complete observation) if and only if every successfully resolved node in ![][image3] matches the exact topological coordinate and cryptographic hash of the corresponding node in ![][image4], and every terminal edge in ![][image3] is a validly instantiated Structural Null.  
* *Utility*: This modality allows the system to deterministically answer the critical question: *"Is this degraded observation simply an incomplete, redacted version of this known, previously recorded complete observation?"* This bridges the conceptual gap between degraded metadata and deterministic comparability without requiring any fuzzy logic, heuristics, or schema speculation.

### **8.4 Sound Modality 3: Structural Null Intersection**

Two completely different degraded observations can be deterministically compared to find their common factual baseline, establishing a shared structural lineage.

* *Operation*: If Graph ![][image3] degraded at node.X and Graph ![][image4] degraded at node.Y, their comparability algorithm resolves strictly to the intersection of their successfully resolved topological coordinates.  
* *Utility*: This allows for the precise, analytical clustering of degraded signatures by identifying the exact highest-common-denominator subgraph they share, using purely deterministic hash matching across their Merkle trees.

## **9\. Minimum comparison payload**

To support the sound comparability modalities defined above (specifically the crucial Strict Subset Relations) without bloating the SignalSignature storage or introducing the massive read-latency of raw structural tuple reconstruction, the comparison payload must be highly optimized and architecturally elegant.

### **9.1 Rejection of Pre-hashed Structural Tuples**

Retaining full, pre-hashed structural tuples 31 is entirely unjustified and represents a failure of design. It forces the comparison contract to re-parse, memory-load, re-sort, and meticulously match unencrypted schema fields in real-time. This entirely breaks data encapsulation, wastes storage space, and will scale terribly in high-throughput, low-latency observability data pipelines.

### **9.2 Recommended Payload: The Merkle Frontier (Coordinate Hash Map)**

The comparison payload should be reduced to a lightweight, flat dictionary of cryptographic hashes—specifically, a representation of the **Merkle Frontier**.23

Instead of storing the raw domain data, the payload retains only the structure of the hashes that compose the tree:

1. **The Root**: The absolute SignalSignature itself.  
2. **The Coordinate Hash Map**: A simple, flattened key-value dictionary mapping the canonical topologicalCoordinates to their exact, localized node hashes.  
* *Example Payload Shape*:  
  JSON  
  {  
    "root": "Hash\_A1B2",  
    "root.user": "Hash\_C3D4",  
    "root.user.auth": "StructuralNull\_Hash\_E5F6"  
  }

### **9.3 Justification of the Hash Map Payload**

This precise payload shape represents the absolute minimum governed form required for rapid, deterministic subset comparison.

* **Storage Efficiency**: Cryptographic hashes (e.g., SHA-256) are fixed in length. Even a massive, highly complex subgraph reduces to a few kilobytes of simple coordinate-to-hash string mappings, keeping the storage footprint negligible.  
* **Computational Efficiency**: To conclusively prove that Degraded Graph ![][image3] is a subset of Complete Graph ![][image4], the comparison contract does not need to traverse a graph in memory. It simply performs a set-theory intersection: it checks if all non-null coordinate hashes in ![][image3]'s flat payload exist identically in ![][image4]'s flat payload. This is an ![][image12] hash-lookup operation, which drastically and fundamentally outperforms any raw structural tuple matching or graph traversal algorithms.  
* **Privacy & Encapsulation**: The payload exposes the unique topological identity of the system state but completely obscures the underlying sensitive domain data, strictly maintaining the Observational Bounded Context's mandate for data encapsulation and security.

## **10\. Required document changes**

If the proposing peer team accepts this Merkle-based structural refinement, the following specific, minimal, and highly targeted changes must be made to the core architectural documentation to reflect the new paradigms.

### **10.1 docs/domains/observational/domain-model.md**

* **Update DegradedBoundaryMarker**: Explicitly remove the expectedRelation and selectorFamily fields. Add the topologicalCoordinate string field. Define closureReason as a strict, immutable Enum/Constant mapping rather than a free-text diagnostic field.  
* **Define Structural Null Status**: Add a dedicated, rigorous section defining the Structural Null as a "Terminal Virtual Node" that represents topological boundary *facts* rather than missing entities. Explicitly forbid data imputation or schema speculation.  
* **Redefine SignalSignature Origin**: Clarify that the signature is derived from a canonically sorted Merkle-tree topology, ensuring that subset branches maintain mathematically stable hashes entirely independent of sibling degradation status.

### **10.2 docs/domains/observational/implementation-contract.md**

* **Add Determinism Invariants**: Formally codify the "Canonical Ordering Invariant", "Idempotent Degradation Invariant", and "Scope Isolation Invariant" as strict pre-hashing execution rules that all ingestion clients must obey.  
* **Specify the Comparability Modality**: Formally and explicitly reject all edit-distance, machine learning, and Hamming-distance approaches. Define the sole comparability modality as "Strict Subset Relations (Is-Subgraph-Of)" utilizing Poset logic over the Coordinate Hash Map.

### **10.3 docs/domains/observational/ingress-subsystem.md**

* **Define the Comparison Payload Shape**: Remove any and all references to storing "pre-hashed structural tuples." Replace this mechanism entirely with the "Coordinate Hash Map" (Merkle Frontier) flat dictionary structure.  
* **Payload Storage Constraints**: Specify that the lightweight comparison payload lives directly adjacent to the SignalSignature in the primary data store, heavily indexed and optimized for high-speed, key-value coordinate-hash matching.

## **11\. Final verdict**

The foundational philosophy of separating exact identity from diagnostic grouping is highly robust, and the refusal to rely on probabilistic modeling ensures the Bounded Context remains factual. However, the current exploratory approach to boundary metadata risks introducing speculative non-determinism, and the reliance on raw structural tuples for comparability introduces severe, unacceptable scalability and encapsulation risks. Transitioning to a redacted structural signature model utilizing a Merkle-based coordinate hash map elegantly resolves all unresolved tensions while preserving strict factual determinism.

Verdict: Current Direction Is Promising But Needs One More Design Pass

#### **Bibliografia**

1. Graph Signatures: Identification and Optimization \- Baski Balasundaram, accesso eseguito il giorno aprile 16, 2026, [https://baski.me/publication/bbjsbhp-2022-gsig/bbjsbhp-2022-gsig.pdf](https://baski.me/publication/bbjsbhp-2022-gsig/bbjsbhp-2022-gsig.pdf)  
2. Meta Audiobox Aesthetics: Unified Automatic Quality Assessment for Speech, Music, and Sound \- arXiv, accesso eseguito il giorno aprile 16, 2026, [https://arxiv.org/html/2502.05139v1](https://arxiv.org/html/2502.05139v1)  
3. A Survey of Multidimensional Modeling Methodologies \- ResearchGate, accesso eseguito il giorno aprile 16, 2026, [https://www.researchgate.net/publication/220613760\_A\_Survey\_of\_Multidimensional\_Modeling\_Methodologies](https://www.researchgate.net/publication/220613760_A_Survey_of_Multidimensional_Modeling_Methodologies)  
4. Metrics for graph comparison: A practitioner's guide \- PMC \- NIH, accesso eseguito il giorno aprile 16, 2026, [https://pmc.ncbi.nlm.nih.gov/articles/PMC7015405/](https://pmc.ncbi.nlm.nih.gov/articles/PMC7015405/)  
5. Untitled \- UPCommons, accesso eseguito il giorno aprile 16, 2026, [https://upcommons.upc.edu/bitstreams/0d38bd72-82a4-446f-abb9-1db464ce2fd5/download](https://upcommons.upc.edu/bitstreams/0d38bd72-82a4-446f-abb9-1db464ce2fd5/download)  
6. A Tree Structure Protocol for Hierarchical Deterministic Latency Name Resolution System, accesso eseguito il giorno aprile 16, 2026, [https://www.mdpi.com/2079-9292/11/15/2425](https://www.mdpi.com/2079-9292/11/15/2425)  
7. Logical Multidimensional Database Design for Ragged and Unbalanced Aggregation Hierarchies \- ResearchGate, accesso eseguito il giorno aprile 16, 2026, [https://www.researchgate.net/publication/2391336\_Logical\_Multidimensional\_Database\_Design\_for\_Ragged\_and\_Unbalanced\_Aggregation\_Hierarchies](https://www.researchgate.net/publication/2391336_Logical_Multidimensional_Database_Design_for_Ragged_and_Unbalanced_Aggregation_Hierarchies)  
8. Deterministic vs Non-deterministic Graph Property Testing, accesso eseguito il giorno aprile 16, 2026, [https://people.math.ethz.ch/\~lgishboli/nondeter.pdf](https://people.math.ethz.ch/~lgishboli/nondeter.pdf)  
9. Redactable Signatures for Tree-Structured Data: Definitions and ..., accesso eseguito il giorno aprile 16, 2026, [https://www.dominique-schroeder.de/publications/2010\_Redactable\_Signatures\_for\_Tree-Structured\_Data\_Definitions\_and\_Constructions.pdf](https://www.dominique-schroeder.de/publications/2010_Redactable_Signatures_for_Tree-Structured_Data_Definitions_and_Constructions.pdf)  
10. Redactable Graph Hashing, Revisited, accesso eseguito il giorno aprile 16, 2026, [https://www.cryptoplexity.informatik.tu-darmstadt.de/media/crypt/publications\_1/redactable-graph-hashing.pdf](https://www.cryptoplexity.informatik.tu-darmstadt.de/media/crypt/publications_1/redactable-graph-hashing.pdf)  
11. Model-checking on sparse graphs \- mimuw, accesso eseguito il giorno aprile 16, 2026, [https://www.mimuw.edu.pl/\~mp248287/sparsity2/lectures/chapter3.pdf](https://www.mimuw.edu.pl/~mp248287/sparsity2/lectures/chapter3.pdf)  
12. Comparability graph \- Wikipedia, accesso eseguito il giorno aprile 16, 2026, [https://en.wikipedia.org/wiki/Comparability\_graph](https://en.wikipedia.org/wiki/Comparability_graph)  
13. Phase-Concurrent Hash Tables for Determinism \- Julian Shun, accesso eseguito il giorno aprile 16, 2026, [https://jshun.csail.mit.edu/hash.pdf](https://jshun.csail.mit.edu/hash.pdf)  
14. Structural Signatures for Tree Data Structures \- VLDB Endowment, accesso eseguito il giorno aprile 16, 2026, [http://www.vldb.org/pvldb/vol1/1453876.pdf](http://www.vldb.org/pvldb/vol1/1453876.pdf)  
15. Optimal Partial Graph Matching \- arXiv, accesso eseguito il giorno aprile 16, 2026, [https://arxiv.org/html/2410.16718v1](https://arxiv.org/html/2410.16718v1)  
16. Cryptographic hash function \- Wikipedia, accesso eseguito il giorno aprile 16, 2026, [https://en.wikipedia.org/wiki/Cryptographic\_hash\_function](https://en.wikipedia.org/wiki/Cryptographic_hash_function)  
17. Hash function \- Wikipedia, accesso eseguito il giorno aprile 16, 2026, [https://en.wikipedia.org/wiki/Hash\_function](https://en.wikipedia.org/wiki/Hash_function)  
18. Deterministic Digital Signature Algorithms \- Cendyne.dev, accesso eseguito il giorno aprile 16, 2026, [https://cendyne.dev/topics/deterministic-dsa.html](https://cendyne.dev/topics/deterministic-dsa.html)  
19. US20210026723A1 \- Root cause analysis of non-deterministic performance anomalies \- Google Patents, accesso eseguito il giorno aprile 16, 2026, [https://patents.google.com/patent/US20210026723A1/en](https://patents.google.com/patent/US20210026723A1/en)  
20. Hashing a graph to find duplicates (including rotated and reflected versions), accesso eseguito il giorno aprile 16, 2026, [https://stackoverflow.com/questions/26117993/hashing-a-graph-to-find-duplicates-including-rotated-and-reflected-versions](https://stackoverflow.com/questions/26117993/hashing-a-graph-to-find-duplicates-including-rotated-and-reflected-versions)  
21. Hashing a Tree Structure \- Stack Overflow, accesso eseguito il giorno aprile 16, 2026, [https://stackoverflow.com/questions/1988665/hashing-a-tree-structure](https://stackoverflow.com/questions/1988665/hashing-a-tree-structure)  
22. "Structural Signatures for Tree Data Structures" by Ashish Kundu ..., accesso eseguito il giorno aprile 16, 2026, [https://docs.lib.purdue.edu/ccpubs/184/](https://docs.lib.purdue.edu/ccpubs/184/)  
23. Merkle tree \- Wikipedia, accesso eseguito il giorno aprile 16, 2026, [https://en.wikipedia.org/wiki/Merkle\_tree](https://en.wikipedia.org/wiki/Merkle_tree)  
24. Why do the non-leaf Nodes of Merkle tree need to be hashed?, accesso eseguito il giorno aprile 16, 2026, [https://crypto.stackexchange.com/questions/70440/why-do-the-non-leaf-nodes-of-merkle-tree-need-to-be-hashed](https://crypto.stackexchange.com/questions/70440/why-do-the-non-leaf-nodes-of-merkle-tree-need-to-be-hashed)  
25. Reasoning Graphs: Deterministic Agent Accuracy through Evidence-Centric Chain-of-Thought Feedback \- arXiv, accesso eseguito il giorno aprile 16, 2026, [https://arxiv.org/html/2604.07595v1](https://arxiv.org/html/2604.07595v1)  
26. Partially ordered set \- Wikipedia, accesso eseguito il giorno aprile 16, 2026, [https://en.wikipedia.org/wiki/Partially\_ordered\_set](https://en.wikipedia.org/wiki/Partially_ordered_set)  
27. 6.3: Properties of Relations \- Mathematics LibreTexts, accesso eseguito il giorno aprile 16, 2026, [https://math.libretexts.org/Bookshelves/Combinatorics\_and\_Discrete\_Mathematics/Applied\_Discrete\_Structures\_(Doerr\_and\_Levasseur)/06%3A\_Relations/6.03%3A\_Properties\_of\_Relations](https://math.libretexts.org/Bookshelves/Combinatorics_and_Discrete_Mathematics/Applied_Discrete_Structures_\(Doerr_and_Levasseur\)/06%3A_Relations/6.03%3A_Properties_of_Relations)  
28. How to Implement Event Sourcing in Scala \- OneUptime, accesso eseguito il giorno aprile 16, 2026, [https://oneuptime.com/blog/post/2026-02-02-scala-event-sourcing/view](https://oneuptime.com/blog/post/2026-02-02-scala-event-sourcing/view)  
29. Azure Cosmos DB (Document DB) monitoring integration, accesso eseguito il giorno aprile 16, 2026, [https://docs.newrelic.com/docs/infrastructure/microsoft-azure-integrations/azure-integrations-list/azure-cosmos-db-document-db-monitoring-integration/](https://docs.newrelic.com/docs/infrastructure/microsoft-azure-integrations/azure-integrations-list/azure-cosmos-db-document-db-monitoring-integration/)  
30. THE DIMENSION OF A COMPARABILITY GRAPH 1\. Notation and definitions. In this paper we consider a partial order as an irreflexive,, accesso eseguito il giorno aprile 16, 2026, [https://trotter.math.gatech.edu/papers/17.pdf](https://trotter.math.gatech.edu/papers/17.pdf)  
31. Efficient Exact Set-Similarity Joins \- Microsoft, accesso eseguito il giorno aprile 16, 2026, [https://www.microsoft.com/en-us/research/wp-content/uploads/2016/02/vldb06.pdf](https://www.microsoft.com/en-us/research/wp-content/uploads/2016/02/vldb06.pdf)  
32. Authenticated Private Set Intersection: A Merkle Tree-Based Approach for Enhancing Data Integrity \- arXiv, accesso eseguito il giorno aprile 16, 2026, [https://arxiv.org/html/2506.04647v2](https://arxiv.org/html/2506.04647v2)  
33. S : a flexible coding for tree hashing \- Keccak Team, accesso eseguito il giorno aprile 16, 2026, [https://keccak.team/files/Sakura.pdf](https://keccak.team/files/Sakura.pdf)

[image1]: <data:image/png;base64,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>

[image2]: <data:image/png;base64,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>

[image3]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA8AAAAZCAYAAADuWXTMAAAAy0lEQVR4XmNgGAW4gDMQ/wdiaXQJQoAViK8zQDSbo8kRBCCNNxkgmhNQpQiDOCDeygDRXIYmhxe4ATETEM9ngGjuRpXGDdiA+BqU3cMA0bwALosHSDBA/MkP5aczQDSfg6vAAxYDcSgSP4wBovkZkhhWYMUAUYgN/wViRoRSVMAMxBeAWANNXJkBYYAkmhwcVALxPHRBBojfYZoN0OQY2IHYEoivArEImhzINXZA/IkBojkHWVIKKgjDv4FYCEn+F5o8CPsjyY+CYQ4AW/Qv0Ynf/6IAAAAASUVORK5CYII=>

[image4]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABAAAAAYCAYAAADzoH0MAAAAvUlEQVR4XmNgGAU0Ay5A/B6IRZHEGIE4AYj/QzFeUAnEy9EFoWAnAxEGgBTFogtCwSUGAgawAvFnIBZAl2CAGArSfBVdAhl0MiD8iYwPA7Ekkjqc4BwDdifuB+IPDJDwwQlANoA0g2IAHSgzIFzjhCYHB4sZIAqw2SLLgDAgHU0ODEDx/JIBosAcTQ4E8hggcj+BWAVNDgxMGSAKQP5kQZMDge8MEPk0dAkJIP7LgBnqyPg0EOvCNIyCUYAOAH8zMjAvbbeMAAAAAElFTkSuQmCC>

[image5]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADgAAAAZCAYAAABkdu2NAAABtUlEQVR4Xu2WPSiFURjHn5IQkkSZbJKP0UcGgww+BoNBmS0GWX3sYpOUGJCUweSy+UzJZJEFMRokokwSz+N5r3vu/33ve085KZxf/Yb7/5/zvud0z33fS+TxeH4Lqxj8JQbZPQwtaWSn2fcM7qeGWnFC4WuY3rBzX6MtWGMP2XvIs7HLbrDlWDggl3Qz9VgwbaRdBxZRdLLHpINlUn56Hcs2Bg6RTVxgGNBPutY6LJAC9pJtYRtIJ1WljYinAgOHjLNTGJKu+Yx0rVmZpNRZlmMmk5pSdSy1GDhGngfNkLWyp4Fd0EXSDZ9lg/KwsWECA4f0UfQ3JGt7ZY/YauhCRG1ELipHw4YBDBwyT9EbFJZJuwMsTMrYOwo/fsUZY1wcRWwpho64oswbHCXt3rAwWWGHMCSduI5hDEsYOKCGdB1PWAQskPa3WCSRH+c5m4MFWXz1wBbpDQux+AbDpOtIYMEUs9ek/SJ0ny/OTdIy6uUpj3zpXtgS6LJRyY5R+Lgntf0nk8c+ks5pN3JZe0+Q75DeLw35reBNe41eXhXYPxv9TzBL4TWYPrAjFH3yPB6Px+P5t3wA5bBzgvC9J1cAAAAASUVORK5CYII=>

[image6]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAJ4AAAAZCAYAAADAMJcbAAAFcElEQVR4Xu2ad6gdRRSHj91YYiOCRg1RsaBiQxEVEzuIoqDYUaOgosYCxmhsUexiQ8ESbCgKFhRs2CMWsLc/LIlGbKgRowkKGkTP59nhzZ67u3d3s7689zIf/Hj3/s7u3t25M2fOzH0iiUQisSSzmuozbyYSLbhQNcqbRSylelp1kQ8kEi1YWvWQN4u4QPWtalkf6MNV3kgkMv5RHebNmDGqhapzfaAPW6j+8uYQ4SSxBw+anotahv9N8se8mzuiPgzaV1U/qzbLvHGq5zN9knkjga1UV6qeE2uzJ1Q7ZbE3VStnr+FJsWdfJvJyfKh6zJt9OF01U+zDN8+HhhQ3qC4Tu8/JLgZjVQu82QKu/7A3lZfEYsOZVVRPqR5Qre9isLrqFyku075XveLNAA0zzZsVrKf6WjVe7NyJuWg3rKu6xpst+Fi1vdh9snCi9og5XPW489rA9U92Hl/I36rvnD/Y7KU6zps1WVX1hvQfPLeodvam8qDqT9WKPgBcdB9vVsDIPiN7/avq0CjWFSuIfWGstNvC6GSAwB9iz3nEQPg/blWd5rw2cO11nHdw5t/p/MGGDjHTmzUJUyqZu4ozxcoXDz7n7+kDQGAjb1bAXB7mbebwLr64Im5XTfVmAyapZmSvbxN7zvcl30CzVJtG7wPPqt5R3Sw2CAJsE3wTvQdmgPecB+Ez6YCLE573c2/W4Gix+0fMGlXQwYrYT+z8U30ACPgpqAy/imWausN5XXKWWOdoCo09V/IZkzo2Hr2niGU8z93Z3/vEjt82e09hzXumnhhqn92dx8KLY1lcDBXIXmt5s4LQ6ShH2rKx2DVu9AGY540StlR95DymkS5qpCoYLZeI1Ux1YYS+7bwJMtCYwH0XZSM63mixRcenkU9H5dwrIo8O/pP0rtwYMBx7jvNhV9XvYttXYeXL6+ul+XZWE+5SzVGdIPU+J7TVOB9oAN8Z17jXB4CtlH7QwKHI9PIZoAiW2c/IQEM3FYPjRKnPFLFlv+d1sXtm+uSaFM9F8OVwXLxSo1DG2zfydsk8D5vx+CFbeii4407JNTm+zjPuIL3tU0fh+2ORVbQQ8HAsq9V+HK86yJsZbNVxncI6lwBL5irYF2Pq8ZAFvvRmx1yrWsObfWBa2dubyiFiz3us6mUXi6HG47jtIu8HsX3LuK2mS3HHI6ORCYsKbuAcMl9gbObdFHld84LqUunNzmVwPzxvVXakLZgVymajTcSuQzbvgQAPXsYGYo24oQ+IrWgZvWUNvKiwpUL2aAqr7XhREKCWZUE0X3W+i8UsFKsRw3NtLdZOobOGjPFa5vNZR2Ye4N2fvS7aMWCbJf4tM6z+KMb/D1YSWxg1gXvknqqyI8moanG5o9g1LvYBIBC2R2Jo9FAcMvX4zsU0FRpsNxfrghnSvLBdXuxhPxDrLP6egS/hR6ke+UzJ/BKxpliZwNYOz8kmdOhIfBZ14FtiGZbRHeDYA8VqSL+AWU6sA9MREKv3sqmqC2iDNr+ecN51Ys/C87P6Zz9uD9XlYtm+KhsCiYPzwy86OWi8e7wp1qCcFHR1FDvKxRAjhPqjC+gcc6T/g8Ww+PH3xHZIEWx1VDFebNuIOpB2YJAxEL4S65SBSWIZ3+9TUU/NFqsL/eYpU6zPbEXX6IqJqke82YBtxH7wp3zgPpmBzssdUQ615SxvBtgOoUczEocKa6uO8eYIYZr01kRM7Y86ryuYASZ4cxCgrKGkKe2kpFCyQ9HWQqJ7XvSGWPuf7c1hzgFiGZJypRRqOaaVeKWV6BYKcf4Dhk4WtjioRb+Q8m2d4Qy7AEX/VNDD/tLup5VEwsP+XaMkNtLSfWLxsCiLmUQikUgkEu35F8sQRlzWdS7sAAAAAElFTkSuQmCC>

[image7]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAJ4AAAAZCAYAAADAMJcbAAAFVElEQVR4Xu2aZ4glVRBGP3NOGHHFxYSKIioGDOiaA/4wIYJiQFBQMaCYlVHELPhDMKGsiIE1KypG1ohZDCDGXcQsGFHRRbQO1de5U6/7xZ51cO+Bj/emql933+7qunWrRyoUCoUFmRVMH0RjoTAgu5i+i8YmFjI9arogOgqFIbhUnsh6cp7pc9Oi0dGDy6KhUDAWN10bjZFVTfNMZ0VHDzYx/RmNUxCyORfhRdPvpl9Ma1S+beSZfqrAw/93pe9NK0106/TKl+vACVv0x3TTk6b3TbdmdhIQ9udNG2X2YSA21o3GnLdN90djD04yzZYPfOOJrinB+vJ6lQfq3OAD6pB04/g+lSARcM6c2xfy7BE5OxqG4Bn5MTYP9t0q+6jcZvrDtGR0JDjIOdHYhbVMn5nWkf92xgRvO6xpuiIaB+Ab+bkdGR0Z75l+NC0WHSOwu+moaByQQ+WZjszcNIato2EI/pIHduRytRN4x8v3wzWpBeee0diFu00nV9+5cYdkvrZYQn5R+ipQA6vLx0SB24175WNpk+3lM8Eo3Fh9Xi0fxzuZD6aZFg62YWDfN0ej8abaCbwt5fu5MDoSONeLxi68Ylqk+k6NcGLma5MbTGdGYx/wO4J2qegIEHhHROOIUE9+GI0D8kn1OV1eJ8UgqDtnsvbFpufkgb9r5mP2+Cj7O8F+Dwo2ZjPsBN+oLCPf113RkcDZ7xMUV7EPaPwJnQxOVf1Fa+Iq+XhWjo75zBMa7hxOMF2T/b2ZfDzUXUBg1/XIXq8+N5Rvf0/m48bH4GVhyCIicod827bq3k/VJYh/iIYGNlVn2idVE3yTCTeDdL1idNTwsDov8n/BLaY5pmM0WIvqPtP+wUYQp5U3tV3djTy4+uQ6Mf7DM9+X6uw+8ECfEWwE9bemnzQ+o+Vw79k3K16Clr9fNm2bbxR4VX4damHl1wtO6iX5gaOw94K0+5j8hIcRD8ex6g0Xop/AI6uwOOoFNzqeSz9K14qVNXVfPxCgtFCWDfa95fuiZmIRGGedBPeIDPOrxvdBsuC3TME5BPIWwbaDOrNlzpi8pk8PErPkbNNc1QcqvKUuMxYHi4ONHCdfHkdYuTDYyeRKdfazmmCx0E/g0UqYTJ4yXaTmG1LHzqpfmBBQjOl607OmPSa6/2Un+XbUrglmC2zUfwkWbgQn+80Zk2/bVLM/LU8eOdfJf0MLqI65Gi8DOuCH06IxY215Cq5rBrKipVcTB9EWtFQGafBSLDOebgsLHrKtorFFljadH419MKbmV5aM6Tf5NEjg1MEx2Y4ea2JWZaOlkV4Q7FPZgG5GuvcvVHb6snXHoPmer1C5jiQdGvNN/Cx/CGvhYKk9kkMw0YjFT60Sg2s50ylyP09b29wk72kNCrUg5/SavNZZxXSAfLX7scbrocmAa8RKf1AoI6jDqL2WDz6gHotBFdlXvk0KeuorEgaiCZ36aTSf2Y6HlIyVoG/Ibwgo6soI53eJfP+Ilw48ZE3sJz9OY4nEAWdGo/wk+GESjcXEYcGHaEi20dgEBjRHgxXmOQQatRatiXmm2+VlAT2+yWSGmmukJu5U57WM8DB9ZdogOgKnyafRN+RT93amd+VTXoJ9UYNy3PytwtHy2Yv7nlbROTGzPWh6XJ0JKZEycGMtTTuEvlebHfxRWU31/aqpDu9+ueH/N8iY1No5TN0EFoueOh5SjzIp9X5iM7FQSNCQjq++HpG/mmyabqlJmXm6Qi1Hy2LH6Cgs0LD4oGQhNvJ20demvbLtIrwJow3UFxSDo77uKRRSz3cg+H+vQmEU6HTMjMZCoVAoFArzhX8A8DNCmvvkyt8AAAAASUVORK5CYII=>

[image8]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA8AAAAaCAYAAABozQZiAAAA6ElEQVR4XmNgGAVUA7xAnAXEt4H4PxCfA+IIqNwuIJaBslGABBB3A/FHID4AxOZAzAXEBkC8Aoi7gPgGTDEysAfid0D8HoiTgJgRVRoM9gBxJ7qgBgPEefHoEmjADohZ0QXXAfFpdEEsQB1dwIoBYqs/ugQxYBoDRDNZYDcDbs0gcXTshKxgPlQQHwDFAEiNK7pEEVQCF9BlQNgqgCbHIALEd4C4El0CCNiBeAMDRONJNDk40GGAKJgMxO5ALMgASW03gXgnEB8H4g64aiygkQES18+B+AMQ7wficCBmA2IpBojzR8EIAwD3NS9YkXL2CwAAAABJRU5ErkJggg==>

[image9]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAAZCAYAAAA8CX6UAAAAt0lEQVR4XmNgGAUDBtyB+D8W7ACVRxcHYYKgC4gfATErktgRIK4GYiYkMYJAgQFiYyiUzwjEzXBZEgHIoN1QdhMDxDCyACwcJgPxEjQ5ksA8BohBv4BYDE2OJHCaAWIIyDBQIJMFEoFYAIgXMkAMAsUgySANiG9C2aYMJKQZZBAGxI+BWBZJ7CADkQZxAHEtEH9mgEQzMgBFuRUDxCBQ4ONMjF4MmMm+DEl+GRb5o0jyo2AUUA0AAMK5Mfi/uC9bAAAAAElFTkSuQmCC>

[image10]: <data:image/png;base64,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>

[image11]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACgAAAAZCAYAAABD2GxlAAACKklEQVR4Xu2WTUhVURSFV5aWgRNJ+4Ek/4qggSjOiiAIoqHiTARBHKlNnAg60SBwECjOnChlDRIjgiiCREF0orNoIiqIaDQRB0I40L3d9+BxdbzvKvdByPtg8Xhr7XPvvueed94Bcvxf1IpWRNc4yECfqJDNtCkWrYqecBBxQdSOcCN5oklYTdb4LvrApsd70b6onIMIzZrZjKNFNC5ahw3+ApuBk9CaR+RdiXzVXvR5UoOfRL9EFznwuS9agK2jEO9gN+knv0TUTR6zAxtbwYGH3neWTUeZaEO0DWs0RA3sJrvkt4oek8ckafAtbKZ15v9hBnaBJg48dPr/wup8RhBe/D5JGuyC1TzlQNFgiU3iKo7WlM88fQ+RpMFnsJpODl5EwS0OCN2vQg3yKw/hGqzkwOMOrGaI/MMtQn9BcRSIlmEX+Oz5+tq54RCuwSoOPIpgNW84mIM1GYdbH7qI71GmXiZcg9UceOhmrzW6vR1jVDTNJvEbNniQA2GNjQCuwbsceOjr15phDnRR/hFd5iDCTf0EwhvpIhsBXIM8+z51sJoBDhTdIDV8KcqHFffA/l9/eHUh9PVrfRxue+qAPXCIV7CaBxw4GkRjop+ir7AniXtiR72ojc2ITdhNWTf8oohvsOWih4dU0VPIFJtnQJdBL5tpob/km2yeguewa1znIC0aRVuiUg4SomNvs5k2r0Uf2UyAnoYespkNLsEOrXEHjhBxB90c55sD72N+eY++5VQAAAAASUVORK5CYII=>

[image12]: <data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACoAAAAZCAYAAABHLbxYAAACW0lEQVR4Xu2WO2hUQRiFf9+NDyxEDaIiAREfiIViYwQL0S6KStCgjRYWKppCBQu18Fn4AMFCLAS7JI0PSBBBE7VRA2kUBEHwnSIhSFAIeg7/jDt79q4xu3dBMB8clnvO3Lmzc2f+uWZj/NschdrVHAUnoSlq1oK30Ew1R8FE6JaaeVMH7VGzAn5CjWr+iX3QbeiT+c1foS1FLYq5Bk1WswI6oJfQOA1SVkI9UK8Ggcfmg94p/vbg50UfdFfNyCLoc9DC4ug328wH9E58rqt+8aqBG3LQfM2W8Mx8EJs0SKg3b0Pxj0VeQZ3JdbUcM3/GGg0Ig0dqCsusMNANwZsRrq/HRglroS7oNdQE7YJeQE+gp9CpQtMitpr3uVuDFmgYmqWBcMMKGyuyLnjHEy9yOPw+MG+TbhAOuty6XmGendbgofkmGokB8w4uJN7G4O1PvMhcaCr0HXoj2XkrP1CWOmZXNeD6vKdmBrz5IzQt8RqCfyTxUjZb9tJ4HvwsFphnlzW4Cd1XU5hvfvNe8ZcHv9x6u2iepyVtafDuJF4KyyTzkld/CPoATdIgMMd8Bs5qAOaZd3pJg0CcOb7OyLng7TB/9pIkI+vNc+6dErrNQ5aGCealgR8JPJk426sKTUvgzHxR0/woZJ9nEo+18Yd5NeDmyloyV8zv4yRkwrLA4s1ywoefMF8vI8Edz46VZvONtFr8g8HnbGfBMlnudKyKxeblLQ/GQ0PQAQ3yolWNCuGHzzdougZ5Us1Hc+S9ef2tKTw0eOJUCiuDrueawI8WnuGzNfhL2tQY47/nF8nUgq8p4T13AAAAAElFTkSuQmCC>