# NexusMDM — Enterprise Master Data Management & Integration Hub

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
- [ ] Build XML/JSON Data Mapping, Validation & Quality Scoring Engine
- [ ] Implement Kafka Consumer with Idempotency & Dead Letter Queue (DLQ)
- [ ] Add Security, Correlation ID logging & Troubleshooting/RCA docs
- [ ] Build Frontend Dashboard & CI/CD pipeline