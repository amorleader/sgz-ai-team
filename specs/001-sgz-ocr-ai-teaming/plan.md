# Implementation Plan: 三国志战略版截图识别与AI配队Web系统

**Branch**: `001-sgz-ocr-ai-teaming` | **Date**: 2026-04-01 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-sgz-ocr-ai-teaming/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

构建一个前后端分离的完整Web系统，支持玩家上传《三国志战略版》武将/战法截图，经过图像预处理与OCR提取形成个人武将库与战法库，并基于用户当前数据、赛季剧本和使用场景（开荒/打架）生成可流式展示的AI配队建议；同时提供历史记录、权限控制、日志、限流、容器化部署与测试体系。

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: Java 17 (backend), TypeScript 5.x (frontend)  
**Primary Dependencies**: Spring Boot 3.x, Spring Security, Spring Validation, Spring Data JPA, Redis, LLM OCR Chat Completions API, OpenAI API (gpt-4o-mini), Vue 3, Vite, Element Plus, Pinia, Vue Router, Axios  
**Storage**: PostgreSQL 16 (business data), Redis 7 (rate limit/session/cache), object storage or local volume for screenshot assets  
**Testing**: JUnit 5 + Mockito + Spring Boot Test + Testcontainers (backend), Vitest + Vue Test Utils + Playwright (frontend/e2e), OpenAPI contract linting  
**Target Platform**: Linux x86_64 servers, Docker runtime, Nginx reverse proxy  
**Project Type**: Web application (frontend + backend services)  
**Performance Goals**: synchronous APIs p95 < 2s; recommendation stream first chunk <= 3s (p95); OCR task completion <= 10s for 95% requests  
**Constraints**: RESTful interfaces only; strict parameter validation + rate limiting on public APIs; full Dockerized deployment; responsive UI for PC/mobile  
**Scale/Scope**: v1 target 5k DAU, 200 concurrent active sessions, 20k screenshots/day, 100k recommendation history records

## Technology Selection & Third-Party Dependencies

### Backend
- Java 17 + Spring Boot 3.x
- Spring Web MVC: REST API implementation
- Spring Security + JWT: authentication and authorization
- Spring Validation: request DTO validation
- Spring Data JPA + Hibernate: relational persistence
- Flyway: schema migration
- PostgreSQL Driver: database connectivity
- Redisson or Spring Data Redis: distributed rate-limiting/caching support
- Resilience4j: timeout/retry/circuit breaker for OCR and AI upstreams
- Lombok + MapStruct: boilerplate reduction and DTO mapping
- Logback + JSON encoder: structured logging

### Frontend
- Vue 3 + TypeScript + Vite
- Element Plus: UI component system
- Vue Router + Pinia: routing/state management
- Axios: API client with token and retry interceptors
- SSE native/EventSource wrapper: streaming recommendation rendering
- ECharts (optional): power/counter visual summaries

### External Services
- LLM OCR Chat Completions API: screenshot text extraction
- OpenAI GPT-4o mini: recommendation generation

### Infrastructure
- Docker + Docker Compose
- Nginx: static hosting + reverse proxy
- PostgreSQL + Redis containers

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Stack compliance MUST be explicit: backend Spring Boot 3.x + Java 17,
  frontend Vue 3 + TypeScript + Element Plus, storage PostgreSQL.
- Architecture compliance MUST be explicit: frontend-backend separation,
  RESTful APIs, and Dockerized deployment path.
- Scope compliance MUST include all core capabilities: screenshot upload, OCR,
  hero/tactic roster extraction and management, AI team recommendation, and
  recommendation history management.
- Performance compliance MUST define how p95 < 2s is measured and validated.
- AI delivery compliance MUST define streaming response protocol and failure
  handling.
- Security compliance MUST define rate limiting and parameter validation at
  API boundaries.

Pre-Design Gate Result: PASS
- Stack compliance: PASS (Spring Boot 3.x/Java17, Vue3+TS+Element Plus, PostgreSQL)
- Architecture compliance: PASS (frontend/backend split, RESTful, Docker deployment)
- Scope compliance: PASS (upload, OCR, rosters, AI recommendation, history)
- Performance compliance: PASS (p95 < 2s and streaming SLA defined in Technical Context)
- AI delivery compliance: PASS (SSE streaming contract defined)
- Security compliance: PASS (JWT + validation + Redis rate limiting)

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)
<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```text
backend/
├── src/
│   ├── models/
│   ├── services/
│   ├── api/
│   │   ├── auth/
│   │   ├── upload/
│   │   ├── recognition/
│   │   ├── roster/
│   │   ├── recommendation/
│   │   ├── history/
│   │   └── admin/
│   ├── security/
│   ├── integration/
│   │   ├── ocr/
│   │   └── openai/
│   └── config/
├── resources/
│   ├── db/migration/
│   └── application*.yml
└── tests/
  ├── unit/
  ├── integration/
  └── contract/

frontend/
├── src/
│   ├── api/
│   ├── components/
│   ├── layouts/
│   ├── pages/
│   │   ├── auth/
│   │   ├── upload/
│   │   ├── recognition/
│   │   ├── recommendation/
│   │   └── history/
│   ├── stores/
│   ├── router/
│   ├── styles/
│   └── utils/
└── tests/

deploy/
├── docker/
│   ├── backend.Dockerfile
│   ├── frontend.Dockerfile
│   └── nginx.conf
├── docker-compose.yml
└── scripts/
  ├── start.ps1
  ├── start.sh
  └── smoke-test.sh

docs/
├── api/
│   └── openapi.yaml
├── deployment/
└── integration-guides/
```

**Structure Decision**: 采用 Web application 双项目结构（`backend/` + `frontend/`）并补充 `deploy/` 与 `docs/` 目录承载部署和接口文档，满足前后端分层、可容器化交付与文档化要求。

## API Design Summary

Core RESTful endpoints are defined in `contracts/openapi.yaml`:
- Auth: register/login
- Upload: hero/tactic screenshot batch upload
- Recognition: OCR task creation + status query
- Roster: hero/tactic CRUD and search
- Script: season/script list for dropdown selector
- Recommendation: create request + SSE stream endpoint
- History: recommendation history search/filter
- Admin: script dictionary maintenance

Response conventions:
- Standard JSON envelope for non-stream APIs: `code`, `message`, `data`, `requestId`.
- SSE for streaming recommendation endpoint with events: `meta`, `chunk`, `done`, `error`.
- Validation and rate-limit errors use stable error codes for frontend handling.

## Deployment Plan (Docker + Nginx + Server)

### Container topology
- `frontend` (Nginx static + reverse proxy)
- `backend` (Spring Boot app)
- `postgres` (primary DB)
- `redis` (rate limiting/cache)

### Nginx responsibilities
- TLS termination and HTTP to HTTPS redirect
- Serve built frontend static assets
- Proxy `/api/*` and `/api/*/stream` to backend
- Set SSE-compatible headers (`Cache-Control: no-cache`, `X-Accel-Buffering: no`)

### Server baseline
- 4 vCPU / 8 GB RAM minimum for production pilot
- SSD storage with daily backup
- Linux firewall whitelist + fail2ban
- Time sync (NTP) and log rotation

### Ops controls
- Health checks: `/actuator/health` and frontend status endpoint
- Metrics: API latency p95, OCR fail ratio, stream error ratio, rate-limit hit ratio
- Alerting thresholds for SLA breaches and upstream dependency errors

## Post-Design Constitution Re-Check

Post-Design Gate Result: PASS
- Principle I (Stack/Architecture): PASS
- Principle II (Coding standards & quality): PASS (lint/test gates defined)
- Principle III (Domain data integrity): PASS (rosters, OCR tasks, history modeled)
- Principle IV (Performance/streaming): PASS (SLA + SSE transport + monitoring)
- Principle V (Security): PASS (validation + rate limiting + auth boundaries)

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
