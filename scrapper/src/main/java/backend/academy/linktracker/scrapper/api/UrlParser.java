package backend.academy.linktracker.scrapper.api;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
public class UrlParser {

    private static final Pattern GITHUB_URL_PATTERN =
            Pattern.compile("https?://(?:www\\.)?github\\.com/([^/]+)/([^/]+)/?");

    private static final Pattern STACKOVERFLOW_URL_PATTERN =
            Pattern.compile("https?://(?:www\\.)?stackoverflow\\.com/questions/(\\d+)");

    public GitHubUrlInfo parseGitHubUrl(String url) {
        Matcher matcher = GITHUB_URL_PATTERN.matcher(url);
        if (matcher.find()) {
            return new GitHubUrlInfo(matcher.group(1), matcher.group(2));
        }
        throw new IllegalArgumentException("Invalid GitHub URL: " + url);
    }

    public long parseStackOverflowUrl(String url) {
        Matcher matcher = STACKOVERFLOW_URL_PATTERN.matcher(url);
        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        throw new IllegalArgumentException("Invalid StackOverflow URL: " + url);
    }

    public boolean isGithub(String url) {
        return GITHUB_URL_PATTERN.matcher(url).find();
    }

    public boolean isStack(String url) {
        return STACKOVERFLOW_URL_PATTERN.matcher(url).find();
    }

    @Getter
    @Setter
    public static class GitHubUrlInfo {
        private final String owner;
        private final String repo;

        public GitHubUrlInfo(String owner, String repo) {
            this.owner = owner;
            this.repo = repo;
        }
    }
}
