# Release Versioning

Release and versioning rules:
- Use a **Unified Release Train**: all artifacts and container images are released together under a single version defined in the **Root POM**.
- The Root POM also serves as the project's central **Bill of Materials (BOM)**.
- Use the semantic release tag namespace: `vX.Y.Z`.
- Keep source-controlled POM versions on snapshot defaults (e.g., `0.1.0-SNAPSHOT`) and inject release versions in CI using the Maven `revision` property (`-Drevision=X.Y.Z`).
- Internal dependencies between modules must always use `${project.version}` or `${revision}` for atomic resolution within the reactor.
- Do not rewrite POM files during release workflows.
- Every released service image must publish both the semantic release tag and a `sha-<commit>` traceability tag.
