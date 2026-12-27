package tech.kayys.numou.analytic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.port.EnvelopeFingerprintPort;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;
import tech.kayys.numou.analytic.domain.SchemaVersion;
import tech.kayys.numou.analytic.domain.SourceIdentity;

class IngestAnalyticalRecordTest {
    @Test
    void mapsStoreOutcomesWithoutConflatingReplayAndIdentityConflict() {
        AtomicReference<IngestionStorePort.StoreOutcome> outcome =
                new AtomicReference<>(IngestionStorePort.StoreOutcome.STORED);
        IngestionStorePort store = ignored -> outcome.get();
        EnvelopeFingerprintPort fingerprint = ignored -> "sha256:abc";
        IngestAnalyticalRecord useCase = new IngestAnalyticalRecord(store, fingerprint);

        assertEquals(IngestAnalyticalRecord.Result.ACCEPTED, useCase.execute(envelope()));
        outcome.set(IngestionStorePort.StoreOutcome.DUPLICATE);
        assertEquals(IngestAnalyticalRecord.Result.DUPLICATE, useCase.execute(envelope()));
        outcome.set(IngestionStorePort.StoreOutcome.IDENTITY_CONFLICT);
        assertEquals(IngestAnalyticalRecord.Result.IDENTITY_CONFLICT, useCase.execute(envelope()));
    }

    @Test
    void rejectsMissingFingerprintResult() {
        IngestAnalyticalRecord useCase = new IngestAnalyticalRecord(
                ignored -> IngestionStorePort.StoreOutcome.STORED, ignored -> " ");
        assertThrows(IllegalStateException.class, () -> useCase.execute(envelope()));
    }

    private IngestionEnvelope envelope() {
        Instant time = Instant.parse("2026-12-28T00:00:00Z");
        return new IngestionEnvelope(
                new SourceIdentity("tenant-1", "commerce", "order-1"),
                new SchemaVersion("1.0.0"), time, time, "application/json", new byte[]{1});
    }
}
