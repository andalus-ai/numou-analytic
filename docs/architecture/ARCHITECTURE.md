# Numou Analytic Architecture

## 1. Purpose

Numou Analytic provides reusable infrastructure and capabilities for turning authorized source facts into governed analytical datasets, metrics, queries, reports, dashboards and derived insights.

It is not a generic data lake mandate, an operational database, an audit system or a replacement for domain-owned business logic.

## 2. Ownership

### Analytics owns

- Analytical ingestion orchestration and source connectors.
- Analytical schema registration and compatibility metadata.
- Transformation execution and derived analytical projections.
- Metric definition lifecycle infrastructure, evaluation and versioning.
- Query execution governance and analytical access APIs.
- Report and dashboard definitions and execution.
- Data quality rules, profiling and lineage metadata.
- Forecasting, anomaly detection and derived insight infrastructure.

### Source capabilities own

- Operational aggregates, commands, state transitions and authoritative records.
- Meaning and lifecycle of domain events and facts.
- Domain-specific metric definitions, formulas, eligibility rules and interpretation.
- Authorization to expose source data and the permitted data classification.
- Corrections to authoritative source facts.

A metric's execution may be shared while its business definition remains owned by the originating domain. Analytics must not silently redefine revenue, inventory availability, production yield, occupancy or other domain concepts.

## 3. Non-ownership

Numou Analytic does not own:

- Event transport, delivery guarantees or broker administration (Numou Events).
- Audit/history record retention and authoritative historical records (Numou History).
- Tenant lifecycle or canonical tenant context (Numou Core/Tenancy).
- Authentication and authorization policy (Numou Security).
- Accounting, billing, budgeting or financial postings (Numou Finance).
- Operational business transactions or source-of-truth records.
- AI agent orchestration or model lifecycle (Numou AI/Andalus).
- Chart rendering or application UI (Alhambra/Tenun).

## 4. Logical architecture

The logical flow is:

`Source capabilities -> authorized contracts/events/batch extracts -> ingestion -> validation and normalization -> analytical storage/projections -> metrics/query -> reports/dashboards/insights`

Control planes govern tenant scope, authorization, schema versions, lineage, quality, retention, resource budgets and observability.

## 5. Capability layers

1. **Contracts:** versioned source records, metric definitions, query/report requests and result envelopes.
2. **Domain:** framework-neutral analytical concepts and invariants.
3. **Application:** use cases, orchestration, ports, idempotency and policy enforcement.
4. **Ingestion and transformation:** source adapters, schema validation, normalization and projection processing.
5. **Metrics and query:** governed metric evaluation, query planning and resource limits.
6. **Reporting and presentation contracts:** report/dashboard definitions and result APIs; no UI framework ownership.
7. **Advanced capabilities:** quality, lineage, forecasting, anomaly detection and insights.
8. **Adapters and runtime:** persistence, OLAP, warehouse, scheduler, event transport, REST and deployment composition.

These are logical boundaries. Create Maven modules only when they have a real contract, implementation need and test boundary.

## 6. Data architecture

- Separate operational write models from analytical read models.
- Support event-driven, incremental and batch ingestion.
- Preserve source identity, tenant, source schema/version, event time, ingestion time and lineage.
- Use replay-safe processing and explicit duplicate/correction handling.
- Enforce source identity atomically with content fingerprints: identical re-delivery is a duplicate; changed content under the same identity is a conflict.
- Validate registered schema compatibility before persistence; unknown or incompatible schemas enter quarantine.
- Replay/backfill requests must be tenant-scoped, time-bounded and record-bounded, with opaque resumable checkpoints.
- Keep raw/landing, normalized and curated representations logically distinct where the selected storage supports them.
- Do not require a specific warehouse, lakehouse or OLAP engine.
- PostgreSQL may support small deployments; analytical engines such as ClickHouse or DuckDB may be selected through adapters based on workload and operational constraints. Iceberg-compatible storage may be added as an optional integration after concrete requirements exist.
- Do not promise distributed transactions across source systems and analytical stores. Define delivery, checkpoint, retry, replay and reconciliation semantics.

## 7. Security and tenancy

Tenant isolation is a foundational invariant, not a dashboard filter. Tenant scope must be enforced in ingestion, storage partitioning/keys, query planning, caches, exports, scheduled jobs and background processing. Authorization must be checked against the requested dataset, metric, dimensions, rows/columns and operation. Cross-tenant analytics requires explicit, separately authorized aggregation policy and must not be enabled by omission.

Apply data classification, minimization, retention and masking policies. Avoid sensitive data in logs and generated insights. Treat natural-language query generation as untrusted input: generated queries pass the same authorization, validation, cost and resource controls as normal queries.

## 8. Reliability and correctness

- Idempotent ingestion keyed by stable source identity and tenant.
- Explicit schema evolution and compatibility policy.
- Replay and backfill with bounded scope and operator visibility.
- Handle duplicate, late, out-of-order and corrected records.
- Track watermarks/checkpoints and distinguish event time from processing time.
- Reconcile source counts/totals where the source contract permits.
- Expose freshness, completeness, quality and processing status.
- Bound query cost, concurrency, memory, execution time and result size.
- Fail closed on missing tenant or authorization context.

## 9. Deployment profiles

Support composition as:
- Embedded capability in a modular monolith.
- Standalone analytics runtime.
- Distributed ingestion/processing/query components when scale or isolation justifies it.

The same contracts and domain semantics apply across profiles. Do not split services merely because a logical package exists.

## 10. Integrations

- Numou Core/Foundation: reuse canonical tenant and platform contracts.
- Numou Events: consume events through its public delivery contracts.
- Numou History: query authorized historical records through public contracts or approved exports.
- Numou Security: enforce authentication/authorization through supported contracts.
- Numou domain capabilities: consume approved facts and domain-owned metric definitions.
- Numou AI/Andalus: optional insight and natural-language adapters.
- Alhambra: consume analytics APIs for product interfaces.
- Tenun: render chart data; it is not an analytics computation engine.

## 11. Technology policy

Use Quarkus 4.x for runtime adapters when a Quarkus runtime is justified. Keep domain and application contracts framework-neutral. Keep JDBC, messaging, OLAP, warehouse and cloud SDKs in optional adapters. Pin versions through the repository's supported parent/BOM after verifying actual published coordinates; do not guess artifact versions.

## 12. Maturity

This document defines target architecture only. It does not claim source implementation, build verification, publication, security certification or production readiness.
