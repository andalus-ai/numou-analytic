package tech.kayys.numou.analytic.domain.query;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Logical query intent. It contains no SQL or storage-engine-specific syntax.
 * Tenant and actor values must be supplied by a verified server-side identity boundary.
 */
public record QueryRequest(
        String tenantId,
        String actorId,
        String datasetId,
        Set<String> selectedColumns,
        int requestedRowLimit,
        long requestedTimeoutMillis,
        boolean exportRequested) {

    public QueryRequest {
        tenantId = required(tenantId, "tenantId");
        actorId = required(actorId, "actorId");
        datasetId = required(datasetId, "datasetId");
        Objects.requireNonNull(selectedColumns, "selectedColumns");
        if (selectedColumns.isEmpty()) {
            throw new IllegalArgumentException("At least one column must be selected");
        }
        var columns = new LinkedHashSet<String>();
        for (String column : selectedColumns) {
            columns.add(required(column, "selected column"));
        }
        selectedColumns = Collections.unmodifiableSet(columns);
        if (requestedRowLimit < 1) {
            throw new IllegalArgumentException("requestedRowLimit must be positive");
        }
        if (requestedTimeoutMillis < 1) {
            throw new IllegalArgumentException("requestedTimeoutMillis must be positive");
        }
    }

    private static String required(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
