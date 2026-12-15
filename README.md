# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。`forge/1.20.1_dev` 从 `neo/1.21.1_dev` 移植鞭炮、烟花、引线、桶盆物理和节庆玩法。物品状态用 1.20.1 的 NBT 保存，客户端效果通过 Forge SimpleChannel 同步。不同 Minecraft 版本之间不直接交换存档或网络数据。

## 陶罐与玻璃

当前版本（1.20.1）的饰纹陶罐没有储物槽，不支持投放收纳或罐内计时。附近的爆竹爆炸可打碎陶罐、玻璃和玻璃板。陶罐按本版本原版碎片掉落表结算。

## 鞭炮碎纸与扫把

鞭炮、擦炮和挂鞭在陆上炸响时，红纸屑会翻滚飘落，落在地面、台阶或地毯上。附近再次爆响能把纸屑掀起。纸屑从首次落地起保留一分钟（1200 游戏刻），再次飘起沿用原来的消失时间。接触火、灵魂火或熔岩时，纸屑会提前消失。

在工作台的上两行各放一根居中的木棍，底行放满三个小麦，合成一把扫把。主手或副手拿着扫把，对准地面按使用键，即可扫掉落点周围 1.5 格的地面纸屑。纸屑与清扫效果由各自的客户端显示，切换世界时清空。粒子设置为「最少」时跳过碎纸效果。

## 开发环境

使用 JDK 17、Minecraft Forge 47.4.29 和仓库自带的 Gradle Wrapper。模组 ID 为 `ring_in_good_fortune`，Java 根包和 Gradle 发布组均为 `top.ctnstudio.ringingoodfortune`。

在项目根目录运行 `.\gradlew.bat check` 检查编译、资源处理、Mixin 目标和独立调度及碰撞用例。GameTest 需另行运行。模型渲染需要 GeckoLib；未加载 Particle Storm 时改用原版粒子。依赖版本见[构建配置](build.gradle)。

结构化资源以 1.21.1 的 DataGen 为源。在该版本运行 `preparePortResources`，核对输出的 `1.20.1` 目录后同步到本分支 `src/generated/resources`。本分支可以独立构建。鞭炮掉落由 `FirecrackerBlock.getDrops` 恢复引信和防水状态，烟花掉落表使用 `copy_nbt`。

## 许可

秦琼门画、尉迟恭门画贴图作者：壹無贰隨。

金元宝、铜钱物品图标署名：壹無贰隨,星零大队长。现用的金元宝、铜钱和铁盆物品图标由星零大队长绘制。

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。
