package backend.academy.linktracker.scrapper.jdbc;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.HashMap;
import java.util.List;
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
import org.springframework.web.util.UriComponentsBuilder;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "test-jdbc"})
@Import(TestcontainersConfiguration.class)
public class GetNotEmptyListLinksTest {
    @Autowired
    private WireMockServer wireMock;

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenAddChatAddLinkWithTag_thenGetListLinksById() {
        wireMock.stubFor(get(urlPathMatching("/repos/[\\w.-]+/[\\w.-]+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\": \"2025-03-15T10:00:00Z\"}")));

        String baseUrl = "http://localhost:" + port;
        String chatId = "1";
        String targetTag = "java";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        HttpHeaders postHeaders = new HttpHeaders();
        postHeaders.set("Tg-Chat-Id", chatId);
        postHeaders.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("link", "https://github.com/owner/repo");
        requestBody.put("tags", List.of(targetTag));

        HttpEntity<Map<String, Object>> postEntity = new HttpEntity<>(requestBody, postHeaders);
        ResponseEntity<LinkResponse> addResponse =
                restTemplate.postForEntity(baseUrl + "/links", postEntity, LinkResponse.class);
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        HttpHeaders getHeaders = new HttpHeaders();
        getHeaders.set("Tg-Chat-Id", chatId);
        HttpEntity<Void> getRequestEntity = new HttpEntity<>(getHeaders);

        String urlWithTag = UriComponentsBuilder.fromUriString(baseUrl + "/links")
                .queryParam("Tag", targetTag)
                .encode()
                .toUriString();

        ResponseEntity<ListLinksResponse> getResponse =
                restTemplate.exchange(urlWithTag, HttpMethod.GET, getRequestEntity, ListLinksResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        var foundLink = getResponse.getBody().links().stream()
                .filter(s -> s.url().equals("https://github.com/owner/repo"))
                .findFirst();
        assertThat(foundLink).isPresent();
    }
}
