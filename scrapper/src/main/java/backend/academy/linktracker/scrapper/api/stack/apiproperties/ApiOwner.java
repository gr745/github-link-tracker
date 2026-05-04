package backend.academy.linktracker.scrapper.api.stack.apiproperties;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiOwner(@JsonProperty("display_name") String displayName) {}
