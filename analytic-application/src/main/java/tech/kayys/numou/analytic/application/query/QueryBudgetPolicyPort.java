package tech.kayys.numou.analytic.application.query;

import tech.kayys.numou.analytic.domain.query.QueryBudget;
import tech.kayys.numou.analytic.domain.query.QueryRequest;

/** Resolves the server-controlled ceiling for a tenant, dataset and workload class. */
public interface QueryBudgetPolicyPort {
    QueryBudget resolveCeiling(QueryRequest request);
}
