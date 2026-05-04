package backend.academy.linktracker.scrapper.jdbc;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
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
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "test-jdbc"})
@Import(TestcontainersConfiguration.class)
public class GetEmptyListLinksTest {
    @Autowired
    private WireMockServer wireMock;

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/cleanup.sql")
    void whenAddChat_thenGetEmptyListLinks() {
        String baseUrl = "http://localhost:" + port;
        String chatId = "1";

        ResponseEntity<Void> chatResponse =
                restTemplate.postForEntity(baseUrl + "/tg-chat/" + chatId, null, Void.class);
        assertThat(chatResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", chatId.toString());
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<ListLinksResponse> response =
                restTemplate.exchange(baseUrl + "/links", HttpMethod.GET, requestEntity, ListLinksResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().links().isEmpty());
    }
}
