# Interface Contracts: `knowledge-base-service`

**Feature**: `010-rename-knowledge-base-service`  
**Date**: 2026-12-30  
**Base URL (Internal Docker Network)**: `http://knowledge-base-service:8080`

---

## 1. Inbound HTTP REST Contract (`KnowledgeBaseController`, `@Path("/knowledge-base")`)

Every sub-path, HTTP method, header (`x-user-id`), request payload, response payload, and status code is preserved verbatim; only the class-level base path changes from `/pubmed` → `/knowledge-base`.

### 1.1. Asynchronous Pipeline Trigger Endpoints (`202 Accepted`)

| Method | Previous Path | New Path | Request DTO | Consumer(s) |
|---|---|---|---|---|
| `POST` | `/pubmed/build-pairs` | `/knowledge-base/build-pairs` | `BuildPairsRequest` | `config-and-control` |
| `POST` | `/pubmed/search-pubmed-ids-by-pairs` | `/knowledge-base/search-pubmed-ids-by-pairs` | `SearchPairsByPipelineRequest` | `config-and-control` |
| `POST` | `/pubmed/search-pubtator-by-pmids` | `/knowledge-base/search-pubtator-by-pmids` | `SearchPubtatorByPipelineRequest` | `config-and-control` |
| `POST` | `/pubmed/generate-kb` | `/knowledge-base/generate-kb` | `SearchPubtatorByPipelineRequest` | `config-and-control`, `krakend-gateway` / UI |
| `POST` | `/pubmed/generate-aligned-objects` | `/knowledge-base/generate-aligned-objects` | `GenerateAlignedObjectsRequest` | `config-and-control` |
| `POST` | `/pubmed/find-roles` | `/knowledge-base/find-roles` | `FindRolesRequest` | `config-and-control`, `krakend-gateway` / UI |

### 1.2. Synchronous Knowledge Base, Alignment, Roles & Publication Endpoints (`200 OK` / `400` / `404`)

| Method | Previous Path | New Path | Primary Consumer(s) |
|---|---|---|---|
| `GET` | `/pubmed/kb-objects/{pipelineId}` | `/knowledge-base/kb-objects/{pipelineId}` | Internal / API |
| `GET` | `/pubmed/kb-objects/{pipelineId}/by-name/{name}` | `/knowledge-base/kb-objects/{pipelineId}/by-name/{name}` | Internal / API |
| `GET` | `/pubmed/kb-objects/{pipelineId}/all` | `/knowledge-base/kb-objects/{pipelineId}/all` | Internal / API |
| `PATCH` | `/pubmed/kb-objects/{pipelineId}/roles` | `/knowledge-base/kb-objects/{pipelineId}/roles` | Internal / API |
| `DELETE` | `/pubmed/kb-objects/{pipelineId}/roles` | `/knowledge-base/kb-objects/{pipelineId}/roles` | Internal / API |
| `GET` | `/pubmed/synonyms/{pipelineId}` | `/knowledge-base/synonyms/{pipelineId}` | `search-biological-objects` |
| `GET` | `/pubmed/synonyms/{pipelineId}/by-name/{name}` | `/knowledge-base/synonyms/{pipelineId}/by-name/{name}` | `krakend-gateway` / UI |
| `GET` | `/pubmed/kb-events/{pipelineId}/by-term/{term}` | `/knowledge-base/kb-events/{pipelineId}/by-term/{term}` | `krakend-gateway` / UI |
| `GET` | `/pubmed/kb-events/{pipelineId}` | `/knowledge-base/kb-events/{pipelineId}` | Internal / API |
| `POST` | `/pubmed/kb-events/{pipelineId}/by-restriction` | `/knowledge-base/kb-events/{pipelineId}/by-restriction` | `inferences` |
| `GET` | `/pubmed/aligned-results/{pipelineId}` | `/knowledge-base/aligned-results/{pipelineId}` | `inferences`, `krakend-gateway` / UI |
| `POST` | `/pubmed/publications/by-pmids` | `/knowledge-base/publications/by-pmids` | Internal / AI Reasoning |
| `POST` | `/pubmed/kb-config` | `/knowledge-base/kb-config` | `krakend-gateway` / UI |
| `GET` | `/pubmed/kb-config/{pipelineId}` | `/knowledge-base/kb-config/{pipelineId}` | `inferences`, `krakend-gateway` / UI |
| `GET` | `/pubmed/biological-objects/{pipelineId}` | `/knowledge-base/biological-objects/{pipelineId}` | `inferences`, `krakend-gateway` / UI |
| `PUT` | `/pubmed/biological-objects/{pipelineId}` | `/knowledge-base/biological-objects/{pipelineId}` | `krakend-gateway` / UI |
| `POST` | `/pubmed/biological-objects/{pipelineId}/reset` | `/knowledge-base/biological-objects/{pipelineId}/reset` | `krakend-gateway` / UI |

---

## 2. Outbound Startup Resumption Contract (`AppLifecycleBean`)

- **Target Service**: `config-and-control` (`config-and-control-api`)
- **HTTP Method & Path**: `POST /config-and-control/pipelines/resume`
- **Payload**:
  ```json
  {
    "microService": "KNOWLEDGE_BASE_SERVICE"
  }
  ```
- **Lifecycle**: Triggered asynchronously 10 seconds after `StartupEvent`; JAX-RS `Response` closed via `try-with-resources`; errors logged without crashing startup.

---

## 3. Deployment & Runtime Environment Contract

| Variable | Where Used | Purpose | Default / Cutover Guidance |
|---|---|---|---|
| `KNOWLEDGE_BASE_SERVICE_DATABASE` | `jenkins/Jenkinsfile` → `-e DB_NAME=...` | Target MongoDB database name | Set to `pubmed-integration` to preserve existing production data without migration, or `knowledge-base-service` after DB migration |
| `KNOWLEDGE_BASE_SERVICE_PORT` | `jenkins/Jenkinsfile` → `-p ...:8080` | Host port mapping | Matches existing service port allocation |
| `DB_NAME` | `application.properties` | Local/container MongoDB database | Default: `knowledge-base-service` |
| `ncbi.esearch.tool` | `application.properties` | NCBI E-utilities client identifier | `knowledge-base-service` |
