# Documentation Ownership

This document defines which file is authoritative for each documentation concern in this repository.

## Human Entry Point

- `README.md`: project overview, current repository status, quick start, and documentation map

## Architecture

- `docs/architecture/system-design.md`: target product architecture and bounded-context design
- `docs/architecture/software-architecture.md`: application-wide software architecture contract, dependency rules, and layer boundaries
- `docs/architecture/engineering-methodology.md`: engineering standards, testing model, and delivery expectations
- `docs/architecture/tech-stack.md`: approved technologies, constraints, and stack direction
- `docs/architecture/deferred-project-scope.md`: canonical record of intentionally deferred project capabilities and explicit current scope boundaries

## Domains

- `docs/domains/observational/domain-model.md`: canonical semantic model for the Observational Bounded Context, `ObservedEpisode`, and `SignalSignature`
- `docs/domains/observational/ingress-subsystem.md`: ingress-side architecture for candidate formation, supporting views, and dual-fabric behavior in the Observational Bounded Context
- `docs/domains/observational/implementation-contract.md`: implementation-oriented generation and materialization contract subordinate to the observational domain model

## Policy

- `docs/policy/workflow.md`: commit rules, local gates, and development model
- `docs/policy/release-versioning.md`: unified release train, tag naming, and versioning policy
- `docs/policy/documentation-ownership.md`: documentation scope and authority map

## Research and Prompts

- `docs/research/`: deep research reports and architectural deconstructions used for stabilization
- `docs/prompts/`: agentic prompts used for collaborative deep research

## Contributor And Agent Guidance

- `AGENTS.md`: thin repository-specific contributor guidance that points readers and tools to the canonical docs
- `.codex/rules/`: concise agent-facing enforcement summaries derived from the canonical human docs

## Repository State Facts

- `README.md` owns current repository layout, runnable modules, and quick-start commands.
- Architecture and policy docs may refer to current state when needed, but they should defer concrete repo-state facts back to `README.md`.

## Decision Rule

- When a documentation topic has one clear owner here, update that canonical file first.
- Do not maintain duplicate long-form explanations across `README.md`, `AGENTS.md`, policy docs, and `.codex/rules/`.
- Keep canonical documentation essential: capture decisions, boundaries, invariants, and only the context needed to apply them correctly.
