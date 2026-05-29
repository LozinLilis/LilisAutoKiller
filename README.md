# LilisAutoKiller

一个轻量级的 Minecraft Spigot 自动化击杀插件，允许玩家在一定范围内自动攻击周围生物。

## 功能特性

- **自动杀戮**：开启后按固定间隔自动攻击周围实体
- **灵活配置**：可自定义攻击间隔、持续时间、伤害公式、攻击范围等
- **可定制伤害公式**：支持 PAPI 变量占位符和数学表达式，实现动态伤害计算
- **粒子特效**：击杀时播放粒子束特效（可自定义粒子类型）
- **音效反馈**：攻击时播放音效，提升体验感
- **智能过滤**：自动过滤物品、掉落方块、经验球、盔甲架、无敌生物、被驯服的马、玩家自身
- **冷却与时长限制**：防止频繁切换，可限制单次杀戮持续时间
- **多语言支持**：通过 `lang.yml` 自定义插件消息

## 依赖

### 必需依赖

- **Spigot 1.12.2** — 服务端核心
- **[LilisLib](https://github.com/LozinLilis/LilisLib)** — Lozin 系列基础库，提供工具类支持

### 可选依赖

- **[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)** — 在伤害公式中使用 PAPI 变量占位符

## 命令

插件的主命令为 `/lilis_killer`，别名：`/lk`、`/lik`。

| 命令 | 说明 | 权限 |
|------|------|------|
| `/lk toggle` | 切换自动杀戮开启/关闭 | `lilis_ak.use` |
| `/lk reload` | 重载配置文件 | 无（仅控制台/OP） |

## 配置

配置文件位于 `plugins/LilisAutoKiller/config.yml`：

```yaml
杀戮:
  # ========== 基础模块 ========== #
  启用: true                  # 全局启用/禁用
  显示伤害: false             # 是否在聊天栏显示伤害数值
  过滤玩家: false             # 是否排除其他玩家（若为 false 则攻击玩家）
  粒子:
    显示: true                # 是否显示粒子特效
    名称: "END_ROD"           # 粒子类型（末影珍珠粒子）
  声音:
    显示: true                # 是否播放音效

  # ========== 时间模块 ========== #
  间隔: 20                    # 攻击间隔（单位 tick，20 tick = 1 秒）
  持续时间: -1                # 单次杀戮持续时长（-1 为无限，单位秒）
  延迟: 0                     # 开启后延迟（单位 tick）
  冷却: 2                     # 切换冷却时间（单位秒）

  # ========== 伤害模块 ========== #
  伤害:
    只使用属性插件: true       # 若启用，只触发攻击不造成公式伤害
    真伤: false               # 是否无视护甲（true = 真实伤害）
    公式: "(random() * (20 - 10) + 10) + %player_level% * 0.5 + 1"  # 伤害计算公式
    浮动:
      上: 0.2                 # 伤害向上浮动比例
      下: 0.1                 # 伤害向下浮动比例
  范围:
    平面: 3                   # 水平攻击范围（半径）
    高度: 2                   # 垂直攻击范围
  数量: 1                     # 每次攻击目标数量（相同目标不会重复受伤）
```

### 伤害公式说明

伤害公式使用 [exp4j](https://github.com/fasseg/exp4j) 表达式引擎，支持：

- 基本数学运算：`+` `-` `*` `/` `%` `^`
- 内置函数：`random()` `sin()` `cos()` `sqrt()` `log()` 等
- **PlaceholderAPI 变量**：`%player_level%`、`%player_health%` 等

## 语言文件

语言文件位于 `plugins/LilisAutoKiller/lang.yml`，可自定义所有插件消息：

```yaml
prefix: "&f&l[&c&lLilisAK&f&l]&r "
messages:
  reload: "&f已重载配置"
  toggle: "&f已切换杀戮状态"
warn:
  no_perm: "&f你没有权限!"
  not_enabled: "&f杀戮系统未启用"
  cooldown: "&f杀戮切换正在冷却中, 剩余 &e{time}"
  timeout: "&f超过设定的使用时长, 已自动关闭"
  formula_error: "&f伤害公式错误, 已注销杀戮事件"
```

## 构建

### 环境要求

- JDK 8+
- Maven 3.x

### 编译命令

```bash
mvn clean package
```

生成的插件 jar 文件位于 `target/LilisAutoKiller-0.1.0-SNAPSHOT.jar`。

### 依赖仓库

| 仓库 | 地址 |
|------|------|
| SpigotMC | `https://hub.spigotmc.org/nexus/content/repositories/snapshots/` |
| Sonatype | `https://oss.sonatype.org/content/groups/public/` |
| PlaceholderAPI | `https://repo.extendedclip.com/content/repositories/placeholderapi/` |

## 安装与使用

1. 将 `LilisAutoKiller.jar` 放入服务器的 `plugins/` 目录
2. 确保已安装 **LilisLib**（必需）和 **PlaceholderAPI**（可选）
3. 重启服务器或执行 `/plugman load LilisAutoKiller`
4. 编辑 `plugins/LilisAutoKiller/config.yml` 配置文件
5. 使用 `/lk reload` 重载配置
6. 使用 `/lk toggle` 开启/关闭自动杀戮

## 技术架构

```
org.lozin.lilisautokiller
├── Main.java                  # 插件主类
├── player/PD.java             # 玩家数据管理
├── enums/DF.java              # 默认文件枚举
├── command_utils/
│   ├── commands/
│   │   ├── COMMAND.java       # 命令分发器
│   │   └── pack/
│   │       ├── C_Reload.java  # 重载命令
│   │       └── C_ToggleKiller.java  # 切换命令
│   └── tabs/
│       ├── TAB.java           # Tab补全分发器
│       └── pack/T_Top.java    # Tab补全实现
└── events/
    ├── EVENT.java             # 事件监听器（预留）
    └── pack/
        ├── auto_task/
        │   ├── AKTask.java    # 自动攻击任务核心
        │   └── AKTaskUtil.java # 任务调度工具
        └── particle/
            └── Beam.java      # 粒子光束特效
```

## 作者

- **LozinLilis** — QQ: 3531557655

## 开源协议

本项目为个人项目，保留所有权利。
