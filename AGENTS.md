# Numou Analytic Contributor Guidelines

These instructions apply to human contributors and AI coding agents in this repository.

## Before changing code

1. Read this file and the relevant documents under `docs/architecture/` and `docs/roadmap/`.
2. Inspect the actual source tree, Maven reactor, dependency coordinates, tests and CI before assuming a module or API exists.
3. Inspect Numou Core/Foundation contracts and the Numou capability catalog before adding shared primitives.
4. Prefer a small, coherent, tested milestone. Do not create speculative packages or placeholder implementations.

## Ownership and boundaries

- Numou Analytic owns reusable analytical execution capabilities: ingestion orchestration, analytical transformations, metric evaluation infrastructure, analytical query/report/dashboard services, data quality, forecasting and derived insights.
- Source capabilities own operational records, domain invariants, event meanings and authoritative domain metric definitions.
- Domain analytics extensions may publish metric definitions and analytical models, but must not transfer operational ownership to Analytics.
- Numou Core owns shared Foundation and canonical Tenancy. Reuse its supported tenant/context contracts; do not introduce a second TenantContext, actor context, Money or generic platform kernel.
- Numou Events owns event distribution and delivery. Analytics consumes supported event contracts; it does not become a competing event bus.
- Numou History owns historical/audit records. Analytics may analyze authorized history but does not replace its retention or audit guarantees.
- Numou AI/Andalus integrations are optional adapters. Core analytics must work without an AI runtime.
- Never access another capability's private entities, tables, repositories or implementation classes.

## Architecture

- Domain code is framework-neutral and must not depend on Quarkus, HTTP, JDBC, brokers, cloud SDKs or vendor-specific storage.
- Use public application ports for in-process composition and versioned contracts for remote integration.
- Separate domain, application, contract, adapter and runtime responsibilities where justified by actual code.
- Support standalone, modular-monolith and distributed compositions without duplicating business rules.
- Storage engines and query backends are selectable adapters; do not make one vendor mandatory in domain contracts.
- Every tenant-scoped read, write, query, cache entry, export and background job must preserve tenant scope and authorization.
- Analytical ingestion must be idempotent and replay-safe; track source identity, schema/version, event time, ingestion time and processing outcome where relevant.
- Model late, duplicate, out-of-order and corrected source data explicitly.
- Avoid unbounded queries, uncontrolled cardinality and cross-tenant aggregation.
- Do not expose sensitive source data through dashboards, exports, logs or AI summaries.

## Dependencies

- Use the Numou shared Maven parent and supported Foundation contracts after verifying current published coordinates and compatibility.
- Declare only dependencies actually used by a module.
- Keep vendor adapters optional and out of domain/application artifacts.
- Do not introduce a second charting or UI system; presentation belongs to consuming applications such as Alhambra and visualization to Tenun.
- Do not duplicate accounting, billing, budgeting, product, inventory, workforce or other domain calculations. Consume their approved facts and definitions.

## Testing and verification

- Test domain invariants without infrastructure.
- Test tenant isolation, authorization, idempotency, replay, ordering, schema evolution and failure recovery at relevant boundaries.
- Test adapter behavior against the actual storage/query semantics.
- Run the narrowest affected Maven reactor, then broader dependent checks where practical.
- Distinguish code failures from missing services, Docker or repository/network failures.
- Never claim compilation, tests, CI, deployment or production readiness without tool evidence.

## Documentation and changes

- Update architecture contracts when ownership, dependencies, data semantics or public behavior changes.
- Add ADRs for durable cross-capability decisions.
- Keep this file concise; put detailed contracts in architecture documents.
- Do not change operational source data or delete/relocate domain records as part of analytics ingestion.
- Do not merge pull requests or make destructive repository changes without explicit user authorization.

## Required change report

For non-trivial changes, report the requirement/evidence, ownership decision, changed files, tests and exact results, and unresolved risks.
