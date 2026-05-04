package backend.academy.linktracker.scrapper.api.stack.apiproperties;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiComment(
        @JsonProperty("comment_id") Long commentId,
        @JsonProperty("creation_date") Long creationDate,
        @JsonProperty("owner") ApiOwner owner,
        @JsonProperty("body") String body) {}
