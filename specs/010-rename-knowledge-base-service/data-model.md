# Phase 1 Data Model: Rename Service to `knowledge-base-service`

**Feature**: `010-rename-knowledge-base-service`  
**Date**: 2026-12-30  
**Source Spec**: [`spec.md`](spec.md)

---

## 1. Service Identity & Configuration Entities

This feature introduces **no new MongoDB collections or domain schema changes**. It updates the operational identity metadata and external routing/registration values across build, runtime, and deployment descriptors.

### 1.1. Service Identity Profile

| Attribute | Previous Value | Target Value | Source File | Validation Rule |
|---|---|---|---|---|
| Maven `artifactId` | `pubmed-integration` | `knowledge-base-service` | `pom.xml` | Lowercase kebab-case matching repository/container identity |
| Default MongoDB `DB_NAME` | `pubmed-integration` | `knowledge-base-service` | `src/main/resources/application.properties` | Overridable via `DB_NAME` env var |
| NCBI ESearch `tool` | `pubmed-integration` | `knowledge-base-service` | `src/main/resources/application.properties` | Non-blank identifier sent to NCBI E-utilities |
| Jenkins DB Env Var | `PUBMED_INTEGRATION_DATABASE` | `KNOWLEDGE_BASE_SERVICE_DATABASE` | `jenkins/Jenkinsfile` | Passed to container `-e DB_NAME=...` |
| Jenkins Port Env Var | `PUBMED_INTEGRATION_PORT` | `KNOWLEDGE_BASE_SERVICE_PORT` | `jenkins/Jenkinsfile` | Passed to container `-p ...:8080` |
| Docker Tag Docs | `quarkus/pubmed-integration*` | `quarkus/knowledge-base-service*` | `src/main/docker/Dockerfile.*` | Consistent with Maven `artifactId` |

### 1.2. Startup Resumption Registration

- **Record**: `com.biopatternsg.infrastructure.adapters.dtos.ResumePipelineRequest(String microService)` (structure unchanged)
- **Field Value Change**:
  - `microService`: `"PUBMED_INTEGRATION"` → `"KNOWLEDGE_BASE_SERVICE"`
- **Producer**: `com.biopatternsg.infrastructure.boot_functions.AppLifecycleBean#onStart`
- **Consumer**: `config-and-control` (`POST /config-and-control/pipelines/resume`, deserialized as `MicroService.KNOWLEDGE_BASE_SERVICE`)

### 1.3. Exposed Endpoint Surface

- **Controller Class**: `com.biopatternsg.infrastructure.adapters.in.restcontrollers.KnowledgeBaseController` (renamed from `PubmedController`)
- **Base Path**: `@Path("/knowledge-base")` (changed from `@Path("/pubmed")`)
- **Sub-paths**: All 23 sub-paths, query/path parameters, request DTOs, response payloads, and HTTP status codes remain 100% unchanged (enumerated in [`contracts/rest-and-startup-contracts.md`](contracts/rest-and-startup-contracts.md)).

---

## 2. Preserved Persistence & Messaging Invariants (Unchanged)

The following persisted schemas and messaging topologies MUST NOT change:

- **MongoDB Collections (`com.biopatternsg.infrastructure.mongo.*`)**:
  - `pairs`, `pubmed_results`, `search_progress`, `pubtator_results`, `pubtator_search_progress`, `kb_events`, `kb_objects`, `alignedResults`, `kb_config`
- **RabbitMQ Topology (`src/main/resources/application.properties`)**:
  - `exchange-ncbi-pubmed` / `ncbi-pubmed-queue` (`ncbi-out` / `ncbi-in`)
  - `exchange-pubtator` / `pubtator-queue` (`pubtator-out` / `pubtator-in`)
  - `exchange-pubtator-objects` / `pubtator-objects-queue` (`pubtator-objects-out`)
- **Domain Enums (`com.biopatternsg.domain.model.PipelineSteps`)**:
  - All step values (`COMBINATIONS`, `SEARCH_PUBMED_IDS`, `SEARCH_PUBTATOR`, `BUILD_KNOWLEDGE_BASE`, `GENERATE_ALIGNED_OBJECTS`, `CONFIGURE_KNOWLEDGE_BASE`, `FIND_ROLES`, `UPDATE_BIOLOGICAL_OBJECTS`, etc.) remain unchanged.
