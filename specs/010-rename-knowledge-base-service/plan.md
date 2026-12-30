# Implementation Plan: Rename Service from `pubmed-integration` to `knowledge-base-service`

**Branch**: `010-rename-knowledge-base-service` | **Date**: 2026-12-30 | **Spec**: [`spec.md`](spec.md)

**Input**: Feature specification from `/specs/010-rename-knowledge-base-service/spec.md` (derived from `SDD/pubmed-integrations/09-rename-to-knowledge-base-service/requirement.md`)

## Summary

Rename this microservice cleanly from `pubmed-integration` to **`knowledge-base-service`** as part of a synchronized multi-repository cutover across the BioPatternsG ecosystem:
1. Update Maven `artifactId`, default MongoDB `DB_NAME`, NCBI ESearch `tool`, `jenkins/Jenkinsfile` environment variables, and `src/main/docker/Dockerfile.*` usage comments.
2. Rename `PubmedController` → `KnowledgeBaseController` and update its class-level `@Path("/pubmed")` → `@Path("/knowledge-base")`, preserving all 23 sub-paths and request/response contracts verbatim.
3. Update `AppLifecycleBean` (and `AppLifecycleBeanTest`) to dispatch `"KNOWLEDGE_BASE_SERVICE"` on startup pipeline resumption.
4. Synchronize all live documentation (`README.md`, `documentation/expert_objects_alignment.md`, `.agents/*.md`, all 21 affected `.agents/use_cases/*.md` files, and `.specify/memory/constitution.md` bumped to `1.0.1`) while preserving all PubMed/PubTator domain identifiers, MongoDB collection names, and RabbitMQ queues.

## Technical Context

**Language/Version**: Java 21 (Quarkus 3.31.4)  
**Primary Dependencies**: Quarkus REST (Jackson), Quarkus Arc (CDI), Quarkus MongoDB with Panache, SmallRye Reactive Messaging (RabbitMQ), MicroProfile REST Client, Hibernate Validator, Lombok, `quarkus-exceptions-handler`, ArchUnit JUnit 5, Mockito, AssertJ  
**Storage**: MongoDB (`DB_NAME` default updated to `knowledge-base-service`; all 9 collection names unchanged)  
**Testing**: JUnit 5 (`./mvnw test` with Java 21), `ArchitectureLayerTest` (13 ArchUnit rules), `DocumentationGovernanceTest` (1 governance gate)  
**Target Platform**: Linux Docker container (`eclipse-temurin:21-jre-jammy`, port 8080, Jenkins CI/CD)  
**Project Type**: Single Quarkus microservice (Hexagonal Architecture)  
**Performance Goals**: Zero runtime overhead or behavioral change compared to current baseline  
**Constraints**: Must keep all 23 HTTP sub-paths, payload schemas, MongoDB collections, RabbitMQ exchanges/queues, and `PipelineSteps` enum values unchanged; must pass all 13 ArchUnit rules + `DocumentationGovernanceTest` + Apache 2.0 license header checks  
**Scale/Scope**: 38 active files in this repository (1 Maven POM, 1 properties file, 1 Jenkinsfile, 4 Dockerfile templates, 2 Java main files, 1 Java test file + optional controller path test, 28 documentation/governance files)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Pre-Design Check | Post-Design Check | Notes |
|---|---|---|---|
| **I. Hexagonal Layer Isolation (NON-NEGOTIABLE)** | PASS | PASS | Zero changes to `domain.*` or `application.*` dependencies; `KnowledgeBaseController` remains strictly in `infrastructure.adapters.in.restcontrollers`. |
| **II. Use Cases & Application Services Encapsulation** | PASS | PASS | No Use Case or Application Service contracts altered; controller continues injecting only `domain.ports.in.*` interfaces. |
| **III. Zero Business Logic in Inbound & Outbound Adapters** | PASS | PASS | `KnowledgeBaseController` keeps identical thin delivery logic; `AppLifecycleBean` keeps `try (Response response = ...)` cleanup. |
| **IV. Java 21 Clean Code & Method Discipline** | PASS | PASS | Zero new parameters, lambdas, or unsanitized logs introduced; Apache 2.0 headers preserved on renamed class. |
| **V. Stateless Pure Mappers, Naming Conventions & Use Case Documentation** | PASS | PASS | `KnowledgeBaseController` satisfies `*Controller` ArchUnit convention; all `.agents/use_cases/*.md`, `.agents/use_cases/README.md`, `.agents/architecture.md`, and `.specify/memory/constitution.md` (`1.0.0` → `1.0.1`) updated synchronously. |

**Gate Evaluation**: **PASSED** (zero violations, zero justifications required).

## Project Structure

### Documentation (this feature)

```text
specs/010-rename-knowledge-base-service/
├── plan.md                                  # This file (/speckit-plan output)
├── research.md                              # Phase 0 decisions & rationale
├── data-model.md                            # Service identity profile & preserved invariants
├── quickstart.md                            # End-to-end verification & cutover guide
├── contracts/
│   └── rest-and-startup-contracts.md        # Complete 23-endpoint REST & startup resumption contract
├── checklists/
│   └── requirements.md                      # Spec quality validation checklist
└── tasks.md                                 # Phase 2 output (/speckit-tasks - NOT created here)
```

### Source Code & Governance Files Impacted (repository root)

```text
pom.xml                                                                  # artifactId → knowledge-base-service
README.md                                                                # title & native executable name
jenkins/Jenkinsfile                                                      # KNOWLEDGE_BASE_SERVICE_DATABASE & _PORT
documentation/expert_objects_alignment.md                                # service name reference
.specify/memory/constitution.md                                          # v1.0.0 → v1.0.1 service name, path & ID
.agents/
├── architecture.md                                                      # service name, KnowledgeBaseController, /knowledge-base/*
├── architecture-rules.md                                                # service name, KnowledgeBaseController, /knowledge-base
├── java-rules.md                                                        # service name
└── use_cases/
    ├── README.md                                                        # service name & /knowledge-base/* routes
    └── *.md (21 Use Case docs)                                          # KnowledgeBaseController & /knowledge-base/* routes
src/main/
├── docker/
│   ├── Dockerfile.jvm                                                   # image tag comments
│   ├── Dockerfile.legacy-jar                                            # image tag comments
│   ├── Dockerfile.native                                                # image tag comments
│   └── Dockerfile.native-micro                                          # image tag comments
├── resources/
│   └── application.properties                                           # DB_NAME default & ncbi.esearch.tool
└── java/com/biopatternsg/infrastructure/
    ├── adapters/in/restcontrollers/
    │   └── KnowledgeBaseController.java                                 # renamed from PubmedController; @Path("/knowledge-base")
    └── boot_functions/
        └── AppLifecycleBean.java                                        # "KNOWLEDGE_BASE_SERVICE" resume identifier & logs
src/test/java/com/biopatternsg/infrastructure/
├── adapters/in/restcontrollers/
│   └── KnowledgeBaseControllerTest.java                                 # verify @Path("/knowledge-base") annotation
└── boot_functions/
    └── AppLifecycleBeanTest.java                                        # assert "KNOWLEDGE_BASE_SERVICE"
```

**Structure Decision**: Single Quarkus microservice following existing Hexagonal Architecture layout (`com.biopatternsg.{domain,application,infrastructure}`). No new packages or layers are introduced; only the REST controller file is renamed (`PubmedController.java` → `KnowledgeBaseController.java`) alongside configuration, deployment, test, and documentation updates.

## Complexity Tracking

No Constitution Check violations exist; table omitted.
