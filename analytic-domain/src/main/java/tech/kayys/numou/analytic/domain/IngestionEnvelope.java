package tech.kayys.numou.analytic.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable, transport-neutral envelope for one producer-owned source fact.
 * Payload bytes are opaque; Analytics does not reinterpret domain semantics
 * at this boundary.
 */
public record IngestionEnvelope(
        SourceIdentity identity,
        SchemaVersion schemaVersion,
        Instant occurredAt,
        Instant receivedAt,
        String contentType,
        byte[] payload) {

    public IngestionEnvelope {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(schemaVersion, "schemaVersion");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(receivedAt, "receivedAt");
        Objects.requireNonNull(contentType, "contentType");
        Objects.requireNonNull(payload, "payload");

        if (receivedAt.isBefore(occurredAt)) {
            throw new IllegalArgumentException("receivedAt must not precede occurredAt");
        }
        if (contentType.isBlank()) {
            throw new IllegalArgumentException("contentType must not be blank");
        }
        if (payload.length == 0) {
            throw new IllegalArgumentException("payload must not be empty");
        }
        payload = payload.clone();
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
