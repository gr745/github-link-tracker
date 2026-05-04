package backend.academy.linktracker.scrapper.orm;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
@ActiveProfiles({"test", "test-orm"})
@Import(TestcontainersConfiguration.class)
class StackOverflowNotificationIntegrationTest {

    @Autowired
    private WireMockServer wireMock;

    @Autowired
    private LinkUpdateScheduler scheduler;

    @LocalServerPort
    private int port;

    @Value("${app.bot.base-url}")
    private String botBaseUrl;

    private final TestRestTemplate restTemplate = new TestRestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenNewAnswerAppears_thenNotificationIsSent() throws Exception {
        String baseUrl = "http://localhost:" + port;
        String chatId = "123";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        wireMock.stubFor(get(urlPathMatching("/questions/12345678.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                              "items": [
                                {
                                  "question_id": 12345678,
                                  "title": "Test Question Title",
                                  "body": "Test body"
                                }
                              ],
                              "has_more": false,
                              "quota_max": 10000,
                              "quota_remaining": 9999
                            }
                            """)));

        String myAppUrl = "http://localhost:" + port + "/links";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", chatId);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("link", "https://stackoverflow.com/questions/12345678/test-question");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> addResponse = restTemplate.postForEntity(myAppUrl, entity, Map.class);
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        long answerCreationSeconds = OffsetDateTime.now().plusMinutes(1).toEpochSecond();
        String answersResponse = """
            {
              "items": [
                {
                  "answer_id": 987654321,
                  "question_id": 12345678,
                  "body": "This is a test answer",
                  "creation_date": %d,
                  "owner": {
                    "display_name": "testuser",
                    "user_id": 55555
                  },
                  "is_accepted": false,
                  "score": 0
                }
              ],
              "has_more": false,
              "quota_max": 10000,
              "quota_remaining": 9999
            }
            """.formatted(answerCreationSeconds);

        wireMock.stubFor(get(urlPathMatching("/questions/12345678/answers.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(answersResponse)));

        wireMock.stubFor(get(urlPathMatching("/questions/12345678/comments.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                              "items": [],
                              "has_more": false,
                              "quota_max": 10000,
                              "quota_remaining": 9999
                            }
                            """)));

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
        assertThat(root.get("url").asText()).isEqualTo("https://stackoverflow.com/a/987654321");
        assertThat(root.has("description")).isTrue();
        String description = root.get("description").asText();

        assertThat(description).contains("987654321");
        assertThat(description).contains("Test Question Title");
        assertThat(description).contains("testuser");

        assertThat(root.has("tgChatIds")).isTrue();
        JsonNode chatIds = root.get("tgChatIds");
        assertThat(chatIds.isArray()).isTrue();
        assertThat(chatIds.size()).isEqualTo(1);
        assertThat(chatIds.get(0).asLong()).isEqualTo(Long.parseLong(chatId));
    }
}
