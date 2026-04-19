# Aegis-SRE: Development Methodologies & Automation Guidelines

This document establishes the rules of engagement for source-code writing, testing, and acceptance. It was designed specifically to make the project **AIOps-ready**, allowing AI pipelines such as Claude Code or custom agents to operate autonomously on the Java 25 / Spring Boot 4 stack while guaranteeing a "zero-defects" level of reliability.

---

## Document Status Model
- **Current repository state:** the repository already applies these rules to the modules that exist today, especially the shared Maven workspace, the `config-server` service, and repository-level verification modules.
- **Target engineering standard:** many requirements in this document describe the full target standard for future feature work, not a claim that every layer already exists in implemented form today.
- **Planned or deferred work:** when a testing or observability layer is not yet present for a capability, treat it as an implementation backlog item rather than an implied current asset.

## 1. Zero-Trust Coding and Mandatory TDD
Autonomous agents developing user stories in this repository operate under a Zero-Trust framework. Generated code is not accepted because of prompt eloquence, but because of objective proof of execution.
- **Test-driven AI:** for every requested feature, the AI must generate the corresponding test class before or together with the application code.
- **Compilation gate and static analysis:** code that does not pass `mvn clean install` on the first attempt triggers rejection of the feedback loop. When static-analysis tooling such as **SpotBugs** is enabled in the build, blocking findings must be intercepted and resolved at the root in the absence of licensed SAST suites.
- **Dignity and "Behavior Under Test":** testing is not a mere hunt for percentage coverage. Every test method must target a specific behavior in BDD style and **must** contain a Javadoc or structural comment that defines its `Behavior Under Test` unambiguously.
- **Exhaustive failure coverage:** focusing only on the happy path is explicitly forbidden. The AI must stress boundary conditions and intentionally simulate failures such as network timeouts, invalid payloads, and graceful exits to validate architectural resilience.

## 2. Testing Environment Pyramid and No-Mock Policy
The architecture imposes a strict three-part structure and rejects the false safety of infrastructure mocks at higher levels:

### A. Level 1: Unit Testing
- Limited to validation of complex mathematical or algorithmic logic inside pure layers such as `SlaEscalationPolicy` and `TopologyDepthPolicy`, using `JUnit 5`. Mocking with `Mockito` is allowed only to abstract logical ports toward upper layers.

### B. Level 2: Integration Testing (No-Mock Policy)
- When entities talk to the outside world, it is imperative **not** to use `@MockBean` for databases (JGraphT/Neo4j), queues, or OTel protocols.
- **Testcontainers as the only standard:** every integration test must instantiate its own physical dependencies using `Testcontainers`. AI code generation must use Testcontainers for local databases or WireMock for external REST APIs.

### C. Level 3: Holistic End-to-End (E2E) and Chaotic Testing
- A suite physically and logically decoupled from individual task or microservice repositories.
- It requires a full environment bootstrap driven by the repository compose overlays. E2E tests must support basic **chaos engineering** through containerized `Toxiproxy`. System resilience must be tested by cutting connections, simulating partial blackouts, and requiring damage-limitation metrics such as circuit breaking and back-pressure.
- Whenever the AI or engineer must add a physical network component to the system, that component must be registered in the compose stack.

## 3. Definition of Done (Acceptance Criteria for Auto-Generation)
For an AI-generated user story to be considered complete, meaning a draft PR is ready for human review, it must pass **all six** of the following steps in mandatory sequence:

### Step 1: Unit Testing
- The component's pure algorithmic logic such as aggregate roots, policies, and mappers must be validated with `JUnit 5`. Minimum coverage is **85%** in these layers. Every test exposes a `Behavior Under Test` through a mandatory Javadoc comment.

### Step 2: Integration Testing (No-Mock Policy)
- The component's interactions with external systems such as Neo4j, Postgres, Redis, and Redpanda must be validated with `Testcontainers`. No `@MockBean` is allowed on physical infrastructure. Coverage must include both happy paths and failure paths such as timeouts, refused connections, and malformed payloads.

### Step 3: Integration into Development Docker Compose
- The new component, or its infrastructure dependency, must be declared and working in the project's local compose stack. The `docker compose -f docker/compose.base.yml -f docker/compose.dev.yml up -d` suite must be green and the component must be reachable before proceeding.

### Step 4: E2E Test
- The holistic E2E suite, decoupled from individual services, bootstraps the full environment through the repository compose overlays and validates end-to-end system behavior including the new component. It must include at least one relevant chaos-engineering scenario such as network partitioning or a missing dependency through Toxiproxy.

### Step 5: Integration into the Monitoring System (Compose)
- The component must publish its metrics, logs, and traces to the local **OTel Collector** declared in compose. Verification consists of confirming the presence of that data in the local observability backend such as Grafana.

### Step 6: Grafana Dashboard Validation
- At least one Grafana panel for traces, logs, or metrics must highlight the behavior of the new component. This prevents delivery of architecturally "blind" components to the monitoring platform.

### A. Code Quality & Standards
- Modern native Java development only, with no legacy boilerplate.
- **Immutability by default:** logical models such as aggregates, DTOs, and events must be written as `Java Record` or classes with `final` fields. Variable reassignment at runtime is prohibited. Rare exceptions derived from performance optimizations such as GC overhead require strict code documentation explaining the breach.
- **Dependency determinism:** the AI agent is absolutely forbidden from allocating floating version numbers or hallucinated libraries inside `pom.xml` files. Every supporting tool must depend on centrally preconfigured bill of materials (`BOM`) entries to prevent supply-chain conflicts.
- No invasive logging: use only structured logging abstractions such as SLF4J / Logback with clear levels like TRACE, DEBUG, and INFO.
- Domain classes must remain 100% framework-agnostic, keeping Spring Boot annotations confined to ingress and persistence layers.

---

## 4. Local Observability Stack (Development Environment)
Every developer and every AI auto-generation pipeline operates in a local environment equipped with the full observability stack, **conceptually identical** to production. No component in the dev loop is allowed to remain blind.

The local observability infrastructure is declared in `docker/compose.base.yml` and is extended by explicit environment overlays such as `docker/compose.dev.yml`, `docker/compose.test.yml`, and `docker/compose.prodlike.yml`.

- **OpenTelemetry Collector:** receives OTLP reports over gRPC or HTTP from all Aegis services, including Aegis itself through the *Ouroboros Pattern*, and routes them to the proper backends.
- **Traces -> Tempo:** distributed tracing backend powered by Grafana Tempo. Every request processed by Aegis must be navigable as a span waterfall.
- **Logs -> Loki:** structured-log aggregator powered by Grafana Loki. SLF4J and Logback logs converge here with automatic labeling.
- **Metrics -> Prometheus:** Grafana Prometheus scrapes each service's Micrometer endpoints at `/actuator/prometheus` to build time-series data.
- **Dashboard -> Grafana:** the single visual observation point. It must expose at least Kafka topic processing latency, `Problem` state-machine status (`OPEN`, `SILENT`, `RESOLVED`), exhausted AI token budget, and consumer lag.

---
*The AI agent assigned to execute a story must treat this file as an absolute constraint for its operating loops.*

## Planned and Deferred Notes
- Compose-backed infrastructure and observability verification exist today in the repository, but the complete end-state testing pyramid remains broader than the currently implemented modules.
- Where future feature work introduces new components, this document defines the target verification bar that those changes must satisfy or explicitly defer.
