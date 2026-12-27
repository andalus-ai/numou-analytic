package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/**
 * Atomic persistence boundary. Implementations must enforce uniqueness for
 * SourceIdentity and distinguish an identical replay from identity reuse
 * with different content. Implementations must never weaken tenant scope.
 */
public interface IngestionStorePort {
    StoreOutcome store(IngestionEnvelope envelope);

    enum StoreOutcome {
        STORED,
        DUPLICATE,
        IDENTITY_CONFLICT
    }
}
