# Numou Analytic Milestones

## M0 — Repository and architecture baseline

- [x] Establish repository purpose, ownership, architecture and contributor policy.
- [x] Define domain integration and analytics ownership boundaries.
- [x] Register capability in Numou Core catalog and Domain Capability Matrix.
- [ ] Add architecture validation and CI baseline.

**Acceptance:** repository architecture is reviewable; catalog and matrix agree; no implementation or readiness claims are made without evidence.

## M1 — Executable analytical foundation

- [x] Establish the Maven parent and reactor using the verified Numou shared parent.
- [x] Implement initial framework-neutral analytical domain and application contracts.
- [ ] Bind tenant identity to the canonical published Numou Tenancy contract. Current source identity carries an opaque tenant string only; this is not a replacement TenantId or TenantContext.
- [x] Define source identity, schema version, ingestion envelope and idempotency outcome contract.
- [x] Add unit tests for envelope validation, tenant-qualified identity, payload immutability and ingestion outcome mapping.
- [x] Add reproducible Maven CI and verify clean-checkout build.

**Verification:** GitHub Actions [Maven run 52189106950](https://github.com/andalus-ai/numou-analytic/actions/runs/52189106950) succeeded on commit `03e9b5b835f17d8fbd6efab7be628a5b93baad0b`. Java 21; shared parent installation; all three reactor projects built; 7 tests passed (5 domain, 2 application). This verifies the current baseline only, not production adapters, canonical tenant-context binding, persistence atomicity, or production readiness.

## M2 — Ingestion and replay

- Implement a deterministic in-memory adapter for tests.
- Add schema validation, duplicate handling and identity-conflict enforcement.
- Define checkpoint, replay, quarantine and bounded backfill contracts.
- Add adapter contract tests proving atomic uniqueness and tenant isolation.

**M2 verification status:** implementation and automated tests are committed on `analytic/m2-ingestion-reliability`. GitHub Actions verification is pending. The memory adapter guarantees atomicity only within one JVM and is not a durability or multi-node guarantee. Replay ports are contracts only; no source connector or checkpoint persistence adapter exists yet. Canonical Numou tenant-context binding remains an M1 prerequisite.

## M3 — Analytical projection and metrics

- Implement transformation/projection contracts and metric definition/version model.
- Preserve domain ownership of formulas and semantic definitions.
- Add deterministic metric evaluation and lineage tests.

## M4 — Query and governed access

- Add query contract, authorization boundary, tenant-safe query planning and resource budgets.
- Add adapter-specific query execution only after selecting a concrete workload and storage engine.
- Test tenant isolation, query limits, masking and export permissions.

## M5 — Reporting and dashboards

- Add report/dashboard definitions and execution APIs.
- Keep UI and chart rendering outside this repository; integrate with Alhambra and Tenun through stable data contracts.

## M6 — Data quality, lineage and operations

- Add quality rules, freshness/completeness, lineage, reconciliation and operational status.
- Add metrics for ingestion lag, failures, replay and query resource use.

## M7 — Advanced analytics and AI adapters

- Add forecasting, anomaly detection and insight contracts behind optional capabilities.
- Integrate Numou AI/Andalus only through optional adapters.
- Natural-language queries must pass normal authorization and query governance.

## Delivery policy

Milestones are incremental acceptance gates, not promises that every capability will be implemented in one change. Do not create empty packages for future phases. Do not merge or open a PR without explicit user approval. Report tests and environment limitations accurately.
