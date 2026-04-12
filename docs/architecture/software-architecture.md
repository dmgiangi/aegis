# Software Architecture Contract

This document defines the application-wide software architecture contract for Aegis-SRE.

It is not owned by any single bounded context.
Its role is to define the structural rules that every bounded context and runtime module must follow unless an explicit documented exception is accepted.

Document status:
- software architecture baseline: `RC`
- dependency rules: `RC`
- module-boundary rules: `RC`

## Purpose

This contract exists to make explicit:
- the baseline architectural style for the application
- the allowed dependency direction between layers
- the expected placement of domain, orchestration, ports, adapters, and infrastructure concerns
- the architectural constraints that bounded contexts must respect in code

This document does not replace bounded-context domain models.
It defines the software-structure rules under which those domain models must be implemented.

## Architectural Baseline

The application adopts:
- a **ports-and-adapters influenced architecture** centered on a core boundary defined by business-owned ports
- **clean architecture principles** as the dependency-discipline model

Interpretation for this repository:
- clean architecture principles define the allowed direction of dependencies
- this contract is expressed in terms of the core boundary defined by ports, not in hexagon jargon
- neither pattern should be applied dogmatically through unnecessary layers or ceremonial abstractions

## Core Rule

Code inside the core boundary must not depend on frameworks, transport technologies, persistence technologies, or infrastructure SDKs.

Application code may coordinate external interactions only through explicit ports.
Adapters may depend on frameworks and infrastructure details.
Dependency flow must always point inward toward the core boundary.

## Architectural Layers

The application is organized around a **core boundary** defined by business-owned ports.

Inside the core boundary live:
- domain models
- domain rules
- application orchestration that manipulates domain objects and coordinates business flow
- business-owned ports

Outside the core boundary live:
- adapters
- transport concerns
- persistence concerns
- framework code
- broker and scheduler clients
- serialization
- bootstrap and runtime wiring

### Rule 1: Domain Objects Stay Inside The Core Boundary

Domain objects must be created, validated, mutated, composed, and interpreted only inside the core boundary.

This means:
- adapters must not implement business decisions by manipulating domain state directly
- framework entrypoints must not become the real home of business logic
- persistence or transport models must not become substitute domain models
- transport, persistence, and framework models must not cross the core boundary unchanged

Application orchestration is allowed inside the core boundary when it coordinates business flow, but that orchestration must still remain independent from framework or infrastructure types.

### Rule 2: Ports Are The Mandatory Boundary

Ports are the default and mandatory boundary between the core boundary and external concerns.

Use a port whenever business code needs:
- persistence
- messaging
- scheduling
- clock access
- external APIs
- transport-facing business entry or exit capabilities
- any other runtime capability not owned by the business core

Rules:
- ports are owned by the business side, not by adapters
- adapters implement ports
- ports must express the capability required by the business, not the raw surface of a framework or SDK
- framework-specific types must not cross a port into the core boundary
- inbound transport is received by inbound adapters outside the core boundary
- inbound ports expose the business-owned entry capability behind those adapters

### Rule 3: Adapters Stay Outside The Core Boundary

Adapters exist only to translate between ports and concrete technologies.

Adapters may:
- depend on frameworks and infrastructure libraries
- translate framework payloads into business-owned request models
- translate business-owned responses into transport or storage formats

Adapters must not:
- embed reusable business rules
- become orchestration centers for business workflows
- own domain invariants
- replace application services with framework-driven control flow

If an adapter starts accumulating branching that depends on business meaning, that logic must move back inside the core boundary.

### Rule 4: Framework Dependencies Inside The Core Boundary Are Forbidden By Default

Inside the core boundary, framework dependencies are forbidden by default.

A framework dependency inside the core boundary is acceptable only when:
- the dependency is passive
- it does not drag transport, persistence, runtime, or container semantics into business code
- removing it would produce a worse architecture rather than a cleaner one
- the exception is documented explicitly in code
- the exception is supported by concrete evidence explaining why it is necessary
- the exception is approved as an architectural deviation

Convenience is not a sufficient justification.

### Rule 5: Application Orchestration Is Allowed Inside The Core Boundary

The core boundary does not contain only pure domain entities.
It also contains application-level orchestration that coordinates business flows.

That orchestration may:
- sequence business operations
- call outbound ports
- coordinate multiple domain services
- manage use-case-level flow

That orchestration must not:
- depend directly on framework entrypoints
- depend directly on concrete transport or database clients
- become a dumping ground for code that was merely awkward to place elsewhere

### Rule 6: Outside-The-Core-Boundary Code Must Remain Replaceable

Anything outside the core boundary should be replaceable without forcing business-model changes.

This applies especially to:
- messaging consumers
- HTTP controllers
- persistence adapters
- schedulers
- serialization formats
- bootstrap and runtime wiring

If replacing a framework or transport forces domain-model changes, the boundary is wrong.

### Rule 7: Boundary Exceptions Must Be Explicit

Exceptions are allowed in both directions only when they are deliberate architectural deviations.

Any exception that crosses the normal core-boundary rules must:
- be documented directly in code at the point of the exception
- explain what rule is being violated
- explain why the exception is necessary
- explain why a port-based or boundary-preserving alternative would be worse
- be approved explicitly

Undocumented or implicit exceptions are not allowed.

For this repository, `approved explicitly` means:
- approved by at least one other developer
- or, in human-agent pairing, approved by the party that did not propose the exception

The approval evidence must be discoverable from code review or from a linked architectural record.

## Dependency Rules

These rules are application-wide and should be treated as `RC`.

### Allowed dependency direction

- inside-the-core-boundary code may depend on other inside-the-core-boundary code
- outside-the-core-boundary code may depend inward on ports and business-owned models as needed for translation
- framework and infrastructure code must not be required by business-domain code

Practical interpretation:
- inward dependencies are allowed
- outward dependencies from business code are forbidden unless expressed through a port

### Forbidden dependency direction

- inside the core boundary -> adapters
- inside the core boundary -> infrastructure
- inside the core boundary -> frameworks
- ports -> adapter implementations
- ports -> bootstrap code
- application orchestration -> concrete transport, broker, or persistence clients

Violation rule:
- if a dependency violates these rules, the default fix is architectural refactoring, not local justification in code comments

### Framework isolation

Framework annotations and framework-specific types must be isolated to adapters and infrastructure whenever feasible.

If a framework concern appears to force itself into business code, the default response should be:
- introduce or refine a port
- move the framework concern outward

Exceptions:
- an exception is acceptable only when the framework type is demonstrably passive and does not pull runtime or infrastructure semantics into the business core
- exceptions must be documented and approved under the boundary-exception rule above

## Module-Boundary Rules

These rules are application-wide and should be treated as `RC`.

### Rule 1: Bounded Contexts Own Their Business Models

If logic is specific to one bounded context's business meaning, it must stay with that bounded context.

Do not move business-specific logic into a shared module merely because:
- multiple modules need something similar
- the shared location feels convenient
- an adapter already exists there

### Rule 2: Cross-Context Interaction Must Be Explicit

Cross-context interaction must happen through one of these:
- explicit application services
- explicit ports
- canonical boundary models

Direct internal-object sharing across bounded contexts is forbidden by default.

### Rule 3: Create A Dedicated Module Or Subsystem Only For A Real Boundary

Create a dedicated module or subsystem when at least one of these is true:
- it owns an independent lifecycle or deployment concern
- it has its own ports and adapters set
- it would otherwise force infrastructure concerns into another bounded context
- it contains orchestration complex enough to deserve independent testing and packaging boundaries

Do not create a dedicated module merely because:
- the code has grown a few classes
- there is one adapter
- the logic is still clearly owned by an existing bounded context

Default bias:
- prefer the smallest coherent module boundary
- split only when the split removes a real ownership, dependency, deployment, or testing problem

### Rule 4: Shared Modules Stay Narrow

Shared modules may contain only:
- truly cross-context technical utilities
- explicitly owned shared contracts
- intentionally shared bootstrap or platform support

Shared modules must not become:
- a fallback location for displaced business logic
- a hidden second home for bounded-context rules
- a generic `common` dumping area without explicit ownership

## Testing Rule

The core boundary must remain testable without framework bootstrap.

This means:
- business rules must be testable with plain unit or focused integration tests that do not require framework startup
- application orchestration inside the core boundary must be testable through ports and controlled test doubles
- adapter tests may use framework or infrastructure setup when needed

If core-boundary behavior cannot be tested without framework bootstrap, the boundary is probably wrong.

## Placement Rule

When deciding where code belongs:
- keep business meaning inside the core boundary
- keep workflow coordination inside the core boundary
- keep integration seams at ports
- keep technology translation in adapters
- keep bootstrap and runtime wiring outside the core boundary

If one component mixes business meaning and technology coordination, split it.

## Structure Rule

Folder and package structure should make the core boundary visible in code.

The goal is to reduce cognitive load across projects, not to force ceremonial depth.

Default required structure inside a bounded-context module unless an approved exception is documented:

```text
<module>/
  domain/
  application/
  ports/
  adapters/
  infrastructure/
```

Rules:
- `domain/` contains business models, rules, and invariants
- `application/` contains use cases and orchestration inside the core boundary
- `ports/` contains business-owned interfaces defining the boundary
- `adapters/` contains implementations that translate to and from concrete technologies
- `infrastructure/` contains wiring, bootstrap, configuration, and runtime setup

Typical examples:
- `domain/`
  - aggregates
  - value objects
  - domain services
  - business policies
  - canonical domain exceptions
- `application/`
  - use cases
  - orchestration services
  - command or query handlers if the module uses them
  - materialization or workflow coordinators
- `ports/`
  - repository ports
  - outbound client ports
  - scheduler or clock ports
  - inbound use-case interfaces where the module exposes them explicitly
- `adapters/`
  - `adapters/http/`
    - REST controllers
    - request or response mappers
  - `adapters/messaging/`
    - broker consumers
    - producer adapters
  - `adapters/persistence/`
    - database repositories
    - JPA or JDBC adapters
    - persistence mappers
  - `adapters/telemetry/`
    - OpenTelemetry ingestion adapters
  - `adapters/serialization/`
    - JSON or other boundary serializers
- `infrastructure/`
  - dependency wiring
  - Spring configuration
  - module bootstrap
  - runtime configuration
  - container-specific setup

Framework configuration files:
- framework configuration belongs to infrastructure concerns, not to the core boundary
- when the framework requires conventional file locations, such as `src/main/resources/application.yaml` or profile-specific variants, those files are still treated as infrastructure-owned configuration
- if a module uses dedicated configuration classes or configuration-properties bindings, they belong under `infrastructure/`
- business rules must not be encoded in framework configuration files

Constraints:
- keep the structure shallow by default
- do not introduce extra nested layers unless they remove real ambiguity
- prefer consistent placement across modules over locally clever layouts
- if a bounded context does not need one of these folders, omit it rather than adding placeholders

The same logical structure may be mapped to packages or directories, but the visible boundary should remain recognizable to a reader without project-specific tribal knowledge.

## Bounded Context Conformance

Every bounded-context architecture document and implementation contract must conform to this software architecture contract.

Context-specific documents may refine:
- domain concepts
- generation contracts
- bounded-context-specific ports
- adapter examples

They must not silently violate:
- dependency direction
- framework isolation
- business-core purity

If a bounded context needs an exception, the exception must be recorded in that context's architecture or implementation document and justified as a deliberate deviation.

## Current Architectural Direction For Aegis-SRE

The current architectural direction for the application is:
- domain-centric Java modules inside the core boundary
- explicit application orchestration inside the core boundary
- business-owned ports at the boundary
- adapters for OpenTelemetry ingestion, stream consumption, persistence, and output boundaries outside the core boundary

Still intentionally open:
- exact module layout per bounded context
- exact naming convention for ports and adapters packages
- whether some ingestion flows remain inside one bounded context or graduate into a dedicated subsystem

These open points do not change the mandatory layer and dependency rules above.

## Decision Rule

When a new technical concern appears, prefer the smallest architecture move that preserves:
- business-core purity
- explicit ports
- testable orchestration
- framework isolation

Do not introduce extra layers unless they remove a real dependency, ownership, or testing problem.

Do not collapse layers for convenience if that would:
- pull frameworks into the business core
- erase a needed port
- hide orchestration inside adapters
- blur bounded-context ownership
