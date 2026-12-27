package tech.kayys.numou.analytic.domain.projection;

import java.time.Instant;
import java.util.Objects;

/** One projection attempt against an immutable input snapshot. */
public record ProjectionRequest(
        String tenantId,
        String sourceCapability,
        String inputSnapshotId,
        Instant requestedAt) {
    public ProjectionRequest {
        tenantId = requireText(tenantId, "tenantId");
        sourceCapability = requireText(sourceCapability, "sourceCapability");
        inputSnapshotId = requireText(inputSnapshotId, "inputSnapshotId");
        Objects.requireNonNull(requestedAt, "requestedAt");
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value;
    }
}
