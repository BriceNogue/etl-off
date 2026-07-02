package org.sdv.etl.config;

/**
 * Import
 */

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class StartupInfoLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupInfoLogger.class);

    private final Environment environment;

    public StartupInfoLogger(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ServletWebServerInitializedEvent.class)
    public void logApplicationUrls() {
        String port = environment.getProperty("server.port", "8080");
        String contextPath = environment.getProperty("server.servlet.context-path", "");
        if (!contextPath.isEmpty() && !contextPath.startsWith("/")) {
            contextPath = "/" + contextPath;
        }

        String baseUrl = "http://localhost:" + port + contextPath;
        log.info("Application démarrée — API disponible sur {}", baseUrl);
        log.info("Documentation Swagger UI : {}/swagger-ui/index.html", baseUrl);
        log.info("Spécification OpenAPI JSON : {}/v3/api-docs", baseUrl);
        log.info("Métriques Prometheus : {}/actuator/prometheus", baseUrl);
    }
}
