# Rule Authority

The `.codex/rules/` directory is the only active repository rule source.

Authority requirements:
- Create, update, and delete active governance rules only in `.codex/rules/`.
- Do not maintain mirrored copies of active rules in `.agents/` or any other parallel rule tree.
- If a second rule tree is ever required, document the reason in the canonical workflow policy before introducing it.

Decision rule:
- Treat duplicate active rule trees as repository drift that must be removed.
- Reject changes that reintroduce mirrored rule maintenance without an explicit documented exception.
