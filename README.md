# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。`neo/26.1.2_dev` 从 `neo/1.21.1_dev` 移植鞭炮、烟花、引线、桶盆物理和节庆玩法。实体存档使用 `ValueInput` 与 `ValueOutput`，客户端按渲染状态提取数据后提交绘制。不同 Minecraft 版本之间不直接交换存档或网络数据。

## 开发环境

使用 JDK 25、NeoForge 26.1.2.130 和仓库自带的 Gradle Wrapper。模组 ID 为 `ring_in_good_fortune`，Java 根包和 Gradle 发布组均为 `top.ctnstudio.ringingoodfortune`。

在项目根目录运行 `.\gradlew.bat check` 检查编译、资源处理、Mixin 目标和独立调度及碰撞用例。GameTest 需另行运行。模型渲染需要 GeckoLib 5；未加载 Particle Storm 时改用原版粒子。依赖版本见[构建配置](build.gradle)。

在本分支运行 `.\gradlew.bat generateData` 生成结构化资源。`runData` 和 `runServerData` 分别输出到 `build/generated/client_data` 和 `build/generated/server_data`，两端成功后再复制到 `src/generated/resources`。物品定义位于 `assets/ring_in_good_fortune/items`，手工模型和动画位于 `src/main/resources/assets/ring_in_good_fortune/geckolib`。新增物品贴图后重新生成数据即可替换黑紫占位图。

## 许可

秦琼门画、尉迟恭门画贴图作者：壹無贰隨。

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。
