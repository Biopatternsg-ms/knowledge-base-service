# Implementation Plan: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Branch**: `011-remove-unused-synonyms-endpoint` | **Date**: 2026-12-31 | **Spec**: [`spec.md`](spec.md)

**Input**: Feature specification from `/specs/011-remove-unused-synonyms-endpoint/spec.md` (derived from `SDD/pubmed-integrations/10-remove-unused-synonyms-endpoint/requirement.md`)

## Summary

Remove the unused alias endpoint `GET /knowledge-base/synonyms/{pipelineId}` (`KnowledgeBaseController#getSynonyms`) from `knowledge-base-service`, update `KnowledgeBaseControllerTest` to assert its removal and the updated endpoint count (`22`), and synchronize `.agents/use_cases/GetPaginatedKbObjectsUseCase.md`, `.agents/use_cases/README.md`, and `.agents/architecture.md` while keeping `GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` completely intact.

## Technical Context

**Language/Version**: Java 21 (Quarkus 3.31.4)  
**Primary Dependencies**: Quarkus REST (`jakarta.ws.rs.*`), JUnit 5, AssertJ, ArchUnit  
**Storage**: N/A (no persistence changes)  
**Testing**: JUnit 5 (`./mvnw -o test` with Java 21), `KnowledgeBaseControllerTest`, `ArchitectureLayerTest`, `DocumentationGovernanceTest`  
**Target Platform**: Linux Docker container (`knowledge-base-service`)  
**Project Type**: Single Quarkus microservice (Hexagonal Architecture)  
**Performance Goals**: Zero runtime impact (dead route removal only)  
**Constraints**: Must preserve `GetPaginatedKbObjectsUseCase`, `GET /knowledge-base/kb-objects/{pipelineId}`, `GET /knowledge-base/kb-objects/{pipelineId}/by-name/{name}`, and `GET /knowledge-base/synonyms/{pipelineId}/by-name/{name}` intact  
**Scale/Scope**: 5 files in this repository (1 REST controller, 1 controller unit test, 3 `.agents/` markdown documents)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Pre-Design Check | Post-Design Check | Notes |
|---|---|---|---|
| **I. Hexagonal Layer Isolation (NON-NEGOTIABLE)** | PASS | PASS | Touches only the inbound REST adapter (`infrastructure.adapters.in.restcontrollers.KnowledgeBaseController`); `domain` and `application` remain untouched. |
| **II. Use Cases & Application Services Encapsulation** | PASS | PASS | `GetPaginatedKbObjects` and `GetPaginatedKbObjectsUseCase` remain intact behind `/knowledge-base/kb-objects/{pipelineId}`. |
| **III. Zero Business Logic in Inbound & Outbound Adapters** | PASS | PASS | Removes redundant delegation method from `KnowledgeBaseController`. |
| **IV. Java 21 Clean Code & Method Discipline** | PASS | PASS | Pure dead-code removal with clean test coverage. |
| **V. Stateless Pure Mappers, Naming Conventions & Use Case Documentation** | PASS | PASS | `.agents/use_cases/GetPaginatedKbObjectsUseCase.md`, `.agents/use_cases/README.md`, and `.agents/architecture.md` updated synchronously. |

**Gate Evaluation**: **PASSED** (zero violations).

## Project Structure

### Documentation (this feature)

```text
specs/011-remove-unused-synonyms-endpoint/
├── plan.md                                  # This file (/speckit-plan output)
├── research.md                              # Phase 0 decisions & rationale
├── data-model.md                            # Confirms zero data model changes + endpoint delta
├── quickstart.md                            # End-to-end verification guide
├── contracts/
│   └── rest-endpoint-removal.md             # Retired vs preserved endpoint contract
├── checklists/
│   └── requirements.md                      # Spec quality validation checklist
└── tasks.md                                 # Phase 2 output (/speckit-tasks - NOT created here)
```

### Source Code & Governance Files Impacted (repository root)

```text
src/main/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/
└── KnowledgeBaseController.java             # Delete getSynonyms (@GET @Path("/synonyms/{pipelineId}"))
src/test/java/com/biopatternsg/infrastructure/adapters/in/restcontrollers/
└── KnowledgeBaseControllerTest.java         # Assert /synonyms/{pipelineId} removed & 22 endpoints remain
.agents/
├── architecture.md                          # Section 5: remove GET /knowledge-base/synonyms/{pipelineId}
└── use_cases/
    ├── README.md                            # Index: remove GET /knowledge-base/synonyms/{pipelineId}
    └── GetPaginatedKbObjectsUseCase.md      # Remove KnowledgeBaseController#getSynonyms alias references
```

**Structure Decision**: Surgical 5-file cleanup within the existing Quarkus Hexagonal Architecture structure. No new classes, packages, or configuration changes are required.

## Complexity Tracking

No Constitution Check violations exist; table omitted.
