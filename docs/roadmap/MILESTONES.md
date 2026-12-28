# Numou Analytic Milestones

## M0 — Repository and architecture baseline

- [x] Establish repository purpose, ownership, architecture and contributor policy.
- [x] Define domain integration and analytics ownership boundaries.
- [x] Register capability in Numou Core catalog and Domain Capability Matrix.
- [x] Add Maven CI baseline for clean-checkout verification.

**Acceptance:** repository architecture is reviewable; catalog and matrix agree; no implementation or readiness claims are made without evidence.

## M1 — Executable analytical foundation

- [x] Establish the Maven parent and reactor using the verified Numou shared parent.
- [x] Implement initial framework-neutral analytical domain and application contracts.
- [ ] Bind tenant identity to the canonical published Numou Tenancy contract. Current source identity carries an opaque tenant string only; this is not a replacement TenantId or TenantContext.
- [x] Define source identity, schema version, ingestion envelope and idempotency outcome contract.
- [x] Add unit tests for envelope validation, tenant-qualified identity, payload immutability and ingestion outcome mapping.
- [x] Add reproducible Maven CI and verify clean-checkout build.

**Verification:** GitHub Actions [Maven run 52189106950](https://github.com/andalus-ai/numou-analytic/actions/runs/52189106950) succeeded on commit `03e9b5b835f17d8fbd6efab7be628a5b93baad0b`. Java 21; shared parent installation; all three reactor projects built; 7 tests passed. This verifies the baseline only, not canonical tenant-context binding or production readiness.

## M2 — Ingestion and replay

- [x] Implement a deterministic in-memory adapter for tests.
- [x] Add schema compatibility gating, quarantine outcomes, duplicate handling and identity-conflict enforcement.
- [x] Define checkpoint, replay, quarantine and bounded replay-window contracts.
- [x] Add adapter tests proving atomic in-process uniqueness, concurrent replay behavior and tenant isolation.

**Verification:** GitHub Actions [Maven run 52189428936](https://github.com/andalus-ai/numou-analytic/actions/runs/52189428936) succeeded. All four reactor projects built and 12 tests passed. The memory adapter guarantees atomicity only within one JVM; it is not durable and does not provide multi-node guarantees. Replay, checkpoint and quarantine adapters are not implemented.

## M3 — Analytical projection and metrics

- [x] Add versioned projection definitions, source snapshot requests and immutable projection result references.
- [x] Add domain-owned, versioned metric metadata without moving formulas or semantic ownership into Analytics.
- [x] Add deterministic evaluation input contracts with immutable, sorted dimensions and explicit time windows.
- [x] Add projection and metric execution ports plus application use cases.
- [x] Record tenant-scoped lineage edges for projection and metric outputs.
- [x] Test definition validation, input/result matching, domain ownership, normalized dimensions and lineage recording.

**M3 verification:** GitHub Actions [Maven run 52190097584](https://github.com/andalus-ai/numou-analytic/actions/runs/52190097584) succeeded on the final M3 code commit. All four Maven reactor projects built; 19 tests passed (9 domain, 7 application, 3 in-memory adapter). Projection and metric execution remain adapter ports; no formula language, SQL engine, projection scheduler or durable lineage store is included.

## M4 — Query and governed access

- [x] Add storage-neutral logical query request and resource-budget contracts.
- [x] Add application authorization, budget-policy and query-execution ports.
- [x] Ensure authorization denial, unauthorized columns and unauthorized exports stop before storage execution.
- [x] Pass effective row/time/scan budget and masking instructions to the query adapter.
- [ ] Bind tenant/actor identity to verified canonical Numou request context; current query request values are opaque identifiers only.
- [ ] Integrate a versioned Numou authorization contract with explicit tenant binding; current AuthCheckService contract documents a tenant-binding gap.
- [ ] Implement tenant-safe logical planning and physical isolation in a concrete query adapter.
- [ ] Enforce row masking and engine-level row/time/scan limits in a concrete adapter.
- [ ] Add cross-tenant isolation, masking, export and adapter-level resource enforcement tests.
- [ ] Select a concrete workload and storage engine before implementing vendor-specific execution.

**M4 verification:** pending CI on this branch. Unit tests cover application denial ordering, column allowlists, export permission and budget propagation; they do not establish production tenant isolation, physical masking or engine-level cost enforcement.

## M5 — Reporting and dashboards

- [ ] Add report/dashboard definitions and execution APIs.
- [ ] Keep UI and chart rendering outside this repository; integrate with Alhambra and Tenun through stable data contracts.

## M6 — Data quality, lineage and operations

- [ ] Add quality rules, freshness/completeness, durable lineage, reconciliation and operational status.
- [ ] Add metrics for ingestion lag, failures, replay and query resource use.

## M7 — Advanced analytics and AI adapters

- [ ] Add forecasting, anomaly detection and insight contracts behind optional capabilities.
- [ ] Integrate Numou AI/Andalus only through optional adapters.
- [ ] Natural-language queries must pass normal authorization and query governance.

## Delivery policy

Milestones are incremental acceptance gates, not promises that every capability will be implemented in one change. Do not create empty packages for future phases. Report tests and environment limitations accurately.
