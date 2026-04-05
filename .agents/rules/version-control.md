```xml
<rule name="version-control">
  <description>
    Defines the mandatory Git workflow standards for the Aegis-SRE project.
    Applies to all commits produced by AI agents and human developers alike.
  </description>

  <constraint name="commit-on-acceptance">
    A commit must be created immediately once a logical unit of work
    reaches its acceptance criteria. Accumulating multiple completed
    Stories or sub-tasks into a single deferred commit is forbidden.
    Each commit must represent the smallest coherent, passing increment
    of the system. This ensures the Git history is a reliable audit trail
    of verified, working states.
  </constraint>

  <constraint name="conventional-commits">
    All commit messages must strictly follow the Conventional Commits
    specification (https://www.conventionalcommits.org). The mandatory
    format is:

      &lt;type&gt;([optional scope]): &lt;short description&gt;

      [optional body]

    Approved types: feat, fix, docs, style, refactor, test, chore, perf, ci.
    The short description must be written in the imperative mood and must
    not exceed 72 characters. Breaking changes must be annotated with a
    BREAKING CHANGE footer or an exclamation mark after the type (e.g.
    feat!: redesign correlation engine). Commit messages that do not
    conform to this format must be amended before the branch is pushed.
  </constraint>

  <constraint name="no-backward-compatibility-obligation">
    Until the first production release of Aegis-SRE, no backward
    compatibility guarantee exists for any internal API, domain model,
    database schema, event structure, or configuration contract. If an
    implementation improvement requires restructuring previously committed
    work, the restructuring must be performed without hesitation. The
    correct approach is to refactor, rename, or delete prior artefacts
    rather than to accumulate compatibility shims or deprecated code paths.
    This constraint expires upon the first tagged production release.
  </constraint>
</rule>
```
