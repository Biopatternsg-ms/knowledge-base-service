# Interface Contract Delta: `GET /knowledge-base/synonyms/{pipelineId}` Removal

**Feature**: `011-remove-unused-synonyms-endpoint`  
**Date**: 2026-12-31  
**Controller**: `com.biopatternsg.infrastructure.adapters.in.restcontrollers.KnowledgeBaseController` (`@Path("/knowledge-base")`)

---

## 1. Retired Endpoint (Removed)

| Method | Retired Path | Handler Removed | Reason |
|---|---|---|---|
| `GET` | `/knowledge-base/synonyms/{pipelineId}` | `KnowledgeBaseController#getSynonyms` | Unused alias with zero platform consumers (`REQ-KBS-CLEANUP-01` / `REQ-SBO-CLEANUP-01`) |

## 2. Preserved Related Endpoints (Unchanged)

| Method | Path | Handler | Status |
|---|---|---|---|
| `GET` | `/knowledge-base/kb-objects/{pipelineId}?page=0&size=50` | `KnowledgeBaseController#getKbObjects` | Preserved (canonical paginated KB objects endpoint) |
| `GET` | `/knowledge-base/kb-objects/{pipelineId}/by-name/{name}` | `KnowledgeBaseController#getKbObjectByName` | Preserved |
| `GET` | `/knowledge-base/synonyms/{pipelineId}/by-name/{name}` | `KnowledgeBaseController#getSynonymsByName` | Preserved (active via `krakend-gateway` and `biopatternsg-ui`) |
