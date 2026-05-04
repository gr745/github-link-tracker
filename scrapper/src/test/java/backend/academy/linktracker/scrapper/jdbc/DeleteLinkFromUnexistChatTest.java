package backend.academy.linktracker.scrapper.jdbc;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "test-jdbc"})
@Import(TestcontainersConfiguration.class)
public class DeleteLinkFromUnexistChatTest {
    @Autowired
    private WireMockServer wireMock;

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenDeleteLinkFromUnexistChat_thenGetError() {
        String baseUrl = "http://localhost:" + port;
        String chatId = "1";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        wireMock.stubFor(get(urlPathMatching("/repos/[\\w.-]+/[\\w.-]+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\": \"2025-03-15T10:00:00Z\"}")));

        String myAppUrl = "http://localhost:" + port + "/links";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", "1");
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("link", "https://github.com/owner/repo");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(myAppUrl, entity, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        HttpHeaders headersErrors = new HttpHeaders();
        headersErrors.set("Tg-Chat-Id", "999");
        headersErrors.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> requestDeleteBody = new HashMap<>();
        requestDeleteBody.put("link", "https://github.com/owner/repo");

        HttpEntity<Map<String, Object>> entityDelete = new HttpEntity<>(requestDeleteBody, headersErrors);
        ResponseEntity<Map> deleteResponse =
                restTemplate.exchange(myAppUrl, HttpMethod.DELETE, entityDelete, Map.class);
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        HttpEntity<Void> getEntity = new HttpEntity<>(headers);
        ResponseEntity<ListLinksResponse> getResponse =
                restTemplate.exchange(myAppUrl, HttpMethod.GET, getEntity, ListLinksResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        ListLinksResponse body = getResponse.getBody();
        assertThat(body).isNotNull();

        boolean found = false;
        String expectedUrl = "https://github.com/owner/repo";

        for (LinkResponse link : body.links()) {
            if (expectedUrl.equals(link.url())) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Ссылка есть в списке!");
    }
}
