package tech.kayys.numou.analytic.domain.projection;

import java.util.Objects;
import tech.kayys.numou.analytic.domain.SchemaVersion;

/** Versioned transformation contract; implementation remains in a projection adapter. */
public record ProjectionDefinition(
        String projectionId,
        String version,
        String ownerCapability,
        SchemaVersion inputSchemaVersion,
        SchemaVersion outputSchemaVersion,
        String transformRef,
        String definitionFingerprint) {
    public ProjectionDefinition {
        projectionId = requireText(projectionId, "projectionId");
        version = requireSemver(version);
        ownerCapability = requireText(ownerCapability, "ownerCapability");
        Objects.requireNonNull(inputSchemaVersion, "inputSchemaVersion");
        Objects.requireNonNull(outputSchemaVersion, "outputSchemaVersion");
        transformRef = requireText(transformRef, "transformRef");
        definitionFingerprint = requireText(definitionFingerprint, "definitionFingerprint");
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value;
    }

    private static String requireSemver(String value) {
        requireText(value, "version");
        if (!value.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)")) {
            throw new IllegalArgumentException("version must use MAJOR.MINOR.PATCH");
        }
        return value;
    }
}
