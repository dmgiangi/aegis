```xml
<rule id="software-architecture" title="Software Architecture" scope="implementation">
  <summary>Hexagonal core boundary: business-owned ports separate domain from infrastructure. Canonical contract: `docs/architecture/software-architecture.md`.</summary>
  <requirements>
    <group name="core-boundary">
      <must>Organize application code around a core boundary defined by business-owned ports: keep domain models, domain rules, application orchestration, and business-owned ports inside it; keep adapters, transport, persistence technology, framework code, serialization, and runtime wiring outside it.</must>
      <must>Create, mutate, validate, and interpret domain objects only inside the core boundary.</must>
      <must>Forbid framework dependencies inside the core boundary by default, and keep it testable without framework bootstrap.</must>
    </group>
    <group name="ports-and-adapters">
      <must>Expose business needs (persistence, messaging, scheduling, clock access, external APIs, transport-facing entry/exit) through ports; adapters implement those ports and translate to or from concrete technologies.</must>
      <must>Keep adapters free of business rules and orchestration.</must>
      <must>Translate transport, persistence, and framework models at the boundary; never let them cross it unchanged.</must>
    </group>
    <group name="shared-code">
      <must>Keep shared modules narrow; do not use shared modules or `common` packages as a dumping ground for displaced business logic.</must>
    </group>
    <group name="exceptions">
      <must>Allow exceptions to boundary rules only when documented in code, justified with concrete evidence, and explicitly approved; keep the approval evidence discoverable via code review or a linked architectural record.</must>
    </group>
    <group name="module-layout">
      <must>Default package/folder structure inside a bounded-context module: `domain/`, `application/`, `ports/`, `adapters/`, `infrastructure/`.</must>
      <must>Place framework configuration files and configuration classes under `infrastructure/`, even when the framework mandates conventional locations.</must>
    </group>
  </requirements>
</rule>
```
