# Repository Guidelines

## Project Structure & Module Organization

This repository combines canonical documentation with an active Maven workspace. `README.md` is the human entrypoint, current-state summary, and documentation map. Detailed ownership is defined in `docs/policy/documentation-ownership.md`. Agentic prompts live in `docs/prompts/`. Active repository governance rules live in `.codex/rules/`.

**Note on Research Material**: Deep research reports and architectural deconstructions live in `docs/research/`. Agents MUST ignore this folder by default to preserve context efficiency, unless the user explicitly requests to review a specific research document.

## Build, Test, and Development Commands

Use `README.md` for the current repository status and quick-start commands. Common inspection commands:
- `rg --files` lists the tracked files quickly.
- `sed -n '1,160p' docs/architecture/system-design.md` inspects the main architecture doc.
- `git log --oneline -n 10` shows the commit style used so far.

Current verification entry points (Unified Reactor):
- `mvn -B clean install` builds and installs all artifacts.
- `mvn -B clean verify` runs the entire project verification, including integration tests.
- `docker compose -f docker/compose.base.yml -f docker/compose.dev.yml up -d` starts the local development stack declared in the repository.

## Coding Style & Naming Conventions

Write all generated artifacts, contributor docs, workflow docs, governance rules, and canonical documentation in English. For planned Java code, prefer immutable models, framework-agnostic domain classes, structured logging through SLF4J/Logback, and BOM-managed dependencies. Follow the approved stack in `docs/architecture/tech-stack.md`; avoid unapproved libraries, floating versions, or reactive WebFlux/Reactor patterns.

## Testing Guidelines

The target standard is JUnit 5 for pure domain logic, Testcontainers for integration coverage, and compose-backed end-to-end and observability validation when the feature justifies it. Do not skip major test layers silently: if E2E, chaos, or Grafana validation does not make sense for a feature, discuss it first and record the reason in the change description.

## Commit Guidelines

Use Conventional Commits such as `docs: refine telemetry ingestion model` or `feat(remediation): add handover contract`. The standard development flow happens directly on the `master` branch, with local quality gates enforced by **Lefthook** (Spotless, NullAway, and full project verification).

## Canonical Policy References:
- `docs/policy/workflow.md`: commit rules, local quality gates, and development model
- `docs/policy/release-versioning.md`: unified release train, tag naming, and versioning policy
- `docs/policy/documentation-ownership.md`: which doc owns which subject
