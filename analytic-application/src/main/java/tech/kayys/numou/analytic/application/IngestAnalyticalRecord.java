package tech.kayys.numou.analytic.application;

import java.util.Objects;
import tech.kayys.numou.analytic.application.port.EnvelopeFingerprintPort;
import tech.kayys.numou.analytic.application.port.IngestionStorePort;
import tech.kayys.numou.analytic.application.port.QuarantinePort;
import tech.kayys.numou.analytic.application.port.SchemaCompatibilityPort;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/** Application use case for tenant-qualified, schema-governed, idempotent ingestion. */
public final class IngestAnalyticalRecord {
    private final IngestionStorePort store;
    private final EnvelopeFingerprintPort fingerprint;
    private final SchemaCompatibilityPort schemas;
    private final QuarantinePort quarantine;

    public IngestAnalyticalRecord(
            IngestionStorePort store,
            EnvelopeFingerprintPort fingerprint,
            SchemaCompatibilityPort schemas,
            QuarantinePort quarantine) {
        this.store = Objects.requireNonNull(store, "store");
        this.fingerprint = Objects.requireNonNull(fingerprint, "fingerprint");
        this.schemas = Objects.requireNonNull(schemas, "schemas");
        this.quarantine = Objects.requireNonNull(quarantine, "quarantine");
    }

    public Result execute(IngestionEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        SchemaCompatibilityPort.CompatibilityResult compatibility = schemas.validate(envelope);
        if (compatibility != SchemaCompatibilityPort.CompatibilityResult.COMPATIBLE) {
            QuarantinePort.Reason reason = compatibility == SchemaCompatibilityPort.CompatibilityResult.UNKNOWN_SCHEMA
                    ? QuarantinePort.Reason.UNKNOWN_SCHEMA
                    : QuarantinePort.Reason.INCOMPATIBLE_SCHEMA;
            quarantine.quarantine(envelope, reason);
            return Result.QUARANTINED;
        }

        String digest = Objects.requireNonNull(fingerprint.fingerprint(envelope), "fingerprint result");
        if (digest.isBlank()) {
            throw new IllegalStateException("fingerprint adapter returned a blank digest");
        }
        return switch (store.store(envelope, digest)) {
            case STORED -> Result.ACCEPTED;
            case DUPLICATE -> Result.DUPLICATE;
            case IDENTITY_CONFLICT -> Result.IDENTITY_CONFLICT;
        };
    }

    public enum Result {
        ACCEPTED,
        DUPLICATE,
        IDENTITY_CONFLICT,
        QUARANTINED
    }
}
