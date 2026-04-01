# Feature Specification: 三国志战略版截图识别与AI配队Web系统

**Feature Branch**: `001-sgz-ocr-ai-teaming`  
**Created**: 2026-04-01  
**Status**: Draft  
**Input**: User description: "开发一个完整的Web系统，用于《三国志战略版》游戏截图识别与AI配队推荐..."

## User Scenarios & Testing *(mandatory)*

<!--
  IMPORTANT: User stories should be PRIORITIZED as user journeys ordered by importance.
  Each user story/journey must be INDEPENDENTLY TESTABLE - meaning if you implement just ONE of them,
  you should still have a viable MVP (Minimum Viable Product) that delivers value.
  
  Assign priorities (P1, P2, P3, etc.) to each story, where P1 is the most critical.
  Think of each story as a standalone slice of functionality that can be:
  - Developed independently
  - Tested independently
  - Deployed independently
  - Demonstrated to users independently
-->

### User Story 1 - 截图识别并沉淀个人库 (Priority: P1)

作为普通玩家，我希望上传武将截图和战法截图并获得结构化识别结果，以便快速建立自己的武将库和战法库，避免手工录入。

**Why this priority**: 这是后续AI配队的前提数据，没有可用个人库就无法产生有效推荐。

**Independent Test**: 使用一个新账号，分别上传武将与战法截图（单张和多张），系统可返回结构化结果并在个人库中可查询、可编辑，且不依赖AI推荐流程即可完成验收。

**Acceptance Scenarios**:

1. **Given** 用户已登录且个人库为空, **When** 用户上传单张武将截图并提交识别, **Then** 系统返回结构化武将条目并写入该用户武将库。
2. **Given** 用户已登录, **When** 用户批量上传多张战法截图并提交识别, **Then** 系统返回结构化战法条目并写入该用户战法库，且提供失败图片的明确原因。
3. **Given** 用户已完成识别入库, **When** 用户打开识别结果页面, **Then** 可按武将/战法分类查看列表并进行新增、修改、删除操作。

---

### User Story 2 - 基于个人库生成AI配队建议 (Priority: P2)

作为已完成数据录入的玩家，我希望系统根据我当前武将库和战法库给出阵容推荐，并说明战力、克制关系和战法理由，以便快速形成可执行队伍方案。

**Why this priority**: 这是系统核心价值输出，直接决定用户是否持续使用。

**Independent Test**: 在已有个人库数据前提下，发起一次配队请求，系统返回至少一组可读方案，包含战力排序、克制分析与战法说明，并支持流式展示。

**Acceptance Scenarios**:

1. **Given** 用户个人库中有足够武将和战法, **When** 用户发起AI配队, **Then** 系统按战力优先返回推荐阵容并附带克制分析和战法说明。
2. **Given** AI配队正在处理中, **When** 用户停留在推荐页面, **Then** 推荐内容以流式方式逐段返回，直到完整结束或给出明确失败提示。

---

### User Story 3 - 账号与历史记录管理 (Priority: P3)

作为玩家，我希望有完整账号能力与历史记录页，能够回看过去配队结果并按需筛选，便于复盘和迭代阵容。

**Why this priority**: 提升长期留存和复用效率，是核心能力之外的重要体验完善。

**Independent Test**: 新用户完成注册和登录后，执行多次配队，随后在历史页可查看、筛选并打开详情，不影响截图识别与当前推荐流程。

**Acceptance Scenarios**:

1. **Given** 用户尚未注册, **When** 用户提交有效注册信息, **Then** 系统创建账号并允许登录。
2. **Given** 用户已完成多次配队, **When** 用户进入历史记录页并按时间筛选, **Then** 系统展示对应历史记录并可查看每条推荐详情。

---

[Add more user stories as needed, each with an assigned priority]

### Edge Cases

<!--
  ACTION REQUIRED: The content in this section represents placeholders.
  Fill them out with the right edge cases.
-->

- 用户上传了非游戏截图、模糊截图或分辨率过低截图时，系统如何提示并允许重试。
- 多张截图中部分识别成功、部分失败时，系统如何返回部分成功结果并标明失败项。
- 同一武将或战法被重复识别时，系统如何去重或提示用户合并。
- 个人库数据不足以组成完整阵容时，系统如何给出降级建议。
- AI推荐服务超时、中断或限流时，系统如何终止流并向用户反馈可执行下一步。
- 未登录、令牌失效或权限不足访问他人数据时，系统如何拒绝并提示。

## Requirements *(mandatory)*

<!--
  ACTION REQUIRED: The content in this section represents placeholders.
  Fill them out with the right functional requirements.
-->

### Functional Requirements

- **FR-001**: 系统 MUST 提供用户注册、登录、登出能力，并将所有业务数据绑定到当前登录用户。
- **FR-002**: 系统 MUST 支持武将截图和战法截图上传，支持单张和多张上传。
- **FR-003**: 系统 MUST 在识别前执行图像预处理，并在预处理失败时返回可读错误信息。
- **FR-004**: 系统 MUST 对上传截图执行OCR识别并提取结构化游戏数据。
- **FR-005**: 系统 MUST 将识别结果按武将库和战法库分别存储，并支持用户查看、新增、编辑、删除。
- **FR-006**: 系统 MUST 提供识别结果展示视图，按武将和战法分类展示关键字段。
- **FR-007**: 系统 MUST 基于用户当前武将库和战法库生成AI配队推荐。
- **FR-008**: 每条配队推荐 MUST 至少包含阵容构成、战力优先说明、克制分析和战法说明。
- **FR-009**: AI配队结果 MUST 支持流式返回，前端可在结果完成前持续展示增量内容。
- **FR-010**: 系统 MUST 记录每次配队请求与返回结果，并支持用户在历史记录页查询与查看详情。
- **FR-011**: 系统 MUST 提供用户管理、历史记录管理和权限控制接口，确保用户仅能访问自己的数据。
- **FR-012**: API surfaces MUST 定义并执行请求参数校验规则。
- **FR-013**: Public endpoints MUST 定义并执行限流策略。
- **FR-014**: 系统 MUST 记录关键操作日志并提供统一异常处理响应格式。
- **FR-015**: 前端 MUST 提供适配PC与移动端的响应式布局，核心页面在两端均可完成主流程。
- **FR-016**: 项目交付物 MUST 包含可执行启动脚本、容器化运行文件、部署说明、接口文档和接口申请指南。
- **FR-017**: 项目 MUST 包含覆盖核心业务流程的单元测试和接口测试用例。

### Key Entities *(include if feature involves data)*

- **User**: 表示系统账号主体，关键属性包括身份标识、登录凭据元数据、状态、创建时间。
- **HeroRecord**: 表示用户武将库条目，关键属性包括武将名称、星级/品质、阵营、来源截图、识别置信度、维护时间。
- **TacticRecord**: 表示用户战法库条目，关键属性包括战法名称、类别、来源截图、识别置信度、维护时间。
- **ScreenshotAsset**: 表示用户上传的图片资源，关键属性包括图片类型（武将/战法）、上传时间、处理状态、失败原因。
- **RecognitionTask**: 表示一次识别任务，关键属性包括任务状态、输入图片集合、输出结构化结果摘要、错误信息。
- **TeamRecommendation**: 表示一次AI配队结果，关键属性包括推荐阵容、战力说明、克制分析、战法说明、生成时间。
- **RecommendationHistory**: 表示推荐历史索引条目，关键属性包括请求条件摘要、结果引用、创建时间、可筛选标签。

## Success Criteria *(mandatory)*

<!--
  ACTION REQUIRED: Define measurable success criteria.
  These must be technology-agnostic and measurable.
-->

### Measurable Outcomes

- **SC-001**: 90% 的新用户可在 3 分钟内完成注册并首次登录。
- **SC-002**: 95% 的截图识别请求可在 10 秒内完成并返回结构化结果或明确失败原因。
- **SC-003**: 同步接口在约定负载下达到 p95 响应时间 < 2 秒。
- **SC-004**: 95% 的配队请求可在 3 秒内收到首段流式内容。
- **SC-005**: 95% 的配队请求可在 30 秒内完成全部结果输出。
- **SC-006**: 至少 90% 的用户在首轮配队后可成功查看并理解战力说明、克制分析与战法说明。
- **SC-007**: 历史记录页在约定数据规模下，95% 的查询请求可在 2 秒内返回结果。
- **SC-008**: 核心主流程（注册登录、截图识别入库、发起配队、查看历史）在PC与移动端任务完成率均达到 95% 以上。

## Assumptions

<!--
  ACTION REQUIRED: The content in this section represents placeholders.
  Fill them out with the right assumptions based on reasonable defaults
  chosen when the feature description did not specify certain details.
-->

- 目标用户具备稳定网络环境并能够提供清晰、可读的游戏截图。
- v1 仅覆盖网页端（响应式适配移动浏览器），不包含原生移动应用。
- OCR与AI推荐依赖已批准的第三方服务账号和可用配额；若配额耗尽，系统返回明确降级提示。
- 武将与战法字段结构以当前游戏主流展示样式为准，后续版本可扩展字段。
- 推荐历史默认对用户长期可见，具体数据保留与归档策略在后续合规评审中细化。
- API文档与接口申请指南由同一项目仓库维护并与发布版本同步更新。
