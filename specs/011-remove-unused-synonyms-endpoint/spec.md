# Feature Specification: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Feature Branch**: `011-remove-unused-synonyms-endpoint`

**Created**: 2026-12-31

**Status**: Draft

**Input**: User description: "basado en /home/yacson/Proyectos/biopatternsg-ms/SDD/pubmed-integrations/10-remove-unused-synonyms-endpoint"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Retire the Unused Paginated Synonyms Alias Endpoint (Priority: P1)

As a platform maintainer, I want the unused `GET /knowledge-base/synonyms/{pipelineId}` alias endpoint removed from the service so that the public and internal API surface has zero redundant, unconsumed routes and lower long-term maintenance overhead.

**Why this priority**: Cross-service verification confirmed that `GET /knowledge-base/synonyms/{pipelineId}` has zero active consumers across the entire platform (its original caller was reverted and is being cleaned up under `REQ-SBO-CLEANUP-01`, and the API gateway does not expose it). Removing this dead route directly delivers the core cleanup value.

**Independent Test**: Can be fully tested by inspecting the service's exposed endpoint surface and running automated contract tests to confirm that `/knowledge-base/synonyms/{pipelineId}` is no longer exposed and no stale route handler remains.

**Acceptance Scenarios**:

1. **Given** the service is running after the cleanup, **When** a caller inspects the exposed endpoint surface or invokes `GET /knowledge-base/synonyms/{pipelineId}`, **Then** the retired alias route is no longer exposed by the service.
2. **Given** the paginated Knowledge Base objects capability is still required, **When** a caller requests paginated Knowledge Base objects via the canonical `GET /knowledge-base/kb-objects/{pipelineId}` endpoint, **Then** the service continues returning paginated objects identically without regression.

---

### User Story 2 - Preserve All Active Knowledge Base Object and Single-Synonym Lookup Endpoints (Priority: P1)

As a downstream consumer (API gateway, frontend user interface, and internal services), I want all active object and synonym lookup routes—specifically `GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`—to remain fully intact and unaffected, so that existing user workflows and gateway integrations experience zero disruption.

**Why this priority**: `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` is actively exposed through the API gateway for UI synonym inspection, and `GET /knowledge-base/kb-objects/{pipelineId}` is the canonical paginated objects route. Preserving these endpoints is mandatory to guarantee zero breaking impact.

**Independent Test**: Can be fully tested by verifying via automated tests that `GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` remain exposed and behave identically to before.

**Acceptance Scenarios**:

1. **Given** a pipeline with stored Knowledge Base objects, **When** a caller invokes `GET /knowledge-base/kb-objects/{pipelineId}` with pagination parameters, **Then** the paginated Knowledge Base objects are returned with unchanged structure and behavior.
2. **Given** a pipeline with a stored Knowledge Base object, **When** a caller invokes `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}` or `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`, **Then** both endpoints remain active and return the matching Knowledge Base object (or not-found response when absent).

---

### User Story 3 - Synchronize Live Documentation and Automated Verification Suites (Priority: P2)

As a developer or AI coding agent working in the repository, I want all live architecture documentation, Use Case catalog entries, and automated test suites to reflect the removal of `GET /knowledge-base/synonyms/{pipelineId}`, so that repository documentation stays drift-free and all quality gates pass cleanly.

**Why this priority**: Automated architecture and documentation governance checks enforce consistency across documented endpoints, Use Cases, and tests; removing stale references prevents confusion for future contributors.

**Independent Test**: Can be fully tested by running the full automated test and governance suites and scanning live project documentation for zero remaining references to `GET /knowledge-base/synonyms/{pipelineId}` (or legacy `GET /pubmed/synonyms/{pipelineId}`).

**Acceptance Scenarios**:

1. **Given** live documentation and tests have been updated, **When** automated unit, contract, architecture, and documentation governance tests execute, **Then** 100% of tests pass with zero failures or errors.
2. **Given** a contributor reviews the architecture guide and Use Case catalog, **When** they look up paginated Knowledge Base object queries, **Then** only the canonical `GET /knowledge-base/kb-objects/{pipelineId}` endpoint is listed, while `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` remains accurately documented for single-object lookup.

---

### Edge Cases

- What happens to the underlying paginated Knowledge Base objects Use Case (`GetPaginatedKbObjectsUseCase`)? It remains completely intact because it still serves the canonical `GET /knowledge-base/kb-objects/{pipelineId}` endpoint; only the redundant `/synonyms/{pipelineId}` alias route is removed.
- What happens to `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`? It MUST remain intact and functional because it is still exposed by the API gateway and consumed by the frontend UI.
- What happens to historical specification records (such as earlier completed feature directories under `specs/001-*` through `specs/010-*`)? Historical specification archives remain untouched as a record of prior work; only active service code, tests, and live project documentation are updated.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The service MUST remove the unused `GET /knowledge-base/synonyms/{pipelineId}` alias endpoint so it is no longer exposed.
- **FR-002**: The service MUST preserve `GET /knowledge-base/kb-objects/{pipelineId}` (paginated Knowledge Base objects lookup) with identical pagination parameters, response structure, and behavior.
- **FR-003**: The service MUST preserve `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}` and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` with identical validation, lookup behavior, and response statuses.
- **FR-004**: The service MUST preserve the underlying paginated Knowledge Base objects Use Case and all other existing endpoints without modification or regression.
- **FR-005**: Automated controller and contract tests MUST be updated to reflect the removal of `/synonyms/{pipelineId}` (verifying the updated total endpoint count and confirming the preserved routes remain active).
- **FR-006**: Live project documentation (architecture guide, Use Case catalog index, and affected Use Case documentation) MUST remove all references to `GET /knowledge-base/synonyms/{pipelineId}` while keeping `GET /knowledge-base/kb-objects/{pipelineId}` and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` accurately documented.
- **FR-007**: All automated unit tests, architecture checks, and documentation governance checks MUST pass with zero failures or errors after the removal.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 0 handlers or exposed routes exist for `GET /knowledge-base/synonyms/{pipelineId}` in the service.
- **SC-002**: 100% of active Knowledge Base object and synonym-by-name lookup endpoints (`GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`) remain exposed and pass verification without regression.
- **SC-003**: 0 stale references to `GET /knowledge-base/synonyms/{pipelineId}` remain across active source code, tests, and live project documentation (excluding historical specification archives).
- **SC-004**: 100% of automated unit, contract, architecture, and documentation governance tests pass with 0 failures and 0 errors.

## Assumptions

- Cross-service verification already confirmed that `search-biological-objects` no longer calls `GET /knowledge-base/synonyms/{pipelineId}` (its unused client is removed under coordinated requirement `REQ-SBO-CLEANUP-01`), and neither `krakend-gateway`, `biopatternsg-ui`, `inferences`, `config-and-control`, `ontologies`, nor `integrations` calls it.
- `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` remains in active use through `krakend-gateway` and `biopatternsg-ui` and is explicitly out of scope for removal.
- Historical specification folders (`specs/001-*` through `specs/010-*`) are archival records and do not require retroactive editing.
