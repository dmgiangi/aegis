# Aegis-SRE: System Design & Product Requirements Document (PRD)

*This document is the single source of truth for the architecture and design decisions of the project. It will be challenged and updated iteratively before being handed to the LLM for decomposition into Epics and Stories (Backlog).*

---

## Document Status Model
- **Current repository state:** the repository currently contains the Maven workspace bootstrap, local compose assets, observability configuration, and a first real `config-server` service.
- **Target architecture:** unless a section says otherwise, the design in this document describes the intended Aegis-SRE production architecture rather than functionality that already exists in the repository today.
- **Planned or deferred work:** capabilities that still need implementation should be treated as planned even when they are described in present tense for architectural clarity.

## Current State Summary
- The repository does **not** yet implement the full Aegis-SRE runtime described below.
- The currently implemented assets are the shared platform modules, the `config-server` service, local infrastructure and observability compose stacks, and repository-level verification modules.
- Components such as the telemetry ingestion engine, graph correlation core, remediation agents, and escalation workflows remain target-state architecture.

## 1. Product Vision and Objective
**Aegis-SRE** is an autonomous Software Engineer/SRE focused on cloud-native production environments.
Unlike classic reactive patching tools, Aegis-SRE ingests production telemetry (OpenTelemetry), reasons analytically through GraphDB, and intervenes proactively by manipulating both infrastructure (Kubernetes YAML) and native application source code through multi-agent delegation.
*Carrier-side objective:* demonstrate the ability to design Principal-level AIOps architecture on top of a rigorous Java Enterprise stack under a Zero-Trust operating model.

*(Note: restrictions and choices related to the technology stack, simulation frameworks, and graph database interfaces have been extracted into the dedicated `docs/architecture/tech-stack.md` document to preserve the purity of the application domain in this document.)*

*(Note: the application-wide software architecture contract for core boundary, ports, adapters, and module-structure rules is maintained separately in `docs/architecture/software-architecture.md`.)*

*(Note: the canonical observational-ingress domain model is maintained separately in `docs/architecture/observational-domain.md`. That document supersedes older occurrence-centric shaping for telemetry materialization, `ObservedEpisode`, and `SignalSignature`.)*

## 3. Domain-Driven Design (DDD): The Telemetry Stream Consumer
Moving away from fragile "greedy web server" designs, the Aegis-SRE ingress is a pure **event-driven** perimeter. The system interfaces asynchronously with cluster heartbeats by subscribing to an external event broker populated by edge *OTel Collectors*. Big-data stream consumption is delegated to two primary orchestrators:

1. **TelemetryStreamConsumer:** the architectural interface (Aggregate Root) of the ingress path. Operating in *pull* mode, it protects the engine by consuming raw OpenTelemetry payloads at its own pace (back-pressure), routing them through the evaluation pipeline, and crystallizing them into the real *Occurrence* entity when admitted.
2. **IngestionPolicy:** the enterprise approach replaces hard-coded discard constraints with configurable entities. These are the domain rules injected into `TelemetryStreamConsumer` that compute the verdict (DROP or ACCEPT).
   - *DynamicLatencyPolicy:* the raw trace is evaluated against a historical P95 system; only significant deviations from the reference baseline are passed through.
   - *ErrorSeverityPolicy:* applies whitelists or weights, avoiding blind drops of all 4xx responses while retaining cases such as 429 (Too Many Requests), which are critical for rate-limiting and cascading-failure analysis.
   - *TopologyDepthPolicy:* verifies the native graph structure of the span. Orphan traces (`depth < 1`) are dropped by default to focus AIOps effort on distributed bottlenecks, while allowing overrides for batch or cron-job scenarios.

Only the OTel trace that survives the `IngestionPolicy` rules unchanged is promoted to an **Occurrence** and prepared for topological routing.

## 4. Domain-Driven Design (DDD): State Management and Correlation
The core of Aegis-SRE abandons simplistic logic for isolated "events" and adopts a rigorous graph-based domain-driven design that fuses the telemetry stream with operational management through four hierarchical entities:
1. **Occurrences:** the raw heartbeat (immutable OTel log/trace). The transient, limited event.
2. **ChangeEvents:** awareness of external actions such as deploys. Unlike legacy tools, Aegis **does not depend on fragile asynchronous CI/CD webhooks**. It computes mutations deterministically by extracting the version delta (CommitID) in real time from OpenTelemetry resource attributes or observed Kubernetes manifests.
3. **Anomalies:** the logical aggregation of Occurrences ("fingerprint", for example `Server + ErrorPattern`). Many occurrences update the same anomaly, eliminating alert amplification at the root.
4. **Problem (Aggregate Root):** the tangible systemic violation. The transition from latent anomaly to problem is governed entirely by a rigorous **SLA Escalation Policy** (for example, "anomaly frequency > 100 hits/min" or "impacts a critical payment domain"). Once thresholds are crossed, the policy triggers the real `ProblemOpenedEvent`. The Problem entity then owns a persistent state machine (`OPEN`, `SILENT`, `RESOLVED`), fusing multiple anomalies and the implicated `ChangeEvent` instances into a confirmed impact perimeter.

### The Semantic Bridge: Priority Chain for the VCS Resolver
To solve the structural disconnect whereby OpenTelemetry does not know which Git repository a given microservice belongs to, Aegis-SRE implements a native **VCS Identity Resolver**. To preserve deterministic architectural purity by banning manual static maps and legacy asynchrony, it applies a short resolution chain:
- **Priority 1 (runtime OTel convention):** if enterprise pipelines inject `vcs.repository.url` natively as an OTel resource attribute at build time, the resolver treats the trace as the absolute source of truth.
- **Priority 2 (GitOps Kubernetes annotations):** if P1 fails, the resolver extracts `aegis.sre/repository` annotations from Pods and Deployments, which is ideal for infrastructure-centric stacks.
*(The system refuses static fallback maps: if a service lacks both priorities, it is labeled "Unknown" and its structural classification is delegated to the self-healing and autonomous compliance engine described in Section 8, forcing teams toward Kubernetes best practices.)*

### The CorrelationEngine: Multi-Context to Single Problem
Application bottlenecks generate distributed cascading effects. The **`CorrelationEngine`** domain service maps the topological-temporal fabric through an abstract graph database following a port-adapter interface pattern decoupled from the physical storage engine.
Three convergence rules trace the real problems:
- **Trace correlation (deterministic):** anomalies that share the same OTel `trace_id` block originate from the same request flow and are mathematically merged.
- **Spatial topological correlation (blast radius):** a "symptom" anomaly emerging within the proxy perimeter (1-2 dependency hops) of an `OPEN` root anomaly is asymptotically absorbed by it.
- **Causal-change correlation:** *the human causal anchor.* It intercepts boundary vertices of type **`ChangeEvent`**. If CI pipelines, source pulls, or config rollouts emerge as spatial-temporal vectors aligned with the break, the system forcefully aggregates them into the `Problem` node.

When the `ProblemOpenedEvent` is emitted formally, the Problem object contains the corrupted traces, the codebase identities resolved by the *VCS Resolver*, and the adjacent `ChangeEvent`, giving the remediation-side AI an omniscient view derived from objective data.

### Auto-Resolution Policy (Closing the Loop in Zero-Trust)
The `Problem` state machine formalizes automated absolutism while remaining decoupled from deployment infrastructure. State is driven purely by incoming telemetry:
- If the rate of child anomalies drops to zero for a bounded window, such as 10 minutes of cool-off typical of mitigating post-deploy behavior, the domain moves the Problem to **`SILENT`**.
- If traction returns, the Problem escalates back to `OPEN`. If it instead remains free of failures for an entire operational epoch, such as 24 hours, it degrades to the terminal **`RESOLVED`** state and is archived, freeing active memory.

## 5. Domain-Driven Design (DDD): The AI Domain (Multi-Agent RemediationEngine)
The `RemediationEngine` is the encapsulated AI bounded context, evolved into an asynchronous **multi-agent system (MAS)** for structured delegation:
1. **Diagnostic Agent (SRE / Analyst):** receives the `ProblemOpenedEvent`. Its investigative arsenal is based on a *dynamic toolset*. Core-native tools such as Kubernetes queries, OTel trace inspection, and GraphDB interrogation are toggled on and off through a configuration matrix. Most importantly, the agent acts natively as a **Model Context Protocol (MCP) client**. Large enterprises can extend AIOps simply by standing up a proprietary MCP server: Aegis-SRE will hot-load enterprise tools such as Oracle queries or custom ITIL tooling without recompiling the domain. Once ReAct concludes, it seals the RCA into a rigorous *Issue Prompt*.
*(Expressive terminal triage: if the RCA concludes that the implosion is a third-party failure that code cannot correct, such as a regional AWS DNS outage, diagnosis cuts the loop short, suppresses handoff to the Developer Agent, and forwards only the logical alert to the human.)*
2. **Developer Agent (Code Co-Pilot):** a separate LLM operating inside an isolated container. It receives the RCA prompt, inspects files one by one, alters native code, and attempts a limited dry-run suite and compilation inside ephemeral sandboxes. On success it pushes to origin and opens a **draft pull request (Git MR)**.

### Information Distillation Protocol (Token Window Management)
To avoid cognitive overload and the excessive cost of handling massive logs ("lost in the middle"), the two agents communicate through a typed "Handover Brief" with Markdown headers.
The Diagnostic Agent deliberately retains the full chat and log history instead of passing it forward. It filters the domain and passes only **investigative pointers** to the worker, such as Git coordinates, the relative path of the incriminated file, and the exact log line interval that was read.
The Developer Agent starts in full isolation with zero prior tokens, absorbs the handover brief, and uses its own tools, including VCS APIs through the Semantic Bridge, to selectively fetch only the referenced source. This strips out hallucinations caused by context greed and ensures surgical patching.

### ReAct Cognitive Budgeting and Graceful Exit
To prevent cyclical hallucinations and infinite loops, the `RemediationEngine` rejects rudimentary controls such as `max_steps=10` and adopts a **cognitive budget** instead. Each incident ticket receives an API budget, such as `$2.00` for a minor bug or an overrun-approved budget for a homepage outage.
If the investigation stays sterile and the budget reaches the critical threshold, the Diagnostic Agent does not throw a banal destructive exception that loses all context. Instead, it is forced through one final **graceful exit iteration** using a system-prompt override that tells the LLM: *"You have exhausted the budget. List the tools you used, the dead ends you explored, and your best unproven theory."* This ensures that the return on hundreds of spent tokens hardens into an extraordinary investigation base for the incoming human SRE.

*Logical execution fragility (failure scenario):* if the Developer Agent triggers codebase-integrity failures, such as three consecutive unit-test failures on approved fixes, the loop avoids disaster by emitting a `RemediationProposalFailedEvent`. The module suppresses draft PR creation and exposes only the invaluable Diagnostic Agent RCA to the `EscalationGateway`.

## 6. Domain-Driven Design (DDD): The Human-Interaction Domain (EscalationGateway)
The `EscalationGateway` acts as the terminal shield, an adapter between the deterministic Aegis-SRE engine and human ChatOps and incident-management interfaces. As the Zero-Trust policy matures, the domain **eliminates the obsolete concept of a separate ExecutionEngine**: the system accepts that native sandbox validation happens inside the AI core and hands final execution responsibility to the host enterprise platforms, namely GitHub and the continuous-delivery stack.
The asynchronous interactions are:
- **Reject and redirect:** the developer disputes a hallucinated chat-tool action. The feedback restarts the `RemediationEngine` loop and forces a fresh local rework with tests before resubmission.
- **Imperative action copy (absolute Zero-Trust):** for actions that cannot be codified in GitOps, the UI provides only the certified raw shell string such as `kubectl rollout restart X`, to be pasted manually into the terminal.
- **GitOps handoff and smart CI hook:** the AI does not "promote" pull requests; it opens a normal PR. To avoid waking a human for bad code, the `EscalationGateway` listens to webhook API status events such as GitHub Checks. The engagement button activates **only if** the remote cloud-infrastructure tests are green. At that point the human opens GitHub and clicks merge manually. The enterprise CD pipeline closes the anomaly behind Aegis.

## 7. Proactive Compliance: Autonomous Onboarding (Continuous Discovery)
In large enterprises, adapting CI/CD pipelines to expose ideal telemetry across 500+ microservices takes months. Aegis-SRE rejects the reactive approach of "waiting for an incident to discover missing VCS mapping" in favor of proactive configuration-healing agent behavior.
- **Background discovery:** a guard loop watches the workloads running in the cluster. If it intercepts an orphan Kubernetes Deployment lacking OTel metadata, GitOps annotations, and VCS resolution through the priority chain, it immediately declares an SRE compliance violation.
- **Absence as an active problem:** the misconfiguration violation is formally injected into the system as a low-severity `ProblemOpenedEvent`.
- **Proposed resolution:** the `RemediationEngine` wakes up to process a problem of architecture rather than code. Using OCI registry metadata or textual patterns, it identifies the true orphan Git repository. It then instantiates a *Proposal* presented by the `EscalationGateway` to the human over Slack or Jira: *"I identified 'payment-legacy' as missing metadata. If it suffered an outage I would be blind. Do you want me to open a pull request in your infrastructure-as-code branch to inject the correct annotation?"*
This mechanism raises Aegis-SRE to a standard of absolute self-maintenance, forcing product teams toward architectural compliance without ever remaining hostage to a cold start.

## Planned and Deferred Notes
- Full implementation of the bounded contexts and runtime services described in this document is still pending.
- The document should be read as target-state architecture until individual capabilities appear in `README.md` as implemented repository assets.
