package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.errors.ApiErrorResponse;
import backend.academy.linktracker.bot.mapping.LinkMessageFormatter;
import backend.academy.linktracker.bot.restclient.ScrapperClient;
import backend.academy.linktracker.bot.restclient.ScrapperClientException;
import backend.academy.linktracker.bot.telegramservices.TelegramMessageSender;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScrapperService {

    private final ScrapperClient client;
    private final LinkMessageFormatter formatter;
    private final TelegramMessageSender messageSender;

    public String addChat(Long chatId) {
        try {
            client.addChat(chatId);
            return "Чат успешно зарегистрирован.";
        } catch (ScrapperClientException e) {
            ApiErrorResponse error = e.getErrorResponse();
            return error.description();
        } catch (Exception e) {

            log.atDebug()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("exception", e.getClass().getSimpleName())
                    .addKeyValue("message", e.getMessage())
                    .log("Unexpected error while adding chat");
            return "Сервис временно недоступен";
        }
    }

    public String getAllLinks(Long chatId, String tag) {
        try {

            ListLinksResponse firstPage = client.getLinksPaginated(chatId, tag, 0, 10);
            if (firstPage.links() == null || firstPage.links().isEmpty()) {
                return "У вас нет отслеживаемых ссылок.";
            }

            messageSender.sendMessage(chatId, "Текущие ссылки:");

            List<String> allMessages = new ArrayList<>();

            allMessages.add(formatter.formatLinks(firstPage));

            int total = firstPage.total() != null
                    ? firstPage.total()
                    : firstPage.links().size();
            int limit = 10;
            int maxPages = 20;

            for (int page = 1; page < maxPages; page++) {
                int offset = page * limit;
                if (offset >= total) {
                    break;
                }

                ListLinksResponse pageResponse = client.getLinksPaginated(chatId, tag, offset, limit);
                if (pageResponse.links() == null || pageResponse.links().isEmpty()) {
                    break;
                }

                allMessages.add(formatter.formatLinks(pageResponse));

                if (pageResponse.hasNext() != null && !pageResponse.hasNext()) {
                    break;
                }
            }

            messageSender.sendMessagesWithDelay(chatId, allMessages, 300);

            return "Отправляю список ссылок...";

        } catch (ScrapperClientException e) {
            ApiErrorResponse error = e.getErrorResponse();
            return error.description();
        } catch (Exception e) {
            log.atDebug()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("tag", tag)
                    .addKeyValue("exception", e.getClass().getSimpleName())
                    .addKeyValue("message", e.getMessage())
                    .log("Unexpected error occurred while fetching links");

            return "Сервис временно недоступен";
        }
    }

    public String addLink(Long chatId, String url, List<String> tags) {
        try {
            LinkResponse link = client.addLink(chatId, new AddLinkRequest(url, new ArrayList<>(tags)));
            return formatter.formatAdd(link);
        } catch (ScrapperClientException e) {
            ApiErrorResponse error = e.getErrorResponse();
            return error.description();
        } catch (Exception e) {
            log.atDebug()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("link", url)
                    .addKeyValue("tags", tags)
                    .addKeyValue("exception", e.getClass().getSimpleName())
                    .addKeyValue("message", e.getMessage())
                    .log("Unexpected error occurred while adding link");

            return "Сервис временно недоступен";
        }
    }

    public String deleteLink(Long chatId, String url) {
        try {
            LinkResponse response = client.deleteLink(chatId, new RemoveLinkRequest(url));
            return "Ссылка успешно удалена!" + "\n\n" + response.url();
        } catch (ScrapperClientException e) {
            ApiErrorResponse error = e.getErrorResponse();
            return error.description();
        } catch (Exception e) {
            log.atDebug()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("link", url)
                    .addKeyValue("exception", e.getClass().getSimpleName())
                    .addKeyValue("message", e.getMessage())
                    .log("Unexpected error occurred while deleting link");

            return "Сервис временно недоступен";
        }
    }
}
