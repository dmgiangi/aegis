```xml
<rule id="version-control" title="Version Control" scope="process">
  <summary>Conventional Commits are required on every commit; approved types are enumerated below.</summary>
  <requirements>
    <must>Format every commit as `&lt;type&gt;(&lt;optional-scope&gt;): &lt;imperative summary&gt;`.</must>
    <must>Keep the summary short and specific.</must>
    <must>Reference the related GitHub issue when the work implements a tracked feature or decision.</must>
    <must>Before the first production release, prefer cleanup and refactoring over compatibility shims.</must>
  </requirements>
  <approved-types>
    <type>feat</type>
    <type>fix</type>
    <type>docs</type>
    <type>style</type>
    <type>refactor</type>
    <type>test</type>
    <type>chore</type>
    <type>perf</type>
    <type>ci</type>
  </approved-types>
</rule>
```
