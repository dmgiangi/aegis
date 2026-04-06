package io.github.dmgiangi.aegis.testapp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TestBootApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void sharedLoggingConfigurationIsAvailableOnTheClasspath() {
        assertThat(Thread.currentThread().getContextClassLoader().getResource("logback-spring.xml"))
            .isNotNull();
    }
}
