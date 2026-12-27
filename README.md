# NexusMDM — Enterprise Master Data Management & Integration Hub

![NexusMDM CI](https://github.com/ToanTri/nexus-mdm-hub/actions/workflows/ci.yml/badge.svg?branch=main)

> A production-style Enterprise Data Management & Integration platform built with **Java 17**, **Spring Boot**, **Apache Kafka (DLQ)**, **Liquibase**, **PostgreSQL**, and **Docker**.

## Architecture Overview

```mermaid
flowchart LR
    subgraph Sources["Inbound Data Sources"]
        XML["Legacy ERP (XML)"]
        API["REST API (JSON)"]
        CSV["Manual Upload (CSV)"]
    end

    subgraph Hub["NexusMDM Hub (Spring Boot)"]
        ING["Ingestion Layer"]
        MAP["Mapping & Transformation"]
        DQ["Validation & Data Quality Engine"]
        MDM["Golden Record & Crosswalk Service"]
    end

    subgraph Infra["Infrastructure"]
        KAFKA["Apache Kafka\n(mdm.asset.inbound)"]
        DLQ["Kafka DLQ\n(mdm.asset.dlq)"]
        PG[("PostgreSQL 16\n(Liquibase Managed)")]
        UI["Kafka UI (:8090)"]
    end

    XML --> ING
    API --> ING
    CSV --> ING
    ING --> KAFKA
    KAFKA --> MAP
    MAP --> DQ
    DQ -- "Valid" --> MDM
    DQ -- "Invalid" --> DLQ
    MDM --> PG
    KAFKA --- UI
    DLQ --- UI
```

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Backend** | Java 17, Spring Boot, Spring Web, Spring Data JPA, Validation, Actuator, Lombok |
| **Messaging & Sync** | Apache Kafka (KRaft mode), Dead Letter Queue (DLQ), Idempotency |
| **Database & Migration** | PostgreSQL 16, Liquibase |
| **Infrastructure** | Docker, Docker Compose, Kafka UI |
| **Frontend** | *(Planned)* React Dashboard for MDM & DLQ Monitoring |
| **Engineering Workflow** | Monorepo, GitFlow (`main` / `develop` / feature branches), Pull Requests, CI/CD *(Planned)* |

## Repository Structure

```text
nexus-mdm-hub/
├── backend/          # Spring Boot Java application (Maven)
├── frontend/         # Admin & Data Quality Dashboard (Planned)
├── infrastructure/   # Docker Compose, Kubernetes manifests
└── docs/             # Architecture docs, RCA reports, AI workflow notes
```

## Local Setup

### Prerequisites
- Java 17 (JDK)
- Docker Desktop
- Git

### Start Local Infrastructure
```powershell
docker compose -f infrastructure/docker-compose.yml up -d
```

| Service | Container Name | Port | Notes |
| --- | --- | --- | --- |
| PostgreSQL 16 | `nexus-postgres` | `5433` | DB: `nexus_mdm` |
| Apache Kafka 3.8 | `nexus-kafka` | `9092` | KRaft mode (no ZooKeeper) |
| Kafka UI | `nexus-kafka-ui` | `8090` | [http://localhost:8090](http://localhost:8090) |

## Git Workflow
- `main` — stable production-ready branch
- `develop` — integration branch
- `chore/*`, `feat/*`, `fix/*`, `docs/*` — feature/task branches merged into `develop` via Pull Requests

## Project Progress
- [x] Initialize Monorepo structure & Spring Boot scaffold (`main`, `develop`)
- [x] Set up local infrastructure with Docker Compose (PostgreSQL 16, Kafka KRaft, Kafka UI)
- [x] Design MDM Data Model (Golden Record + Crosswalk) & Liquibase migrations
- [x] Build XML/JSON Data Mapping, Validation & Quality Scoring Engine
- [x] Implement Kafka Consumer with Idempotency & Dead Letter Queue (DLQ)
- [ ] Add Security, Correlation ID logging & Troubleshooting/RCA docs
- [ ] Build Frontend Dashboard & CI/CD pipeline

### Completed — Data Quality Engine & REST Ingestion API (Step 5)
- Added DTOs (`AssetIngestRequest`, `AssetIngestResponse`) with Jakarta Bean Validation.
- Implemented `DataQualityService` to score inbound records (`0–100`) and flag missing/weak fields.
- Implemented `MdmIngestionService` with **SHA-256 payload hashing** for idempotent ingestion, Golden Record upsert, Crosswalk (`asset_source_xref`) maintenance, and audit logging (`data_quality_audit`).
- Exposed `POST /api/v1/assets/ingest` and `GET /api/v1/assets` via `AssetIngestionController`.

### Completed — Apache Kafka Integration & DLQ (Step 6)
- Added `KafkaConfig` to auto-provision `mdm.asset.inbound` and `mdm.asset.dlq` topics.
- Implemented `AssetKafkaProducer` using Jackson 3 (`JsonMapper`) for asynchronous event publishing (`POST /api/v1/assets/ingest/async`).
- Implemented `AssetKafkaConsumer` to validate and process inbound events via `MdmIngestionService`; invalid/malformed payloads are persisted to `data_quality_audit` (`FAILED_DLQ`) and routed to `mdm.asset.dlq`.
- Exposed `GET /api/v1/assets/dlq-audits` for inspecting failed DLQ records.

### Completed — Production Hardening & Unit Tests (Step 7A)
- Added `CorrelationIdFilter` (`OncePerRequestFilter`) to propagate or generate `X-Correlation-Id` across HTTP headers and SLF4J MDC logs.
- Added `ApiErrorResponse` and `GlobalExceptionHandler` (`@RestControllerAdvice`) for standardized JSON error responses (validation, malformed JSON, invalid arguments, and unexpected errors).
- Added JUnit 5 + Mockito unit tests (`DataQualityServiceTest`, `MdmIngestionServiceTest`) covering quality scoring rules, Golden Asset creation, audit logging, and SHA-256 idempotency.

### Completed — CI/CD Pipeline with GitHub Actions (Step 7B)
- Added `.github/workflows/ci.yml` triggered on pushes and pull requests to `main` and `develop`.
- Configured JDK 17 (Temurin) with Maven caching and automated unit test execution (`DataQualityServiceTest`, `MdmIngestionServiceTest`).