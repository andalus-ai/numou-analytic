package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.metric.MetricDefinition;
import tech.kayys.numou.analytic.domain.metric.MetricEvaluationRequest;
import tech.kayys.numou.analytic.domain.metric.MetricValue;

/** Executes domain-owned metric semantics using a deterministic adapter. */
public interface MetricEvaluationPort {
    MetricValue evaluate(MetricDefinition definition, MetricEvaluationRequest request);
}
