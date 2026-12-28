package tech.kayys.numou.analytic.application.query;

public final class QueryBudgetExceededException extends RuntimeException {
    public QueryBudgetExceededException() {
        super("QUERY_RESOURCE_BUDGET_EXCEEDED");
    }
}
