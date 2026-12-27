package tech.kayys.numou.analytic.application.port;

import java.util.List;
import tech.kayys.numou.analytic.domain.IngestionEnvelope;
import tech.kayys.numou.analytic.domain.ReplayCheckpoint;
import tech.kayys.numou.analytic.domain.ReplayRequest;

/** Source adapter for bounded, tenant-scoped replay and checkpoint persistence. */
public interface ReplaySourcePort {
    ReplayBatch read(ReplayRequest request, ReplayCheckpoint checkpoint);

    void saveCheckpoint(ReplayCheckpoint checkpoint);

    record ReplayBatch(List<IngestionEnvelope> records, ReplayCheckpoint nextCheckpoint, boolean complete) {
        public ReplayBatch {
            records = List.copyOf(records);
            if (records.size() > 100_000) {
                throw new IllegalArgumentException("replay batch exceeds absolute safety limit");
            }
        }
    }
}
