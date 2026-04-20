```xml
<rule id="coding-standards" title="Coding Standards" scope="implementation">
  <summary>Implementation rules for code derived from this repository.</summary>
  <requirements>
    <must>Use modern Java with immutable models by default (records or classes with final fields for domain data).</must>
    <must>Keep domain logic framework-agnostic; place Spring annotations only in adapters, entrypoints, or persistence layers.</must>
    <must>Use structured logging via SLF4J/Logback.</must>
    <must>Resolve any finding reported by the configured static analyzers (SpotBugs, Google Error Prone, NullAway) as soon as it emerges during tests or the pre-commit hook; never silence or suppress it without an explicit, documented justification.</must>
    <must>Declare every dependency through the root `pom.xml` dependency management; modules must not introduce ad-hoc versions.</must>
  </requirements>
</rule>
```
