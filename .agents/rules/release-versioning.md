# Release Versioning

Release and versioning rules:
- Use two release trains only: one shared version for `platform/` and one shared version for `services/`.
- Use only these release tags:
- `platform-vX.Y.Z`
- `services-vX.Y.Z`
- Do not use generic `vX.Y.Z` tags.
- Keep source-controlled POM versions on snapshot defaults and inject release versions in CI with Maven `revision`.
- Do not rewrite POM files during release workflows.
- Do not release `services/` against platform `-SNAPSHOT` versions.
- Release order is mandatory: publish `platform/` first, then update `services/` to the released platform version, then publish `services/`.
- Every released service image must publish both the semantic release tag and a `sha-<commit>` traceability tag.
