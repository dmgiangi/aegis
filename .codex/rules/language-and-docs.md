# Language And Docs

Repository language policy:
- Generated artifacts must be written in English.
- Contributor-facing documentation and workflow policy must be written in English.
- Canonical strategy documents at the repository root may remain in Italian until they are translated intentionally as a dedicated documentation change.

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

Strategic-document exception:
- `aegis_sre_design.md`, `aegis_development_methodologies.md`, and `aegis_tech_stack.md` are temporary Italian-language source documents.
- Do not mix Italian and English arbitrarily inside those documents.
- If one of those documents is translated, translate it coherently in the same change and then remove its exception note.

Documentation rules:
- Keep contributor guidance concise.
- Treat the root markdown documents as the canonical architecture and process record.
- When architectural intent changes, update the root docs first and then align any local rules.
