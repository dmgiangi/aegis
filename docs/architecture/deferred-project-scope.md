# Deferred Project Scope

This document records relevant project capabilities that are intentionally deferred.

These are not accidental gaps.
They are known scope boundaries of the current Aegis design.

## Deferred Items

### Pure Metric-Driven Problem Detection

Decision:
- the current Aegis observational flow does not model pure metric-driven cases as first-class observed events

Impact:
- Aegis does not currently target problems that are diagnosable purely through metrics without meaningful distributed or topology-aware observational support

Reason:
- the current observational model is intentionally focused on significant distributed observed facts
- forcing pure metric-driven cases into the same flow would corrupt the boundary of `ObservedEpisode`

Deferred direction:
- pure metric-driven detection may be introduced later through a separate flow
- convergence, if needed, should happen downstream at `Anomaly` or `Problem`
