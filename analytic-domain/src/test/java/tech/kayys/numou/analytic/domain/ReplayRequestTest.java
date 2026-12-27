package tech.kayys.numou.analytic.domain;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ReplayRequestTest {
    @Test
    void requiresBoundedValidWindow() {
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-01-02T00:00:00Z");
        assertDoesNotThrow(() -> new ReplayRequest("tenant", "producer", from, to, 500));
        assertThrows(IllegalArgumentException.class,
                () -> new ReplayRequest("tenant", "producer", to, from, 500));
        assertThrows(IllegalArgumentException.class,
                () -> new ReplayRequest("tenant", "producer", from, to, 100_001));
    }
}
