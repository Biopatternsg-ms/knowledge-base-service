# Phase 0 Research: Rename Service to `knowledge-base-service`

**Feature**: `010-rename-knowledge-base-service`  
**Date**: 2026-12-30  
**Source Spec**: [`spec.md`](spec.md)

---

## 1. Decision: REST Controller Class Rename (`PubmedController` → `KnowledgeBaseController`)

- **Decision**: Rename `com.biopatternsg.infrastructure.adapters.in.restcontrollers.PubmedController` to `KnowledgeBaseController` and change its class-level `@Path("/pubmed")` annotation to `@Path("/knowledge-base")`, keeping all 23 sub-paths and handler methods intact.
- **Rationale**:
  - `ArchitectureLayerTest#controllersNamingConventionTest` requires every class in `..infrastructure.adapters.in.restcontrollers..` to end with `Controller`. `KnowledgeBaseController` satisfies ArchUnit while aligning class naming with the `/knowledge-base` base path and the service's new identity (`knowledge-base-service`).
  - Zero unit tests in `src/test/` currently reference `PubmedController`, making the rename low-risk and clean.
  - All 21 Use Case docs in `.agents/use_cases/*.md` referencing `PubmedController` will be updated in lockstep to `KnowledgeBaseController`.
- **Alternatives Considered**:
  - *Keep class name `PubmedController` with `@Path("/knowledge-base")`*: Rejected because it leaves a misleading legacy name in the single primary REST adapter and in all Use Case documentation.
  - *Split into multiple controllers by resource*: Rejected as out of scope for a pure coordinated rename (could introduce unnecessary churn in this simultaneous multi-service release).

---

## 2. Decision: MongoDB Default Database Name & Production Data Preservation

- **Decision**: Update `quarkus.mongodb.database=${DB_NAME:knowledge-base-service}` in `src/main/resources/application.properties` and update `jenkins/Jenkinsfile` to inject `-e DB_NAME='${KNOWLEDGE_BASE_SERVICE_DATABASE}'` and `-p ${KNOWLEDGE_BASE_SERVICE_PORT}:8080`.
- **Rationale**:
  - Keeps local/default execution aligned with the new service name (`knowledge-base-service`).
  - Preserves complete operational flexibility in production: operators can set `KNOWLEDGE_BASE_SERVICE_DATABASE=pubmed-integration` in Jenkins to retain existing production collections (`pubtator_results`, `kb_events`, `kb_objects`, `alignedResults`, `kb_config`) with zero data migration, or switch to `knowledge-base-service` after cloning the database.
  - MongoDB collection names (`@MongoEntity(collection = ...)`) remain untouched.
- **Alternatives Considered**:
  - *Keep `DB_NAME:pubmed-integration` default forever*: Rejected because new environments would still provision a database with the retired name.
  - *Hardcode database rename migration scripts inside app startup*: Rejected as risky and out of scope for service runtime code.

---

## 3. Decision: Startup Pipeline Resumption Identifier (`PUBMED_INTEGRATION` → `KNOWLEDGE_BASE_SERVICE`)

- **Decision**: Update `AppLifecycleBean` to send `new ResumePipelineRequest("KNOWLEDGE_BASE_SERVICE")` and log startup/dispatch messages with `KNOWLEDGE_BASE_SERVICE`. Update `AppLifecycleBeanTest` accordingly.
- **Rationale**:
  - Coordinated with `REQ-CC-RENAME-01` in `config-and-control`, where `MicroService.PUBMED_INTEGRATION` and `PipelineStage.PUBMED_INTEGRATION` are renamed to `KNOWLEDGE_BASE_SERVICE` (verified in `config-and-control` that neither enum is persisted in MongoDB; `PipelineStage` is derived from `PipelineSteps`).
  - Preserves existing `try (Response response = ...)` resource cleanup and SLF4J logging.
- **Alternatives Considered**:
  - *Keep `"PUBMED_INTEGRATION"`*: Rejected because `config-and-control` will reject `"PUBMED_INTEGRATION"` once `REQ-CC-RENAME-01` is deployed simultaneously.

---

## 4. Decision: Preservation of PubMed & PubTator Domain Identifiers

- **Decision**: Explicitly preserve all PubMed/PubTator domain concepts:
  - `PipelineSteps.SEARCH_PUBMED_IDS`, `PipelineSteps.SEARCH_PUBTATOR`
  - `BuildPubmedPairs*`, `SearchPubmedByPairs*`, `SearchPubtatorByPmids*`
  - MongoDB collections: `pubmed_results`, `pubtator_results`, `pairs`, `search_progress`, `pubtator_search_progress`, `kb_events`, `kb_objects`, `alignedResults`, `kb_config`
  - RabbitMQ topology: `exchange-ncbi-pubmed`, `ncbi-pubmed-queue`, `exchange-pubtator`, `pubtator-queue`, `exchange-pubtator-objects`, `pubtator-objects-queue`
  - Domain field names: `pubmedId`, `pubmedIds`, `pmid`, `pmids`
- **Rationale**: These identifiers represent actual biological literature sources (NCBI PubMed and PubTator3) and live database/broker schemas; renaming them would corrupt existing pipeline documents and RabbitMQ bindings without semantic benefit.
- **Alternatives Considered**:
  - *Global blind search-and-replace of `pubmed`*: Rejected—would break MongoDB schemas, RabbitMQ queues, and PubMed domain logic.

---

## 5. Decision: Constitution & Documentation Governance Sync

- **Decision**: Update `.specify/memory/constitution.md` as a `PATCH` amendment (`1.0.0` → `1.0.1`, `Last Amended: 2026-12-30`), update `.agents/architecture.md`, `.agents/architecture-rules.md`, `.agents/java-rules.md`, `.agents/use_cases/README.md`, all 21 affected `.agents/use_cases/*.md` files, `README.md`, `documentation/expert_objects_alignment.md`, and `src/main/docker/Dockerfile.*`. Leave historical archives (`specs/001-*` through `specs/009-*` and `PULL_REQUEST.md`) untouched.
- **Rationale**:
  - Keeps `DocumentationGovernanceTest` green (100% 1:1 Use Case docs with Mermaid `sequenceDiagram`, `README.md`, and Section 5 of `.agents/architecture.md`).
  - Follows Constitution Governance section: service name/path refinements without changing principles are a `PATCH` version bump (`1.0.0` → `1.0.1`) with a Sync Impact Report.
- **Alternatives Considered**:
  - *Rewrite historical specs `001`–`009`*: Rejected because past specifications document historical context as originally executed.
