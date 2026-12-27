# Domain Analytics Integration Contract

## 1. Principle

Each source capability remains authoritative for its business data and domain semantics. Analytics receives only approved, tenant-scoped facts and definitions through explicit public contracts.

## 2. Source contribution

A source capability integrating with Analytics should publish, as appropriate:

- Stable source record/event identity.
- Tenant identity using the canonical Numou tenant contract.
- Contract/schema version.
- Domain fact type and producer identity.
- Event/occurred time and source revision/correction semantics.
- Data classification and permitted analytical use.
- Domain-owned metric definitions, dimensions and formula version.
- Deletion, correction, retention and replay signals where required.

Do not export internal persistence entities as public contracts.

## 3. Ingestion contract requirements

The ingestion boundary must define authentication and producer authorization, tenant binding and validation, idempotency, schema compatibility, ordering and late-arrival behavior, retry/quarantine/replay semantics, checkpoint/watermark behavior, backfill limits and data classification enforcement. The ingestion adapter must not mutate source operational state.

## 4. Metric ownership and execution

A domain capability owns the meaning, formula, eligibility, units, dimensions and version of its business metrics. Analytics owns shared registration metadata, version validation, execution orchestration, caching and query infrastructure.

The Analytics `MetricDefinition` is an execution descriptor, not the business formula. It identifies the owning capability, immutable definition fingerprint, input contract, version and unit. The formula or evaluator remains supplied by the owning domain through an approved adapter/contract.

Metric evaluations must bind to an immutable input snapshot, explicit time window and normalized dimensions. Results identify the exact metric version and input snapshot. A change in formula or interpretation creates a new version or explicit compatibility migration; it must not silently rewrite historical results.

## 5. Projection ownership and lineage

Projection definitions identify an owner capability, transform reference, input/output schema versions and immutable definition fingerprint. The projection engine is an adapter; Analytics orchestrates execution and records tenant-scoped lineage from input snapshot to output reference (a projection output snapshot or metric result reference). Re-execution must be safe under the adapter's idempotency contract.

Lineage recording is an idempotent port. Production adapters must define how output materialization and lineage persistence are reconciled if one succeeds and the other fails; this repository does not claim a distributed transaction.

## 6. Query and report access

Every query/report execution must carry verified tenant and actor context, authorized dataset/metric scope, and bounded resource policy. Row/column masking, export permission and sensitive-data restrictions apply equally to APIs, dashboards, scheduled reports and AI-generated queries.

A client-supplied tenant identifier is not proof of authorization.

## 7. Example domain ownership

- Finance owns accounting and financial definitions; Analytics may calculate authorized projections from Finance-owned facts but never posts or changes accounting entries.
- Commerce owns order and sales semantics; Analytics does not infer a sale from payment alone.
- Supply Chain owns inventory facts; Analytics does not calculate an authoritative available-to-promise value independently.
- Manufacture owns production and quality semantics; Analytics may provide cross-order yield or throughput projections from approved facts.
- Workforce owns workforce and attendance semantics; Analytics does not become an employee record system.
- Reservation and Rent own booking/contract and occupancy semantics; Analytics provides projections without changing their lifecycle.

## 8. Contract evolution

- Version public schemas explicitly.
- Define backward/forward compatibility for each ingestion channel.
- Preserve old versions for replay windows and documented migration periods.
- Reject or quarantine incompatible payloads; do not silently coerce domain meaning.
- Maintain lineage from derived results to source contract/version and transformation/metric version.
