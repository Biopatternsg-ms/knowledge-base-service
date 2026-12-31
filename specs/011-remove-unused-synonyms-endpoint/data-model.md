# Phase 1 Data Model: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Feature**: `011-remove-unused-synonyms-endpoint`  
**Date**: 2026-12-31  
**Source Spec**: [`spec.md`](spec.md)

---

## 1. Domain & Persistence Impact

This cleanup feature introduces **zero changes** to domain models (`com.biopatternsg.domain.model.*`), MongoDB collections (`com.biopatternsg.infrastructure.mongo.*`), outbound ports, or RabbitMQ schemas.

- `KbObject` and `PaginatedResult<KbObject>` remain completely unchanged.
- `GetPaginatedKbObjects` (Inbound Port) and `GetPaginatedKbObjectsUseCase` remain completely unchanged and continue serving `GET /knowledge-base/kb-objects/{pipelineId}`.

## 2. REST Endpoint Surface Delta

- **Removed**: `KnowledgeBaseController#getSynonyms` (`GET /knowledge-base/synonyms/{pipelineId}`)
- **Total Annotated Controller Endpoints**: `23` → `22`
- **Preserved Related Endpoints**:
  - `GET /knowledge-base/kb-objects/{pipelineId}` (`KnowledgeBaseController#getKbObjects`)
  - `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}` (`KnowledgeBaseController#getKbObjectByName`)
  - `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` (`KnowledgeBaseController#getSynonymsByName`)
