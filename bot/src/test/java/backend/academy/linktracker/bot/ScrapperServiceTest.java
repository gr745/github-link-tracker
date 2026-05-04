package backend.academy.linktracker.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.commands.ScrapperService;
import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.errors.ApiErrorResponse;
import backend.academy.linktracker.bot.mapping.LinkMessageFormatter;
import backend.academy.linktracker.bot.restclient.ScrapperClient;
import backend.academy.linktracker.bot.restclient.ScrapperClientException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScrapperServiceTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private LinkMessageFormatter formatter;

    @InjectMocks
    private ScrapperService scrapperService;

    private final Long CHAT_ID = 123L;
    private final String URL = "https://github.com/test/repo";
    private final String TAG = "test";

    @Test
    void addChat_Success_ReturnsSuccessMessage() throws ScrapperClientException {

        doNothing().when(scrapperClient).addChat(CHAT_ID);

        String result = scrapperService.addChat(CHAT_ID);

        assertThat(result).isEqualTo("Чат успешно зарегистрирован.");
        verify(scrapperClient).addChat(CHAT_ID);
    }

    @Test
    void addChat_ClientException_ReturnsErrorDescription() throws ScrapperClientException {

        ApiErrorResponse errorResponse =
                new ApiErrorResponse("Chat already exists", "400", "BAD_REQUEST", "Conflict", List.of());
        doThrow(new ScrapperClientException(errorResponse)).when(scrapperClient).addChat(CHAT_ID);

        String result = scrapperService.addChat(CHAT_ID);

        assertThat(result).isEqualTo("Chat already exists");
    }

    @Test
    void addChat_UnexpectedException_ReturnsServiceUnavailable() throws ScrapperClientException {

        doThrow(new RuntimeException("Connection refused")).when(scrapperClient).addChat(CHAT_ID);

        String result = scrapperService.addChat(CHAT_ID);

        assertThat(result).isEqualTo("Сервис временно недоступен");
    }

    @Test
    void addLink_Success_ReturnsFormattedResponse() throws ScrapperClientException {

        List<String> tags = List.of(TAG);
        LinkResponse linkResponse = new LinkResponse(1L, URL, tags);
        when(scrapperClient.addLink(eq(CHAT_ID), any(AddLinkRequest.class))).thenReturn(linkResponse);
        when(formatter.formatAdd(linkResponse)).thenReturn("Link added successfully");

        String result = scrapperService.addLink(CHAT_ID, URL, tags);

        assertThat(result).isEqualTo("Link added successfully");
        verify(scrapperClient).addLink(eq(CHAT_ID), any(AddLinkRequest.class));
    }

    @Test
    void deleteLink_Success_ReturnsSuccessMessage() throws ScrapperClientException {

        LinkResponse linkResponse = new LinkResponse(1L, URL, List.of());
        when(scrapperClient.deleteLink(eq(CHAT_ID), any(RemoveLinkRequest.class)))
                .thenReturn(linkResponse);

        String result = scrapperService.deleteLink(CHAT_ID, URL);

        assertThat(result).isEqualTo("Ссылка успешно удалена!\n\n" + URL);
    }
}
