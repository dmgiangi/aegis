```xml
<rule name="testing-pyramid">
  <description>
    Defines the mandatory three-tier testing strategy for all components
    in the Aegis-SRE project. Each tier has a distinct scope, toolset,
    and mock policy. All tiers must be satisfied before a Story is
    considered complete.
  </description>

  <constraint name="behavior-under-test-documentation">
    Every test method must carry a Javadoc comment or structured annotation
    explicitly declaring its Behavior Under Test. A test without this
    declaration is considered incomplete regardless of its pass/fail status.
    Tests must cover both happy-path and failure-path scenarios (e.g.
    network timeout, malformed payload, dependency unavailable).
  </constraint>

  <constraint name="unit-testing">
    Unit tests are scoped exclusively to pure algorithmic and domain logic
    (e.g. SlaEscalationPolicy, TopologyDepthPolicy, domain mappers).
    Mocking with Mockito is permitted only to isolate logical ports toward
    upper layers. Infrastructure classes (repositories, Kafka consumers,
    HTTP clients) must not be unit tested in isolation with mocks.
  </constraint>

  <constraint name="integration-testing-no-mock-policy">
    Integration tests must exercise real infrastructure via Testcontainers.
    The use of @MockBean or mocked interfaces for databases (PostgreSQL,
    Neo4j), caches (Redis), brokers (Redpanda), or OTel endpoints is
    strictly forbidden at this tier. Each integration test must provision
    its own ephemeral container and tear it down after execution.
  </constraint>

  <constraint name="e2e-testing-chaos-engineering">
    End-to-end tests are maintained in a physically separate module,
    decoupled from individual service repositories. They require a full
    environment bootstrap via docker-compose and must include at least
    one Chaos Engineering scenario per component (network partition,
    dependency blackout) simulated via Toxiproxy. E2E tests validate
    the entire system state machine, not individual component behavior.
  </constraint>
</rule>
```
