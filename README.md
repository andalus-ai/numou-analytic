# Numou Analytic

Numou Analytic is the domain-neutral analytics capability for the Numou ecosystem. It provides reusable analytical contracts and capabilities for ingestion, transformation, metrics, querying, reporting, dashboards, data quality, forecasting and insight generation.

It is an analytical platform, not an operational system of record. Source capabilities remain authoritative for their business transactions, invariants and domain definitions.

## Start here

- [Contributor and agent guidelines](AGENTS.md)
- [Architecture and ownership](docs/architecture/ARCHITECTURE.md)
- [Domain integration contract](docs/architecture/DOMAIN-INTEGRATION.md)
- [Milestones and acceptance criteria](docs/roadmap/MILESTONES.md)

## Current implementation

The Maven reactor contains:

- `analytic-domain`: source identity, schema and ingestion envelopes, bounded replay requests, versioned projection and metric definitions, evaluation inputs/values, and lineage records.
- `analytic-application`: ingestion, projection and metric use cases; schema, quarantine, storage, fingerprint, execution and lineage ports.
- `analytic-adapter-memory`: deterministic in-memory ingestion adapter for tests and development.

Projection and metric execution are adapter ports, not a bundled SQL or formula engine. Metric definitions identify the owning domain and immutable definition fingerprint; they do not move business formulas into Analytics. Projection and metric results are tied to input snapshots and recorded through an idempotent lineage port. No durable analytical store, projection engine, metric formula runtime or lineage persistence adapter is claimed.

The in-memory ingestion adapter atomically distinguishes first writes, exact replays and identity conflicts within one JVM. It is not durable and does not provide multi-node guarantees. Replay, checkpoint and quarantine are contracts only; durable implementations and source connectors are not yet included.

## Design principles

- Capability-first, deployment-neutral architecture.
- Tenant isolation and authorization are mandatory at every data access boundary.
- Domain-owned metrics and semantics; shared analytical execution infrastructure.
- Streaming and batch ingestion without requiring either mode.
- Operational and analytical storage are separated.
- Storage, query, scheduler and transport implementations are adapters.
- AI features are optional and never required for core analytics.
- No direct reads from another capability's private tables or persistence models.
- Alhambra consumes APIs; Tenun renders charts and does not own analytics computation.

## Repository status

M0-M3 architecture and framework-neutral contracts are implemented incrementally on milestone branches. M2 CI previously verified all four reactor projects and 12 tests. M3 CI evidence will be linked from the milestone plan after the final branch build. Canonical Numou tenant-context binding, durable persistence, durable quarantine/checkpoints/lineage, source connectors, authorization integration and production runtime adapters remain pending. This is not a production-readiness claim.
