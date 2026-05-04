package backend.academy.linktracker.scrapper.api.github.apidto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiGithubEvent(
        Long id,
        String type,
        ApiGithubActor actor,
        @JsonProperty("created_at") OffsetDateTime createdAt) {}
