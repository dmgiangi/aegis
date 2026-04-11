# **Ingress Subsystem Dual-Fabric Architecture Evaluation**

## **1\. What is Already Strong and Should Likely Be Preserved**

The ongoing evolution of the ingress subsystem marks a necessary maturation in the handling of high-cardinality observability data. Moving away from monolithic consumer models toward a decoupled, highly granular processing pipeline demonstrates a clear alignment with modern distributed systems principles. The proposing team has successfully identified a set of core domain concepts that act as the foundational language of the system. Preserving TelemetrySignal, ObservedEpisode, ObservedTopologySlice, TopologyFocus, and SignalSignature establishes a robust, immutable semantic layer that effectively insulates the domain logic from the underlying transport mechanics.

The introduction of the ObservableSignalCandidate concept acts as a highly effective conceptual bridge. By recognizing that an admitted TelemetrySignal does not immediately equate to an actionable insight or an ObservedEpisode, the architecture correctly models the transitional state of observability data. The candidate concept formalizes the intermediate phase during which a signal is evaluated, expanded, and eventually materialized. This prevents the premature binding of raw data to operational conclusions, which is a common failure mode in legacy telemetry systems.

Furthermore, the strategic shift toward decoupling the lifecycle of the *candidate* from the lifecycle of the *supporting context* represents an architectural breakthrough for this specific bounded context. The presumption that supporting channels may contain lightweight locators (SupportingSignalLocator) referencing a single retained TelemetrySignal directly targets the most persistent pitfall in event-driven observability: explosive payload duplication.1 When multiple downstream candidate pipelines require the same underlying telemetry context to finalize an ObservedEpisode, duplicating the multi-kilobyte JSON or Protobuf payload across multiple bounded channels quickly exhausts broker memory, saturates network bandwidth, and leads to severe cascading backpressure.3 By standardizing on a single-retained-payload and multi-locator model, the system fundamentally caps its internal data amplification factor, translating to massive savings in infrastructure costs and operational overhead.4

The commitment to a capability-driven, infrastructure-agnostic domain must remain absolute. The domain must strictly dictate the required behaviors—such as deterministic channel routing, bounded retention, ordered retrieval, and backpressure resilience—while aggressively delegating the implementation of these commodity concerns to external, purpose-built platforms.3 This ensures that the observational domain remains pure and focused on telemetry semantics rather than partition management or data synchronization.

## **2\. Why the Narrowed Comparison is Valid**

The decision to narrow the architectural evaluation exclusively to Family A (Single Streaming Fabric) and Family B (Stream \+ Ephemeral Queryable Data Lake) reflects a deep understanding of modern distributed data streaming at scale. Broad architecture families relying on monolithic consumer-orchestrators or fully custom actor systems have been structurally obsoleted by the massive throughput demands of contemporary observability.6 Custom actor systems inevitably force engineering teams to reimplement complex distributed consensus algorithms, partition management, and network backpressure mechanics—problems that dedicated infrastructure platforms have already solved through years of open-source hardening.5

Furthermore, abandoning a pure "routing-key-first" model acknowledges the reality of high-cardinality telemetry.8 A strict routing-key approach forces the system to foresee all potential query patterns and correlations at the exact point of ingress. Observability data, by its very nature, requires contextual expansion based on dynamic, often unpredictable correlations encapsulated by the TopologyFocus. Because a single telemetry event might be relevant to multiple disjointed topological slices, pre-routing massive payloads to every conceivable destination is architecturally unsustainable.

The narrowed comparison recognizes that the system fundamentally faces two distinct operational physics that must be managed:

1. **A Flow Fabric:** This paradigm requires high-throughput sequential writes, strict temporal ordering within partitions, zero-data-loss buffering during downstream outages, and consumer-driven backpressure management.3 It manages the workflow and lifecycle of the ObservableSignalCandidate.  
2. **An Ephemeral Queryable Context Fabric:** This paradigm requires high-throughput random access (point-lookups), extreme concurrency, immediate consistency after write, and the automatic expiration of data (Time-To-Live) to prevent unbounded storage growth.9 It manages the raw state of the TelemetrySignal.

Attempting to force both physics into a single technological paradigm (Family A) versus separating them into purpose-built, optimized layers (Family B) is the definitive architectural question for the ingress subsystem.

## **3\. Evaluation of Family A: Single Streaming Fabric**

Family A posits that a single streaming platform (e.g., Apache Kafka or Apache Pulsar) can serve seamlessly as both the flow fabric for motion and buffering, and the contextual fabric for bounded retrieval. In this model, candidate convergence, work distribution, backpressure, and the retention of supporting telemetry all reside within the distributed log.

### **Mechanics of Contextual Retrieval in a Single Fabric**

To satisfy the requirement for bounded contextual retrieval during the CandidateExpansion phase, a Single Streaming Fabric must rely on materialized state stores. In the Apache Kafka ecosystem, this is natively achieved via Kafka Streams and the Interactive Queries v2 (IQv2) API.12 The streaming application processes the raw TelemetrySignal topic and materializes a view into a local embedded database, typically RocksDB.14 When a candidate pipeline requires supporting context to construct an ObservedEpisode, it queries this distributed state store using point-lookup semantics.16

In the Apache Pulsar ecosystem, a similar single-fabric querying capability is approximated using Pulsar SQL, which utilizes the Trino distributed query engine to execute SQL statements directly against the underlying BookKeeper storage segments.17

### **Strengths of the Single Streaming Fabric**

The primary advantage of Family A is the significant reduction in external moving parts and operational infrastructure. By utilizing the streaming fabric as the ultimate source of truth for both motion and state, there is no secondary database to provision, monitor, secure, or upgrade. Consistency models are strictly linear and temporally bound. Because the materialized state store is a direct, ordered projection of the event log, the candidate expansion logic can leverage precise watermarks to ensure that the supporting telemetry has been fully processed up to the exact temporal boundary of the candidate trigger.6 This natively prevents race conditions where a candidate attempts to expand a context that has not yet materialized.

### **Critical Weaknesses and Operational Costs**

Despite its unified operational appeal, Family A imposes severe semantic and performance costs when applied specifically to high-cardinality observability ingress. These costs directly threaten the sustainability of the system under heavy load.

1. **State Rebuild Penalties and Partition Coupling:** State stores in stream processing frameworks are partitioned across application instances. If a processing node fails, the replacement node must rebuild its local RocksDB state from an underlying compacted changelog topic before it can begin serving Interactive Queries.13 For a high-throughput observability platform holding minutes or hours of retained telemetry context, this rebuild time can stretch into hours, causing massive partition lag and effectively halting CandidateExpansion on the affected partitions.19 Furthermore, if a candidate requires context from a locator residing on a different partition, the framework must execute latent RPC calls across the network to query the sibling node.13  
2. **Write Amplification:** Retaining queryable state natively within a streaming fabric requires writing the payload to the primary ingestion topic, writing it into the local embedded RocksDB instance on the consumer, and writing it a third time to a compacted changelog topic within the broker to ensure fault tolerance.14 This effectively triples the disk I/O cost for every admitted TelemetrySignal, violating the goal of reducing data amplification.  
3. **Inadequate Point-Lookup Latency:** While Kafka Streams Interactive Queries can provide reasonable local lookups, Pulsar SQL (Trino) is fundamentally designed for analytical (OLAP) queries involving full table scans, joins, or large aggregations.20 It is not optimized for the ultra-low latency point-lookups required for real-time stream enrichment.17 Using a distributed SQL engine to fetch a single TelemetrySignal by its locator introduces completely unacceptable latency overheads for a high-velocity ingress pipeline.  
4. **High Cardinality "Hot Keys":** Operational observability context inherently involves massive, high-cardinality keyspaces. Streaming local state stores struggle significantly with keyspaces that exceed available memory (RAM), leading to heavy disk thrashing within the embedded key-value store, which violently degrades both reading and writing throughput.19

| Feature / Capability | Family A Assessment (Single Fabric) | Impact on Observational Ingress |
| :---- | :---- | :---- |
| **Locator-based Retrieval** | Emulable via Interactive Queries or SQL. | High latency, requires complex cross-node RPCs if data is not locally partitioned.13 |
| **Payload Duplication** | High. | Write amplification through changelogs and embedded DBs limits throughput.14 |
| **State Rebuilds** | Slow and blocking. | Node failures cause cascading lag while state is restored from compacted topics.19 |
| **TTL Expiration** | Complex. | Relies on log compaction or tombstone injection, which is resource-intensive.23 |

## **4\. Evaluation of Family B: Stream \+ Ephemeral Queryable Data Lake**

Family B strictly bifurcates the architecture based on operational physics. The streaming fabric strictly manages the motion, buffering, candidate convergence, and backpressure of ObservableSignalCandidate and SupportingSignalLocator messages.9 Concurrently, an external, highly optimized, short-lived database (the Ephemeral Queryable Context Lake) is used exclusively for the retention and selector-based retrieval of the raw TelemetrySignal payloads.25

### **Mechanics of the Claim-Check Pattern**

Family B achieves its efficiencies by natively implementing the Claim-Check (or Locator) integration pattern.1 Upon admission, the full TelemetrySignal payload is written directly to the Ephemeral Queryable Context Store. The store, or the ingress API, generates a unique key, URI, or ID—this becomes the SupportingSignalLocator.1 The streaming fabric then routes this microscopic locator through various multi-channel candidate pipelines instead of the full payload.1 When CandidateExpansion occurs deep within the processing topology, the processing node utilizes the locator to execute a highly targeted, sub-millisecond point-lookup against the Context Store to retrieve the supporting context just before materializing the ObservedEpisode.2

### **Strengths of the Dual-Fabric Approach**

1. **Total Elimination of Payload Duplication:** By storing the canonical payload precisely once in the context lake, multiple supporting channels can index, filter, and route the same event using lightweight locators.2 This drastically reduces the memory footprint, CPU serialization overhead, and network I/O of the streaming brokers, directly addressing the scaling limitations of observability platforms.  
2. **Decoupled Scaling:** The storage tier, optimized for random-access point-lookups and high-concurrency reads, scales completely independently of the streaming tier, which is optimized for sequential log appends.24  
3. **Stateless Stream Processing:** Because the stream processors act entirely on locators and remain stateless (or hold only tiny, transient time-window aggregations), a failed expansion node can be instantly replaced. The new node immediately begins processing locators and querying the central context store without waiting to replay gigabytes of historical changelog data.13  
4. **Native Bounded Retention:** Purpose-built NoSQL databases utilize highly efficient, native Time-To-Live (TTL) mechanisms to automatically expire data at the storage engine level.10 This perfectly aligns with the "short-lived" operational requirement of the context without requiring custom compaction jobs or manual deletion routines.

### **Critical Weaknesses and Operational Costs**

The primary weakness of Family B is the synchronization and consistency gap inherently created by utilizing two distinct storage fabrics.28 Writing to two distinct distributed systems introduces the persistent threat of race conditions and "ghost events".30 If a locator arrives in the streaming fabric and races ahead to the CandidateExpansion phase, but the database write is delayed due to network latency or partition consensus, the expansion logic will attempt to fetch a payload that does not yet exist.31

This necessitates the implementation of sophisticated asynchronous retry mechanisms, non-blocking wait patterns, and stringent error handling within the domain logic to bridge the eventual consistency window.33 Furthermore, managing two distinct distributed infrastructure stacks inevitably increases the overall operational surface area, requiring separate monitoring, backup, and tuning strategies.

| Feature / Capability | Family B Assessment (Dual Fabric) | Impact on Observational Ingress |
| :---- | :---- | :---- |
| **Locator-based Retrieval** | Natively supported. | Millisecond point-lookups independent of stream partitioning.2 |
| **Payload Duplication** | Eradicated. | Canonical payload stored once; infinite locators can exist in the stream.4 |
| **State Rebuilds** | None. | Stream processors are stateless; instant recovery upon node failure.5 |
| **TTL Expiration** | Native to data store. | Precise, infrastructure-managed eviction of expired telemetry.11 |

## **5\. Which Family is Stronger and Why**

**Family B (Stream \+ Ephemeral Queryable Data Lake) is decisively stronger for this bounded context.**

The tradeoffs are entirely resolved when evaluating the specific, unforgiving requirements of the ingress subsystem: massive telemetry ingestion, high-cardinality expansion, rapid TTL expiration, and bounded retrieval. The operational cost of managing two infrastructure stacks is vastly outweighed by the architectural stability gained: stateless stream processors, sub-millisecond candidate expansion, single-instance payload retention, and the complete elimination of partition rebalancing storms.

### **Why the Losing Family is Weaker**

Family A (Single Streaming Fabric) is significantly weaker because it forces an unnatural convergence of sequential log storage and random-access queryability, imposing a crushing semantic and operational cost.14

By relying on embedded local state stores (such as RocksDB in Kafka Streams) to satisfy contextual retrieval requirements, Family A tightly couples queryability to stream partition locality.13 In an observability domain where correlations (TopologyFocus) span across hosts, services, and traces, data required for expansion will rarely reside on the exact local partition processing the candidate. This forces the framework to execute complex, latent RPC calls between streaming nodes to fetch data, destroying throughput.13

Most critically, Family A fundamentally fails the requirement for multi-channel indexing without explosive payload duplication. Without an external context store serving as the canonical repository, placing a TelemetrySignal into multiple supporting channels requires physically writing the full payload into multiple Kafka partitions. This violates the core efficiency constraints of the current architectural direction. Multi-channel indexing using lightweight locators is only possible if a highly available, ultra-fast external data store exists to resolve those locators.2 In Family B, this capability becomes a net architectural win, allowing infinite routing flexibility with a flat storage footprint.

## **6\. Concrete Tool-Stack Recommendation Inside the Winning Family**

Having established Family B as the definitive architecture, the selection of the concrete tool stack must strictly optimize for high-cardinality topic management, sub-millisecond point-lookup latency, backpressure resilience, and zero-overhead TTL expiration.

### **The Streaming Fabric: Apache Pulsar**

Within the streaming ecosystem, the choice heavily favors **Apache Pulsar** over Apache Kafka for this specific domain.27

While Kafka provides exceptional throughput in monolithic, low-topic-count deployments, its architecture tightly couples compute and storage on the same broker.27 This design limits the number of partitions a Kafka cluster can sustain before ZooKeeper or KRaft metadata overhead severely degrades performance. In observability systems, high-cardinality telemetry often necessitates thousands or millions of distinct routing topics or bounded channels to segregate candidate streams.8

Apache Pulsar utilizes a multi-layered architecture, cleanly separating stateless compute (Brokers) from stateful storage (Apache BookKeeper nodes, or "bookies").27 This separation grants Pulsar native, zero-downtime scalability and the ability to manage millions of topics seamlessly without partition rebalancing penalties.36 Furthermore, Pulsar's segment-centric storage prevents the "partition hotspot" problem inherent in Kafka, ensuring that extremely high-volume ObservableSignalCandidate channels do not overwhelm the I/O of individual storage nodes.27

Crucially, Pulsar inherently supports flexible subscription modes (Exclusive, Shared, Failover, Key\_Shared) at the broker level.39 The Shared and Key\_Shared modes allow the domain to dynamically dictate work distribution and consumer scaling semantics across candidate branches without relying on external orchestrators or being strictly bound by partition counts, solving a major limitation of the Kafka consumer model.39

### **The Ephemeral Queryable Data Lake: ScyllaDB**

The proposing team identified a "Mongo-like" technology as a strong candidate for the ephemeral context store. However, rigorous benchmarking dictates that **ScyllaDB** is vastly superior to MongoDB for this specific operational profile.

The ephemeral context store must absorb a massive, relentless influx of TelemetrySignal writes while simultaneously serving high-concurrency, point-lookup reads initiated by SupportingSignalLocator expansion logic. MongoDB utilizes a background thread that runs approximately once every 60 seconds to scan indexes and purge expired TTL documents.23 Under the extreme write load of telemetry ingress, MongoDB's background TTL thread causes severe I/O spikes, locking contention, and performance degradation, leading to unacceptable tail latencies.10 Furthermore, MongoDB scales poorly horizontally, suffering from complex primary-secondary replica set limitations and inefficient memory management.42

ScyllaDB is a wide-column NoSQL database written in C++ that acts as a drop-in, ultra-performant replacement for Apache Cassandra.43 ScyllaDB dominates MongoDB in this bounded context:

* **Throughput & Latency:** In sensor/telemetry workloads (90% writes, 10% reads), ScyllaDB provides up to 19x higher throughput and 68x lower update latency than MongoDB.44 ScyllaDB consistently delivers predictable single-digit millisecond P99 latencies, which is critical for preventing bottlenecks during candidate expansion.42  
* **TTL Architecture:** Unlike MongoDB's background deletion thread, ScyllaDB handles TTL naturally and efficiently within its Log-Structured Merge-tree (LSM) compaction process.43 Expired data is simply tombstoned and ignored during reads, resulting in virtually zero performance degradation as short-lived context expires.  
* **Cost Efficiency:** ScyllaDB provides 6 to 11 times more operations per dollar than MongoDB Atlas in high-throughput environments, maximizing infrastructure ROI.46  
* **Versus Redis:** While Redis offers comparable sub-millisecond latency, it is an in-memory database. Using expensive RAM to store gigabytes or terabytes of ephemeral observability context is financially prohibitive. ScyllaDB achieves near-memory latency while storing data durably on significantly cheaper NVMe SSDs.48

### **The Long-Term Implementation Stack**

The optimal, Java-first implementation stack for the mature architecture consists of:

| Component | Technology | Primary Role in the Dual-Fabric Model |
| :---- | :---- | :---- |
| **Streaming Flow Fabric** | **Apache Pulsar** | Routes ObservableSignalCandidate and SupportingSignalLocator. Handles persistent buffering, backpressure, and Key\_Shared work distribution.27 |
| **Ephemeral Context Lake** | **ScyllaDB** | Retains canonical TelemetrySignal payloads. Handles native LSM-tree TTL expiration and sub-millisecond point-lookups.44 |
| **Stream Processing API** | **Apache Flink (Java API)** | Consumes locators from Pulsar, executes concurrent Async I/O queries to ScyllaDB, and materializes the ObservedEpisode.33 |

Apache Flink seamlessly integrates with Pulsar for stateful routing and utilizes advanced Async I/O operators to execute non-blocking, highly parallel claim-check point-lookups against ScyllaDB.33 This allows the application to achieve massive throughput without blocking JVM threads while waiting for database responses.

## **7\. Minimal Viable V1 Stack Inside the Winning Family**

To validate the architecture without inheriting the operational complexity of distributed Flink clusters and multi-node database deployments, the smallest viable V1 stack can be aggressively streamlined while remaining entirely compatible with the long-term vision.

1. **Pulsar Standalone:** Apache Pulsar provides an official standalone Docker image that bundles the Broker, BookKeeper, and ZooKeeper components into a single lightweight JVM process.53 This requires minimal RAM (under 4GB) and can be managed via a simple docker-compose stack for local or staging environments.53  
2. **ScyllaDB Single-Node:** ScyllaDB can be run via an official Docker image in a single-node configuration. Even on a single node without a cluster topology, its shared-nothing, core-per-thread architecture drastically outperforms equivalent relational or document stores, providing a highly accurate representation of production latency.11  
3. **Java Reactive Microservices (Project Reactor):** Instead of deploying Apache Flink for V1, the domain logic can be implemented as lightweight Spring Boot microservices utilizing **Project Reactor** (Reactor Netty).7 Project Reactor provides native reactive streams and backpressure handling across JVM boundaries 5 and supports non-blocking asynchronous calls to the ScyllaDB Java driver.

This V1 stack allows the engineering team to prove the locator pattern, the multi-channel routing semantics, and the dual-fabric consistency model entirely in Java before introducing the operational weight of a heavy stream processing framework like Flink.

## **8\. Main Failure Modes and Tradeoffs**

While Family B (Pulsar \+ ScyllaDB) is exceptionally performant, the deliberate separation of state and motion introduces distinct failure modes and consistency challenges that must be explicitly managed within the Java domain.

### **The Race Condition (Read-Before-Write Anomaly)**

The most critical failure mode in a dual-fabric architecture utilizing the Claim-Check pattern is the race condition.29 When a TelemetrySignal enters the ingress API, its full payload must be written to ScyllaDB, and its locator must be pushed to Pulsar. If the lightweight locator travels through the Pulsar fabric faster than the ScyllaDB cluster can replicate or commit the payload, the downstream CandidateExpansion logic will query ScyllaDB and receive a "Not Found" error.30

**Mitigation:** The consistency model between the stream and the store is *eventual consistency*.56 To handle this, the architecture must adopt an **asynchronous retry pattern with exponential backoff**. In the Java/Flink implementation, this is handled via AsyncRetryStrategies.34 When the Flink operator encounters a missing payload during expansion, it does not fail the stream or drop the candidate; it yields the thread and schedules a retry after a short delay (e.g., 50ms).33 Because the context is ephemeral but highly available, the data will materialize in ScyllaDB momentarily, allowing the expansion to succeed without data loss.

### **Synchronization and The Dual-Write Problem**

Attempting to write to Pulsar and ScyllaDB simultaneously directly from the edge API introduces the classic "dual-write problem".28 If the Pulsar write succeeds but the ScyllaDB write fails due to a network partition, the system emits a "ghost locator" that permanently points to non-existent context.30

**Mitigation:** The architecture must strictly avoid synchronous dual-writes. Because ScyllaDB does not support the multi-table ACID transactions required for the classic Transactional Outbox pattern 58, the system must utilize the **Listen-to-Yourself** (or Stream-First) pattern.57

1. The Ingress API writes the full TelemetrySignal to a raw, short-retention ingestion topic in Pulsar.  
2. A dedicated, highly parallel consumer group (the materializer) reads this topic, writes the payload durably to ScyllaDB, and *only upon successful database acknowledgement* emits the SupportingSignalLocator to the downstream bounded candidate channels. This guarantees that no locator enters the candidate pipelines until the data is safely secured, providing a highly reliable synchronization model without requiring distributed locks.57

### **Backpressure Propagation and OOM Prevention**

If ScyllaDB experiences degraded performance (e.g., during a major hardware failure or cluster topology change), the write latencies to the context lake will increase. In a poorly designed synchronous system, this causes Flink or Reactor buffers to overflow, leading to Out-Of-Memory (OOM) errors and application crashes.3

**Mitigation:** By utilizing Project Reactor or Apache Flink, backpressure is natively propagated up the processing stack.3 If ScyllaDB slows down, the Java async operators naturally decrease their consumption rate from Pulsar. Pulsar handles this seamlessly by accumulating the backlog durably within its BookKeeper tier, preventing memory exhaustion and ensuring no telemetry is dropped during the transient database degradation.5

### **Viability of Multi-Channel Indexing**

The proposed operational rule—*one canonical retained supporting payload instance, multiple bounded supporting-channel locator entries*—is highly viable and forms the crux of the architectural advantage. ScyllaDB easily sustains the high concurrency of multiple candidate channels querying the exact same primary key (locator) simultaneously.44 Because the locators passing through the Pulsar flow fabric are infinitesimally small (bytes) compared to the raw payloads (kilobytes), the system avoids explosive payload duplication entirely, ensuring multi-channel indexing remains a scalable architectural standard.2

## **9\. What Must Remain Domain-Owned vs Infrastructure-Owned**

To ensure the ingress subsystem remains capability-driven and insulated from vendor lock-in, the architectural contract between the Observational Domain and the Infrastructure must be rigorously enforced. Broker-specific and database-specific concepts must not bleed into the core Java domain representations.

### **Infrastructure-Owned Capabilities (Mandatory)**

The domain must remain blind to the explicit transport mechanics, relying on the infrastructure to fulfill these mandatory capabilities:

* **Bounded Retention (TTL):** The domain does not actively issue deletion commands. ScyllaDB must fully own the silent, efficient expiration of the TelemetrySignal payloads based on a configured time-to-live parameter at the table level.11  
* **Motion and Buffering:** Apache Pulsar must own the durably partitioned storage of messages in transit, ensuring zero data loss, managing consumer offset tracking, and facilitating topic routing.  
* **Backpressure Mechanics:** The infrastructure layer (Pulsar clients combined with Java Reactive Streams/Flink) must natively handle thread yielding, TCP window management, and network flow control when load spikes occur.5  
* **Deterministic Routing:** The transport layer is responsible for ensuring that messages with the identical routing key are delivered in a deterministic order, guaranteeing ordered evaluation where required.

(Note: Capabilities like tiered storage to S3 are considered merely convenient, offering cost optimizations for longer retention windows, but are not mandatory for the short-lived ephemeral context store.60)

### **Domain-Owned Capabilities**

The core boundary software architecture contract strictly dictates that the domain retains ownership over the business logic and the semantic lifecycle of the telemetry:

* **Locator Semantics:** The concept of the SupportingSignalLocator is a domain artifact. The domain defines what a locator looks like (e.g., a standardized JSON object containing a URI or hash) and how it is used to satisfy a TopologyFocus, even if the underlying string perfectly matches a ScyllaDB primary key.  
* **Expansion Rules:** The logic dictating *when* an ObservableSignalCandidate requires contextual expansion, and exactly *which* SupportingSignalLocator must be retrieved to satisfy that need, belongs entirely to the domain.  
* **Consistency Tolerance:** The domain owns the retry logic and SLA definitions. The domain dictates how many milliseconds or attempts a candidate expansion step will wait for a delayed locator to materialize in the context store before classifying the episode as degraded or anomalous.34  
* **Episode Materialization:** The transformation of a candidate and its newly resolved supporting context into a finalized ObservedEpisode remains purely domain logic, completely agnostic to the fact that the data originated from a dual-fabric transport model.

## **10\. Final Recommendation**

The dual-fabric direction is vastly stronger than a single-streaming-fabric model for the high-cardinality observability ingress subsystem. Attempting to force an ephemeral queryable context store into a sequential streaming platform results in massive write amplification, crippling state rebuild times, and inadequate point-lookup latencies, ultimately jeopardizing the stability of the platform.

**Recommendation:** The proposing team should definitively adopt **Family B: Stream \+ Ephemeral Queryable Data Lake**.

The strongest concrete tool stack within this family pairs **Apache Pulsar** as the high-throughput, horizontally scalable flow fabric with **ScyllaDB** as the ultra-low latency, TTL-optimized ephemeral context store. This architecture natively empowers the Claim-Check pattern, allowing the system to index supporting telemetry across an infinite number of bounded channels using lightweight locators, entirely eradicating the threat of explosive payload duplication.

By bridging these proven technologies with Java-based Reactive Streams or Apache Flink, the architecture effectively mitigates synchronization race conditions via asynchronous retries. Ultimately, this stack provides a highly resilient, backpressure-aware ingress pipeline capable of sustaining massive global scale while perfectly preserving the semantic integrity of the observational domain.

#### **Bibliografia**

1. Claim Check \- Confluent Developer, accesso eseguito il giorno aprile 12, 2026, [https://developer.confluent.io/patterns/event-processing/claim-check/](https://developer.confluent.io/patterns/event-processing/claim-check/)  
2. How to Build Claim Check Pattern \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-30-claim-check-pattern/view](https://oneuptime.com/blog/post/2026-01-30-claim-check-pattern/view)  
3. Backpressure Handling in Streaming Systems \- Conduktor, accesso eseguito il giorno aprile 12, 2026, [https://www.conduktor.io/glossary/backpressure-handling-in-streaming-systems](https://www.conduktor.io/glossary/backpressure-handling-in-streaming-systems)  
4. Streamlining distributed systems: claim-check pattern with Redpanda | Medium, accesso eseguito il giorno aprile 12, 2026, [https://redpanda-data.medium.com/streamlining-distributed-systems-claim-check-pattern-with-redpanda-93b4ddd59687](https://redpanda-data.medium.com/streamlining-distributed-systems-claim-check-pattern-with-redpanda-93b4ddd59687)  
5. Mastering Back Pressure in Reactive Distributed Systems \- DEV Community, accesso eseguito il giorno aprile 12, 2026, [https://dev.to/tutorialq/mastering-back-pressure-in-reactive-distributed-systems-37mk](https://dev.to/tutorialq/mastering-back-pressure-in-reactive-distributed-systems-37mk)  
6. Stream Processing Architecture: Patterns for Real-Time Data Systems \- Streamkap, accesso eseguito il giorno aprile 12, 2026, [https://streamkap.com/resources-and-guides/stream-processing-architecture](https://streamkap.com/resources-and-guides/stream-processing-architecture)  
7. Reactor 3 Reference Guide, accesso eseguito il giorno aprile 12, 2026, [https://projectreactor.io/docs/core/3.5.14-SNAPSHOT/reference](https://projectreactor.io/docs/core/3.5.14-SNAPSHOT/reference)  
8. Apache Kafka alternatives: comparison guide \- Redpanda, accesso eseguito il giorno aprile 12, 2026, [https://www.redpanda.com/guides/kafka-alternatives](https://www.redpanda.com/guides/kafka-alternatives)  
9. Why “Context Lake” Matters For Agentic AI \- Forrester, accesso eseguito il giorno aprile 12, 2026, [https://www.forrester.com/blogs/why-context-lake-matters-for-agentic-ai/](https://www.forrester.com/blogs/why-context-lake-matters-for-agentic-ai/)  
10. TTL Indexes \- Database Manual \- MongoDB Docs, accesso eseguito il giorno aprile 12, 2026, [https://www.mongodb.com/docs/manual/core/index-ttl/](https://www.mongodb.com/docs/manual/core/index-ttl/)  
11. NoSQL Benchmark: MongoDB vs ScyllaDB (Part II) \- benchANT, accesso eseguito il giorno aprile 12, 2026, [https://benchant.com/blog/mongodb-vs-scylladb-benchmark](https://benchant.com/blog/mongodb-vs-scylladb-benchmark)  
12. Kafka Streams Interactive Queries for Confluent Platform, accesso eseguito il giorno aprile 12, 2026, [https://docs.confluent.io/platform/current/streams/developer-guide/interactive-queries.html](https://docs.confluent.io/platform/current/streams/developer-guide/interactive-queries.html)  
13. Kafka Streams: The Complete Guide to Interactive Queries and Real-Time State Stores | by venkatesh wagh | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@venkateshwagh777/kafka-streams-guide-to-interactive-queries-and-real-time-state-stores-3b97dad1936f](https://medium.com/@venkateshwagh777/kafka-streams-guide-to-interactive-queries-and-real-time-state-stores-3b97dad1936f)  
14. Unifying Stream Processing and Interactive Queries in Apache Kafka \- Confluent, accesso eseguito il giorno aprile 12, 2026, [https://www.confluent.io/blog/unifying-stream-processing-and-interactive-queries-in-apache-kafka/](https://www.confluent.io/blog/unifying-stream-processing-and-interactive-queries-in-apache-kafka/)  
15. Harnessing Interactive Queries v2 in Kafka Streams: A Practical Guide to Queries and State Stores | by Ramin Gharib \- Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/bakdata/harnessing-interactive-queries-v2-in-kafka-streams-a-practical-guide-to-queries-and-state-stores-4585f1e53150](https://medium.com/bakdata/harnessing-interactive-queries-v2-in-kafka-streams-a-practical-guide-to-queries-and-state-stores-4585f1e53150)  
16. Interactive Queries \- Apache Kafka, accesso eseguito il giorno aprile 12, 2026, [https://kafka.apache.org/42/streams/developer-guide/interactive-queries/](https://kafka.apache.org/42/streams/developer-guide/interactive-queries/)  
17. Pulsar SQL Overview, accesso eseguito il giorno aprile 12, 2026, [https://pulsar.apache.org/docs/3.1.x/sql-overview/](https://pulsar.apache.org/docs/3.1.x/sql-overview/)  
18. How to Use Pulsar SQL Effectively, accesso eseguito il giorno aprile 12, 2026, [https://pulsar-neighborhood.io/articles/how-to-use-pulsar-sql-effectively/](https://pulsar-neighborhood.io/articles/how-to-use-pulsar-sql-effectively/)  
19. Are there limitations with using Kafka Streams' interactive queries in production?, accesso eseguito il giorno aprile 12, 2026, [https://stackoverflow.com/questions/71880676/are-there-limitations-with-using-kafka-streams-interactive-queries-in-productio](https://stackoverflow.com/questions/71880676/are-there-limitations-with-using-kafka-streams-interactive-queries-in-productio)  
20. PrestoDB vs PrestoSQL vs Trino \- Starburst, accesso eseguito il giorno aprile 12, 2026, [https://www.starburst.io/blog/prestodb-vs-prestosql/](https://www.starburst.io/blog/prestodb-vs-prestosql/)  
21. Presto and Trino Comparison. In today's world, data is incredibly… | by İsa Rota \- Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@isa-rota/presto-and-trino-comparison-1c6c828b7c50](https://medium.com/@isa-rota/presto-and-trino-comparison-1c6c828b7c50)  
22. What are the current drawbacks in Kafka and Stream Processing in general? \- Reddit, accesso eseguito il giorno aprile 12, 2026, [https://www.reddit.com/r/apachekafka/comments/1dsxfu9/what\_are\_the\_current\_drawbacks\_in\_kafka\_and/](https://www.reddit.com/r/apachekafka/comments/1dsxfu9/what_are_the_current_drawbacks_in_kafka_and/)  
23. How to Create MongoDB TTL Index Strategies \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-30-mongodb-ttl-index/view](https://oneuptime.com/blog/post/2026-01-30-mongodb-ttl-index/view)  
24. What is a NoSQL Database? \- AWS, accesso eseguito il giorno aprile 12, 2026, [https://aws.amazon.com/nosql/](https://aws.amazon.com/nosql/)  
25. StreamingRAG: Real-time Contextual Retrieval and Generation Framework \- arXiv, accesso eseguito il giorno aprile 12, 2026, [https://arxiv.org/html/2501.14101v1](https://arxiv.org/html/2501.14101v1)  
26. Claim-Check pattern \- Azure Architecture Center | Microsoft Learn, accesso eseguito il giorno aprile 12, 2026, [https://learn.microsoft.com/en-us/azure/architecture/patterns/claim-check](https://learn.microsoft.com/en-us/azure/architecture/patterns/claim-check)  
27. Apache Kafka vs. Apache Pulsar: Differences & Comparison \- GitHub, accesso eseguito il giorno aprile 12, 2026, [https://github.com/AutoMQ/automq/wiki/Apache-Kafka-vs.-Apache-Pulsar:-Differences-&-Comparison](https://github.com/AutoMQ/automq/wiki/Apache-Kafka-vs.-Apache-Pulsar:-Differences-&-Comparison)  
28. Handling the Dual-Write Problem in Distributed Systems | Auth0, accesso eseguito il giorno aprile 12, 2026, [https://auth0.com/blog/handling-the-dual-write-problem-in-distributed-systems/](https://auth0.com/blog/handling-the-dual-write-problem-in-distributed-systems/)  
29. Flink SQL \- Changelog And Races \- Xebia, accesso eseguito il giorno aprile 12, 2026, [https://xebia.com/blog/flink-sql-changelog-and-races/](https://xebia.com/blog/flink-sql-changelog-and-races/)  
30. Building a Fault-Tolerant Kafka Event Processing System using the Outbox Pattern (Spring Boot \+ Kafka \+ DLQ \+ RetryableTopic) | by Bharath Dayal | Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@bharathdayals/building-a-fault-tolerant-kafka-event-processing-system-using-the-outbox-pattern-spring-boot-0b3a6500a064](https://medium.com/@bharathdayals/building-a-fault-tolerant-kafka-event-processing-system-using-the-outbox-pattern-spring-boot-0b3a6500a064)  
31. Race conditions | Web Security Academy \- PortSwigger, accesso eseguito il giorno aprile 12, 2026, [https://portswigger.net/web-security/race-conditions](https://portswigger.net/web-security/race-conditions)  
32. Facing Race Condition In Flink connected Stream in apache flink \- Stack Overflow, accesso eseguito il giorno aprile 12, 2026, [https://stackoverflow.com/questions/51628037/facing-race-condition-in-flink-connected-stream-in-apache-flink](https://stackoverflow.com/questions/51628037/facing-race-condition-in-flink-connected-stream-in-apache-flink)  
33. Common streaming data enrichment patterns in Amazon Managed Service for Apache Flink, accesso eseguito il giorno aprile 12, 2026, [https://aws.amazon.com/blogs/big-data/common-streaming-data-enrichment-patterns-in-amazon-managed-service-for-apache-flink/](https://aws.amazon.com/blogs/big-data/common-streaming-data-enrichment-patterns-in-amazon-managed-service-for-apache-flink/)  
34. Handle errors in Apache Flink applications on AWS | AWS Big Data Blog, accesso eseguito il giorno aprile 12, 2026, [https://aws.amazon.com/blogs/big-data/error-handling-in-apache-flink-applications/](https://aws.amazon.com/blogs/big-data/error-handling-in-apache-flink-applications/)  
35. When NOT to use Apache Kafka? \- Kai Waehner, accesso eseguito il giorno aprile 12, 2026, [https://www.kai-waehner.de/blog/2022/01/04/when-not-to-use-apache-kafka/](https://www.kai-waehner.de/blog/2022/01/04/when-not-to-use-apache-kafka/)  
36. Kafka vs Pulsar: Key Differences \- Optiblack, accesso eseguito il giorno aprile 12, 2026, [https://optiblack.com/insights/kafka-vs-pulsar-key-differences](https://optiblack.com/insights/kafka-vs-pulsar-key-differences)  
37. Architecture Overview | Apache Pulsar, accesso eseguito il giorno aprile 12, 2026, [https://pulsar.apache.org/docs/next/concepts-architecture-overview/](https://pulsar.apache.org/docs/next/concepts-architecture-overview/)  
38. What are the advantages and disadvantages of Kafka over Apache Pulsar \[closed\], accesso eseguito il giorno aprile 12, 2026, [https://stackoverflow.com/questions/46048608/what-are-the-advantages-and-disadvantages-of-kafka-over-apache-pulsar](https://stackoverflow.com/questions/46048608/what-are-the-advantages-and-disadvantages-of-kafka-over-apache-pulsar)  
39. A Guide to Apache Pulsar: Compare Features and Architecture to ..., accesso eseguito il giorno aprile 12, 2026, [https://streamnative.io/blog/guide-apache-pulsar-compare-features-architecture-to-apache-kafka](https://streamnative.io/blog/guide-apache-pulsar-compare-features-architecture-to-apache-kafka)  
40. Kafka vs. Pulsar vs. RabbitMQ: Performance, Architecture, and Features Compared, accesso eseguito il giorno aprile 12, 2026, [https://www.confluent.io/compare/kafka-vs-pulsar/](https://www.confluent.io/compare/kafka-vs-pulsar/)  
41. 3 Underused MongoDB Features, accesso eseguito il giorno aprile 12, 2026, [https://www.mongodb.com/company/blog/technical/3-underused-mongodb-features](https://www.mongodb.com/company/blog/technical/3-underused-mongodb-features)  
42. ScyllaDB vs. MongoDB, accesso eseguito il giorno aprile 12, 2026, [https://www.scylladb.com/compare/scylladb-vs-mongodb/](https://www.scylladb.com/compare/scylladb-vs-mongodb/)  
43. ScyllaDB vs Other Databases: Key Differences and Advantages | by Chandana Shesh, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@chandanaschandanas491/scylladb-vs-other-databases-key-differences-and-advantages-b75049c27708](https://medium.com/@chandanaschandanas491/scylladb-vs-other-databases-key-differences-and-advantages-b75049c27708)  
44. MongoDB vs. ScyllaDB: Performance, Scalability and Cost \- The New Stack, accesso eseguito il giorno aprile 12, 2026, [https://thenewstack.io/mongodb-vs-scylladb-performance-scalability-and-cost/](https://thenewstack.io/mongodb-vs-scylladb-performance-scalability-and-cost/)  
45. Benchmarking MongoDB vs ScyllaDB: Performance, Scalability & Cost, accesso eseguito il giorno aprile 12, 2026, [https://www.scylladb.com/2023/10/30/benchmarking-mongodb-vs-scylladb-performance-scalability-cost/](https://www.scylladb.com/2023/10/30/benchmarking-mongodb-vs-scylladb-performance-scalability-cost/)  
46. Comparing ScyllaDB, accesso eseguito il giorno aprile 12, 2026, [https://www.scylladb.com/compare/](https://www.scylladb.com/compare/)  
47. NoSQL Database Benchmarks & Testing \- ScyllaDB, accesso eseguito il giorno aprile 12, 2026, [https://www.scylladb.com/product/benchmarks/](https://www.scylladb.com/product/benchmarks/)  
48. Redis® vs MongoDB® Performance Comparison with Percona Memory Engine \- ScaleGrid, accesso eseguito il giorno aprile 12, 2026, [https://scalegrid.io/blog/redis-vs-mongodb-performance/](https://scalegrid.io/blog/redis-vs-mongodb-performance/)  
49. Redis vs ScyllaDB for Low-Latency Data Access \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-03-31-redis-redis-vs-scylladb-for-low-latency-data-access/view](https://oneuptime.com/blog/post/2026-03-31-redis-redis-vs-scylladb-for-low-latency-data-access/view)  
50. From Redis & Aurora to ScyllaDB, with 90% Lower Latency and $1M Savings, accesso eseguito il giorno aprile 12, 2026, [https://www.scylladb.com/2024/02/05/redis-aurora-scylladb/](https://www.scylladb.com/2024/02/05/redis-aurora-scylladb/)  
51. Apache Flink FLIP-12: Complete Guide to Asynchronous I/O for High-Performance Stream Processing \- Alibaba Cloud, accesso eseguito il giorno aprile 12, 2026, [https://www.alibabacloud.com/blog/apache-flink-flip-12-asynchronous-io\_602290](https://www.alibabacloud.com/blog/apache-flink-flip-12-asynchronous-io_602290)  
52. Flink Integration To ScyllaDB \- Supercharge Your RealTime Analytics \- ShellKode Blog, accesso eseguito il giorno aprile 12, 2026, [https://blog.shellkode.com/flink-integration-to-scylladb-supercharge-your-realtime-analytics-8941e6575ea7](https://blog.shellkode.com/flink-integration-to-scylladb-supercharge-your-realtime-analytics-8941e6575ea7)  
53. How to Deploy Apache Pulsar via Portainer \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-03-20-deploy-apache-pulsar-portainer/view](https://oneuptime.com/blog/post/2026-03-20-deploy-apache-pulsar-portainer/view)  
54. Analyzing Back-Pressure Strategies in a Concurrent Reactive Streams Program \- YouTube, accesso eseguito il giorno aprile 12, 2026, [https://www.youtube.com/watch?v=7xm6867wNSA](https://www.youtube.com/watch?v=7xm6867wNSA)  
55. Race condition \- Wikipedia, accesso eseguito il giorno aprile 12, 2026, [https://en.wikipedia.org/wiki/Race\_condition](https://en.wikipedia.org/wiki/Race_condition)  
56. How to check data integrity/consistency in asynchronous (event-driven) system, accesso eseguito il giorno aprile 12, 2026, [https://stackoverflow.com/questions/75866898/how-to-check-data-integrity-consistency-in-asynchronous-event-driven-system](https://stackoverflow.com/questions/75866898/how-to-check-data-integrity-consistency-in-asynchronous-event-driven-system)  
57. Understanding the Dual-Write Problem and Its Solutions \- Confluent, accesso eseguito il giorno aprile 12, 2026, [https://www.confluent.io/blog/dual-write-problem/](https://www.confluent.io/blog/dual-write-problem/)  
58. Transactional outbox or alternative pattern with scylladb, accesso eseguito il giorno aprile 12, 2026, [https://forum.scylladb.com/t/transactional-outbox-or-alternative-pattern-with-scylladb/1162](https://forum.scylladb.com/t/transactional-outbox-or-alternative-pattern-with-scylladb/1162)  
59. Distributed-systems consistency patterns | by Alice Dai \- Medium, accesso eseguito il giorno aprile 12, 2026, [https://medium.com/@qingedaig/distributed-systems-consistency-patterns-3d2fa986fa3b](https://medium.com/@qingedaig/distributed-systems-consistency-patterns-3d2fa986fa3b)  
60. Tiered Storage \- Apache Pulsar, accesso eseguito il giorno aprile 12, 2026, [https://pulsar.apache.org/docs/next/concepts-tiered-storage/](https://pulsar.apache.org/docs/next/concepts-tiered-storage/)  
61. How to Configure Pulsar Tiered Storage \- OneUptime, accesso eseguito il giorno aprile 12, 2026, [https://oneuptime.com/blog/post/2026-01-27-pulsar-tiered-storage/view](https://oneuptime.com/blog/post/2026-01-27-pulsar-tiered-storage/view)