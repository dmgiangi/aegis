```xml
<rule id="dependencies-and-stack" title="Dependencies And Stack" scope="implementation">
  <summary>Approved technology stack and dependency constraints. The canonical source is `docs/architecture/tech-stack.md`; update it before deviating.</summary>
  <requirements>
    <must>Target Java 25 and Spring Boot 4 for application code.</must>
    <must>Use PostgreSQL for relational state (schema evolution via Flyway), Redis for fast-data workflows, and Neo4j for graph correlation (schema evolution via Neo4j-Migrations).</must>
  </requirements>
</rule>
```
