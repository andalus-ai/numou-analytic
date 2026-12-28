package tech.kayys.numou.analytic.application.query;

import tech.kayys.numou.analytic.domain.query.QueryBudget;
import tech.kayys.numou.analytic.domain.query.QueryRequest;

import java.util.LinkedHashSet;
import java.util.Objects;

/** Authorize and constrain a logical query before any storage adapter is invoked. */
public final class ExecuteGovernedQuery {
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
        return execution.execute(new QueryExecutionPort.AuthorizedQuery(
                request.tenantId(),
                request.datasetId(),
                columns,
                decision.maskedColumns(),
                effective,
                decision.policyReference(),
                request.exportRequested()));
    }
}
