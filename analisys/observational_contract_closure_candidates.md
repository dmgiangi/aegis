# Observational Contract Closure Candidates

## Purpose

This note records the `implementation-contract.md` boundaries that are still open and separates:
- boundaries that should remain intentionally open in `v1`
- boundaries that are now strong candidates for explicit closure

## Candidates To Close Now

### 1. Repository placement for normative generation artifacts

Current decision:
- for `v1`, normative generation rules may be packaged in code

Why this closes the point for now:
- it keeps `v1` simpler and avoids premature external artifact layout decisions
- it still preserves the core requirement that these rules remain explicit, structured, versionable, and testable

Future review:
- if the project evolves beyond MVP, externalized normative artifacts should be reconsidered explicitly

### 2. Repository placement for testing artifacts tied to the generation contract

Current decision:
- no separate repository placement closure is required yet if `v1` keeps the normative rule set packaged in code

Future review:
- this should be revisited together with any later externalization of normative generation artifacts

## Boundaries That Should Likely Stay Open

### Exact artifact file formats

Reason:
- format choice is subordinate to the already-closed semantic contract
- it does not block `v1` coherence if placement and ownership are fixed first

### Publication and rollout workflow

Reason:
- this is release/process mechanics, not contract semantics
- it should not block `v1` closure

### Exact generator implementation strategy

Reason:
- this remains implementation freedom
- it should not be fixed in the canonical contract

### Full relation-catalog expansion

Reason:
- this is future extension depth, not a prerequisite for current contract stability

## Suggested Review Order

1. confirm the in-code `v1` packaging choice in the contract
2. revisit externalized artifacts only if the project evolves beyond MVP
3. confirm the rest as intentional open boundaries
