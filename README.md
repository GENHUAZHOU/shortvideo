# 短视频管理平台（多端工程）

一个覆盖「平台管理端 / 视频创作者 / Android / 鸿蒙 / 微信小程序」的短视频平台工程骨架。四个端共用同一套后端 API 与数据模型，统一使用 PostgreSQL + Redis + Nginx 基础设施。

## 目录结构

| 目录 | 说明 | 技术栈 |
| --- | --- | --- |
| `platform-admin/` | PC 端：平台管理端 + 视频创作者端（前端）与统一后端服务 | 后端 Java 21 / Spring Boot 3.3 / MyBatis-Plus / PostgreSQL / Redis / MinIO；前端 Vue 3 + Vite + TypeScript + Element Plus + Pinia |
| `android-app/` | Android App | Kotlin 2.x / Jetpack Compose (Material 3) / Hilt / Room / Retrofit / Coroutines + Flow / Media3 |
| `harmonyos-app/` | 鸿蒙原生 App（HarmonyOS NEXT） | ArkTS / ArkUI 声明式 / Stage 模型 / Hvigor / AVPlayer |
| `wechat-miniprogram/` | 微信小程序 | Taro 4 / React 18 / TypeScript / Zustand / NutUI-React |

## 通用短视频功能

四端围绕同一组业务能力组织代码：

- 认证：登录、注册、Token 刷新、角色权限（管理员 / 创作者 / 普通用户）
- 内容消费：推荐 / 关注双 Tab 视频流、搜索发现、视频详情播放
- 互动：点赞、收藏、评论、分享、关注 / 粉丝
- 内容生产：视频上传 / 转码 / 发布、草稿与描述编辑
- 个人中心：作品、喜欢、关注、粉丝、消息通知
- 创作者中心：数据看板、作品管理、评论管理
- 平台管理：用户管理、视频审核、分类标签、系统配置、统计分析

## 公共约定

- 后端 API 前缀：`/api/v1`，统一响应结构 `{ code, message, data, traceId }`。
- 认证方式：Authorization Header 携带 `Bearer <JWT>`；小程序通过 `wx.login` 换取平台 Token。
- 数据库：PostgreSQL（业务主数据），Redis（缓存、验证码、会话、限流），MinIO（视频与封面对象存储），Nginx（静态资源、API 反向代理、视频 Range 请求）。
- 各端 `README.md` 内有详细的本地启动步骤与环境变量说明。

## 快速开始

1. 在 `platform-admin/` 下用 docker-compose 启动 PostgreSQL、Redis、MinIO、Nginx，并执行 `backend/src/main/resources/db/schema.sql`。
2. 启动 Java 后端：`cd platform-admin/backend && mvn spring-boot:run`。
3. 启动 PC 前端：`cd platform-admin/frontend && pnpm install && pnpm dev`。
4. 移动端 / 小程序分别参考各自目录下的 `README.md`，将 API Base URL 指向后端地址。

> 当前仓库为工程骨架：目录、配置、核心类与页面均已落地，业务逻辑按各目录 README 中的模块划分继续填充即可。
