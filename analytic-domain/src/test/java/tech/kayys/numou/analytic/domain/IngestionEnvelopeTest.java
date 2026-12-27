package tech.kayys.numou.analytic.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class IngestionEnvelopeTest {
    private static final Instant OCCURRED = Instant.parse("2026-12-28T00:00:00Z");
    private static final Instant RECEIVED = Instant.parse("2026-12-28T00:00:01Z");

    @Test
    void requiresCompleteTenantQualifiedSourceIdentity() {
        assertThrows(IllegalArgumentException.class, () -> new SourceIdentity(" ", "commerce", "order-1"));
        assertThrows(NullPointerException.class, () -> new SourceIdentity("tenant-1", null, "order-1"));
    }

    @Test
    void requiresSemanticSchemaVersion() {
        assertThrows(IllegalArgumentException.class, () -> new SchemaVersion("v1"));
        assertDoesNotThrow(() -> new SchemaVersion("1.0.0"));
    }

    @Test
    void rejectsReceivedTimeBeforeOccurredTime() {
        assertThrows(IllegalArgumentException.class, () -> envelope(
                Instant.parse("2026-12-27T23:59:59Z"), RECEIVED, new byte[]{1}));
    }

    @Test
    void defensivelyCopiesPayloadOnInputAndOutput() {
        byte[] payload = {1, 2, 3};
        IngestionEnvelope envelope = envelope(OCCURRED, RECEIVED, payload);
        payload[0] = 9;
        byte[] returned = envelope.payload();
        returned[1] = 9;

        assertArrayEquals(new byte[]{1, 2, 3}, envelope.payload());
    }

    @Test
    void rejectsEmptyPayloadAndBlankContentType() {
        assertThrows(IllegalArgumentException.class, () -> envelope(OCCURRED, RECEIVED, new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> new IngestionEnvelope(
                new SourceIdentity("tenant-1", "commerce", "order-1"),
                new SchemaVersion("1.0.0"), OCCURRED, RECEIVED, " ", new byte[]{1}));
    }

    private IngestionEnvelope envelope(Instant occurredAt, Instant receivedAt, byte[] payload) {
        return new IngestionEnvelope(
                new SourceIdentity("tenant-1", "commerce", "order-1"),
                new SchemaVersion("1.0.0"), occurredAt, receivedAt, "application/json", payload);
    }
}
