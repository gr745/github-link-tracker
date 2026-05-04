package backend.academy.linktracker.scrapper.jdbc;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "test-jdbc"})
@Import(TestcontainersConfiguration.class)
public class AddAlreadyExistLinkTest {

    @Autowired
    private WireMockServer wireMock;

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void shouldReturnBadRequestWhenLinkAlreadyExists() {
        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\": \"2026-04-12T20:00:00Z\"}")));

        String baseUrl = "http://localhost:" + port;
        String chatId = "42";

        restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", chatId);
        headers.setContentType(MediaType.APPLICATION_JSON);

        var request = Map.of("link", "https://github.com/owner/repo");
        var entity = new HttpEntity<>(request, headers);

        var firstResponse = restTemplate.postForEntity(baseUrl + "/links", entity, Map.class);
        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        var secondResponse = restTemplate.postForEntity(baseUrl + "/links", entity, Map.class);
        assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
