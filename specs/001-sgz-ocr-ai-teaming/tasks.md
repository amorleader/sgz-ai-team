# Tasks: 三国志战略版截图识别与AI配队Web系统

**Input**: Design documents from `/specs/001-sgz-ocr-ai-teaming/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md

**Tests**: 已按需求包含单元测试、接口测试、前端测试与契约校验任务。

**Organization**: Tasks are grouped by user story to enable independent implementation and testing.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 初始化前后端工程、基础目录与开发规范

- [X] T001 初始化后端 Spring Boot 3.x + Java 17 工程骨架于 backend/pom.xml
- [X] T002 [P] 配置后端核心依赖（Web/Security/JPA/Validation/Flyway/Redis/Resilience4j）于 backend/pom.xml
- [X] T003 [P] 初始化前端 Vue3 + TypeScript + Vite + Element Plus 工程于 frontend/package.json
- [X] T004 [P] 配置前端路由与基础页面壳子（auth/upload/recognition/recommendation/history）于 frontend/src/router/index.ts
- [X] T005 [P] 建立前后端分层目录结构与占位 README 于 backend/src/main/java/com/sgzmatch/README.md
- [X] T006 配置代码规范与格式化（后端 Alibaba 规范、前端 ESLint+Prettier）于 backend/checkstyle.xml
- [X] T007 [P] 配置前端 lint/test 脚本与基础测试框架于 frontend/vitest.config.ts

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 所有用户故事共享且必须先完成的底座能力

- [X] T008 创建数据库迁移初始脚本（user_account/game_script/日志基表）于 backend/src/main/resources/db/migration/V1__init_core_tables.sql
- [X] T009 [P] 创建数据库迁移业务脚本（截图/OCR/武将库/战法库/配队/配队结果）于 backend/src/main/resources/db/migration/V2__init_domain_tables.sql
- [X] T010 实现统一异常处理与标准响应包装于 backend/src/main/java/com/sgzmatch/api/common/GlobalExceptionHandler.java
- [X] T011 [P] 实现请求参数校验与错误码映射于 backend/src/main/java/com/sgzmatch/api/common/ValidationErrorMapper.java
- [X] T012 [P] 实现 JWT 认证与权限框架（含 ADMIN/USER）于 backend/src/main/java/com/sgzmatch/security/SecurityConfig.java
- [X] T013 [P] 实现 Redis 限流组件与拦截器于 backend/src/main/java/com/sgzmatch/security/RateLimitInterceptor.java
- [X] T014 [P] 配置结构化日志与 requestId 透传于 backend/src/main/resources/logback-spring.xml
- [X] T015 实现前端统一 API Client（鉴权、重试、错误处理）于 frontend/src/api/http.ts
- [X] T016 [P] 实现前端鉴权状态管理（token/session）于 frontend/src/stores/auth.ts
- [X] T017 [P] 配置后端应用多环境配置（dev/prod）于 backend/src/main/resources/application.yml

**Checkpoint**: Foundation ready - user story implementation can begin

---

## Phase 3: User Story 1 - 截图识别并沉淀个人库 (Priority: P1) 🎯 MVP

**Goal**: 支持截图上传、预处理、OCR识别与武将/战法个人库管理

**Independent Test**: 新用户登录后上传武将与战法截图，完成识别并可在列表中增删改查

### Tests for User Story 1

- [X] T018 [P] [US1] 编写上传与识别契约测试于 backend/src/test/contract/upload_recognition_contract_test.java
- [X] T019 [P] [US1] 编写 OCR 任务流程集成测试于 backend/src/test/integration/recognition/RecognitionTaskIntegrationTest.java
- [X] T020 [P] [US1] 编写武将/战法库接口测试于 backend/src/test/integration/roster/RosterApiIntegrationTest.java
- [X] T021 [P] [US1] 编写前端上传页与结果页交互测试于 frontend/tests/upload-recognition.spec.ts

### Implementation for User Story 1

- [X] T022 [US1] 实现截图上传接口（单张/多张、类别区分）于 backend/src/main/java/com/sgzmatch/api/upload/UploadController.java
- [X] T023 [P] [US1] 实现图像预处理服务（裁剪/增强/二值化）于 backend/src/main/java/com/sgzmatch/services/recognition/ImagePreprocessService.java
- [X] T024 [US1] 实现大模型 OCR 集成适配器于 backend/src/main/java/com/sgzmatch/integration/ocr/LlmVisionOcrClient.java
- [X] T025 [US1] 实现识别任务创建与状态查询接口于 backend/src/main/java/com/sgzmatch/api/recognition/RecognitionController.java
- [X] T026 [P] [US1] 实现 OCR 结果标准化（武将名、红度、战法）于 backend/src/main/java/com/sgzmatch/services/recognition/OcrNormalizeService.java
- [X] T027 [US1] 实现武将库 CRUD 与去重合并策略于 backend/src/main/java/com/sgzmatch/api/roster/HeroRosterController.java
- [X] T028 [US1] 实现战法库 CRUD 与去重合并策略于 backend/src/main/java/com/sgzmatch/api/roster/TacticRosterController.java
- [X] T029 [P] [US1] 实现识别与库管理领域实体映射于 backend/src/main/java/com/sgzmatch/models/mapper/RosterMapper.java
- [X] T030 [US1] 实现前端拖拽上传组件（武将/战法分栏）于 frontend/src/components/upload/DragDropUploader.vue
- [X] T031 [US1] 实现前端截图上传页面与批量提交流程于 frontend/src/pages/upload/UploadPage.vue
- [X] T032 [US1] 实现前端识别结果结构化展示页于 frontend/src/pages/recognition/RecognitionResultPage.vue
- [X] T033 [US1] 实现前端武将库与战法库管理页于 frontend/src/pages/recognition/RosterManagePage.vue

**Checkpoint**: User Story 1 independently testable as MVP

---

## Phase 4: User Story 2 - AI配队推荐 (Priority: P2)

**Goal**: 基于用户库与赛季剧本、场景类型生成流式 AI 配队结果与解释

**Independent Test**: 选择剧本与场景后发起配队，前端持续接收流式结果并展示阵容、战力、克制、战法说明

### Tests for User Story 2

- [X] T034 [P] [US2] 编写配队创建与流式返回契约测试于 backend/src/test/contract/recommendation_contract_test.java
- [X] T035 [P] [US2] 编写 AI 配队服务集成测试（含超时降级）于 backend/src/test/integration/recommendation/RecommendationIntegrationTest.java
- [X] T036 [P] [US2] 编写前端流式渲染与断流恢复测试于 frontend/tests/recommendation-stream.spec.ts

### Implementation for User Story 2

- [X] T037 [US2] 实现剧本字典查询接口于 backend/src/main/java/com/sgzmatch/api/script/ScriptController.java
- [X] T038 [US2] 实现管理员剧本维护接口于 backend/src/main/java/com/sgzmatch/api/admin/AdminScriptController.java
- [X] T039 [US2] 实现 GPT-4o mini 集成客户端与超时重试于 backend/src/main/java/com/sgzmatch/integration/openai/OpenAiClient.java
- [X] T040 [US2] 实现配队请求接口（剧本+场景+敌方提示）于 backend/src/main/java/com/sgzmatch/api/recommendation/RecommendationController.java
- [X] T041 [US2] 实现 SSE 流式输出接口与事件协议（meta/chunk/done/error）于 backend/src/main/java/com/sgzmatch/api/recommendation/RecommendationStreamController.java
- [X] T042 [P] [US2] 实现配队生成服务（战力优先、克制分析、战法说明）于 backend/src/main/java/com/sgzmatch/services/recommendation/RecommendationService.java
- [X] T043 [P] [US2] 实现配队结果持久化（team_recommendation/team_recommendation_result）于 backend/src/main/java/com/sgzmatch/services/recommendation/RecommendationPersistenceService.java
- [X] T044 [US2] 实现前端 AI 配队页面（剧本下拉、场景切换）于 frontend/src/pages/recommendation/RecommendationPage.vue
- [X] T045 [US2] 实现前端 SSE 客户端与增量渲染于 frontend/src/api/recommendationStream.ts
- [X] T046 [US2] 实现前端配队结果卡片（阵容/战力/克制/战法说明）于 frontend/src/components/recommendation/RecommendationResultCard.vue

**Checkpoint**: User Story 2 independently testable with streaming output

---

## Phase 5: User Story 3 - 用户模块与历史记录 (Priority: P3)

**Goal**: 完成登录注册、权限控制、历史记录查询与筛选

**Independent Test**: 用户可注册登录、查看自身历史记录并按关键字/剧本/场景筛选

### Tests for User Story 3

- [X] T047 [P] [US3] 编写认证与权限接口测试于 backend/src/test/integration/auth/AuthIntegrationTest.java
- [X] T048 [P] [US3] 编写历史记录查询筛选接口测试于 backend/src/test/integration/history/HistoryIntegrationTest.java
- [X] T049 [P] [US3] 编写前端登录与历史页筛选测试于 frontend/tests/auth-history.spec.ts

### Implementation for User Story 3

- [X] T050 [US3] 实现用户注册/登录/登出接口于 backend/src/main/java/com/sgzmatch/api/auth/AuthController.java
- [X] T051 [P] [US3] 实现用户与角色领域服务于 backend/src/main/java/com/sgzmatch/services/auth/UserAccountService.java
- [X] T052 [US3] 实现推荐历史查询接口（关键字/剧本/场景/分页）于 backend/src/main/java/com/sgzmatch/api/history/HistoryController.java
- [X] T053 [P] [US3] 实现用户操作日志写入服务于 backend/src/main/java/com/sgzmatch/services/audit/UserActionLogService.java
- [X] T054 [US3] 实现前端登录/注册页面与鉴权守卫于 frontend/src/pages/auth/LoginRegisterPage.vue
- [X] T055 [US3] 实现前端历史记录页搜索与筛选组件于 frontend/src/pages/history/HistoryPage.vue
- [X] T056 [US3] 实现前端历史详情抽屉与推荐回放视图于 frontend/src/components/history/HistoryDetailDrawer.vue

**Checkpoint**: User Story 3 independently testable

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 联调、测试完善、部署与文档交付

- [X] T057 [P] 复制并维护 API 契约文档到交付目录于 docs/api/openapi.yaml
- [X] T058 前后端接口联调与字段对齐修复于 frontend/src/api/index.ts
- [X] T059 [P] 编写后端核心服务单元测试补充于 backend/src/test/unit/services/
- [X] T060 [P] 编写前端关键组件单元测试补充于 frontend/tests/unit/
- [X] T061 编写 Docker 后端镜像文件于 deploy/docker/backend.Dockerfile
- [X] T062 [P] 编写 Docker 前端镜像文件于 deploy/docker/frontend.Dockerfile
- [X] T063 [P] 编写 Nginx 反向代理与 SSE 配置于 deploy/docker/nginx.conf
- [X] T064 编写 docker-compose 编排（frontend/backend/postgres/redis）于 deploy/docker-compose.yml
- [X] T065 [P] 编写一键启动脚本（Windows/Linux）于 deploy/scripts/start.ps1
- [X] T066 [P] 编写启动脚本（Linux）于 deploy/scripts/start.sh
- [X] T067 [P] 编写冒烟脚本（注册-上传-识别-配队-历史）于 deploy/scripts/smoke-test.sh
- [X] T068 完善 README（部署步骤、API文档、API申请指南）于 README.md
- [X] T069 执行并记录性能回归（p95<2s、流式首包<=3s）于 docs/deployment/performance-report.md

---

## Dependencies & Execution Order

### Phase Dependencies

- Phase 1 (Setup): no dependencies
- Phase 2 (Foundational): depends on Phase 1 and blocks all user stories
- Phase 3 (US1): depends on Phase 2
- Phase 4 (US2): depends on Phase 2 and reuses US1 roster data model
- Phase 5 (US3): depends on Phase 2; can run parallel with late US2 tasks
- Phase 6 (Polish): depends on at least one completed user story, final release requires US1+US2+US3 done

### User Story Dependencies

- US1 (P1): independent MVP after foundation
- US2 (P2): depends on roster data availability from US1 for realistic recommendation quality
- US3 (P3): independent from US2 algorithm details; uses shared auth and recommendation history data

### Within Each User Story

- Tests first and expected to fail before implementation
- API contracts and DTOs before services
- Services before controllers/pages integration
- Frontend integration after backend endpoint stabilization

### Parallel Opportunities

- Setup tasks marked [P] can run in parallel
- Foundational tasks T009/T011/T012/T013/T014/T016/T017 are parallelizable
- In US1, UI work (T030-T033) can proceed in parallel with backend OCR normalization (T026-T029) after API shape is fixed
- In US2, streaming frontend (T045-T046) can proceed in parallel with backend generation core (T042-T043)
- In US3, login UI (T054) and history UI (T055-T056) can proceed in parallel after APIs (T050-T052)

---

## Parallel Example: User Story 1

```bash
# Backend OCR and domain normalization (parallel)
Task: T023 Implement image preprocessing service
Task: T026 Implement OCR normalization service
Task: T029 Implement mapper for roster entities

# Frontend pages (parallel after API contracts stabilized)
Task: T030 Implement drag-and-drop uploader component
Task: T031 Implement upload page flow
Task: T032 Implement recognition result page
Task: T033 Implement roster management page
```

## Parallel Example: User Story 2

```bash
# Recommendation backend core (parallel)
Task: T039 Implement OpenAI client with retry/timeout
Task: T042 Implement recommendation service
Task: T043 Implement recommendation persistence service

# Recommendation frontend stream rendering (parallel)
Task: T044 Implement recommendation page with script/scenario selectors
Task: T045 Implement SSE stream client
Task: T046 Implement recommendation result card
```

## Parallel Example: User Story 3

```bash
# Backend auth/history/audit (parallelizable parts)
Task: T051 Implement user account domain service
Task: T052 Implement history query API
Task: T053 Implement action audit logging service

# Frontend auth/history (parallel)
Task: T054 Implement login/register page and route guard
Task: T055 Implement history search/filter page
Task: T056 Implement history detail drawer
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 and Phase 2.
2. Complete US1 tests and implementation (T018-T033).
3. Validate end-to-end screenshot recognition and roster CRUD.
4. Demo MVP with upload -> OCR -> roster management loop.

### Incremental Delivery

1. Deliver MVP with US1.
2. Add US2 for AI recommendation streaming.
3. Add US3 for account hardening and history retrieval.
4. Finalize with Phase 6 deployment and docs deliverables.

### Priority Mapping to Requested Scope

- 后端项目初始化、依赖配置: T001-T002, T008-T014
- 前端项目初始化、路由配置: T003-T004, T015-T017
- 用户模块开发: T050-T051, T054
- OCR识别模块开发: T022-T026
- 用户武将库和战法库模块开发: T027-T033
- AI配队模块开发: T037-T046
- 前后端接口联调: T058
- 测试用例编写: T018-T021, T034-T036, T047-T049, T059-T060
- 部署配置编写: T061-T067, T068-T069
