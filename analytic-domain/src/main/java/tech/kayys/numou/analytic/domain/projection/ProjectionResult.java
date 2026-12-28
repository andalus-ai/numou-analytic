package tech.kayys.numou.analytic.domain.projection;

import java.time.Instant;
import java.util.Objects;

/** Immutable reference to the materialized output of a projection. */
public record ProjectionResult(
        String projectionId,
        String projectionVersion,
        String inputSnapshotId,
        String outputSnapshotId,
        String outputFingerprint,
        Instant producedAt) {
    public ProjectionResult {
        Objects.requireNonNull(projectionId, "projectionId");
        Objects.requireNonNull(projectionVersion, "projectionVersion");
        Objects.requireNonNull(inputSnapshotId, "inputSnapshotId");
        Objects.requireNonNull(outputSnapshotId, "outputSnapshotId");
        Objects.requireNonNull(outputFingerprint, "outputFingerprint");
        Objects.requireNonNull(producedAt, "producedAt");
        if (projectionId.isBlank() || projectionVersion.isBlank() || inputSnapshotId.isBlank()
                || outputSnapshotId.isBlank() || outputFingerprint.isBlank()) {
            throw new IllegalArgumentException("projection result references must not be blank");
        }
    }
}
