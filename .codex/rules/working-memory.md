# Working Memory

Working-memory files are temporary coordination artifacts.

Use:
- The agent may create or propose a working-memory file when the task is long, multi-step, or context-heavy enough that keeping all active points in model memory would risk loss of precision or continuity.
- Use working memory to track only task-relevant intermediate state such as:
  - open questions
  - accepted decisions not yet transferred
  - pending closures
  - planning notes
  - cross-document reconciliation points

Boundaries:
- Working memory is not canonical documentation.
- Working memory is not a permanent backlog.
- Working memory is not a historical ledger of everything that happened.

Maintenance rules:
- Working memory may be incrementally updated, including revisiting earlier points when later information refines them.
- Individual working-memory items must be removed as soon as they are no longer active.
- Remove items that have been:
  - promoted into the appropriate permanent files
  - explicitly rejected or discarded
  - closed by subsequent decisions
- The file should always reflect the current active coordination state, not accumulated history.

Closure rule:
- Before deleting a working-memory file, verify whether it still contains normative conclusions, planning decisions, or stable assumptions that must be transferred into the appropriate permanent files.
- Once its useful content has been transferred or explicitly discarded, remove the working-memory file.
