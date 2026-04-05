```xml
<rule name="tech-radar">
  <description>
    Defines the approved technology boundaries for the Aegis-SRE project.
    Categorises technologies into two rings: Adopt (fully approved, no
    ramp-up required) and Assess-and-Train (approved with mandatory
    learning investment). Technologies outside both rings are forbidden.
  </description>

  <constraint name="adopt-ring">
    The following technologies are fully approved and must be used for
    their designated purpose without substitution:
    - Language and framework: Java 25, Spring Boot 4
    - Build: Maven with strict BOM pinning
    - Concurrency: Virtual Threads (Project Loom, JEP 444) on Apache Tomcat.
      Spring WebFlux and Reactor are forbidden.
    - Event backbone: Redpanda (Kafka-API compatible). The codebase must
      use only the standard Kafka client API to ensure transparent broker
      substitution.
    - Fast-data cache: Redis
    - Relational storage: PostgreSQL via Spring Data JDBC
    - Centralised configuration: Spring Cloud Config Server (Git backend)
    - AI orchestration (SRE Agent only): Spring AI in stateless mode
    - GitOps integration: GitHub or GitLab native client SDK
    - Testing infrastructure: Testcontainers, JUnit 5, Toxiproxy
    - Observability: Micrometer (OTLP export), OpenTelemetry Java SDK
    - Schema migration: Flyway (PostgreSQL), Neo4j-Migrations (Neo4j)
    - LLM backend: private endpoints only (Azure OpenAI under VNet,
      or self-hosted Ollama / vLLM). Public LLM APIs are forbidden for
      any operation involving source code or production log data.
  </constraint>

  <constraint name="assess-and-train-ring">
    The following technology requires a dedicated learning investment
    before implementation Stories may begin:
    - Graph database: Neo4j Community Edition (single-node Docker image).
      Developers must acquire working knowledge of the Cypher query
      language prior to implementing CorrelationEngine Stories.
      High-availability clustering is deferred to a future scale-out phase.
    Neo4j is the only technology in this ring. Its adoption is non-optional
    as it provides the deterministic Blast Radius calculation that defines
    the core UVP of Aegis-SRE.
  </constraint>

  <constraint name="forbidden-patterns">
    The following patterns and technologies are explicitly forbidden:
    - Spring WebFlux, Project Reactor, or any reactive programming model
    - Mockito mocks for infrastructure classes at integration test level
    - Hardcoded dependency versions outside of BOM management
    - Static service-to-repository mapping (no fallback configuration maps)
    - Direct kubectl or Kubernetes API write operations from application code
    - Hot-patching production clusters without a GitOps Pull Request
  </constraint>
</rule>
```
