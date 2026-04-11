# GitHub Issue Development Workflow

This document defines the mandatory development flow for every GitHub issue worked in this repository. It is the operative source of truth for branch usage, pull requests, CI gates, and issue completion.

## 1. Default Flow

Every change must start from a tracked GitHub issue and follow this sequence:

1. Create a branch from `master` named `issue-<id>-<slug>`.
2. Update the canonical architecture or policy docs and active Codex rules first when the issue changes architecture, workflow, stack, or development policy.
3. Update `README.md` and `AGENTS.md` in the same change when repository shape, runnable modules, local commands, or canonical ownership become stale.
4. Add explicit current-state versus target-state sectioning when architectural docs would otherwise blur implemented behavior with planned design.
5. Implement the change on the issue branch using small coherent commits.
6. Verify locally before opening or updating the pull request.
7. Open a pull request targeting `master`.
8. Wait for the required build and test checks to pass.
9. Merge by rebase merge only.
10. Close the issue after merge.

Direct commits to `master` are not part of the workflow.

## 2. Mandatory Repository Rules

- One GitHub issue must map to one coherent change.
- One issue branch must map to one issue.
- Branch names must use the pattern `issue-<id>-<slug>`.
- All commit messages must follow Conventional Commits.
- Pull requests are mandatory for every issue, including documentation and rule changes.
- Required build and test checks must be green before merge.
- Major test-layer deferrals must be declared explicitly in the pull request.
- Active governance rules must live in `.codex/rules/` only.
- Do not introduce or maintain a second active rule tree unless the repository docs explicitly justify the exception first.
- Generated artifacts, contributor docs, workflow docs, and PR metadata must be written in English.
- Canonical documentation must also be written and maintained in English.
- A pull request must not modify both `platform/` and `services/` in the same change unless the pull request declares an approved exception.
- GitHub issues provide backlog context, not an authoritative technical specification.
- Contributors must not preserve a design choice only because it is written in an issue.
- When issue wording is stale, under-specified, or technically weak, contributors must prefer the option that best preserves the canonical architecture, the current repository reality, and sound engineering principles.

## 3. Pull Request Requirements

Every pull request must include:

- the GitHub issue reference
- the issue class
- a short summary of the change
- the canonical docs reviewed for this change
- the verification performed
- any canonical-doc update performed, or an explicit statement that no canonical-doc change was required
- any `platform/` + `services/` exception rationale when both trees change
- any deferred checks with rationale
- a completed self-review checklist

The pull request template defines the expected sections for contributors. Any future automated policy check should enforce the presence of those sections without failing solely because equivalent checklist wording differs from the template. The only section that is conditionally required is the mixed-scope exception section, which is mandatory only when a pull request changes both `platform/` and `services/`.

Canonical-doc review guidance:
- Repository shape, runnable modules, local commands, or canonical ownership changes: review `README.md` and `AGENTS.md`.
- Architecture, process, testing, or stack contract changes: review the relevant architecture docs plus `.codex/rules/` and this workflow document when the workflow contract changes.
- If no canonical document changes are needed, the pull request must say so explicitly instead of leaving the review scope implicit.

The approved issue classes are:

- `docs/rules`
- `local-code`
- `platform/high-risk`

The only approved mixed `platform/` + `services/` exceptions are:

- repository bootstrap
- platform compatibility migrations that cannot be split safely
- emergency fixes that would leave the repository invalid if separated

Any such exception must be classified as `platform/high-risk`, justified explicitly in the pull request, and merged only after full required CI is green.

## 4. Verification Policy

Local verification is required for every issue before merge. The exact checks depend on the change, but the contributor must apply the repository testing and observability rules.

When a major layer such as integration testing, end-to-end testing, chaos testing, or Grafana validation does not make sense for the change, the deferral must be discussed first and then documented explicitly in the pull request.

## 5. GitHub Enforcement

This workflow is intended to be enforced primarily by repository settings, contributor discipline, and build validation workflows:

- protect `master`
- block direct pushes
- require pull requests before merge
- require the configured build and test status checks to pass
- allow rebase merge only
- require `Build Validation` when the repository contains a Maven workspace
- enforce the release policy through tag-driven workflows:
  - `platform-vX.Y.Z` for Maven publication of `platform/` artifacts
  - `services-vX.Y.Z` for container publication of `services/` artifacts

Changes to workflow-policy files such as `AGENTS.md`, `docs/policy/documentation-ownership.md`, or `.codex/rules/issue-workflow.md` must update this document in the same pull request. Routine build-pipeline changes such as `.github/workflows/build-validation.yml` do not require a workflow-doc update unless they change the issue workflow contract itself.

Service release workflows must enforce the repository release order and fail if a service still consumes platform `-SNAPSHOT` dependencies.

Branch protection is a repository setting and must be configured in GitHub separately from the files in this repository.
