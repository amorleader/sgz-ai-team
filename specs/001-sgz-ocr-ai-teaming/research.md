# Phase 0 Research: 三国志战略版截图识别与AI配队Web系统

## Decision 1: Overall architecture and stack baseline
- Decision: Adopt separated frontend-backend architecture with Vue 3 + TypeScript + Element Plus frontend, Spring Boot 3.x + Java 17 backend, PostgreSQL storage, and Dockerized deployment.
- Rationale: Aligns with constitution baseline and supports independent scaling, clearer ownership, and CI/CD-friendly packaging.
- Alternatives considered:
  - Monolith SSR app: rejected due to weaker frontend iteration speed and separation concerns.
  - Node.js backend: rejected because it violates explicit stack constraint.

## Decision 2: OCR integration and recognition pipeline
- Decision: Build a two-step OCR pipeline: image pre-processing (crop, enhancement, binarization) then Baidu OCR call; persist both raw OCR and normalized domain records.
- Rationale: Game screenshots vary by device and quality. Pre-processing improves extraction stability and provides traceability for failed recognition.
- Alternatives considered:
  - Direct OCR without pre-processing: rejected due to lower robustness on noisy screenshots.
  - Self-hosted OCR model: rejected for v1 due to training/ops complexity and uncertain quality.

## Decision 3: Hero/tactic extraction normalization strategy
- Decision: Parse OCR output into typed records with confidence score, duplicate detection, and manual correction workflow for low-confidence entries.
- Rationale: OCR noise is unavoidable; normalization and correction workflow ensure data integrity for downstream AI recommendation.
- Alternatives considered:
  - Save OCR text only: rejected because AI recommendation requires structured, queryable fields.
  - Hard reject any low-confidence row: rejected because it hurts usability and batch upload throughput.

## Decision 4: AI recommendation with streaming delivery
- Decision: Use GPT-4o mini for recommendation generation, with SSE streaming endpoint for incremental response and final persisted result snapshot.
- Rationale: Streaming improves perceived latency and matches constitution requirement; persisted snapshot supports history and audits.
- Alternatives considered:
  - Non-streaming JSON-only response: rejected because it degrades UX for longer generation.
  - WebSocket-only transport: rejected for v1 due to extra infra complexity; SSE is sufficient and simpler.

## Decision 5: Season/script-aware recommendation context
- Decision: Introduce season-script catalog managed by admin and selectable by users on recommendation page; recommendation prompt and rule context are keyed by selected script.
- Rationale: Game balance changes by season/script, and recommendation quality depends on context-specific strength and synergy assumptions.
- Alternatives considered:
  - Single global ruleset: rejected due to stale/inaccurate recommendations across scripts.
  - Hardcode scripts in frontend: rejected due to maintainability and admin update needs.

## Decision 6: Counter-analysis and scenario-specific recommendations
- Decision: Recommendation request includes scenario type (`opening`/`pvp`) and enemy profile hints; response includes lineup, power rationale, counter analysis, and tactic explanations.
- Rationale: User explicitly needs opening vs combat context and counter guidance; structured response enables explainability.
- Alternatives considered:
  - Single generic recommendation mode: rejected due to weaker practical usefulness.

## Decision 7: API security and governance baseline
- Decision: Enforce JWT auth (except auth endpoints), Bean Validation for request DTOs, and Redis-backed rate limiting for public APIs.
- Rationale: Satisfies constitution security requirements and prevents abuse of OCR and AI endpoints.
- Alternatives considered:
  - DB-based counters for rate limiting: rejected for higher latency and lock contention.
  - No rate limiting in v1: rejected by constitution gate.

## Decision 8: Testing strategy
- Decision: Multi-layer testing with unit tests (service/domain), API integration tests (controller + DB), and contract tests (OpenAPI verification).
- Rationale: Needed to satisfy non-functional requirement for unit and API tests while controlling regression risk.
- Alternatives considered:
  - Unit tests only: rejected because OCR/AI workflows are integration-heavy.

## Decision 9: Deployment topology
- Decision: Docker Compose topology with frontend (Nginx static + reverse proxy), backend app container, PostgreSQL, Redis, and optional observability sidecar in non-prod.
- Rationale: Meets delivery requirement for direct runnable scripts and containerized deployment.
- Alternatives considered:
  - Manual VM process deployment: rejected due to reproducibility gaps.

## Decision 10: Open questions resolution
- Decision: No unresolved clarifications remain for planning. Assumptions are fixed for v1: web-only responsive client, Baidu OCR + GPT-4o mini available, season scripts maintained by admin panel/API.
- Rationale: Enables immediate progression to design and implementation planning.
- Alternatives considered:
  - Pause for additional clarification: rejected because current requirements are sufficient for complete design artifacts.
