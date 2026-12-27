# Numou Analytic

Numou Analytic is the domain-neutral analytics capability for the Numou ecosystem. It provides reusable analytical contracts and capabilities for ingestion, transformation, metrics, querying, reporting, dashboards, data quality, forecasting and insight generation.

It is an analytical platform, not an operational system of record. Source capabilities remain authoritative for their business transactions, invariants and domain definitions.

## Start here

- [Contributor and agent guidelines](AGENTS.md)
- [Architecture and ownership](docs/architecture/ARCHITECTURE.md)
- [Domain integration contract](docs/architecture/DOMAIN-INTEGRATION.md)
- [Milestones and acceptance criteria](docs/roadmap/MILESTONES.md)

## Current implementation

The initial Maven reactor contains:

- `analytic-domain`: immutable source identity, schema version and ingestion envelope contracts.
- `analytic-application`: ingestion use case and storage/fingerprint ports.

The domain and application artifacts are framework-neutral. The current ingestion store is a port only; no database adapter or durable ingestion implementation is claimed.

## Design principles

- Capability-first, deployment-neutral architecture.
- Tenant isolation and authorization are mandatory at every data access boundary.
- Domain-owned metrics and semantics; shared analytical execution infrastructure.
- Streaming and batch ingestion without requiring either mode.
- Operational and analytical storage are separated.
- Storage, query, scheduler and transport implementations are adapters.
- AI features are optional and never required for core analytics.
- No direct reads from another capability's private tables or persistence models.

## Repository status

M0 architecture baseline and the initial M1 Maven/domain/application foundation are committed. CI has verified the clean-checkout Maven reactor and seven unit tests. Canonical Numou tenant-context binding, durable persistence, authorization integration, and production runtime adapters remain pending. See the milestone plan for implementation gates.
