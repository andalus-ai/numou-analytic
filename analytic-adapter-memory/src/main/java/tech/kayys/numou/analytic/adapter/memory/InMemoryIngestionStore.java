package tech.kayys.numou.analytic.adapter.memory;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;
import tech.kayys.numou.analytic.domain.SourceIdentity;

/**
 * Deterministic test/development adapter. compute() makes identity comparison and
 * insertion atomic within this process; this adapter is not a durable store.
 */
public final class InMemoryIngestionStore implements IngestionStorePort {
    private final ConcurrentMap<SourceIdentity, StoredRecord> records = new ConcurrentHashMap<>();

    @Override
    public StoreOutcome store(IngestionEnvelope envelope, String contentFingerprint) {
        Objects.requireNonNull(envelope, "envelope");
        Objects.requireNonNull(contentFingerprint, "contentFingerprint");
        if (contentFingerprint.isBlank()) {
            throw new IllegalArgumentException("contentFingerprint must not be blank");
        }

        StoreOutcome[] outcome = new StoreOutcome[1];
        records.compute(envelope.identity(), (identity, existing) -> {
            if (existing == null) {
                outcome[0] = StoreOutcome.STORED;
                return new StoredRecord(contentFingerprint, envelope);
            }
            if (existing.fingerprint().equals(contentFingerprint)) {
                outcome[0] = StoreOutcome.DUPLICATE;
            } else {
                outcome[0] = StoreOutcome.IDENTITY_CONFLICT;
            }
            return existing;
        });
        return outcome[0];
    }

    public int size() {
        return records.size();
    }

    public boolean contains(SourceIdentity identity) {
        return records.containsKey(identity);
    }

    private record StoredRecord(String fingerprint, IngestionEnvelope envelope) {}
}
