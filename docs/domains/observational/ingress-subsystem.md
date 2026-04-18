# Observational Ingress Subsystem

This document defines the current ingress-side architecture direction for the Observational Bounded Context.

Status markers used in this document:
- `[RC]`: closed enough to plan and implement against; remaining uncertainty is numeric, packaging-level, or other low-structural detail
- `[WIP]`: directionally stable, but still not closure-ready; at least one structural or terminological aspect remains under refinement
- `[DRAFT]`: core shape is still open enough that meaningful alternatives remain active

Document closure status:
- Ingress architecture direction: `RC`
- Candidate-formation model: `RC`
- Candidate-expansion posture: `RC`

This document is not the canonical semantic domain model.
It is the architecture-oriented companion that defines how raw telemetry becomes candidate-ready bounded observational flow before final materialization.

Boundary note:
- ingress in `v1` is not responsible for cross-signature comparability
- ingress only needs to preserve enough degraded-boundary fidelity for downstream `SignalSignature` generation

## [RC] Purpose

This document exists to:
- move away from the weak `routing-key-first` framing
- define a stronger intermediate concept between `TelemetrySignal` and `ObservedEpisode`
- introduce the idea of bounded ephemeral channels
- clarify how the system may select an observable subset from an initially opaque telemetry flow
- describe the flow as a graph rather than as a single linear pipeline

## [RC] Problem Statement

The system receives a largely opaque, high-volume, high-cardinality telemetry flow.

At the earliest ingress point:
- the system does not yet know the full relevant context
- it does not yet know the final `SignalSignature`
- it does not yet know the final `ObservedEpisode`
- it may not even know the correct operational ownership lane

This makes a pure `routing-key-first` architecture fragile or misleading.

The architecture therefore needs an intermediate step that:
- admits and normalizes telemetry
- filters out weakly classifiable telemetry that cannot participate in any governed supporting view or candidate projection
- determines whether some telemetry is worth further observation
- creates a bounded candidate for later expansion
- stores enough short-lived context to support bounded materialization later

## [RC] Working Direction

The stronger current direction is not a single linear pipeline.

It is a graph:
- the whole admitted telemetry flow enters as one body
- then it diverges into bounded supporting views and bounded candidate-oriented projection work
- then candidate promotion and minimal obvious aggregation happen through supporting-store-backed projection logic
- then `ObservableSignalCandidate` instances become available through a dedicated bounded candidate view
- only after that does episode materialization begin

The stronger current architecture direction is also not a single storage or transport fabric.

It is a dual-fabric model:
- one fabric owns raw-ingress translation into domain-acceptable `TelemetrySignal`, motion, buffering, and backpressure
- one short-lived queryable supporting store owns retained supporting telemetry
- the same short-lived supporting store may also host bounded candidate-oriented views

This direction exists because:
- a single-streaming-fabric model couples contextual retrieval too tightly to partition-local state
- single-fabric retrieval tends to increase write amplification and state-rebuild costs
- multi-channel supporting access becomes much more viable when supporting payloads are stored once and retrieved through lightweight locators

## Core Concepts

### `TelemetrySignal`

Unchanged working meaning:
- the admitted and normalized unit of observational telemetry

It remains:
- earlier than candidate formation
- transport-agnostic
- not yet sufficient to define a final observation

### `ObservableSignalCandidate`

Working definition:
- the first domain-owned claim that a bounded observation may be worth materializing

It is not:
- the final observation
- the final routing key
- the final `SignalSignature`

It is:
- a bounded observational candidate
- a domain-recognized trigger for possible materialization
- the thing that justifies asking for more context from the short-lived supporting store

### `EphemeralObservationChannel`

Working definition:
- a short-lived, identifiable, bounded holding channel that retains telemetry relevant to possible future observation

It exists to:
- avoid forcing premature full routing certainty
- keep enough recent stream context to support bounded expansion
- allow later retrieval of relevant signals while they are still available

It is not:
- a long-term evidence store
- a permanent queue of truth
- a downstream analytical database

Runtime note:
- logical channels may be realized through a combination of:
  - stream-oriented transport
  - query-oriented short-lived supporting storage
  rather than through one single product or storage model

### `SupportingTelemetrySignalView`

Working definition:
- a bounded supporting view over retained telemetry signals useful as supporting context for later candidate aggregation or materialization

Working intuition:
- these views form a tree-like supporting structure
- they hold contextual telemetry that may later be requested
- they are not themselves the final candidate stream

Content rule:
- supporting views may contain:
  - retained `TelemetrySignal`
  - or lightweight references to retained `TelemetrySignal`

Boundedness rule:
- one retained payload instance of a `TelemetrySignal` should exist canonically
- the same signal may be indexed into multiple supporting views through lightweight references or locators
- this multi-channel presence must remain explicitly bounded by policy
- the goal is to gain multiple semantic access paths without paying the full cost of payload duplication in every channel

### `SupportingSignalLocator`

Working definition:
- a bounded retrievable reference to a retained `TelemetrySignal`

Purpose:
- allow the same signal to be reachable from multiple supporting views
- avoid uncontrolled payload duplication across channel branches
- preserve multiple search paths such as trace-local, service-local, or timeframe-local views

This concept should remain capability-driven:
- if the transport and retention layer can support efficient retrievable locators, the model should prefer locator-based channel indexing
- if such capabilities are not available or reliable enough, selective payload duplication may still be required

Synchronization note:
- candidate-usable locators must not become visible downstream before the supporting payload they reference is durably available in the short-lived supporting store

### `ObservableSignalCandidateView`

Working definition:
- a bounded candidate-oriented projection inside the short-lived supporting store

Purpose:
- expose promoted candidates and minimal obvious local aggregations without introducing a second strong storage model
- keep candidate formation and candidate retrieval near the supporting telemetry they depend on
- let materialization consume bounded candidate records through selectors or candidate identity rather than through a separate candidate-stream family

Boundedness note:
- this view must not become a generic correlation workspace
- candidate formation within it must remain minimal, obvious, and bounded
- it is not a general substitute for later `CandidateExpansion`

### `CandidateExpansion`

Working definition:
- the bounded operation through which a materializer asks:
  - given this `ObservableSignalCandidate`, what additional relevant signals are still available?

This is intentionally:
- a semantic transition that may belong to the domain model
- subordinate to eventual `ObservedEpisode` materialization

This must not include in the domain model:
- channel mechanics
- retrieval protocols
- retention-store details
- expansion-budget tuning
- infrastructure lookup strategies

Those concerns remain application, subsystem, or adapter concerns.

### `ObservedEpisode`

Unchanged working meaning:
- the bounded immutable observational fact emitted downstream

`ObservedEpisode` remains:
- later than candidate formation
- later than channel staging
- later than bounded candidate expansion

## Why `ObservableSignalCandidate` Is Stronger Than An Early Routing Key

An early routing key tries to answer too much too soon.

At raw ingress time the system often does not know:
- what the full context is
- which signals belong together
- what the final topological subset is
- what the final `SignalSignature` should be

`ObservableSignalCandidate` asks a smaller and more realistic question:

- does this signal or obvious local aggregation justify further observation and later aggregation?

This makes it a stronger intermediate concept because it:
- acknowledges uncertainty
- avoids pretending to know the final cohort too early
- creates a legitimate reason to request more bounded context later

## Candidate Responsibilities

### `ObservableSignalCandidate` should carry enough information to:

- identify why this candidate exists
- expose the governed candidate basis from which later focus stabilization can happen
- support deterministic candidate aggregation
- point to one or more supporting selectors worth querying later
- support later `ObservedEpisode` materialization

### `ObservableSignalCandidate` should not:

- fully encode the final `SignalSignature`
- require full topology closure before it exists
- depend on one telemetry modality only
- become a thin alias of `TelemetrySignal`

### Candidate formation note

An `ObservableSignalCandidate` may originate from:
- one admitted `TelemetrySignal`
- or an immediately obvious local aggregation of signals that already describe the same observational fact

Good examples of such obvious local aggregation include:
- an error span and an error log that clearly refer to the same local failure
- duplicated or modality-shifted observations that already share a direct local identity without requiring broader reconstruction

This does not authorize broad or speculative clustering at candidate-formation time.
The candidate-formation step should remain conservative and should only aggregate when the local equivalence is already clear.

### `ObservableCandidatePolicy`

Working definition:
- the explicit policy layer that governs promotion and obvious local aggregation into `ObservableSignalCandidate`

Purpose:
- keep candidate formation deterministic
- prevent ad hoc promotion logic from being scattered across the subsystem
- govern when admitted telemetry becomes candidate-worthy observation

This policy should be treated with the same discipline as `IngestionPolicy`:
- explicit
- deterministic
- versionable
- artifact-backed
- testable as a first-class policy surface

It governs:
- candidate promotion
- obvious local aggregation
- candidate projection into the bounded `ObservableSignalCandidateView`

## Minimum Candidate Shape

Accepted current direction:

- `candidateId`
  - technical identifier for local aggregation, lifecycle, and retrieval
  - not equivalent to `SignalSignature`
- `candidateBasis`
  - governed basis from which later `TopologyFocus` stabilization can happen
  - in stronger cases, this basis may already coincide with the eventual `TopologyFocus`
  - in weaker but still valid cases, it remains pre-focus and requires later stabilization
- `candidateTrigger`
  - why this candidate exists
  - for example local failure, timeout, explicit anomalous transition, or obvious local aggregation
- bounded candidate `timeframe`
  - enough temporal scope to support bounded retrieval
  - not yet the full emitted `OccurrenceTimeframe`
- `supportingSelectors`
  - selectors or locator selectors for bounded supporting-store retrieval
  - not raw transport coordinates
- optional coarse `candidateSemantics`
  - only if they help bounded expansion and do not reintroduce payload-modality bias
- minimal `aggregationState`
  - enough to distinguish newly promoted candidates from obvious local aggregations or stabilized candidates

The candidate must not carry:
- final `SignalSignature`
- final topology slice
- full supporting payloads
- transport-product routing metadata
- downstream anomaly/problem semantics

## Working Distinctions

### `TelemetrySignal` vs `ObservableSignalCandidate`

- `TelemetrySignal`
  - admitted telemetry unit
- `ObservableSignalCandidate`
  - first bounded materialization-worthy candidate derived from telemetry

### `ObservableSignalCandidate` vs `TopologyFocus`

- `TopologyFocus`
  - minimal topological anchor of the final observation
- `ObservableSignalCandidate`
  - pre-materialization candidate that must carry a governed basis strong enough to support later focus stabilization

Working direction:
- `ObservableSignalCandidate` does not need to carry a fully stabilized `TopologyFocus` in every case
- the candidate must still emerge with a meaningful path toward `TopologyFocus`
- in stronger cases, the candidate basis may already coincide with the eventual `TopologyFocus`
- a candidate with no meaningful path toward `TopologyFocus` is invalid for this bounded context

### `ObservableSignalCandidate` vs `SignalSignature`

- `ObservableSignalCandidate`
  - early bounded candidate for observation and expansion
- `SignalSignature`
  - final canonical fingerprint of the fully materialized observation

## Flow Graph Direction

The system should be modeled as a dual-fabric graph of bounded motion and bounded retrieval.

### Whole admitted telemetry flow

After admission, the telemetry flow still exists as a largely opaque whole.
At this point the system still does not know the final observational subset.

### Divergence into supporting views and candidate projection

The admitted flow then diverges into:

- `SupportingTelemetrySignalViews`
  - a tree-like family of bounded supporting views over retained telemetry
- `ObservableSignalCandidateView`
  - a bounded candidate-oriented projection over the same short-lived supporting store

Candidate formation and minimal obvious aggregation happen before or within that candidate view.
Only after a candidate becomes available there should episode materialization begin.

## Supporting Channel Classification

The supporting side of the graph requires an explicit classification policy.

### `SupportingChannelClassificationPolicy`

Working definition:
- the deterministic policy that decides how admitted telemetry is indexed into supporting views

Working direction:
- the policy should define which supporting channel families are allowed
- the policy should define when a signal is indexed into one or more of those families
- this indexing should preferably happen through `SupportingSignalLocator` rather than repeated full payload duplication

Important note:
- the choice of channel families is not yet canonical domain truth
- it is a governed policy surface and may evolve with implementation evidence

Possible examples of supporting channel families include:
- strong trace-local anchors such as `traceId`
- service-level anchors such as `service.name`
- timeframe-oriented channels
- other bounded observational anchors when stronger matchers are unavailable

These examples are not yet frozen as the final hierarchy.

### Unresolved Indexing

The model still needs an explicit decision for signals that do not match any supporting-view family cleanly.

Accepted current direction:
- signals that do not match any strong supporting-view family and cannot participate in a governed candidate projection should normally be filtered out before supporting-store retention
- no generic unresolved supporting view should exist by default
- only telemetry that can participate in a governed retrieval path should be retained and receive supporting-view indexing or candidate-view projection

Implication:
- weakly classifiable telemetry is treated as noise unless governed policy can place it into a useful supporting or candidate retrieval path
- retention without useful retrieval should not be the default for `v1`

Future-looking note:
- later releases may still sample or analyze discarded unresolved telemetry statistically to understand why it remains unresolved
- that investigation does not belong to the `v1` supporting-view model

## Architecture Direction

Current strongest working direction:

### Stage 1: Admission And Graph Divergence

Responsibilities:
- translate raw ingress into domain-acceptable `TelemetrySignal`
- filter out weakly classifiable telemetry that cannot participate in any governed retrieval path
- evaluate domain rules for observation-worthiness
- persist canonical retained supporting telemetry into the short-lived supporting store
- assign admitted telemetry into bounded supporting views
- derive locator/selectors and candidate-oriented projections from the internal flow

Accepted direction:
- direct dual-write from the ingress edge into both stream flow and supporting store should be avoided
- the preferred synchronization model is `stream-first`
- the raw ingress flow should enter the flow fabric first
- the flow fabric must translate raw ingress into domain-acceptable `TelemetrySignal` before downstream candidate or supporting-store logic can rely on it
- the flow fabric should discard weakly classifiable telemetry early when it cannot enter any governed supporting view or candidate-oriented projection
- supporting payload persistence and downstream locator publication should happen from that internal flow, not as two unrelated edge writes

### Stage 2: Candidate Promotion And Aggregation

Responsibilities:
- apply `ObservableCandidatePolicy`
- promote new `ObservableSignalCandidate`
- aggregate obvious local candidate-related telemetry
- expose candidates through the bounded `ObservableSignalCandidateView`

Accepted direction:
- candidate formation should consume candidates that already emerge from the bounded `ObservableSignalCandidateView`
- minimal obvious local aggregation should happen inside the supporting-store-backed candidate projection, not through ad hoc candidate-side lookup
- candidate formation must not expand into general candidate expansion or early full materialization

### Candidate Emergence Rules In `ObservableSignalCandidateView`

An `ObservableSignalCandidate` should emerge from the bounded candidate view only when governed policy can derive a sufficient `candidateBasis`.

That sufficient basis may come from:
- one strong admitted `TelemetrySignal`
- or one minimal obvious local aggregation already formed inside the candidate view

Emergence rules:
- candidate emergence always requires a governed `candidateTrigger`
- candidate emergence may rely only on candidate-view-local bounded evidence
- candidate emergence must remain bounded in:
  - temporal scope
  - evidence count
  - selector count
  - policy passes
- candidate emergence must be deterministic for a given policy version and view-local evidence set

Possible outcomes:
- emit one `ObservableSignalCandidate`
- retain state without candidate emission

Non-goals:
- no broad supporting retrieval
- no topology reconstruction
- no early candidate expansion
- no candidate emission when no sufficient `candidateBasis` can be formed

### Stage 3: Candidate-Driven Expansion

Responsibilities:
- materializer receives or selects `ObservableSignalCandidate` from the bounded candidate view
- materializer may optionally query supporting views for additional relevant signals
- retrieval is bounded by:
  - time
  - selector scope
  - candidate semantics
  - expansion budgets

Accepted direction:
- candidate expansion may query the short-lived supporting store through selectors or locators
- supporting retrieval is query-oriented and bounded, not a replay of the entire ingress stream
- the dominant synchronization failure mode is read-before-write race between locator flow and supporting-payload availability
- the same supporting store may host both retained supporting telemetry and the candidate-oriented view, provided the candidate side remains minimal and bounded
- the subsystem must therefore tolerate delayed supporting availability without treating it as permission for unbounded waiting

### Candidate-Expansion Budget Families

Candidate expansion must remain governed by explicit bounded budgets.

Minimum required budget families:
- `time budget`
  - maximum time an expansion attempt may consume
- `view budget`
  - maximum number of supporting views an expansion may query
- `selector budget`
  - maximum number of selectors an expansion may apply for one candidate
- `result budget`
  - maximum number of supporting hits the expansion may retain or consider
- `retry budget`
  - maximum bounded retry behavior under delayed supporting availability
- `materialization deadline`
  - final deadline after which the candidate must close degraded or stop expanding

Contract rule:
- if useful supporting context does not emerge within these budgets, expansion must stop
- boundedness wins over contextual completeness

### Stage 4: Episode Materialization

Responsibilities:
- freeze `TopologyFocus`
- assemble `ObservedTopologySlice`
- generate `SignalSignature`
- emit immutable `ObservedEpisode`

## Boundedness Rules

The direction only remains valid if channel access and expansion stay strictly bounded.

This means:
- no unrestricted replay of the whole ingress flow
- no global scan across all channels
- no indefinite retention
- no infinite waiting for perfect context

Any candidate-driven expansion must be constrained by:
- bounded channel retention
- bounded lookup scope
- bounded expansion depth or count
- bounded materialization time
- bounded channel fan-out

Synchronization consequence:
- boundedness applies also to consistency recovery
- retry or delayed supporting retrieval is allowed only within bounded temporal and attempt limits

Implementation note:
- if the transport and retention layer can support it safely, candidate-side logic should prefer retrieving supporting telemetry through `SupportingSignalLocator` entries instead of duplicating full `TelemetrySignal` payloads across channel branches
- selective payload duplication may still be justified when locator capabilities are missing or too weak

## Required Transport Capabilities

This model should not be vendor-driven, but it should be capability-driven.

The domain and subsystem model should not depend on:
- Kafka-specific concepts
- Redis-specific concepts
- broker offsets
- concrete partition IDs
- consumer-group mechanics as domain terms

However, the model may rely on transport and retention capabilities that are necessary to make the subsystem implementable in reality.

### Mandatory Capabilities

The supporting transport and retention layer must be able to provide:

- deterministic append or routing into identifiable bounded channels
- bounded retention for short-lived channel content
- ordered consumption or ordered retrieval within a channel
- replay or delayed retrieval within the retention horizon
- backpressure absorption strong enough to avoid forcing custom unbounded buffering into the application core

### Mandatory Supporting-Store Capabilities

The short-lived supporting store must be able to provide:

- bounded retention with automatic expiry
- point lookup or bounded selector lookup over retained `TelemetrySignal`
- concurrent locator-driven retrieval without requiring payload duplication across all supporting branches
- operational write/read behavior strong enough to support bounded candidate expansion

The supporting store is treated as:
- short-lived
- operational
- query-oriented

It is not treated as:
- a long-term evidence lake
- a permanent source of domain truth
- an analytical platform

### Useful Capabilities

These capabilities are not necessarily mandatory, but they would strengthen the model significantly:

- retrievable channel-local references or locators
- efficient keyed lookup inside retained bounded channel content
- cheap re-read of retained subsets still within retention

### Optional Optimizations

These should be treated as optimizations, not model-defining assumptions:

- pointer-like locators instead of payload duplication
- secondary indexes over retained telemetry
- compaction or dedup helpers in the supporting transport layer

## Capability-Driven Modeling Rule

The guiding rule should be:

- the domain may depend on required transport capabilities
- the domain must not depend on transport product concepts

This means:
- if a concept only makes sense because Kafka or Redis names exist, it does not belong in the domain
- if a concept expresses a capability the subsystem truly needs regardless of product choice, it may legitimately shape the model

## Policy Surfaces

### `IngestionPolicy`

Unchanged role:
- decides whether a `TelemetrySignal` is admitted into the observational flow

### `ObservableCandidatePolicy`

New role:
- decides whether admitted telemetry:
  - promotes a new `ObservableSignalCandidate`
  - aggregates into an obvious existing local candidate
  - is retained for later candidate evaluation
  - is rejected from the candidate layer

This policy acts after admission and before a candidate becomes visible through the bounded `ObservableSignalCandidateView`.

## Candidate Policy Verdict Model

Current strongest candidate verdicts:

- `PROMOTE_NEW_CANDIDATE`
- `AGGREGATE_TO_EXISTING_CANDIDATE`
- `RETAIN_FOR_LATER_EVALUATION`
- `REJECT_FROM_CANDIDATE_LAYER`

### `PROMOTE_NEW_CANDIDATE`

Use when:
- an admitted signal or obvious local aggregation is strong enough to justify starting a new observational candidate

### `AGGREGATE_TO_EXISTING_CANDIDATE`

Use when:
- a signal clearly belongs to an already known local candidate without requiring broader speculative clustering

### `RETAIN_FOR_LATER_EVALUATION`

Use when:
- the signal is admitted and potentially useful
- but there is not yet enough local certainty to promote or aggregate it safely

### `REJECT_FROM_CANDIDATE_LAYER`

Use when:
- the signal may have been admitted into the observational flow
- but it does not justify candidate promotion, aggregation, or bounded retention at the candidate layer

## Candidate Policy Rule Families

### Promotion Rules

These rules determine when:
- one admitted `TelemetrySignal`
- or an obvious local aggregation

should become a new `ObservableSignalCandidate`.

### Aggregation Rules

These rules determine when:
- a later signal should merge into an existing obvious local candidate

without creating a new candidate.

### Channeling Rules

These rules determine how admitted telemetry is directed into:
- supporting views
- candidate-oriented projection updates

For the supporting branch specifically, these rules should be governed by `SupportingChannelClassificationPolicy`.

For the candidate side specifically, these rules should remain subordinate to `ObservableCandidatePolicy`, not to generic transport routing.

### Supporting Channel Indexing Rule

Current strongest direction:
- one `TelemetrySignal` may be indexed into multiple supporting views
- this should preferably happen through lightweight locator entries
- the maximum indexing breadth must remain explicitly bounded by policy

### Retention Rules

These rules determine when:
- a signal should remain available in ephemeral channels for possible later evaluation

even though it has not yet promoted or aggregated safely.

In the current direction:
- retained supporting telemetry belongs to supporting views
- candidate-oriented state belongs to the bounded `ObservableSignalCandidateView`
- no separate candidate channel family is required as a first-class concept
- candidates should emerge from that view already minimally aggregated when governed policy allows it

## Governance Direction

`ObservableCandidatePolicy` should likely evolve through:
- explicit rule catalogs
- versioned artifacts
- deterministic test suites

It should not rely on:
- hidden heuristics
- broad speculative clustering
- modality-specific shortcuts that bypass domain semantics

## Working Diagram

```mermaid
flowchart TD

Raw["Admitted Telemetry Flow"]
Signals["TelemetrySignal"]

SupportRoot["SupportingTelemetrySignalViews"]
SupportA["Supporting channel A"]
SupportB["Supporting channel B"]

CandidateView["ObservableSignalCandidateView"]
Candidate["ObservableSignalCandidate"]
Expansion["CandidateExpansion"]
Episode["ObservedEpisode"]

Raw --> Signals
Signals --> SupportRoot

SupportRoot --> SupportA
SupportRoot --> SupportB

SupportRoot --> CandidateView
CandidateView --> Candidate
Candidate --> Expansion
SupportA -. optional .-> Expansion
SupportB -. optional .-> Expansion
Expansion --> Episode
```

## Structured Diagram

```mermaid
flowchart LR

Ingress["Raw / admitted telemetry flow"]
Signals["TelemetrySignal"]

subgraph FlowFabric["Flow fabric"]
  RawIngress["raw ingress stream"]
  Translation["raw-ingress translation to TelemetrySignal"]
  Filtering["early weak-signal filtering\n(governed retrieval-path check)"]
  Motion["admission / motion / backpressure"]
end

subgraph SupportingStore["Short-lived queryable supporting store"]
  SupportPayload["canonical retained supporting payload"]
  SupportIndex["supporting selectors / locator indexes"]
  CandidateView["ObservableSignalCandidateView\n(minimal obvious aggregation)"]
  SupportA["supporting view A"]
  SupportB["supporting view B"]
  SupportC["supporting view C"]
end

subgraph CandidateSurface["Candidate surface"]
  Candidate["ObservableSignalCandidate"]
end

subgraph Materialization["Bounded materialization"]
  Expansion["CandidateExpansion\n(candidate required,\nsupporting views optional)"]
  Focus["TopologyFocus stabilization"]
  Slice["ObservedTopologySlice assembly"]
  Signature["SignalSignature generation"]
  Episode["ObservedEpisode"]
end

Ingress --> Signals
Signals --> RawIngress
RawIngress --> Translation
Translation --> Filtering
Filtering --> Motion

Motion --> SupportPayload
SupportPayload --> SupportIndex
SupportIndex --> SupportA
SupportIndex --> SupportB
SupportIndex --> SupportC
SupportIndex --> CandidateView

CandidateView --> Candidate

Candidate --> Expansion
Expansion -. optional selector / locator retrieval .-> SupportA
Expansion -. optional selector / locator retrieval .-> SupportB
Expansion -. optional selector / locator retrieval .-> SupportC

Expansion --> Focus
Focus --> Slice
Slice --> Signature
Signature --> Episode
```

## Open Questions

1. What are the exact rule families for directing telemetry into supporting views versus candidate-oriented projection updates?
2. Does the candidate point to views directly, or only to selectors from which views can be resolved?
3. What are the exact bounded aggregation rules by which candidates emerge from the supporting-store-backed candidate view?
4. Should channels be a domain concept, an application concept, or an infrastructure concept?
5. What is the exact relation between `ObservableSignalCandidate` and `TopologyFocus`?
6. Can multiple candidates collapse into one stronger candidate before materialization?
7. What budgets should govern candidate expansion?

## Next Design Step

The next step is not to define `SignalSignature`.

The next step is to define:
- the role and ownership of `EphemeralObservationChannel`
- the exact bounded semantics of `ObservableSignalCandidateView`
- the unresolved indexing rule for weakly classifiable supporting telemetry
- the bounded rules of `CandidateExpansion`
