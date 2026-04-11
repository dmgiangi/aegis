# Language And Docs

Repository language policy:
- Generated artifacts must be written in English.
- Contributor-facing documentation and workflow policy must be written in English.

English-only artifacts include:
- source code identifiers
- comments and Javadoc
- test names
- log messages
- commit messages
- pull request titles and descriptions
- dashboard labels
- contributor documentation
- workflow and governance rules

Documentation rules:
- Keep contributor guidance concise.
- Keep documentation essential: record only decisions, boundaries, invariants, and the minimum context needed to use them correctly.
- Avoid redundant prose. If a sentence does not change a decision, clarify a boundary, or prevent a likely misunderstanding, cut it.
- Treat `docs/architecture/` as the canonical long-form architecture and engineering record.
- Treat `docs/policy/` as the canonical long-form workflow and release policy record.
- Treat `README.md` as the canonical source for current repository layout, runnable modules, and local commands.
- Keep `AGENTS.md` focused on contributor guidance and point it to canonical docs instead of duplicating volatile repo-state facts.
- In architectural docs, separate current repository state from target architecture and planned or deferred work explicitly.
- When architectural intent changes, update the canonical docs first and then align any local rules.
