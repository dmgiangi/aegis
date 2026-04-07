# Aegis-SRE: Development Methodologies & Automation Guidelines

> Language status: this canonical strategy document is temporarily maintained in Italian under the repository language policy defined in `.codex/rules/language-and-docs.md`.

Questo documento stabilisce le regole d'ingaggio per la scrittura, il testing e l'accettazione del codice sorgente. È stato concepito specificamente per rendere il progetto **AIOps-Ready**, permettendo alle pipeline AI (es. Claude Code o Agent custom) di operare autonomamente nello stack Java 25 / Spring Boot 4 garantendo un livello di affidabilità "Zero-Defects".

---

## 1. Zero-Trust Coding & TDD Obbligatorio
Gli Agenti Autonomi che sviluppano le User Stories su questo repository operano in un framework "Zero-Trust". Il codice generato non è accettato sulla base dell'eloquenza del prompt, ma sulla prova oggettiva di esecuzione.
- **Test-Driven AI:** Per ogni feature richiesta, l'AI deve generare la classe di Test corrispondente PRIMA o INSIEME al codice applicativo. 
- **Compilation Gate & Static Analysis:** Il codice che non supererà un `mvn clean install` al primo colpo provocherà il rigetto del feedback loop. Il phase di build include implicitamente l'esecuzione "verde" di **SpotBugs**: i pattern fallaci (null pointers a runtime, code smells bloccanti) devono essere intercettati staticamente alla radice in mancanza di suite SAST licenziate.
- **Dignità e "Behavior Under Test":** Il test non è una mera caccia alla copertura percentuale. Ogni metodo di test deve essere dedicato a testare un comportamento specifico (BDD-style) e **deve obbligatoriamente** contenere un commento Javadoc/strutturale che ne definisce univocamente il `Behavior Under Test`.
- **Esaustività del Fallimento:** Si vieta rigidamente il focus sul solo "Happy Path". L'AI deve stressare le Boundary Conditions e simulare intenzionalmente i fallimenti (Network Timeout, Invalid Payload, Graceful Exit) per validare la solidità architetturale.

## 2. Piramide dell'Ambiente di Testing e (No-Mock Policy)
L'architettura impone una tripartizione draconiana e aborrisce la "falsa sicurezza" dei mock infrastrutturali ai livelli superiori:

### A. Livello 1: Unit Testing
- Limitato alla validazione della complessa logica matematica o algoritmica all'interno dei layer puri (es. `SlaEscalationPolicy`, `TopologyDepthPolicy`) usando `JUnit 5`. Permesso l'uso di mock (`Mockito`) unicamente per astrarre porte logiche verso strati superiori.

### B. Livello 2: Integration Testing (No-Mock Policy)
- Quando le Entità parlano col mondo esterno. È imperativo **non** usare `@MockBean` per Database (JGraphT/Neo4j), code o protocolli OTel.
- **Testcontainers come Unico Standard:** Ogni integration test deve auto-istanziare i propri dipartimenti fisici usando `Testcontainers`. L'AI Code-Gen deve usare Testcontainers per simulare Database Locali o WireMock per API REST esterne.

### C. Livello 3: End-To-End (E2E) Olistico e Chaotic Testing
- Una suite fisicamente e logicamente disaccoppiata dai repository dei singoli task/micro-servizi.
- Richiede un "Full Environment Bootstrap" pilotato via `docker-compose`. I test E2E devono necessariamente supportare rudimenti di **Chaos Engineering** (tramite `Toxiproxy` containerizzato). La solidità del sistema va testata asportando connessioni simulando blackout parziali ed esigendo metriche di limitazione del danno (Circuit Breaking, Back-Pressure).
- Qualora l'AI o l'ingegnere debba aggiungere un componente di rete fisica a sistema, questo deve essere censito nel compose.

## 3. Definition of Done (Acceptance Criteria per Auto-Generation)
Affinché una User Story generata dall'AI si consideri completa (Draft PR pronta per l'umano), deve superare **tutti e sei** i seguenti step in sequenza obbligatoria:

### Step 1: Unit Testing
- Le logiche algoritmiche pure del componente (Aggregate Roots, Policy, Mappers) devono essere validate con `JUnit 5`. Copertura minima **85%** su questi layer. Ogni test espone un `Behavior Under Test` come commento Javadoc obbligatorio.

### Step 2: Integration Testing (No-Mock Policy)
- Le interazioni del componente con sistemi esterni (Neo4j, Postgres, Redis, Redpanda) devono essere validate con `Testcontainers`. Nessun `@MockBean` sull'infrastruttura fisica. Devono coprire sia gli happy-path che i failure-path (timeout, connessione rifiutata, payload malformato).

### Step 3: Integrazione nel Docker Compose di Sviluppo
- Il nuovo componente (o la sua dipendenza infrastrutturale) deve essere dichiarato e funzionante nel file `docker-compose.yml` locale del progetto. La suite `docker compose up` deve risultare verde e il componente raggiungibile prima di procedere.

### Step 4: E2E Test
- La suite E2E olistica (disaccoppiata dai singoli servizi) esegue un bootstrap completo dell'ambiente via `docker-compose` e verifica il comportamento del sistema end-to-end includendo il nuovo componente. Deve includere almeno uno scenario di Chaos Engineering rilevante (simulazione rete tagliata o dipendenza assente via Toxiproxy).

### Step 5: Integrazione nel Sistema di Monitoring (Compose)
- Il componente deve pubblicare le sue metriche, log e tracce verso l'**OTel Collector** locale dichiarato nel Compose. La verifica consiste nel confermare la presenza dei dati nel backend di osservabilità locale (Grafana).

### Step 6: Validazione Dashboard Grafana
- Almeno una panel Grafana (Trace, Log o Metric) deve evidenziare il comportamento del nuovo componente. Questo impedisce la consegna di componenti architetturalmente "ciechi" alla piattaforma di monitoraggio.

### A. Code Quality & Standards
- Sviluppo in Java nativo moderno (no boilerplate legacy). 
- **Immutability by Default:** I modelli logici (Aggregate, DTO, Eventi) devono essere scritti come `Java Record` o classi a campi `final`. È imperativo il divieto di riassegnare variabili a runtime. Le marginali eccezioni derivate da ottimizzazioni prestazionali (GC-overhead) necessitano di stringente documentazione del codice a motivazione della falla.
- **Determinismo delle Dipendenze:** L'Agent AI ha il divieto assoluto di allocare numeri di versione fluttuanti o librerie allucinate ai file `pom.xml`. Ogni strumento annesso deve dipendere da Bill of Materials (`BOM`) pre-impostati centralmente per arginare conflitti Supply-Chain.
- Nessun log invasivo: uso esclusivo delle astrazioni di Logging strutturato (es. SLF4J / Logback) con chiari livelli (TRACE, DEBUG, INFO).
- Classi di dominio 100% "Framework-Agnostic", estraniando le annotazioni Spring Boot relegate ai layer d'ingresso o persistenza.

---

## 4. Stack di Osservabilità Locale (Development Environment)
Ogni sviluppatore e ogni pipeline di auto-generazione AI opera su un ambiente locale dotato di pieno stack osservabilità, **identico concettualmente** a quello di produzione. Non esistono componenti "blind" nel dev loop.

L'infrastruttura di osservabilità locale è dichiarata nel `docker-compose.yml` e include:

- **OpenTelemetry Collector:** Riceve le segnalazioni OTLP (gRPC o HTTP) da tutti i servizi Aegis (incluso Aegis stesso, via *Ouroboros Pattern*) e le fa transitare verso i backend appropriati.
- **Traces → Tempo:** Backend di tracciamento distribuito (Grafana Tempo). Ogni richiesta elaborata da Aegis è navigabile come span waterfall.
- **Logs → Loki:** Aggregatore di log strutturati (Grafana Loki). I log SLF4J/Logback convergono qui con labeling automatico.
- **Metrics → Prometheus:** Grafana Prometheus scrapa i Micrometer endpoints (`/actuator/prometheus`) di ogni servizio per costruire le time-series.
- **Dashboard → Grafana:** Unico punto di osservazione visivo. Deve esporre almeno: latenza di processing dei Topic Kafka, stato della State Machine dei Problem (OPEN/SILENT/RESOLVED), Token Budget AI esaurito, lag dei Consumer.

---
*L'Agent AI incaricato di eseguire una Story prenderà questo file come vincolo assoluto per i suoi loop operativi.*
