---
name: minecraft-mod-development
description: 在年声送福（Ring in Good Fortune）的 Minecraft Java 1.21.1 NeoForge 分支开发、维护或排查模组与资源。
---

# Minecraft 1.21.1 · NeoForge

- 基线为 Minecraft `1.21.1`、NeoForge `21.1.268`、JDK `21`、ModDevGradle `2.0.149` 和 Gradle Wrapper `9.2.1`。开工时核对 `gradle.properties`、`build.gradle` 和 wrapper 配置。[NeoForge 官方 MDK 固定 ZIP](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle/archive/82b1a8d55938b8209e09848c626e5b8d0f9caaf9.zip)
- 优先使用 `minecraft-modding`、`mc-mod-operations` 和 `minecraft-modder-neoforge` 技能。按 1.21.1 的注册、事件和资源格式实现，核对 `src/main/templates/META-INF/neoforge.mods.toml` 以及同版本实际依赖的签名。注册优先复用延迟注册，客户端类限定在客户端入口。
- 玩法状态由服务端负责。普通结构化资源与数据使用 DataGen。模型、动画、着色器、特效、贴图、音频及加载器与 Mixin 元数据可保留为手写资产。Java 类型通过 `import` 引入。
- 以本分支配置和同版本官方资料为准，保留无关改动。安装、联网下载、构建、DataGen、IDE 同步、运行游戏和发布按任务授权执行，分别记录静态检查、编译、数据和实机验证。

## 包、注册与资源标识

- 自动订阅按功能域放在 `events`，客户端入口放在 `events.client` 并限定 `Dist.CLIENT`。FML 4.0.45 按事件是否实现 `IModBusEvent` 选择总线，省略 `bus` 参数。同一物理端、总线与事件类型使用唯一入口，业务由入口委托。

- 按类型和运行边界组织包，再在类型包下按内容族分组，如 `common.block.firecracker` 和 `common.gameplay.firecracker.fuse`。按实际类创建包。双端可载入的类型放 `common`，客户端渲染、输入与表现放 `client`，服务端调度与结算入口放 `server`。公共类不得依赖客户端专用类型。
- `registry` 按注册类型集中声明 holder 和标签键，调用方直接引用相应注册项。每个独立注册项在自身声明处确定名称，避免通用 `NAME`、跨注册类型复用名称常量或重复别名。同一项的名称需要多处使用时，以注册回调提供的 ID 或 holder 的 ID 为准。块物品从块 holder 的 `getId()` 派生注册名，在注册 supplier 内延迟调用块 holder 的 `get()`。
- `RingInGoodFortune.MOD_ID` 是 Java 入口中唯一的模组命名空间常量。公共资源 ID 在 `common.resource` 按资源类型定义，由运行时消费者与 DataGen 共享。网络协议 ID 在对应载荷声明处独立定义，即使路径同名也遵循各自的兼容性约定。
- `data.ModDataGenerators` 集中注册生成器，按 `includeClient()` 和 `includeServer()` 保留两类开关。模型、语言和粒子资源生成器放 `data.client`，配方、战利品和标签生成器放 `data.server`。生成文件进入 `src/generated/resources`，生成缓存排除在资源集外。

## 编码与实现细节

- 优先使用普通 `final class` 替代 `record`（尤其是状态数据与网络载荷），保留字段与行为的后续扩展性。
- 需要网络同步的 `DataComponentType` 必须显式配置 `.networkSynchronized(...)` `StreamCodec`。
- 统一使用 `org.jetbrains.annotations.Nullable`，不与 `javax.annotation.Nullable` 混用。
- 方块与物品交互按实际是否产生状态变化返回结果，避免已处于目标状态时继续空摆手；带构造参数的方块需配套完整 `MapCodec`。
- DataGen 方块模型的 `element()` 须显式配置面映射（如 `.allFaces(...)` 或 `.face(...)`），避免生成缺少 `faces` 的不可见元素。
