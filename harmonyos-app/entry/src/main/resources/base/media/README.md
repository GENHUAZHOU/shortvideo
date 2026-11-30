# media 资源说明

本骨架不包含二进制图片资源，`module.json5` 中 `icon`、`startWindowIcon` 引用了 `$media:icon`。

接入 DevEco Studio 时请按以下步骤补齐：

1. 将应用图标放入本目录，命名为 `icon.png`（建议 1024x1024 PNG，含三层图标时可使用 `layered_image` 并同步修改 `module.json5`）。
2. 启动窗口图标可使用同一张 `icon.png`，或新增 `start_icon.png` 并修改 `startWindowIcon`。
3. 头像占位、视频封面占位当前使用纯色背景，如需占位图可新增 `default_avatar.png` / `default_cover.png` 并在组件中通过 `$r('app.media.xxx')` 引用。
4. 二进制资源纳入版本管理前，请确认符合团队资源规范与版权要求。
