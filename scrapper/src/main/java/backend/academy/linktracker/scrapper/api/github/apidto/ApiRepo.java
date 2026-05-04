package backend.academy.linktracker.scrapper.api.github.apidto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiRepo(
        Long id,
        String name,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("description") String description,
        @JsonProperty("html_url") String htmlUrl) {}
