```xml
<rule name="observability-standards">
  <description>
    Defines the mandatory observability requirements for every component
    in the Aegis-SRE system. Applies the Ouroboros pattern: Aegis itself
    is subject to the same observability standards as the systems it monitors.
  </description>

  <constraint name="otel-first-signals">
    Every component must export all three signal types via OpenTelemetry:
    - Traces: emitted for every significant operation (consumer poll cycle,
      policy evaluation, state machine transition, agent invocation).
    - Metrics: emitted via Micrometer with OTLP export for throughput,
      latency, error rates, and domain-specific KPIs.
    - Logs: emitted via SLF4J/Logback with OTel log appender, enriched
      with trace_id and span_id for automatic correlation.
    Silent components that emit no signals are considered non-compliant.
  </constraint>

  <constraint name="local-observability-stack">
    The project docker-compose.yml must include the full local observability
    stack at all times:
    - OpenTelemetry Collector (OTLP receiver, multi-backend exporter)
    - Grafana Tempo (trace backend)
    - Grafana Loki (log backend)
    - Prometheus (metrics backend, scraping Micrometer actuator endpoints)
    - Grafana (unified dashboard, single entry point for all signals)
    Removal or disabling of any of these services from the compose file
    is forbidden without a documented architectural decision.
  </constraint>

  <constraint name="no-sensitive-data-in-signals">
    Traces, logs, and metrics must not carry sensitive information including
    but not limited to: source code content, authentication tokens, LLM
    prompts or completions, personally identifiable information, or raw
    telemetry payloads from monitored systems.
  </constraint>

  <constraint name="self-observability">
    Aegis-SRE exports its own operational telemetry to the same OTel
    Collector it uses to ingest monitored system signals. Mandatory
    self-emitted metrics include: Redpanda consumer lag, AI agent token
    budget consumed per Problem, Problem state machine transition counts
    (OPEN / SILENT / RESOLVED), and Neo4j query latency for Blast Radius
    calculations.
  </constraint>
</rule>
```
