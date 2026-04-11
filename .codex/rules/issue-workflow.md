# Issue Workflow

Every repository change must start from a tracked GitHub issue and follow the enforced GitHub workflow.

Mandatory rules:
- Create a branch from `master` named `issue-<id>-<slug>`.
- Do not commit directly to `master`.
- Open a pull request for every issue, including documentation and rule changes.
- Use Conventional Commits on the issue branch.
- Reference the GitHub issue in the pull request.
- Declare the issue class in the pull request.
- State which canonical docs were reviewed in the pull request.
- State whether canonical docs were updated, or explicitly state that no canonical-doc change was required.
- Complete the pull request checklist before merge.
- Wait for all required GitHub checks to be green before merge.
- Merge into `master` by rebase merge only.
- Close the issue only after merge.
- Do not modify both `platform/` and `services/` in the same pull request unless the pull request declares an approved exception.

Issue interpretation rule:
- Treat GitHub issues as backlog context, not as an authoritative technical specification.
- Do not implement a design choice only because it is written in an issue.
- Validate issue wording against the canonical docs, the current repository state, and sound engineering principles before coding.
- If an issue is stale, under-specified, or technically weak, prefer the solution that preserves coherent architecture, clean boundaries, and incremental delivery.

Documentation gate:
- Update the canonical architecture or policy docs and active Codex rules before implementation when the issue changes architecture, workflow, stack, or development policy.
- When repository shape, runnable modules, local commands, or canonical ownership change, update `README.md` and `AGENTS.md` in the same change if they become stale.
- When architectural docs mix implemented behavior with target-state design, add explicit current-state, target-state, or planned-status sectioning in the same change.

Canonical-doc review map:
- Review `README.md` and `AGENTS.md` for repository-shape, runnable-module, local-command, or ownership changes.
- Review the relevant docs under `docs/architecture/` for architecture, methodology, or stack changes.
- Review `docs/policy/issue-workflow.md` together with `.codex/rules/issue-workflow.md` when the issue workflow contract changes.

Governance rule:
- Keep `.codex/rules/` as the only active repository rule tree.
- Do not introduce mirrored or duplicate active rule directories unless the repository docs are updated first with a documented reason.

Verification gate:
- Perform local verification before opening or updating the pull request.
- If a major test or observability layer does not apply, discuss it first and record the deferral explicitly in the pull request.

Mixed `platform/` + `services/` exceptions:
- Allowed only for repository bootstrap, unsplittable platform compatibility migrations, or emergency fixes that would leave the repository invalid if separated.
- Any exception must be classified as `platform/high-risk`, justified explicitly in the pull request, and merged only after full required CI is green.

Approved issue classes:
- `docs/rules`
- `local-code`
- `platform/high-risk`
