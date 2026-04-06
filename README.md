# Aegis-SRE Maven Workspace

This repository now includes the initial Maven workspace bootstrap for issue `#28`.

## Layout

- `platform/pom.xml`: reactor for platform artifacts
- `platform/bom`: publishable `aegis-bom` with centralized dependency management
- `platform/logging-config`: shared logging resource artifact carrying the standard `logback-spring.xml`
- `platform/spring-boot-parent`: publishable parent POM for deployable Spring Boot services
- `services/pom.xml`: reactor for service modules
- `docker-compose.yml`: local development infrastructure for Redpanda, PostgreSQL, Redis, and Neo4j
- `docker/observability`: OTel Collector, Grafana, Loki, Tempo, and Prometheus configuration assets
- `init.sh`: local bootstrap helper that starts the compose stack and shuts it down on exit
- `verify-observability.sh`: endpoint-level verification for the local observability stack
- `testing/pom.xml`: reactor for repository-level test harnesses
- `testing/infrastructure-compose-tests`: Testcontainers verification for the local infrastructure dependencies
- `testing/observability-compose-tests`: Testcontainers verification for the local OTel Collector
- `services/test-boot-app`: validation application proving released-artifact-style parent and BOM consumption
- `libraries/`: reserved for plain Java modules that should consume the BOM without inheriting the Spring Boot parent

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

Run the dedicated testing reactor for infrastructure-level verification:

```bash
mvn -B -f testing/pom.xml clean verify
```

Start the local infrastructure stack for development and end-to-end preparation:

```bash
./init.sh
```

Validate the local observability stack wiring after startup:

```bash
./verify-observability.sh
```

If the default observability ports are already occupied locally, override them for the current shell and reuse the same verification script:

```bash
export AEGIS_PROMETHEUS_PORT=19090
docker compose up -d
./verify-observability.sh
```

Inspect the rendered compose configuration or start it manually:

```bash
docker compose config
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

Analyze the validation service dependency graph:

```bash
mvn -B -f services/pom.xml -pl test-boot-app dependency:analyze
```

Build an OCI image tarball for the validation service with inherited Jib defaults:

```bash
mvn -B -f services/pom.xml -pl test-boot-app jib:buildTar
```

Run the infrastructure verification module in isolation:

```bash
mvn -B -f testing/pom.xml -pl infrastructure-compose-tests test
```

Run the collector connectivity verification in isolation:

```bash
mvn -B -f testing/pom.xml -pl observability-compose-tests test
```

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
