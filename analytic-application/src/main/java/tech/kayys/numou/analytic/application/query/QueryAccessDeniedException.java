package tech.kayys.numou.analytic.application.query;

public final class QueryAccessDeniedException extends RuntimeException {
    public QueryAccessDeniedException(String code) {
        super(code == null || code.isBlank() ? "QUERY_ACCESS_DENIED" : code);
    }
}
