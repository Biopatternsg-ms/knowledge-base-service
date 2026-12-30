---

description: "Actionable, dependency-ordered task list for renaming pubmed-integration to knowledge-base-service"
---

# Tasks: Rename Service from `pubmed-integration` to `knowledge-base-service`

**Input**: Design documents from `/specs/010-rename-knowledge-base-service/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/rest-and-startup-contracts.md`, `quickstart.md`

**Tests**: Unit tests for updated/renamed components (`AppLifecycleBeanTest`, `KnowledgeBaseControllerTest`) and mandatory governance suites (`ArchitectureLayerTest`, `DocumentationGovernanceTest`) are explicitly required by `spec.md` (`FR-011`, `SC-004`).

**Organization**: Tasks are grouped by user story (P1 → P2) so each slice is independently verifiable.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Maps task to its user story (`[US1]`, `[US2]`, `[US3]`, `[US4]`)
- Exact repository-relative file paths are included in every task description.

---

## Phase 1: Setup (Baseline Verification)

**Purpose**: Confirm the current repository compiles and passes tests before applying the coordinated rename.

- [X] T001 Verify clean Java 21 baseline build and tests by running `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=ArchitectureLayerTest,DocumentationGovernanceTest` from repository root `pom.xml`

---

## Phase 2: User Story 1 - Expose All Knowledge Base Capabilities Under `/knowledge-base` (Priority: P1) 🎯 MVP

**Goal**: Rename the REST controller to `KnowledgeBaseController` and migrate its base path from `@Path("/pubmed")` to `@Path("/knowledge-base")` while preserving all 23 sub-paths, HTTP methods, validation annotations, and payloads verbatim.

**Independent Test**: Verify `KnowledgeBaseController` declares `@Path("/knowledge-base")` with all 23 sub-paths intact, `PubmedController` no longer exists, and `ArchitectureLayerTest` + `KnowledgeBaseControllerTest` pass.

### Implementation & Tests for User Story 1

- [X] T002 [US1] Create `src/main/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseController.java` by migrating `PubmedController` with Apache 2.0 header, class name `KnowledgeBaseController`, and `@Path("/knowledge-base")` preserving all 23 sub-paths from `contracts/rest-and-startup-contracts.md` verbatim
- [X] T003 [US1] Remove retired controller file `src/main/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/PubmedController.java` (depends on T002)
- [X] T004 [P] [US1] Create unit test `src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseControllerTest.java` verifying class-level `@Path("/knowledge-base")` and presence of key sub-path annotations (`/build-pairs`, `/generate-kb`, `/kb-config`, `/aligned-results/{pipelineId}`, `/biological-objects/{pipelineId}`, `/synonyms/{pipelineId}`, `/kb-events/{pipelineId}/by-restriction`, `/publications/by-pmids`)

**Checkpoint**: User Story 1 is independently testable via `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=KnowledgeBaseControllerTest,ArchitectureLayerTest`.

---

## Phase 3: User Story 2 - Identify the Service as `KNOWLEDGE_BASE_SERVICE` on Autonomous Startup Pipeline Resumption (Priority: P1)

**Goal**: Update autonomous startup pipeline resumption to send `"KNOWLEDGE_BASE_SERVICE"` and log under `KNOWLEDGE_BASE_SERVICE` while preserving `try (Response response = ...)` resource safety.

**Independent Test**: Run `AppLifecycleBeanTest` and verify `ResumePipelineRequest.microService()` equals `"KNOWLEDGE_BASE_SERVICE"` and the `Response` resource is closed.

### Implementation & Tests for User Story 2

- [X] T005 [P] [US2] Update startup resumption identifier from `"PUBMED_INTEGRATION"` to `"KNOWLEDGE_BASE_SERVICE"` (payload and log messages) in `src/main/java/com/biopatternsg/infrastructure/boot_functions/AppLifecycleBean.java`
- [X] T006 [US2] Update startup resumption assertions and display name from `PUBMED_INTEGRATION` to `KNOWLEDGE_BASE_SERVICE` in `src/test/java/com/biopatternsg/infrastructure/boot_functions/AppLifecycleBeanTest.java` (depends on T005)

**Checkpoint**: User Story 2 is independently testable via `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=AppLifecycleBeanTest`.

---

## Phase 4: User Story 3 - Align Build Artifact, Runtime Defaults, External Tool Identity, and Deployment Configuration (Priority: P2)

**Goal**: Update Maven `artifactId`, default `DB_NAME`, `ncbi.esearch.tool`, Jenkins deployment variables (`KNOWLEDGE_BASE_SERVICE_DATABASE`, `KNOWLEDGE_BASE_SERVICE_PORT`), and Docker image tag comments to `knowledge-base-service`.

**Independent Test**: Inspect updated build/config/deployment files and run `./mvnw -o package -DskipTests` to verify packaging succeeds under `knowledge-base-service` while preserving all RabbitMQ channels and MongoDB collection names.

### Implementation for User Story 3

- [X] T007 [P] [US3] Update `<artifactId>pubmed-integration</artifactId>` to `<artifactId>knowledge-base-service</artifactId>` in `pom.xml`
- [X] T008 [P] [US3] Update `quarkus.mongodb.database=${DB_NAME:knowledge-base-service}` and `ncbi.esearch.tool=knowledge-base-service` (preserving all RabbitMQ exchanges/queues and timeouts) in `src/main/resources/application.properties`
- [X] T009 [P] [US3] Update `PUBMED_INTEGRATION_DATABASE` to `KNOWLEDGE_BASE_SERVICE_DATABASE` and `PUBMED_INTEGRATION_PORT` to `KNOWLEDGE_BASE_SERVICE_PORT` in `jenkins/Jenkinsfile`
- [X] T010 [P] [US3] Update Docker image tag comments from `quarkus/pubmed-integration-jvm` to `quarkus/knowledge-base-service-jvm` in `src/main/docker/Dockerfile.jvm`
- [X] T011 [P] [US3] Update Docker image tag comments from `quarkus/pubmed-integration-legacy-jar` to `quarkus/knowledge-base-service-legacy-jar` in `src/main/docker/Dockerfile.legacy-jar`
- [X] T012 [P] [US3] Update Docker image tag comments from `quarkus/pubmed-integration` to `quarkus/knowledge-base-service` in `src/main/docker/Dockerfile.native`
- [X] T013 [P] [US3] Update Docker image tag comments from `quarkus/pubmed-integration` to `quarkus/knowledge-base-service` in `src/main/docker/Dockerfile.native-micro`

**Checkpoint**: User Story 3 is independently verifiable via `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o package -DskipTests`.

---

## Phase 5: User Story 4 - Synchronize Project Documentation, Architecture Guides, Use Case Catalog, and Constitution (Priority: P2)

**Goal**: Synchronize all live documentation, `.agents/` rules and Use Case catalog, and `.specify/memory/constitution.md` (`1.0.0` → `1.0.1`) to reference `knowledge-base-service`, `KnowledgeBaseController`, `KNOWLEDGE_BASE_SERVICE`, and `/knowledge-base/...` routes while keeping `DocumentationGovernanceTest` green.

**Independent Test**: Run `DocumentationGovernanceTest` and grep all live documentation for zero stale `pubmed-integration`, `PUBMED_INTEGRATION`, `PubmedController`, or `/pubmed/` references.

### Implementation for User Story 4

- [X] T014 [P] [US4] Update project title (`# knowledge-base-service`) and native executable path (`./target/knowledge-base-service-1.0.0-SNAPSHOT-runner`) in `README.md`
- [X] T015 [P] [US4] Update service name reference from `pubmed-integration` to `knowledge-base-service` in `documentation/expert_objects_alignment.md`
- [X] T016 [P] [US4] Amend constitution to `1.0.1` (`Last Amended: 2026-12-30`) with Sync Impact Report updating service name to `knowledge-base-service`, controller to `KnowledgeBaseController` (`@Path("/knowledge-base")`), and startup ID to `KNOWLEDGE_BASE_SERVICE` in `.specify/memory/constitution.md`
- [X] T017 [P] [US4] Update service name, `KnowledgeBaseController`, `KNOWLEDGE_BASE_SERVICE`, and all `/knowledge-base/*` routes in `.agents/architecture.md`
- [X] T018 [P] [US4] Update service name, `KnowledgeBaseController`, `@Path("/knowledge-base")`, and `KNOWLEDGE_BASE_SERVICE` in `.agents/architecture-rules.md`
- [X] T019 [P] [US4] Update service name from `pubmed-integration` to `knowledge-base-service` in `.agents/java-rules.md`
- [X] T020 [P] [US4] Update service name and all `/knowledge-base/*` routes in `.agents/use_cases/README.md`
- [X] T021 [P] [US4] Update `PubmedController` → `KnowledgeBaseController` and `/pubmed/*` → `/knowledge-base/*` in pipeline Use Case docs: `.agents/use_cases/BuildPubmedPairsUseCase.md`, `.agents/use_cases/SearchPubmedByPairsUseCase.md`, `.agents/use_cases/SearchPubtatorByPmidsUseCase.md`, `.agents/use_cases/GenerateKbForPipelineUseCase.md`, `.agents/use_cases/GenerateAlignedObjectsUseCase.md`
- [X] T022 [P] [US4] Update `PubmedController` → `KnowledgeBaseController` and `/pubmed/*` → `/knowledge-base/*` in KB object & role Use Case docs: `.agents/use_cases/GetPaginatedKbObjectsUseCase.md`, `.agents/use_cases/GetKbObjectByNameUseCase.md`, `.agents/use_cases/GetAllKbObjectsByPipelineUseCase.md`, `.agents/use_cases/UpdateKbObjectRolesUseCase.md`, `.agents/use_cases/ResetKbObjectRolesUseCase.md`
- [X] T023 [P] [US4] Update `PubmedController` → `KnowledgeBaseController` and `/pubmed/*` → `/knowledge-base/*` in KB event, alignment & publication Use Case docs: `.agents/use_cases/GetKbEventsByTermUseCase.md`, `.agents/use_cases/GetKbEventsByPipelineUseCase.md`, `.agents/use_cases/GetKbEventsByRestrictionUseCase.md`, `.agents/use_cases/GetAlignedResultsUseCase.md`, `.agents/use_cases/GetPublicationsByPmidsUseCase.md`
- [X] T024 [P] [US4] Update `PubmedController` → `KnowledgeBaseController` and `/pubmed/*` → `/knowledge-base/*` in KB config & biological role curation Use Case docs: `.agents/use_cases/SaveKbConfigUseCase.md`, `.agents/use_cases/GetKbConfigUseCase.md`, `.agents/use_cases/FindRolesUseCase.md`, `.agents/use_cases/GetBiologicalObjectsUseCase.md`, `.agents/use_cases/UpdateBiologicalObjectsUseCase.md`, `.agents/use_cases/ResetBiologicalObjectsRolesUseCase.md`

**Checkpoint**: User Story 4 is independently verifiable via `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=DocumentationGovernanceTest`.

---

## Phase 6: Polish & Cross-Cutting Verification

**Purpose**: Run full compile, test, governance, packaging, and zero-stale-reference checks per `quickstart.md`.

- [X] T025 Run zero-stale-reference audit across `pom.xml`, `README.md`, `jenkins/`, `documentation/`, `src/`, `.agents/`, and `.specify/memory/constitution.md` confirming zero matches for `pubmed-integration|PUBMED_INTEGRATION|PubmedController|/pubmed` while preserving PubMed/PubTator domain terms, MongoDB collection names, and RabbitMQ queue names
- [X] T026 Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o clean compile` from repository root `pom.xml`
- [X] T027 Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=ArchitectureLayerTest,DocumentationGovernanceTest` and full suite `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test` from repository root `pom.xml`
- [X] T028 Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o package -DskipTests` and verify `target/quarkus-app/` packages cleanly under artifact `knowledge-base-service`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — runs first to verify a clean baseline.
- **Phases 2–5 (US1, US2, US3, US4)**: All 4 user stories touch disjoint file sets and can run in parallel or in priority order (`US1` → `US2` → `US3` → `US4`) after Phase 1.
- **Phase 6 (Polish & Verification)**: Depends on Phases 2–5 completing.

### Within Each User Story

- **US1**: `T002` → `T003` (remove old `PubmedController.java` after creating `KnowledgeBaseController.java`); `T004` can be written alongside `T002`.
- **US2**: `T005` → `T006` (update test after `AppLifecycleBean`).
- **US3**: `T007`–`T013` are 100% independent and parallelizable `[P]`.
- **US4**: `T014`–`T024` are 100% independent and parallelizable `[P]`.

### Parallel Execution Examples

```bash
# US3 — All build, config, Jenkins, and Dockerfile updates in parallel:
T007 (pom.xml) | T008 (application.properties) | T009 (jenkins/Jenkinsfile) | T010–T013 (src/main/docker/Dockerfile.*)

# US4 — All documentation and governance sync tasks in parallel:
T014 (README.md) | T015 (documentation/) | T016 (constitution.md) | T017–T020 (.agents/*.md) | T021–T024 (.agents/use_cases/*.md)
```

---

## Implementation Strategy

### MVP First (User Story 1 + User Story 2)
1. Complete Phase 1 (Setup baseline check).
2. Complete Phase 2 (`US1`: `KnowledgeBaseController` on `@Path("/knowledge-base")`) and Phase 3 (`US2`: `AppLifecycleBean` sending `"KNOWLEDGE_BASE_SERVICE"`).
3. Validate core runtime contracts before updating build/deployment descriptors (`US3`) and documentation (`US4`).

### Full Coordinated Cutover (All Phases)
1. Execute Phases 1–5 in order (batching parallel `[P]` tasks per phase).
2. Execute Phase 6 verification gates (`grep` zero-stale-reference audit, `clean compile`, `ArchitectureLayerTest`, `DocumentationGovernanceTest`, full `mvnw test`, and `mvnw package`).
