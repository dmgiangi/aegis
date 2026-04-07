# Dependencies And Stack

The approved stack is defined in `docs/architecture/tech-stack.md`.

Hard constraints:
- Use Java 25 and Spring Boot 4 for application code unless the canonical architecture docs are updated first.
- Use Maven with deterministic dependency management through approved BOMs.
- Prefer Redpanda or Kafka-compatible messaging, PostgreSQL for relational state, Redis for fast-data workflows, and Neo4j for graph correlation.
- Use Flyway for PostgreSQL schema evolution and Neo4j-Migrations for graph schema changes.
- Do not introduce floating dependency versions, unapproved runtime libraries, or public LLM endpoints for sensitive code or production telemetry.
- Do not introduce reactive WebFlux or Reactor patterns unless the canonical architecture docs are changed first.
