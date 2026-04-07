# Aegis-SRE: Technology Radar & Stack Adoption

> Language status: this canonical strategy document is temporarily maintained in Italian under the repository language policy defined in `.codex/rules/language-and-docs.md`.

Questo documento definisce il "Tech Radar" per il progetto Aegis-SRE. Abbandona l'accoppiamento rigido per abbracciare un paradigma basato sul carico cognitivo del team di sviluppo, separando le tecnologie "Core" già padroneggiate da quelle "Irrinunciabili" che richiederanno un piano di formazione (Training & Setup).

---

## 1. The "Adopt" Ring (Core Competencies)
Tecnologie approvate e consolidate che il team domina nativamente. L'utilizzo di questo stack riduce a zero il rischio infrastrutturale di base, assicurando un flusso di sviluppo rapido e pulito.

- **Linguaggio & Framework Base:** Java 25 & Spring Boot 4.
- **Build System & Dependencies:** Maven, con gestione rigorosa e deterministica delle dipendenze via BOM (Bill of Materials). Nessuna versione fluida ammessa.
- **Event Backbone (Redpanda / Kafka API-Compatible):** L'applicazione Java **non** è un Web Server (Tomcat/Netty) esposto pubblicamente per l'ingestione, bensì un puro e robusto *Stream Processor*. Ereditiamo i payload OTLP dall'**OpenTelemetry Collector** (che usa `kafkaexporter` per il dump). La scelta architetturale per il broker ricade su **Redpanda**: essendo 100% `Kafka-API compatible`, è invisibile lato codice sorgente (trasparenza totale in caso di rotazione su Apache Kafka aziendale), ma - essendo privo della zavorra JVM/Zookeeper - l'avvio è sub-secondo. Ciò lo rende l'arma letale perfetta per la rapidità assoluta nei `Testcontainers` per il TDD locale.
- **Fast-Data Caching (Redis):** Integrato per eseguire deduplicazione asincrona ad alta velocità. Lavora come Rate Limiter per consolidare milioni di segnali in "Anomalie" senza lockare il tier relazionale.
- **Relational Persistent Storage:** PostgreSQL (Spring Data JDBC) per la persistenza formale degli stati d'escalation dei *Problem*. Mantiene assoluto controllo sulle query proiettandoci sui `Java Record`.
- **Centralized Configuration (Spring Cloud Config Server):** Tutti i micro-servizi di Aegis-SRE devono ricevere la propria configurazione runtime da un'istanza centralizzata di **Spring Cloud Config Server**, il cui backend è un repository Git dedicato. Questo garantisce tracciabilità assoluta delle variazioni (ogni modifica di config è un commit), rollback istantaneo e coerenza cross-service senza mai ricompilare o ridistribuire i JAR. Il Config Server stesso è incluso nel `docker-compose` di sviluppo per la completa riproducibilità locale.
- **GitOps Agent SDK (GitHub/GitLab Client):** Implementazione di librerie client native (es. `github-api`) per permettere al Code Co-Pilot di clonare repository, generare branch, eseguire push e sottomettere programmaticamente la **Draft PR** chiudendo il ciclo Zero-Trust nel Version Control.
- **Multi-Agent Orchestration (Buy vs Build):** Scelta dominata dal realismo aziendale. **Spring AI** verrà usato *esclusivamente* per governare lo "SRE Agent" in logica Stateless (il set di istruzioni per interrogare Neo4j via Function Calling ed emettere il Triage/Handover Brief in formato DTO Java). Al contrario, **non** si svilupperà da zero il "Code Co-Pilot Agent". La scrittura fisica del codice, il loop di compilazione e la gestione del branch Git verranno delegate (tramite sub-processing / CLI) a tool allo stato dell'arte come **Claude Code** o **Aider**. Il sistema Java invocherà l'agent di terze parti nella Sandbox passandogli in standard input l'Handover Brief, risparmiando migliaia di ore di sviluppo per un agente altrimenti inferiore, e demandalndogli le tutele di *Data Sovereignty* già negoziate dal provider.
- **Observability SDK & Sandbox E2E:** Adozione fluente dei `Testcontainers` (Container No-Mock Policy) per gli integration test e dipendenza dell'SDK OTel (`opentelemetry-proto`) solo ed unicamente per decodificare in background i byte array estratti da Redpanda.
- **Self-Observability (The "Ouroboros" Pattern):** "Chi controlla l'osservatore?". L'architettura adotterà **Micrometer Tracing**, esportando nativamente metriche e tracce via OTLP. Aegis-SRE invierà la propria telemetria (Token Budget esauriti, lag sui topic Redpanda, errori di esecuzione) al proprio stesso OTel Collector. Con estrema eleganza progettuale, **Aegis monitorerà e decodificherà se stesso come parte organica del sistema**.
- **Database Schema Evolution / Versioning:** Il versionamento degli schemi DDL è irrevocabile. Verrà impiegato **Flyway** per tracciare asincronicamente l'evoluzione di PostgreSQL, bilanciato da **Neo4j-Migrations** per le transizioni sul Database a Grafo. Nessuna operazione manuale sul cluster DB è ammessa.
- **LLM Privacy & Data Sovereignty:** A salvaguardia della Top-Secretness Enterprise (Codice sorgente e log traccianti), lo strato Spring AI comunicherà esclusivamente con modelli schermati (es. `Azure OpenAI` sotto VNet, o farm *self-hosted* come `Ollama / vLLM`), neutralizzando lo spauracchio della Data Exfiltration.

---

## 2. The "Assess & Train" Ring (Irrinunciabili per UVP)
Quattto il team possiede già un formidabile know-how (Spring AI, OTel, containerizzazione esoterica), l'**unico reale e focalizzato Skill Gap** che separa l'idea dal valore si concentra nel Graph Computing, minimizzando il rischio aziendale di setup.

- **Graph Topology Engine (Neo4j Standalone):** 
  L'approccio scelto sposa l'architettura **Evolutiva**. Escludendo l'over-engineering, le fondamenta partono dall'immagine Docker sterile **Neo4j Community Edition** (o equivalenti managed single-node). Assorbendo il carico devops a zero, il focus esclusivo del team sarà padroneggiare il linguaggio analitico **Cypher**, essenziale per istruire le logiche di *Blast Radius* e mappare con precisione millimetrica l'albero delle Topologie di Rete in caso di crash a cascata. La complessa scienza dell'High Availability (Raft Consensus, multi-regional replication) prenderà corpo, logicamente e finanziariamente, solo su conclamato scale-out di produzione.
