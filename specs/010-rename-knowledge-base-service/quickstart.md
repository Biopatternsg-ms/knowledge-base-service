# Quickstart Validation Guide: `knowledge-base-service` Rename

**Feature**: `010-rename-knowledge-base-service`  
**Date**: 2026-12-30  
**Contracts**: [`contracts/rest-and-startup-contracts.md`](contracts/rest-and-startup-contracts.md)  
**Data Model**: [`data-model.md`](data-model.md)

---

## 1. Prerequisites

- JDK 21 installed (e.g., `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`)
- Local Maven cache populated (supports offline verification with `./mvnw -o`)

---

## 2. Build, Architecture & Full Unit Test Verification

Run from the repository root:

```bash
# 1. Clean compile (refreshes target/classes for ArchUnit)
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw clean compile

# 2. Verify Hexagonal Architecture and Use Case Documentation Governance
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw test -Dtest=ArchitectureLayerTest,DocumentationGovernanceTest

# 3. Run the complete unit test suite (including AppLifecycleBeanTest & KnowledgeBaseController checks)
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw test
```

**Expected Outcome**:
- `BUILD SUCCESS` with `0` failures and `0` errors.
- `ArchitectureLayerTest`: all 13 rules pass (including `controllersNamingConventionTest` on `KnowledgeBaseController`).
- `DocumentationGovernanceTest`: passes with 100% Use Case documentation coverage and zero orphans.
- `AppLifecycleBeanTest`: asserts `ResumePipelineRequest.microService()` equals `"KNOWLEDGE_BASE_SERVICE"`.

---

## 3. Zero-Stale-Reference Audit

Verify that zero stale `pubmed-integration`, `PUBMED_INTEGRATION`, `PubmedController`, or `/pubmed` route references remain outside historical archives (`specs/001-*`..`specs/009-*`, `PULL_REQUEST.md`):

```bash
grep -rnE "pubmed-integration|PUBMED_INTEGRATION|PubmedController|/pubmed" \
  pom.xml README.md jenkins/ documentation/ src/ .agents/ .specify/memory/constitution.md
```

**Expected Outcome**:
- Exit code `1` (zero matches across all active files).
- Preserved PubMed/PubTator domain artifacts remain intact (`pubmed_results`, `pubtator_results`, `ncbi-pubmed-queue`, `PipelineSteps.SEARCH_PUBMED_IDS`, `PipelineSteps.SEARCH_PUBTATOR`).

---

## 4. Packaging & Artifact Identity Verification

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw package -DskipTests
```

**Expected Outcome**:
- Quarkus app packages cleanly under `target/quarkus-app/` with artifact metadata `knowledge-base-service-1.0.0-SNAPSHOT`.

---

## 5. Coordinated Deployment Cutover Checklist

Before deploying to the shared Docker environment:
1. Rename/configure the Jenkins job as `knowledge-base-service` (so `CONTAINER_NAME` resolves to `knowledge-base-service` on the Docker network).
2. Configure Jenkins environment variables `KNOWLEDGE_BASE_SERVICE_DATABASE` (set to `pubmed-integration` to retain existing MongoDB data or `knowledge-base-service` after DB migration) and `KNOWLEDGE_BASE_SERVICE_PORT`.
3. Deploy simultaneously with `config-and-control` (`REQ-CC-RENAME-01`), `krakend-gateway` (`REQ-KRAKEND-RENAME-01`), `inferences` (`REQ-INF-RENAME-01`), `search-biological-objects` (`REQ-SBO-RENAME-01`), and `biopatternsg-ui` (`REQ-UI-RENAME-01`).
