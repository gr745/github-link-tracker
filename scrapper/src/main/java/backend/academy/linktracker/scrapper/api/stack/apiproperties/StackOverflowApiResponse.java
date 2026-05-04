package backend.academy.linktracker.scrapper.api.stack.apiproperties;

import java.util.List;

public record StackOverflowApiResponse<T>(List<T> items) {}
