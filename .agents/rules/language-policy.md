```xml
<rule name="language-policy">
  <description>
    Defines the mandatory language standard for all output produced by
    AI agents operating within the Aegis-SRE project. Applies to code,
    comments, commit messages, PR descriptions, test names, log messages,
    documentation, and any other text artefact generated during development.
  </description>

  <constraint name="english-only-output">
    All output produced by AI agents must be written exclusively in English.
    This includes but is not limited to: source code identifiers, inline
    comments, Javadoc, test method names, log messages, commit messages,
    Pull Request titles and descriptions, Grafana panel labels, and any
    generated documentation. Output in any other language is considered
    non-compliant and must be rejected or rewritten before the artefact
    is accepted.
  </constraint>
</rule>
```
