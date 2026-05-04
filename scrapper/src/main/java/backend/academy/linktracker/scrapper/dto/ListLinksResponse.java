package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListLinksResponse(
        List<LinkResponse> links, Integer size, Integer total, Integer offset, Integer limit, Boolean hasNext) {

    public ListLinksResponse(List<LinkResponse> links, Integer size) {
        this(links, size, null, null, null, null);
    }

    public ListLinksResponse toLegacyResponse() {
        return new ListLinksResponse(links, size);
    }

    public static ListLinksResponse paginated(
            List<LinkResponse> links, int total, int offset, int limit, boolean hasNext) {
        List<LinkResponse> safeLinks = links != null ? links : List.of();
        int actualSize = safeLinks.size();
        return new ListLinksResponse(safeLinks, actualSize, total, offset, limit, hasNext);
    }

    public static ListLinksResponse legacy(List<LinkResponse> links) {
        List<LinkResponse> safeLinks = links != null ? links : List.of();
        return new ListLinksResponse(safeLinks, safeLinks.size());
    }
}
