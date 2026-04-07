# Repository Guidelines

## Project Structure & Module Organization

This repository combines canonical documentation with an active Maven workspace. `README.md` is the canonical source for the current repository layout, runnable modules, and local commands. The root markdown files remain the source of truth for product architecture (`aegis_sre_design.md`), engineering and testing expectations (`aegis_development_methodologies.md`), and the approved stack (`aegis_tech_stack.md`). Research material lives in `analisys/`. Active repository governance rules live in `.codex/rules/`.

## Build, Test, and Development Commands

Use the current repository layout and command set from `README.md` for day-to-day work. Common inspection commands:
- `rg --files` lists the tracked files quickly.
- `sed -n '1,160p' aegis_sre_design.md` inspects the main architecture doc.
- `git log --oneline -n 10` shows the commit style used so far.

Current verification entry points:
- `mvn -B -f platform/pom.xml clean install` builds and installs platform artifacts.
- `mvn -B -f services/pom.xml clean install` builds the services reactor.
- `mvn -B -f testing/pom.xml clean verify` runs the repository-level verification modules.
- `docker compose up -d` starts the local development stack declared in the repository.

## Coding Style & Naming Conventions

Write all generated artifacts, contributor docs, workflow docs, governance rules, and canonical root documents in English. For planned Java code, prefer immutable models, framework-agnostic domain classes, structured logging through SLF4J/Logback, and BOM-managed dependencies. Follow the approved stack in `aegis_tech_stack.md`; avoid unapproved libraries, floating versions, or reactive WebFlux/Reactor patterns.

## Testing Guidelines

The target standard is JUnit 5 for pure domain logic, Testcontainers for integration coverage, and compose-backed end-to-end and observability validation when the feature justifies it. Do not skip major test layers silently: if E2E, chaos, or Grafana validation does not make sense for a feature, discuss it first and record the reason in the change description.

## Commit & Pull Request Guidelines

Use Conventional Commits such as `docs: refine telemetry ingestion model` or `feat(remediation): add handover contract`. Work from issue branches named `issue-<id>-<slug>`, never directly on `master`, and open a pull request for every issue. Pull requests must reference the tracked GitHub issue, complete the repository checklist, summarize architectural impact, and note any testing or observability layers intentionally deferred. Required GitHub checks focus on build and test validation, including `Build Validation` once Maven modules exist.

Keep platform releases and service consumption separated. A pull request should not modify both `platform/` and `services/` together unless it is an explicit bootstrap, unsplittable compatibility migration, or emergency repository-fix exception, in which case the PR must be classified as `platform/high-risk` and justify the exception clearly.

Release versioning is tag-driven. Use `platform-vX.Y.Z` for platform releases and `services-vX.Y.Z` for service releases. Repository POMs stay on snapshot defaults, and CI injects released versions through Maven `revision`. Services releases must never consume platform snapshots.
