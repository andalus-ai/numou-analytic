package tech.kayys.numou.analytic.domain;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.domain.query.QueryBudget;
import tech.kayys.numou.analytic.domain.query.QueryRequest;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QueryContractsTest {
    @Test
    void queryRequestDefensivelyCopiesSelectedColumns() {
        var columns = new java.util.LinkedHashSet<>(Set.of("gross", "currency"));
        var request = new QueryRequest("tenant-a", "actor-a", "sales", columns, 100, 2_000, false);
        columns.add("secret");
        assertEquals(Set.of("gross", "currency"), request.selectedColumns());
        assertThrows(UnsupportedOperationException.class, () -> request.selectedColumns().add("secret"));
    }

    @Test
    void queryRequestRejectsInvalidLimitsAndMissingIdentity() {
        assertThrows(IllegalArgumentException.class,
                () -> new QueryRequest("tenant-a", "actor-a", "sales", Set.of("gross"), 0, 100, false));
        assertThrows(IllegalArgumentException.class,
                () -> new QueryRequest(" ", "actor-a", "sales", Set.of("gross"), 1, 100, false));
    }

    @Test
    void budgetsCanOnlyBeReducedAndEnforceEveryDimension() {
        var tenant = new QueryBudget(10_000, 30_000, 1_000_000);
        var policy = new QueryBudget(1_000, 5_000, 100_000);
        var effective = tenant.restrict(policy);
        assertEquals(new QueryBudget(1_000, 5_000, 100_000), effective);
        assertTrue(effective.permits(new QueryBudget(500, 2_000, 50_000)));
        assertFalse(effective.permits(new QueryBudget(500, 6_000, 50_000)));
    }
}
