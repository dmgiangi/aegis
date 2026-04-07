# Release And Versioning Policy

This document defines the repository-level versioning and release policy for Maven artifacts and container images.

## 1. Two Release Trains

The repository uses two independent release trains:

- **Platform version** for every artifact under `platform/`
- **Services version** for every deployable artifact under `services/`

The platform release train covers:

- `aegis-bom`
- `aegis-spring-boot-parent`
- `aegis-service-logging`

The services release train covers all deployable services in the `services/` reactor.

## 2. Tag Namespaces

Release tags must use explicit namespaces:

- `platform-vX.Y.Z`
- `services-vX.Y.Z`

Generic tags such as `vX.Y.Z` are forbidden.

## 3. Development Versions

POM files in source control stay on snapshot development versions. Release versions are not committed for every release.

The repository uses Maven CI-friendly versions with the `revision` property. Local development keeps snapshot defaults such as `0.1.0-SNAPSHOT`, while release workflows inject the final version from the Git tag.

## 4. Release Injection

Release workflows must parse the semantic version from the tag and inject it temporarily in CI with:

- `-Drevision=X.Y.Z`

Release automation must not rewrite POM files during the workflow.

## 5. Release Order

Services must never be released against unreleased platform artifacts.

Required order:

1. Create `platform-vA.B.C`
2. Publish all `platform/` artifacts with version `A.B.C`
3. Update `services/` to consume released platform version `A.B.C`
4. Merge that services change
5. Create `services-vX.Y.Z`
6. Publish all deployable service artifacts with version `X.Y.Z`

## 6. Snapshot Guard

Services release CI must fail if any consumed platform artifact version ends with `-SNAPSHOT`.

## 7. Container Tagging

Every released service image must publish at least:

- the semantic release tag `X.Y.Z`
- the immutable traceability tag `sha-<commit>`

The semantic tag is the human-facing release tag. The SHA tag is mandatory for traceability and rollback.

## 8. Compatibility Rule

Before `1.0.0`, version changes may remain pragmatic, but breaking changes must still be documented in pull requests and release notes.

After `1.0.0`, semantic versioning is interpreted as:

- patch: backward-compatible fixes
- minor: backward-compatible additions
- major: breaking changes
