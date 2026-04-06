# Rule Mirroring

The `.codex/rules/` and `.agents/rules/` directories must remain synchronized.

Mirroring requirements:
- If a rule file is created in one directory, create the same rule file in the other directory.
- If a rule file is updated in one directory, apply the same update in the other directory.
- If a rule file is deleted from one directory, delete the matching rule file from the other directory.
- Keep filenames and rule intent aligned across both directories.

Decision rule:
- Do not leave the two rule directories in a partially mirrored state.
- When changing rules, treat the mirrored update as part of the same logical change.
