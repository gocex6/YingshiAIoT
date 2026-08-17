<div align="center">

# YingshiAIoT

### Smart Construction Safety Command Center powered by EZVIZ Open Platform

把视频接入、AI 识别、告警闭环和工地管理合成一个可运行的 Web 控制台。

[中文](#中文) · [English](#english) · [功能亮点](#功能亮点) · [Quick Start](#quick-start) · [Docker](#docker-deployment)

![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=111)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot&logoColor=fff)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?logo=typescript&logoColor=fff)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=fff)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=fff)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=fff)

</div>

---

## 中文

**YingshiAIoT** 是一个面向智慧工地安全生产场景的 AIoT 监管系统。项目基于萤石开放平台，将摄像头设备、视频预览/回放、AI 安全事件、告警处置流程、人员区域管理和系统权限统一到一个现代化 Web 管理后台中。

它适合用于课程设计、软件工程实践、智慧工地原型验证，也可以作为真实项目的二次开发基础。

### 功能亮点

| 能力 | 说明 |
| --- | --- |
| 实时驾驶舱 | 汇总告警数量、设备在线率、风险趋势、风险排行和人脸识别动态 |
| 萤石设备接入 | 支持设备同步、通道维护、视频点位、预览地址和回放地址获取 |
| 视频能力 | 支持 HLS 播放、实时预览、历史回放、云台控制和访问码会话 |
| AI 安全事件 | 覆盖安全帽、反光衣、烟火、人脸识别等安全生产事件 |
| 告警闭环 | 支持确认、派发、整改、关闭，形成完整处置链路 |
| 组织管理 | 管理人员、班组、施工区域和电子围栏 |
| 系统后台 | 内置用户、角色、权限、通知模板、操作审计和 Swagger 文档 |
| 容器部署 | 提供 Docker Compose、Nginx、MySQL 初始化脚本 |

### 项目架构

```text
YingshiAIoT
├── frontend      React + Vite + TypeScript 前端控制台
├── backend       Spring Boot 后端 API、鉴权、业务流程和 OpenAPI
├── ai-service    Python AI 检测服务
├── deploy        Docker、Nginx、MySQL 部署配置
└── .env.example  环境变量模板
```

```mermaid
flowchart LR
  User["用户 / 管理员"] --> Web["React Web Console"]
  Web --> API["Spring Boot API"]
  API --> DB["MySQL + Flyway"]
  API --> EZVIZ["EZVIZ Open Platform"]
  API --> AI["AI Detection Service"]
  EZVIZ --> Device["Cameras / Channels"]
```

### 技术栈

| 层级 | 技术 |
| --- | --- |
| Frontend | React 19, Vite, TypeScript, Tailwind CSS, Recharts |
| Backend | Java 21, Spring Boot, Spring Security, JPA, JWT |
| Database | MySQL, Flyway |
| AI Service | Python, FastAPI |
| Deploy | Docker Compose, Nginx |
| API Docs | Swagger UI / OpenAPI |

### 本地启动

1. 克隆项目

```bash
git clone https://github.com/<your-name>/YingshiAIoT.git
cd YingshiAIoT
```

2. 配置环境变量

```bash
cp .env.example .env
```

填入你自己的 MySQL 和萤石开放平台配置。真实密钥不要提交到 GitHub。

```env
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=ezviz_aiot_safety
MYSQL_USERNAME=ezviz_user
MYSQL_PASSWORD=change_me

EZVIZ_API_BASE_URL=https://open.ys7.com
EZVIZ_APP_KEY=
EZVIZ_APP_SECRET=
EZVIZ_ACCESS_TOKEN=
EZVIZ_ACCESS_TOKEN_FALLBACK_ENABLED=false

JWT_SECRET=change_me_to_a_long_random_value
JWT_EXPIRES_IN_SECONDS=7200
```

3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端 API: `http://localhost:8080/api`

Swagger UI: `http://localhost:8080/swagger-ui.html`

4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址: `http://localhost:5173`

---

## English

**YingshiAIoT** is a smart construction safety management system built on top of the EZVIZ Open Platform. It combines device access, live video, AI detection, alarm workflows, personnel management, geofencing, permissions and auditing into one practical web console.

It is designed for software engineering practice, campus projects, AIoT demos and smart construction site prototypes.

### What It Does

| Capability | Description |
| --- | --- |
| Command dashboard | Safety summary, alarm trends, device status, risk ranking and face-recognition feed |
| EZVIZ integration | Device sync, channel management, video points, live preview and playback addresses |
| Video operations | HLS playback, live preview, historical playback, PTZ controls and access-code sessions |
| AI safety events | Helmet, reflective vest, smoke/fire, face recognition and cloud AI event records |
| Alarm lifecycle | Confirm, dispatch, rectify and close alarms with full workflow tracking |
| Organization data | Personnel, teams, construction areas and electronic fences |
| Admin system | Users, roles, permissions, notification templates, audit logs and Swagger docs |
| Deployment-ready | Docker Compose, Nginx and MySQL initialization files included |

### Repository Layout

```text
YingshiAIoT
├── frontend      React + Vite + TypeScript management console
├── backend       Spring Boot API, auth, business workflow and OpenAPI
├── ai-service    Python AI detection service
├── deploy        Docker, Nginx and database deployment files
└── .env.example  Environment variable template
```

### Quick Start

```bash
git clone https://github.com/<your-name>/YingshiAIoT.git
cd YingshiAIoT
cp .env.example .env
```

Start backend:

```bash
cd backend
mvn spring-boot:run
```

Start frontend:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

### Docker Deployment

```bash
cd deploy
docker compose up -d --build
```

Before deploying to a real environment, configure these secrets in your server or deployment platform:

- `MYSQL_PASSWORD`
- `EZVIZ_APP_KEY`
- `EZVIZ_APP_SECRET`
- `EZVIZ_WEBHOOK_SECRET`
- `JWT_SECRET`
- `VITE_API_BASE_URL`

### Core API Surface

| Module | API |
| --- | --- |
| Auth | `POST /api/auth/login`, `GET /api/auth/me` |
| Dashboard | `GET /api/dashboard/summary`, `GET /api/dashboard/trend` |
| Devices | `GET /api/devices`, `POST /api/devices/sync` |
| Video | `GET /api/video/points`, `POST /api/video/preview/address`, `POST /api/video/playback/address` |
| AI Events | `GET /api/ai-events`, `GET /api/cloud-ai/events` |
| Alarms | `GET /api/alarms`, `POST /api/alarms/{id}/confirm`, `POST /api/alarms/{id}/close` |
| Organization | `GET /api/personnel`, `GET /api/teams`, `GET /api/areas`, `GET /api/electronic-fences` |
| System | `GET /api/system/users`, `GET /api/system/roles`, `GET /api/audit-logs` |

### Verification

```bash
cd backend
mvn test
```

```bash
cd frontend
npm run build
```

Latest local verification:

```text
Backend: 47 tests, 0 failures, 0 errors
Frontend: production build passed
```

## Security

- Never commit real `appKey`, `appSecret`, `accessToken`, database passwords, JWT secrets, certificates or private keys.
- Store production values in local `.env` files, server environment variables or platform secret stores.
- The frontend should never read or store EZVIZ platform credentials.
- `.env.example` is only a template.

## Roadmap

- Add GitHub Actions for backend tests and frontend builds.
- Add screenshots and an online demo URL.
- Improve production deployment notes for cloud platforms.
- Add more integration tests for EZVIZ webhook and AI event ingestion.

## License

This project is currently for learning and practice. Add a license before using it as a public open-source project.
