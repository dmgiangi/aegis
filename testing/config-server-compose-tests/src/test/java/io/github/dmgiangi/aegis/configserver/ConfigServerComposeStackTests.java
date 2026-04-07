package io.github.dmgiangi.aegis.configserver;

import static org.assertj.core.api.Assertions.assertThat;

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

final class ConfigServerComposeStackTests {

    private static final Path REPOSITORY_ROOT = Path.of("..", "..").toAbsolutePath().normalize();
    private static final Path BASE_COMPOSE_FILE = REPOSITORY_ROOT.resolve("docker-compose.yml");
    private static final Path OVERRIDE_COMPOSE_FILE = REPOSITORY_ROOT.resolve("docker-compose.override.yml");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final Map<String, String> PORT_OVERRIDES = Map.ofEntries(
            Map.entry("AEGIS_REDPANDA_PORT", "39092"),
            Map.entry("AEGIS_POSTGRES_PORT", "35432"),
            Map.entry("AEGIS_REDIS_PORT", "36379"),
            Map.entry("AEGIS_NEO4J_BOLT_PORT", "37687"),
            Map.entry("AEGIS_CONFIG_SERVER_PORT", "38888"));

    private static Path composeEnvFile;

    @BeforeAll
    static void startComposeStack() throws Exception {
        buildLocalConfigServerImage();
        composeEnvFile = Files.createTempFile("aegis-config-server-compose-", ".env");
        Files.writeString(composeEnvFile, renderComposeEnvFile(), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

        runCompose("up", "-d", "config-server");

        Awaitility.await()
                .atMost(Duration.ofMinutes(2))
                .pollInterval(Duration.ofSeconds(2))
                .ignoreExceptions()
                .untilAsserted(ConfigServerComposeStackTests::assertConfigServerEndpointsReachable);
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
    void configServerImageShouldBootAndServeNativeConfiguration() throws Exception {
        assertConfigServerEndpointsReachable();
    }

    private static void assertConfigServerEndpointsReachable() throws Exception {
        HttpResponse<String> healthResponse = fetch("/actuator/health");
        assertThat(healthResponse.statusCode()).isEqualTo(200);
        assertThat(healthResponse.body()).contains("\"status\":\"UP\"");

        HttpResponse<String> configResponse = fetch("/demo-service/default");
        assertThat(configResponse.statusCode()).isEqualTo(200);
        assertThat(configResponse.body())
                .contains("\"name\":\"demo-service\"")
                .contains("\"demo.greeting\":\"hello from aegis config server\"");
    }

    private static HttpResponse<String> fetch(String path) throws Exception {
        String baseUrl = "http://127.0.0.1:%s".formatted(PORT_OVERRIDES.get("AEGIS_CONFIG_SERVER_PORT"));
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(5))
                .build();
        return HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static void buildLocalConfigServerImage() throws Exception {
        runCommand(
                REPOSITORY_ROOT,
                "mvn",
                "-B",
                "-f",
                "services/pom.xml",
                "-pl",
                "config-server",
                "jib:dockerBuild",
                "-Djib.to.image=aegis/config-server:dev");
    }

    private static void runCompose(String... args) throws Exception {
        java.util.ArrayList<String> command = new java.util.ArrayList<>();
        command.add("docker");
        command.add("compose");
        command.add("-f");
        command.add(BASE_COMPOSE_FILE.toString());
        command.add("-f");
        command.add(OVERRIDE_COMPOSE_FILE.toString());
        command.add("--env-file");
        command.add(composeEnvFile.toString());
        for (String arg : args) {
            command.add(arg);
        }
        runCommand(REPOSITORY_ROOT, command.toArray(String[]::new));
    }

    private static void runCommand(Path workingDirectory, String... args) throws Exception {
        Process process = new ProcessBuilder(args)
                .directory(workingDirectory.toFile())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        assertThat(exitCode)
                .withFailMessage("%s failed with output:%n%s", String.join(" ", args), output)
                .isZero();
    }

    private static String renderComposeEnvFile() {
        StringBuilder content = new StringBuilder();
        for (Map.Entry<String, String> entry : new LinkedHashMap<>(PORT_OVERRIDES).entrySet()) {
            content.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
        }
        return content.toString();
    }
}
