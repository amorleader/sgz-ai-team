# 云服务器部署文档（Ubuntu 22.04）

## 目标服务器
- IP: 159.75.114.169
- 用户: ubuntu
- 对外端口: 80/443 (前端), 8080 (后端)

## 一键部署（Windows 本地）
在本机 PowerShell 执行：

```powershell
pwsh deploy/scripts/remote-deploy.ps1
```

该脚本自动完成：
1. 安装 Docker、Docker Compose、JDK17、Node.js、Nginx
2. 上传代码并构建前后端镜像
3. 初始化 PostgreSQL + Redis
4. 写入 AI 中转配置
5. 配置 systemd 开机自启
6. 配置 UFW 仅开放必要端口
7. 创建管理员账户并提升 ADMIN 权限

## 访问地址
- 前端: http://159.75.114.169
- 后端: http://159.75.114.169:8080
- 健康检查: http://159.75.114.169:8080/actuator/health

## 默认账号
- 管理员账号: admin
- 管理员密码: Admin@123456

## 日志与监控
- Docker 服务状态:
```bash
cd /opt/sgz-auto-match/deploy
docker compose ps
```

- 后端日志:
```bash
cd /opt/sgz-auto-match/deploy
docker compose logs -f backend
```

- 前端日志:
```bash
cd /opt/sgz-auto-match/deploy
docker compose logs -f frontend
```

- 开机自启服务:
```bash
systemctl status sgz-auto-match.service
```

## 维护与更新
- 拉起/重启:
```bash
cd /opt/sgz-auto-match/deploy
docker compose --env-file .env -f docker-compose.yml up -d --build
```

- 停止:
```bash
cd /opt/sgz-auto-match/deploy
docker compose --env-file .env -f docker-compose.yml down
```

- 更新代码后重建:
```bash
cd /opt/sgz-auto-match
git pull
cd deploy
docker compose --env-file .env -f docker-compose.yml up -d --build
```

## 备份命令
- PostgreSQL 备份:
```bash
docker exec -i $(docker ps --filter name=postgres --format '{{.Names}}' | head -n1) \
  pg_dump -U sgz sgz_match > /opt/sgz-auto-match/backup_$(date +%F_%H%M).sql
```

- PostgreSQL 恢复:
```bash
cat /opt/sgz-auto-match/backup_xxx.sql | docker exec -i $(docker ps --filter name=postgres --format '{{.Names}}' | head -n1) psql -U sgz -d sgz_match
```

## SSL（可选）
若有域名，执行：
```bash
DOMAIN=your.domain.com SSL_EMAIL=you@example.com bash /opt/sgz-auto-match/deploy/scripts/server-bootstrap.sh
```
脚本会调用 certbot 自动申请并部署证书。
