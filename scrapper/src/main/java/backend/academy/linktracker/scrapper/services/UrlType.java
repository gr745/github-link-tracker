package backend.academy.linktracker.scrapper.services;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum UrlType {
    GITHUB("github"),
    STACK("stack");

    private final String code;

    private static final Map<String, UrlType> LOOKUP =
            Arrays.stream(values()).collect(Collectors.toMap(type -> type.code, type -> type));

    UrlType(String code) {
        this.code = code;
    }

    public static UrlType fromCode(String type) {
        UrlType result = LOOKUP.get(type);
        if (result == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        return result;
    }
}
