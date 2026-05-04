package backend.academy.linktracker.scrapper;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    public PostgreSQLContainer<?> postgres() {
        return new PostgreSQLContainer<>("postgres:15-alpine");
    }

    @Bean(destroyMethod = "stop")
    public WireMockServer wireMockServer() {
        WireMockServer server =
                new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        server.start();
        return server;
    }

    @Bean
    public DynamicPropertyRegistrar dynamicPropertyRegistrar(WireMockServer wireMockServer) {
        return registry -> {
            registry.add("app.github.base-url", wireMockServer::baseUrl);
            registry.add("app.bot.base-url", wireMockServer::baseUrl);
            registry.add("app.stackoverflow.base-url", wireMockServer::baseUrl);
            registry.add("wiremock.server.port", wireMockServer::port);
        };
    }
}
