```xml
<rule name="coding-standards">
  <description>
    Defines the mandatory coding standards for all Java source code
    produced within the Aegis-SRE project.
  </description>

  <constraint name="immutability-by-default">
    All domain models (Aggregate Roots, DTOs, Event Objects) must be
    implemented as Java Records or classes with exclusively final fields.
    Variable reassignment at runtime is forbidden. Any exception driven
    by a documented performance necessity (e.g. GC-overhead optimization)
    must carry an inline comment explicitly justifying the deviation.
  </constraint>

  <constraint name="framework-agnostic-domain">
    Classes belonging to the domain layer must be free of Spring Framework
    annotations. Annotations such as @Bean, @Component, @Service, and
    @Repository are restricted exclusively to adapter, entrypoint, and
    persistence layers.
  </constraint>

  <constraint name="structured-logging">
    Logging is permitted exclusively through SLF4J/Logback abstractions.
    Direct writes to System.out or System.err are forbidden.
    Log levels must be used consistently: TRACE for granular internal
    debugging, DEBUG for internal flow tracing, INFO for significant
    domain events. Log statements must never contain sensitive data
    or raw telemetry payloads.
  </constraint>

  <constraint name="static-analysis-gate">
    Every Maven build must pass SpotBugs static analysis without blocking
    findings. A failing SpotBugs report prevents the install phase from
    completing. Suppression annotations (@SuppressFBWarnings) are not
    permitted without an explicit justification comment approved during
    code review.
  </constraint>
</rule>
```
