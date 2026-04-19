# Aegis-SRE

Aegis-SRE is a documentation-first Java workspace for an autonomous SRE and remediation platform. The project is aimed at turning production telemetry into actionable diagnosis, graph-aware correlation, and eventually guided or automated remediation under a Zero-Trust operating model.

## What It Does

At the product level, Aegis-SRE is intended to:
- ingest production telemetry through OpenTelemetry-based pipelines
- correlate operational failures through graph-aware domain logic
- produce diagnostic and remediation handoffs that can drive human or agentic action

The target architecture and engineering model are documented in the architecture docs, not in this entrypoint.

## Current Repository Status

The repository currently contains:
- a unified Maven reactor in the root managing `platform/`, `services/`, and `testing/`
- a first real deployable service in `services/config-server`
- local compose assets for infrastructure and observability
- repository-level verification modules for infrastructure, observability, and config-server bootstrap flows
- shared build logic, reusable internal artifacts, and future non-deployable internal libraries under `platform/`

The full Aegis-SRE runtime described in the architecture docs is still target-state design rather than fully implemented repository functionality.

## Quick Start

Build the entire workspace (platform, services, and testing):

```bash
mvn -B clean install
```

Build the workspace skipping tests:

```bash
mvn -B clean install -DskipTests
```

Run the repository-level verification modules:

```bash
mvn -B clean verify
```

Start the local development stack:

```bash
docker compose -f docker/compose.base.yml -f docker/compose.dev.yml up -d
```

Run the test-oriented service stack with locally built `:dev` images:

```bash
docker compose -f docker/compose.base.yml -f docker/compose.test.yml up -d
```

Start the production-like stack with explicit released service images:

```bash
cp docker/compose.prodlike.env.example docker/compose.prodlike.env
docker compose --env-file docker/compose.prodlike.env -f docker/compose.base.yml -f docker/compose.prodlike.yml up -d
```

## Documentation Map

### Project And Architecture
- `docs/architecture/system-design.md`: target product architecture and bounded-context design
- `docs/architecture/software-architecture.md`: canonical software architecture contract for core boundary, ports, adapters, and module structure
- `docs/architecture/engineering-methodology.md`: engineering standards, testing model, and delivery expectations
- `docs/architecture/tech-stack.md`: approved technologies, constraints, and stack direction
- `docs/architecture/deferred-project-scope.md`: intentionally deferred project capabilities and explicit current scope boundaries

### Domain Documentation
- `docs/domains/observational/domain-model.md`: canonical observational domain model for the Observational Bounded Context, `ObservedEpisode`, and `SignalSignature`
- `docs/domains/observational/ingress-subsystem.md`: ingress-side architecture for candidate formation, supporting views, and dual-fabric behavior
- `docs/domains/observational/implementation-contract.md`: implementation-oriented generation and materialization contract for the observational domain

### Workflow And Policy
- `docs/policy/workflow.md`: issue, branch, PR, merge, and documentation-update workflow
- `docs/policy/release-versioning.md`: unified release train, tag naming, and versioning policy
- `docs/policy/documentation-ownership.md`: documentation scope, authority, and ownership map

### Contributor And Agent Guidance
- `AGENTS.md`: thin repository-specific contributor guidance
- `.codex/rules/`: concise agent-facing enforcement summaries derived from the canonical docs
  - includes temporary coordination rules such as working-memory usage

## Contributing

Start with:
- `AGENTS.md` for repository-specific contributor guidance
- `docs/policy/workflow.md` for the required issue and PR process
- `docs/policy/documentation-ownership.md` to know which file owns which topic
