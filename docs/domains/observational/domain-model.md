# Observational Domain

This document is the canonical domain reference for the Observational Bounded Context.

Status markers used in this document:
- `[RC]`: closed enough for canonical migration; semantic boundary is clear and remaining uncertainty is methodological or implementation-level
- `[WIP]`: directionally stable, but not yet closure-ready; at least one structural or terminological aspect is still under active refinement
- `[DRAFT]`: core shape still open; meaningful alternatives or unresolved methodology remain and canonical migration would be premature

Document closure status:
- Observational domain model: `Stable for V1`
- Signature-generation contract: `delegated to implementation-contract.md`
- Validation and testing strategy: `owned by implementation-contract.md`

## [RC] Purpose

The Observational Bounded Context exists to turn admitted telemetry into significant observed facts that can be correlated downstream.

It does not diagnose problems.
It does not prepare the full investigation workspace.
It materializes the first observable application slice in which a problematic pattern appears to emerge.

## [RC] Domain Pipeline

```text
TelemetrySignal -> ObservedEpisode -> Anomaly -> Problem
```

## [RC] Working Diagram

```mermaid
classDiagram
direction LR

namespace ObservationalBoundedContext {
  class TelemetrySignal
  class ConditionedLogDerivedSignal
  class IngestionPolicy
  class ObservedEpisode {
    +episodeId
    +timeframe
    +observedTopologySlice
    +signature
    +signatureGenerationVersion
  }
  class OccurrenceTimeframe {
    +startedAt
    +endedAt?
    +detectedAt
  }
  class ObservedTopologySlice {
    +focus
    +resources
    +relations
  }
  class TopologyFocus {
    +focusType
    +resourceId?
    +relationId?
  }
  class ObservedResource {
    +resourceId
    +resourceType
    +displayName?
    +attributes
    +adjacentRelationIds?
    +metricReferences?
    +spanReferences?
    +logReferences?
  }
  class ObservedRelation {
    +relationId
    +relationType
    +sourceResourceId?
    +targetResourceId?
    +attributes
    +degradedBoundaryMetadata?
  }
  class MetricReference {
    +metricRefId
    +metricKey
    +observedAt
    +sourceLocator
  }
  class SpanReference {
    +spanRefId
    +traceId
    +spanId
    +parentSpanId?
    +spanKind?
    +observedAt
    +sourceLocator
  }
  class LogReference {
    +logRefId
    +observedAt
    +sourceLocator
  }
  class SignalSignature {
    +topology
    +interaction.type
    +deviation.type
    +hash?
  }
  class SignatureTopology {
    +wl_hash_0
    +wl_hash_1.hash
    +wl_hash_1.containsStructuralNull
    +wl_hash_2?.hash
    +wl_hash_2?.containsStructuralNull
  }
}

namespace AnalyticalCorrelationBoundedContext {
  class Anomaly
}

namespace IncidentProblemManagementBoundedContext {
  class Problem
}

TelemetrySignal <|-- ConditionedLogDerivedSignal

ObservedEpisode --> OccurrenceTimeframe : timeframe
ObservedEpisode --> ObservedTopologySlice : observedTopologySlice
ObservedEpisode --> SignalSignature : signature
SignalSignature --> SignatureTopology : topology

ObservedTopologySlice --> TopologyFocus : focus
ObservedTopologySlice --> "1..*" ObservedResource : resources
ObservedTopologySlice --> "0..*" ObservedRelation : relations

ObservedResource --> "0..*" ObservedRelation : adjacent
ObservedResource --> "0..*" MetricReference : metrics
ObservedResource --> "0..*" SpanReference : spans
ObservedResource --> "0..*" LogReference : logs

ObservedEpisode --> Anomaly : correlated into
Anomaly --> Problem : may promote to
```

Pipeline meaning:
- `TelemetrySignal`: atomic admitted telemetry signal
- `ObservedEpisode`: materialized observed fact prepared for downstream correlation
- `Anomaly`: aggregation of logically equivalent observed episodes over time
- `Problem`: confirmed systemic operational violation prepared for downstream investigation and resolution handling

## [RC] Boundary

The Observational Bounded Context is responsible for:
- admitting telemetry signals through `IngestionPolicy`
- retaining signals briefly during local observation and materialization when needed
- materializing a bounded `ObservedEpisode`
- exposing the first observable application slice relevant to the observed fact
- producing a logical fingerprint through `SignalSignature`

The Observational Bounded Context is not responsible for:
- diagnosis
- root cause analysis
- blast radius computation
- repository or VCS resolution
- full evidence hydration
- downstream correlation of multiple observed episodes into one anomaly narrative

## [RC] Observational Flow Behavior

The Observational Bounded Context is not only a static model.
It also owns the behavioral flow that turns admitted telemetry into a correlable observed fact.

### [RC] Ingress And Materialization Flow

The Observational Bounded Context owns the behavioral flow that:
- admits telemetry through `IngestionPolicy`
- retains supporting signals briefly when bounded materialization requires them
- materializes bounded `ObservedEpisode` instances
- emits those observed facts downstream for later correlation

This document intentionally does not freeze the detailed ingress architecture.

Still outside canonical closure here:
- exact flow-fabric shape
- exact supporting-store shape
- exact candidate or pre-materialization architecture

It is not responsible for:
- diagnosis
- full evidence hydration
- downstream anomaly correlation

Detailed ingress, candidate, supporting-store, and pre-materialization architecture are owned by [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md).
Deterministic materialization and signature-generation mechanics are owned by [implementation-contract.md](/persistent/job-change/docs/domains/observational/implementation-contract.md).

### [RC] Materialization Window

The observational flow may retain telemetry signals briefly within a bounded materialization window before `ObservedEpisode` emission.

This materialization window is the stabilization phase in which admitted and supporting signals may still contribute to the same observed fact.

It exists to support:
- local observation around a focal node
- observation expansion within the first observable slice
- stabilization of the final `ObservedEpisode` before downstream emission

This retained signal set is temporary and operational.
It is not a second persistent domain store.

The exact runtime duration, count thresholds, and truncation behavior of the materialization window are intentionally outside the canonical domain model.

### [RC] Signal Roles During Materialization

During observational flow execution, signals may play different roles:

- focal signal
  - the signal that triggers or anchors local observation
- supporting signal
  - a signal retained briefly because it helps materialize the observed fact
- truly rejected signal
  - a signal that is neither promoted nor retained as supporting context

Not every non-promoted signal is truly rejected.

These are lifecycle roles inside observational flow execution.
They are not emitted fields of `ObservedEpisode`.

The exact deterministic mechanics that collapse runtime policy into these roles belong to the implementation contract, not to the canonical domain model.

### [RC] Observation Expansion And Retention

After admission, the observational flow may expand locally around the focal node before retaining the final `ObservedEpisode`.

This behavior may include:
- collecting supporting signals within the same first observable slice
- attaching observational references to the participating resources
- deciding whether the resulting materialized observation is worth retaining

The exact coherence principle used for this local expansion is intentionally not modeled as a static domain structure at this stage.
It remains a policy or process concern.

Local expansion and temporary retention are canonical lifecycle behaviors of the observational flow.
Their exact bounded selection, coherence, and retrieval mechanics belong to the implementation contract and ingress/materialization architecture, not to the canonical domain model.

At materialization-window closure, the observational flow finalizes the current `ObservedEpisode` and emits it downstream.

This finalization freezes, at minimum:
- `TopologyFocus`
- `ObservedTopologySlice`
- `SignalSignature` in the form available at the time of emission

## [RC] Core Concepts

### [RC] TelemetrySignal

Atomic telemetry signal admitted into the observational flow.

Examples:
- span
- log record
- metric point
- metric histogram sample
- conditioned log-derived signal

Properties:
- immutable
- write-oriented
- close to telemetry input
- not yet a correlated observed fact

`TelemetrySignal` may be either raw admitted telemetry or pre-conditioned observational telemetry produced before the observational boundary.

### [RC] IngestionPolicy

`IngestionPolicy` acts on `TelemetrySignal`.

Its responsibility is admission, not diagnosis.
Signals that pass admission may contribute to the materialization of an `ObservedEpisode`.

Important consequence:
- a signal that is not directly promoted is not automatically truly rejected
- some signals may be retained briefly as supporting context during local materialization

### [RC] ObservedEpisode

Materialized observed fact.

```text
ObservedEpisode
- episodeId
- timeframe
- observedTopologySlice
- signature
- signatureGenerationVersion
```

Meaning:
- answers `when`
- answers the logical observed event identity
- exposes the first observable application slice in which the problem appears to emerge
- exists to support downstream correlation
- carries the version of the methodology used to generate its signature

It is not:
- a telemetry payload dump
- a diagnosis artifact
- the investigation workspace
- the whole problem space

## [RC] Temporal Dimension

### [RC] OccurrenceTimeframe

```text
OccurrenceTimeframe
- startedAt
- endedAt?
- detectedAt
```

`OccurrenceTimeframe` carries the temporal boundary of the observed fact.

## [RC] Topological Dimension

### [RC] ObservedTopologySlice

```text
ObservedTopologySlice
- focus
- resources
- relations
```

The topology slice is the first observable application slice relevant to the observed fact.
It is not the whole graph of the problem.

Rules:
- it must remain structurally bounded
- boundedness exists to preserve the first-slice character of `ObservedEpisode`
- bound values are configuration-driven
- truncation strategy is not part of the stabilized domain model

The observational bounded context must tolerate degraded topology.

Incomplete or weakly resolved topology does not automatically invalidate an observed fact.
A degraded observation may still materialize as an `ObservedEpisode` when it remains significant within the observational flow.

Accepted V1 direction:
- the emitted `ObservedTopologySlice` remains empirical
- synthetic missing nodes do not appear as `ObservedResource`
- degraded local structure may still participate in signature generation through governed Structural Null handling
- degraded observation is admissible only outside the observational core required to derive:
  - `wl_hash_0`
  - `interaction.type`
  - `deviation.type`

Explicitly outside V1 here:
- partial comparability between distinct exact signatures
- sidecar or companion structures beside `SignalSignature`
- comparison payloads for cross-signature similarity

See also: [future-evolution.md](/persistent/job-change/docs/domains/observational/future-evolution.md).

### [RC] TopologyFocus

```text
TopologyFocus
- focusType
- resourceId?
- relationId?
```

`TopologyFocus` identifies the semantic center of the observed fact.

`TopologyFocus` is the minimal topological anchor of `ObservedEpisode`.

It identifies the resource or relation around which the observational bounded context organizes the first observable slice of the observed fact.

It is:
- local
- structural
- observational
- not a root-cause claim

It exists to support materialization of the observed fact.
It does not by itself define where the problem truly originates.

Rules:
- resource-centered episodes focus on an `ObservedResource`
- edge-centered episodes focus on an `ObservedRelation`
- `TopologyFocus` is discriminated by `focusType`
- valid V1 shapes are:
  - `focusType = RESOURCE` with `resourceId` present and `relationId` absent
  - `focusType = RELATION` with `relationId` present and `resourceId` absent
- exactly one focus target must be present
- the selected focus must belong to the emitted empirical slice
- the selected focus must remain sufficient to support:
  - `wl_hash_0`
  - center-out slice assembly

### [RC] ObservedResource

```text
ObservedResource
- resourceId
- resourceType
- displayName?
- attributes
- adjacentRelationIds?
- metricReferences?
- spanReferences?
- logReferences?
```

`ObservedResource` represents a node in the observed topology slice.

Rules:
- metric, span, and log references have equal dignity as observational pointers
- these references identify where downstream correlation should hydrate and inspect further
- VCS identity is not an invariant of `ObservedResource`
- passive VCS-related metadata may remain only if already present in observed telemetry
- active VCS resolution is downstream

### [RC] ObservedRelation

```text
ObservedRelation
- relationId
- relationType
- sourceResourceId?
- targetResourceId?
- attributes
- degradedBoundaryMetadata?
```

`ObservedRelation` represents an edge in the observed topology slice.

Rules:
- it remains the autonomous edge representation
- it carries relation semantics and pointers to the participating resources
- `ObservedResource` may reference adjacent edges for navigability but does not own the relation
- in V1, one endpoint may be `null` only when:
  - the relation itself is empirically observed
  - the missing endpoint is a defensible degraded-boundary fact
  - explicit degraded-boundary metadata accompanies that representation
- both endpoints must not be `null`

## [RC] Observational References

### [RC] MetricReference

```text
MetricReference
- metricRefId
- metricKey
- observedAt
- sourceLocator
```

Rules:
- pointer only, not metric summary
- `sourceLocator` is opaque to the domain model
- used to tell downstream correlation where metric evidence can be hydrated
- pure metric-driven problem detection is intentionally outside the current observational flow

### [RC] SpanReference

```text
SpanReference
- spanRefId
- traceId
- spanId
- parentSpanId?
- spanKind?
- observedAt
- sourceLocator
```

Rules:
- enough to recover the span and related trace
- may expose a small set of local observational facts useful for downstream correlation
- `sourceLocator` is opaque to the domain model
- downstream correlation is responsible for broader trace stitching and consolidation

### [RC] LogReference

```text
LogReference
- logRefId
- observedAt
- sourceLocator
```

Rules:
- pointer only, not embedded log payload
- may represent application logs, framework logs, JVM logs, or system logs relevant to the observed slice
- not required to be subordinated to a span
- `sourceLocator` is opaque to the domain model
- `LogReference` is not the same thing as a conditioned log-derived signal used as a normalization input

Normalized log templates may support signature derivation, but they are not currently treated as primary canonical comparison anchors.

This boundary exists because log variability and template instability may introduce false negatives in logical equivalence, even when two observed episodes describe the same underlying failure pattern.

Their exact structural role in `SignalSignature` remains open.

Current V1 direction under evaluation:
- raw logs are not treated as primary canonical comparison anchors
- templated or conditioned log-derived signals may become primary normalization inputs when produced through a stable, versioned pre-observational conditioning process

## [RC] SignalSignature

`SignalSignature` is the canonical logical fingerprint of the observed event.

In `v1`, `SignalSignature` is:
- exact identity
- degradation-aware
- not a cross-signature comparability contract

The V1 direction is now strong enough to define a closure-oriented structured shape, even though some methodological details still remain under active refinement.
It should be read as the smallest defensible V1 shape that preserves logical comparability without pretending to close every runtime or pipeline concern inside the canonical domain document.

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

Shape notes:
- `topology.wl_hash_0`
  - canonical, infrastructure-stripped identity of the focal node
- `topology.wl_hash_1`
  - primary local neighborhood level around the focal node
  - exposes:
    - `hash`
    - `containsStructuralNull`
- `topology.wl_hash_2?`
  - optional extended local neighborhood level when sufficient depth is available
  - when present, exposes:
    - `hash`
    - `containsStructuralNull`
- `hash?`
  - derived from the structured signature and not primary

V1 degraded-shape rules:
- `wl_hash_0` remains a pure focal-identity digest
- `wl_hash_1.containsStructuralNull` may be `true`
- `wl_hash_2?.containsStructuralNull` may be `true`
- absence of `wl_hash_2?` remains distinct from a present but degraded `wl_hash_2`
- degraded and complete observations may both be valid, but they must not collapse into the same exact signature
- deterministic partial comparability across distinct signatures is outside `v1`

Closure note:
- the V1 shape is considered closed enough for canonical migration
- validation of collision behavior, graph-reduction stability, degraded-observation behavior, and the detailed signature-generation contract remains required before implementation freeze
- the canonical domain document owns the structural shape and the meaning of the fields
- the implementation-oriented generation contract owns the deterministic mechanics that produce those fields from bounded observational telemetry

What is already decided:
- it belongs at the root of `ObservedEpisode`
- it must fingerprint the logical observed event, not the telemetry payload category
- the same logical event should remain fingerprintable even when it is observed through different telemetry modalities or protocol surfaces
- it may include logical `who` and `where` information only when they are part of the logical identity of the observed event
- it must exclude runtime-instantiated identifiers and runtime-cardinality noise
- it must remain observational, not evaluative
- the same logical propagated failure should yield the same signature across repeated occurrences
- it is expected to remain structurally comparable and not collapse into a purely opaque hash
- if a hash is introduced, it should be derived from the structured signature rather than replacing it
- `ObservedEpisode` carries `signatureGenerationVersion` as the version of the methodology that generated the signature
- this versioning concern does not mean that `ObservedEpisode` itself is versioned as a whole
- changes to normalization, canonical mappings, or graph-reduction logic belong to this versioned signature-generation concern

`SignalSignature` depends on governed canonical vocabularies.

The domain model intentionally distinguishes between:
- the canonical shape of the emitted fingerprint
- the generation contract that derives that fingerprint

The former belongs here.
The latter belongs in the implementation-oriented contract because it must define sequencing, reduction timing, byte serialization, hashing, placeholder handling, and other deterministic mechanics that are not themselves domain concepts.

Future comparability extensions, companion structures, and comparison payloads are not part of the active `v1` contract and belong in [future-evolution.md](/persistent/job-change/docs/domains/observational/future-evolution.md).

Its generation is expected to derive logical resource identity from stable semantic or deployment-level metadata before the signature is materialized.

Runtime-instantiated infrastructure identity must be stripped before signature generation.

Topology normalization may collapse transient infrastructural intermediaries when they do not represent the logical application interaction being fingerprinted.

This graph reduction must be governed through explicit, deterministic, and versioned reduction rules.

These vocabularies must remain:
- bounded
- stable
- observational

Framework-specific, protocol-specific, and stack-specific details belong to normalization and mapping rules, not to the canonical taxonomy itself.

Evolution of these vocabularies must align with `signatureGenerationVersion`.

Candidate dimensions currently under evaluation:
- logical topology involved in the observed event
- normalized interaction or failure pattern
- normalized deviation pattern

Current direction:
- the topology component of `SignalSignature` no longer stops at `TopologyFocus` plus an immediate local relation
- that focus-centered view remains a strong local materialization baseline, but it is considered too weak as the final topology shape of the fingerprint
- the strongest current V1 direction is a bounded neighborhood-based topology represented through explicit local topology hashes
- exact-path equality and exact full-graph equality are not considered strong primary models for topology fingerprinting in this bounded context

This bounded-neighborhood direction exists because minor transport or infrastructure variation should not fracture the logical fingerprint of an otherwise equivalent observed event.
It also exists because reused shared dependencies and partial observation make simple path or immediate-relation models too weak, while full-graph identity is too brittle and too expensive for this bounded context.

Current semantic guidance for candidate signature dimensions:
- a candidate `interaction` dimension, if retained in the final shape, should identify the normalized logical mode of the observed behavior or relation
- a candidate `deviation` dimension, if retained in the final shape, should identify the normalized anomalous outcome of that behavior
- a candidate `interaction` dimension should not embed failure semantics
- a candidate `deviation` dimension should remain observational and should not drift into diagnosis
- candidate `interaction` and `deviation` dimensions are expected to be produced through governed canonical mappings rather than copied directly from protocol- or framework-specific telemetry values
- log-derived normalized information may contribute to `interaction.type` and `deviation.type`
- V1 does not treat logs as a source for topology reconstruction

This means framework-specific, protocol-specific, and stack-specific observations belong to normalization and mapping rules, while the emitted signature stays anchored to bounded canonical vocabularies and local topology identity.

This also means V1 deliberately treats ingestion, transport, and pre-conditioning complexity as subordinate to the observational semantics carried by the final signature.
The signature is the durable product of the bounded context.
The telemetry pipeline that feeds it exists to support this product, not to replace or redefine it.

Dimensions that must stay out:
- `traceId`
- `spanId`
- `resourceId`
- `relationId`
- `observedAt`
- `sourceLocator`
- pod, container, deployment instance, or IP identity
- user, session, request, order, or tenant-specific identifiers

## [RC] Downstream Concepts

### [RC] Anomaly

`Anomaly` aggregates logically equivalent observed episodes over time.

Responsibilities:
- deduplication
- recurrence
- frequency
- persistence
- downstream correlation of multiple observed episodes

### [RC] Problem

`Problem` is the confirmed systemic operational violation produced downstream.

Responsibilities:
- investigation workspace preparation
- broader evidence hydration
- impact handling
- lifecycle management

## [RC] Scope Boundary

### [RC] Deferred Project Scope

The current observational model does not treat pure metric-driven cases as first-class observed events.

This is an intentional project-scope deferment, not an accidental gap.
If introduced later, pure metric-driven detection should use a separate flow and converge downstream at `Anomaly` or `Problem`.
