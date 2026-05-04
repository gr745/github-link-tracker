package backend.academy.linktracker.scrapper.api.stack;

import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiAnswer;
import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiComment;
import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiQuestion;
import backend.academy.linktracker.scrapper.api.stack.apiproperties.StackOverflowApiResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class StackOverflowClient {
    private final RestClient stackOverflowRestClient;
    private final StackMapper mapper;
    private final StackoverflowProperties properties;

    public StackOverflowClient(
            @Qualifier("stack") RestClient stackOverflowRestClient,
            StackMapper mapper,
            StackoverflowProperties properties) {
        this.stackOverflowRestClient = stackOverflowRestClient;
        this.mapper = mapper;
        this.properties = properties;
    }

    public List<ApiAnswer> fetchAnswers(long questionId, OffsetDateTime since) {
        String path = String.format("/questions/%d/answers", questionId);
        return fetchItems(path, since, new ParameterizedTypeReference<StackOverflowApiResponse<ApiAnswer>>() {});
    }

    public List<ApiComment> fetchComments(long questionId, OffsetDateTime since) {
        String path = String.format("/questions/%d/comments", questionId);
        return fetchItems(path, since, new ParameterizedTypeReference<StackOverflowApiResponse<ApiComment>>() {});
    }

    public String fetchQuestionTitle(long questionId) {
        List<ApiQuestion> questions = fetchQuestionsRaw(questionId);
        return questions.isEmpty() ? "Unknown Question" : questions.get(0).title();
    }

    public List<ApiQuestion> fetchQuestionsRaw(long questionId) {
        String path = String.format("/questions/%d", questionId);
        return fetchItems(path, null, new ParameterizedTypeReference<StackOverflowApiResponse<ApiQuestion>>() {});
    }

    private <T> List<T> fetchItems(
            String path, OffsetDateTime since, ParameterizedTypeReference<StackOverflowApiResponse<T>> responseType) {

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(properties.getBaseUrl())
                .path(path)
                .queryParam("site", "stackoverflow")
                .queryParam("filter", "withbody")
                .queryParam("page", 1)
                .queryParam("pagesize", 100);

        if (StringUtils.hasText(properties.getKey())) {
            builder.queryParam("key", properties.getKey());
        }

        if (StringUtils.hasText(properties.getAccessToken())) {
            builder.queryParam("access_token", properties.getAccessToken());
        }

        if (since != null) {
            builder.queryParam("fromdate", since.toEpochSecond());
        }

        URI finalUri = builder.build().toUri();

        try {
            log.debug("Fetching from: {}", finalUri);
            StackOverflowApiResponse<T> response =
                    stackOverflowRestClient.get().uri(finalUri).retrieve().body(responseType);

            return (response != null && response.items() != null) ? response.items() : Collections.emptyList();
        } catch (Exception e) {
            log.error("API error while fetching data from {}", finalUri, e);
            throw e;
        }
    }
}
