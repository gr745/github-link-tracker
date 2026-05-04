package backend.academy.linktracker.scrapper.api.stack.apiproperties;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiQuestion(
        @JsonProperty("question_id") Long questionId,
        @JsonProperty("title") String title) {}
