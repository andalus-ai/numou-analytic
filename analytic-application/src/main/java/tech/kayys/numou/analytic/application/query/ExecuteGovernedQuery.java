package tech.kayys.numou.analytic.application.query;

import tech.kayys.numou.analytic.domain.query.QueryBudget;
import tech.kayys.numou.analytic.domain.query.QueryRequest;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Objects;

/** Authorize and constrain a logical query before any storage adapter is invoked. */
public final class ExecuteGovernedQuery {
    private static final String MASKED_VALUE = "[MASKED]";
    private final QueryAuthorizationPort authorization;
    private final QueryBudgetPolicyPort budgets;
    private final QueryExecutionPort execution;

    public ExecuteGovernedQuery(
            QueryAuthorizationPort authorization,
            QueryBudgetPolicyPort budgets,
            QueryExecutionPort execution) {
        this.authorization = Objects.requireNonNull(authorization);
        this.budgets = Objects.requireNonNull(budgets);
        this.execution = Objects.requireNonNull(execution);
    }

    public QueryExecutionPort.QueryResult execute(QueryRequest request) {
        Objects.requireNonNull(request, "request");
        var decision = Objects.requireNonNull(authorization.authorize(request), "authorization decision");
        if (!decision.allowed()) {
            throw new QueryAccessDeniedException(decision.denialCode());
        }

        var columns = new LinkedHashSet<>(request.selectedColumns());
        if (!decision.allowedColumns().containsAll(columns)) {
            throw new QueryAccessDeniedException("COLUMN_NOT_AUTHORIZED");
        }
        if (request.exportRequested() && !decision.exportAllowed()) {
            throw new QueryAccessDeniedException("EXPORT_NOT_AUTHORIZED");
        }

        var ceiling = Objects.requireNonNull(budgets.resolveCeiling(request), "query budget ceiling");
        var requested = new QueryBudget(
                request.requestedRowLimit(),
                request.requestedTimeoutMillis(),
                ceiling.maxScannedBytes());
        var effective = requested.restrict(ceiling);
        var maskedColumns = new LinkedHashSet<>(decision.maskedColumns());
        maskedColumns.retainAll(columns);

        var result = Objects.requireNonNull(execution.execute(new QueryExecutionPort.AuthorizedQuery(
                request.tenantId(),
                request.datasetId(),
                columns,
                maskedColumns,
                effective,
                decision.policyReference(),
                request.exportRequested())), "query result");

        if (result.rows().size() > effective.maxRows() || result.scannedBytes() > effective.maxScannedBytes()) {
            throw new QueryBudgetExceededException();
        }
        java.util.List<java.util.Map<String, Object>> safeRows = result.rows().stream().map(row -> {
            var safe = new LinkedHashMap<String, Object>();
            for (String column : columns) {
                if (row.containsKey(column)) {
                    safe.put(column, maskedColumns.contains(column) ? MASKED_VALUE : row.get(column));
                }
            }
            return (java.util.Map<String, Object>) safe;
        }).toList();
        return new QueryExecutionPort.QueryResult(safeRows, result.truncated(), result.scannedBytes());
    }
}
