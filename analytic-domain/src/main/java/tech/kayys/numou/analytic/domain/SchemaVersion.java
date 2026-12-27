package tech.kayys.numou.analytic.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** Explicit semantic version of a producer-owned analytical payload schema. */
public record SchemaVersion(String value) {
    private static final Pattern VERSION = Pattern.compile("(?:0|[1-9][0-9]*)\\.(?:0|[1-9][0-9]*)\\.(?:0|[1-9][0-9]*)");

    public SchemaVersion {
        Objects.requireNonNull(value, "value");
        if (!VERSION.matcher(value).matches()) {
            throw new IllegalArgumentException("schema version must use MAJOR.MINOR.PATCH format");
        }
    }
}
