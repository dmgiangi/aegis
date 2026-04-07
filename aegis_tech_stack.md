# Aegis-SRE: Technology Radar & Stack Adoption

This document defines the technology radar for the Aegis-SRE project. It abandons rigid coupling in favor of a model based on the development team's cognitive load, separating technologies that are already core strengths from those that are non-negotiable but still require dedicated training and setup.

---

## Document Status Model
- **Current repository state:** the repository already includes a subset of this stack in implemented form, such as Java 25, Maven, Spring Boot service bootstrapping, Docker Compose assets, Redpanda/PostgreSQL/Redis/Neo4j local dependencies, and the observability stack.
- **Target architecture:** the radar also defines technologies selected for the intended Aegis-SRE runtime even where the corresponding production modules do not yet exist in the repository.
- **Planned or deferred work:** if a listed technology is approved here but not visible in `README.md` as an implemented module or runnable asset, treat it as planned rather than currently delivered.

## 1. The "Adopt" Ring (Core Competencies)
Approved and consolidated technologies that the team already masters natively. Using this stack reduces baseline infrastructure risk to near zero and enables a fast, clean development flow.

- **Base language and framework:** Java 25 and Spring Boot 4.
- **Build system and dependencies:** Maven, with rigorous deterministic dependency management through BOMs (bill of materials). No floating versions allowed.
- **Event backbone (Redpanda / Kafka API-compatible):** the Java application is **not** a public ingestion web server based on Tomcat or Netty, but a pure and robust *stream processor*. It inherits OTLP payloads from the **OpenTelemetry Collector**, which uses `kafkaexporter` for the dump. The broker choice is **Redpanda**: because it is 100% Kafka API-compatible, it is transparent to source code and allows full rotation to enterprise Apache Kafka if needed; because it avoids JVM and ZooKeeper overhead, startup is sub-second. That makes it ideal for absolute speed inside `Testcontainers` during local TDD.
- **Fast-data caching (Redis):** integrated to perform high-speed asynchronous deduplication. It acts as a rate limiter to consolidate millions of signals into anomalies without locking the relational tier.
- **Relational persistent storage:** PostgreSQL through Spring Data JDBC for formal persistence of *Problem* escalation state. It preserves absolute control over queries while projecting onto `Java Record`.
- **Centralized configuration (Spring Cloud Config Server):** every Aegis-SRE microservice must receive runtime configuration from a centralized **Spring Cloud Config Server** instance backed by a dedicated Git repository. This guarantees absolute traceability of configuration changes because every config change is a commit, enables instant rollback, and ensures cross-service consistency without recompiling or redeploying JARs. The Config Server itself is included in the development `docker-compose` stack for complete local reproducibility.
- **GitOps agent SDK (GitHub/GitLab client):** implementation of native client libraries such as `github-api` so the Code Co-Pilot can clone repositories, generate branches, push changes, and submit **draft pull requests**, closing the Zero-Trust loop inside version control.
- **Multi-agent orchestration (buy vs. build):** the choice is dominated by enterprise realism. **Spring AI** will be used *exclusively* to govern the stateless "SRE Agent", meaning the instruction set used to query Neo4j through function calling and emit the triage or handover brief as a Java DTO. By contrast, the system will **not** build the Code Co-Pilot agent from scratch. Physical code writing, compilation loops, and Git branch management will be delegated through subprocess or CLI integration to state-of-the-art tools such as **Claude Code** or **Aider**. The Java system will invoke the third-party agent inside a sandbox by passing the handover brief on standard input, saving thousands of engineering hours that would otherwise produce an inferior agent while inheriting the provider's negotiated *data sovereignty* guarantees.
- **Observability SDK and sandbox E2E:** fluent adoption of `Testcontainers` under the container no-mock policy for integration tests, with dependency on the OTel SDK `opentelemetry-proto` only for background decoding of byte arrays extracted from Redpanda.
- **Self-observability (the Ouroboros pattern):** "Who observes the observer?" The architecture adopts **Micrometer Tracing**, exporting metrics and traces natively over OTLP. Aegis-SRE sends its own telemetry, such as exhausted token budgets, Redpanda topic lag, and execution errors, to its own OTel Collector. With deliberate architectural elegance, **Aegis monitors and decodes itself as an organic part of the system**.
- **Database schema evolution and versioning:** DDL schema versioning is irreversible. **Flyway** will track PostgreSQL evolution asynchronously, balanced by **Neo4j-Migrations** for graph-database transitions. No manual operation on the DB cluster is allowed.
- **LLM privacy and data sovereignty:** to protect top-secret enterprise assets such as source code and telemetry logs, the Spring AI layer must communicate only with shielded models such as `Azure OpenAI` behind a VNet or self-hosted farms such as `Ollama` or `vLLM`, neutralizing the risk of data exfiltration.

---

## 2. The "Assess & Train" Ring (Non-Negotiable for UVP)
Although the team already has formidable know-how in Spring AI, OTel, and advanced containerization, the **only real and focused skill gap** separating the idea from the value proposition sits in graph computing, which minimizes enterprise setup risk.

- **Graph Topology Engine (Neo4j Standalone):** 
  The chosen approach embraces **evolutionary architecture**. To avoid over-engineering, the foundation starts from a clean **Neo4j Community Edition** Docker image, or equivalent managed single-node deployments. By reducing DevOps burden to near zero, the team's exclusive focus becomes mastery of the **Cypher** analytical language, which is essential to drive blast-radius logic and map network-topology trees with precise fidelity during cascading failures. The complex science of high availability, such as Raft consensus and multi-region replication, should emerge only after proven production scale-out, both logically and financially.

## Planned and Deferred Notes
- Inclusion in this radar means "approved or selected", not "already implemented everywhere in the current repository".
- `README.md` remains the canonical source for what is actually present and runnable today.
