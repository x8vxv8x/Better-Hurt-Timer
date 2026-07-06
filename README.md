# Better Hurt Timer

Better Hurt Timer 是面向 Minecraft 1.12.2 冒险整合包的战斗模组。普通怪物没有针对玩家伤害的受击无敌帧；环境和其他生物造成的伤害仍共享一个保护窗口。玩家自身的受击保护可以单独配置。

## 伤害如何结算

- **玩家攻击普通怪物**：模组通过 `DamageSource.getTrueSource()` 判断伤害是否来自玩家。玩家射出的箭、释放的法术，只要正确记录了玩家来源，就能绕过无敌帧。命中不会刷新怪物已有的非玩家保护窗口，也不会改变用于计算伤害差额的基准。护甲、盾牌和生物自身的免疫仍然生效。
- **非玩家伤害命中普通怪物**：岩浆、怪物攻击等来源共享同一窗口。窗口内，相同或更低的伤害不再扣血，更高的伤害只结算差额。不再按伤害来源分别计时，旧版的逐来源配置表也不再使用。
- **双持与横扫**：主副手分别按各自武器的攻击间隔限速。两手都就绪时，可以在同一 tick 各攻击一次；一次横扫不会按命中目标数重复扣冷却。普通怪和黑名单生物分别按各自规则结算。如果主目标拒伤导致武器没有触发横扫，模组不会补发横扫。

## 配置

近战、副手、受击、击退和客户端显示设置统一保存在 `config/betterhurttimer.cfg`，各项用途见文件中的中文注释。

配置文件为 `betterhurttimer.cfg`。时长均按**有效保护 tick 数**填写，无需再加原版无敌帧的判定门槛。

| 配置项 | 作用 |
| --- | --- |
| `damageFrames.nonDirectDamageResistantTime` | 普通怪受到非玩家伤害后的保护时长。默认 `10`；`0` 关闭保护；`-1` 使用该实体原有的时长。 |
| `damageFrames.hurtResistantTimePlayer` | 玩家受击保护时长，也是盾牌两次扣耐久的最短间隔。分别计时，默认 `10` tick；`0` 关闭两项保护。 |
| `damageFrames.entityBlacklist` | 保留原有受击逻辑的生物列表。填写完整的实体注册名，例如 `minecraft:wither`。 |

**旧配置迁移**：若旧玩家值为 `-1`，升级前把旧 `hurtResistantTime` 的数值填入 `hurtResistantTimePlayer`。旧 `shieldResistantTime` 不再读取。早期版本为了获得 10 tick 保护而填的 `20` 应改回 `10`。

## 整合包验收

1. 选一只未列入黑名单、无护甲且能承受全部伤害的生物。在同一保护窗口内依次造成 4 点非玩家伤害、20 点玩家伤害、6 点非玩家伤害。最后一击应只扣 **2 点**：中间的玩家攻击没有覆盖最初的 4 点基准。
2. 分别用玩家和怪物射出的箭测试：玩家箭应绕过普通怪已有的窗口，怪物箭应受该窗口限制。再对黑名单生物测试，确认它仍按自身规则受击。
3. 让一次横扫覆盖普通怪和黑名单生物，交换两者作为主目标的位置，分别确认武器是否触发横扫，以及每个被命中目标的扣血情况。

## 开发环境

项目基于 MIT 许可的 TemplateDevEnv 模板，支持 Coremod 和 Mixin。工具链为 Java 25、Gradle 9.6.1、[RetroFuturaGradle 2.0.2](https://github.com/GTNewHorizons/RetroFuturaGradle) 和 Forge 14.23.5.2847。Kotlin 版本的模板见 [TemplateDevEnvKt](https://github.com/CleanroomMC/TemplateDevEnvKt)。

1. 克隆本仓库并在 IntelliJ IDEA 中打开。如需从模板另建项目，可先在模板仓库选择 `Use this template`。
2. 同步前，在 `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM` 中选择 Java 25。
3. 选择 `Load Gradle Project`。如果没有提示，右键 `build.gradle`，选择 `Link Gradle Project`，然后在 Gradle 面板中点击 `Refresh All`。
4. 在 Gradle 面板运行 `runClient` 或 `runServer`，也可选择自动导入的运行配置，例如 `1. Run Client`。

依赖配置及注释见 [dependencies.gradle](gradle/scripts/dependencies.gradle)，发布配置见 [publishing.gradle](gradle/scripts/publishing.gradle)。在 IDEA 中编写 Mixin 时，可使用[适配 RetroFuturaGradle 的 MinecraftDev 插件](https://github.com/eigenraven/MinecraftDev/releases)。
### 内置交互距离

客户端和服务器均使用内置的 ReachFix 距离规则，请勿同时安装独立 ReachFix。`betterhurttimer.cfg` 的 `reach` 分类分别设置实体距离（生存 `3`、创造 `3.5`）和方块距离（生存 `4.5`、创造 `5`），以服务端配置为准。`forceInteractionInsideVehicles` 控制视点位于同一骑乘关系实体内部时能否选中它。

主副手共享准星目标，不接管主手左键。旧版 `Longer Attack`、`Wider Attack`、`Wider Attack Width` 不再生效；不包含 Spartan Weaponry 专用兼容。
