```xml
<rule name="architecture-ddd">
  <description>
    Enforces the Domain-Driven Design structure and the entity hierarchy
    defined in the Aegis-SRE System Design. All implementation decisions
    must preserve the integrity of the domain model and its bounded contexts.
  </description>

  <constraint name="entity-hierarchy">
    The domain model enforces a strict promotion hierarchy. Entities must
    only be created or promoted by their designated aggregate or service:
    - Raw OTel payload  →  Occurrence  (via TelemetryStreamConsumer + IngestionPolicy)
    - Occurrence(s)     →  Anomaly     (via deduplication in CorrelationEngine)
    - Anomaly(ies)      →  Problem     (via SlaEscalationPolicy threshold breach)
    No component may instantiate a higher-level entity directly from raw
    data, bypassing the intermediate promotion steps.
  </constraint>

  <constraint name="bounded-context-isolation">
    The system is partitioned into four bounded contexts that must not
    share implementation classes across their boundaries:
    - Ingestion: TelemetryStreamConsumer, IngestionPolicy variants
    - Correlation: CorrelationEngine, VcsIdentityResolver, ChangeEvent
    - Remediation: SreAgent, SreHandoverBrief, RemediationEngine
    - Escalation: EscalationGateway, ChatOps adapters, GitOps SDK
    Cross-context communication occurs exclusively through domain events
    (e.g. ProblemOpenedEvent) or typed DTOs, never through direct object
    references or shared repositories.
  </constraint>

  <constraint name="anti-corruption-layer">
    External data formats (OTel Protobuf, Kubernetes API objects, GitHub
    API responses) must be mapped to internal domain types at the boundary
    of each bounded context. No external SDK type (e.g. ExportTraceServiceRequest)
    may appear in domain layer classes, service interfaces, or cross-context
    event payloads.
  </constraint>

  <constraint name="problem-state-machine">
    The Problem aggregate root manages its lifecycle exclusively through
    a persistent state machine with three states: OPEN, SILENT, RESOLVED.
    Transitions are triggered only by telemetry-derived signals:
    - OPEN → SILENT: anomaly rate drops to zero for the configured cool-off window.
    - SILENT → OPEN: anomaly rate rises again within the cool-off window.
    - SILENT → RESOLVED: anomaly rate remains zero for the full resolution epoch.
    No external actor may force a state transition directly. State changes
    must be recorded as auditable domain events.
  </constraint>

  <constraint name="vcs-identity-resolution-priority">
    When resolving the Git repository identity of a monitored service,
    the VcsIdentityResolver must apply the following priority chain and
    stop at the first successful resolution:
    1. OTel Resource Attribute: vcs.repository.url (set at build time)
    2. Kubernetes annotation: aegis.sre/repository on the Pod or Deployment
    If both sources are unavailable, the service is marked as Unknown and
    a low-severity compliance Problem is raised. Static configuration
    fallbacks are forbidden.
  </constraint>
</rule>
```
