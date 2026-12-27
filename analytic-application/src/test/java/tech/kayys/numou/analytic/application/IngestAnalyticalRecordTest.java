package tech.kayys.numou.analytic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;
import tech.kayys.numou.analytic.domain.SchemaVersion;
import tech.kayys.numou.analytic.domain.SourceIdentity;

class IngestAnalyticalRecordTest {
    @Test
    void mapsStoreOutcomesWithoutConflatingReplayAndIdentityConflict() {
        AtomicReference<IngestionStorePort.StoreOutcome> outcome =
                new AtomicReference<>(IngestionStorePort.StoreOutcome.STORED);
        AtomicReference<String> persistedFingerprint = new AtomicReference<>();
        IngestionStorePort store = (envelope, fingerprint) -> {
            persistedFingerprint.set(fingerprint);
            return outcome.get();
        };
        IngestAnalyticalRecord useCase = new IngestAnalyticalRecord(store, ignored -> "sha256:abc");

        assertEquals(IngestAnalyticalRecord.Result.ACCEPTED, useCase.execute(envelope()));
        assertEquals("sha256:abc", persistedFingerprint.get());
        outcome.set(IngestionStorePort.StoreOutcome.DUPLICATE);
        assertEquals(IngestAnalyticalRecord.Result.DUPLICATE, useCase.execute(envelope()));
        outcome.set(IngestionStorePort.StoreOutcome.IDENTITY_CONFLICT);
        assertEquals(IngestAnalyticalRecord.Result.IDENTITY_CONFLICT, useCase.execute(envelope()));
    }

    @Test
    void rejectsMissingFingerprintResult() {
        IngestAnalyticalRecord useCase = new IngestAnalyticalRecord(
                (ignored, digest) -> IngestionStorePort.StoreOutcome.STORED, ignored -> " ");
        assertThrows(IllegalStateException.class, () -> useCase.execute(envelope()));
    }

    private IngestionEnvelope envelope() {
        Instant time = Instant.parse("2026-12-28T00:00:00Z");
        return new IngestionEnvelope(
                new SourceIdentity("tenant-1", "commerce", "order-1"),
                new SchemaVersion("1.0.0"), time, time, "application/json", new byte[]{1});
    }
}
