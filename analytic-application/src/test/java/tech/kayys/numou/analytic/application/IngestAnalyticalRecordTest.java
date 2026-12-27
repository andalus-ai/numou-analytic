package tech.kayys.numou.analytic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.application.port.QuarantinePort;
import tech.kayys.numou.analytic.application.port.SchemaCompatibilityPort;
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
        IngestAnalyticalRecord useCase = useCase(store,
                ignored -> SchemaCompatibilityPort.CompatibilityResult.COMPATIBLE,
                (envelope, reason) -> { });

        assertEquals(IngestAnalyticalRecord.Result.ACCEPTED, useCase.execute(envelope()));
        assertEquals("sha256:abc", persistedFingerprint.get());
        outcome.set(IngestionStorePort.StoreOutcome.DUPLICATE);
        assertEquals(IngestAnalyticalRecord.Result.DUPLICATE, useCase.execute(envelope()));
        outcome.set(IngestionStorePort.StoreOutcome.IDENTITY_CONFLICT);
        assertEquals(IngestAnalyticalRecord.Result.IDENTITY_CONFLICT, useCase.execute(envelope()));
    }

    @Test
    void quarantinesUnknownOrIncompatibleSchemasBeforePersistence() {
        AtomicReference<QuarantinePort.Reason> quarantined = new AtomicReference<>();
        AtomicReference<Integer> writes = new AtomicReference<>(0);
        IngestionStorePort store = (envelope, digest) -> {
            writes.set(writes.get() + 1);
            return IngestionStorePort.StoreOutcome.STORED;
        };
        AtomicReference<SchemaCompatibilityPort.CompatibilityResult> schema =
                new AtomicReference<>(SchemaCompatibilityPort.CompatibilityResult.UNKNOWN_SCHEMA);
        IngestAnalyticalRecord useCase = useCase(store, ignored -> schema.get(),
                (envelope, reason) -> quarantined.set(reason));

        assertEquals(IngestAnalyticalRecord.Result.QUARANTINED, useCase.execute(envelope()));
        assertEquals(QuarantinePort.Reason.UNKNOWN_SCHEMA, quarantined.get());
        schema.set(SchemaCompatibilityPort.CompatibilityResult.INCOMPATIBLE);
        assertEquals(IngestAnalyticalRecord.Result.QUARANTINED, useCase.execute(envelope()));
        assertEquals(QuarantinePort.Reason.INCOMPATIBLE_SCHEMA, quarantined.get());
        assertEquals(0, writes.get());
    }

    @Test
    void rejectsMissingFingerprintResult() {
        IngestAnalyticalRecord useCase = new IngestAnalyticalRecord(
                (ignored, digest) -> IngestionStorePort.StoreOutcome.STORED,
                ignored -> " ",
                ignored -> SchemaCompatibilityPort.CompatibilityResult.COMPATIBLE,
                (envelope, reason) -> { });
        assertThrows(IllegalStateException.class, () -> useCase.execute(envelope()));
    }

    private IngestAnalyticalRecord useCase(
            IngestionStorePort store,
            SchemaCompatibilityPort schemas,
            QuarantinePort quarantine) {
        return new IngestAnalyticalRecord(store, ignored -> "sha256:abc", schemas, quarantine);
    }

    private IngestionEnvelope envelope() {
        Instant time = Instant.parse("2026-12-28T00:00:00Z");
        return new IngestionEnvelope(
                new SourceIdentity("tenant-1", "commerce", "order-1"),
                new SchemaVersion("1.0.0"), time, time, "application/json", new byte[]{1});
    }
}
