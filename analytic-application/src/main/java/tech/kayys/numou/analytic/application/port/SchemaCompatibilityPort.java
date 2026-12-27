package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/** Validates a producer schema against the registered contract for its source. */
public interface SchemaCompatibilityPort {
    CompatibilityResult validate(IngestionEnvelope envelope);

    enum CompatibilityResult {
        COMPATIBLE,
        UNKNOWN_SCHEMA,
        INCOMPATIBLE
    }
}
