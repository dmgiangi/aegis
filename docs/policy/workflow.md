# Aegis-SRE Development Workflow

This document defines the agile development flow for Aegis-SRE, optimized for a single-developer environment with automated remote quality enforcement.

## 1. Validated Branch Model

The standard development flow uses short-lived feature branches to ensure remote validation before changes reach the main line.

- **Branches**: Use descriptive names (`feat/feature-name`, `fix/issue-id`, `refactor/component`).
- **Commits**: Use **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `docs:`, `build:`, `chore:`).
- **Atomic Changes**: Modify `platform/`, `services/`, and `testing/` together when part of the same logical objective.

## 2. Local Quality Gates (Enforced by Lefthook)

Quality is guaranteed at the workstation level through a multi-stage approach.

- **Pre-commit**: Ensures code style and formatting compliance (`spotless:check`). This remains fast to allow rapid local iteration.
- **Pre-push**: Executes the full validation cycle before code reaches the remote gate. This includes:
    - Code formatting correction (`spotless:apply`).
    - Formal correctness and Null-Safety analysis (`NullAway/Error Prone`).
    - Unit and Integration tests (Docker/Compose).
    - Deep static analysis (`SpotBugs`).

## 3. The Remote Validation Gate (Pull Requests)

Pull Requests act as the mandatory remote verification gate.

- **CI Trigger**: Every push to a branch or PR triggers the **Build Validation** pipeline.
- **Merge Requirement**: Changes must only be merged into `master` after the remote Build Validation pipeline is **green**.
- **Clean History**: Use **Squash and Merge** for standard features to keep the `master` history focused on logical, atomic objectives.

## 4. Documentation First

- Architecture and policy documents (`docs/`) must be updated in the same commit as the code changes that trigger them.
- English is the mandatory language for commits, code, and documentation.
