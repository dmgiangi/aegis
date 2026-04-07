# Repository Guidelines

## Project Structure & Module Organization

This repository combines canonical documentation with an active Maven workspace. `README.md` is the human entrypoint, current-state summary, and documentation map. Detailed ownership is defined in `docs/policy/documentation-ownership.md`. Research material lives in `analisys/`. Active repository governance rules live in `.codex/rules/`.

## Build, Test, and Development Commands

Use `README.md` for the current repository status and quick-start commands. Common inspection commands:
- `rg --files` lists the tracked files quickly.
- `sed -n '1,160p' docs/architecture/system-design.md` inspects the main architecture doc.
- `git log --oneline -n 10` shows the commit style used so far.

Current verification entry points:
- `mvn -B -f platform/pom.xml clean install` builds and installs platform artifacts.
- `mvn -B -f services/pom.xml clean install` builds the services reactor.
- `mvn -B -f testing/pom.xml clean verify` runs the repository-level verification modules.
- `docker compose -f compose.base.yml -f compose.dev.yml up -d` starts the local development stack declared in the repository.

## Coding Style & Naming Conventions

Write all generated artifacts, contributor docs, workflow docs, governance rules, and canonical documentation in English. For planned Java code, prefer immutable models, framework-agnostic domain classes, structured logging through SLF4J/Logback, and BOM-managed dependencies. Follow the approved stack in `docs/architecture/tech-stack.md`; avoid unapproved libraries, floating versions, or reactive WebFlux/Reactor patterns.

## Testing Guidelines

The target standard is JUnit 5 for pure domain logic, Testcontainers for integration coverage, and compose-backed end-to-end and observability validation when the feature justifies it. Do not skip major test layers silently: if E2E, chaos, or Grafana validation does not make sense for a feature, discuss it first and record the reason in the change description.

## Commit & Pull Request Guidelines

Use Conventional Commits such as `docs: refine telemetry ingestion model` or `feat(remediation): add handover contract`. Work from issue branches named `issue-<id>-<slug>`, never directly on `master`, and open a pull request for every issue.

Canonical policy references:
- `docs/policy/issue-workflow.md`: issue, branch, PR, merge, and canonical-doc review rules
- `docs/policy/release-versioning.md`: release trains, versioning, and release-order policy
- `docs/policy/documentation-ownership.md`: which doc owns which subject
