package tech.kayys.numou.analytic.application.projection;

import java.util.Objects;
import tech.kayys.numou.analytic.application.port.LineageRecorderPort;
import tech.kayys.numou.analytic.application.port.ProjectionExecutionPort;
import tech.kayys.numou.analytic.domain.lineage.LineageRecord;
import tech.kayys.numou.analytic.domain.projection.ProjectionDefinition;
import tech.kayys.numou.analytic.domain.projection.ProjectionRequest;
import tech.kayys.numou.analytic.domain.projection.ProjectionResult;

/** Coordinates deterministic projection execution and its lineage edge. */
public final class BuildAnalyticalProjection {
    private final ProjectionExecutionPort executor;
    private final LineageRecorderPort lineage;

    public BuildAnalyticalProjection(ProjectionExecutionPort executor, LineageRecorderPort lineage) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.lineage = Objects.requireNonNull(lineage, "lineage");
    }

    public ProjectionResult execute(ProjectionDefinition definition, ProjectionRequest request) {
        Objects.requireNonNull(definition, "definition");
        Objects.requireNonNull(request, "request");
        if (!definition.ownerCapability().equals(request.sourceCapability())) {
            throw new IllegalArgumentException("projection owner must match the source capability");
        }
        ProjectionResult result = Objects.requireNonNull(executor.execute(definition, request), "projection result");
        if (!definition.projectionId().equals(result.projectionId())
                || !definition.version().equals(result.projectionVersion())
                || !request.inputSnapshotId().equals(result.inputSnapshotId())) {
            throw new IllegalStateException("projection adapter returned a result for a different contract or input");
        }
        lineage.record(new LineageRecord(request.tenantId(), LineageRecord.ArtifactType.PROJECTION,
                definition.projectionId(), definition.version(), definition.ownerCapability(),
                request.inputSnapshotId(), result.outputSnapshotId(), definition.definitionFingerprint(),
                result.producedAt()));
        return result;
    }
}
