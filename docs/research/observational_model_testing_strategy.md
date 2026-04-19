# Observational Model Testing Strategy

## Baseline understanding and what is already strongly testable

The current working baseline (from the canonical Observational Domain reference you provided) is sufficiently stabilised to design a credible, bounded testing strategy around **facts emitted at the Observational Bounded Context boundary**, rather than around any single internal algorithm. The model already provides several “hard edges” that are straightforward to test as canonical behaviour:

**What is already testable with high confidence (now, without waiting for the signature-generation contract to fully close):**

**ObservedEpisode structural validity and boundedness**
- `ObservedEpisode` as the emitted fact is structurally well-defined: identity, timeframe, topology slice, signature, and `signatureGenerationVersion` are present as first-class fields (shape-level invariants can be enforced via schema validation and domain validation).
- `ObservedTopologySlice` explicitly must remain **structurally bounded** (even though the exact bound values and truncation strategy are configuration-driven rather than part of the canonical domain model). This is testable as: “output never exceeds configured bounds; truncation does not violate referential integrity.”

**Referential integrity inside the slice**
- `TopologyFocus` must refer to a resource or relation present in the slice (focus-centred observation is a stabilised anchor even if neighbourhood-hashing is the final fingerprint).
- `ObservedRelation` endpoints must exist as resources.
- Resource adjacency references (e.g. `adjacentRelationIds`) must resolve to relations in-slice.
- Metric/span/log references are explicitly *pointers*, and their internal payload opacity can be enforced as a domain rule: no downstream-hydration data inside the episode.

**Signature shape-level constraints**
- `SignalSignature` is closed enough at the *shape* and *exclusion* level to test strongly: it must not include runtime-instantiated identifiers or telemetry IDs (e.g., trace/span IDs, resource/relation IDs, observedAt timestamps, and similar). These “must stay out” constraints are deterministically testable from emitted episodes.

**Degraded observation tolerance (as a principle, even if the exact fallback mechanics are still open)**
- The domain says degraded / incomplete topology **does not automatically invalidate** an observed fact; deterministic placeholders may be used rather than failing materialisation. This establishes a testable “must not crash / must emit in degraded mode” expectation, while leaving room for the specific placeholder taxonomy to evolve.

**Boundary intent**
- The bounded context is explicitly not responsible for diagnosis, blast radius, or full evidence hydration. That non-goal is testable indirectly by checking the emission does not contain payload dumps or diagnostic conclusions (schema + content constraints).

These are the parts you can treat as **canonical domain behaviour tests** (stable invariants, not implementation details).

## Failure-prone zones and where tests must carry more weight

The next failure mode is exactly what you highlighted: shipping a coherent-looking system that is *not provably correct* in invariants, materialisation behaviour, normalisation stability, and version boundaries. The most failure-prone areas (highest risk-to-effort ratio) are:

**Materialisation-window behaviour under imperfect telemetry**
- The combination of “supporting signals”, partial data, time ordering, and closure is notoriously bug-prone because correctness is temporal and stateful.
- Typical failure modes: late-arriving signals incorrectly mutating a closed episode; unbounded retention; non-deterministic selection of supporting evidence under concurrency; instability at window boundaries.

**Topology reduction and normalisation stability**
- If graph reduction is rule-driven and versioned (which your model implies), two failure patterns are common:
  - *Over-reduction*: collapsing away semantically meaningful nodes/edges, destroying logical identity.
  - *Under-reduction*: leaving infrastructure intermediaries that cause signature churn across deployments.

**WL neighbourhood hashing as a “fingerprint primitive”**
- WL-style hashing / colour refinement is **not a complete isomorphism test**; equal hashes do not guarantee isomorphism, especially on regular/structured graphs. This is widely documented: colour refinement distinguishes many graphs but fails on some non-isomorphic pairs. citeturn7search1turn7search2turn7search10
- If the system assumes “hash equality implies equivalence”, you risk hard-to-debug false merges downstream. If it assumes “hash inequality implies non-equivalence”, you risk false splits (less severe, but noisy).

**Canonical mapping governance**
- `interaction.type` and `deviation.type` being “governed canonical vocabularies” means mapping tables become part of the domain contract.
- Failure mode: accidental remapping changes logical equivalence without a `signatureGenerationVersion` bump.

**Conditioned log-derived signals**
- Parser brittleness is a real trap: golden-file tests on raw logs tend to rot quickly.
- The stable seam is the conditioned *representation*; the unstable seam is the raw parsing/template extraction.

**Version boundaries**
- `signatureGenerationVersion` must act as a hard correctness boundary. Any “silent behaviour change” without versioning guarantees non-reproducible correlation and breaks replay-based verification.

Opinion: the most fragile path in V1 is not the WL-hash math itself; it is **the coupling between reduction rules + canonical mappings + degraded-observation fallback**, because slight changes there look “reasonable” in code review but change equivalence classes in production.

## Multi-layer testing strategy across the full model

A smallest-defensible strategy is multi-layered, but not heavy. The key is to make each layer’s **test oracle** explicit and to separate:

- **Canonical domain behaviour** (stable invariants of emitted facts)
- **Generation-contract behaviour** (how you build the fact: reduction, mapping, hashing, placeholders)
- **Integration assumptions** (serialisation, schema evolution, downstream parsing, ingress replay seams)

A practical layered architecture:

### Domain and invariant tests
Scope: pure-ish value rules and structural constraints.

What to test as pure domain logic:
- `OccurrenceTimeframe` invariants (ordering constraints; handling of `endedAt?` vs `detectedAt`).
- `ObservedTopologySlice` invariants:
  - bounded counts (given config)
  - referential integrity (focus exists; relation endpoints exist; adjacency IDs resolve)
  - stable ordering/canonicalisation rules (e.g., deterministic ordering of resources/relations for hashing inputs)
- Reference objects (`MetricReference`, `SpanReference`, `LogReference`): “pointer-only” constraints + required fields.
- `SignalSignature` “must not include” constraints (forbidden fields never appear).
- Canonical vocabulary validity: `interaction.type` and `deviation.type` must be from a governed set or an explicit fallback token (e.g. `UNKNOWN`).

Test style:
- Example-based + **property-based / generative** for invariants. Property-based testing is explicitly designed to validate invariants over many generated cases rather than a few examples. citeturn6search0turn6search12

### Generation-contract tests
Scope: deterministic transformation contracts that are still “implementation oriented” but must be stable *per version*.

Includes:
- Graph reduction rules (rule catalogue)
- Canonical mapping tables (raw → canonical)
- Hashing configuration (WL iterations, included labels, digest settings)
- Placeholder/fallback strategy (degraded observation)

Test style:
- Golden fixtures + metamorphic relations.
- Keep fixtures small and semantic: avoid raw telemetry payload dumps.

Why metamorphic:
- This model has many “oracle problems”: for a complex topology slice, you often cannot hand-author the one correct output easily. Metamorphic testing addresses oracle problems by asserting relations across multiple runs/inputs (e.g., “adding ignorable infra nodes should not change the reduced topology fingerprint”). citeturn3search4turn6search6

### Stateful materialisation tests
Scope: `TelemetryStreamConsumer` + `IngestionPolicy` + materialisation-window closure.

These require integration-style testing (in-memory is fine):
- Virtual clock (control window time)
- Deterministic scheduler (control ordering)
- In-memory retention store (no broker needed)

Test style:
- Scenario tests with small crafted streams
- Replay tests with curated datasets

### Boundary contract tests with downstream consumers
Scope: the *emitted* `ObservedEpisode` must be consumable and evolvable.

If you use schema’d serialisation (Avro/Protobuf/JSON schema), you need:
- Schema compatibility tests and “reader/writer” checks.
- Avro’s spec documents schema resolution and the importance of canonical form for reliable evolution (useful as a reference point even if you pick another format). citeturn3search0turn3search2

Consumer-driven contract testing patterns are a good conceptual fit even if your transport is async events: contracts should assert only what consumers rely on, and avoid strictness that creates brittle suites. citeturn4search3turn4search5

### Observability-stack end-to-end tests
Scope: deployed pipelines, real instrumentation, real backends.

Recommendation for V1: do **one** thin E2E “smoke” path (optional), but do not make V1 depend on full production fidelity. This layer has the lowest ROI early and easily turns into “deploy the world” brittleness.

## Materialisation correctness, degraded observation, and boundedness

This section targets your questions about proving materialisation correctness, degraded observation behaviour, and boundedness of flow.

### Materialisation correctness under normal observation

**Goal:** show that the emitted `ObservedEpisode` is a correct, stable materialisation of the admitted telemetry *within the materialisation window*.

High-value invariants to assert (test oracles):
- **Closure immutability:** once the window closes and an episode is emitted, later signals cannot mutate that episode.
- **Deterministic selection:** given the same ordered input sequence and same config, the emitted episode is identical (byte-identical or canonical-form identical).
- **Stability under commutation (bounded):** if two supporting signals are commutable (i.e., do not change focus selection and are independent), reordering them should not change the final signature/topology slice. This is a metamorphic relation, not a single expected output.

How to test without full infra:
- Implement a **replay harness** around `TelemetryStreamConsumer` using:
  - a deterministic virtual clock
  - a deterministic event scheduler
  - a “materialisation window controller” with explicit close conditions

Test datasets:
- Small “micro-traces”: 10–50 signals each, curated to hit edge cases.

### Materialisation correctness under degraded observation

Degraded observation is explicitly allowed by the model, so tests should prove *bounded degradation* rather than “always perfect reconstruction”.

Oracles that remain stable even while fallback details evolve:
- **Emit-or-drop decision is deterministic:** the same degraded input yields the same decision.
- **Topology integrity remains valid:** even if placeholders appear, referential integrity rules still hold.
- **Signature remains well-formed:** missing depth yields missing `wl_hash_2` rather than invalid signature forms; placeholder-aware hashing is deterministic.
- **No unbounded expansion:** degraded inputs must not trigger infinite neighbourhood exploration or uncontrolled fan-in.

Metamorphic relations that validate degraded behaviour:
- “Removing a non-essential supporting signal must not increase the topology slice size.”
- “Replacing an unresolved resource with a placeholder yields the same placeholder identity each time” (determinism of fallback tokens).

### Boundedness of the observational flow

Boundedness is both a domain constraint (first-slice character) and a systems constraint (avoid unbounded retention). This deserves explicit “budget tests”.

Oracles:
- **Memory/time budgets are honoured:** peak retained signals ≤ configured max; window duration honoured; truncation is applied.
- **Episode size budgets are honoured:** resources/relations/references ≤ configured limits.
- **Truncation preserves invariants:** focus remains present; relation endpoints remain present; references remain attached to existing resources.

Test method:
- Deterministic load tests at unit/integration level (not full performance benchmarking).
- Property-based generation of “too large” slices to verify truncation invariants.

Opinion: treat boundedness tests as *correctness tests*, not performance tests. The system can be “fast” and still violate boundedness in rare edge cases.

## Graph reduction and WL topology hashing tests

This section addresses graph reduction without overfitting and WL hash behaviour/collision risk.

### Testing graph reduction without overfitting to infrastructure

**Core idea:** encode reduction expectations as *semantic reduction rules* and test them via metamorphic relations.

Why:
- If tests assert an exact infrastructure shape, they will fail whenever deployments change proxies/sidecars/load balancers—even when the logical observation is the same.
- Reduction is exactly where metamorphic testing shines: you can assert invariance under transformations that “should not matter.” citeturn3search4turn6search6

Recommended reduction test catalogue:
- A versioned “reduction rule catalogue” (data file) with rule IDs; tests load the catalogue and validate both:
  - rule determinism
  - rule effects on canonical graphs

Metamorphic relations to encode as tests:
- **Insertion invariance:** adding an ignorable infra intermediary (node+edges) does not change the reduced graph.
- **Alias invariance:** substituting runtime identifiers (pod/container IDs) does not change reduced graph labels.
- **Aggregation invariance:** splitting one infra node into two equivalent nodes (both ignorable) does not change reduced output.
- **Non-ignorable sensitivity:** adding a semantically meaningful node (application boundary) *does* change reduced output (guards against over-reduction).

These relations give strong coverage without asserting one exact topology.

### Testing WL neighbourhood hashing (`wl_hash_*`) and sparse neighbourhoods

NetworkX’s WL hash documentation concisely describes the WL neighbourhood aggregation concept and iteration behaviour (hashes computed by iteratively aggregating neighbour labels, producing graph/subgraph hashes). citeturn0search0turn0search4

However, WL/colour refinement has known limits:
- It is isomorphism-invariant and has one-sided error in the classic usage: different colour histograms certify non-isomorphism; equal results do not guarantee isomorphism. citeturn7search1turn7search10turn7search7
- It fails to distinguish some simple non-isomorphic regular graph pairs. citeturn7search2turn7search41

So the correct test posture is:

**What you can (and should) assert strongly**
- **Permutation invariance:** renaming internal node IDs must not change `wl_hash_*`.
- **Label sensitivity:** changing canonical node/edge labels changes hash (guards against accidentally hashing only structure when labels matter).
- **Sparse neighbourhood determinism:** when neighbourhood depth is insufficient, the hash computation yields deterministic placeholder-aware outputs (and `wl_hash_2` absence is handled consistently).

**What you should not assert as a hard invariant**
- “Equal WL hashes imply graphs are isomorphic / logically equivalent.” That is not generally safe. citeturn7search1turn7search2turn7search7

Collision-risk testing strategy (bounded, implementable):
- **Monte Carlo collision smoke tests:** generate many random small labelled graphs representative of your domain’s post-reduction graphs; compute `wl_hash_0/1/2`; assert collision rates are below an agreed threshold for that sample size.
- **Adversarial “known hard families” smoke tests:** include at least one pair family where 1-WL is known to fail (e.g., regular graphs with same size/degree) to verify you do not mistakenly treat WL equality as equivalence in downstream logic. citeturn7search2turn7search41
- **Budgeted digest tests:** if you use a truncated digest, explicitly test how digest length affects observed collisions on your representative dataset.

Opinion: in V1, treat WL hashes as **high-signal grouping keys** for downstream correlation, not as cryptographic identifiers. Test for stability and invariance, and assume occasional false merges are possible and must be recoverable downstream.

## Canonical mapping and conditioned log-derived signals

### Canonical mapping for `interaction.type` and `deviation.type`

These fields are governed vocabularies; therefore, **mapping fixtures are part of the product**.

Testing approach:
- Maintain mapping tables as data (e.g., YAML/JSON) with version tags.
- Tests must assert:
  - Every emitted `interaction.type` / `deviation.type` is either in the governed set or is an explicit fallback token.
  - Unrecognised raw tokens map deterministically to fallback (no exceptions, no implicit new vocabulary).
  - Mapping changes require a `signatureGenerationVersion` bump (enforced by CI checks comparing mapping-table diffs to version changes).

Avoiding brittleness:
- Do not test against raw protocol/framework strings end-to-end.
- Instead, test the mapping function at the seam where raw telemetry fields have already been isolated into a minimal “normalisation input” structure.

### Conditioned log-derived signals without parser brittleness

To avoid turning the suite into “log parser snapshot tests”, split concerns:

**Contract to stabilise**
- Conditioned log-derived signal *representation*: fields like template ID, stable parameters, severity bucket, and any derived “event kind” you want to map.
- This representation is stable enough to be tested as domain input, independent of raw log variability.

**What to test**
- A small number of golden raw-log → conditioned-signal tests (parser-level) to prevent total regressions.
- The bulk of testing should use **conditioned fixtures**, not raw logs.

**Why this aligns with defect economics**
- Parser brittleness yields noisy failures; stable representation fixtures yield actionable failures tied to domain behaviour.

To keep fixtures maintainable:
- Use a snapshot-like approach only for small, human-reviewable conditioned representations.
- Snapshot testing guidance emphasises determinism and keeping snapshots small/focused; otherwise teams “update snapshots” without understanding changes. citeturn5search0turn5search12

## Versioning, fixtures evolution, V1 scenarios, rollout, and open questions

This section consolidates the practical outputs you requested: ROI ranking, mandatory scenarios, phased rollout, artefacts, oracles, what to do before freeze vs defer, and what should stay out of V1.

### Ranked test layers by ROI

From strongest to weakest ROI for V1 confidence:

1. **Domain invariant + property-based tests** for slice integrity, signature shape/exclusions, boundedness invariants (cheap, high defect catch). citeturn6search0turn6search12  
2. **Stateful materialisation integration tests** with deterministic clock/scheduler (catches the hardest bugs early).  
3. **Generation-contract tests** for reduction + canonical mapping + placeholder strategy (prevents silent equivalence drift).  
4. **Replay tests** on curated datasets (validates end-to-end behaviour without full infra).  
5. **Boundary schema/contract tests** with downstream consumers (prevents integration breakage; promotes safe evolution). citeturn3search0turn4search3turn4search5  
6. **Collision and adversarial WL tests** (important, but should be bounded and treated as risk monitoring rather than “proof”). citeturn7search1turn7search2turn7search7  
7. **Full observability-stack E2E** (lowest ROI in V1; most expensive/brittle).

### Concrete mandatory V1 scenarios

These scenarios are chosen to jointly prove: invariants, materialisation, degraded behaviour, normalisation stability, version boundaries, boundedness.

Each scenario should have at least two variants: **normal** and **degraded**.

**Episode emission and stability**
- Repeated occurrences of the “same logical failure” across runtime-instantiated differences (pods/instances) produce the same signature and logically equivalent slice.
- Late signal arrives after window closure → must create a new episode or be ignored, but must not mutate the already emitted one.

**Admission vs supporting retention**
- A signal that is not promoted can still be retained as supporting context; a truly rejected signal is neither promoted nor retained (prove the distinction via materialisation outcomes).

**Bounded slice under fan-in**
- Input burst produces more candidate neighbours than allowed → truncation occurs; invariants remain intact (focus still present; relations valid; references valid).

**Degraded topology**
- Missing relation endpoint / missing resource attributes → deterministic placeholders used; episode still emitted when significant; signature remains well-formed.

**Graph reduction invariance**
- Insert infra intermediaries (proxy/sidecar/lb) between the same logical nodes → reduced topology is stable; signature does not churn.

**WL hash sparse neighbourhood**
- Only focus node available → `wl_hash_1` computed in placeholder-aware manner; `wl_hash_2` absent; deterministic across repeats.

**Canonical mapping fallbacks**
- Unknown raw interaction/deviation values map to fallback token; no crash; versioned behaviour documented.

**Version boundary scenario**
- The same replay dataset processed with `signatureGenerationVersion = v1` vs `v2` yields:
  - valid episodes in both
  - explicitly different signatures where intended
  - unchanged non-signature fields unless explicitly versioned (guards against accidental episode-shape versioning)

### Phased testing rollout for V1

**Minimum required before implementation freeze**
- Domain invariant suite (including boundedness + referential integrity + signature exclusion rules).
- Deterministic materialisation-window integration tests (closure immutability, late-arrival handling).
- Canonical mapping fixtures + enforcement that mapping changes require `signatureGenerationVersion` bump.
- Reduction-rule catalogue + metamorphic invariance tests (insertion invariance, non-ignorable sensitivity).
- Schema/shape test for emitted `ObservedEpisode` (serialisation round-trip in your chosen format; consumer parse test). If you use schema evolution mechanisms, add compatibility checks (Avro schema resolution concepts are a good reference baseline). citeturn3search0turn3search2

**Strongly recommended soon after**
- Replay harness + 5–10 curated replay datasets (each dataset small).
- WL collision smoke tests on representative generated graphs; plus one “known hard family” regression test to ensure you do not mistake WL-equality for equivalence. citeturn7search2turn7search7
- Conditioned log-derived signal contract tests (representation-level), with only a minimal parser-level golden set.

**Optional later hardening**
- Wider fuzzing of telemetry irregularities (missing fields, malformed locators, clock skew, partial resource graphs).
- Performance profiling under load (separate from boundedness correctness).
- Full E2E in a staging observability stack.

### Concrete implementation artefacts useful for testing

To keep this bounded and evolvable, treat these as first-class repo assets:

**Canonical artefacts**
- `observed_episode.schema.*` (JSON Schema / Avro / Protobuf)
- `canonical_vocabularies.yml` (allowed interaction/deviation tokens, plus fallback rules)
- `canonical_mappings_v{N}.yml` (raw → canonical mapping tables, explicitly versioned)
- `reduction_rules_v{N}.yml` (rule catalogue with IDs, descriptions, and match criteria)

**Fixtures**
- “Canonical graph fixtures” expressed in a small internal DSL:
  - nodes: `{logical_type, canonical_labels}`
  - edges: `{relation_type, canonical_labels}`
  - plus variants that insert/remove ignorable infra nodes
- “Conditioned signal fixtures” (already normalised), not raw logs.
- “Materialisation stream fixtures”: ordered sequences of `TelemetrySignal` events with timestamps.

**Replay datasets**
- Curated replay packs (small, reviewable) stored as:
  - `inputs.jsonl` (signals)
  - `expected_v1.json` (expected episode under v1, or expected properties if full snapshot is too strict)
  - `expected_v2.json` (when introduced)

### Test oracles for the highest-value test classes

Below are the key test classes and the exact property each asserts.

**Domain invariant oracle**
- **Assert:** every emitted or constructed `ObservedEpisode` is valid per structural and referential invariants; size limits respected; forbidden fields never appear.
- **Why sufficient:** prevents whole classes of downstream breakages and guarantees boundedness and internal consistency regardless of algorithm details.

**Materialisation-window oracle**
- **Assert:** closure immutability + deterministic output under deterministic scheduling; late arrivals do not mutate emitted episodes.
- **Why sufficient:** proves the core stateful correctness boundary that replay/correlation depends on.

**Reduction metamorphic oracle**
- **Assert:** applying “ignorable infra transformations” to an input topology does not change the reduced topology representation and does not change `wl_hash_*` inputs.
- **Why sufficient:** validates you are fingerprinting logical topology rather than deployment artefacts, without hardcoding one infra layout. citeturn3search4turn6search6

**Canonical mapping oracle**
- **Assert:** mapping is total (always returns a governed token or fallback), deterministic, and version-guarded.
- **Why sufficient:** prevents silent equivalence drift.

**WL hashing oracle**
- **Assert:** permutation invariance; determinism; sparse neighbourhood behaviour; collision smoke thresholds on representative sets (non-zero risk acknowledged).
- **Why sufficient:** ensures stability and prevents catastrophic hashing mistakes, while recognising WL is not a perfect isomorphism test. citeturn7search1turn7search2turn7search7

**Schema / consumer contract oracle**
- **Assert:** downstream consumers can parse/validate emitted episodes; schema evolution stays compatible per your chosen policy.
- **Why sufficient:** prevents integration regressions without requiring full E2E deployments. citeturn4search3turn4search5turn3search0

### What should explicitly not be part of V1 testing, even if attractive

To keep V1 implementable and avoid blocking:

- Full production-fidelity E2E across broker boundaries, async fan-out, and “real” observability backends (explicitly outside V1 closure).
- Exhaustive collision-proofing (impossible to prove in general; treat as monitoring + bounded tests).
- Large-scale log parsing/template stability suites (high churn, low signal).
- Golden-master snapshots of entire `ObservedEpisode` payloads based on raw telemetry dumps (too brittle; encourages “update snapshot” behaviour). citeturn5search0turn5search12

### What remains open after this research

Some testing decisions depend on final signature-generation contract details, but a large portion can be stabilised now.

**Depends on final generation-contract decisions**
- Exact placeholder taxonomy and how it contributes to `wl_hash_*`.
- Exact reduction-rule language and the normalisation input model.
- Exact definition of which conditioned log-derived features are allowed into signature dimensions.

**Can be designed now**
- Invariant suite structure and property generators.
- Materialisation harness (virtual clock, deterministic scheduler).
- Fixture DSL for canonical graphs and materialisation streams.
- Versioned artefact approach (mapping and reduction catalogues per `signatureGenerationVersion`).
- Metamorphic relation strategy (insertion invariance, alias invariance, etc.). citeturn3search4turn6search6

Opinion: the best “convergence move” for both teams is to treat **versioned artefacts (mapping + reduction + placeholder rules)** as the *real* signature-generation contract, and to make the tests depend on those artefacts rather than on code structure. That sharply reduces cross-team ambiguity and makes version-change correctness mechanically testable.