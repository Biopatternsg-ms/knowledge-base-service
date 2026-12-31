# Phase 0 Research: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Feature**: `011-remove-unused-synonyms-endpoint`  
**Date**: 2026-12-31  
**Source Spec**: [`spec.md`](spec.md)

---

## 1. Decision: Remove Only `KnowledgeBaseController#getSynonyms` (`GET /knowledge-base/synonyms/{pipelineId}`)

- **Decision**: Delete `getSynonyms(String pipelineId, int page, int size)` (`@GET @Path("/synonyms/{pipelineId}")`) from `com.biopatternsg.infrastructure.adapters.in.restcontrollers.KnowledgeBaseController`, leaving `GetPaginatedKbObjects`, `GetPaginatedKbObjectsUseCase`, `getKbObjects` (`GET /knowledge-base/kb-objects/{pipelineId}`), `getKbObjectByName` (`GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`), and `getSynonymsByName` (`GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`) completely intact.
- **Rationale**:
  - `getSynonyms` is a pure 1-line delegation alias to `getKbObjects(pipelineId, page, size)` with zero active consumers across the BioPatternsG ecosystem (`search-biological-objects`'s dead client is removed under `REQ-SBO-CLEANUP-01`, and `krakend-gateway` does not expose `/synonyms/{pipelineId}`).
  - `getSynonymsByName` (`GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`) is still actively routed by `krakend-gateway` and consumed by `biopatternsg-ui` and MUST remain untouched.
  - `GetPaginatedKbObjectsUseCase` remains active behind `GET /knowledge-base/kb-objects/{pipelineId}` and requires no domain or application changes.
- **Alternatives Considered**:
  - *Also remove `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`*: Rejected because it is actively consumed through `krakend-gateway` and `biopatternsg-ui` (explicitly out of scope).
  - *Deprecate with a header instead of removing*: Rejected because zero consumers exist and dead-code removal is the explicit objective of `REQ-KBS-CLEANUP-01`.

---

## 2. Decision: Update Controller Contract Test & Live Documentation Synchronously

- **Decision**: Update `KnowledgeBaseControllerTest` (remove `"/synonyms/{pipelineId}"` from expected sub-paths, assert `doesNotContain("/synonyms/{pipelineId}")`, and update the total annotated endpoint count from `23` to `22`) and synchronize `.agents/use_cases/GetPaginatedKbObjectsUseCase.md`, `.agents/use_cases/README.md`, and `.agents/architecture.md` (Section 5).
- **Rationale**:
  - Guarantees regression protection that `/synonyms/{pipelineId}` stays removed while all 22 active endpoints (including `/kb-objects/{pipelineId}`, `/kb-objects/{pipelineId}/by-name/{name}`, and `/synonyms/{pipelineId}/by-name/{name}`) remain exposed.
  - Keeps `DocumentationGovernanceTest` green with zero documentation drift.
- **Alternatives Considered**:
  - *Only delete the controller method without adding a negative assertion in `KnowledgeBaseControllerTest`*: Rejected—adding an explicit negative assertion makes the removal verifiable and prevents accidental reintroduction.
