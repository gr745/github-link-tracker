package backend.academy.linktracker.bot.restclient;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.errors.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ScrapperClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ScrapperClient(ScrapperConfig config, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        this.restClient = restClientBuilder
                .requestFactory(new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()))
                .baseUrl(config.baseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, config.contentType())
                .defaultHeader(HttpHeaders.ACCEPT, config.accept())
                .build();
        log.info("Connecting to scrapper at: {}", config.baseUrl());
    }

    public void addChat(Long chatId) {
        restClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    byte[] body = response.getBody().readAllBytes();

                    if (body.length == 0) {
                        log.error("Сервер ответил {}, но тело пустое", response.getStatusCode());
                        throw new RuntimeException("Empty error body");
                    }

                    try {
                        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
                        throw new ScrapperClientException(error);
                    } catch (IOException e) {
                        log.error("Ошибка десериализации. Текст ответа: {}", new String(body));
                        throw new RuntimeException("Mapping error", e);
                    }
                })
                .toBodilessEntity();
    }

    public ListLinksResponse getLinks(Long chatId, String tag) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/links")
                        .queryParamIfPresent("Tag", Optional.ofNullable(tag))
                        .build())
                .header("Tg-Chat-Id", chatId.toString())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    ApiErrorResponse error = objectMapper.readValue(response.getBody(), ApiErrorResponse.class);

                    throw new ScrapperClientException(error);
                })
                .body(ListLinksResponse.class);
    }

    public ListLinksResponse getLinksPaginated(Long chatId, String tag, int offset, int limit) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/links")
                        .queryParamIfPresent("Tag", Optional.ofNullable(tag))
                        .queryParam("offset", offset)
                        .queryParam("limit", limit)
                        .build())
                .header("Tg-Chat-Id", chatId.toString())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    ApiErrorResponse error = objectMapper.readValue(response.getBody(), ApiErrorResponse.class);

                    throw new ScrapperClientException(error);
                })
                .body(ListLinksResponse.class);
    }

    public LinkResponse addLink(Long chatId, AddLinkRequest request) {
        return restClient
                .post()
                .uri("/links")
                .header("Tg-Chat-Id", chatId.toString())
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    ApiErrorResponse error = objectMapper.readValue(response.getBody(), ApiErrorResponse.class);

                    throw new ScrapperClientException(error);
                })
                .body(LinkResponse.class);
    }

    public LinkResponse deleteLink(Long chatId, RemoveLinkRequest request) {
        return restClient
                .method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", chatId.toString())
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    ApiErrorResponse error = objectMapper.readValue(response.getBody(), ApiErrorResponse.class);

                    throw new ScrapperClientException(error);
                })
                .body(LinkResponse.class);
    }
}
