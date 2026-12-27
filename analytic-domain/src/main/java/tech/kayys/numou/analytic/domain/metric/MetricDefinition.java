package tech.kayys.numou.analytic.domain.metric;

import java.util.Objects;

/**
 * Analytics execution metadata for a domain-owned metric.
 * The formula and semantic interpretation are deliberately not defined here.
 */
public record MetricDefinition(
        String metricId,
        String version,
        String ownerCapability,
        String description,
        String unit,
        String inputContractRef,
        String definitionFingerprint) {
    public MetricDefinition {
        metricId = requireText(metricId, "metricId");
        version = requireSemver(version);
        ownerCapability = requireText(ownerCapability, "ownerCapability");
        description = requireText(description, "description");
        unit = requireText(unit, "unit");
        inputContractRef = requireText(inputContractRef, "inputContractRef");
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
