# fullstack-lab

一个项目，逐步演进：单体全栈 → 缓存/代理 → 高并发秒杀 → 微服务 → K8s。

| 阶段 | 内容 | 状态 |
|---|---|---|
| Day 1 | Vue + Spring Boot + MySQL + docker-compose → [架构](docs/day1-architecture.md) · [链路与概念](docs/day1-concepts.md) | ✅ |
| Day 2 | Nginx + Redis | ⬜ |
| Day 3-4 | 秒杀：压测 / Redis 预扣库存 / MQ / 限流 | ⬜ |
| Day 5-7 | 微服务：Gateway / Nacos / Feign / Sentinel / SkyWalking | ⬜ |
| Week 2 | K8s + Prometheus/Grafana | ⬜ |

## 快速启动
```powershell
docker compose up -d --build   # 首次构建约 5~8 分钟
```
- 页面：http://localhost:8000
- 后端：http://localhost:8080/api/health
- MySQL：localhost:3306  用户 `lab` / 密码 `lab123` / 库 `lab`

```powershell
docker compose logs -f backend  # 看后端日志和 SQL
docker compose down             # 停止（保留数据）
docker compose down -v          # 停止并清空数据库
```

## 目录
```
frontend/   Vue 3 + Vite；Dockerfile 打包后由 Nginx 托管并反代 /api
backend/    Spring Boot 3（Controller → Service → Repository → MySQL）
deploy/     mysql/init.sql 建表与初始数据
docs/       架构图与学习笔记
```

## 本地开发（不用 Docker 跑前后端）
```powershell
docker compose up -d mysql
cd backend;  mvn spring-boot:run
cd frontend; npm install; npm run dev   # http://localhost:5173
```
