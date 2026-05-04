package backend.academy.linktracker.scrapper.api;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

    private final GithubProperties properties;

    private final StackoverflowProperties stackoverflowProperties;

    @Bean(name = "stack")
    public RestClient stackOverflowRestClient() {
        return RestClient.builder()
                .baseUrl(stackoverflowProperties.getBaseUrl())
                .defaultHeader("Accept", "application/json")
                .build();
    }

    @Bean(name = "github")
    public RestClient gitHubRestClient() {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .defaultHeader("Authorization", "token " + properties.getToken())
                .build();
    }
}
