```xml
<rule id="testing-and-observability" title="Testing And Observability" scope="implementation">
  <summary>Default expectations for test coverage and observability, with explicit handling for justified exceptions. The canonical architecture and policy docs remain the source of truth.</summary>
  <requirements>
    <group name="defaults">
      <must>Write tests together with the feature, not after the fact, covering both success and failure paths (malformed payloads, timeouts, dependency loss) where relevant.</must>
      <must>Use JUnit 5 for pure domain and algorithmic logic.</must>
      <must>Use Testcontainers for integration tests that touch infrastructure; do not rely on `@MockBean` for databases, brokers, caches, or OpenTelemetry infrastructure.</must>
      <must>Treat observability as part of delivery: new components must emit traces, metrics, and logs through OpenTelemetry and be visible in the local observability stack.</must>
    </group>
    <group name="applicability">
      <must>Apply only the test layers that make technical sense for the feature; if a layer does not apply, document the reason explicitly in the change description.</must>
      <must>Discuss with the repository owner before skipping a major layer (integration, end-to-end, chaos, Grafana validation); typical exceptions include pure documentation changes, behaviour-neutral refactors, or features fully contained in a pure domain policy.</must>
      <must>Never silently omit test levels because they are expensive or inconvenient; when in doubt, assume the higher bar applies and raise the exception before implementation.</must>
    </group>
  </requirements>
</rule>
```
