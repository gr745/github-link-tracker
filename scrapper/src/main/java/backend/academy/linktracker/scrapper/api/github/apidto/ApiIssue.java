package backend.academy.linktracker.scrapper.api.github.apidto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiIssue(
        Long id,
        Integer number,
        String title,
        ApiUser user,
        @JsonProperty("created_at") OffsetDateTime createdAt,
        String body,
        String state,
        @JsonProperty("pull_request") Object pullRequest) {
    public boolean isPullRequest() {
        return pullRequest != null;
    }
}
