# 短视频微信小程序工程骨架

基于 **Taro 4.x + React 18 + TypeScript + pnpm** 搭建的通用短视频平台小程序骨架。包含推荐/关注双列视频流、播放互动、搜索发现、视频发布、个人主页、消息通知、创作者中心等页面骨架，可直接作为业务起点二次开发。

## 一、技术栈

| 分类 | 选型 | 说明 |
| --- | --- | --- |
| 框架 | Taro 4.x | 一套代码编译到微信小程序 / H5，编译配置见 `config/index.ts` |
| 视图 | React 18 | 函数组件 + Hooks |
| 语言 | TypeScript 5 | 严格模式，全局类型见 `src/types/` |
| 包管理 | pnpm 9 | 通过 `packageManager` 字段锁定版本 |
| 状态管理 | Zustand 5 | 轻量 store，见 `src/store/` |
| UI | NutUI-React-Taro | 同时保留 Taro 原生组件 + SCSS 方案，按需取用 |
| 网络 | Taro.request 封装 | 拦截器 + token 自动注入，见 `src/api/request.ts` |
| 样式 | SCSS | 全局 `src/app.scss` + 页面级 `.scss` |
| 编译 | webpack5 runner | `config/index.ts` 中可切换为 vite runner |

## 二、功能模块

- **登录授权**：`wx.login` 获取 code，后端换取 token；`src/pages/login`。
- **推荐 / 关注双 Tab 视频流**：`src/pages/index`，`Scrollview` 上下滑动分页加载。
- **视频详情播放**：`src/pages/video-detail`，`Video` 组件 + 点赞 / 评论 / 收藏 / 分享。
- **搜索发现**：`src/pages/discover`，热搜词 + 视频搜索结果。
- **视频发布**：`src/pages/publish`，`Taro.chooseMedia` 选视频 + 描述 + `Taro.uploadFile` 上传。
- **个人主页**：`src/pages/profile`，作品 / 喜欢 / 关注 / 粉丝 四 Tab。
- **消息通知**：`src/pages/message`，系统 / 互动消息列表。
- **创作者中心**：`src/pages/creator`，数据统计、作品管理、创作工具入口。
- **订阅消息与分享**：`src/hooks/useShare`、`src/utils/auth.ts` 中提供请求订阅与分享封装。

## 三、目录结构

```
wechat-miniprogram/
├── package.json                 # 依赖与脚本
├── config/                      # Taro 编译配置
│   ├── index.ts                 # 主配置（weapp / h5 区分）
│   ├── dev.ts                   # 开发环境
│   └── prod.ts                  # 生产环境
├── tsconfig.json                # TS 配置，含 @/ 别名
├── project.config.json          # 小程序项目配置（appid 占位）
├── src/
│   ├── app.tsx                  # 入口，全局 Provider
│   ├── app.config.ts            # 页面注册、tabBar、window
│   ├── app.scss                 # 全局样式
│   ├── index.html               # H5 演示模板
│   ├── api/                     # 网络层
│   │   ├── request.ts           # Taro.request 拦截器 + token 注入
│   │   ├── auth.ts / video.ts / user.ts / comment.ts / interaction.ts
│   ├── store/                   # Zustand store：user.ts / feed.ts
│   ├── hooks/                   # useAuth / useShare
│   ├── components/              # VideoCard / InteractionBar / CommentSheet / EmptyState / TabBar
│   ├── pages/                   # 8 个业务页面（每个含 tsx / config.ts / scss）
│   ├── utils/                   # auth.ts（token/订阅）/ format.ts / constants.ts
│   └── types/                   # index.d.ts 全局类型 / api.d.ts 数据模型
└── README.md
```

## 四、开发与构建

环境要求：Node >= 18，pnpm >= 9。

```bash
cd wechat-miniprogram
pnpm install                 # 安装依赖（本文未执行）

# 微信小程序
pnpm dev:weapp               # 监听编译，产物在 dist/
pnpm build:weapp             # 生产构建

# H5 演示
pnpm dev:h5
pnpm build:h5

# 类型检查
pnpm lint
```

**预览小程序**：构建后用微信开发者工具「导入项目」，选择本目录，填入真实 AppID（见下方后台配置），即可预览 / 真机调试。H5 构建产物可直接用任意静态服务器托管 `dist/`。

## 五、后端 API 对接

1. 修改 `src/utils/constants.ts` 中的 `API_BASE_URL` 为后端地址；开发环境可在 `config/dev.ts` 配置代理。
2. `src/api/request.ts` 已实现：请求拦截注入 `Authorization: Bearer <token>`，响应拦截统一处理 `code` 业务码、`401` 跳登录、错误 toast。按后端实际返回结构微调 `RES` 类型与 `code` 判断即可。
3. 各接口模块（auth / video / user / comment / interaction）集中管理路径，页面只调用这些封装函数。
4. 登录流程：`wx.login` → `auth.loginByCode(code)` → 后端用 code 换 `openid/session_key` 并返回 token → `setToken` 持久化。
5. 上传流程：`chooseMedia` 选本地视频 → `video.uploadVideo` 内部用 `Taro.uploadFile` 上传，返回可播放 URL 后再调用发布接口。
6. 数据模型见 `src/types/api.d.ts`（`VideoItem`、`UserInfo`、`Comment`、`ApiResponse` 等），按真实字段对齐。

## 六、小程序后台配置

- **AppID**：将 `project.config.json` 中的 `appid`（当前 `touristappid`）替换为真实 AppID。
- **服务器域名**：开发 → 开发管理 → 开发设置 → 服务器域名，配置 `request` 合法域名、`uploadFile` / `downloadFile` 合法域名（视频上传与播放）。
- **订阅消息**：在小程序后台「订阅消息」开通模板，将模板 ID 填入 `src/utils/constants.ts` 的 `SUBSCRIBE_TEMPLATE_IDS`，并在触发处调用 `requestSubscribeMessage`。
- **分享**：页面已实现 `onShareAppMessage` / `onShareTimeline`，如需自定义 share 图片请配置合法图片域名。
- **类目与能力**：短视频涉及用户生成内容，需按平台要求配置内容安全（如 `wx.checkContent` / 后端机审）与相关服务类目。

> 说明：本骨架为工程结构示例，所有接口路径、模板 ID、AppID 均为占位，请按实际业务与后端协议调整。
