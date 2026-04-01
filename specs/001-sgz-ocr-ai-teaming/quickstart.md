# Quickstart: 三国志战略版截图识别与AI配队Web系统

## 1. Prerequisites
- Docker 24+
- Docker Compose v2
- (Optional local dev) Java 17, Node.js 20+, pnpm 9+
- OCR LLM credentials
- OpenAI API key (for GPT-4o mini)

## 2. Environment Variables
Create `.env` at repository root:

```bash
POSTGRES_DB=sgz_match
POSTGRES_USER=sgz
POSTGRES_PASSWORD=sgz_password
POSTGRES_PORT=5432

REDIS_PORT=6379

BACKEND_PORT=8080
FRONTEND_PORT=80

JWT_SECRET=replace_with_strong_secret
JWT_EXPIRE_SECONDS=86400

OCR_LLM_BASE_URL=https://yinli.one/v1/chat/completions
OCR_LLM_API_KEY=your_ocr_llm_key
OCR_LLM_MODEL=gpt-4.1-mini
OCR_LLM_TIMEOUT_MS=30000

OPENAI_API_KEY=your_openai_key
OPENAI_MODEL=gpt-4o-mini

UPLOAD_MAX_SIZE_MB=10
RATE_LIMIT_PER_MINUTE=60
```

## 3. Start with Docker Compose
```bash
docker compose up -d --build
```

Services:
- frontend: http://localhost
- backend: http://localhost:8080
- postgres: localhost:5432
- redis: localhost:6379

## 4. Database Migration
Backend startup runs migration scripts automatically (Flyway/Liquibase in implementation).

## 5. Smoke Test
1. Register user via `POST /api/v1/auth/register`.
2. Login via `POST /api/v1/auth/login`.
3. Upload screenshots via `POST /api/v1/uploads/images`.
4. Start OCR via `POST /api/v1/recognition/tasks`.
5. Query roster via `GET /api/v1/roster/heroes` and `GET /api/v1/roster/tactics`.
6. Create recommendation via `POST /api/v1/recommendations` and stream via `GET /api/v1/recommendations/{id}/stream`.
7. Query history via `GET /api/v1/history/recommendations`.

## 6. Local Development (without Docker)
Backend:
```bash
cd backend
./mvnw spring-boot:run
```

Frontend:
```bash
cd frontend
pnpm install
pnpm dev
```

## 7. Testing
Backend unit + integration tests:
```bash
cd backend
./mvnw test
```

Contract validation (OpenAPI):
```bash
# choose tooling during implementation, e.g. spectral/openapi-cli
```

Frontend tests:
```bash
cd frontend
pnpm test
```

## 8. Production Deployment Notes
- Put Nginx in front for TLS termination.
- Set strict CORS allowlist and secure cookie/token policy.
- Tune PostgreSQL connection pool and Redis memory policy.
- Enable log aggregation and API latency dashboard for p95 SLA monitoring.
