package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/** Durable adapter boundary for records that cannot safely enter analytical storage. */
public interface QuarantinePort {
    void quarantine(IngestionEnvelope envelope, Reason reason);

    enum Reason {
        UNKNOWN_SCHEMA,
        INCOMPATIBLE_SCHEMA
    }
}
