package io.github.dmgiangi.aegis.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class AegisConfigServerApplication {

    public static void main(final String[] args) {
        SpringApplication.run(AegisConfigServerApplication.class, args);
    }
}
