# Observational Future Evolution

This document records strong post-`v1` evolution candidates for the Observational Bounded Context.

Purpose:
- keep canonical `v1` documents aligned only to the active contract
- preserve explicit visibility for strong post-`v1` proposals
- require analysis before promotion or rejection

Boundary:
- nothing in this document is part of the active `v1` domain contract
- promotion from this document requires explicit canonical patching of the active observational documents

## Deterministic Partial Comparability

Strong future direction:
- deterministic partial comparability between distinct exact signatures may become a valid bounded-context capability beyond `v1`

Current boundary:
- `v1` supports degradation-aware exact identity only
- `v1` does not support cross-signature partial comparability

## Candidate Comparability Modalities

Strong future candidates:
- degraded-to-complete comparability
- shared-core comparability between distinct degraded observations

Current boundary:
- these modalities are not part of `v1`
- they require explicit analysis before promotion

## Sidecar Or Companion Structures

Strong future direction:
- a sidecar or companion structure beside `SignalSignature` may become the right home for future comparability support

Current boundary:
- no sidecar or companion structure is part of the active `v1` shape

## Comparison Payload Directions

Strong future direction:
- future comparability may require a bounded comparison payload distinct from exact identity

Current boundary:
- no comparison payload shape is accepted in `v1`
- exact payload design remains open

## Artifact And Versioning Implications

If future comparability is promoted:
- artifact governance must make the added behavior explicit
- version alignment must include any new comparison semantics
- verification assets must expand to cover cross-signature comparability behavior

Related future-evolution note:
- `v1` may package normative generation rules in code
- if the project evolves beyond MVP, externalized normative artifacts and a small declarative DSL remain valid future candidates
- such future externalization should prefer a bounded domain-specific declarative format rather than a heavy generic rule engine

## Promotion Rule

Nothing in this document becomes active observational contract unless:
- the proposal is explicitly accepted
- the canonical `v1+` documents are patched accordingly
- the implementation contract and verification posture are updated in the same direction
