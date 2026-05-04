package backend.academy.linktracker.bot.restclient;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "scrapper")
public record ScrapperConfig(String baseUrl, String contentType, String accept) {}
