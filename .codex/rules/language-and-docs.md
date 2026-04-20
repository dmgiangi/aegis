```xml
<rule id="language-and-docs" title="Language And Docs" scope="repository">
  <summary>Language policy for all repository artifacts and documentation conventions.</summary>
  <requirements>
    <group name="language">
      <must>Write every generated artifact and contributor-facing document in English, including: source code identifiers, comments and Javadoc, test names, log messages, commit messages, pull-request titles and descriptions, dashboard labels, contributor documentation, and workflow/governance rules.</must>
    </group>
    <group name="documentation-style">
      <must>Keep documentation essential and concise: record only decisions, boundaries, invariants, and the minimum context needed to use them correctly; cut any sentence that does not change a decision, clarify a boundary, or prevent a likely misunderstanding.</must>
    </group>
    <group name="canonical-ownership">
      <must>Treat `docs/architecture/` as the canonical long-form architecture and engineering record.</must>
      <must>Treat `docs/policy/` as the canonical long-form workflow and release-policy record.</must>
      <must>Treat `README.md` as the canonical source for current repository layout, runnable modules, and local commands.</must>
      <must>Keep `AGENTS.md` focused on contributor guidance and have it point to canonical docs instead of duplicating volatile repo-state facts.</must>
    </group>
    <group name="architectural-docs">
      <must>Explicitly separate current repository state from target architecture and planned or deferred work in architectural docs.</must>
      <must>When architectural intent changes, update the canonical docs first and then align any local rules.</must>
    </group>
  </requirements>
</rule>
```
