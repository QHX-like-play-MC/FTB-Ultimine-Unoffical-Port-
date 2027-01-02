# FTB Ultimine (Unofficial Port)

基于 [FTB Ultimine](https://github.com/FTBTeam/FTB-Ultimine)（原版 1.21.1）的 **Minecraft 26.4 / Fabric 非官方移植**，支持客户端与 Fabric 26.4 专用服务端。

按住连锁键即可一次性挖掘、收割或处理一片同类方块，并可通过左上角形状菜单切换多种连锁形状。

## 功能

- **连锁挖掘**：按住连锁键（默认 `~` / 反引号键，可在「控制 → FTB Ultimine」中修改）后挖掘方块，自动连锁处理相同/兼容方块。
- **6 种连锁形状**：无形状、小型通道、小型方形 (3x3)、大型通道 (3x3)、采矿通道、逃生通道。
  - 按住连锁键 + `Shift` 时，左上角显示形状上下文列表与滚动条；
  - 保持 `Shift` 并按鼠标滚轮或 `↑` / `↓` 切换形状；
  - 客户端配置 `require_sneak_for_menu` 设为 `false` 后可免按 `Shift` 直接切换，`shape_menu_context_lines` 控制上下显示的形状数量。
- **右键批量操作**：斧头剥皮/刮铜/除蜡、锄头耕地、锹平整地面、连锁收割作物（可在服务端配置中分别开关）。
- **服务端规则**：最大方块数、饥饿/经验消耗、冷却时间、工具需求、工具损坏保护、按标签合并方块等，服务端配置会在玩家进服时同步到客户端。
- **配置界面**：Cloth Config 界面 + ModMenu 入口，支持 `en_us`、`zh_cn`、`fr_fr`、`ko_kr`、`tr_tr` 五种语言。

## 安装

**客户端与服务端都必须安装：**

| 依赖 | 版本要求 |
| --- | --- |
| Minecraft | `26.4`（兼容 26.4.x） |
| Java | `>= 25` |
| Fabric Loader | `>= 0.20.1` |
| Fabric API | `>= 0.170.0+26.4.1` |
| Architectury API | `>= 23.3.7` |
| Cloth Config | `>= 26.4.173` |

**仅客户端可选：**

- ModMenu `>= 22.0.0`（其前置 Placeholder API `3.3.0+26.4` 会随 ModMenu 提供）

将构建出的 jar 放入 `mods` 目录即可。专用服务端同样可直接安装，客户端 GUI 与渲染代码不会在服务端加载。

## 使用

1. 按住 `~`（反引号）激活连锁破坏，此时左上角显示状态、当前形状与方块数。
2. 按住 `Shift` 展开左上角形状列表，用滚轮或 `↑` / `↓` 切换形状。
3. 游戏内配置命令（根命令为 `/ftbultimineunofficialport`）：
   - `/ftbultimineunofficialport config` — 选择客户端 / 服务端配置（服务端配置需管理员权限）
   - `/ftbultimineunofficialport clientconfig` — 客户端配置
   - `/ftbultimineunofficialport serverconfig` — 服务端配置（需管理员权限）
4. 配置文件：
   - 客户端：`config/ftb_ultimine_unofficial_port-client.json`
   - 服务端：`<世界目录>/serverconfig/ftb_ultimine_unofficial_port-server.json`

## 标签（Tags）

标签命名空间为 `ftbultimineunofficialport`：

### 物品标签

- `ftbultimineunofficialport:excluded_tools` — 主手中的这些物品不能触发连锁
- `ftbultimineunofficialport:excluded_tools/strict` — 主手或副手中的这些物品都不能触发连锁
- `ftbultimineunofficialport:included_tools` — 开启「需要工具」时，除可受损工具外额外允许的物品

### 方块标签

- `ftbultimineunofficialport:excluded_blocks` — 这些方块永远不会连锁
- `ftbultimineunofficialport:block_whitelist` — 若非空，则只允许连锁该标签中的方块
- `ftbultimineunofficialport:farmland_tillable` — 可用锄头连锁耕地（默认包含草方块与泥土）
- `ftbultimineunofficialport:shovel_flattenable` — 可用锹连锁平整（默认包含草方块与泥土）

## 与原版的主要差异

- 展平为单平台 Fabric 26.4 工程；Mod ID 为 `ftb_ultimine_unofficial_port`，包与资源命名空间为 `ftbultimineunofficialport`，版本 `2604.1.1`。
- 移除 FTB Library 与 FTB Ranks 依赖：配置改为 Gson JSON + Cloth Config，界面改为原生/Cloth Config 屏幕；事件与网络仍使用 Architectury API。
- 26.3 起移除了 `AxeItem` / `HoeItem` / `ShovelItem` 与旧渲染管线：斧头剥皮/刮铜/除蜡改由数据驱动 `DataComponents.BLOCK_TRANSFORMER` 处理，轮廓线使用 `LevelRenderEvents` + `submitShapeOutline`；26.4 中轮廓提交迁移到 `LevelRenderEvents.COLLECT_SUBMITS`。
- 26.4 权限与命令 API 适配：使用 `CommandPermissionLevels.LEVEL_GAMEMASTERS` 与 Fabric `PermissionPredicates.custom` 替代旧的 `Commands.LEVEL_GAMEMASTERS` / `CommandSourceStack::isPlayer`，冷却插值改用 `Math.clamp`。
- 客户端与服务端入口点分离，专用服务端不加载客户端按键、渲染与配置界面类。

## 构建

需要 JDK 25（路径可在 `gradle.properties` 中配置）：

```bash
./gradlew build      # 构建 jar 到 build/libs/
./gradlew runClient  # 启动开发客户端
./gradlew runServer  # 启动开发服务端
```

## 致谢

原作由 FTB Team 开发，仓库见 [FTBTeam/FTB-Ultimine](https://github.com/FTBTeam/FTB-Ultimine)。本仓库仅为非官方移植，原作版权归原作者所有（All Rights Reserved）。
