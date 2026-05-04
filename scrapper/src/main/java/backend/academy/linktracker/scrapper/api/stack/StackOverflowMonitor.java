package backend.academy.linktracker.scrapper.api.stack;

import backend.academy.linktracker.scrapper.api.UrlParser;
import backend.academy.linktracker.scrapper.api.stack.apiproperties.ApiQuestion;
import backend.academy.linktracker.scrapper.api.stack.dto.StackOverflowEventDTO;
import backend.academy.linktracker.scrapper.errors.BadRequestException;
import backend.academy.linktracker.scrapper.errors.ResourceErrorException;
import backend.academy.linktracker.scrapper.errors.ServerErrorException;
import backend.academy.linktracker.scrapper.services.UpdateMonitor;
import backend.academy.linktracker.scrapper.services.UrlType;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class StackOverflowMonitor implements UpdateMonitor {

    private final StackOverflowClient apiClient;
    private final UrlParser urlParser;
    private final StackMapper mapper;

    public List<StackOverflowEventDTO> getEvents(String questionUrl, OffsetDateTime since) {
        long questionId = urlParser.parseStackOverflowUrl(questionUrl);
        String title = apiClient.fetchQuestionTitle(questionId);

        List<StackOverflowEventDTO> answers = fetchGeneric(
                questionId,
                since,
                (id, date) -> apiClient.fetchAnswers(id, date),
                apiItem -> mapper.mapToDto(apiItem, title));

        List<StackOverflowEventDTO> comments = fetchGeneric(
                questionId,
                since,
                (id, date) -> apiClient.fetchComments(id, date),
                apiItem -> mapper.mapToDto(apiItem, title, questionId));

        return Stream.concat(answers.stream(), comments.stream())
                .sorted(Comparator.comparing(StackOverflowEventDTO::createdAt))
                .toList();
    }

    @Override
    public UrlType getType() {
        return UrlType.STACK;
    }

    private <T> List<StackOverflowEventDTO> fetchGeneric(
            long questionId,
            OffsetDateTime lastCheck,
            BiFunction<Long, OffsetDateTime, List<T>> fetcher,
            Function<T, StackOverflowEventDTO> mapFunc) {

        List<T> items = fetcher.apply(questionId, getSafeLastCheck(lastCheck));

        if (items == null || items.isEmpty()) {
            return List.of();
        }

        return items.stream().map(mapFunc).toList();
    }

    private OffsetDateTime getSafeLastCheck(OffsetDateTime checkTime) {
        return checkTime != null ? checkTime : OffsetDateTime.now().minusDays(1);
    }

    public void fetchInitialData(String questionUrl) {
        long questionId = urlParser.parseStackOverflowUrl(questionUrl);
        try {
            List<ApiQuestion> questions = apiClient.fetchQuestionsRaw(questionId);

            if (questions.isEmpty()) {
                throw new BadRequestException(
                        "Resource Error: Question not found on StackOverflow for ID: " + questionId);
            }

        } catch (HttpClientErrorException.BadRequest e) {
            String apiMsg = extractErrorMessage(e);
            throw new BadRequestException("Bad Request: Invalid link or parameters. API says: " + apiMsg);

        } catch (HttpServerErrorException e) {
            throw new ResourceErrorException(
                    "API Error: StackOverflow servers are down or failing. Status: " + e.getStatusCode());

        } catch (ResourceAccessException e) {
            throw new ServerErrorException(
                    "Server/Network Error: No internet connection or StackOverflow is unreachable");

        } catch (Exception e) {
            throw new RuntimeException("Unexpected Error: " + e.getMessage(), e);
        }
    }

    private String extractErrorMessage(RestClientResponseException e) {
        try {
            return e.getResponseBodyAs(JsonNode.class).path("error_message").asText("Unknown API error");
        } catch (Exception ex) {
            return e.getMessage();
        }
    }
}
