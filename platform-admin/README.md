# 短视频平台 PC 端工程骨架

包含**平台管理端**与**视频创作者端**两个 Web 前端角色，以及一个统一的 Java 后端服务。两端共用同一套 API，通过路由前缀（`/api/admin/**`、`/api/creator/**`）与用户角色（ADMIN / CREATOR）区分权限。

## 一、技术栈

### 后端
| 类别 | 选型 |
| --- | --- |
| 语言/构建 | Java 21、Maven |
| 框架 | Spring Boot 3.3.5、Spring MVC |
| 安全 | Spring Security + JWT（jjwt 0.12）、BCrypt |
| 持久化 | MyBatis-Plus 3.5.7、PostgreSQL 16 |
| 缓存/锁 | Spring Data Redis、Redisson |
| 对象存储 | MinIO 8.5 |
| 转码 | FFmpeg 封装（同步/异步/HLS 切片） |
| 文档/工具 | springdoc-openapi(Swagger)、Lombok、Validation、MapStruct |

### 前端
Vue 3（`<script setup lang="ts">`）、Vite 5、TypeScript、Element Plus、Pinia、Vue Router 4、Axios、ECharts、pnpm、Sass。

### 基础设施
Nginx（静态资源 + API 反向代理 + 视频 Range 请求）、Docker Compose（PostgreSQL、Redis、MinIO、Nginx、Backend）。

## 二、功能清单

- **认证登录**：账号密码登录、JWT 访问令牌、刷新令牌、登出黑名单、当前用户。
- **用户管理**：分页检索、新增/编辑、启用禁用、重置密码、删除（管理端）。
- **视频管理**：上传至 MinIO、转码任务、发布、审核状态流转、下架、删除、推荐流。
- **分类与标签**：两级分类树、标签关联表、分类增删改。
- **评论**：发表、楼中楼、隐藏/删除、管理端检索、创作者查看自己视频评论。
- **互动**：点赞、收藏、关注（幂等 toggle）+ 计数与状态查询。
- **内容审核**：待审队列、通过/驳回、审核历史、待审数量。
- **数据统计**：平台总览、发布趋势、Top 视频、分类分布、创作者个人看板。
- **消息通知**：站内通知、未读数、标记已读、系统广播。
- **系统配置**：KV 配置增删改。
- **创作者中心**：概览、发布、我的视频、数据分析、评论管理。

## 三、目录说明

```
platform-admin/
├── backend/                     # Spring Boot 服务
│   ├── pom.xml                  # 完整依赖与注解处理器配置
│   ├── Dockerfile               # 多阶段构建，内置 ffmpeg
│   └── src/main/
│       ├── java/com/shortvideo/admin/
│       │   ├── AdminApplication.java
│       │   ├── common/          # Result / PageResult / BusinessException / 全局异常处理 / 错误码
│       │   ├── config/          # Security / Redis / MinIO / Cors / OpenApi / MyBatis-Plus / 自动填充
│       │   ├── security/        # SecurityUser / LoginUser / JwtTokenProvider / JwtAuthenticationFilter
│       │   ├── modules/         # auth, user, video, category, comment, interaction,
│       │   │                    # audit, stats, notification, system
│       │   └── infra/           # storage(MinioService), transcode(TranscodeService)
│       └── resources/
│           ├── application.yml / application-dev.yml
│           ├── db/schema.sql    # PostgreSQL DDL：14 张表 + 索引 + 中文注释 + 初始化数据
│           └── logback-spring.xml
├── frontend/                    # Vue 3 单应用，双入口布局
│   └── src/
│       ├── api/                 # axios 封装与各业务 API
│       ├── router/              # /admin 与 /creator 路由 + 角色 meta + 守卫
│       ├── stores/              # Pinia：user / app
│       ├── layout/              # AdminLayout.vue / CreatorLayout.vue
│       ├── views/               # login / admin(6 页) / creator(5 页)
│       ├── components/          # VideoPreview / AuditPanel / StatCard / ChartPanel
│       ├── types/               # TS 类型定义与 .vue 声明
│       └── styles/index.scss
├── nginx/nginx.conf             # 静态资源 + /api 代理 + /video Range 代理
├── docker-compose.yml           # 全套运行环境
└── .gitignore
```

## 四、本地启动步骤

### 1. 启动基础设施
```bash
cd platform-admin
docker compose up -d postgres redis minio
```
数据库会在首次启动时自动执行 `backend/src/main/resources/db/schema.sql`。
MinIO 控制台：http://localhost:9001（默认 minioadmin / minioadmin）。

### 2. 启动后端
需要本机安装 Java 21 与 Maven：
```bash
cd backend
mvn spring-boot:run
```
后端地址：http://localhost:8080
Swagger 文档：http://localhost:8080/swagger-ui.html

> 也可使用 `docker compose up -d --build` 一次性启动全部服务（含后端与 Nginx，Nginx 端口 8081）。

### 3. 启动前端
需要 Node.js 20+ 与 pnpm：
```bash
cd frontend
pnpm install
pnpm dev
```
开发地址：http://localhost:5173
- 管理端：http://localhost:5173/admin/dashboard
- 创作者端：http://localhost:5173/creator/overview

默认管理员账号：`admin` / `123456`（生产环境请务必修改）。

## 五、环境变量说明

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `PG_HOST` / `PG_PORT` | localhost / 5432 | PostgreSQL 地址 |
| `PG_DB` / `PG_USER` / `PG_PASSWORD` | shortvideo / postgres / postgres | 数据库名、用户、密码 |
| `REDIS_HOST` / `REDIS_PORT` | localhost / 6379 | Redis 地址 |
| `REDIS_PASSWORD` | 空 | Redis 密码（compose 默认未开启认证） |
| `MINIO_ENDPOINT` | http://localhost:9000 | MinIO API 地址 |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | minioadmin / minioadmin | MinIO 凭证 |
| `MINIO_BUCKET` | shortvideo | 视频桶名 |
| `MINIO_PUBLIC_DOMAIN` | http://localhost:8081 | 对外播放地址前缀（经 Nginx） |
| `JWT_ADMIN_SECRET` | 内置默认值 | 管理端 JWT 签名密钥，生产必须覆盖（至少 32 字节） |
| `JWT_USER_SECRET` | 内置默认值 | 用户端 JWT 签名密钥，生产必须覆盖（至少 32 字节） |
| `FFMPEG_PATH` | ffmpeg | ffmpeg 可执行文件路径 |
| `TRANSCODE_WORK_DIR` | /tmp/shortvideo-transcode | 转码临时目录 |
| `VITE_API_BASE_URL` | /api | 前端 API 前缀 |
| `VITE_PROXY_TARGET` | http://localhost:8080 | Vite 开发时代理目标 |
| `VITE_VIDEO_PROXY_TARGET` | http://localhost:8081 | 视频代理目标（Nginx） |
| `NGINX_PORT` | 8081 | Nginx 对外端口 |

## 六、说明与边界

- 本仓库是**工程骨架**：转码 worker 的实际下载/回调、MQ 队列、对象存储生命周期策略等以 `TranscodeService` 与 `VideoService` 中的接入点形式保留，可按业务继续实现。
- 后端统一响应体为 `Result`，业务码在 `code` 字段（0 为成功）；前端 axios 拦截器已按该协议处理未登录与错误提示。
- 所有数据库访问均使用真实 SQL/DDL，页面包含实际表格、表单与 ECharts 图表模板。
