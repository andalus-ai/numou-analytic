package tech.kayys.numou.analytic.domain.metric;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** A computed value tied to the exact metric definition and input snapshot. */
public record MetricValue(
        String metricId,
        String metricVersion,
        String inputSnapshotId,
        String resultReference,
        BigDecimal value,
        String unit,
        Instant evaluatedAt) {
    public MetricValue {
        Objects.requireNonNull(metricId, "metricId");
        Objects.requireNonNull(metricVersion, "metricVersion");
        Objects.requireNonNull(inputSnapshotId, "inputSnapshotId");
        Objects.requireNonNull(resultReference, "resultReference");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(unit, "unit");
        Objects.requireNonNull(evaluatedAt, "evaluatedAt");
        if (metricId.isBlank() || metricVersion.isBlank() || inputSnapshotId.isBlank() || resultReference.isBlank() || unit.isBlank()) {
            throw new IllegalArgumentException("metric value references and unit must not be blank");
        }
        value = value.stripTrailingZeros();
    }
}
