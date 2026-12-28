package tech.kayys.numou.analytic.application.query;

import tech.kayys.numou.analytic.domain.query.QueryRequest;

/**
 * Adapter to the platform authorization service. Implementations must fail closed.
 * Request identity must originate from verified server-side authentication context.
 */
public interface QueryAuthorizationPort {
    AuthorizationDecision authorize(QueryRequest request);

    record AuthorizationDecision(
            boolean allowed,
            String policyReference,
            java.util.Set<String> allowedColumns,
            java.util.Set<String> maskedColumns,
            boolean exportAllowed,
            String denialCode) {
        public AuthorizationDecision {
            allowedColumns = allowedColumns == null ? java.util.Set.of() : java.util.Set.copyOf(allowedColumns);
            maskedColumns = maskedColumns == null ? java.util.Set.of() : java.util.Set.copyOf(maskedColumns);
            if (allowed && (policyReference == null || policyReference.isBlank())) {
                throw new IllegalArgumentException("Allowed decisions require a policy reference");
            }
            if (!allowed && (denialCode == null || denialCode.isBlank())) {
                throw new IllegalArgumentException("Denied decisions require a denial code");
            }
        }
    }
}
