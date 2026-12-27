package tech.kayys.numou.analytic.application.metric;

import java.util.Objects;
import tech.kayys.numou.analytic.application.port.LineageRecorderPort;
import tech.kayys.numou.analytic.application.port.MetricEvaluationPort;
import tech.kayys.numou.analytic.domain.lineage.LineageRecord;
import tech.kayys.numou.analytic.domain.metric.MetricDefinition;
import tech.kayys.numou.analytic.domain.metric.MetricEvaluationRequest;
import tech.kayys.numou.analytic.domain.metric.MetricValue;

/** Evaluates a domain-owned metric version and records its source lineage. */
public final class EvaluateMetric {
    private final MetricEvaluationPort evaluator;
    private final LineageRecorderPort lineage;

    public EvaluateMetric(MetricEvaluationPort evaluator, LineageRecorderPort lineage) {
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator");
        this.lineage = Objects.requireNonNull(lineage, "lineage");
    }

    public MetricValue execute(MetricDefinition definition, MetricEvaluationRequest request) {
        Objects.requireNonNull(definition, "definition");
        Objects.requireNonNull(request, "request");
        MetricValue value = Objects.requireNonNull(evaluator.evaluate(definition, request), "metric value");
        if (!definition.metricId().equals(value.metricId())
                || !definition.version().equals(value.metricVersion())
                || !definition.unit().equals(value.unit())
                || !request.inputSnapshotId().equals(value.inputSnapshotId())) {
            throw new IllegalStateException("metric adapter returned a value for a different definition or input");
        }
        lineage.record(new LineageRecord(request.tenantId(), LineageRecord.ArtifactType.METRIC,
                definition.metricId(), definition.version(), definition.ownerCapability(),
                request.inputSnapshotId(), request.inputSnapshotId(), definition.definitionFingerprint(),
                value.evaluatedAt()));
        return value;
    }
}
