package tech.kayys.numou.analytic.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.domain.projection.ProjectionDefinition;

class ProjectionContractsTest {
    @Test
    void projectionDefinitionIsVersionedAndCarriesSchemaAndOwnership() {
        var definition = new ProjectionDefinition("commerce.daily-orders", "1.0.0", "commerce",
                new SchemaVersion("2.0.0"), new SchemaVersion("1.0.0"),
                "commerce.daily-orders.transform", "sha256:projection");
        assertEquals("commerce", definition.ownerCapability());
        assertEquals("2.0.0", definition.inputSchemaVersion().value());
        assertThrows(IllegalArgumentException.class, () -> new ProjectionDefinition("orders", "latest", "commerce",
                new SchemaVersion("1.0.0"), new SchemaVersion("1.0.0"), "transform", "hash"));
    }
}
