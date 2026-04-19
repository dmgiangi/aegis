# Aegis-SRE Development Workflow

This document defines the agile development flow for Aegis-SRE, optimized for a single-developer environment with automated quality enforcement.

## 1. Direct Development Model

The standard development flow happens directly on the `master` branch.

- **Commits**: Use **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `docs:`, `build:`, `chore:`).
- **Atomic Changes**: Modify `platform/`, `services/`, and `testing/` together when part of the same logical objective.

## 2. Local Quality Gates (Enforced by Lefthook)

Quality is guaranteed at the workstation level before the code reaches the repository.

- **Pre-commit**: Executes the full validation cycle. This includes:
    - Code formatting correction (`spotless:apply`).
    - Formal correctness and Null-Safety analysis (`NullAway/Error Prone`).
    - Unit and Integration tests (Docker/Compose).
    - Deep static analysis (`SpotBugs`).
- **Pre-push**: Redundant, as the pre-commit gate ensures only verified code is committed.

## 3. Optional Ceremonial Usage

GitHub Issues and Pull Requests are not mandatory for standard tasks. They are used only for:

- **Backlog**: Tracking complex bugs or future feature proposals that are intentionally deferred.
- **Async Reviews**: When an AI agent performs long-running tasks that require human review before merging.
- **Risk Isolation**: Testing high-risk architectural changes in a separate branch.

## 4. Documentation First

- Architecture and policy documents (`docs/`) must be updated in the same commit as the code changes that trigger them.
- English is the mandatory language for commits, code, and documentation.
