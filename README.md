# CommandShield

一个用于 Paper / Purpur 的命令信息泄露防护插件。默认阻止玩家执行常见的服务器信息查询命令，并隐藏这些命令的顶层补全入口。

## 功能

- 在命令执行前拦截玩家输入，防止通过添加命名空间绕过，例如 `/bukkit:plugins`、`/minecraft:help`。
- 命令匹配不区分大小写，并处理重复的开头斜杠。
- 从发给玩家的命令树中移除黑名单命令，并过滤 Bukkit 补全结果。
- 支持自定义黑名单和整个命名空间封锁。
- OP 默认拥有绕过权限；普通玩家无法通过客户端补全看到被隐藏的命令。
- `/commandshield reload` 可重载配置。
- 仅处理玩家命令，不影响服务器控制台执行管理命令。

## 运行环境

- Paper / Purpur 26.2 及以上版本
- Java 25

插件只使用 Bukkit/Paper 公共 API，不依赖 NMS，也不依赖 Geyser；Java版和基岩版玩家均由服务器端事件处理。

## 安装

1. 将 `CommandShield-1.0.0.jar` 放入服务器的 `plugins` 目录。
2. 启动服务器，插件会自动生成 `plugins/CommandShield/config.yml`。
3. 根据需要编辑黑名单，然后执行 `/commandshield reload`。

## 配置说明

`blocked-commands` 按命令根标签匹配。默认包含：

- 插件与版本信息：`plugins`、`pl`、`version`、`ver`、`about`、`icanhasbukkit`
- 命令帮助与在线信息：`help`、`?`、`list`
- 世界信息：`seed`
- 服务端/代理/诊断信息：`paper`、`purpur`、`spigot`、`spark`、`timings`、`tps`、`mspt`、`gc`、`memory`、`mem`、`lag`、`uptime`、`server`、`servers`、`velocity`、`bungee`
- 网络兼容插件信息：`geyser`、`floodgate`、`viaversion`

例如 `plugins` 会同时拦截 `/plugins`、`/pl`（若单独列入）、`/bukkit:plugins` 和其他命名空间下的 `:plugins`。若某个第三方插件使用了不同的查询命令，请将它的命令根标签加入 `blocked-commands`。

如果希望彻底禁止某个命名空间下的所有命令，可将命名空间加入 `blocked-namespaces`，例如：

```yaml
blocked-namespaces:
  - bukkit
```

这会连同该命名空间下其他管理命令一并拦截，请谨慎使用。

## 权限

| 权限 | 默认 | 说明 |
|---|---|---|
| `commandshield.admin` | OP | 使用 `/commandshield reload` |
| `commandshield.bypass` | OP | 绕过命令拦截和隐藏 |

## 构建

需要 JDK 25 和 Gradle 9.x：

```bash
gradle clean build
```

构建产物位于：`build/libs/CommandShield-1.0.0.jar`。

## 安全边界

命令补全隐藏只是界面层的减少暴露，Paper 文档也明确说明 `PlayerCommandSendEvent` 不保证清除客户端中所有命令痕迹。因此本插件还会在 `PlayerCommandPreprocessEvent` 中实际取消黑名单命令。

不存在能自动识别“所有可能泄露信息”的通用黑名单：第三方插件可以注册任意名称的命令，也可能通过普通聊天、GUI、其他命令的子命令或自定义网络接口输出信息。请按服务器实际安装的插件，将额外的信息查询命令补充进配置。该插件也不是权限系统的替代品；敏感管理命令仍应正确设置权限。
