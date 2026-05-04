package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.validation.ValidUri;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

public record LinkUpdate(
        @NotNull Long id,
        @ValidUri String url,
        @NotNull String description,
        @NotNull List<Long> tgChatIds) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LinkUpdate that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, url);
    }
}
