```xml
<rule name="ai-agent-constraints">
  <description>
    Defines the operational boundaries, safety guardrails, and handoff
    protocols for all AI agents operating within the Aegis-SRE system.
    Applies both to the internal SRE Agent (Spring AI) and to external
    code-generation agents (Claude Code, Aider) invoked as subprocesses.
  </description>

  <constraint name="zero-trust-execution">
    No AI agent may write directly to a production Kubernetes cluster,
    execute kubectl commands with write semantics, or modify any live
    infrastructure state. The only permitted output of a remediation
    cycle is a Draft Pull Request opened against a Git repository. The
    human engineer retains exclusive merge authority. The CI/CD pipeline
    of the host organisation is the sole deployment mechanism.
  </constraint>

  <constraint name="smart-ci-hook">
    The EscalationGateway must not notify the on-call engineer immediately
    upon Draft PR creation. Human notification is triggered exclusively
    after the remote CI pipeline attached to the PR reports a green status
    via VCS Status API webhook. A PR that fails CI must be silently
    reworked or escalated without waking the engineer.
  </constraint>

  <constraint name="cognitive-budget">
    Every Problem processed by the SRE Agent is assigned a finite token
    budget proportional to its severity. When the budget approaches
    exhaustion, the agent must not throw an exception or silently abort.
    It must execute a mandatory Graceful Exit iteration: summarise tools
    used, dead ends explored, and best unverified hypothesis. This
    summary is forwarded to the EscalationGateway as the human handover
    brief, preserving the investigative value of consumed tokens.
  </constraint>

  <constraint name="structured-handover">
    The SRE Agent communicates its findings to the Code Co-Pilot exclusively
    through a typed, structured SreHandoverBrief object. This object must
    contain: triage classification (CODE_PATCH, MANIFEST_PATCH,
    EXTERNAL_OUTAGE, or UNKNOWN), Git repository coordinates, relative
    file paths, and the anomaly description. Free-form text handoffs
    between agents are forbidden. If the classification is EXTERNAL_OUTAGE,
    the Code Co-Pilot must not be invoked; the brief is forwarded directly
    to the EscalationGateway.
  </constraint>

  <constraint name="code-generation-delegation">
    The Code Co-Pilot role must not be reimplemented as a custom Java
    component. Source code generation, repository cloning, compilation
    loop, and branch management are delegated to external CLI agents
    (Claude Code or Aider) invoked as subprocesses. The Java application
    is responsible only for: constructing the input context from the
    SreHandoverBrief, spawning the subprocess, and reading its output
    to determine success or failure.
  </constraint>

  <constraint name="sandbox-validation">
    Code produced by the Code Co-Pilot agent must be validated inside
    an ephemeral Testcontainers sandbox before the Draft PR is opened.
    A patch that fails to compile, or whose tests fail in the sandbox,
    must trigger a RemediationProposalFailedEvent. In this case the PR
    must not be opened; the SRE Agent investigation brief is forwarded
    alone to the EscalationGateway as the human handover artefact.
  </constraint>
</rule>
```
