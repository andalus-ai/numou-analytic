package tech.kayys.numou.analytic.application.query;

import tech.kayys.numou.analytic.domain.query.QueryBudget;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Storage-engine adapter. It must enforce limits in the engine, not only after fetching rows. */
public interface QueryExecutionPort {
    QueryResult execute(AuthorizedQuery query);

    record AuthorizedQuery(
            String tenantId,
            String datasetId,
            Set<String> columns,
            Set<String> maskedColumns,
            QueryBudget budget,
            String policyReference,
            boolean exportRequested) {
        public AuthorizedQuery {
            columns = Set.copyOf(columns);
            maskedColumns = Set.copyOf(maskedColumns);
        }
    }

    record QueryResult(List<Map<String, Object>> rows, boolean truncated, long scannedBytes) {
        public QueryResult {
            rows = rows.stream().map(Map::copyOf).toList();
            if (scannedBytes < 0) throw new IllegalArgumentException("scannedBytes must not be negative");
        }
    }
}
