package tech.kayys.numou.analytic.adapter.memory;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.port.IngestionStorePort.StoreOutcome;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;
import tech.kayys.numou.analytic.domain.SchemaVersion;
import tech.kayys.numou.analytic.domain.SourceIdentity;

class InMemoryIngestionStoreTest {
    @Test
    void distinguishesFirstWriteReplayAndChangedPayload() {
        InMemoryIngestionStore store = new InMemoryIngestionStore();
        IngestionEnvelope first = envelope("tenant-a", "record-1", 1);
        assertEquals(StoreOutcome.STORED, store.store(first, "sha256:a"));
        assertEquals(StoreOutcome.DUPLICATE, store.store(first, "sha256:a"));
        assertEquals(StoreOutcome.IDENTITY_CONFLICT, store.store(first, "sha256:b"));
        assertEquals(1, store.size());
    }

    @Test
    void tenantIsPartOfTheUniquenessBoundary() {
        InMemoryIngestionStore store = new InMemoryIngestionStore();
        assertEquals(StoreOutcome.STORED, store.store(envelope("tenant-a", "same-id", 1), "sha256:a"));
        assertEquals(StoreOutcome.STORED, store.store(envelope("tenant-b", "same-id", 1), "sha256:a"));
        assertEquals(2, store.size());
    }

    @Test
    void concurrentFirstWritesHaveExactlyOneWinner() throws Exception {
        InMemoryIngestionStore store = new InMemoryIngestionStore();
        var executor = Executors.newFixedThreadPool(12);
        try {
            List<java.util.concurrent.Future<StoreOutcome>> futures = new ArrayList<>();
            for (int i = 0; i < 48; i++) {
                futures.add(executor.submit(() -> store.store(envelope("tenant-a", "race", 1), "sha256:stable")));
            }
            int stored = 0, duplicate = 0;
            for (var future : futures) {
                if (future.get(5, TimeUnit.SECONDS) == StoreOutcome.STORED) stored++;
                else duplicate++;
            }
            assertEquals(1, stored);
            assertEquals(47, duplicate);
            assertEquals(1, store.size());
        } finally {
            executor.shutdownNow();
        }
    }

    private IngestionEnvelope envelope(String tenant, String id, int value) {
        Instant now = Instant.parse("2026-12-28T00:00:00Z");
        return new IngestionEnvelope(new SourceIdentity(tenant, "producer", id),
                new SchemaVersion("1.0.0"), now, now, "application/octet-stream", new byte[]{(byte) value});
    }
}
