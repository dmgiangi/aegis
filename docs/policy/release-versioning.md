# Release And Versioning Policy

This document defines the repository-level versioning and release policy for Maven artifacts and container images.

## 1. Unified Release Train

The repository uses a **Unified Release Train**. All artifacts and container images within this repository are released together under a single version defined in the **Root POM**.

This covers:
- **Root POM** (which also acts as the central Bill of Materials / BOM)
- `aegis-spring-boot-parent`
- Shared libraries under `platform/` (e.g., `observational-domain`, `logging-config`)
- Deployable services under `services/`
- Verification modules under `testing/`

## 2. Tag Namespace

Release tags use the standard semantic versioning namespace:

- `vX.Y.Z`

## 3. Development Versions

POM files in source control stay on snapshot development versions. Release versions are not committed for every release.

The repository uses Maven CI-friendly versions with the `revision` property defined in the Root POM. Local development keeps snapshot defaults such as `0.1.0-SNAPSHOT`, while release workflows inject the final version from the Git tag.

## 4. Release Injection

Release workflows must parse the semantic version from the tag and inject it temporarily in CI with:

- `-Drevision=X.Y.Z`

Release automation must not rewrite POM files during the workflow.

## 5. Internal Dependencies

Internal dependencies between modules in this repository (e.g., a service depending on a platform library) must always use `${project.version}` or `${revision}` to ensure they are resolved correctly within the same build reactor.

## 6. Container Tagging

Every released service image must publish at least:

- the semantic release tag `X.Y.Z`
- the immutable traceability tag `sha-<commit>`

The semantic tag is the human-facing release tag. The SHA tag is mandatory for traceability and rollback.

## 7. Compatibility Rule

Before `1.0.0`, version changes may remain pragmatic, but breaking changes must still be documented in pull requests and release notes.

After `1.0.0`, semantic versioning is interpreted as:

- patch: backward-compatible fixes
- minor: backward-compatible additions
- major: breaking changes
