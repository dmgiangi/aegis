# Observational Implementation Contract

This document defines the implementation-oriented contract that generates `ObservedEpisode.signature`.

Status:
- `Stable for V1`

This document is not the canonical domain model.
Its role is to make the implementation picture explicit enough to guide engineering work without polluting the canonical observational domain model with premature technical detail.

Status markers used in this document:
- `[RC]`: shared and stable enough to implement against now
- `[WIP]`: directionally agreed, but still requires explicit technical closure
- `[DRAFT]`: missing, only partially formed, or not yet accepted

Document closure status:
- implementation contract framing: `Stable for V1`
- generation pipeline direction: `Stable for V1`
- validation and testing strategy: `RC`

## [RC] Purpose

This contract defines how the system should generate `SignalSignature v1` from bounded observational telemetry.

It exists to make explicit:
- what must be done before signature generation
- what must happen inside the Observational Bounded Context
- what technical artifacts the implementation will require
- which parts are ready for implementation and which are not

## [RC] Relationship To Canonical Domain

The canonical domain model lives in [domain-model.md](/persistent/job-change/docs/domains/observational/domain-model.md).

This implementation contract is subordinate to that model:
- the canonical document owns the domain shape and boundaries
- this document owns the implementation-oriented generation path

When this document conflicts with the canonical domain model, the canonical model wins.

Working distinction:
- the canonical observational-domain document defines the emitted shape and the meaning of the concepts
- this contract defines the deterministic mechanics, sequencing, reduction timing, hashing inputs, and validation expectations required to generate that shape

## [RC] Canonical Output Shape

The implementation contract must produce this canonical V1 shape:

```text
SignalSignature
- topology
  - wl_hash_0
  - wl_hash_1
    - hash
    - containsStructuralNull
  - wl_hash_2?
    - hash
    - containsStructuralNull
- interaction.type
- deviation.type
- hash?
```

Shared meaning:
- `wl_hash_0`
  - canonical, infrastructure-stripped identity of the focal node
- `wl_hash_1`
  - primary local neighborhood level
  - exposes:
    - `hash`
    - `containsStructuralNull`
- `wl_hash_2?`
  - optional extended local neighborhood level when local depth is available
  - when present, exposes:
    - `hash`
    - `containsStructuralNull`
- `interaction.type`
  - canonical normalized logical mode of the observed behavior or relation
- `deviation.type`
  - canonical normalized anomalous outcome of that behavior
- `hash?`
  - derived from the structured signature
  - not the primary canonical form

V1 degraded-shape rules:
- `wl_hash_0` remains a pure focal-identity digest
- `wl_hash_1.containsStructuralNull` is `true` when the primary neighborhood hash was computed with Structural-Null-aware boundary handling
- `wl_hash_2?.containsStructuralNull` is `true` when the extended neighborhood hash was computed with Structural-Null-aware boundary handling
- absence of `wl_hash_2?` remains distinct from a present but degraded `wl_hash_2`
- partial comparability across distinct exact signatures is outside this contract

## [RC] Boundary Of Responsibility

### [RC] Outside The Observational Bounded Context

The following concerns should remain outside the generation contract itself:
- PII and sensitive-data redaction
- broad telemetry sanitation and nomenclature normalization
- raw log parsing and heavy text templating
- correlation-enforcement mechanics such as trace-context propagation at the platform level

These are pre-conditioning concerns.

### [RC] Inside The Observational Bounded Context

The following concerns belong inside the generation contract:
- logical identity synthesis from normalized telemetry
- graph-reduction rule execution
- topology hashing
- canonical derivation of `interaction.type`
- canonical derivation of `deviation.type`
- deterministic handling of degraded observation
- attachment of `signatureGenerationVersion`

Accepted normalization direction:
- the in-stream contract must project physical telemetry into a stable logical plane before signature materialization
- this includes:
  - deriving logical resource identity from stable semantic or deployment-level metadata
  - translating protocol- and framework-specific observations into governed canonical vocabularies
  - collapsing ignorable infrastructural intermediaries through explicit graph-reduction rules
  - applying deterministic degraded-observation handling rather than probabilistic imputation

The in-stream contract must not expand into downstream analytical work such as:
- anomaly grouping across multiple observed episodes
- machine-learning or probabilistic semantic clustering
- VCS or deployment hydration
- full global dependency-map reconstruction

## [RC] Core Implementation Constraints

The implementation contract must remain:
- deterministic
- bounded
- versionable
- independent from downstream diagnosis
- resilient under degraded observation

The contract must not:
- use exact-path equality as its primary model
- use exact full-graph equality as its primary model
- use logs to reconstruct topology in V1
- include runtime-instantiated identifiers in the signature
- rely on probabilistic or ML-based imputation in V1

## [RC] Ingress And Materialization Responsibilities

The implementation must preserve the canonical operational split between:
- admission
- temporary retention
- materialization
- emission

Shared responsibilities:
- `IngestionPolicy` decides admission, not diagnosis
- non-promoted signals are not automatically truly rejected
- supporting signals may be retained briefly during materialization
- the pre-materialization ingress architecture may evolve independently from this document as long as it still delivers a bounded, admitted, materializable observational flow
- this document only owns the assumptions that the generation/materialization stages require from that upstream ingress flow

Implementation consequence:
- do not collapse admission and signature generation into a single stateless function
- the implementation needs an explicit materialization lifecycle, even if the first version uses an in-memory strategy

## [RC] Upstream Ingress Assumptions

This document does not own the detailed ingress-subsystem architecture.

It assumes that an upstream ingress/materialization subsystem will provide:
- admitted `TelemetrySignal`
- deterministic `IngestionPolicy` execution
- bounded temporary retention of supporting telemetry
- a bounded candidate-ready observational flow
- a sealed bounded materialization input for the generation/materialization stages owned by this contract

Still intentionally outside this document:
- exact ingress concurrency model
- exact supporting-store abstraction
- exact stream/store synchronization model
- exact malformed-telemetry handling policy before materialization
- exact candidate or channel architecture used before the generation/materialization stages

Current note:
- the older `TelemetryStreamConsumer` framing should no longer be treated as the semantic owner of ingress architecture
- pre-materialization flow closure is owned by [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md), which covers candidate formation, supporting views, and ingress/subsystem architecture

## [RC] IngestionPolicy Contract

Shared direction:
- `IngestionPolicy` acts on `TelemetrySignal`
- its role is admission, not diagnosis

Implementation consequences:
- the policy seam should be explicit and testable
- admission verdicts should be deterministic for identical normalized inputs
- admission should be able to distinguish:
  - promoted focal signal
  - supporting-but-not-promoted signal
  - truly rejected signal

Accepted V1 verdict model:
- `PROMOTED_FOCAL`
- `SUPPORTING_RETAIN`
- `REJECT`

Accepted V1 framing:
- the verdict model is categorical, not score-shaped
- significance scoring is not part of the public V1 contract
- if internal rule composition uses weights or ranking, those remain implementation-private and must collapse deterministically into the accepted verdict set

Layering note:
- these `IngestionPolicy` verdicts are not the same thing as:
  - the lifecycle roles described in the canonical domain model
  - the candidate-layer verdicts defined in the ingress subsystem
- they are the deterministic admission/materialization-relevance collapse at the ingestion-policy seam

Still outside V1 closure:
- exact internal rule-composition style
- exact policy-module packaging in code

## [RC] Materialization Window Contract

The implementation must treat the materialization window as:
- bounded
- temporary
- operational
- non-persistent as a second domain store

Shared implementation consequences:
- window closure freezes `TopologyFocus`
- window closure freezes `ObservedTopologySlice`
- window closure freezes `SignalSignature`
- later telemetry must not mutate an emitted episode

Still intentionally outside the contract:
- exact duration values
- exact thresholds
- exact truncation budgets

## [RC] ObservedEpisode Assembly Contract

The implementation must emit a fully assembled `ObservedEpisode` with:
- `episodeId`
- `timeframe`
- `observedTopologySlice`
- `signature`
- `signatureGenerationVersion`

Shared constraints:
- the emitted object is a materialized observed fact, not a telemetry dump
- it is not a diagnosis artifact
- it is the boundary object for downstream correlation

Accepted V1 assembly direction:
- `ObservedEpisode` is immutable after emission
- emission occurs at bounded materialization-window closure, not at ontological completeness
- the materialization window must remain bounded for analytical usefulness and must not be arbitrarily extended
- `episodeId` is a technical materialization identifier, not a semantic identity substitute
- `episodeId` should be derived from:
  - a materialization-time component
  - and the final `SignalSignature.hash`
- staged assembly before final freeze is allowed

Still outside V1 closure:
- exact materialization-time precision and formatting strategy
- whether any additional deterministic collection ordering must be stated explicitly beyond collection-specific rules already owned elsewhere in this contract

## [RC] Temporal Contract

The implementation must provide `OccurrenceTimeframe` with:
- `startedAt`
- `endedAt?`
- `detectedAt`

Shared implementation consequence:
- timeframe logic is part of emitted-fact validity, not an optional add-on

Accepted V1 temporal derivation:
- `startedAt` is the earliest retained timestamp materially belonging to the emitted observation
- `endedAt?` is present only when a defensible terminal observational boundary exists
- `detectedAt` is the materialization-time detection timestamp at bounded closure
- degraded or partial observation must not invent synthetic terminal completion times

## [RC] Topology Slice Assembly

The implementation must assemble `ObservedTopologySlice` with:
- `focus`
- `resources`
- `relations`

Shared constraints:
- the slice is bounded
- it is not the whole problem graph
- referential integrity must hold after truncation
- degraded topology does not automatically invalidate materialization

Implementation consequences:
- focus selection and slice assembly must be explicit code paths
- truncation must preserve:
  - focus presence
  - relation endpoint resolution
  - reference attachment integrity
- the base slice must remain empirical rather than placeholder-populated

Accepted V1 behavior:

### Focus Selection

- if the materialization window contains a single `PROMOTED_FOCAL` candidate, that candidate becomes the `TopologyFocus`
- if the materialization window contains multiple `PROMOTED_FOCAL` candidates, the implementation must apply a deterministic tie-breaker based on canonical intrinsic-identity hashing
- the tie-breaker must use:
  - infrastructure-stripped intrinsic identity attributes only
  - RFC 8785 JCS canonicalization
  - BLAKE3 local digest generation
  - deterministic lexicographical comparison of resulting digests

### Truncation Strategy

- slice assembly must use a center-out breadth-first expansion from the selected `TopologyFocus`
- traversal must be bounded by implementation-configured resource and relation budgets
- when the budget is exceeded, outermost structure must be discarded first
- referential integrity is strict:
  - a relation normally retains both endpoint resources in the same slice
  - one endpoint may be `null` only when:
    - the relation itself is empirically observed
    - the missing side is a defensible degraded-boundary fact
    - explicit degraded-boundary metadata is present
  - both endpoints must never be `null`
- under truncation pressure, the implementation should treat endpoint admission and relation retention as an atomic decision unless the degraded-boundary rule above explicitly allows retention of a one-sided empirical relation
- if multiple adjacent candidates compete for the remaining budget at the same traversal depth, their evaluation order must still be deterministic

### Placeholder Insertion Boundary

- synthetic placeholder nodes must not be inserted into the base `ObservedTopologySlice`
- the emitted base slice must contain only empirically retained resources and relations
- a degraded relation with one `null` endpoint remains an empirical retained relation, not a synthetic placeholder node
- Structural Nulls belong only to signature-generation neighborhood construction, not to base slice materialization

### Degraded Boundary Metadata

- when unresolved adjacent structure is observed but cannot be retained in the bounded slice, the implementation may retain explicit degraded-boundary metadata on the affected empirical node or relation
- this metadata exists to support later placeholder-aware signature construction without polluting the base slice with synthetic topology
- when a relation is empirically observed but one endpoint cannot be retained as an empirical resource, degraded-boundary metadata may justify retention of that one-sided relation with a `null` endpoint
- observational references attached to retained resources remain part of the empirical slice payload and do not count as additional topology nodes

Still intentionally outside the V1 contract:
- exact budget values
- exact queue or traversal data-structure implementation
- exact degraded-boundary metadata field names

## [RC] Accepted Topology Direction

The topology component must be generated through a bounded neighborhood-based approach.

Shared implementation consequences:
- topology generation must start from normalized local structure, not from path equality
- `wl_hash_0 / wl_hash_1 / wl_hash_2` belong to the implementation target, not only to commentary
- graph reduction must happen before neighborhood hashing
- the topology component must remain structurally comparable rather than degenerating into a design that only supports brittle exact-path or whole-graph equality
- bounded neighborhood hashing is preferred because it preserves useful local structure under partial observation and minor infrastructure variation better than path-only or full-graph identity

## [RC] Generation Pipeline

Current strongest pipeline direction:

1. ingest a sealed, bounded observational telemetry window
2. derive canonical `interaction.type` and `deviation.type`
3. assemble the topology slice and apply deterministic graph reduction
4. synthesize node labels for the reduced graph
5. compute `wl_hash_0`
6. compute `wl_hash_1`
7. compute optional `wl_hash_2`
8. assemble the final `SignalSignature`
9. attach `signatureGenerationVersion`

What is already shared:
- topology hashing must be neighborhood-based
- the contract must emit the canonical V1 signature shape
- semantic derivation must precede iteration-0 node label construction logically
- graph reduction must happen before neighborhood hashing
- node label synthesis must operate on semantically normalized nodes, not raw telemetry labels
- the sealed telemetry window exists to present hashing with a bounded, already normalized local graph rather than with partially interpreted raw telemetry

Accepted V1 explanatory note:
- the pipeline is intentionally staged as normalization, then structure stabilization, then hashing
- this separation prevents graph reduction, node labeling, and final signature assembly from silently re-deriving semantics in inconsistent ways
- exact code-level phase boundaries may still be implemented tightly, but the logical sequencing is no longer optional

Accepted V1 implementation direction:
- logical phase ordering is mandatory, but a mandatory code-module split is not
- semantic derivation of `interaction.type` and `deviation.type` must happen once per materialization path
- downstream stages must reuse derived semantics rather than silently recomputing them
- the generation pipeline must consume an explicit sealed bounded input produced by materialization closure
- modular decomposition remains valuable when it improves isolated testing, validation, or deterministic reuse of generation steps

## [RC] Node Label Synthesis

Current strongest direction:
- every retained node should be turned into a deterministic low-cardinality baseline label before neighborhood hashing begins
- label synthesis is where canonical identity, canonical semantics, and structural role are frozen into a hashable local representation

Shared constraints:
- dynamic payload data must stay out
- runtime IDs must stay out
- instance-local infrastructure identifiers must stay out
- labeling must be based on normalized logical identity, not raw telemetry strings

### [RC] Canonical Identity

`canonical_identity` is now the strongest implementation concept for the node-identity component of iteration-0 label synthesis.

Current V1 direction:
- workload nodes use canonical `service.name`
- infrastructure or external dependency nodes use a deterministic composed identity derived from stable technology and endpoint metadata

Examples:
- `postgresql::payments-db.internal`
- `kafka::broker-cluster-1:9092`

Constraints:
- `canonical_identity` must be derived from an explicit, bounded strategy
- it must not be built from ad hoc producer-specific string concatenation
- it must exclude runtime-instantiated identifiers
- it must remain versionable through the signature-generation concern
- workload nodes use canonical `service.name`
- non-workload nodes use `<technology_family>::<normalized_target>`
- `canonical_identity` values should use lowercase ASCII
- `::` is the accepted V1 family/target delimiter
- raw paths, queries, payload fragments, and other free-form suffixes are excluded
- ports are included only when structurally relevant and stable

Current strongest candidate tuple:
- `canonical_identity`
- `interaction.type`
- `deviation.type`
- `structural_role`

Shared strengthening from research:
- `canonical_identity` is now preferred over raw `service.name` as the generalized node-identity component
- the tuple above is now the strongest V1 baseline unless a stronger low-cardinality alternative emerges
- dynamic fields such as instance IDs, timestamps, raw payload data, raw error text, and latency must remain excluded
- the tuple is intentionally small because iteration-0 labels must remain stable across telemetry modalities and minor infrastructure variation
- richer runtime detail belongs in references, pre-conditioning artifacts, or downstream analysis rather than in the iteration-0 baseline

### [RC] Structural Role

`structural_role` is now accepted as an explicit V1 component of the iteration-0 baseline tuple.

Current strongest candidate enum:
- `WORKLOAD`
- `GATEWAY`
- `BROKER`
- `DATA_STORE`
- `STRUCTURAL_NULL`

Purpose:
- distinguish topological node category independently from canonical identity
- prevent category collisions between workload, boundary, dependency, and placeholder nodes
- align label construction with graph reduction and Structural Null handling

Shared constraints:
- `structural_role` must remain low-cardinality
- it must encode topology-relevant node kind, not diagnosis or severity
- it must be derived deterministically from explicit reduction and identity rules
- exact enum naming may still evolve only if semantic meaning remains stable for V1

Still open:
- whether this tuple is sufficient on its own in every important V1 case
- exact byte representation and delimiter or typed-binary encoding strategy

These remaining points no longer block V1 implementation:
- tuple sufficiency is accepted for V1 unless contradicted by concrete implementation evidence
- byte representation is governed by the accepted JCS-based hashing payload contract, not by an additional open label-format decision

## [RC] Topology Hashing

Current strongest technical direction:
- iterative WL-style neighborhood hashing

Current strongest implementation candidate from research:
- structurally-typed multiset WL
- strict byte-level sorting of neighbor multisets
- BLAKE3 as the hashing primitive
- compact fixed-length digest

Accepted serialization mechanism for V1:
- RFC 8785 JCS is the canonical byte serialization mechanism for hashing inputs

Accepted hashing primitive for V1:
- BLAKE3

Accepted digest strategy for V1:
- `16-byte` digests for `wl_hash_0`, `wl_hash_1`, and `wl_hash_2`
- `32-byte` digest for final derived `SignalSignature.hash`

Shared so far:
- multi-iteration local hashing is the right direction
- byte-level deterministic ordering is necessary
- a compact digest is preferable to oversized default cryptographic outputs if collision behavior remains acceptable for V1
- cross-runtime determinism matters more than local implementation convenience
- the accepted contract favors canonical structured payload assembly over ad hoc free-form concatenation because opaque concatenation is too sensitive to runtime-specific formatting drift
- neighborhood aggregation must encode direction explicitly
- incoming and outgoing neighbors must not collapse into the same undifferentiated multiset
- direction markers are part of the hashing contract even if their exact textual or binary encoding is still open
- accepted V1 direction literals are `IN` and `OUT`
- accepted canonical hashing field names are:
  - `canonical_identity`
  - `structural_role`
  - `interaction_type`
  - `deviation_type`
  - `direction`
- canonical enum literals should use `UPPER_SNAKE_CASE`
- accepted V1 spellings include `DATA_STORE`, `INTERNAL_PROCESS`, and `MESSAGING_RECEIVE`
- canonical hashing records should use object-shaped payloads with fixed field names, not positional arrays
- accepted canonical hashing payload shapes are:
  - iteration-0 label payload:
    - `canonical_identity`
    - `structural_role`
    - `interaction_type`
    - `deviation_type`
  - neighbor entry payload:
    - `direction`
    - `neighbor_hash`
  - neighborhood payload:
    - `self_hash`
    - ordered `neighbors`
  - final derived signature-hash payload:
    - `topology`
    - `interaction_type`
    - `deviation_type`
- canonical hashing payloads must not serialize JSON `null`
- a hashing field is either present with a canonical value, omitted, or represented through an explicit Structural Null category when missing structure is semantically relevant
- ordered `neighbors` means lexicographic ordering by the typed tuple `(direction, neighbor_hash)` before canonical serialization
- omission is allowed only when a field is optional and structurally not applicable
- semantically relevant missing structure must be represented through an explicit Structural Null category
- silent defaults, empty strings, zero values, and untyped placeholders are not valid absence encodings in canonical hashing payloads
- domain values such as `NORMAL` are explicit semantic values, not serialization defaults
- canonical hashing payloads are internal contract artifacts, not public debug or export schemas
- debug, export, or operator-facing payloads are derived representations and must not redefine canonical hashing bytes
- the digest sizing above is now the accepted V1 baseline pending collision validation and possible future versioned revision
- accepted V1 canonical hashing bytes are produced through RFC 8785 JCS over the contract-owned payload shapes
- accepted V1 digests are produced by BLAKE3 over those canonical bytes

Still outside V1 closure:
- any future binary encoding alternative to JCS would require a new contract version
- collision behavior and adversarial stability still require explicit validation before implementation freeze

These do not reopen the accepted V1 hashing contract.

## [RC] Sparse Observation And Structural Nulls

Shared direction:
- degraded observation must not collapse into empty or pseudo-normal topology
- placeholder handling must be deterministic
- degraded and healthy observations are allowed to produce different topology hashes
- degraded observations must not be imputed back into apparently healthy topology through naive empty values, zero hashes, or statistical filling

Current strongest candidate:
- Structural Nulls

Structural Null means:
- a reserved, non-colliding virtual label representing a precise missing-structure condition

Shared strengthening from research:
- Structural Nulls should participate in hashing as explicit virtual nodes rather than being silently omitted
- the contract should treat degraded and healthy signatures as intentionally distinct operational realities
- correlation between degraded and healthy variants belongs downstream, not inside the generation contract

Accepted V1 Structural Null categories:
- `NULL_ROOT`
- `NULL_DOWNSTREAM_PEER`
- `NULL_UPSTREAM_PEER`

Accepted V1 injection rule:
- Structural Nulls participate only in neighborhood hashing layers:
  - `wl_hash_1`
  - `wl_hash_2`
- Structural Nulls do not participate in `wl_hash_0` in V1

Accepted V1 framing:
- omission is not a substitute for semantically relevant missing local structure
- Structural Nulls remain explicit virtual nodes with `STRUCTURAL_NULL` role semantics
- the output shape must expose Structural-Null participation explicitly through:
  - `wl_hash_1.containsStructuralNull`
  - `wl_hash_2?.containsStructuralNull`

Still outside V1 closure:
- future expansion of the Structural Null registry beyond the accepted V1 categories would require an explicit contract revision

## [RC] Explicit V1 Exclusions

This contract is intentionally closed around degradation-aware exact identity only.

It does not include:
- deterministic partial comparability between distinct exact signatures
- degraded-to-complete similarity evaluation
- shared-core comparison between distinct degraded observations
- sidecar or companion structures beside `SignalSignature`
- comparison payloads dedicated to future similarity evaluation
- grouping, clustering, anomaly correlation, or root-cause semantics based on signature proximity

These directions belong to [future-evolution.md](/persistent/job-change/docs/domains/observational/future-evolution.md).

## [RC] Graph Reduction Contract

Shared and stable:
- graph reduction is allowed in V1
- it must use explicit, deterministic, versioned rules
- it must not depend on hidden heuristics
- reduction exists to protect logical comparability from transient infrastructural topology, not to simplify the graph for aesthetic reasons

Current strongest candidate reduction families:
- service-mesh sidecars
- ingress or gateway pass-through nodes
- transparent L7 load balancers
- messaging or broker nodes that may need retention as conceptual boundaries rather than blind collapse

Shared strengthening from research:
- reduction categories should explicitly distinguish:
  - nodes that are collapsed
  - nodes retained as pass-through markers
  - nodes retained as conceptual boundary nodes
- V1 should not assume that every intermediary is reducible by the same rule shape

Accepted V1 reduction categories:
- `SIDECAR_PROXY`
  - collapse
- `API_GATEWAY`
  - retain as pass-through boundary node
- `LOAD_BALANCER`
  - retain as pass-through boundary node
- `MESSAGE_BROKER`
  - retain as explicit boundary node

Accepted rule framing:
- collapsed nodes are removed from the reduced slice while preserving logical connectivity
- pass-through boundary nodes remain in the reduced slice as intermediary structural markers
- explicit boundary nodes remain as conceptual topology nodes and are not collapsed away

Still outside V1 closure:
- exact catalog file format or DSL
- exact matching predicates used by the implementation artifact layer
- expansion beyond the accepted V1 reduction categories requires an explicit contract revision

## [RC] Observational References Contract

The implementation must preserve the pointer-only nature of observational references.

This applies to:
- `MetricReference`
- `SpanReference`
- `LogReference`

Shared constraints:
- references point to evidence; they do not embed hydrated evidence payloads
- `sourceLocator` remains opaque to the domain shape
- references must remain attached only to resources present in the slice

Implementation consequence:
- reference capture and serialization must be kept lightweight
- evidence hydration must remain downstream

## [RC] Reference Capture Strategy

Current strongest direction:
- resource-level reference attachment should happen during local materialization, not as a downstream patch-up step

Accepted V1 reference strategy:
- references are deduplicated per retained resource by canonical reference identity
- every retained resource must have a bounded reference budget
- deterministic ordering is required when emitted payload semantics or deterministic tests depend on it
- topology retention takes precedence over reference retention
- reference dropping under pressure is allowed only after retained-resource topology has already been decided

Still outside V1 closure:
- exact canonical identity shape for every reference kind
- exact per-resource cap values

## [RC] Log Handling In V1

The implementation contract must treat logs as follows:
- raw logs are not topology sources
- raw logs are not primary canonical comparison anchors
- conditioned log-derived signals may contribute semantically to `interaction.type` and `deviation.type`

This implies:
- heavy log parsing belongs in pre-conditioning
- the generation contract should consume structured attributes, not raw unstructured log text

## [RC] Semantic Derivation Of `interaction.type`

Shared direction:
- `interaction.type` must be derived through governed canonical mappings
- protocol- and framework-specific details should not leak directly into the final signature

Current strongest candidate mapping families:
- `HTTP_SERVER`
- `HTTP_CLIENT`
- `RPC_SERVER`
- `RPC_CLIENT`
- `MESSAGING_PUBLISH`
- `MESSAGING_RECEIVE`
- `DATA_STORE_CLIENT`
- `DATA_STORE_SERVER`
- `INTERNAL_PROCESS`

Accepted minimal V1 vocabulary:
- `HTTP_SERVER`
- `HTTP_CLIENT`
- `RPC_SERVER`
- `RPC_CLIENT`
- `MESSAGING_PUBLISH`
- `MESSAGING_RECEIVE`
- `DATA_STORE_CLIENT`
- `DATA_STORE_SERVER`
- `INTERNAL_PROCESS`

Accepted fallback rule:
- use the most specific observational interaction family available from normalized telemetry
- fall back to `INTERNAL_PROCESS` only when no stronger canonical interaction family applies

Accepted V1 mapping-governance rule:
- the exact mapping matrix is a required versioned contract artifact
- the matrix owns deterministic conflict resolution for mixed or incomplete normalized attributes
- each materialized observation resolves to exactly one canonical `interaction.type`
- multi-valued interaction semantics are not valid in V1
- when no stronger matrix rule survives, fallback remains `INTERNAL_PROCESS`

## [RC] Semantic Derivation Of `deviation.type`

Shared direction:
- `deviation.type` must be derived through governed canonical mappings
- raw error strings must not be hashed directly into the topology baseline label

Current strongest candidate mapping families:
- `NORMAL`
- `FAULT_TIMEOUT`
- `FAULT_DISCONNECT`
- `FAULT_RESOURCE`
- `FAULT_UNAUTHORIZED`
- `FAULT_INTERNAL`
- `UNKNOWN_FAULT`

Accepted minimal V1 vocabulary:
- `NORMAL`
- `FAULT_TIMEOUT`
- `FAULT_DISCONNECT`
- `FAULT_RESOURCE`
- `FAULT_UNAUTHORIZED`
- `FAULT_INTERNAL`
- `UNKNOWN_FAULT`

Accepted deterministic precedence chain:
1. explicit exception typology
2. domain-specific explicit errors
3. HTTP/RPC 5xx
4. HTTP/RPC 4xx
5. generic error status without stronger semantic classification
6. normal execution

Accepted fallback rule:
- if a fault signal is present but cannot be mapped to a stronger canonical category, use `UNKNOWN_FAULT`
- use `NORMAL` only when no fault-class signal survives canonical derivation

Accepted V1 mapping-governance rule:
- exact same-tier conflict handling is governed by a versioned mapping artifact
- each materialized observation resolves to exactly one canonical `deviation.type`
- multi-valued deviation semantics are not valid in V1
- conditioned log-derived exception evidence may contribute only after governed normalization
- raw log text never directly determines canonical fault classification
- unresolved stronger same-tier conflicts degrade to `UNKNOWN_FAULT`

## [RC] Versioning Boundary

`ObservedEpisode.signatureGenerationVersion` is already part of the canonical model.

Shared implementation consequence:
- generation semantics must be versioned explicitly

Shared triggers:
- normalization logic changes
- canonical mapping changes
- graph-reduction rule changes
- conditioning/parser changes when they affect generated signature semantics

Accepted versioning rule:
- `signatureGenerationVersion` uses monotonic contract versions:
  - `1`, `2`, `3`, ...
- increment the version whenever the canonical generated contract changes
- do not increment the version for implementation-only changes that preserve canonical outputs

Examples that require a new contract version:
- hashing primitive changes
- digest-length changes
- WL iteration or multiset chaining changes
- canonical serialization changes that alter hashing bytes
- reduction-rule changes that alter canonical outputs
- structural-null semantic changes that alter canonical outputs
- canonical mapping changes that alter canonical outputs

Not version triggers:
- downstream correlation changes
- UI or visualization changes
- incident-management changes outside signature generation
- refactors, optimizations, or test-only changes that preserve canonical outputs

## [RC] Implementation Artifacts

Current strongest direction:
the implementation contract should be backed by explicit normative artifacts, even when `v1` packages them in code.

Current strongest candidate model-artifact set:
- reduction rule catalog
- semantic mapping matrix
- structural null vocabulary registry
- reference implementation test suite for known hash outputs

Accepted V1 artifact posture:
- the reduction catalog, semantic mapping matrix, structural-null registry, and equivalent governed artifacts are normative parts of the observational generation model
- they are not incidental implementation files
- in `v1`, they may be packaged in code rather than externalized into standalone artifact files
- even when packaged in code, they must remain explicit, structured, and suitable for deterministic tests
- they are co-versioned with the generation contract
- changes that alter canonical outputs are contract-affecting changes
- runtime code, tests, and active model-artifact versions must remain aligned

Still outside V1 closure:
- exact artifact file formats
- future externalized artifact placement, if code-local packaging is later abandoned
- publication and rollout workflow

## [RC] Explicit Non-Goals For V1

The following should not be implemented in V1:
- ML-based imputation of missing topology
- probabilistic topology recovery
- global full-graph hashing
- payload-derived signatures
- raw log to topology edge creation

## [RC] Deferred Scope Boundary

The implementation contract must preserve the current project deferment:
- pure metric-driven cases are not first-class observed events in V1

Implementation consequence:
- do not force pure metric-only detections into the `ObservedEpisode` flow
- if introduced later, they should use a separate detection path and converge downstream

## [RC] Core V1 Contract Closure Summary

The following contract-shaping areas are now explicitly accepted for V1:
- iteration-0 baseline tuple
- JCS as canonical hashing serialization
- BLAKE3 as hashing primitive
- 16-byte local topology digests and 32-byte final signature digest
- first explicit reduction catalog
- first explicit Structural Null catalog
- canonical `interaction.type` vocabulary
- canonical `deviation.type` vocabulary
- final derived `hash?` as a contract-owned output over the accepted signature payload

Explanatory closure:
- V1 is intentionally the smallest contract that is still strong enough to generate a bounded, structurally comparable, semantically normalized `SignalSignature`
- any richer future contract must justify its additional complexity against determinism, boundedness, and cross-runtime stability rather than against theoretical completeness alone

Remaining implementation work does exist, but it is now:
- implementation architecture
- mapping-artifact closure
- testing and validation before freeze

Those concerns do not reopen the accepted V1 generation contract.

## [RC] Pre-Freeze Validation Gates

Implementation freeze should not happen before validating these gates explicitly:
- collision smoke behavior of the chosen hash strategy on representative graph families
- graph-reduction stability under ignorable infrastructure variation
- degraded-observation behavior under accepted Structural Null rules
- consistency of label synthesis and canonical hashing bytes across admitted runtimes
- conditioning stability for log-derived signals when they contribute to canonical derivation
- that degraded and healthy topology variants do not collapse into the same signature because of placeholder misuse
- that deterministic ordering prevents scheduling or concurrency drift in produced `wl_hash_*`
- that structural directionality is derived from graph linkage rather than skew-prone timestamps

Accepted V1 framing:
- these gates do not reopen the accepted generation contract
- they are mandatory before implementation freeze, not before implementation start
- a failure in any gate requires contract revision, mapping revision, or version bump discipline rather than ad hoc local exceptions

## [RC] Testing Strategy Scope

This document also carries the implementation-facing testing strategy for the observational model.

The testing scope covers:
- canonical domain behaviour
- implementation-oriented generation-contract behaviour
- integration assumptions at the observational boundary

It does not treat full downstream diagnosis or incident-management behavior as part of the observational testing target.

## [RC] Testing Layers

The implementation-facing testing strategy is organized into these layers:

1. domain invariant tests
2. stateful materialization tests
3. generation-contract tests
4. replay and scenario tests
5. boundary schema and consumer contract tests
6. bounded collision and adversarial hashing tests
7. thin end-to-end smoke tests

This ordering is also the current ROI ranking from strongest to weakest for V1.

### [RC] Domain Invariant Tests

These tests validate canonical observational behaviour that should remain stable even if internal implementation changes.

Primary targets:
- `ObservedEpisode` structural validity
- `ObservedTopologySlice` boundedness and referential integrity
- `TopologyFocus` resolution inside the slice
- reference objects as pointer-only structures
- `SignalSignature` shape-level validity and forbidden-field exclusions
- governed vocabulary membership or explicit fallback token presence

Current strongest techniques:
- example-based tests
- property-based tests for invariants and boundedness
- property-based testing is especially valuable here because many slice and signature constraints are invariant-style rules rather than one-off expected examples

### [RC] Stateful Materialization Tests

These tests validate the temporal and stateful correctness of the observational flow.

Primary targets:
- closure immutability after materialization-window end
- deterministic output under deterministic scheduling
- late-signal handling
- distinction between focal, supporting, and truly rejected signals
- boundedness under fan-in and truncation

Current strongest test harness direction:
- virtual clock
- deterministic scheduler
- in-memory retention/materialization store

### [RC] Generation-Contract Tests

These tests validate the implementation-oriented signature-generation contract.

Primary targets:
- reduction rule behaviour
- canonical mapping determinism
- placeholder and degraded-observation behaviour
- `wl_hash_*` determinism and invariance
- `signatureGenerationVersion` boundary correctness

Current strongest techniques:
- small semantic fixtures
- metamorphic tests
- bounded golden/reference cases
- metamorphic testing is especially valuable because reduction and hashing often have oracle problems where invariance under controlled graph transformations is easier to assert than one exact fully materialized output

### [RC] Replay And Scenario Tests

These tests validate full observational behavior against curated signal streams without requiring production-fidelity infrastructure.

Primary targets:
- end-to-end materialization outcomes for small replay packs
- repeated logical failures across runtime-instantiated differences
- degraded observation scenarios
- version-boundary replay comparison

### [RC] Boundary Schema And Consumer Contract Tests

These tests validate the emitted observational boundary as a consumable contract.

Primary targets:
- serialization round-trip of `ObservedEpisode`
- downstream consumer parseability
- schema compatibility for versioned evolution

### [RC] Collision And Adversarial Hashing Tests

These tests are required as a bounded validation suite for the accepted V1 hashing contract.

Accepted V1 suite shape:
- permutation invariance for ordered-neighbor construction inputs that are semantically identical
- directed-neighborhood sensitivity, proving that `IN` / `OUT` changes affect neighborhood hashes when structure changes
- sparse-neighborhood determinism, including absence of `wl_hash_2` and accepted Structural Null injection
- degraded-vs-healthy separation, proving that placeholder-aware degraded variants do not silently collapse into healthy signatures
- bounded collision smoke behavior on representative reduced graph families
- at least one adversarial family where WL equality or neighborhood similarity must not be misread as full logical equivalence

Accepted V1 posture:
- `wl_hash_*` are high-signal grouping keys
- they are not treated as mathematical proof of equivalence
- the suite is bounded and representative, not an attempt at exhaustive non-collision proof

### [RC] Thin End-To-End Smoke Tests

V1 should include at most a thin smoke path through real infrastructure.

These tests remain low priority because:
- they are expensive
- they are brittle
- they should not block V1 implementation freeze on their own

## [RC] Test Oracles

The implementation strategy should use explicit test oracles, not generic "looks correct" assertions.

Current strongest shared oracles:

- domain invariant oracle
  - emitted or constructed `ObservedEpisode` is structurally valid, bounded, and referentially sound
- materialization-window oracle
  - closure immutability and deterministic output under deterministic scheduling
- reduction metamorphic oracle
  - ignorable infrastructure transformations do not change reduced logical topology
- canonical mapping oracle
  - mapping is total, deterministic, and version-guarded
- WL hashing oracle
  - determinism, permutation invariance, sparse-neighborhood stability
- schema/consumer contract oracle
  - downstream consumers can parse and validate the emitted episode

Accepted testing seam note:
- versioned mapping catalogs, reduction catalogs, placeholder registries, and small canonical fixtures should be treated as first-class contract artifacts
- tests should depend on those artifacts more strongly than on incidental code structure, because the artifacts are the real cross-version seam of signature generation

## [RC] Mandatory V1 Test Scenarios

The following scenario families should be treated as mandatory for V1:

- repeated logical failure across runtime-instantiated differences
- late signal after window closure
- promoted vs supporting vs truly rejected signal distinction
- bounded slice under fan-in and truncation
- degraded topology with deterministic placeholder use
- graph reduction invariance under ignorable intermediaries
- sparse-neighborhood hashing with absent `wl_hash_2`
- canonical mapping fallback for unknown raw inputs
- version-boundary replay comparison across `signatureGenerationVersion`

Each scenario family should preferably have:
- a normal variant
- a degraded variant

## [RC] Minimum Test Scope Before Implementation Freeze

Before implementation freeze, the following should exist:

- domain invariant suite
- boundedness and referential-integrity tests
- deterministic materialization-window integration tests
- canonical mapping fixtures with version-bump enforcement
- reduction-rule catalogue tests
- schema/shape tests for emitted `ObservedEpisode`

## [RC] Strongly Recommended Soon After

These should follow soon after the first freeze-capable implementation:

- replay harness with small curated datasets
- WL collision smoke tests on representative generated graphs
- one adversarial WL family regression test
- conditioned log-derived signal contract tests at representation level

## [RC] Explicitly Not Required For V1 Testing

The following are explicitly out of the V1 minimum testing burden:

- full production-fidelity end-to-end observability environments
- exhaustive collision-proofing
- large parser-centric log test suites
- brittle golden snapshots of full raw-telemetry-derived episode payloads

## [RC] Testing Artifacts

Current strongest direction is to treat test-supporting artifacts as first-class implementation assets.

Current strongest candidate set:
- `observed_episode.schema.*`
- canonical vocabulary artifact
- versioned mapping catalogs
- versioned reduction-rule catalogs
- canonical graph fixtures in a small internal DSL
- conditioned-signal fixtures
- materialization stream fixtures
- replay datasets with expected outputs or expected properties

Accepted V1 testing-artifact posture:
- testing artifacts are contract-verification artifacts, not incidental test data
- they are derived from and constrained by the normative generation model artifacts
- they must remain machine-readable and deterministic-test-friendly
- they must be versioned or version-keyed consistently with `signatureGenerationVersion`
- their ownership follows the generation contract and its normative model artifacts

Still outside V1 closure:
- exact file formats
- future externalized testing-artifact layout, if standalone artifact packaging is later adopted
- publication workflow

## [RC] Property-Based And Metamorphic Testing

Shared direction:
- property-based testing is a strong fit for invariants and boundedness
- metamorphic testing is a strong fit for reduction invariance and degraded-observation relations

Good candidates:
- slice boundedness
- referential integrity
- insertion invariance for ignorable intermediaries
- alias invariance for runtime identifiers
- deterministic placeholder behavior

Accepted V1 verification posture:
- property-based and metamorphic testing are required verification techniques for the generation contract
- generators must be model-aware and respect the contract's bounded semantics
- a minimum normative metamorphic catalog must exist for V1
- the minimum pre-freeze suite must include invariants covering:
  - boundedness
  - referential integrity
  - reduction invariance
  - runtime-alias invariance
  - degraded placeholder determinism

Still outside V1 closure:
- exact generator implementation strategy
- full relation-catalog expansion

## [RC] Fixture And Replay Evolution Across Versions

Shared direction:
- versioned artifacts should be treated as the real contract seam for testing
- fixtures and replay datasets must evolve with `signatureGenerationVersion`

Current strongest implementation consequence:
- tests should depend primarily on versioned artifacts and expected properties, not on incidental code structure

Accepted V1 rule:
- `signatureGenerationVersion` changes when canonical generation behavior changes
- fixture and replay packs must track that versioning boundary
- fixture packs may be rewritten within the same version when they improve coverage, add previously untested scenarios, fix non-semantic mistakes, or improve clarity
- what must not happen within the same version is silently changing the expected canonical behavior of already published outputs
- replay packs may use mixed expectations:
  - exact expected signatures where canonical bytes matter
  - property assertions where full emitted episodes would be unnecessarily brittle

Still outside V1 closure:
- exact repository layout
- naming conventions

These remaining points are organizational and do not block implementation start.
