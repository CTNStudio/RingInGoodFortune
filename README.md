# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。`neo/26.1.2_dev` 从 `neo/1.21.1_dev` 移植鞭炮、烟花、引线、桶盆物理和节庆玩法。实体存档使用 `ValueInput` 与 `ValueOutput`，客户端按渲染状态提取数据后提交绘制。不同 Minecraft 版本之间不直接交换存档或网络数据。

## 陶罐与玻璃

爆竹可右键放入饰纹陶罐，也可从上方扔进罐口。已点燃的爆竹保留引信时间。罐内或附近爆炸可打碎陶罐、玻璃和玻璃板，陶罐碎片和未消耗的内容物按原版掉落。

## 鞭炮碎纸与扫把

鞭炮、擦炮和挂鞭在陆上炸响时，红纸屑会翻滚飘落，落在地面、台阶或地毯上。附近再次爆响能把纸屑掀起。纸屑从首次落地起保留一分钟（1200 游戏刻），再次飘起沿用原来的消失时间。接触火、灵魂火或熔岩时，纸屑会提前消失。

在工作台的上两行各放一根居中的木棍，底行放满三个小麦，合成一把扫把。主手或副手拿着扫把，对准地面按使用键，即可扫掉落点周围 1.5 格的地面纸屑。纸屑与清扫效果由各自的客户端显示，切换世界时清空。粒子设置为「最少」时跳过碎纸效果。

## 开发环境

使用 JDK 25、NeoForge 26.1.2.130 和仓库自带的 Gradle Wrapper。模组 ID 为 `ring_in_good_fortune`，Java 根包和 Gradle 发布组均为 `top.ctnstudio.ringingoodfortune`。

在项目根目录运行 `.\gradlew.bat check` 检查编译、资源处理、Mixin 目标和独立调度及碰撞用例。GameTest 需另行运行。模型渲染需要 GeckoLib 5；未加载 Particle Storm 时改用原版粒子。依赖版本见[构建配置](build.gradle)。

在本分支运行 `.\gradlew.bat generateData` 生成结构化资源。`runData` 和 `runServerData` 分别输出到 `build/generated/client_data` 和 `build/generated/server_data`，两端成功后再复制到 `src/generated/resources`。物品定义位于 `assets/ring_in_good_fortune/items`，手工模型和动画位于 `src/main/resources/assets/ring_in_good_fortune/geckolib`。新增物品贴图后重新生成数据即可替换黑紫占位图。

## 许可

秦琼门画、尉迟恭门画贴图作者：壹無贰隨。

金元宝、铜钱物品图标署名：壹無贰隨,星零大队长。现用的金元宝、铜钱和铁盆物品图标由星零大队长绘制。

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。
