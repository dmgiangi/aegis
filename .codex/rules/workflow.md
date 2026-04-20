```xml
<rule id="workflow" title="Workflow" scope="process">
  <summary>Active enforcement summary for issue handling and pull-request flow. Canonical source: `docs/policy/workflow.md`.</summary>
  <requirements>
    <group name="branching-and-merging">
      <must>Work on short-lived, descriptively-named branches cut from `master`; never commit directly to `master`.</must>
      <must>Open a pull request for every repository change, including documentation and rule changes.</must>
      <must>Complete the pull-request checklist, wait for all required GitHub checks to be green, and merge only after the remote validation gate is green.</must>
      <must>Prefer Squash and Merge to keep `master` history focused on atomic, logical objectives.</must>
      <must>Do not mix `platform/` and `services/` changes in the same pull request unless the PR declares an approved exception.</must>
    </group>
    <group name="issue-interpretation">
      <must>Treat GitHub issues as backlog context, not as an authoritative technical specification; validate their wording against the canonical docs, current repo state, and sound engineering principles before coding.</must>
      <must>When an issue is stale, under-specified, or technically weak, prefer the solution that preserves coherent architecture, clean boundaries, and incremental delivery.</must>
    </group>
    <group name="documentation-gate">
      <must>Before implementation, update the canonical architecture or policy docs and the active Codex rules whenever the issue changes architecture, workflow, stack, or development policy.</must>
      <must>Update `README.md` and `AGENTS.md` in the same change when repository shape, runnable modules, local commands, or canonical ownership are affected.</must>
      <must>When architectural docs mix implemented behaviour with target-state design, add explicit current-state, target-state, or planned-status sectioning in the same change.</must>
    </group>
    <group name="review-map">
      <must>Review `README.md` and `AGENTS.md` for repository-shape, runnable-module, local-command, or ownership changes.</must>
      <must>Review the relevant docs under `docs/architecture/` for architecture, methodology, or stack changes.</must>
      <must>Review `docs/policy/workflow.md` together with `.codex/rules/workflow.md` when the workflow contract changes.</must>
    </group>
    <group name="verification">
      <must>Run local verification before opening or updating a pull request; if a major test or observability layer does not apply, discuss it first and record the deferral explicitly in the PR.</must>
    </group>
    <group name="mixed-platform-services-exceptions">
      <must>Allow mixed `platform/` + `services/` PRs only for repository bootstrap, unsplittable platform-compatibility migrations, or emergency fixes that would otherwise leave the repository invalid; classify such exceptions as `platform/high-risk`, justify them explicitly in the PR, and merge only after the full required CI is green.</must>
    </group>
  </requirements>
  <issue-classes>
    <class>docs/rules</class>
    <class>local-code</class>
    <class>platform/high-risk</class>
  </issue-classes>
</rule>
```
