package io.github.dmgiangi.aegis.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.Socket;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.DriverManager;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.GraphDatabase;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
final class InfrastructureContainersTests {

    @Container
    private static final GenericContainer<?> POSTGRES =
            new GenericContainer<>(DockerImageName.parse("postgres:16.8"))
                    .withEnv(
                            Map.of(
                                    "POSTGRES_DB", "aegis",
                                    "POSTGRES_USER", "aegis",
                                    "POSTGRES_PASSWORD", "aegis"))
                    .withExposedPorts(5432)
                    .waitingFor(Wait.forListeningPort())
                    .withStartupTimeout(Duration.ofSeconds(60));

    @Container
    private static final GenericContainer<?> REDIS =
            new GenericContainer<>(DockerImageName.parse("redis:7.4.2"))
                    .withCommand("redis-server", "--save", "", "--appendonly", "no")
                    .withExposedPorts(6379)
                    .waitingFor(Wait.forListeningPort())
                    .withStartupTimeout(Duration.ofSeconds(60));

    @Container
    private static final GenericContainer<?> REDPANDA =
            new GenericContainer<>(DockerImageName.parse("redpandadata/redpanda:v25.1.4"))
                    .withCommand(
                            "redpanda",
                            "start",
                            "--mode=dev-container",
                            "--smp=1",
                            "--memory=1G",
                            "--reserve-memory=0M",
                            "--node-id=0",
                            "--check=false",
                            "--kafka-addr=internal://0.0.0.0:9092,external://0.0.0.0:19092",
                            "--advertise-kafka-addr=internal://redpanda:9092,external://localhost:19092",
                            "--advertise-rpc-addr=localhost:33145")
                    .withExposedPorts(19092, 9644)
                    .waitingFor(Wait.forListeningPort())
                    .withStartupTimeout(Duration.ofSeconds(90));

    @Container
    private static final GenericContainer<?> NEO4J =
            new GenericContainer<>(DockerImageName.parse("neo4j:5.26.3-community"))
                    .withEnv(
                            Map.of(
                                    "NEO4J_AUTH", "none",
                                    "NEO4J_ACCEPT_LICENSE_AGREEMENT", "yes",
                                    "NEO4J_server_default__listen__address", "0.0.0.0"))
                    .withExposedPorts(7687)
                    .waitingFor(Wait.forListeningPort())
                    .withStartupTimeout(Duration.ofSeconds(90));

    @Test
    void postgresContainerShouldAcceptConnectionsWithinTimeout() throws Exception {
        // Behavior Under Test:
        // PostgreSQL must accept a real JDBC connection once the container reaches its startup timeout boundary.
        assertThat(POSTGRES.isRunning()).isTrue();

        var jdbcUrl =
                "jdbc:postgresql://%s:%d/aegis"
                        .formatted(POSTGRES.getHost(), POSTGRES.getMappedPort(5432));
        var properties = new Properties();
        properties.setProperty("user", "aegis");
        properties.setProperty("password", "aegis");

        try (var connection = DriverManager.getConnection(jdbcUrl, properties)) {
            assertThat(connection.isValid(5)).isTrue();
        }
    }

    @Test
    void redisContainerShouldReplyToPingWithinTimeout() throws Exception {
        // Behavior Under Test:
        // Redis must respond with PONG on its mapped port instead of only reaching a listening state.
        assertThat(REDIS.isRunning()).isTrue();

        try (var socket = new Socket(REDIS.getHost(), REDIS.getMappedPort(6379));
                var writer = new OutputStreamWriter(socket.getOutputStream());
                var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            writer.write("*1\r\n$4\r\nPING\r\n");
            writer.flush();
            assertThat(reader.readLine()).isEqualTo("+PONG");
        }
    }

    @Test
    void redpandaContainerShouldExposeHealthEndpointWithinTimeout() throws Exception {
        // Behavior Under Test:
        // Redpanda must expose a healthy admin endpoint, not just an open TCP port.
        assertThat(REDPANDA.isRunning()).isTrue();

        var httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var request =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://%s:%d/v1/status/ready"
                                        .formatted(REDPANDA.getHost(), REDPANDA.getMappedPort(9644))))
                        .timeout(Duration.ofSeconds(5))
                        .GET()
                        .build();

        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"ready\"");
    }

    @Test
    void neo4jContainerShouldAcceptBoltQueriesWithinTimeout() {
        // Behavior Under Test:
        // Neo4j must accept a real Bolt session and answer a trivial Cypher query.
        assertThat(NEO4J.isRunning()).isTrue();

        var boltUri =
                "bolt://%s:%d"
                        .formatted(NEO4J.getHost(), NEO4J.getMappedPort(7687));

        try (var driver = GraphDatabase.driver(boltUri, AuthTokens.none());
                var session = driver.session()) {
            var value = session.run("RETURN 1 AS value")
                    .single()
                    .get("value")
                    .asInt();
            assertThat(value).isEqualTo(1);
        }
    }
}
