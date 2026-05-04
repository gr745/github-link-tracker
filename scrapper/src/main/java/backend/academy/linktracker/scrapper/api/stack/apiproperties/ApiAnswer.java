package backend.academy.linktracker.scrapper.api.stack.apiproperties;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiAnswer(
        @JsonProperty("answer_id") Long answerId,
        @JsonProperty("creation_date") Long creationDate,
        @JsonProperty("owner") ApiOwner owner,
        @JsonProperty("body") String body) {}
