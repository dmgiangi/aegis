# Aegis-SRE: Tech Stack & Architecture Document

Questo documento funge da lente d'ingrandimento prettamente tecnica sulle scelte operative e infrastrutturali del software, disaccoppiandole dal purismo algoritmico del PRD. 
Ogni sezione sottostante definisce lo Stack tecnologico (librerie, framework, database e cloud providers) scelto per materializzare i Bounded Context teorizzati in [aegis_sre_design.md].

---

## 1. Core Framework & L'Ingress Layer (OTel Gateway)
*(Da definire: Paradigma Web (Loom vs WebFlux), parsing OpenTelemetry, serializzazione ad altissime prestazioni).*

## 2. Fast-Data & Persistent State Management (Anomalies & Problem)
*(Da definire: Stack per caching delle Occorrenze ad alta frequenza, Database persistente per i Problem, Framework della State Machine).*

## 3. Topo-Temporal Correlation (Graph Database Adapter)
*(Da definire: Astrazione Repository, implementazione in-memory Boot/Test, implementazione Enterprise).*

## 4. Multi-Agent AI Core & Sandbox (RemediationEngine)
*(Da definire: Framework LLM Java-Native, Model Context Protocol integration, Engine di Sandbox per l'Agente Sviluppatore).*

## 5. Escalation Gateway & Zero-Trust GitOps Handoff
*(Da definire: Integrazione Webhook ChatOps, Wrapper API per la generazione e validazione GitHub/GitLab Draft PR).*

## 6. Proactive Compliance (K8s API Interaction)
*(Da definire: Librerie Client Kubernetes, pattern di event-watching sul cluster per l'Auto-Discovery).*

## 7. Quality Assurance, SDLC & Load Simulation
*(Da definire: Filosofia "No-Mock" con Testcontainers, Load testing E2E con generatori di fault, isolamento Git locale).*

## 8. Cloud Deployment, IaC & Self-Observability
*(Da definire: Stratificazione Dockerfile Java 25, manifesto Helm per cluster, Bootstrapping Terraform, Metamonitoring).*
