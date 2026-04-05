```xml
<rule name="definition-of-done">
  <description>
    Defines the mandatory sequential acceptance pipeline that every
    User Story must complete before it can be considered done and its
    Draft PR submitted for human review. No step may be skipped or
    reordered.
  </description>

  <constraint name="step-1-unit-test">
    Pure domain logic classes modified or introduced by the Story must
    be covered by JUnit 5 unit tests with a minimum branch coverage of
    85%. Every test method must declare its Behavior Under Test as per
    the testing-pyramid rule.
  </constraint>

  <constraint name="step-2-integration-test">
    All interactions with external infrastructure (Neo4j, PostgreSQL,
    Redis, Redpanda) introduced by the Story must be validated through
    Testcontainers integration tests. Both success and failure paths
    must be exercised. No @MockBean is permitted at this step.
  </constraint>

  <constraint name="step-3-docker-compose-integration">
    The new component or its infrastructure dependency must be declared
    and operational in the project docker-compose.yml. The command
    "docker compose up" must complete without errors and the component
    must be reachable before this step is considered passed.
  </constraint>

  <constraint name="step-4-e2e-and-chaos">
    The E2E suite must be executed against the full bootstrapped
    environment and must include at least one Chaos Engineering scenario
    relevant to the new component (e.g. simulated network cut via
    Toxiproxy, dependency container stopped mid-operation).
  </constraint>

  <constraint name="step-5-otel-telemetry">
    The component must emit at least one trace, one log line, and one
    metric to the OTel Collector declared in the docker-compose. Correct
    ingestion must be verified against the local observability backend
    before this step is considered passed.
  </constraint>

  <constraint name="step-6-grafana-panel">
    At least one Grafana panel (metric graph, log query, or trace search)
    must expose the runtime behaviour of the new component. A component
    with no Grafana representation is considered architecturally blind
    and its Story is not complete.
  </constraint>
</rule>
```
