```xml
<rule id="release-versioning" title="Release Versioning" scope="release">
  <summary>Unified Release Train governing artifact and container-image versioning.</summary>
  <requirements>
    <must>Release every artifact and container image together under a single version declared in the root POM (which also acts as the central BOM).</must>
    <must>Tag releases in the semantic namespace `vX.Y.Z`.</must>
    <must>Keep source-controlled POM versions on snapshot defaults (e.g., `0.1.0-SNAPSHOT`) and inject release versions in CI via the Maven `revision` property (`-Drevision=X.Y.Z`); never rewrite POM files during release workflows.</must>
    <must>Resolve internal inter-module dependencies through `${project.version}` or `${revision}` for atomic reactor resolution.</must>
    <must>Publish every released service image with both the semantic release tag and a `sha-&lt;commit&gt;` traceability tag.</must>
  </requirements>
</rule>
```
