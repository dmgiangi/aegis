# Aegis-SRE Maven Workspace

This repository contains the active Aegis-SRE workspace: canonical root strategy documents, a Maven multi-module layout under `platform/`, `services/`, and `testing/`, plus local compose assets for infrastructure and observability.

Canonical ownership:
- `README.md`: current repository layout, runnable modules, and local development commands
- `AGENTS.md`: contributor workflow and repository-specific guardrails
- `aegis_sre_design.md`: product and target architecture
- `aegis_development_methodologies.md`: engineering and testing expectations
- `aegis_tech_stack.md`: approved stack and technology choices
- `github_issue_workflow.md`: issue, branch, PR, and merge workflow

## Layout

- `platform/pom.xml`: reactor for platform artifacts
- `platform/bom`: publishable `aegis-bom` with centralized dependency management
- `platform/logging-config`: shared logging resource artifact carrying the standard `logback-spring.xml`
- `platform/spring-boot-parent`: publishable parent POM for deployable Spring Boot services
- `services/pom.xml`: reactor for service modules
- `docker-compose.yml`: local development infrastructure for Redpanda, PostgreSQL, Redis, and Neo4j
- `docker-compose.override.yml`: local application-service overlay that binds Jib-built dev images into the compose stack
- `docker/observability`: OTel Collector, Grafana, Loki, Tempo, and Prometheus configuration assets
- `testing/pom.xml`: reactor for repository-level test harnesses
- `testing/config-server-compose-tests`: compose-backed verification for the local `config-server` image and bootstrap flow
- `testing/infrastructure-compose-tests`: Testcontainers verification for the local infrastructure dependencies
- `testing/observability-compose-tests`: isolated collector and compose-backed observability verification
- `services/config-server`: centralized Spring Cloud Config Server and first real deployable service
- `libraries/`: reserved for plain Java modules that should consume the BOM without inheriting the Spring Boot parent; the directory exists today as an empty placeholder

## Dependency Management

`aegis-bom` imports:

- Spring Boot BOM
- Spring Cloud BOM
- Spring AI BOM
- Testcontainers BOM

It also pins `org.jspecify:jspecify` and exposes the Jib plugin version used by the platform parent.

## Service Inheritance

Deployable services should inherit from `platform/spring-boot-parent`. The parent provides:

- Java 25 compiler defaults
- centralized Jib configuration
- import of `aegis-bom`
- inherited dependency on `aegis-service-logging`, which supplies the shared `logback-spring.xml`

Plain reusable libraries should consume the BOM directly instead of inheriting the Spring Boot parent.

Services should consume the parent as a normal Maven artifact, not through a filesystem-relative parent path. During local bootstrap, build and install the platform reactor first so the parent and BOM are available in the local Maven repository. Once the platform artifacts are published, services can consume the released versions in the same way.

Released-platform consumers must configure `~/.m2/settings.xml` with:
- a `github` server entry containing GitHub Packages credentials
- an active profile that adds `https://maven.pkg.github.com/dmgiangi/aegis` as a repository and plugin repository

Structured JSON logging is the default. To switch a service back to Spring Boot's standard development console logging, set `aegis.logging.development=true`.

## Commands

Build and install the platform artifacts:

```bash
mvn -B -f platform/pom.xml clean install
```

Build the services reactor after the platform artifacts have been installed locally:

```bash
mvn -B -f services/pom.xml clean install
```

Build a local development image for any deployable service with the centralized parent profile:

```bash
mvn -B -f services/pom.xml -pl config-server -P local-dev-image package
```

Run the dedicated testing reactor for infrastructure-level verification:

```bash
mvn -B -f testing/pom.xml clean verify
```

Run the compose-backed `config-server` verification module in isolation:

```bash
mvn -B -f testing/pom.xml -pl config-server-compose-tests test
```

Build the Config Server dev image for local compose usage:

```bash
mvn -B -f services/pom.xml -pl config-server jib:dockerBuild -Djib.to.image=aegis/config-server:dev
```

Inspect the rendered compose configuration or start the local stack manually:

```bash
docker compose config
docker compose up -d
```

If one of the observability ports is already occupied locally, override it in the shell before starting the stack. For example, if `9090` is busy:

```bash
export AEGIS_PROMETHEUS_PORT=19090
docker compose up -d
```

Stop the local infrastructure and remove transient state:

```bash
docker compose down -v
```

Build the services reactor against released platform artifacts from GitHub Packages:

```bash
mvn -B -f services/pom.xml clean verify
```

Analyze the Config Server dependency graph:

```bash
mvn -B -f services/pom.xml -pl config-server dependency:analyze
```

Build an OCI image tarball for the Config Server with inherited Jib defaults:

```bash
mvn -B -f services/pom.xml -pl config-server jib:buildTar
```

Run the infrastructure verification module in isolation:

```bash
mvn -B -f testing/pom.xml -pl infrastructure-compose-tests test
```

Run the observability verification module in isolation:

```bash
mvn -B -f testing/pom.xml -pl observability-compose-tests test
```

The observability module now owns both the isolated collector check and the compose-backed endpoint verification, so `mvn -B -f testing/pom.xml clean verify` is the portable regression path for the observability stack.

## Release Tags

Use two release trains only:

- `platform-vX.Y.Z` publishes all `platform/` Maven artifacts to GitHub Packages
- `services-vX.Y.Z` publishes all `services/` container images to GHCR

Release versions are injected temporarily in CI with Maven `revision`; the repository keeps snapshot defaults in source control.

Services releases must consume a released platform version, not `-SNAPSHOT`. The release order is:

1. publish `platform-vA.B.C`
2. update `services/` to consume platform version `A.B.C`
3. merge that change
4. publish `services-vX.Y.Z`

Service releases also re-run `testing/pom.xml` before publishing images so infrastructure and observability regressions remain gated in the release path, not only in pull requests.
