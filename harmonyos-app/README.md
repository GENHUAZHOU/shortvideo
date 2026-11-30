# 短视频平台 HarmonyOS NEXT App 工程骨架

基于 HarmonyOS NEXT（API 12+）的原生短视频应用工程骨架，采用 ArkTS + ArkUI 声明式 UI + Stage 模型，按 MVVM 分层组织代码。

## 一、技术栈

| 领域 | 选型 |
| --- | --- |
| 系统 / API | HarmonyOS NEXT，`compatibleSdkVersion: 5.0.0(12)` |
| 语言 / UI | ArkTS，ArkUI 声明式（`@Entry` / `@Component` / `@State` / `@Builder` / `@BuilderParam`） |
| 应用模型 | Stage 模型：`UIAbility`（EntryAbility）+ `ExtensionAbility`（FeedSyncExtensionAbility / workScheduler） |
| 构建工具 | Hvigor（`appTasks` / `hapTasks`），`build-profile.json5`、`oh-package.json5`、`module.json5` |
| 网络 | `@ohos/axios`（统一 `HttpClient` 封装，含 token 拦截与错误码归一化） |
| 本地存储 | `@ohos.data.preferences`（轻量配置）、`@ohos.data.relationalStore`（视频缓存表） |
| 媒体 | ArkUI `Video` 组件（AVPlayer 内核）、`AVSession` 预留；`photoAccessHelper` 选视频、`cameraPicker` 拍摄 |
| 路由 | `@ohos.router`（`pushUrl` / `replaceUrl` / `back`），页面注册于 `main_pages.json` |
| 状态管理 | `AppStorage` / `LocalStorage`、`@Observed` + `@Track` 的可观察 ViewModel |

## 二、环境要求

- DevEco Studio：**5.0 及以上**（建议 5.0.3+ 或更高版本）。
- HarmonyOS SDK：API 12（5.0.0）及以上，已安装对应 SDK 与工具链。
- 真机调试：HarmonyOS NEXT 设备，开启开发者模式与 USB 调试。
- 需自行配置签名证书（工程内 `signingConfigs` 留空，使用 DevEco Studio 自动生成调试签名）。

## 三、功能模块

| 页面 | 文件 | 主要能力 |
| --- | --- | --- |
| 启动页 | `SplashPage.ets` | 品牌展示、进度动画、按登录态跳转 |
| 登录页 | `LoginPage.ets` | 手机号 + 短信验证码登录、倒计时 |
| 首页信息流 | `Index.ets` | 关注/推荐双流、下拉刷新、上拉加载、点赞收藏 |
| 搜索发现 | `DiscoverPage.ets` | 分类标签、关键词搜索、视频网格 |
| 视频详情 | `VideoDetailPage.ets` | 全屏播放、点赞/评论/收藏/分享、评论抽屉 |
| 视频发布 | `PublishPage.ets` | 相册选择/相机拍摄、描述与话题、上传进度 |
| 个人主页 | `ProfilePage.ets` | 用户资料、作品/喜欢/收藏、关注操作 |
| 消息通知 | `MessagePage.ets` | 消息列表与已读标记 |
| 创作者中心 | `CreatorPage.ets` | 数据概览、创作工具入口 |

通用组件：`AppBar`、`VideoCard`、`InteractionBar`、`CommentSheet`、`LoadingState`。

## 四、目录结构

```
harmonyos-app/
├── build-profile.json5              # 工程级构建配置
├── hvigorfile.ts                    # 工程级构建入口
├── oh-package.json5                 # 工程级依赖
├── .gitignore
├── README.md
└── entry/
    ├── build-profile.json5
    ├── hvigorfile.ts
    ├── oh-package.json5             # 模块依赖（@ohos/axios）
    └── src/main/
        ├── module.json5             # abilities、extensionAbilities、权限声明
        ├── ets/
        │   ├── entryability/        # EntryAbility、FeedSyncExtensionAbility
        │   ├── common/              # Constants、Result、ErrorCode
        │   ├── models/              # Video、User、Comment、FeedTab
        │   ├── api/                 # HttpClient、VideoApi、UserApi、AuthApi
        │   ├── viewmodels/          # Feed、Publish、Profile ViewModel
        │   ├── utils/               # StorageUtil、DateUtil、AuthUtil
        │   ├── components/          # 5 个通用组件
        │   └── pages/               # 9 个页面
        └── resources/base/
            ├── element/             # string / color / float
            ├── media/               # 见该目录 README.md，需自行补齐图标
            └── profile/main_pages.json
```

数据流向：`pages`（UI 事件）→ `viewmodels`（状态与业务）→ `api`（网络请求）→ `models`（数据实体）；`utils` 提供存储、鉴权与时间格式化能力。

## 五、构建与运行

1. 用 DevEco Studio 打开 `harmonyos-app` 目录（注意是工程根目录，不是 `entry`）。
2. 等待自动执行 `hvigor sync`；若未自动执行，点击 `File > Sync and Refresh Project`。若提示缺少 `@ohos/axios`，先在 `entry/oh-package.json5` 中确认依赖后执行 `ohpm install`。
3. 在 `File > Project Structure > Project > Signing Configs` 中勾选 `Automatically generate signature` 登录华为账号生成调试签名。
4. 选择 `entry` 模块与 `default` 目标，点击运行按钮（Shift+F10）部署到模拟器或真机。
5. 命令行方式（已配置 HVigor/OHPM 环境时）：
   - `ohpm install`
   - `hvigorw assembleHap --mode module -p module=entry@default -p product=default assembleHap`
6. 首次运行前请按 `resources/base/media/README.md` 补齐 `icon.png`，否则图标引用会解析失败。

## 六、后端 API 对接

本骨架的接口地址与返回结构集中在 `common/Constants.ets`、`common/Result.ets`，替换后端时只需改这几处：

- `Constants.BASE_URL`：改为实际网关地址，例如 `https://api.your-domain.com/v1`。
- 所有接口统一返回体为 `{ "code": 0, "message": "success", "data": ... }`，`code !== 0` 视为业务失败；分页返回 `{ "list": [], "cursor": "", "hasMore": false }`。
- 鉴权：登录后 token 存入 preferences，请求拦截器自动附加 `Authorization: Bearer <token>`；后端返回 `1004`（AUTH_EXPIRED）时清除登录态并跳转登录页。
- 需对接的主要路径：
  - `/auth/sms`、`/auth/login` — 验证码发送与登录
  - `/feed/recommend`、`/feed/following` — 推荐流与关注流（参数 `cursor`、`size`）
  - `/video/detail`、`/video/comments`、`/video/like`、`/video/collect`、`/video/comment`、`/video/share`、`/video/publish`
  - `/user/info`、`/user/profile`、`/user/works`、`/user/likes`、`/user/collections`、`/user/follow`、`/user/update`
  - `/message/list`、`/message/read`、`/creator/stats`、`/search/video`、`/search/user`
- 视频播放地址需为可直播的 HTTP(S) `mp4`/`m3u8` 地址；发布时如需分片上传，可在 `HttpClient.upload()` 基础上扩展。
- 权限：相机与麦克风为 `user_grant` 权限，运行时需在 `PublishPage` 中先申请授权；骨架已在 `module.json5` 声明 `INTERNET`、`GET_NETWORK_INFO`、`READ_IMAGEVIDEO`、`WRITE_IMAGEVIDEO`、`CAMERA`、`MICROPHONE`。

## 七、说明

本工程为**骨架代码**，重点展示目录分层、页面结构、状态管理与网络封装；业务细节（真实 UI 资源、播放控制、IM、支付、埋点等）需按实际产品需求补充。
