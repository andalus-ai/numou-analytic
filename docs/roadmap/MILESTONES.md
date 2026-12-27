# Numou Analytic Milestones

## M0 — Repository and architecture baseline

- [x] Establish repository purpose, ownership, architecture and contributor policy.
- [x] Define domain integration and analytics ownership boundaries.
- [ ] Register capability in Numou Core catalog and Domain Capability Matrix.
- [ ] Add architecture validation and CI baseline.

**Acceptance:** repository architecture is reviewable; catalog and matrix agree; no implementation or readiness claims are made without evidence.

## M1 — Executable analytical foundation

- Establish the supported Maven parent and reactor using verified Numou coordinates.
- Implement the smallest framework-neutral analytical domain and application contracts.
- Reuse canonical TenantId/tenant context and actor/security contracts; no duplicate context primitives.
- Define dataset/source identity, schema version, ingestion envelope, idempotency key and processing outcome.
- Add unit tests for validation, tenant binding, identity and version invariants.
- Add reproducible Maven CI and verify clean-checkout build.

**Acceptance:** domain/application artifacts compile and tests pass without Quarkus, database, broker or external service.

## M2 — Ingestion and replay

- Implement ingestion application ports and a deterministic in-memory adapter for tests.
- Add idempotent processing, schema validation, duplicate handling and quarantine outcomes.
- Define checkpoint, replay and bounded backfill contracts.
- Add adapter contract tests.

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
