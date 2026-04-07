# Testing And Observability

The canonical architecture and policy docs are the source of truth. This rule summarizes the default expectations for implementation work and how to handle justified exceptions.

Default expectations:
- Write tests together with the feature, not after the fact.
- Use JUnit 5 for pure domain and algorithmic logic.
- Use Testcontainers for integration tests that touch infrastructure. Do not rely on `@MockBean` for databases, brokers, caches, or OpenTelemetry infrastructure.
- Cover both success paths and failure paths, including malformed payloads, timeouts, and dependency loss where relevant.
- Treat observability as part of delivery: new components should emit traces, metrics, and logs through OpenTelemetry and be visible in the local observability stack.

Applicability rule:
- The testing pyramid and observability requirements are the target standard, not a blind checklist.
- Apply only the layers that make technical sense for the specific feature.
- If a layer does not apply, document the reason explicitly in the change description.

Mandatory discussion points:
- Discuss with the repository owner before skipping a major layer such as integration, end-to-end, chaos, or Grafana validation.
- Typical examples that require discussion: a pure documentation change, a small refactor with no behavioral impact, or a feature whose behavior is fully contained inside a pure domain policy where end-to-end coverage would add no signal.

Decision rule:
- Do not silently omit test levels because they are expensive or inconvenient.
- When in doubt, assume the higher bar applies and raise the exception before implementation.
