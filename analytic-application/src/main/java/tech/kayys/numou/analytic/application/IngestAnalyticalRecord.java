package tech.kayys.numou.analytic.application;

import java.util.Objects;
import tech.kayys.numou.analytic.application.port.EnvelopeFingerprintPort;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/**
 * Application use case for idempotent ingestion. Fingerprints are persisted
 * by the adapter with the source identity so replay and identity conflict
 * checks are atomic at the storage boundary.
 */
public final class IngestAnalyticalRecord {
    private final IngestionStorePort store;
    private final EnvelopeFingerprintPort fingerprint;

    public IngestAnalyticalRecord(IngestionStorePort store, EnvelopeFingerprintPort fingerprint) {
        this.store = Objects.requireNonNull(store, "store");
        this.fingerprint = Objects.requireNonNull(fingerprint, "fingerprint");
    }

    public Result execute(IngestionEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        // Fingerprinting before storage makes content identity explicit to adapters.
        String digest = Objects.requireNonNull(fingerprint.fingerprint(envelope), "fingerprint result");
        if (digest.isBlank()) {
            throw new IllegalStateException("fingerprint adapter returned a blank digest");
        }
        return switch (store.store(envelope)) {
            case STORED -> Result.ACCEPTED;
            case DUPLICATE -> Result.DUPLICATE;
            case IDENTITY_CONFLICT -> Result.IDENTITY_CONFLICT;
        };
    }

    public enum Result {
        ACCEPTED,
        DUPLICATE,
        IDENTITY_CONFLICT
    }
}
