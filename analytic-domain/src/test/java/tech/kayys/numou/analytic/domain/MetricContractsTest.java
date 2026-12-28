package tech.kayys.numou.analytic.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.domain.metric.MetricDefinition;
import tech.kayys.numou.analytic.domain.metric.MetricEvaluationRequest;

class MetricContractsTest {
    @Test
    void metricDefinitionRequiresOwnerVersionAndDefinitionFingerprint() {
        assertDoesNotThrow(() -> new MetricDefinition("commerce.order-count", "1.2.0", "commerce",
                "Count of accepted orders", "orders", "commerce.order-facts@2.0.0", "sha256:definition"));
        assertThrows(IllegalArgumentException.class, () -> new MetricDefinition("orders", "v1", "commerce",
                "Order count", "orders", "orders@1", "sha256:x"));
    }

    @Test
    void evaluationRequestNormalizesDimensionsAndIsImmutable() {
        Map<String, String> dimensions = new LinkedHashMap<>();
        dimensions.put("region", "west");
        dimensions.put("channel", "online");
        var request = new MetricEvaluationRequest("tenant-a", "snapshot-1",
                Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-02T00:00:00Z"), dimensions);
        assertEquals("channel", request.dimensions().keySet().iterator().next());
        assertThrows(UnsupportedOperationException.class, () -> request.dimensions().put("x", "y"));
        assertThrows(IllegalArgumentException.class, () -> new MetricEvaluationRequest("tenant-a", "snapshot-1",
                Instant.parse("2026-01-02T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"), Map.of()));
    }
}
