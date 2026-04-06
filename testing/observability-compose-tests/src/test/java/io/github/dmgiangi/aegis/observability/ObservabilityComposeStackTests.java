package io.github.dmgiangi.aegis.observability;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

final class ObservabilityComposeStackTests {

    private static final Path REPOSITORY_ROOT = Path.of("..", "..").toAbsolutePath().normalize();
    private static final Path BASE_COMPOSE_FILE = REPOSITORY_ROOT.resolve("docker-compose.yml");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final Map<String, String> OBSERVABILITY_PORTS = Map.ofEntries(
            Map.entry("AEGIS_GRAFANA_PORT", "23000"),
            Map.entry("AEGIS_PROMETHEUS_PORT", "29090"),
            Map.entry("AEGIS_LOKI_PORT", "23100"),
            Map.entry("AEGIS_TEMPO_PORT", "23200"),
            Map.entry("AEGIS_OTEL_GRPC_PORT", "24317"),
            Map.entry("AEGIS_OTEL_HTTP_PORT", "24318"));
    private static Path composeEnvFile;

    @BeforeAll
    static void startComposeStack() throws Exception {
        composeEnvFile = Files.createTempFile("aegis-observability-compose-", ".env");
        Files.writeString(composeEnvFile, renderComposeEnvFile(), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        runCompose("up", "-d");

        Awaitility.await()
                .atMost(Duration.ofMinutes(2))
                .pollInterval(Duration.ofSeconds(2))
                .ignoreExceptions()
                .untilAsserted(ObservabilityComposeStackTests::assertObservabilityEndpointsReachable);
    }

    @AfterAll
    static void stopComposeStack() throws Exception {
        try {
            runCompose("down");
        } finally {
            if (composeEnvFile != null) {
                Files.deleteIfExists(composeEnvFile);
            }
        }
    }

    @Test
    void composeStackShouldExposeHealthyObservabilityEndpoints() throws Exception {
        assertObservabilityEndpointsReachable();
    }

    private static void assertObservabilityEndpointsReachable() throws Exception {
        assertHttpStatus("http://127.0.0.1:%s/api/health".formatted(OBSERVABILITY_PORTS.get("AEGIS_GRAFANA_PORT")), 200);
        assertHttpStatus("http://127.0.0.1:%s/-/healthy".formatted(OBSERVABILITY_PORTS.get("AEGIS_PROMETHEUS_PORT")), 200);
        assertHttpStatus("http://127.0.0.1:%s/ready".formatted(OBSERVABILITY_PORTS.get("AEGIS_LOKI_PORT")), 200);
        assertHttpStatus("http://127.0.0.1:%s/ready".formatted(OBSERVABILITY_PORTS.get("AEGIS_TEMPO_PORT")), 200);
        try (var socket = new Socket("127.0.0.1", Integer.parseInt(OBSERVABILITY_PORTS.get("AEGIS_OTEL_GRPC_PORT")))) {
            assertThat(socket.isConnected()).isTrue();
        }
        // The OTLP HTTP receiver does not expose a health route; connection acceptance is sufficient.
        assertThat(fetchStatusCode("http://127.0.0.1:%s".formatted(OBSERVABILITY_PORTS.get("AEGIS_OTEL_HTTP_PORT"))))
                .isIn(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_BAD_METHOD);
    }

    private static void assertHttpStatus(String url, int expectedStatus) throws Exception {
        assertThat(fetchStatusCode(url)).isEqualTo(expectedStatus);
    }

    private static int fetchStatusCode(String url) throws Exception {
        var request = HttpRequest.newBuilder()
                .GET()
                .timeout(Duration.ofSeconds(5))
                .uri(URI.create(url))
                .build();
        return HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private static void runCompose(String... args) throws Exception {
        var command = new java.util.ArrayList<String>();
        command.add("docker");
        command.add("compose");
        command.add("-f");
        command.add(BASE_COMPOSE_FILE.toString());
        command.add("--env-file");
        command.add(composeEnvFile.toString());
        for (var arg : args) {
            command.add(arg);
        }

        var processBuilder = new ProcessBuilder(command)
                .directory(REPOSITORY_ROOT.toFile())
                .redirectErrorStream(true);

        var process = processBuilder.start();
        var output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();

        assertThat(exitCode)
                .withFailMessage("docker compose %s failed with output:%n%s", String.join(" ", args), output)
                .isZero();
    }

    private static String renderComposeEnvFile() {
        var content = new StringBuilder();
        for (Map.Entry<String, String> entry : new LinkedHashMap<>(OBSERVABILITY_PORTS).entrySet()) {
            content.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
        }
        return content.toString();
    }
}
