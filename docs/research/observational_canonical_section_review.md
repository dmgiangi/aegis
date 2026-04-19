# Observational Canonical Section Review

## Purpose

This document defines a section-by-section review task set for the observational document set and records the open points or inconsistencies that still appear in the canonical docs after the `v1` stabilization pass.

Reviewed files:
- [domain-model.md](/persistent/job-change/docs/domains/observational/domain-model.md)
- [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md)
- [implementation-contract.md](/persistent/job-change/docs/domains/observational/implementation-contract.md)
- [future-evolution.md](/persistent/job-change/docs/domains/observational/future-evolution.md)

## Review Tasks

### 1. Domain Model

- `LogReference` and `SignalSignature` are considered closed enough for the active `v1` domain model.
- No further wording pass is required there unless later implementation evidence exposes a real ambiguity.

### 2. Ingress Subsystem

- Review [Supporting Channel Classification](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L356) and decide which parts are still intentionally non-canonical versus simply not yet cleaned up.
- Review residual exploratory wording such as `Working definition`, `Accepted current direction`, and `Current strongest working direction` and decide how much normalization is still worth doing.

### 3. Implementation Contract

- Review all “Still outside V1 closure” lists and confirm which ones are intentional `v1` boundaries versus forgotten open engineering questions.
- Review [Implementation Artifacts](/persistent/job-change/docs/domains/observational/implementation-contract.md#L794) and decide whether artifact repository placement is still intentionally open or should now be fixed by documentation.

### 4. Future Evolution

- `future-evolution.md` is intentionally self-contained.
- No additional ownership note is required outside the file unless future repository governance chooses to formalize post-`v1` evolution ownership separately.

## Open Points And Inconsistencies

### 1. `domain-model.md` vs `implementation-contract.md`: retained degraded relation shape conflicts with truncation contract

References:
- [domain-model.md:421](/persistent/job-change/docs/domains/observational/domain-model.md#L421)
- [implementation-contract.md:310](/persistent/job-change/docs/domains/observational/implementation-contract.md#L310)
- [implementation-contract.md:321](/persistent/job-change/docs/domains/observational/implementation-contract.md#L321)

Resolution:
- fixed by aligning the implementation contract with the canonical domain rule:
  - a relation normally retains both endpoints
  - one endpoint may be `null` only under the defended degraded-boundary rule
  - both endpoints remain forbidden from being `null`

Current status:
- closed

### 2. verdict vocabulary layering is not explicit enough across the document set

References:
- [domain-model.md:209](/persistent/job-change/docs/domains/observational/domain-model.md#L209)
- [implementation-contract.md:186](/persistent/job-change/docs/domains/observational/implementation-contract.md#L186)
- [ingress-subsystem.md:622](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L622)

Resolution:
- fixed by adding explicit layering notes in:
  - [implementation-contract.md](/persistent/job-change/docs/domains/observational/implementation-contract.md)
  - [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md)

Current status:
- closed

### 3. `domain-model.md`: residual “under evaluation” wording inside `SignalSignature`

References:
- [domain-model.md:502](/persistent/job-change/docs/domains/observational/domain-model.md#L502)
- [domain-model.md:607](/persistent/job-change/docs/domains/observational/domain-model.md#L607)

Resolution:
- fixed by rewriting the section in closed `v1` language

Current status:
- closed

### 4. `domain-model.md`: `LogReference` still leaves an unbounded seam into signature semantics

Reference:
- [domain-model.md:482](/persistent/job-change/docs/domains/observational/domain-model.md#L482)

Resolution:
- fixed by making `v1` explicit:
  - raw logs are not topology sources
  - raw logs are not primary canonical anchors
  - only stable pre-conditioned log-derived signals may contribute through governed pre-observational conditioning

Current status:
- closed

### 5. `ingress-subsystem.md`: `Open Questions` section is stale against decisions already promoted

Reference:
- [ingress-subsystem.md:805](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L805)

Resolution:
- section removed

Current status:
- closed

### 6. `ingress-subsystem.md`: `Next Design Step` is no longer accurate

Reference:
- [ingress-subsystem.md:815](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L815)

Resolution:
- section removed

Current status:
- closed

### 7. `ingress-subsystem.md`: `EphemeralObservationChannel` may now be semantically redundant

Reference:
- [ingress-subsystem.md:100](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L100)

Resolution:
- `EphemeralObservationChannel` removed as a first-class concept
- references were normalized toward supporting views, supporting retention, and capability-level transport language

Current status:
- closed

### 8. `ingress-subsystem.md`: `RC` status is stronger than much of its local wording

References:
- [ingress-subsystem.md:75](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L75)
- [ingress-subsystem.md:276](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L276)
- [ingress-subsystem.md:399](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L399)

Resolution:
- a first normalization pass was applied:
  - `Working definition` -> `Definition`
  - `Accepted current direction` -> `Accepted direction`
  - `Current strongest working direction` -> `Accepted architecture direction`
  - similar verdict and direction phrasing was tightened

Current status:
- partially closed
- a residual wording pass may still be useful if we want the ingress document to read less like a converged research note and more like a stable architecture companion

### 9. `implementation-contract.md`: stable contract still uses “draft” wording

References:
- [implementation-contract.md:1](/persistent/job-change/docs/domains/observational/implementation-contract.md#L1)
- [implementation-contract.md:164](/persistent/job-change/docs/domains/observational/implementation-contract.md#L164)

Resolution:
- the main stale `draft` wording and the stale “separate draft” reference were replaced with stable document language and an explicit link to [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md)

Current status:
- largely closed, verify for any residual occurrences in later passes

### 10. `implementation-contract.md`: reference to a “separate draft” is stale

Reference:
- [implementation-contract.md:183](/persistent/job-change/docs/domains/observational/implementation-contract.md#L183)

Resolution:
- fixed with an explicit reference to [ingress-subsystem.md](/persistent/job-change/docs/domains/observational/ingress-subsystem.md)

Current status:
- closed

### 11. `future-evolution.md`: status may be slightly overstated

Reference:
- [future-evolution.md](/persistent/job-change/docs/domains/observational/future-evolution.md)

Resolution:
- `future-evolution.md` no longer uses the `RC/WIP/DRAFT` status system

Current status:
- closed

### 12. `domain-model.md` and `ingress-subsystem.md`: residual “working” labels may now be only editorial debt

References:
- [domain-model.md:29](/persistent/job-change/docs/domains/observational/domain-model.md#L29)
- [ingress-subsystem.md:306](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L306)
- [ingress-subsystem.md:712](/persistent/job-change/docs/domains/observational/ingress-subsystem.md#L712)

Resolution:
- the main transitional title was already normalized in the domain model:
  - `Working Diagram` -> `Domain Diagram`
- the ingress document also normalized:
  - `Working Distinctions` -> `Key Distinctions`
  - `Working Diagram` -> `Ingress Diagram`

Current status:
- largely closed
- only residual phrasing remains, not title-level debt

## Current Priority Order

1. Decide whether a second wording pass is worth doing in `ingress-subsystem.md`.
2. Decide whether the remaining “Still outside V1 closure” items in `implementation-contract.md` are all intentional.
3. No further open point currently remains in `future-evolution.md`.
