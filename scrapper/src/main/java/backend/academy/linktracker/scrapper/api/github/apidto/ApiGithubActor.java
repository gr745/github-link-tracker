package backend.academy.linktracker.scrapper.api.github.apidto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiGithubActor(String login) {}
