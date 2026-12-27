package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/** Computes a stable content fingerprint using an adapter-selected algorithm. */
public interface EnvelopeFingerprintPort {
    String fingerprint(IngestionEnvelope envelope);
}
