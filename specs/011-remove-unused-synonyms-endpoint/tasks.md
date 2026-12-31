---

description: "Task list for removing the unused GET /knowledge-base/synonyms/{pipelineId} alias endpoint"
---

# Tasks: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Input**: Design documents from `/specs/011-remove-unused-synonyms-endpoint/`  
**Prerequisites**: `plan.md` (required), `spec.md` (required), `research.md`, `data-model.md`, `contracts/rest-endpoint-removal.md`, `quickstart.md`

**Tests**: Controller contract tests (`KnowledgeBaseControllerTest`), architecture tests (`ArchitectureLayerTest`), and documentation governance tests (`DocumentationGovernanceTest`) are explicitly required by FR-005 and FR-007.

**Organization**: Tasks are grouped by user story from `spec.md` to enable independent implementation and verification of each story. No Foundational phase is required because this feature is a surgical 5-file dead-route removal with zero shared infrastructure, schema, or domain changes.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (`US1`, `US2`, `US3`)
- All file paths are relative to the repository root (`services/pubmed-integration`)

---

## Phase 1: Setup (Baseline Verification)

**Purpose**: Confirm the existing test suite passes before making any edits.

- [X] T001 Run baseline verification with `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=KnowledgeBaseControllerTest,ArchitectureLayerTest,DocumentationGovernanceTest` against `src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseControllerTest.java`

**Checkpoint**: Baseline is green (all current tests pass before edits).

---

## Phase 2: User Story 1 - Retire the Unused Paginated Synonyms Alias Endpoint (Priority: P1) 🎯 MVP

**Goal**: Remove the unused `GET /knowledge-base/synonyms/{pipelineId}` alias handler (`getSynonyms`) from `KnowledgeBaseController` so the service no longer exposes the dead route.

**Independent Test**: Inspect `KnowledgeBaseController.java` and verify that `@GET @Path("/synonyms/{pipelineId}")` (`getSynonyms`) no longer exists, while `getKbObjects`, `getKbObjectByName`, `getSynonymsByName`, and `GetPaginatedKbObjectsUseCase` remain completely untouched.

### Implementation for User Story 1

- [X] T002 [US1] Remove the unused `getSynonyms` endpoint method (`@GET @Path("/synonyms/{pipelineId}")`, lines 252–260) while keeping `getKbObjects`, `getKbObjectByName`, and `getSynonymsByName` intact in `src/main/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseController.java`

**Checkpoint**: User Story 1 complete — `GET /knowledge-base/synonyms/{pipelineId}` is no longer exposed by the controller.

---

## Phase 3: User Story 2 - Preserve All Active Knowledge Base Object and Single-Synonym Lookup Endpoints (Priority: P1)

**Goal**: Update controller contract tests to verify that `/synonyms/{pipelineId}` is absent, the total annotated endpoint count drops from `23` to `22`, and all active routes (`/kb-objects/{pipelineId}`, `/kb-objects/{pipelineId}/by-name/{name}`, `/synonyms/{pipelineId}/by-name/{name}`) remain exposed without regression.

**Independent Test**: Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=KnowledgeBaseControllerTest` and verify all assertions pass with 0 failures.

### Tests & Verification for User Story 2

- [X] T003 [US2] Update `src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseControllerTest.java` to remove `"/synonyms/{pipelineId}"` from expected sub-paths, add an explicit negative assertion (`doesNotContain("/synonyms/{pipelineId}")`), update the expected annotated endpoint count from `23` to `22`, and preserve assertions for `"/kb-objects/{pipelineId}"`, `"/kb-objects/{pipelineId}/by-name/{name}"`, and `"/synonyms/{pipelineId}/by-name/{name}"`
- [X] T004 [US2] Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=KnowledgeBaseControllerTest` to verify US1 and US2 contract assertions pass against `src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseControllerTest.java`

**Checkpoint**: User Stories 1 and 2 complete — retired route is verified absent and all 22 active endpoints (including `/kb-objects/{pipelineId}`, `/kb-objects/{pipelineId}/by-name/{name}`, and `/synonyms/{pipelineId}/by-name/{name}`) are verified preserved.

---

## Phase 4: User Story 3 - Synchronize Live Documentation and Automated Verification Suites (Priority: P2)

**Goal**: Remove all stale references to `GET /knowledge-base/synonyms/{pipelineId}` from live architecture and Use Case documentation while preserving accurate references to `GET /knowledge-base/kb-objects/{pipelineId}` and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`.

**Independent Test**: Run `grep -rn "synonyms/{pipelineId}" .agents/ | grep -v "by-name"` (0 matches) and execute `DocumentationGovernanceTest` and `ArchitectureLayerTest`.

### Implementation for User Story 3

- [X] T005 [P] [US3] Remove the `KnowledgeBaseController#getSynonyms` delivery adapter bullet (line 15) and the `/knowledge-base/synonyms/{pipelineId}` backward-compatibility bullet (line 38) from `.agents/use_cases/GetPaginatedKbObjectsUseCase.md`
- [X] T006 [P] [US3] Remove `, GET /knowledge-base/synonyms/{pipelineId}` from the `GetPaginatedKbObjectsUseCase` row (line 16) while keeping `GET /knowledge-base/kb-objects/{pipelineId}` and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` intact in `.agents/use_cases/README.md`
- [X] T007 [P] [US3] Remove ` y GET /knowledge-base/synonyms/{pipelineId}` from Section 5 (`GetPaginatedKbObjectsUseCase` row, line 165) while keeping `GET /knowledge-base/kb-objects/{pipelineId}` and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` intact in `.agents/architecture.md`

**Checkpoint**: All 3 live documentation files are synchronized and drift-free.

---

## Phase 5: Polish & Cross-Cutting Verification

**Purpose**: Run full zero-stale-reference audit, clean compilation, governance checks, and full unit test suite per `quickstart.md`.

- [X] T008 Run zero-stale-reference audit (`grep -rn "synonyms/{pipelineId}" src/ .agents/ README.md documentation/ .specify/memory/ | grep -v "by-name"`) and verify only the negative assertion in `src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/KnowledgeBaseControllerTest.java` matches (excluding historical `specs/001-*` through `specs/010-*`)
- [X] T009 Run clean build and targeted governance/contract checks (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o clean compile && JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=ArchitectureLayerTest,DocumentationGovernanceTest,KnowledgeBaseControllerTest`)
- [X] T010 Run full test suite (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test`) and confirm `BUILD SUCCESS` with `0` failures and `0` errors across all tests per `specs/011-remove-unused-synonyms-endpoint/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — starts immediately.
- **Phase 2 (US1 — P1, MVP)**: Depends on Phase 1 (T001).
- **Phase 3 (US2 — P1)**: Depends on Phase 2 (T002), since `KnowledgeBaseControllerTest` validates the 22-endpoint surface after `getSynonyms` is removed.
- **Phase 4 (US3 — P2)**: Independent of Phase 2/3 file edits (edits `.agents/` docs only); can run in parallel with or immediately after Phase 3.
- **Phase 5 (Polish & Verification)**: Depends on Phases 2, 3, and 4 being complete.

### User Story Dependencies

- **US1 (P1)**: Independent — removes dead route handler in `KnowledgeBaseController.java`.
- **US2 (P1)**: Validates US1 removal and active route preservation in `KnowledgeBaseControllerTest.java`.
- **US3 (P2)**: Independent documentation updates across 3 `.agents/` files (`T005`, `T006`, `T007`).

### Parallel Opportunities

- All three documentation tasks in Phase 4 (`T005`, `T006`, `T007`) modify distinct files and are marked `[P]` so they can be executed in parallel in a single turn.

---

## Parallel Example: User Story 3

```bash
# Execute all three live documentation updates in parallel (distinct files, no dependencies):
Task T005: Update .agents/use_cases/GetPaginatedKbObjectsUseCase.md
Task T006: Update .agents/use_cases/README.md
Task T007: Update .agents/architecture.md
```

---

## Implementation Strategy

### MVP First (User Stories 1 & 2)

1. Complete Phase 1: Baseline check (`T001`).
2. Complete Phase 2: Remove `getSynonyms` from `KnowledgeBaseController.java` (`T002`).
3. Complete Phase 3: Update and run `KnowledgeBaseControllerTest.java` (`T003`, `T004`).
4. **STOP and VALIDATE**: Confirm `/synonyms/{pipelineId}` is gone and all 22 active endpoints pass.

### Complete Delivery

5. Complete Phase 4: Synchronize `.agents/` documentation in parallel (`T005`, `T006`, `T007`).
6. Complete Phase 5: Run grep audit, clean compile, governance tests, and full test suite (`T008`, `T009`, `T010`).

---

## Notes

- **Do NOT touch** `GetPaginatedKbObjectsUseCase`, `GetPaginatedKbObjects`, `GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}`, or historical `specs/001-*` through `specs/010-*`.
- **Always use JDK 21** (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o ...`) to avoid Lombok incompatibility with system JDK 25.
- Every task follows strict checklist format (`- [ ] T### [P?] [US#?] Description with file path`).
