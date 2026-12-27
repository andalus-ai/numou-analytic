package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.lineage.LineageRecord;

/** Idempotent lineage persistence boundary; repeated identical records must be safe. */
public interface LineageRecorderPort {
    void record(LineageRecord lineage);
}
