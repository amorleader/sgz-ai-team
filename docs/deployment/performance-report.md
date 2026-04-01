# Performance Regression Report

- Date: 2026-04-01
- Environment: local docker compose
- Target Metrics:
  - Sync API p95 < 2s
  - Recommendation stream first chunk <= 3s

## Test Cases
- Auth login
- Upload + recognition
- Recommendation create + stream
- History query

## Result Template
| Case | p95(ms) | Pass/Fail | Notes |
|------|---------|-----------|-------|
| auth/login | TBD | TBD | |
| recognition/tasks | TBD | TBD | |
| recommendations/stream first chunk | TBD | TBD | |
| history/recommendations | TBD | TBD | |
