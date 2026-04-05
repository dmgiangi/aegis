```xml
<rule name="dependency-management">
  <description>
    Governs how external dependencies are declared and managed across
    all Maven modules in the Aegis-SRE project. Ensures supply-chain
    determinism and prevents version drift between modules.
  </description>

  <constraint name="bom-strict-pinning">
    No dependency version may be declared directly in a module pom.xml.
    All versions must be imported through approved Bill of Materials (BOM)
    entries declared in the parent pom.xml dependencyManagement section.
    Floating version ranges (e.g. [1.0,), LATEST, RELEASE) are strictly
    forbidden.
  </constraint>

  <constraint name="approved-bom-list">
    Only the following BOMs are approved as version sources:
    - spring-boot-dependencies (Spring Boot 4 release train)
    - spring-cloud-dependencies (Spring Cloud compatible release train)
    - opentelemetry-bom (OpenTelemetry Java SDK)
    Any BOM addition requires an explicit architectural decision and
    must be documented in aegis_tech_stack.md before use.
  </constraint>

  <constraint name="no-undeclared-libraries">
    AI agents and human developers are forbidden from introducing
    libraries not referenced in the approved Tech Radar
    (aegis_tech_stack.md). Any new runtime dependency not covered by
    the existing BOMs requires a documented justification and explicit
    approval before being added.
  </constraint>

  <constraint name="offline-build-validation">
    Integration test suites must be capable of running without external
    network access, relying exclusively on Testcontainers for
    infrastructure and pre-cached Maven dependencies. This validates
    that no test silently depends on live external endpoints.
  </constraint>
</rule>
```
