# Aegis-SRE: System Design & Product Requirements Document (PRD)

> Language status: this canonical strategy document is temporarily maintained in Italian under the repository language policy defined in `.codex/rules/language-and-docs.md`.

*Questo documento rappresenta la singola fonte di verità dell'architettura e delle scelte di design del progetto. Verrà iterativamente sfidato e aggiornato prima di essere dato in pasto all'LLM per la scomposizione in Epiche e Storie (Backlog).*

---

## 1. Visione di Prodotto e Obiettivo
**Aegis-SRE** è un Ingegnere Software/SRE Autonomo focalizzato su ambienti di produzione cloud-native.
A differenza dei classici tool di patching reattivo, Aegis-SRE ingerisce telemetria dalla produzione (OpenTelemetry), agisce analiticamente tramite GraphDB, e interviene proattivamente manipolando agnosticamente sia l'Infrastruttura (Kubernetes YAML) sia il Codice Sorgente Applicativo nativo tramite delegazione Multi-Agente.
*Obiettivo Carrier-side:* Dimostrare la capacità di ideare soluzioni architetturali di livello Principals/AIOps avvalendosi del rigorosissimo strato Java Enterprise in ottica Zero-Trust.

*(NOTA: Le restrizioni e le scelte sullo Stack Tecnologico, sui framework di simulazione e interfacce DB grafiche sono state estratte nel documento dedicato `aegis_tech_stack.md` per mantenere la purezza del dominio applicativo in questo documento.)*

## 3. Domain-Driven Design (DDD): Il Telemetry Stream Consumer
Abbandonando logiche fragili da "Web Server" ingordo, l'Ingresso di Aegis-SRE è un puro perimetro **Event-Driven**. Il sistema si interfaccia asincronamente ai battiti cardiaci del cluster iscrivendosi a cascata a un Broker di Eventi esterno (popolato dai *Collector OTel* in edge). Il consumo di flusso Big Data è demandato a due concertatori principali:

1. **TelemetryStreamConsumer:** È l'interfaccia architetturale (Aggregate Root) del percorso d'ingresso. Agendo in modalità *pull*, ha la responsabilità di proteggere l'engine consumando i payload raw di OpenTelemetry al proprio ritmo (Back-Pressure), instradandoli nella pipeline di valutazione e cristallizzandoli nella vera entità *Occorrenza* (se ammessi).
2. **IngestionPolicy:** L'approccio Enterprise sostituisce i vincoli di scarto hard-coded con Entità Configurabili. Sono le regole di dominio iniettate nel `TelemetryStreamConsumer` che calcolano la sentenza (DROP o ACCEPT).
   - *DynamicLatencyPolicy:* Il Trace raw viene interrogato contro un sistema P95 storico; solo deviazioni significative rispetto alla reference-baseline vengono passate.
   - *ErrorSeverityPolicy:* Applica whitelist o pesi specifici, evitando di droppare ciecamente i 4xx, ma trattenendo ad esempio i 429 (Too Many Requests) cruciali per valutazioni di Rate Limiting e disservizio a cascata.
   - *TopologyDepthPolicy:* Verifica la struttura del grafo nativo dello span. Le tracce orfane (depth < 1) sono droppate di default per concentrare l'AIOps su colli di bottiglia distribuiti, supportando override per ambiti Batch/CronJob.

Soltanto la traccia OTel che sopravvive inalterata alle `IngestionPolicy` viene promossa a **Occorrenza** e preparata per l'incanalamento topologico.

## 4. Domain-Driven Design (DDD): Gestione dello Stato e Correlazione
Il cuore di Aegis-SRE abbandona la banale logica per "Eventi" isolati adottando un Domain-Driven Design rigoroso basato sui Grafi, che fonde il flusso telemetrico col gestionale attraverso quattro entità gerarchiche:
1. **Occorrenze (Occurrences):** Il battito cardiaco grezzo (Log/Trace OTel immutabile). L'evento limitato transitorio.
2. **ChangeEvents (Mutazioni):** La consapevolezza delle azioni esterne (Deploy). A differenza dei tool vetusti, Aegis **non dipende da webhook asincroni fragili** delle CI/CD. Calcola deterministicamente le mutazioni estraendo in tempo reale il Delta della versione (CommitID) insito nei Resource Attributes di OpenTelemetry o nei manifesti Kubernetes osservati.
3. **Anomalie (Anomalies):** L'aggregazione logica delle Occorrenze ("Fingerprint", es.`Server + PatternErrore`). Molte occorrenze aggiornano la stessa Anomalia, bloccando alla radice la sovra-allerta.
4. **Problem (Aggregate Root):** La violazione sistemica tangibile. La transizione da Anomalia latente a Problema è interamente governata da una rigorosa **SLA Escalation Policy** (es. "Frequenza dell'anomalia > 100 hit/min" o "Impatta un Dominio Critico di Pagamento"). Superate le soglie, la policy innesca il vero `ProblemOpenedEvent`. L'entità Problem acquisisce in esclusiva una "Persistent State Machine" (`OPEN`, `SILENT`, `RESOLVED`), fondendo Anomalie plurime e i `ChangeEvent` indiziati in un perimetro d'impatto conclamato.

### Il Semantic Bridge: "Priority Chain" per il VCS Resolver
Per risolvere lo scollamento strutturale per cui OpenTelemetry ignora a quale Repository Git appartenga un dato microservizio, Aegis-SRE implementa nativamente un **VCS Identity Resolver**. Per garantire purezza architetturale deterministica (bandendo mappe statiche manuali e asincronie legacy), esso applica una short-chain di risoluzione:
- **Priority 1 (Runtime OTel Convention):** Se le pipeline aziendali iniettano `vcs.repository.url` nativamente come OTel Resource Attribute a build-time, il resolver predilige la traccia come fonte assoluta.
- **Priority 2 (GitOps K8s Annotations):** Se P1 fallisce, il resolver estrae le annotazioni `aegis.sre/repository` sui Pod/Deployments (ideale per stack puramente infrastrutturali).
*(Il sistema rifugge fallback statici: se un servizio manca di entrambe le priorità, viene etichettato come "Ignaro" e la sua classificazione strutturale viene appaltata al motore di Self-Healing e Compliance Autonoma della Sezione 8, costringendo i team all'adozione delle best-practice K8s).*

### Il CorrelationEngine: Multi-Context -> Singolo Problema
I colli di bottiglia applicativi generano "Effetti a cascata" distribuiti. Il Domain Service **`CorrelationEngine`** mappa l'intelaiatura topologico-temporale via un Graph Database astratto (pattern Port-Adapter interface, svincolato dal motore fisico di storage).
Tre regole di convergenza tracciano i problemi reali:
- **Correlazione di Trace (Deterministica):** Anomalie che condividono il blocco di `trace_id` OTel originano dal medesimo Request Flow e si fondono matematicamente.
- **Correlazione Topologica Spaziale (Blast Radius):** Un'anomalia "sintomo" scaturita nel perimetro dimensionale proxy (1-2 hop di dipendenza) di un'Anomalia root `OPEN`, ne viene asintoticamente assorbita.
- **Correlazione Causal-Change:** *L'ancoraggio causale umano.* Intercetta i vertici limite di classe **`ChangeEvent`**. Se pipeline CI, pull source o roll-out config emergono come vettori spaziotemporali allineati al break, il sistema li aggrega forzosamente nel nodo `Problem`.

All'invio formale dell'evento `ProblemOpenedEvent`, l'oggetto Problem racchiuderà le tracce corrotte, le identità dei codebase risolte dal *VCS Resolver* e il `ChangeEvent` limitrofo, offrendo all'AI lato Remediation una panoramica onnisciente derivata dai dati oggettivi.

### Auto-Resolution Policy (Chiusura del Ciclo in Zero-Trust)
La State Machine del `Problem` sancisce l'assolutismo automatizzato slegandosi dall'infrastruttura di Deploy. Lo stato è guidato puramente dai dati telemetrici in ingresso:
- Se il rate delle anomalie figlie si azzera per una finestra limitata (es. 10 minuti di "Cool-off", tipico dei post-deploy mitigativi), il dominio transisce il Problem in **`SILENT`**. 
- Qualora rigaudagnasse trazione, scatta in riacutizzazione (`OPEN`). Se invece si mantiene estraneo ai failure per un'intera Epoca Operativa (es. 24 ore), degrada allo stato terminale **`RESOLVED`** e viene storicizzato, liberando la memoria attiva.

## 5. Domain-Driven Design (DDD): L'AI Domain (Multi-Agent RemediationEngine)
Il `RemediationEngine` è il Bounded Context incapsulato dell'AI, evolutosi in **Multi-Agent System (MAS)** asincrono di delega strutturale:
1. **L'Agente Diagnostico (SRE / Analyst):** Riceve il `ProblemOpenedEvent`. Il suo arsenale investigativo si basa su un *Dynamic Toolset*. I tool core-native (query K8s, lettura Tracce OTel, interrogazione GraphDB) sono flaggabili on/off via configuration matrix. Soprattutto, l'Agente funge nativamente da **Model Context Protocol (MCP) Client**. Le grandi Enterprise possono estendere l'AIOps semplicemente ergendo un MCP Server proprietario: Aegis-SRE assorbirà "a caldo" i tool aziendali (es. query a Oracle e tool ITIL custom) senza mai ricompilare il Domain. Terminata la ReAct, sigilla l'RCA in un rigoroso *Issue Prompt*.
*(Triage Terminale Espressivo: Se la RCA constata un'implosione terza incorreggibile da codice, es. blackout regionale AWS DNS, la diagonostica eviscera il Loop: sopprime il subentro dell'Agente Sviluppatore e inoltra puramente l'Alerting logico all'umano).*
2. **L'Agente Sviluppatore (Code Co-Pilot):** LLM separato operante entro container isolato. Riceve il Prompt RCA, ispeziona file per file, altera il codice nativo e tenta una dry-run suite limitata e compilazione entro sandbox effimere. In caso di trionfo spinge orgogliosamente in origin aprendo una **Draft Pull Request (Git MR)**.

### Information Distillation Protocol (Gestione del Token Window)
Per evitare il sovraccarico cognitivo e i costi esorbitanti legati alla manipolazione di log mastodontici ("Lost in the Middle"), i due agenti comunicano tramite un "Handover Brief" tipizzato (Markdown Header). 
L'Agente Diagnostico si impone di trattenere l'intera chat history/log escludendoli dal passaggio consegne. Filtra il dominio passando all'operaio esclusivamente i **Puntatori Investigativi** (es. *Coordinate Git*, *Percorso Relativo del file incriminato*, *Intervallo puntuale delle righe lette nei log*).
L'Agente Sviluppatore inizializza la sua elaborazione in isolamento (zero token pregressi), assimila l'Handover Brief, ed usa i propri tool (API VCS via Semantic Bridge) per scaricare selettivamente il solo sorgente indicato. Questo estirpa le allucinazioni per ingordigia logica assicurando un patching chirurgico.

### ReAct Cognitive Budgeting & Graceful Exit
Per prevenire le allucinazioni cicliche (infinite loops), il `RemediationEngine` rigetta logiche rudimentali (es. `max_steps=10`) adottando un **Cognitive Budget**. Ogni ticket incidentale ottiene un budget API (es. $2.00 per un minor bug, budget "Approva Sforamento" per un down in Homepage).
Se le indagini sono sterili e il budget raggiunge la soglia critica, l'Agente Diagnostico non lancia una banale e distruttiva Exception perdendo tutto il contesto. Viene forzata un'ultima **Graceful Exit Iteration** (System Prompt Override) che intima all'LLM: *"Hai esaurito il budget. Elenca i tool usati, i vicoli ciechi esplorati e la tua migliore teoria non dimostrata"*. Questo garantisce che il ROI dei centinaia di token spesi si solidifichi in una base d'indagine straordinaria per il subentro dell'SRE umano.

*Fragilità d'esecuzione logica (Failure Scenario):* Qualora l'Agente Sviluppatore inneschi falle d'integrità del codebase (es. 3 fallimenti continui di unit test su fix approvati), il Loop eviterà il disastro emettendo un `RemediationProposalFailedEvent`. Il modulo abolirà l'apertura della Draft PR, limitandosi ad esporre l'inestimabile referto RCA dell'Agente Diagnostico all'EscalationGateway.

## 6. Domain-Driven Design (DDD): L'Human-Interaction Domain (EscalationGateway)
L'`EscalationGateway` agisce da scudo (Adapter) terminale tra l'engine deterministico Aegis-SRE e le interfacce umane di ChatOps & Incident Management. Maturando l'assolutismo della politica Zero-Trust, il dominio **elimina il concetto obsoleto di ExecutionEngine separato**: il sistema accetta che la convalida nativa su sandbox avvenga all'interno del Core AI, e cede la responsabilità esecutiva terminale alle piattaforme aziendali ospitanti (GitHub e stack di Continuous Delivery).
Le interazioni asincrone sono:
- **Reject & Redirect:** Il dev contesta l'allucinazione sul tool di Chat. Il feedback riavvierà il loop del `RemediationEngine` (Code Co-Pilot), imponendogli una rielaborazione locale con test prima della nuova sottomissione.
- **Imperative Action Copy (Zero-Trust Assoluto):** Per azioni non codificabili in GitOps, a video viene fornita soltanto la raw string shell certificata `kubectl rollout restart X`, da incollare materialmente al terminale.
- **GitOps Handoff & Smart CI Hook:** L'AI non "promuove" PR, ma apre una normale PR. Per evitare di svegliare l'umano su bad-code, l'EscalationGateway pende sull'ascolto delle Webhook API Status (*es. GitHub Checks*). Il bottone d'ingaggio scatterà **esclusivamente se** i test dell'infrastruttura Cloud remota sono verdi. A quel punto l'umano aprirà GitHub e cliccherà autonomamente "Merge". La pipeline CD dell'azienda chiuderà l'anomalia alle spalle di Aegis.

## 7. Proactive Compliance: L'Onboarding Autonomo (Continuous Discovery)
Nelle grandi realtà Enterprise, l'adeguamento delle pipeline CI/CD per esporre la telemetria ideale a 500+ microservizi richiede mesi. Aegis-SRE rigetta l'approccio reattivo ("Aspettare un incidente per scoprire il mapping VCS mancante") in favore di un agentismo proattivo di "Configuration Healing".
- **Discovery in Background:** Un loop di guardia osserva i carichi in esecuzione nel cluster. Se intercetta un Deployment K8s "orfano" (sprovvisto di metadati OTel, annotazioni GitOps e non risolvibile dalla VCS Priority Chain), dichiara immediatamente una violazione di SRE Compliance.
- **L'Assenza come Problema Attivo:** La violazione di misconfiguration è formalmente iniettata nel sistema come un `ProblemOpenedEvent` a gravità bassa. 
- **Risoluzione Propositiva:** Il `RemediationEngine` esce dal letargo per elaborare un problema non di codice, ma di architettura. Usando gli OCI Registry Metadata o pattern testuali, individua la vera Git Repository orfana. Dopodichè, istanzia una *Proposal* presentata dall'`EscalationGateway` all'uomo (su Slack / Jira): *"Ho individuato 'payment-legacy' privo di metadati. Se subisse un outage sarei cieco. Vuoi che apra una Pull Request nel tuo branch Infrastructure-as-code per iniettargli l'annotazione corretta?"*.
Questo meccanismo innalza Aegis-SRE a uno standard di auto-mantenimento assoluto, costringendo i team di prodotto alla compliance architetturale senza mai restare in ostaggio del "Cold Start".
