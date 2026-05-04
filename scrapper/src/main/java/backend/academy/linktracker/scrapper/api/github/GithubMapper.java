package backend.academy.linktracker.scrapper.api.github;

import backend.academy.linktracker.scrapper.api.github.apidto.ApiIssue;
import backend.academy.linktracker.scrapper.api.github.dto.GitHubEventDTO;
import org.springframework.stereotype.Component;

@Component
public class GithubMapper {

    public GitHubEventDTO mapToDto(ApiIssue api, String type, String url) {
        return GitHubEventDTO.builder()
                .id(api.id())
                .number(api.number())
                .title(api.title())
                .userLogin(api.user() != null ? api.user().login() : "unknown")
                .createdAt(api.createdAt())
                .type(type)
                .url(url)
                .bodyPreview(truncate(api.body()))
                .build();
    }

    private String truncate(String text) {
        if (text == null) return "";
        String cleanText = text.strip();
        return cleanText.length() <= 200 ? cleanText : cleanText.substring(0, 200) + "...";
    }
}
