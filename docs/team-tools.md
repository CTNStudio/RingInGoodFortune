# 年声送福 · 团队工具与协作速查

## 按任务准备工具

成员从 Magpie Library 向自己的 AI 客户端启用所需 Skill 和 MCP。策划协作共用下文的腾讯文档入口；开发工具按当前分支选择。正式分支和同名 `_dev` 分支用同一套基线。具体版本、下载链接和资源目录见[本分支开发技能](../.agents/skills/minecraft-mod-development/SKILL.md)。

| 分支 | 开发工具与技能 | 第一次核对什么 |
|---|---|---|
| `neo/1.21.1`、`neo/26.1.2` | IDEA + IDEA MCP、仓库内 Gradle Wrapper；`minecraft-modder-neoforge`、`mc-mod-operations` | 分别使用 JDK 21、25。在 IDEA MCP 指定当前工程路径，用 `ide_read_file_snapshot` 读取本分支的 `gradle.properties`。 |
| `forge/1.20.1` | IDEA + IDEA MCP、Gradle Wrapper、JDK 17；`minecraft-modding` 的 Forge 1.20.1 指南 | 核对 ForgeGradle、`mods.toml` 和实际依赖。Java 诊断走 IDEA 的 `get_file_problems`。 |
| `bedrock/international` | `minecraft-bedrock-development` 国际版指南、行为包／资源包、目标版本的稳定 Script API | 明确目标是客户端、BDS 还是 Realms；有包时核对两类 `manifest.json`、模块依赖和游戏版本。 |
| `bedrock/netease` | `minecraft-bedrock-development` 网易版指南、Windows MC Studio、中国版 ModSDK | 核对中国版客户端、SDK 版本及客户端／服务端 ModAPI；登录与提审使用成员自己的开发者账号。 |

## 腾讯文档接入

- 从[腾讯文档官方发布页](https://docs.qq.com/scenario/open-claw.html?nlc=1)取得 `tencent-docs` Skill，在 Magpie Library 登记后分配给自己的客户端。团队已核过的版本为 `1.0.42`。Skill 提供操作说明，在线调用还需要远程 MCP。
- 登记名用 `tencent-docs`，传输选 Streamable HTTP，地址用 `https://docs.qq.com/openapi/mcp`。每人从[MCP 管理页](https://docs.qq.com/open/auth/mcp.html)取得自己的 Token，保存在本机用户环境变量 `TENCENT_DOCS_TOKEN`。认证头 `Authorization` 使用变量的原值。聊天、仓库和团队共享配置只记录变量名。
- 若 Magpie 已向客户端分发带认证头的同名服务，直接复用。通过 Codex 本机配置接入时，可在用户级 `config.toml` 添加或补全下列字段；同名段只保留一个。

```toml
[mcp_servers.tencent-docs]
url = "https://docs.qq.com/openapi/mcp"
env_http_headers = { Authorization = "TENCENT_DOCS_TOKEN" }
```

- 重启客户端后，用 `codex mcp get tencent-docs` 核对配置，再用 `get_user_info` 验证登录，仅报告成功与否。读取团队表还需要该账号的表格权限。若能登录却读不到表，向表格所有者申请对应访问权限。
- 智能表格和文件管理用通用入口。操作 Word、Excel、幻灯片、收集表时，按官方 Skill 对应章节选专项 MCP；官方个人版端点分别是 `https://docs.qq.com/api/v6/doc/mcp`、`https://docs.qq.com/api/v6/sheet/mcp`、`https://docs.qq.com/api/v6/slide/mcp`、`https://docs.qq.com/api/v6/form/mcp`。

## 策划表操作

打开[项目策划表](https://docs.qq.com/smartsheet/DVFVTV0d6bXRGc0tW?tab=HWnQY1&viewId=vabcde)后，先用 `smartsheet_list_views` 核对链接里的工作表和视图。当前工作表 ID：「策划」`HWnQY1`、「配方」`配方`、「物品」`9PssBL`、「方块」`C0P86B`、「实体」`pan2fN`、「进度成就」`bSDLMk`、「待验收」`VwvcLs`、「阶段」`WNxe5V`、「资源」`资源`；各表默认视图均为 `vabcde`。工作表 ID 可能变动，以 `smartsheet_list_tables` 返回为准。带同一个 `view_id` 调用 `smartsheet_list_fields`、`smartsheet_list_records`，按任务名称定位并取得 `record_id`。

- **优先更新原则**：凡涉及玩法、物品、方块、实体、配方或进度的新增与变更，必须优先同步更新腾讯文档项目策划表及对应副表（含「策划」「物品」「方块」「实体」「配方」「进度成就」等）。
- **分工**：「程序负责」「美工负责」是人员列，从成员选择器选人；用 API 填写时先核对当前工具是否支持成员值。任务描述写在「程序处理」「美术处理」。
- **更新**：按授权用 `smartsheet_update_records` 更新已有记录的目标字段，再回读该行。完成情况写在「程序」「美术」复选框，版本进度只填对应平台列。其他成员的负责人、勾选和进度保留。

## 开发与验收

- Java 三版本的增量编译、指定进度校验、隔离游戏测试、移植补丁与腾讯文档批处理见[跨版本工作流](../.agents/skills/minecraft-mod-development/workflow.md)。只选与本次变更有关的任务，不把完整验收当作默认步骤。
- **Java 资源**：语言、标签、配方、战利品表、进度和槽位等结构化数据通过本分支的 DataGen 生成。模型、动画、着色器、特效、贴图、音频及加载器／Mixin 元数据按分支技能处理。基岩版按该平台的包格式验收。
- **代码与联机**：Java 类型用 `import` 引入。服务端决定玩法结果，客户端消费已确认的状态并渲染表现。Java 静态检查指向对应工程的 IDEA MCP；遇到同名项目，先核对工程路径和当前文件快照。
- **验证与交付**：分别记录静态检查、编译、DataGen／包体导入、实机行为及视觉验收。只要求编译时运行编译任务；游戏问题看对应运行场景的完整日志。视觉效果用预览或实机素材交需求方验收。提交仅含本轮文件，使用仓库相对路径。
