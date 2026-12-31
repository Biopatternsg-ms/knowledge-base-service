# Quickstart Validation Guide: Remove Unused `GET /knowledge-base/synonyms/{pipelineId}` Alias Endpoint

**Feature**: `011-remove-unused-synonyms-endpoint`  
**Date**: 2026-12-31  
**Contracts**: [`contracts/rest-endpoint-removal.md`](contracts/rest-endpoint-removal.md)  
**Data Model**: [`data-model.md`](data-model.md)

---

## 1. Prerequisites

- JDK 21 installed (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`)

## 2. Zero-Stale-Reference Verification

Confirm zero active references to `synonyms/{pipelineId}` (excluding `by-name`) remain across source, tests, and live documentation:

```bash
grep -rn "synonyms/{pipelineId}" src/ .agents/ README.md documentation/ .specify/memory/ | grep -v "by-name"
```

**Expected Outcome**:
- Only the explicit negative test assertion in `KnowledgeBaseControllerTest.java` (confirming `"/synonyms/{pipelineId}"` is absent) matches; zero matches in `src/main/`, `.agents/`, `README.md`, `documentation/`, or `.specify/memory/`.

## 3. Build, Governance & Unit Test Verification

```bash
# 1. Clean compile
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o clean compile

# 2. Run architecture, governance, and controller contract tests
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test -Dtest=ArchitectureLayerTest,DocumentationGovernanceTest,KnowledgeBaseControllerTest

# 3. Run full test suite
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw -o test
```

**Expected Outcome**:
- `BUILD SUCCESS` with `0` failures and `0` errors.
- `KnowledgeBaseControllerTest` confirms `/synonyms/{pipelineId}` is absent, all 22 active endpoints (including `/kb-objects/{pipelineId}`, `/kb-objects/{pipelineId}/by-name/{name}`, and `/synonyms/{pipelineId}/by-name/{name}`) are present.
- `ArchitectureLayerTest` (13/13) and `DocumentationGovernanceTest` (1/1) pass.
