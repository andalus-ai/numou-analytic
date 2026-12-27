package tech.kayys.numou.analytic.domain;

import java.util.Objects;

/**
 * Stable identity of a source record within a tenant and producer namespace.
 * tenantId remains an opaque boundary value until this repository consumes
 * the published canonical Numou Tenancy contract.
 */
public record SourceIdentity(String tenantId, String producerId, String sourceRecordId) {
    public SourceIdentity {
        tenantId = requireText(tenantId, "tenantId");
        producerId = requireText(producerId, "producerId");
        sourceRecordId = requireText(sourceRecordId, "sourceRecordId");
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
