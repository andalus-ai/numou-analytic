package tech.kayys.numou.analytic.domain;

import java.time.Instant;
import java.util.Objects;

/** Explicitly bounded replay window. Limits are mandatory to prevent unbounded backfills. */
public record ReplayRequest(
        String tenantId,
        String producerId,
        Instant fromInclusive,
        Instant toExclusive,
        int maxRecords) {
    public ReplayRequest {
        tenantId = requireText(tenantId, "tenantId");
        producerId = requireText(producerId, "producerId");
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("fromInclusive must precede toExclusive");
        }
        if (maxRecords < 1 || maxRecords > 100_000) {
            throw new IllegalArgumentException("maxRecords must be between 1 and 100000");
        }
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return value;
    }
}
