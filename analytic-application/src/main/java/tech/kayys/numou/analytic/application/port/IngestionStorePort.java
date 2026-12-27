package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.IngestionEnvelope;

/**
 * Atomic persistence boundary. Implementations must enforce uniqueness for
 * SourceIdentity and compare the supplied fingerprint when an identity exists.
 * Same identity + same fingerprint is a replay; a different fingerprint is
 * an identity conflict. Tenant scope is part of the identity.
 */
public interface IngestionStorePort {
    StoreOutcome store(IngestionEnvelope envelope, String contentFingerprint);

    enum StoreOutcome {
        STORED,
        DUPLICATE,
        IDENTITY_CONFLICT
    }
}
