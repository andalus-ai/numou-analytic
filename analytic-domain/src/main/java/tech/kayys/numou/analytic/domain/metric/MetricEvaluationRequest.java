package tech.kayys.numou.analytic.domain.metric;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Deterministic evaluation input: immutable snapshot, bounded time range and sorted dimensions. */
public record MetricEvaluationRequest(
        String tenantId,
        String inputSnapshotId,
        Instant fromInclusive,
        Instant toExclusive,
        Map<String, String> dimensions) {
    public MetricEvaluationRequest {
        tenantId = requireText(tenantId, "tenantId");
        inputSnapshotId = requireText(inputSnapshotId, "inputSnapshotId");
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("fromInclusive must precede toExclusive");
        }
        Objects.requireNonNull(dimensions, "dimensions");
        TreeMap<String, String> normalized = new TreeMap<>();
        dimensions.forEach((key, value) -> normalized.put(requireText(key, "dimension key"),
                requireText(value, "dimension value")));
        dimensions = Collections.unmodifiableMap(normalized);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value;
    }
}
