# Numou Analytic

Numou Analytic is the domain-neutral analytics capability for the Numou ecosystem. It provides reusable analytical contracts and capabilities for ingestion, transformation, metrics, querying, reporting, dashboards, data quality, forecasting and insight generation.

It is an analytical platform, not an operational system of record. Source capabilities remain authoritative for their business transactions, invariants and domain definitions.

## Start here

- [Contributor and agent guidelines](AGENTS.md)
- [Architecture and ownership](docs/architecture/ARCHITECTURE.md)
- [Domain integration contract](docs/architecture/DOMAIN-INTEGRATION.md)
- [Milestones and acceptance criteria](docs/roadmap/MILESTONES.md)

## Current implementation

The Maven reactor currently contains:

- `analytic-domain`: immutable source identity, schema version, ingestion envelope, bounded replay request and checkpoint contracts.
- `analytic-application`: ingestion use case, schema compatibility/quarantine, replay and storage/fingerprint ports.
- `analytic-adapter-memory`: deterministic in-memory ingestion adapter for tests and development.

The in-memory adapter atomically distinguishes first writes, exact replays and identity conflicts within one JVM. It is not durable and does not provide multi-node guarantees. Replay, checkpoint and quarantine are application contracts; durable implementations and source connectors are not yet included.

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

M0 architecture baseline, M1 executable foundation and the initial M2 ingestion reliability layer are implemented on milestone branches. The M2 Maven CI run [52189428936](https://github.com/andalus-ai/numou-analytic/actions/runs/52189428936) succeeded: all four reactor projects built and 12 tests passed. This verifies the current code baseline only. Canonical Numou tenant-context binding, durable persistence, durable quarantine/checkpoints, source connectors, authorization integration and production runtime adapters remain pending. See the milestone plan for implementation gates.
