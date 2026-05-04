package backend.academy.linktracker.bot;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.pengrad.telegrambot.TelegramBot;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("testBot")
class BotControllerTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private TelegramBot telegramBot;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @Test
    void validRequest_Returns200() {
        Map<String, Object> requestBody = Map.of(
                "id",
                123,
                "link",
                "https://github.com/user/repo",
                "description",
                "Новый коммит в репозитории",
                "tgChatIds",
                List.of(1L, 2L, 3L));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(baseUrl + "/updates", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNullOrEmpty();
    }

    @Test
    void nonValidRequest_Returns400() {
        Map<String, Object> requestBody = Map.of(
                "chatId",
                123,
                "link",
                "https://github.com/user/repo",
                "description",
                "Новый коммит в репозитории",
                "tgChatIds",
                List.of(1L, 2L, 3L));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(baseUrl + "/updates", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
