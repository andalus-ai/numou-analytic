package tech.kayys.numou.analytic.application;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.analytic.application.query.*;
import tech.kayys.numou.analytic.domain.query.QueryBudget;
import tech.kayys.numou.analytic.domain.query.QueryRequest;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class GovernedQueryTest {
    @Test
    void deniesBeforeCallingStorageWhenAuthorizationFails() {
        var executed = new AtomicBoolean();
        var useCase = new ExecuteGovernedQuery(
                request -> new QueryAuthorizationPort.AuthorizationDecision(
                        false, null, Set.of(), Set.of(), false, "TENANT_SCOPE_DENIED"),
                request -> new QueryBudget(100, 1_000, 10_000),
                query -> { executed.set(true); return new QueryExecutionPort.QueryResult(List.of(), false, 0); });

        assertThrows(QueryAccessDeniedException.class, () -> useCase.execute(request(false)));
        assertFalse(executed.get());
    }

    @Test
    void enforcesColumnAndExportPermissionsBeforeStorage() {
        var executed = new AtomicBoolean();
        var useCase = new ExecuteGovernedQuery(
                request -> new QueryAuthorizationPort.AuthorizationDecision(
                        true, "policy-v1", Set.of("gross"), Set.of(), false, null),
                request -> new QueryBudget(100, 1_000, 10_000),
                query -> { executed.set(true); return new QueryExecutionPort.QueryResult(List.of(), false, 0); });

        assertThrows(QueryAccessDeniedException.class, () -> useCase.execute(request(false, "gross", "secret")));
        assertThrows(QueryAccessDeniedException.class, () -> useCase.execute(request(true, "gross")));
        assertFalse(executed.get());
    }

    @Test
    void masksAndFiltersAdapterRowsAsDefenseInDepth() {
        var useCase = new ExecuteGovernedQuery(
                request -> new QueryAuthorizationPort.AuthorizationDecision(
                        true, "policy-v2", Set.of("gross"), Set.of("gross"), true, null),
                request -> new QueryBudget(50, 500, 8_000),
                query -> {
                    assertEquals(Set.of("gross"), query.columns());
                    assertEquals(Set.of("gross"), query.maskedColumns());
                    assertEquals(new QueryBudget(50, 500, 8_000), query.budget());
                    assertEquals("tenant-a", query.tenantId());
                    return new QueryExecutionPort.QueryResult(
                            List.of(Map.of("gross", 999, "secret", "must-not-leak")), false, 100);
                });

        var result = useCase.execute(request(true, "gross"));
        assertEquals(List.of(Map.of("gross", "[MASKED]")), result.rows());
    }

    @Test
    void rejectsAdapterResultsThatExceedResourceBudget() {
        var useCase = new ExecuteGovernedQuery(
                request -> new QueryAuthorizationPort.AuthorizationDecision(
                        true, "policy-v3", Set.of("gross"), Set.of(), true, null),
                request -> new QueryBudget(2, 500, 100),
                query -> new QueryExecutionPort.QueryResult(
                        List.of(Map.of("gross", 1), Map.of("gross", 2), Map.of("gross", 3)), false, 50));

        assertThrows(QueryBudgetExceededException.class, () -> useCase.execute(request(true, "gross")));
    }

    private static QueryRequest request(boolean export, String... columns) {
        return new QueryRequest("tenant-a", "actor-a", "sales", Set.of(columns), 500, 2_000, export);
    }
}
