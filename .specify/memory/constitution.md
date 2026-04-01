<!--
Sync Impact Report
Version change: N/A -> 1.0.0
Modified principles:
- N/A -> I. Stack and Architecture Baseline
- N/A -> II. Coding Standards and Quality Gate
- N/A -> III. Domain Data Integrity
- N/A -> IV. Performance and Streaming Response
- N/A -> V. Security by Default
Added sections:
- Non-Functional and Delivery Constraints
- Development Workflow and Release Gate
Removed sections:
- None
Templates requiring updates:
- ✅ .specify/templates/plan-template.md
- ✅ .specify/templates/spec-template.md
- ✅ .specify/templates/tasks-template.md
- ⚠ pending .specify/templates/commands/*.md (directory not present, no command templates to update)
Follow-up TODOs:
- None
-->

# 三国志战略版图像识别+AI配队系统 Constitution

## Core Principles

### I. Stack and Architecture Baseline
The system MUST use Spring Boot 3.x with Java 17 for backend services, Vue 3 +
TypeScript + Element Plus for frontend, and PostgreSQL for persistent storage.
The architecture MUST remain frontend-backend separated and expose RESTful APIs.
All services MUST be deployable through Docker images and reproducible container
runtime configuration. Rationale: a fixed baseline prevents drift and keeps team
delivery, hiring, and operations predictable.

### II. Coding Standards and Quality Gate
Backend code MUST comply with Alibaba Java Development Manual conventions;
frontend code MUST follow Vue 3 best practices (Composition API, clear component
boundaries, and typed contracts). Every merge request MUST pass static checks,
build, and automated tests before merge. Rationale: consistent style and quality
gates reduce defects, improve readability, and reduce onboarding cost.

### III. Domain Data Integrity
The platform MUST support full lifecycle management of screenshot recognition
results: upload game screenshots, run OCR, extract user hero roster and tactic
roster, and allow users to view and manage both rosters. AI team recommendation
and historical recommendation record management MUST be first-class features, not
optional extensions. Rationale: the product value depends on accurate domain
state and repeatable recommendation history.

### IV. Performance and Streaming Response
All synchronous API endpoints MUST achieve response time under 2 seconds for p95
under agreed test load. AI recommendation output MUST support streaming response
to improve perceived latency and usability during long-running inference.
Performance budgets MUST be part of definition of done and regression checked in
pre-release validation. Rationale: gameplay assistance is time-sensitive and poor
latency directly degrades user trust.

### V. Security by Default
Every public API MUST enforce request rate limiting and strict parameter
validation at the boundary layer. Validation failures MUST return clear,
non-sensitive error messages; security-relevant events MUST be logged for audit.
Rationale: the system processes user-uploaded content and AI requests, making
abuse prevention and input hardening mandatory.

## Non-Functional and Delivery Constraints

- API contracts MUST be versioned and documented with request/response examples.
- Docker deployment artifacts MUST include backend service, frontend runtime, and
	required environment variables for PostgreSQL and AI-related integrations.
- OCR and AI recommendation pipelines MUST define timeout, retry, and fallback
	behavior to avoid unbounded resource consumption.
- Database schema changes MUST be applied through migration scripts and be
	backward compatible within the same minor release.

## Development Workflow and Release Gate

- Feature specs MUST map user stories to concrete acceptance scenarios for: (1)
	screenshot upload + OCR, (2) hero/tactic roster management, (3) AI team
	recommendation, and (4) recommendation history management.
- Implementation plans MUST include explicit checks for architecture compliance,
	streaming design, p95 latency target, and security controls.
- Tasks MUST include tests for parameter validation, rate limit behavior,
	OCR-to-roster extraction correctness, and AI streaming output integrity.
- A release candidate MUST fail the gate if any mandatory principle in this
	constitution is unmet.

## Governance

This constitution is the highest project-level engineering authority for this
repository. All specifications, plans, tasks, and reviews MUST demonstrate
compliance.

Amendment process:
- Propose change with impacted principles/sections and migration implications.
- Obtain approval from project maintainers.
- Update dependent templates and guidance files in the same change set.

Versioning policy:
- MAJOR for incompatible governance changes or principle removals/redefinitions.
- MINOR for new principles/sections or materially expanded mandatory guidance.
- PATCH for clarifications, wording improvements, and typo fixes.

Compliance review expectations:
- Every pull request review MUST include a constitution compliance check.
- Any deviation MUST be documented in Complexity Tracking with explicit
	justification and sunset plan.

**Version**: 1.0.0 | **Ratified**: 2026-04-01 | **Last Amended**: 2026-04-01
