```xml
<rule id="rule-mirroring" title="Rule Authority" scope="governance">
  <summary>`.codex/rules/` is the only active repository rule source; no mirrored trees.</summary>
  <requirements>
    <must>Create, update, and delete active governance rules only in `.codex/rules/`; no mirrored copies in `.agents/` or any other parallel rule tree.</must>
    <must>Before introducing a second rule tree, document the reason in `docs/policy/workflow.md`.</must>
    <must>Treat duplicate active rule trees as repository drift and remove them; reject changes that reintroduce mirrored rule maintenance without an explicit documented exception.</must>
  </requirements>
</rule>
```
