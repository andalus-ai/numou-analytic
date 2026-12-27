package tech.kayys.numou.analytic.domain;

import java.time.Instant;
import java.util.Objects;

/** Opaque resumable checkpoint scoped to one tenant and producer. */
public record ReplayCheckpoint(String tenantId, String producerId, String cursor, Instant updatedAt) {
    public ReplayCheckpoint {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(producerId, "producerId");
        Objects.requireNonNull(cursor, "cursor");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (tenantId.isBlank() || producerId.isBlank() || cursor.isBlank()) {
            throw new IllegalArgumentException("checkpoint fields must not be blank");
        }
    }
}
