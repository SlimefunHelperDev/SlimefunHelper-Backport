# 迁移进度（2026-11-23）

## 目标

将 SlimefunHelper 从 `1.21.11` 迁移到 `1.21.11-mojang`，再迁移到 `26.1-mojang`；按 Mojang 官方 mappings 修复启动问题，并把完整流程记录到 `docs/`。

## 当前状态

- 仓库：`C:\Intellij_Idea\workspace\minecraft_fabric_mod\SlimefunHelper-26.1`
- 当前分支：`26.1-mojang`
- `1.21.11-mojang` 阶段性提交：`deff51ba`；此前 `build -x test` 通过。
- 1.21.11 自定义 Yarn 映射文件：`mapping/yarn-1.21.11+build-special-v5.local-v2.jar`。自定义项不多，迁移时按差异处理。
- 26.1 的 Gradle 配置使用 `mappings loom.officialMojangMappings()`，以 Mojang 官方映射为主，不再使用自定义 Yarn 映射。
- 26.1 已能编译并启动 Fabric/Minecraft 客户端。完整迁移流程文档尚未写入 `docs/`。

## 最近代码修复

- 多处早期初始化的 `ItemStack` 改为延迟创建，规避注册表/组件尚未绑定时报错。
- 更新渲染、雾效、相机、HUD、聊天等 mixin 到 26.1 的 Mojang 方法名和签名。
- `MessageHandlerEvents`：system message 改对应 `handleSystemMessage` 的 server/client 两条路径；玩家聊天包装 `showMessageToPlayer`；未验证消息改包装 `lambda$handleChatMessageError$0` 中的 `addPlayerMessage`。
- `DrawContextEvents`：目标从旧 `renderTooltip` 改为 `GuiGraphicsExtractor.tooltip`。
- `ScrollableWidgetMixin`：将旧 `scrollbarVisible()` 改为 `scrollable()` 与 `isOverScrollbar(x, y)`。
- `SlimefunTasks` 图标改为内部 holder 懒加载，由 `SlimefunScreen` 首次使用时取图标。

## 最近运行

使用 JDK 25 运行：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.4.1'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat --console=plain runClient
```

- 较早一次运行已越过模组初始化和资源加载并显示主菜单；打开选项界面时发现 `ScrollableWidgetMixin` 影子方法失效，之后已修正。
- 最新一次运行包含聊天、tooltip、滚动条和懒加载修复；编译成功并进入游戏客户端，未见先前的 mixin 初始化错误。收到会话重置请求后正常停止客户端，Gradle 以 `BUILD SUCCESSFUL` 退出。选项页修复还未做交互复测。
- 日志出现可选集成 JsMacros 未安装（`No JsMacros instance found`），Mock library 检查成功；目前不是启动阻断项。
- 曾见 `combat.yml.tmp` 替换为 `combat.yml` 时 `AccessDeniedException`，后续需确认是否重现。

## 恢复后待办

1. 查看最新 `runClient`，确认滚动条修复和主菜单/选项页状态，继续修复新出现的 26.1 兼容问题。
2. 确认早期 `ItemStack` 组件未绑定错误已消失。
3. 修到客户端可稳定启动后，执行 `build -x test`（不要运行测试）。
4. 编写 `docs/26.1-mojang-migration.md`，记录映射转换工具和步骤、Gradle 官方 mappings 配置、1.21.11→26.1 API 变更、修复与实际验证结果。
5. 检查 `git diff` 和 `git diff --check`，如实列明剩余限制。

## 一键映射工具信息

当前进度上下文没有保存一键转换工具的确切名称、版本或命令。恢复后从既有会话/提交记录核实再写入正式文档，不要猜测；需同时记录上面的自定义 Yarn 映射 jar 路径及“自定义项不多”。
