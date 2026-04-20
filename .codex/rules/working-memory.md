```xml
<rule id="working-memory" title="Working Memory" scope="process">
  <summary>Temporary coordination artifacts for long, multi-step, or context-heavy tasks. Not canonical documentation, not a permanent backlog, not a historical ledger.</summary>
  <requirements>
    <group name="usage">
      <must>Create a working-memory file only when the task is long, multi-step, or context-heavy enough that keeping active points in model memory would risk loss of precision or continuity.</must>
      <must>Track only task-relevant intermediate state: open questions, accepted decisions not yet transferred, pending closures, planning notes, and cross-document reconciliation points.</must>
    </group>
    <group name="boundaries">
      <must>Do not use working memory as canonical documentation, a permanent backlog, or a historical ledger of everything that happened.</must>
    </group>
    <group name="maintenance">
      <must>Update working memory incrementally, revisiting earlier points when later information refines them.</must>
      <must>Remove items as soon as they are no longer active — promoted into the appropriate permanent files, explicitly rejected or discarded, or closed by subsequent decisions — so the file always reflects the current active coordination state, not accumulated history.</must>
    </group>
    <group name="closure">
      <must>Before deleting a working-memory file, verify it still holds no normative conclusions, planning decisions, or stable assumptions that must be transferred into the appropriate permanent files; once its useful content has been transferred or explicitly discarded, remove the file.</must>
    </group>
  </requirements>
</rule>
```
