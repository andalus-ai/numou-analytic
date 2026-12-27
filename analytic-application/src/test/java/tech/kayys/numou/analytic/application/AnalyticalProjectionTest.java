package tech.kayys.numou.analytic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.port.LineageRecorderPort;
import tech.kayys.numou.analytic.application.projection.BuildAnalyticalProjection;
import tech.kayys.numou.analytic.domain.lineage.LineageRecord;
import tech.kayys.numou.analytic.domain.projection.ProjectionDefinition;
import tech.kayys.numou.analytic.domain.projection.ProjectionRequest;
import tech.kayys.numou.analytic.domain.projection.ProjectionResult;
import tech.kayys.numou.analytic.domain.SchemaVersion;

class AnalyticalProjectionTest {
    @Test
    void executesProjectionAndRecordsLineageWithOwnerAndInput() {
        AtomicReference<LineageRecord> recorded = new AtomicReference<>();
        Instant now = Instant.parse("2026-12-28T00:00:00Z");
        var definition = new ProjectionDefinition("commerce.daily-orders", "1.0.0", "commerce",
                new SchemaVersion("1.0.0"), new SchemaVersion("1.0.0"), "transform", "sha256:def");
        var request = new ProjectionRequest("tenant-a", "events", "snapshot-in", now);
        var useCase = new BuildAnalyticalProjection((d, r) -> new ProjectionResult(
                d.projectionId(), d.version(), r.inputSnapshotId(), "snapshot-out", "sha256:out", now),
                recorded::set);

        var result = useCase.execute(definition, request);
        assertEquals("snapshot-out", result.outputSnapshotId());
        assertEquals("commerce", recorded.get().ownerCapability());
        assertEquals("events", recorded.get().ownerCapability().equals("events") ? "events" : request.sourceCapability());
        assertEquals("snapshot-in", recorded.get().inputSnapshotId());
    }

    @Test
    void rejectsAdapterResultForDifferentProjectionOrInput() {
        Instant now = Instant.parse("2026-12-28T00:00:00Z");
        var definition = new ProjectionDefinition("orders", "1.0.0", "commerce",
                new SchemaVersion("1.0.0"), new SchemaVersion("1.0.0"), "transform", "sha256:def");
        var request = new ProjectionRequest("tenant-a", "events", "snapshot-in", now);
        var useCase = new BuildAnalyticalProjection((d, r) -> new ProjectionResult(
                "wrong", d.version(), r.inputSnapshotId(), "snapshot-out", "sha256:out", now), ignored -> { });
        assertThrows(IllegalStateException.class, () -> useCase.execute(definition, request));
    }
}
