package tech.kayys.numou.analytic.domain.lineage;

import java.time.Instant;
import java.util.Objects;

/** Minimal immutable lineage edge from an input snapshot to an analytical output. */
public record LineageRecord(
        String tenantId,
        ArtifactType artifactType,
        String artifactId,
        String artifactVersion,
        String ownerCapability,
        String inputSnapshotId,
        String outputSnapshotId,
        String definitionFingerprint,
        Instant recordedAt) {
    public LineageRecord {
        tenantId = requireText(tenantId, "tenantId");
        Objects.requireNonNull(artifactType, "artifactType");
        artifactId = requireText(artifactId, "artifactId");
        artifactVersion = requireText(artifactVersion, "artifactVersion");
        ownerCapability = requireText(ownerCapability, "ownerCapability");
        inputSnapshotId = requireText(inputSnapshotId, "inputSnapshotId");
        outputSnapshotId = requireText(outputSnapshotId, "outputSnapshotId");
        definitionFingerprint = requireText(definitionFingerprint, "definitionFingerprint");
        Objects.requireNonNull(recordedAt, "recordedAt");
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value;
    }

    public enum ArtifactType { PROJECTION, METRIC }
}
