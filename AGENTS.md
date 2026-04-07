# Repository Guidelines

## Project Structure & Module Organization

This repository is documentation-first. The root markdown files are the source of truth: `aegis_sre_design.md` defines product and architecture, `aegis_development_methodologies.md` defines engineering and testing expectations, and `aegis_tech_stack.md` defines the approved stack. Research material lives in `analisys/`. Active repository governance rules live in `.codex/rules/`.

There is no application `src/`, `test/`, or `docker-compose.yml` yet. For now, contributors should treat documentation updates as the primary change type and align future implementation work to the root docs before adding code.

## Build, Test, and Development Commands

Current work is repository analysis and documentation review:
- `rg --files` lists the tracked files quickly.
- `sed -n '1,160p' aegis_sre_design.md` inspects the main architecture doc.
- `git log --oneline -n 10` shows the commit style used so far.

Planned implementation standards are already defined:
- `mvn clean install` will be the main Java build, test, and verification gate.
- `docker compose up` will be the expected local environment bootstrap once runtime assets are added.

## Coding Style & Naming Conventions

Write all generated artifacts, contributor docs, workflow docs, and governance rules in English. The only documented language exception is the current set of root strategy documents (`aegis_sre_design.md`, `aegis_development_methodologies.md`, and `aegis_tech_stack.md`), which may remain in Italian until a dedicated translation change replaces them coherently. For planned Java code, prefer immutable models, framework-agnostic domain classes, structured logging through SLF4J/Logback, and BOM-managed dependencies. Follow the approved stack in `aegis_tech_stack.md`; avoid unapproved libraries, floating versions, or reactive WebFlux/Reactor patterns.

## Testing Guidelines

The target standard is JUnit 5 for pure domain logic, Testcontainers for integration coverage, and compose-backed end-to-end and observability validation when the feature justifies it. Do not skip major test layers silently: if E2E, chaos, or Grafana validation does not make sense for a feature, discuss it first and record the reason in the change description.

## Commit & Pull Request Guidelines

Use Conventional Commits such as `docs: refine telemetry ingestion model` or `feat(remediation): add handover contract`. Work from issue branches named `issue-<id>-<slug>`, never directly on `master`, and open a pull request for every issue. Pull requests must reference the tracked GitHub issue, complete the repository checklist, summarize architectural impact, and note any testing or observability layers intentionally deferred. Required GitHub checks focus on build and test validation, including `Build Validation` once Maven modules exist.

Keep platform releases and service consumption separated. A pull request should not modify both `platform/` and `services/` together unless it is an explicit bootstrap, unsplittable compatibility migration, or emergency repository-fix exception, in which case the PR must be classified as `platform/high-risk` and justify the exception clearly.

Release versioning is tag-driven. Use `platform-vX.Y.Z` for platform releases and `services-vX.Y.Z` for service releases. Repository POMs stay on snapshot defaults, and CI injects released versions through Maven `revision`. Services releases must never consume platform snapshots.
