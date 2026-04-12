# Software Architecture

The canonical software architecture contract is defined in `docs/architecture/software-architecture.md`.

Active enforcement summary:
- Organize application code around a **core boundary** defined by business-owned ports.
- Keep domain models, domain rules, application orchestration, and business-owned ports inside the core boundary.
- Keep adapters, transport, persistence technology, framework code, serialization, and runtime wiring outside the core boundary.
- Domain objects must not be created, mutated, validated, or interpreted outside the core boundary.
- Use ports whenever business code needs persistence, messaging, scheduling, clock access, external APIs, or transport-facing business entry or exit capabilities.
- Adapters implement ports and translate to or from concrete technologies; they must not become the real home of business rules or orchestration.
- Framework dependencies inside the core boundary are forbidden by default.
- Transport, persistence, and framework models must not cross the core boundary unchanged.
- Exceptions that cross the normal boundary rules are allowed only when they are documented in code, justified with concrete evidence, and explicitly approved.
- The approval evidence for an architectural exception must be discoverable in code review or a linked architectural record.
- Keep shared modules narrow. Do not use shared modules or `common` packages as a dumping ground for displaced business logic.
- Keep the core boundary testable without framework bootstrap.
- Default folder or package structure inside a bounded-context module is:
  - `domain/`
  - `application/`
  - `ports/`
  - `adapters/`
  - `infrastructure/`
- Framework configuration files and configuration classes are infrastructure-owned, even when the framework requires conventional file locations.
