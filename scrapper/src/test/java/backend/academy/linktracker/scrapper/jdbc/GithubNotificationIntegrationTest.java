package backend.academy.linktracker.scrapper.jdbc;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.services.LinkUpdateScheduler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.verification.LoggedRequest;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "test-jdbc"})
@Import(TestcontainersConfiguration.class)
class GithubNotificationIntegrationTest {

    @Autowired
    private WireMockServer wireMock;

    @Autowired
    private LinkUpdateScheduler scheduler;

    @LocalServerPort
    private int port;

    @Value("${app.bot.base-url}")
    private String botBaseUrl;

    @BeforeEach
    void setUp() {
        wireMock.resetAll();
    }

    private final TestRestTemplate restTemplate = new TestRestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenNewIssueAppears_thenNotificationIsSent() throws Exception {

        String baseUrl = "http://localhost:" + port;
        String chatId = "123";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\": \"2025-03-15T10:00:00Z\"}")));

        String myAppUrl = "http://localhost:" + port + "/links";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", chatId);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("link", "https://github.com/owner/repo");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> addResponse = restTemplate.postForEntity(myAppUrl, entity, Map.class);
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        String issueCreatedAt = OffsetDateTime.now().plusMinutes(1).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String issuesResponse = """
            [
              {
                "id": 1,
                "number": 42,
                "title": "Test Issue",
                "user": {
                  "login": "testuser",
                  "id": 12345
                },
                "created_at": "%s",
                "body": "This is a test issue",
                "state": "open",
                "pull_request": null
              }
            ]
            """.formatted(issueCreatedAt);

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(issuesResponse)));

        wireMock.stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        System.out.println("Bot base URL: " + botBaseUrl);
        System.out.println("WireMock port: " + wireMock.port());
        scheduler.runUpdateCycle();

        wireMock.verify(postRequestedFor(urlEqualTo("/updates")));

        List<LoggedRequest> requests = wireMock.findAll(postRequestedFor(urlEqualTo("/updates")));
        assertThat(requests.size()).isGreaterThan(0);
        LoggedRequest request = requests.get(0);
        String body = request.getBodyAsString();
        JsonNode root = objectMapper.readTree(body);

        assertThat(root.has("url")).isTrue();
        assertThat(root.get("url").asText()).isEqualTo("https://github.com/owner/repo");
        assertThat(root.has("description")).isTrue();
        String description = root.get("description").asText();

        assertThat(description).contains("42");
        assertThat(description).contains("Test Issue");
        assertThat(description).contains("testuser");

        assertThat(root.has("tgChatIds")).isTrue();
        JsonNode chatIds = root.get("tgChatIds");
        assertThat(chatIds.isArray()).isTrue();
        assertThat(chatIds.size()).isEqualTo(1);
        assertThat(chatIds.get(0).asLong()).isEqualTo(Long.parseLong(chatId));
    }

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenIssueBodyIsLong_thenPreviewIsTruncated() throws Exception {

        String baseUrl = "http://localhost:" + port;
        String chatId = "456";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\": \"2025-03-15T10:00:00Z\"}")));

        String myAppUrl = "http://localhost:" + port + "/links";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", chatId);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("link", "https://github.com/owner/repo");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> addResponse = restTemplate.postForEntity(myAppUrl, entity, Map.class);
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        String issueCreatedAt = OffsetDateTime.now().plusMinutes(1).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String longBody = "This is a very long issue body that exceeds the 200 character limit. "
                + "We need to make sure it gets truncated properly. "
                + "Here is some more text to pad the length. "
                + "1234567890".repeat(10);

        assertThat(longBody.length()).isGreaterThan(200);
        String issuesResponse = """
            [
              {
                "id": 2,
                "number": 99,
                "title": "Long Body Issue",
                "user": {
                  "login": "longuser",
                  "id": 99999
                },
                "created_at": "%s",
                "body": "%s",
                "state": "open",
                "pull_request": null
              }
            ]
            """.formatted(issueCreatedAt, longBody.replace("\"", "\\\""));

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(issuesResponse)));

        // 3. Mock bot endpoint to capture notification
        wireMock.stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        scheduler.runUpdateCycle();

        wireMock.verify(postRequestedFor(urlEqualTo("/updates")));

        List<LoggedRequest> requests = wireMock.findAll(postRequestedFor(urlEqualTo("/updates")));
        assertThat(requests.size()).isGreaterThan(0);
        LoggedRequest request = requests.get(0);
        String body = request.getBodyAsString();
        JsonNode root = objectMapper.readTree(body);

        assertThat(root.has("description")).isTrue();
        String description = root.get("description").asText();

        assertThat(description).contains("...");

        assertThat(description).contains("99");
        assertThat(description).contains("Long Body Issue");
        assertThat(description).contains("longuser");

        assertThat(root.has("tgChatIds")).isTrue();
        JsonNode chatIds = root.get("tgChatIds");
        assertThat(chatIds.isArray()).isTrue();
        assertThat(chatIds.size()).isEqualTo(1);
        assertThat(chatIds.get(0).asLong()).isEqualTo(Long.parseLong(chatId));
    }
}
