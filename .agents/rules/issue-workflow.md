# Issue Workflow

Every repository change must start from a tracked GitHub issue and follow the enforced GitHub workflow.

Mandatory rules:
- Create a branch from `master` named `issue-<id>-<slug>`.
- Do not commit directly to `master`.
- Open a pull request for every issue, including documentation and rule changes.
- Use Conventional Commits on the issue branch.
- Reference the GitHub issue in the pull request.
- Complete the pull request checklist before merge.
- Wait for all required GitHub checks to be green before merge.
- Merge into `master` by rebase merge only.
- Close the issue only after merge.

Documentation gate:
- Update root source-of-truth docs and mirrored rules before implementation when the issue changes architecture, workflow, stack, or development policy.

Verification gate:
- Perform local verification before opening or updating the pull request.
- If a major test or observability layer does not apply, discuss it first and record the deferral explicitly in the pull request.

