# Numou Analytic

Numou Analytic is the domain-neutral analytics capability for the Numou ecosystem. It provides reusable analytical contracts and capabilities for ingestion, transformation, metrics, querying, reporting, dashboards, data quality, forecasting and insight generation.

It is an analytical platform, not an operational system of record. Source capabilities remain authoritative for their business transactions, invariants and domain definitions.

## Start here

- [Contributor and agent guidelines](AGENTS.md)
- [Architecture and ownership](docs/architecture/ARCHITECTURE.md)
- [Domain integration contract](docs/architecture/DOMAIN-INTEGRATION.md)
- [Milestones and acceptance criteria](docs/roadmap/MILESTONES.md)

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

This repository is being established. Documentation and architecture status must not be represented as executable feature or production-readiness evidence. See the milestone plan for implementation gates.
