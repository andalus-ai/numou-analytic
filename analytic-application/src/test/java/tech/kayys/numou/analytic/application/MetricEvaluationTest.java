package tech.kayys.numou.analytic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.metric.EvaluateMetric;
import tech.kayys.numou.analytic.domain.lineage.LineageRecord;
import tech.kayys.numou.analytic.domain.metric.MetricDefinition;
import tech.kayys.numou.analytic.domain.metric.MetricEvaluationRequest;
import tech.kayys.numou.analytic.domain.metric.MetricValue;

class MetricEvaluationTest {
    @Test
    void evaluatesDomainOwnedMetricAndRecordsLineage() {
        Instant now = Instant.parse("2026-12-28T00:00:00Z");
        var definition = new MetricDefinition("commerce.order-count", "1.0.0", "commerce",
                "Accepted orders", "orders", "commerce.order-facts@1.0.0", "sha256:metric");
        var request = new MetricEvaluationRequest("tenant-a", "snapshot-1",
                now.minusSeconds(3600), now, Map.of("channel", "online"));
        AtomicReference<LineageRecord> recorded = new AtomicReference<>();
        var useCase = new EvaluateMetric((d, r) -> new MetricValue(d.metricId(), d.version(),
                r.inputSnapshotId(), "metric-result-1", new BigDecimal("12.000"), d.unit(), now), recorded::set);

        var value = useCase.execute(definition, request);
        assertEquals(new BigDecimal("12"), value.value());
        assertEquals(LineageRecord.ArtifactType.METRIC, recorded.get().artifactType());
        assertEquals("commerce", recorded.get().ownerCapability());
        assertEquals("snapshot-1", recorded.get().inputSnapshotId());
        assertEquals("metric-result-1", recorded.get().outputReference());
    }

    @Test
    void rejectsValueThatDoesNotMatchMetricContract() {
        Instant now = Instant.parse("2026-12-28T00:00:00Z");
        var definition = new MetricDefinition("commerce.order-count", "1.0.0", "commerce",
                "Accepted orders", "orders", "commerce.order-facts@1.0.0", "sha256:metric");
        var request = new MetricEvaluationRequest("tenant-a", "snapshot-1", now.minusSeconds(10), now, Map.of());
        var useCase = new EvaluateMetric((d, r) -> new MetricValue(d.metricId(), "2.0.0",
                r.inputSnapshotId(), "metric-result-2", BigDecimal.ONE, d.unit(), now), ignored -> { });
        assertThrows(IllegalStateException.class, () -> useCase.execute(definition, request));
    }
}
