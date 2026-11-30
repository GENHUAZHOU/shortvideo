# 短视频 Android App 工程骨架

单模块（`app`）的 Android 短视频应用骨架，采用 Kotlin + Jetpack Compose + Hilt + Room + Retrofit + Media3 的现代化技术栈，按 Clean Architecture 分层组织，可直接在此骨架上填充业务逻辑。

## 一、技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 / 构建 | Kotlin 2.x、Gradle Kotlin DSL (`build.gradle.kts`)、Version Catalog (`gradle/libs.versions.toml`)、KSP |
| Android 插件 | AGP 8.x、`compileSdk 35` / `minSdk 24` |
| UI | Jetpack Compose、Material 3、Navigation Compose、Coil（图片）、Media3 ExoPlayer（视频） |
| 架构 | MVVM + Clean Architecture（data / domain / presentation）、单向数据流（UiState / UiEvent / UiEffect） |
| 依赖注入 | Hilt（`@HiltAndroidApp`、`@AndroidEntryPoint`、`@Module` / `@Provides` / `@Binds`） |
| 数据 | Room（本地缓存）、DataStore Preferences（登录态）、Retrofit2 + OkHttp3 + kotlinx.serialization |
| 异步 | Coroutines + Flow |
| 静态检查 | Detekt（插件已声明，可在根目录执行 `detekt` 任务） |

## 二、功能模块

- **登录 / 注册**：账号密码登录、注册、会话持久化（DataStore）、`LoginScreen` + `LoginViewModel`。
- **视频流**：首页「推荐 / 关注」双 Tab、全屏 `LazyColumn` 视频流、ExoPlayer 循环播放。
- **播放互动**：点赞、评论（底部抽屉 `CommentSheet`）、收藏、分享入口。
- **搜索与发现**：关键词搜索、热门话题、结果列表。
- **视频发布**：相册选视频 / 拍摄入口、标题与话题编辑、上传进度、草稿模型 `PublishDraft`。
- **个人主页**：作品 / 喜欢 / 关注 Tab、粉丝与关注数据、创作者中心入口。
- **消息通知**：系统通知 / 互动消息 / 私聊会话列表骨架。
- **创作者中心**：作品、获赞、粉丝数据概览与发布入口。

## 三、目录结构

```
android-app/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── gradle/libs.versions.toml              # 所有依赖版本集中管理
└── app/
    ├── build.gradle.kts / proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/shortvideo/app/
        │   ├── ShortVideoApplication.kt / MainActivity.kt
        │   ├── di/                         # Hilt: App / Network / Database / Repository Module
        │   ├── data/
        │   │   ├── remote/                 # ApiService + dto/
        │   │   ├── local/                  # AppDatabase + dao/ + entity/
        │   │   ├── datastore/              # UserPreferences
        │   │   └── repository/             # *RepositoryImpl
        │   ├── domain/
        │   │   ├── model/                  # Video / User / Comment / FeedTab / PublishDraft
        │   │   ├── repository/             # 仓库接口
        │   │   └── usecase/                # GetFeed / LikeVideo / PublishVideo / Login
        │   └── presentation/
        │       ├── ShortVideoApp.kt        # Compose 根 + 底部导航
        │       ├── navigation/             # Screen 路由 + AppNavHost
        │       ├── theme/                  # Color / Theme / Type
        │       ├── common/                 # UiState / BaseViewModel / Loading / Error
        │       └── feed|discover|publish|profile|message|auth|comment/
        │           └── *Screen.kt + *ViewModel.kt
        └── res/                            # values/ + xml/
```

## 四、构建与运行

1. 安装 Android Studio（Ladybug 或更高版本）与 JDK 17。
2. 用 Android Studio 打开 `android-app` 目录，等待 Gradle Sync 完成（首次会下载依赖）。
3. 连接真机或启动模拟器，选择 `app` 运行配置并运行。
4. 命令行构建（需本机已安装 Gradle 8.7+，或使用 Android Studio 自带 Gradle）：

```bash
gradle :app:assembleDebug
# 若需要 ./gradlew 包装脚本，先在根目录执行：gradle wrapper --gradle-version 8.7
```

> 未提交 `gradle-wrapper.jar`、`.gradle/`、`build/`、`.idea/` 等生成物。

## 五、后端 API 对接说明

Base URL 在 `app/build.gradle.kts` 的 `buildConfigField("String", "API_BASE_URL", ...)` 中配置，由 `NetworkModule` 注入 Retrofit。接口统一定义在 `data/remote/ApiService.kt`，请求 / 响应模型在 `data/remote/dto/`：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `videos/feed?tab=&page=&page_size=` | 推荐 / 关注视频流，返回 `PageDto<VideoDto>` |
| GET | `videos/search?q=&page=` | 搜索视频 |
| GET | `videos/{id}` | 视频详情 |
| POST | `videos/{id}/like` | 点赞 / 取消点赞 |
| POST | `videos/{id}/favorite` | 收藏 / 取消收藏 |
| GET | `videos/{id}/comments?page=` | 评论列表 |
| POST | `videos/{id}/comments` | 发表评论 |
| POST | `videos/publish` | Multipart 上传视频（video/title/tags） |
| POST | `auth/login` / `auth/register` | 登录 / 注册，返回 `ApiResponse<UserDto>`（含 token） |
| GET | `users/{id}` / `users/{id}/works` | 用户资料 / 作品列表 |
| POST | `users/{id}/follow` | 关注 / 取消关注 |

对接步骤：

1. 修改 `API_BASE_URL` 为真实服务地址；如需 HTTP 明文联调，在 `res/xml/network_security_config.xml` 增加对应 `domain-config`。
2. 按服务端字段调整 `dto` 中的 `@Serializable` 数据类与 `toDomain()` 映射。
3. 在 `domain/repository` 接口不变的前提下，替换 `data/repository/*Impl` 内部实现即可，上层 UI 无需改动。
4. 首次进入首页会请求推荐流；失败时展示 `ErrorContent` 并提供重试入口。
