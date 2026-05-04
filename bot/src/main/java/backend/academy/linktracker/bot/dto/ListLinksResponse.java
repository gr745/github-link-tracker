package backend.academy.linktracker.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListLinksResponse(
        List<LinkResponse> links, Integer size, Integer total, Integer offset, Integer limit, Boolean hasNext) {
    public ListLinksResponse(List<LinkResponse> links, Integer size) {
        this(links, size, null, null, null, null);
    }
}
