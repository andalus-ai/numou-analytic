package tech.kayys.numou.analytic.domain.query;

/** Hard upper bounds applied by the query execution adapter. */
public record QueryBudget(
        int maxRows,
        long maxExecutionMillis,
        long maxScannedBytes) {

    public QueryBudget {
        if (maxRows < 1) throw new IllegalArgumentException("maxRows must be positive");
        if (maxExecutionMillis < 1) throw new IllegalArgumentException("maxExecutionMillis must be positive");
        if (maxScannedBytes < 1) throw new IllegalArgumentException("maxScannedBytes must be positive");
    }

    public QueryBudget restrict(QueryBudget ceiling) {
        if (ceiling == null) throw new NullPointerException("ceiling");
        return new QueryBudget(
                Math.min(maxRows, ceiling.maxRows),
                Math.min(maxExecutionMillis, ceiling.maxExecutionMillis),
                Math.min(maxScannedBytes, ceiling.maxScannedBytes));
    }

    public boolean permits(QueryBudget requested) {
        return requested != null
                && requested.maxRows <= maxRows
                && requested.maxExecutionMillis <= maxExecutionMillis
                && requested.maxScannedBytes <= maxScannedBytes;
    }
}
