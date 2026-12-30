# Feature Specification: Rename Service from `pubmed-integration` to `knowledge-base-service`

**Feature Branch**: `010-rename-knowledge-base-service`

**Created**: 2026-12-30

**Status**: Draft

**Input**: User description: "basado en /home/yacson/Proyectos/biopatternsg-ms/SDD/pubmed-integrations/09-rename-to-knowledge-base-service"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Expose All Knowledge Base Capabilities Under the `/knowledge-base` Endpoint Prefix (Priority: P1)

As a platform consumer (API gateway, orchestrator, inference engine, and catalog service), I want all endpoints of this service to be exposed under the canonical `/knowledge-base` base path while keeping every existing sub-path, request payload, response format, and status code identical, so that the public and internal API surface accurately reflects the service's full Knowledge Base responsibilities during the coordinated ecosystem rollout.

**Why this priority**: The REST base path is the primary runtime contract with all dependent services (`krakend-gateway`, `config-and-control`, `inferences`, `search-biological-objects`, and `biopatternsg-ui`). Updating it cleanly without altering any sub-path or payload guarantees a seamless simultaneous cutover.

**Independent Test**: Can be fully tested by invoking each exposed service operation under `/knowledge-base/<subpath>` (pipeline execution triggers, Knowledge Base object/event/synonym queries, alignment results, Knowledge Base configuration, role discovery/curation, and publications lookup) and verifying identical functional behavior and HTTP status codes while confirming no legacy `/pubmed` route remains exposed.

**Acceptance Scenarios**:

1. **Given** the service is running after the rename, **When** a caller invokes any existing pipeline trigger or query operation using the `/knowledge-base` base path (for example, `/knowledge-base/generate-kb`, `/knowledge-base/kb-config/{pipelineId}`, `/knowledge-base/aligned-results/{pipelineId}`, `/knowledge-base/biological-objects/{pipelineId}`, `/knowledge-base/synonyms/{pipelineId}`, `/knowledge-base/kb-events/{pipelineId}/by-restriction`, `/knowledge-base/publications/by-pmids`), **Then** the request is processed identically to before with the same validation rules, payload contract, and response status.
2. **Given** the service is running after the rename, **When** a caller attempts to invoke a retired `/pubmed/<subpath>` route, **Then** the legacy `/pubmed` prefix is no longer exposed by this service.

---

### User Story 2 - Identify the Service as `KNOWLEDGE_BASE_SERVICE` on Autonomous Startup Pipeline Resumption (Priority: P1)

As a platform operator, I want the service to identify itself as `KNOWLEDGE_BASE_SERVICE` whenever it automatically notifies the central pipeline orchestrator on startup to resume pending pipelines, so that pipeline recovery remains synchronized with the orchestrator's updated microservice identifier and operational logs clearly reflect the new service name.

**Why this priority**: Autonomous pipeline resumption after restarts is critical for reliability; if the startup identifier remained `PUBMED_INTEGRATION` after `config-and-control` updates its identifier to `KNOWLEDGE_BASE_SERVICE`, startup recovery requests would be rejected.

**Independent Test**: Can be fully tested by triggering the application startup lifecycle event and verifying that the resumption request sent to the central orchestrator carries the exact microservice identifier `KNOWLEDGE_BASE_SERVICE`, operational startup logs reference `KNOWLEDGE_BASE_SERVICE`, and the outbound response resource is properly released.

**Acceptance Scenarios**:

1. **Given** the service starts up normally, **When** the scheduled autonomous pipeline resumption executes, **Then** it dispatches a resumption request identifying the microservice as `KNOWLEDGE_BASE_SERVICE` and logs the dispatch outcome under `KNOWLEDGE_BASE_SERVICE`.
2. **Given** the central orchestrator is unreachable during startup resumption, **When** the resumption attempt fails, **Then** the failure is logged under `KNOWLEDGE_BASE_SERVICE` without preventing the service from remaining healthy and serving incoming requests.

---

### User Story 3 - Align Build Artifact, Runtime Defaults, External Tool Identity, and Deployment Configuration to `knowledge-base-service` (Priority: P2)

As a DevOps engineer and platform maintainer, I want the build artifact identity, default database name, external NCBI tool identifier, container image examples, and CI/CD deployment configuration variables to use `knowledge-base-service`, so that builds, deployments, container hostnames, and external API identification are consistent across environments while preserving existing production data when configured explicitly.

**Why this priority**: Consistent packaging, runtime defaults, and deployment variables ensure the container registers on the shared network under `knowledge-base-service` and eliminate operational confusion while keeping production database selection safely configurable via environment variables.

**Independent Test**: Can be fully tested by building the service artifact, inspecting its packaged name, verifying runtime defaults and NCBI tool configuration, and confirming the deployment pipeline references the new `KNOWLEDGE_BASE_SERVICE_DATABASE` and `KNOWLEDGE_BASE_SERVICE_PORT` variables while still allowing an operator to point `DB_NAME` to an existing database.

**Acceptance Scenarios**:

1. **Given** the service is built and packaged, **When** the build completes, **Then** the generated artifact identifier is `knowledge-base-service` and container usage documentation references `knowledge-base-service`.
2. **Given** no explicit database override is provided in local execution, **When** the service resolves its default database name and NCBI ESearch tool identifier, **Then** both resolve to `knowledge-base-service`.
3. **Given** an operator sets `KNOWLEDGE_BASE_SERVICE_DATABASE` (or `DB_NAME`) to an existing production database name (such as `pubmed-integration`) and `KNOWLEDGE_BASE_SERVICE_PORT` in the deployment environment, **When** the deployment pipeline runs, **Then** the deployed container connects to the explicitly configured database and binds the configured port without data loss.

---

### User Story 4 - Synchronize Project Documentation, Architecture Guides, Use Case Catalog, and Constitution (Priority: P2)

As a developer or AI coding agent working in the repository, I want all project documentation—including the README, architecture guides, architectural and coding rules, Use Case catalog, and project constitution—to consistently reference `knowledge-base-service`, `/knowledge-base` routes, and `KNOWLEDGE_BASE_SERVICE`, while preserving genuine PubMed/PubTator domain terms, so that automated governance checks pass and zero stale service names cause drift.

**Why this priority**: Automated architecture and documentation governance checks enforce zero drift between implemented Use Cases and repository documentation; leaving stale service names or `/pubmed` routes in guides would mislead future contributors and agents.

**Independent Test**: Can be fully tested by running the repository's automated architecture and documentation governance suite and scanning active repository documentation for stale `pubmed-integration`, `PUBMED_INTEGRATION`, or `/pubmed/` endpoint references.

**Acceptance Scenarios**:

1. **Given** all documentation and governance files have been updated, **When** automated architecture and documentation governance checks run, **Then** 100% of governance checks pass with zero missing, inconsistent, or orphaned documentation entries.
2. **Given** a contributor reviews the README, architecture guides, rules, Use Case catalog, or constitution, **When** they inspect service names, startup identifiers, and endpoint paths, **Then** every service reference uses `knowledge-base-service`, every startup identifier uses `KNOWLEDGE_BASE_SERVICE`, and every endpoint path uses `/knowledge-base/...`, while PubMed/PubTator domain concepts (such as PubMed IDs, `SEARCH_PUBMED_IDS`, `SEARCH_PUBTATOR`, and PubMed/PubTator collections and queues) remain accurate and intact.

---

### Edge Cases

- What happens to existing production data stored under the historical `pubmed-integration` database when deploying `knowledge-base-service`? Because the database name remains environment-configurable (`DB_NAME` fed by `KNOWLEDGE_BASE_SERVICE_DATABASE`), operators can point `KNOWLEDGE_BASE_SERVICE_DATABASE` to `pubmed-integration` to preserve existing collections without downtime or migrate the database before switching the variable.
- What happens to genuine PubMed and PubTator domain entities during the rename? Pipeline step names (`SEARCH_PUBMED_IDS`, `SEARCH_PUBTATOR`), domain fields (`pubmedIds`), persisted collection names (`pubmed_results`, `pubtator_results`, `kb_events`, `kb_objects`, `alignedResults`, `kb_config`, `pairs`, `search_progress`, `pubtator_search_progress`), and asynchronous messaging queues/exchanges (`exchange-ncbi-pubmed`, `ncbi-pubmed-queue`, `exchange-pubtator`, `pubtator-queue`, `exchange-pubtator-objects`, `pubtator-objects-queue`) MUST remain completely unchanged to prevent breaking active integrations and persisted data.
- What happens if automated tests or governance checks reference the renamed controller or startup identifier? All affected unit tests, architecture rules, and documentation references MUST be updated together so the full build and verification suite passes with zero errors.
- What happens to historical specification folders (such as earlier completed feature specs under `specs/001-*` through `specs/009-*`)? Historical specification archives remain untouched as a factual record of prior work; only active service code, configuration, deployment definitions, tests, and live project documentation are updated.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The service's build and packaging identity MUST be renamed from `pubmed-integration` to `knowledge-base-service`.
- **FR-002**: The service's default database name (when no environment override is provided) and its external NCBI ESearch `tool` identifier MUST be updated from `pubmed-integration` to `knowledge-base-service`.
- **FR-003**: The deployment pipeline configuration MUST read its database name and exposed host port from `KNOWLEDGE_BASE_SERVICE_DATABASE` and `KNOWLEDGE_BASE_SERVICE_PORT` (replacing `PUBMED_INTEGRATION_DATABASE` and `PUBMED_INTEGRATION_PORT`), preserving the ability to override the target database name without code changes.
- **FR-004**: All container packaging usage documentation MUST reference `knowledge-base-service` instead of `pubmed-integration`.
- **FR-005**: The service MUST expose all of its HTTP endpoints under the `/knowledge-base` base path (replacing `/pubmed`), preserving every existing sub-path, HTTP method, request validation rule, payload schema, and response status code without functional regression.
- **FR-006**: The REST controller class handling these endpoints SHOULD be renamed consistently to reflect `knowledge-base-service` (preserving mandatory naming conventions and updating all tests and documentation references accordingly).
- **FR-007**: On application startup, the autonomous pipeline resumption mechanism MUST register and dispatch the microservice identifier `KNOWLEDGE_BASE_SERVICE` (replacing `PUBMED_INTEGRATION`), log startup/dispatch outcomes under `KNOWLEDGE_BASE_SERVICE`, and continue safely closing outbound response resources.
- **FR-008**: All existing domain concepts, pipeline step identifiers (`SEARCH_PUBMED_IDS`, `SEARCH_PUBTATOR`), database collection names (`pubmed_results`, `pubtator_results`, `kb_events`, `kb_objects`, `alignedResults`, `kb_config`, `pairs`, `search_progress`, `pubtator_search_progress`), and asynchronous messaging exchanges/queues (`exchange-ncbi-pubmed`, `ncbi-pubmed-queue`, `exchange-pubtator`, `pubtator-queue`, `exchange-pubtator-objects`, `pubtator-objects-queue`) MUST remain completely unchanged.
- **FR-009**: All live project documentation—including `README.md`, `documentation/expert_objects_alignment.md`, `.agents/architecture.md`, `.agents/architecture-rules.md`, `.agents/java-rules.md`, `.agents/use_cases/README.md`, every affected `.agents/use_cases/*.md`, and `.specify/memory/constitution.md`—MUST be updated synchronously to reference `knowledge-base-service`, `KNOWLEDGE_BASE_SERVICE`, and `/knowledge-base/...` routes.
- **FR-010**: The project constitution MUST record the rename as a versioned amendment (`1.0.0` → `1.0.1`) with an updated `Last Amended` date (`2026-12-30`).
- **FR-011**: All automated unit tests, architecture compliance checks, and documentation governance checks MUST pass after the rename with zero failures or errors.

### Key Entities

- **Service Identity Profile**: The canonical operational identity of the microservice (`knowledge-base-service`), encompassing its build artifact identifier, default database name, external NCBI tool name, deployment configuration variable names, and container image naming.
- **Exposed Endpoint Surface**: The complete set of synchronous and asynchronous HTTP routes exposed by the service, unified under the `/knowledge-base` base path with all existing sub-paths preserved.
- **Startup Resumption Registration**: The autonomous startup notification payload sent to the central pipeline orchestrator containing the canonical microservice identifier `KNOWLEDGE_BASE_SERVICE`.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of exposed service endpoints are reachable under `/knowledge-base/<subpath>` with identical behavior, payloads, and status codes, and 0 legacy `/pubmed/<subpath>` routes remain exposed by the service.
- **SC-002**: 100% of autonomous startup pipeline resumption calls transmit the microservice identifier `KNOWLEDGE_BASE_SERVICE`.
- **SC-003**: 0 stale references to `pubmed-integration`, `PUBMED_INTEGRATION`, or `/pubmed/` routes remain across active source code, configuration, deployment pipeline definitions, tests, and live project documentation (excluding preserved PubMed/PubTator domain terms and historical feature archives).
- **SC-004**: 100% of automated unit tests, architecture layer checks, and documentation governance checks pass on the first full verification run with 0 failures and 0 errors.
- **SC-005**: 100% of persisted database collection names, asynchronous messaging exchange/queue names, and PubMed/PubTator pipeline step names remain unchanged, guaranteeing zero breaking impact on existing data or messaging topologies.

## Assumptions

- This specification covers only the `services/pubmed-integration` repository (being renamed to `knowledge-base-service`); corresponding changes in `krakend-gateway`, `config-and-control`, `inferences`, `search-biological-objects`, `biopatternsg-ui`, and `build-knowledge-base` are tracked in their respective coordinated SDD requirements (`REQ-KRAKEND-RENAME-01`, `REQ-CC-RENAME-01`, `REQ-INF-RENAME-01`, `REQ-SBO-RENAME-01`, `REQ-UI-RENAME-01`, `REQ-BKB-RENAME-01`) and will be deployed simultaneously.
- Renaming the external GitHub repository, local workspace folder, and Jenkins job name (`knowledge-base-service`) is an operational cutover action performed by the platform owner alongside the coordinated deployment.
- Existing production data in MongoDB will either be preserved by configuring `KNOWLEDGE_BASE_SERVICE_DATABASE=pubmed-integration` in Jenkins or migrated to a database named `knowledge-base-service` before cutover.
- Historical pull request notes (`PULL_REQUEST.md`) and completed past feature directories (`specs/001-*` through `specs/009-*`) are historical records and do not need retroactive rewriting.
