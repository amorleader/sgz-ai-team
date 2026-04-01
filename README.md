# 三国志战略版截图识别 + AI配队系统

一个前后端分离的 Web 系统，用于《三国志战略版》游戏截图识别、个人武将/战法库管理、赛季剧本下的 AI 配队推荐与历史记录管理。

## 技术栈
- 后端: Spring Boot 3.x, Java 17, PostgreSQL, Redis
- 前端: Vue 3, TypeScript, Element Plus, Vite
- 第三方: 大模型 OCR API（兼容 Chat Completions 图片输入）, OpenAI GPT-4o mini
- 部署: Docker, Docker Compose, Nginx

## 项目结构
- backend: 后端服务（controller/service/mapper/config/utils）
- frontend: 前端项目（components/views/api/utils）
- deploy: Docker/Nginx/启动脚本
- docs: API 文档与部署报告

## 本地运行
### 1) 环境变量
创建根目录 `.env`，示例见 [specs/001-sgz-ocr-ai-teaming/quickstart.md](specs/001-sgz-ocr-ai-teaming/quickstart.md)。

### 2) 一键启动
```bash
# Linux/macOS
bash deploy/scripts/start.sh

# Windows PowerShell
pwsh deploy/scripts/start.ps1
```

### 3) 服务地址
- 前端: http://localhost
- 后端: http://localhost:8080

## API 文档
- OpenAPI: [docs/api/openapi.yaml](docs/api/openapi.yaml)
- 主要接口:
  - 认证: `/api/v1/auth/register`, `/api/v1/auth/login`
   - 上传: `/api/v1/assets/upload`
  - OCR: `/api/v1/recognition/tasks`
  - 库管理: `/api/v1/roster/heroes`, `/api/v1/roster/tactics`
  - 配队: `/api/v1/recommendations`, `/api/v1/recommendations/{id}/stream`
  - 历史: `/api/v1/history/recommendations`

## 第三方 API 申请指南
### OCR 大模型接口
1. 准备支持图片 base64 输入的 Chat Completions 接口。
2. 配置到 `.env`:
   - `OCR_LLM_BASE_URL`
   - `OCR_LLM_API_KEY`
   - `OCR_LLM_MODEL`
   - `OCR_LLM_TIMEOUT_MS`

### OpenAI
1. 注册 OpenAI 账号并创建 API Key。
2. 配置到 `.env`:
   - `OPENAI_API_KEY`
   - `OPENAI_MODEL=gpt-4o-mini`

## 测试
```bash
# 后端测试
cd backend && mvn test

# 前端测试
cd frontend && npm test
```

## 部署说明
- Docker Compose 编排: [deploy/docker-compose.yml](deploy/docker-compose.yml)
- 后端镜像: [deploy/docker/backend.Dockerfile](deploy/docker/backend.Dockerfile)
- 前端镜像: [deploy/docker/frontend.Dockerfile](deploy/docker/frontend.Dockerfile)
- Nginx 配置: [deploy/docker/nginx.conf](deploy/docker/nginx.conf)

## 注意事项
- SSE 流式推荐需要 Nginx 关闭缓冲，配置已在 `nginx.conf` 中处理。
- 生产环境请替换 JWT 密钥与数据库密码。
