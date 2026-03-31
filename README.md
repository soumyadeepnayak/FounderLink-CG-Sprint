# FounderLink — Startup Ecosystem Microservices Platform

> A production-grade, cloud-native Java microservices platform connecting **Founders**, **Investors**, and **Co-founders** in a structured startup ecosystem.

[![Java](https://img.shields.io/badge/Java-17-orange?logo=java)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.1-green?logo=spring)](https://spring.io/projects/spring-cloud)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services & Ports](#services--ports)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [API Overview](#api-overview)
- [Role-Based Access Control](#role-based-access-control)
- [Event-Driven Architecture](#event-driven-architecture)
- [Observability](#observability)
- [Running Tests](#running-tests)
- [Code Quality (SonarQube)](#code-quality-sonarqube)
- [Project Structure](#project-structure)

---

## Overview

**FounderLink** is a fully containerised microservices backend built as a case study for an enterprise-grade Spring Cloud application. It models a real-world startup ecosystem where:

- **Founders** can list startups, update funding stages, and manage teams.
- **Investors** can submit, track, and discuss investment offers.
- **Co-founders** can be invited to and join startups in technical roles.
- **Admins** have cross-cutting governance — deleting data, completing investments, and viewing all notifications.

Every interaction flows through a **JWT-secured API Gateway**, is discoverable via **Eureka**, configured via a **Spring Cloud Config Server**, traced end-to-end with **Zipkin**, and logged centrally with **Loki + Grafana**.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT (Swagger UI / Postman)            │
└───────────────────────────────┬─────────────────────────────────┘
                                │
                    ┌───────────▼──────────┐
                    │  API Gateway :6003   │  ← JWT validation
                    │  (Spring Cloud GW)   │  ← Route → lb://service
                    └───────────┬──────────┘
                                │
            ┌───────────────────▼────────────────────┐
            │         Eureka Server :6002             │
            │         (Service Discovery)             │
            └────────────┬──────────────┬────────────┘
                         │              │
            ┌────────────▼─┐        ┌───▼──────────────┐
            │ Config Server│        │  8 Microservices  │
            │   :6001      │        │  :6004 – :6010    │
            └──────────────┘        └─────────┬─────────┘
                                              │
                     ┌────────────────────────┼────────────────────────┐
                     │                        │                        │
              ┌──────▼──────┐       ┌─────────▼──────┐       ┌────────▼────────┐
              │  MySQL :3306 │       │ RabbitMQ :5672 │       │  Zipkin :9411   │
              └─────────────┘       └────────────────┘       └─────────────────┘
                                              │
                                   ┌──────────▼──────────┐
                                   │  Loki + Grafana      │
                                   │  :3100  /  :3000     │
                                   └─────────────────────┘
```

---

## Services & Ports

| Container | Service | Port | URL |
|-----------|---------|------|-----|
| `founderlink-config-server` | Config Server | **6001** | http://localhost:6001/actuator/health |
| `founderlink-eureka-server` | Service Registry | **6002** | http://localhost:6002 |
| `founderlink-api-gateway` | API Gateway | **6003** | http://localhost:6003 |
| `founderlink-auth-service` | Authentication | **6004** | http://localhost:6004/swagger-ui.html |
| `founderlink-user-service` | User Profiles | **6005** | http://localhost:6005/swagger-ui.html |
| `founderlink-startup-service` | Startups | **6006** | http://localhost:6006/swagger-ui.html |
| `founderlink-investment-service` | Investments | **6007** | http://localhost:6007/swagger-ui.html |
| `founderlink-team-service` | Teams | **6008** | http://localhost:6008/swagger-ui.html |
| `founderlink-messaging-service` | Messaging | **6009** | http://localhost:6009/swagger-ui.html |
| `founderlink-notification-service` | Notifications | **6010** | http://localhost:6010/swagger-ui.html |
| `founderlink-rabbitmq` | Message Broker | **15672** | http://localhost:15672 (guest/guest) |
| `founderlink-zipkin` | Distributed Tracing | **9411** | http://localhost:9411 |
| `founderlink-grafana` | Log Dashboards | **3000** | http://localhost:3000 (admin/admin) |
| `founderlink-sonarqube` | Code Quality | **9000** | http://localhost:9000 (admin/admin) |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Cloud | Spring Cloud 2023.0.1 (Config, Eureka, Gateway, OpenFeign) |
| Security | Spring Security + JWT (jjwt 0.11.5) + BCrypt |
| Persistence | Spring Data JPA + MySQL 8.0 |
| Messaging | RabbitMQ 3.13 (AMQP) |
| Caching | Spring Cache + Caffeine |
| Tracing | Micrometer + Zipkin (Brave bridge) |
| Logging | Logback + Loki4j → Grafana Loki |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Testing | JUnit 5, Mockito, Spring Security Test |
| Code Quality | SonarQube 10.4 + JaCoCo |
| Containers | Docker + Docker Compose |

---

## Prerequisites

- **Java 17+**
- **Maven 3.9+** (or use included `mvnw`)
- **Docker Desktop** (with Docker Compose)
- **Git**

---

## Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/Sumit-1018/FounderLink-CgCaseStudy.git
cd FounderLink-CgCaseStudy
```

### 2. Build All JARs

Run from the project root:

```cmd
for /d %d in (founderlink-*) do (cd %d && mvnw.cmd clean package -DskipTests && cd ..)
```

> Each service's JAR lands in `<service>/target/*.jar`.

### 3. Start All Containers

```bash
docker-compose up --build -d
```

```bash
docker ps                                    # verify all 16 containers are Up
docker logs -f founderlink-auth-service      # tail a specific service
docker-compose down                          # stop everything
docker-compose down -v                       # full reset (removes volumes)
```

### 4. Verify the Stack

| Check | URL |
|-------|-----|
| All 7 services registered | http://localhost:6002 (Eureka) |
| 3 queues visible | http://localhost:15672 (RabbitMQ) |
| Traces after API calls | http://localhost:9411 (Zipkin) |
| Log streams | http://localhost:3000 (Grafana → Loki) |

---

## API Overview

Full interactive documentation is available via **Swagger UI** on each service's port. Below is a summary:

### Auth (`/api/auth`)

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/register` | Public | Register a new user |
| POST | `/login` | Public | Login → get JWT + refresh token |
| POST | `/refresh` | Public | Exchange refresh token for new JWT |

### Users (`/api/users`)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/` | Any | Create user profile |
| GET | `/` | Any | List all profiles |
| GET | `/email/{email}` | Any | Get profile by email |
| DELETE | `/{id}` | ADMIN | Delete a profile |

### Startups (`/api/startups`)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/` | FOUNDER | Create startup |
| GET | `/` | Any | List all startups |
| GET | `/name/{name}` | Any | Get by name |
| GET | `/stage/{stage}` | Any | Filter by stage (`IDEA`/`MVP`/`EARLY_TRACTION`/`SCALING`) |
| PUT | `/{id}` | FOUNDER | Update startup |
| DELETE | `/{id}` | FOUNDER | Delete startup |

### Investments (`/api/investments`)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/` | INVESTOR | Submit investment offer |
| GET | `/status/{status}` | Any | Filter by status |
| PUT | `/{id}/approve` | FOUNDER | Approve offer |
| PUT | `/{id}/reject` | FOUNDER | Reject offer |
| PUT | `/{id}/complete` | ADMIN | Mark as completed |
| DELETE | `/{id}` | ADMIN | Delete investment |

### Teams (`/api/teams`)

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/invite` | FOUNDER | Invite a co-founder |
| POST | `/join` | COFUNDER | Accept an invitation |
| GET | `/startup/{name}` | Any | List team members |
| DELETE | `/{id}` | FOUNDER / ADMIN | Remove member |

### Messages (`/api/messages`)
- Send, retrieve by sender/receiver, full conversation view, admin delete.

### Notifications (`/api/notifications`)
- Auto-created by RabbitMQ events. Mark as read, view unread, admin bulk view.

---

## Role-Based Access Control

All endpoints are enforced via `@PreAuthorize` at the method level in each microservice.

| Action | FOUNDER | INVESTOR | COFUNDER | ADMIN |
|--------|:-------:|:--------:|:--------:|:-----:|
| Register / Login | ✅ | ✅ | ✅ | ✅ |
| Create Startup | ✅ | ❌ | ❌ | ❌ |
| Update / Delete Startup | ✅ | ❌ | ❌ | ❌ |
| Submit Investment Offer | ❌ | ✅ | ❌ | ❌ |
| Approve / Reject Investment | ✅ | ❌ | ❌ | ❌ |
| Complete / Delete Investment | ❌ | ❌ | ❌ | ✅ |
| Invite Team Member | ✅ | ❌ | ❌ | ❌ |
| Join as Co-Founder | ❌ | ❌ | ✅ | ❌ |
| Remove Team Member | ✅ | ❌ | ❌ | ✅ |
| Send Message | ✅ | ✅ | ✅ | ❌ |
| Delete Message | ❌ | ❌ | ❌ | ✅ |
| View All Notifications | ❌ | ❌ | ❌ | ✅ |
| View Own Notifications | ✅ | ✅ | ✅ | ✅ |

---

## Event-Driven Architecture

Three domain events are published to RabbitMQ and consumed by the **Notification Service**:

```
[Startup Service]    ──► startup.created.queue    ──► [Notification: "Startup Created"]
[Investment Service] ──► investment.created.queue ──► [Notification: "New Investment Offer"]
[Team Service]       ──► team.member.added.queue  ──► [Notification: "Team Invitation Accepted"]
```

The **Investment Service** also makes a **synchronous Feign call** to the Startup Service to validate founder email before creating an investment offer — this cross-service call is traced end-to-end in Zipkin (2-span trace).

---

## Observability

### Zipkin — Distributed Tracing
- Visit http://localhost:9411
- After hitting `POST /api/investments`, run a query → see a **2-span trace**: `investment-service` → `startup-service`

### Grafana + Loki — Centralized Logs
- Visit http://localhost:3000 (admin / admin)
- Explore → Loki → filter `{app="founderlink-startup-service"}` → Run Query

### Spring Boot Actuator
- Health, metrics, and info endpoints exposed on every service at `/actuator` sub-paths.

---

## Running Tests

```bash
# Run all tests for a single service
cd founderlink-auth-service
./mvnw test

# Run tests for all services
for /d %d in (founderlink-*) do (cd %d && mvnw.cmd test && cd ..)
```

Each service has three test categories:
- **`*ApplicationTests`** — Spring context load verification
- **`*ServiceTest`** — Mockito unit tests for business logic
- **`*ControllerSecurityTest`** — Spring Security MockMvc tests for RBAC enforcement

---

## Code Quality (SonarQube)

```bash
# 1. Start SonarQube (already running via docker-compose)
# 2. Build with coverage
cd founderlink-auth-service && mvnw.cmd verify

# 3. Run analysis (from project root)
run-sonar.bat
```

- Visit http://localhost:9000 (admin / admin)
- Each service has a dedicated SonarQube project with:
  - JaCoCo coverage report
  - Exclusions for boilerplate (DTOs, entities, configs)
  - Suppressed rules appropriate for stateless REST APIs

---

## Project Structure

```
FounderLink-CgCaseStudy/
├── founderlink-config-server/          # Spring Cloud Config Server
├── founderlink-eureka-server/          # Netflix Eureka Service Registry
├── founderlink-api-gateway/            # Spring Cloud Gateway + JWT filter
├── founderlink-auth-service/           # JWT auth, BCrypt, refresh tokens
├── founderlink-user-service/           # User profile CRUD
├── founderlink-startup-service/        # Startup CRUD + RabbitMQ publisher
├── founderlink-investment-service/     # Investments + Feign + RabbitMQ publisher
├── founderlink-team-service/           # Invite/join flow + RabbitMQ publisher
├── founderlink-messaging-service/      # Direct messaging between users
├── founderlink-notification-service/   # RabbitMQ consumer → notifications
├── grafana/                            # Grafana provisioning (Loki datasource)
├── loki/                               # Loki configuration
├── docker-compose.yml                  # Full stack orchestration (16 containers)
├── run-sonar.bat                       # SonarQube analysis script
└── founderlink_runbook.md              # Step-by-step operational guide
```

Each microservice follows this internal structure:
```
founderlink-<service>/
├── src/main/java/com/founderlink/<service>/
│   ├── config/          # Security, Cache, RabbitMQ, OpenAPI configs
│   ├── controller/      # REST controllers with @PreAuthorize
│   ├── dto/             # Request/response DTOs with validation
│   ├── entity/          # JPA entities
│   ├── event/           # AMQP event POJOs
│   ├── filter/          # HeaderAuthFilter (JWT-aware)
│   ├── repository/      # Spring Data JPA repositories
│   └── service/         # Business logic with caching
└── src/test/            # Unit + security tests
```

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

*Built as a case study demonstrating enterprise Spring Cloud microservices patterns.*
