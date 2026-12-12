---
name: jira-to-test-case
description: 从需求（Jira / 需求链接）拉取信息来设计功能测试用例并发布到 Confluence - 本 skill 区分两种测试目标 `app` / `cms`（由 test_target 按优先级决定：上游 Agent > 用户 > test_case_memory.yaml）；app（iOS）与 cms 两条线都已完整可用。app 目标：检查页面元素知识库时，先读 Page Map & Inventory 导航页定位需要的页面，再进 page_doc 中对应页面看细节；用例覆盖 data/function/UI/regression 四类测试点，发布到 test_case 文件夹（`iOS Test Case - ...`）；cms 目标：先读 CMS Module Map 导航页定位模块，再进 cms_page 中对应模块文档看字段/XPath/对话框；用例使用固定的 10 列 UAT 表头（Case ID / Module / Function Point / Preconditions / Test Steps / Expected Result / Pass/Fail / Tester / Test Date / Notes），步骤按用户操作视角编号书写，发布到 cms_case 文件夹（`CMS Test Case - ...`）；发布 CMS 用例页面后，主动询问用户是否会提供一个空白 Jira Story，以便为每条用例建一个 `Test` 工单（GCD-469 格式），与表格行一一对应；知识库中找不到时，用 Confluence MCP 全局搜索、结合已有用例，综合推断本次变更影响的前后端范围与历史缺陷。生成用例前要先过「需求澄清门禁」：分析需求后先列出涉及的目标页面/模块并询问是否漏了其他受影响页面/模块，然后逐步（一组一组）追问模糊点，澄清完毕即停止追问再产出用例。默认一个需求产出一个 Confluence 页面，但用户可能一次给多个需求链接 - 这种情况下，把所有需求拉取完后主动询问（用 `AskQuestion` 对话框）是合并成一个 Confluence 页面还是每个需求一个页面；若合并，单个页面标题带上所有 Key（`iOS/CMS Test Case - <KEY_A> + <KEY_B> <collection name>`），按 Key 的完整组合去重，并为每个需求按顺序铺一个完整的精简「五节」区块（共享的顶部可追溯信息，可选的尾部跨需求集成章节）。绝不把单个需求拆成父框架页 + 子用例页，也不产出单独的覆盖矩阵/自检/缺口文档；页面精简为可追溯信息 + 五节（需求概览 / 变更点与范围分析 / 依赖与假设 / 历史缺陷与回归 / 功能测试用例清单）；用例包含测试标题/优先级/测试步骤（精确到点哪个按钮、选什么、输入什么）/预期结果/测试结果，不确定项与页面事实缺口统一收进「依赖与假设」或用例的「备注」列并写明原因。当用户给出 Jira Issue Key（例如 CNAPP-611）、需求链接，或要求「总结需求、分析范围、设计功能测试用例、产出用例大纲」时使用。产物以 Confluence 页面形式发布（app->test_case，cms->cms_case），不再在本地持久化；本 skill 只做「用例设计」，不生成 feature/伪代码/脚本（落地交给 ai-test-agent 的 authoring->to-script->debug 主线）。⛔ 发布硬约束：必须通过 Confluence MCP（createConfluencePage/updateConfluencePage）直接写页面；严禁创建本地 HTML 正文文件或 Python/Shell 发布脚本，也严禁硬编码 token 自建 REST 调用。
---

# jira-to-test-case：需求 -> 需求大纲 + 功能测试用例

本 skill 是一条**独立的「测试用例设计」主线**。
它从需求源（**Jira MCP** `Atlassian-MCP-Server`，或用户提供的**需求链接**）读取一个新需求，
**检查页面元素知识库时，先读 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 定位需要的页面，再进 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 下对应的页面看具体元素**（用户直接给了页面链接时优先用链接）；
**如果知识库里找不到**，就用 **Confluence MCP 全局搜索**找相关页面与功能内容；
然后结合**已有用例**（Android / iOS `features/`），综合推断本次变更涉及的**前端 / 后端范围**与**历史缺陷风险**，
产出一份可评审的**「需求大纲 + 功能测试用例」**文档，**以 Confluence 页面形式发布到 [test_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261314672/test_case)**，作为后续自动化落地的输入。

> **本 skill 的边界（重要）**：它只做**测试用例设计** - 需求总结、范围分析、风险/回归识别、测试点拆解、用例清单。
> 它**不生成** `feature` / 伪代码 / pytest 脚本。落地成可执行脚本由 `ai-test-agent` 的主线接手
> （`test-case-authoring` -> `test-case-to-script` -> `test-debug-script`）。
> 本 skill 处于那条主线的**「用例设计」上游阶段**。

> ⛔ **Confluence 内容语言约束（硬性，不可跳过）**：向 [test_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261314672/test_case) 发布/更新用例文档时，**本 skill 生成的所有内容必须用英文** - 包括页面标题、需求概览、章节标题、表头、测试用例（测试标题 / 前置条件 / 测试步骤 / 预期结果 / 备注列）、变更点与范围分析、依赖与假设、历史缺陷与回归说明。唯一例外：从需求 / 页面事实中**原样引用的既有事实**（Jira Key、页面元素文档中采集到的控件原始 `name`/`label`/`value`、需求文本中的专有名词/字段名等）**原样保留、不翻译**，以便与 page_doc 元素文档、Page Object、Jira 需求对齐。即「本 skill 自己写的用例叙述用英文，而引用的既有事实文本保持原样」。（CMS 目标小节遵守同样的约束。）

## 启动行为（调用时执行，最高优先级）

**本 skill 一被调用，就作为「用例设计」编排者自行驱动整个流程，不需要外部 Agent。**

- **第 0 步（最高优先级）- 测试目标路由门禁（app / cms）**：本 skill 是**项目中唯一需要区分 `app` / `cms` 两种测试目标的 skill**（其他 skill 都是纯 app 主线）。开始之前先确定本次用例设计的测试目标：决策来源优先级 = **上游 Agent 传入 > 用户明确说明 > `.cursor/profiles/test_case_memory.yaml` 顶部的 `test_target` 字段（默认）**；当来源缺失/冲突、无法判定时，**先询问用户「本次测试目标是 App 还是 CMS？」再继续**。
  - **判定为 `app`**：走**下面全部现有流程**（MCP 自检 -> 索要需求链接 -> 页面事实搜索（先导航页 -> 再 page_doc）-> 需求澄清门禁 -> 生成 iOS 用例 -> 发布到 Confluence test_case）。**本文件的所有章节当前都是面向 app（iOS）测试目标的内容。**
  - **判定为 `cms`**：进入下文「**CMS 测试目标**」小节中的专用流程（**完整可用，与 app 对称**）：MCP 自检 -> 索要需求链接 -> CMS 模块事实搜索（先读 CMS Module Map 导航页 -> 再进 cms_page 模块文档看字段/XPath/对话框）-> 需求澄清门禁（模块清单 + 逐步追问）-> 读 CMS 用例本体规范框架页（pageId `4283007007`）-> 生成 CMS 用例（**用例清单表严格使用固定的 10 列 UAT 表头：Case ID / Module / Function Point / Preconditions / Test Steps / Expected Result / Pass/Fail / Tester / Test Date / Notes；Test Steps 按用户操作视角书写、编号、不含 XPath**，精简五节）-> 直接发布到 cms_case（无发布前确认暂停）-> **发布后主动询问（对话框）用户是否会提供一个空白 Jira Story，以便为每条用例建一个 `Test` 工单（GCD-469 格式），与表格行一一对应**。**全程使用 CMS 的 cms_page 事实源、`CMS Test Case - ...` 命名与 cms_case 发布位置；不要套用 app（iOS）的 page_doc/test_case/命名。**
- **第 1 步**（测试目标确定为 app 之后）永远是：读本文件（SKILL.md）+ `.cursor/profiles/test_case_memory.yaml`（步骤拆解习惯），然后按「入口识别」判断用户输入。
- **MCP 自检（硬前置）**：用 `GetDynamicTools` 确认 `Atlassian-MCP-Server`（Jira + Confluence）可用（**必需**；不可用就停下来引导配置 `.cursor/mcp.json`，不要编造需求）；探测 `figma`、`marriott-github` 是否可用，并按可用性降级/标注（明确声明缺失的来源，不要编造设计/代码信息）。
- **主动索要需求链接**：进入本 skill 后，**如果用户没给需求链接/Jira Key，立刻询问** - 「请提供本需求的链接或 Jira Issue Key（如有相关 Confluence 页面链接也一并提供）」。拿到链接后按「工作流」继续。
- **多个需求链接 -> 合并或拆分门禁（新增，给了多个需求时不可跳过）**：当用户**一次提供了多于一个需求链接 / Jira Key**（例如 `CNAPP-383` 与 `CNAPP-5664`，或若干需求链接）时，**在把它们全部拉取完之后**（对每个需求分别做需求拉取 + 页面/模块事实搜索），且**在生成用例之前**，**用 `AskQuestion` 对话框询问用户**：*「你给了 N 个需求 - 是把它们合并成一个 Confluence 页面，还是每个需求一个页面？」*（选项：「合并成一个页面（推荐）」/「每个需求一个页面」/ 让用户自行指定分组）。**按用户的回答决定输出形态；绝不默默选定，也绝不默默丢掉任何一个给出的需求。** 合并页的命名 / 去重 / 结构规则见下文「多个需求 -> 一个合并页面」。如果用户选了「每个需求一个页面」，就对每个需求各跑一遍正常的单需求流程（各自一个页面、各自的 `<JIRA_KEY>` 标题、各自去重）。
- **需求澄清门禁（生成用例前，不可跳过）**：完成需求分析与范围/页面事实搜索后，**不要直接生成用例** - 先向用户输出一份「本次涉及的页面」清单，**询问是否漏了其他受影响页面**；然后对需求中模糊/含糊的点**逐步（一组一组）追问**；**所有关键模糊点澄清完毕就停止追问**并开始产出用例（见「需求澄清门禁」章节）。
- **直接发布（发布前确认门禁已移除）**：用例内容组织好后**直接发布到 Confluence**（app->test_case / cms->cms_case），**不再停下来等用户逐条确认**。`<to be confirmed>`、「⚠️ 需研发确认」、「待采集」这类不确定项照常落进「第三节 依赖与假设」或用例的「备注」列，随页面一起发布；发布后把页面链接返回给用户，需要改动时再迭代。（**注意**：生成用例**之前**的「需求澄清门禁」仍然保留且不可跳过 - 先澄清、后发布，中间不设确认暂停。）
- **落地交接（不越界）**：发布后，如果这些用例要落地成可执行脚本，**交给 `ai-test-agent` 的主线** - 本 skill **不自己生成** feature/脚本。需要时提示用户「切换到 `ai-test-agent` 或调用 `test-case-authoring` 落地」。
- ⛔ **发布方式（硬约束，不可绕过）**：发布/更新用例文档**只能**用 `Atlassian-MCP-Server` 的 `createConfluencePage` / `updateConfluencePage` 直接写入 Confluence；**严禁**创建本地 HTML 正文文件、Python/Shell 发布脚本，或任何「先写文件 + 脚本 POST/PUT REST」的中转，**严禁**硬编码 email/API token 自建 REST 调用（见「命名与发布约定」顶部的硬约束块）。

## 命名与发布约定（产物只发布到 Confluence，不在本地持久化）

> ⛔ **发布实现约束（硬性 - app 与 cms 都适用 - 不可跳过）**：生成/发布用例文档**必须通过 `Atlassian-MCP-Server` 的 Confluence 工具（`createConfluencePage` / `updateConfluencePage`）一次性把正文直接写进 Confluence 页面**。
> - **禁止**在本地仓库（包括 `.confluence_update/` 这类任何目录）创建 **HTML 正文文件**（例如 `*_body.html`）、**Python/Shell 发布脚本**（例如 `publish_*.py`、`*_update_*.py`），或任何「先写文件、再用脚本 POST/PUT 到 Confluence REST API」的中转。
> - **禁止**在脚本或文件中硬编码 Atlassian email / API token 等凭证；发布一律走 MCP 既有的授权，不自建 REST 调用。
> - 正文直接作为 `body` 参数传给 MCP 工具（`contentFormat: html`；app 侧可按需用 storage）；格式参考可先用 `getContentFormatGuide`。正文很大时，**在模型侧紧凑组织好并一次性提交**，不要退化成本地文件 + 脚本。
> - 如果因内容过大/格式问题导致 MCP 写入失败：**停下来说明**，与用户确认精简/分页策略，仍然通过 MCP 写入；**不要**改用本地 HTML/脚本的绕路方案。
> - ⛔ **去重防重页（硬性）**：**建页之前必须在目标文件夹内按 `<JIRA_KEY>`（没有 Key 时按需求短名）去重** - 用 `searchConfluenceUsingCql`（`title ~ "<JIRA_KEY>"`）或 `getConfluencePageDescendants` 列出目标文件夹的子页；**一旦命中已有页面，一律用 `updateConfluencePage` 覆盖那个页面，绝不用 `createConfluencePage` 新建**。只有确认不存在同 Key/同名页面时才可以新建。**严禁**产出带 `(2)`/`(copy)` 这类后缀的重复页面；如果因中断/异常误建了重复页，在同一流程内收敛到唯一的正式页面（把正式内容更新到其中一个，另一个标记废弃并提示用户手动删除），不要留多个页面并存。
>   - ⛔ **多需求合并页的去重（当多个需求被合并到一个页面时）**：按**所有贡献 Key 的完整组合**去重，而不是只按其中一个 - 在目标文件夹中搜索标题包含**全部**被合并 Key 的页面（例如 `title ~ "CNAPP-383" AND title ~ "CNAPP-5664"`，或列出文件夹子页并匹配带齐所有 Key 的页面）。如果已存在正好是这个组合的页面 -> `updateConfluencePage` 覆盖它；如果只存在一个**子集**（例如之前为其中某个 Key 建的单需求页，或 Key 更少的旧合并页），**询问用户**是 (a) 把那个页面更新/扩展成新的合并页，还是 (b) 新建合并页并保留旧页 - 不要盲目新建一个近似重复的页面。只有在没有任何页面带这个 Key 组合时才新建合并页。
> - 发布/更新前后都用页面链接确认它落在**唯一**的正式页面上。
> - ⛔ **发布后立即读回校验（硬性 - 省掉盲等）**：每次 `createConfluencePage`/`updateConfluencePage` 返回后，**立刻**用返回的 `id` 做一次 `getConfluencePage`（或用 `searchConfluenceUsingCql` 按 `title ~ "<JIRA_KEY>"`）确认页面真的存在、`status=current`、`parentId` 等于目标文件夹 - **以 Confluence 中的事实为数据源判断「发布是否成功」，而不是只看工具调用有没有报错**。校验通过才算发布完成，然后把链接返回给用户。
> - ⛔ **中断/异常后先查数据源，再决定是否重试（硬性 - 避免无谓等待）**：如果发布流程被中断（例如 `Task was interrupted`、超时、黑盒子 agent 没有返回、工具报错但不确定有没有写进去），**第一反应不是盲目重跑/重建**，而是**先用 `searchConfluenceUsingCql`（`title ~ "<JIRA_KEY>"`）或 `getConfluencePageDescendants` 列出目标文件夹，直接查 Confluence 里页面是否已经存在**（一次查询只要几百毫秒）。
>   - 存在且内容完整（`status=current`、有用例清单）-> **直接判定完成**，把链接返回给用户，**不要重跑、不要重建**。
>   - 存在但不完整 / 是个空草稿 -> 用 `updateConfluencePage`（带 `parentId`）补齐，**不要新建**。
>   - 确认不存在 -> 才重新 `createConfluencePage`。
>   - ⚠️ 尤其是本 skill 被**子 agent 黑盒执行（例如 `ai-test-agent`）**时：被中断的子 agent 只会返回「任务已中断」**而不带中间产出**，而页面可能已经写好了 - **上游主 agent 必须先查 Confluence 数据源确认，不要因为「子 agent 没返回成功」就判定失败并重开任务，造成长时间无谓等待。**
> - ⛔ **发布位置（硬性 - 必须落在目标文件夹内）**：用例页面**必须直接挂在目标文件夹下** - app 用例 `parentId` = test_case 文件夹 `4261314672`，cms 用例 `parentId` = cms_case 文件夹 `4282613845`；**不要**把它挂到空间「Overview」/ 个人空间根（例如 `4005004441`）或别的页面下。
>   - `createConfluencePage` 时**必须显式传 `parentId`** 指向对应文件夹；建完后**用 `getConfluencePage` 读回校验 `parentId` 等于目标文件夹**，不对就立刻用带正确 `parentId` 的 `updateConfluencePage` 纠正。
>   - ⚠️ **`updateConfluencePage` 的 parent 陷阱**：更新正文时**不带 `parentId`**，某些情况下页面会被移出文件夹到空间根 - 所以**每次 `updateConfluencePage` 都必须显式带上 `parentId`（指向目标文件夹）**，更新后读回确认它还在文件夹里；被移出就立刻移回。
> - **⭐ 对大页面做局部更新时优先用「增量编辑」而不是整页替换（避免发布变慢）**：当用户要求**在已有用例页上做小改动**时（例如改几条用例、追加一两行、回填某一列），**不要**用 `updateConfluencePage` 把一个**又大又含表格/panel 宏**的用例页整个正文重发 - 大 payload 会把工具调用参数撑爆，极慢甚至卡死/超时。改用**细粒度编辑**（`updateConfluenceContent` 的局部编辑：只提交「改一行 / 给表格追加一行 / 在某处追加一段」的最小改动），payload 极小，一次写入即成。**首次整页创建**（某需求的第一次完整用例生成）仍用 `createConfluencePage`/整页写入；只有后续的局部迭代才走增量编辑。无论哪种方式，上述关于去重、`parentId` 校验、读回校验的硬约束仍然适用。

**产物位置**：Confluence 的 [test_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261314672/test_case)（folderId `4261314672`、`spaceId 4005003910`、`cloudId 627b9bb1-1899-4ff6-bc6e-066cf136a066`，与页面事实所用的 `page_doc` 文件夹同一空间），**一个需求产出一个 Confluence 页面**。**不再有本地的 `doc/<JIRA_KEY>.md`**，也不要任何本地 HTML 正文或发布脚本（见上面的硬约束）。

**必须参考的用例本体规范页（生成前先读）**：test_case 文件夹下的 **`iOS 测试用例本体规范 (四类测试点/字段/步骤)`**（pageId `4260331973`，[链接](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4260331973)）。**每次生成用例前都用 `getConfluencePage` 读一遍**，并严格按其四类测试点、用例清单字段列与测试步骤书写要求产出每条用例。那个页面只管「单条用例怎么写」；**精简的整页结构（可追溯信息 + 五节）、命名约定与发布方式由本 skill 定义**（见下文「整页用例结构」与本节）。

**页面命名约定（必须遵守，与现有 page_doc 的 "iOS Page Elements - <Page Name> (<slug>)" 英文命名风格对齐）**：

- 有 Jira Key：**`iOS Test Case - <JIRA_KEY> <short requirement name>`**，例如 `iOS Test Case - CNAPP-611 Guest Info Field Optionality`。
- 只有需求链接、没有 Jira Key：**`iOS Test Case - <short requirement name>`**（`<short requirement name>` 取需求链接标题/摘要中的简短短语）。
- **多需求合并页**（用户选择把多个需求合并成一个页面时）：**`iOS Test Case - <KEY_A> + <KEY_B>[ + <KEY_C> ...] <collection name>`**，例如 `iOS Test Case - CNAPP-383 + CNAPP-5664 Full Login Flow`。用 ` + ` 连接列出**全部** Key（保留在标题里，使每个贡献需求都可被搜索/去重），后面跟一个描述共同主题的简短**英文** `<collection name>`（用户给了就用用户的，否则综合出一个覆盖这些合并需求的简短短语）。如果某些贡献需求没有 Key（只有链接），就把存在的 Key 列出，把没有 Key 的那些折进 `<collection name>`。
- ⛔ **整个标题必须用英文**（前缀 + `<short requirement name>`）；唯一原样保留的是 Jira Key 与不可避免的专有名词 / 产品名。`<short requirement name>` 是 Jira `summary` 或需求标题的英文精炼版（去掉多余前后缀，控制在一行）；`<JIRA_KEY>` 保留在标题中以便搜索与去重。

**发布方式（用 `Atlassian-MCP-Server` 的 Confluence 工具）**：

1. 先在 test_case 文件夹中按标题去重（`getConfluencePageDescendants` 列出文件夹子页 / `searchConfluenceUsingCql` 按 `<JIRA_KEY>` 搜标题）；**去重可以和「读本体规范页 / 导航页」并行发起**（见「执行加速约定」）。
2. **不存在** -> `createConfluencePage`（`spaceId` 为该文件夹所在空间，`parentId` 指向 test_case 文件夹 `4261314672`，`title` 按上面的命名约定，`body` **默认用 `contentFormat: html`** 一次性写入正文/表格/panel）。
3. **已存在同 Key 的页面** -> `updateConfluencePage` 覆盖（提示用户「已存在，将更新那个页面」），不要建重复页。
4. 发布成功后，把生成的 **Confluence 页面链接**返回给用户。

> **避免格式返工**：发布/更新**默认用 `contentFormat: html`**（Confluence 原生、往返安全、表格/info panel 稳定），**不要先试 markdown、再因为宏/格式失败退回来**。格式参考在**首次阅读时**用一次 `getContentFormatGuide`；同一会话内复用结论，不要每次都重读。

## MCP 接入（必须先满足）

配置以仓库内的 **`.cursor/mcp.example.macos.json`** 为模板（macOS / Linux）；复制为 `.cursor/mcp.json` 并填入凭证。
本 skill 需要以下 MCP：

| MCP 命名空间 | 用途 | 必要性 |
|--------------|------|--------|
| `Atlassian-MCP-Server` | 从 Jira 拉取新需求 Issue（summary / description / 验收标准 / links / labels / components），搜索历史缺陷；**先读 Page Map & Inventory 导航页定位页面，再读对应的 page_doc，知识库中找不到时做 Confluence 全局搜索；并把最终用例文档以 Confluence 页面形式发布/更新到 test_case 文件夹** | **必需**（不可用就停下，不要编造需求） |
| `figma` | 读取设计节点、页面结构、文案与交互说明，辅助识别前端变更 | 可选（没有 Figma 链接或不可用时标注「无设计输入」并继续） |
| `marriott-github` | 搜索代码变更范围、PR、后端接口，辅助判断前后端影响 | 可选（不可用时只依据 Jira/Confluence 与页面事实推断，并标注「未接入代码仓库」） |

**工作前自检（必须执行）**：

1. 用 `GetDynamicTools` 检查 `Atlassian-MCP-Server` 是否存在且有 **Jira 与 Confluence** 相关工具；**不可用就停下**，引导用户配置 `mcp.json` 并授权，**不要编造需求内容**。
2. 用 `GetDynamicTools`（`pattern: "figma"` / `pattern: "github"`）探测 `figma`、`marriott-github` 是否可用；不可用时降级并在文档中明确标注「此来源缺失」，不要编造设计/代码信息。

## 输入来源与优先级（四路信息综合）

本 skill 的用例质量来自「**需求意图** x **页面事实** x **历史经验** x **变更范围**」的交叉：

1. **需求（意图，主来源）** - `Atlassian-MCP-Server`（Jira）/ 用户提供的**需求链接**
   - `summary` -> 需求标题 / 用例主题
   - `description` / 验收标准（AC）/ 自定义测试字段 -> 需求点与预期结果的来源
   - Issue 类型 / labels / components -> 用户类型标记参考、业务域分组、影响线索
   - 关联的 Issue / links（包括用户主动给的 Confluence 链接）-> 前置依赖、相关需求、页面事实入口
2. **Figma 设计（前端事实）** - `figma`
   - 页面结构、控件、文案、状态（默认/空/错误/加载）、交互流程 -> 识别**前端**变更与 UI 检查点
3. **项目页面事实（真机现状）** - Confluence「iOS 页面元素文档」，搜索策略见下一节「页面事实搜索策略」
   - 一个页面一份文档（**英文标题** `iOS Page Elements - <Page Name> (<slug>)`，例如 `iOS Page Elements - Home (home_page)`；**不是中文标题**），**固定四章结构**：(1) Page Overview（用途 + meta：slug/登录态/采集来源/元素数）(2) Keywords（搜索别名：中文 App 标题/英文页面名/slug/业务域同义词/标志性元素名，便于搜索命中）(3) Page Relationships（直接父子跳转）(4) Key Interactive Elements（该页面**完整的关键可交互元素表**：类型 / name 定位器 / label / value / 坐标 / visible）- 是**当前 App 真实页面**的权威快照。
   - 目的：把需求里抽象的「某个页面上的某个控件」对齐到**真机上真实存在的页面与元素**，判断变更落在哪个页面、影响哪些控件、是否有可复用页面 - 这直接决定测试步骤能否精确到「点哪个按钮 / 选什么 / 输入什么」。
   - 已有页面文档：知识库已覆盖**37 个页面**（含 Home/Discover/Trips/Account 及其登录态拆分、Account User Detail 下所有子页、Destination、Hotel List、Room List、Room Rate Expanded、Rate Before Book、Review Booking、各类 Picker 等）；**完整清单以 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 的 Inventory 表为准，所以先读导航页拿完整清单**。⚠️ 元素依赖登录态的页面会拆成两份文档（例如 `home_page_logged_out` / `home_page_logged_in`）；搜索时注意区分。
4. **已有用例（回归 + 风格参考）** - `tests/mobile/{android,ios}/features/`
   - **同名 feature 优先**：检查 `tests/mobile/android/features/**/<JIRA_KEY>.feature`、`tests/mobile/ios/features/<JIRA_KEY>.feature`；如果存在，参考其场景拆分、参数化与措辞。
   - **相邻用例**：同业务域下的 feature（例如 `commerce/`）-> 识别**回归影响**（本次变更可能影响的既有流程）。

## 页面事实搜索策略（核心新增 - 按此顺序执行）

获取「需求涉及的页面/控件」的真实事实时，**严格按以下优先级搜索**，使测试步骤贴合真实的用户操作：

0. **先读 Page Map & Inventory 导航文档（判断页面是否缺失）**：
   - 搜索具体页面之前，**先用 `getConfluencePage` 读一次 [iOS Page Map & Inventory (Knowledge-Base Navigation)](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)（pageId `4280157316`）** - 它是整个页面元素知识库的**导航入口/索引**：第 2 节页面关系图（谁跳到谁）+ 第 3 节页面清单（已采集的所有页面的 slug / 页面名 / 登录态 / 元素数 / 文档链接）。
   - 用它对照本需求分析出的「涉及页面」清单，快速判断**哪些页面已在知识库中（通过清单里的文档链接进入具体页面）、哪些在清单里缺失（尚未覆盖）**，并借关系图补上可能被忽略的关联页面；缺失的页面成为「页面事实缺口」候选，进入下面第 3 步与需求澄清门禁的目标页面清单，缺口信息最终收进「第三节 依赖与假设」/ 用例的「备注」列。
   - 导航文档是索引/关系图，没有具体元素表，所以**在导航页命中某个页面后，一定要点开该行的文档链接进入 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 下对应的页面看元素事实**（下面第 1/2 步）；页面文档结构规范见 [README](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261314561/iOS+Page+Elements+Documentation+Specification+README)。

1. **读取通过导航页定位到的具体页面文档（或用户给的链接）**：
   - 如果用户提供了 Confluence 链接（尤其是指向 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 的），或你已经在第 0 步的导航页中命中了某个页面，**用 `Atlassian-MCP-Server` 的 Confluence 工具读取对应的页面文档**（例如 `getConfluencePage` / 用 `getConfluencePageDescendants` 按文件夹列出），确认它**是否包含本需求涉及的页面/控件的元素事实**。
   - 命中：引用该页面的元素（类型 / name / label / value）来写精确的测试步骤，把「涉及页面」对齐到它的 slug。
2. **page_doc 中找不到 -> Confluence MCP 全局搜索**：
   - 如果需要的页面/功能内容**不在**导航页 + page_doc 文件夹中，用 `Atlassian-MCP-Server` 的 **Confluence 全局搜索**（`searchConfluenceUsingCql` / `search`），按需求关键词、页面名、功能名跨空间找相关页面与功能描述。
   - 找到相关页面：引用其功能描述/交互说明来补充测试点与预期结果，并在用例的「数据/来源」中标注该 Confluence 页面来源。
3. **仍然找不到 -> 明确标注缺口**：
   - 如果 page_doc 与全局搜索都没有相关内容，**不要编造**元素或交互；把缺口收进「第三节 依赖与假设」（标注「无页面事实，待真机采集」），相关用例步骤用语义化描述（例如「点击『Find Hotel』按钮」），并在**备注列**写明「元素未在文档中确认，待采集 / 待研发确认」。

> **原则**：文档事实能精确到具体控件时就写具体控件；文档缺失时，宁可在备注列标注不确定，也不要编造 name/label/坐标。

## 执行加速约定（只提速，不触碰质量门禁）

> 本节只优化**技术执行效率**：需求澄清门禁（生成前的对话问答）、四路交叉、四类覆盖、去重、发布硬约束等**质量门禁一律照旧**（注意：发布前确认门禁已移除 - 先澄清、直接发布）。目标是用更少的往返、更多的并行、零返工完成「同样的工作」。执行本 skill 时，AI **默认按本节提速**。

1. **MCP 自检一次并行批量完成**：启动自检时，把 `Atlassian-MCP-Server`、`figma`、`marriott-github` 的 `GetDynamicTools` 探测**放在同一个并行批次**里发起，不要一个一个串行等待。
2. **能并行就并行、能批量就批量地读文档**（提速最大的一项）：
   - 读完导航页（Page Map / CMS Module Map）、确定了「涉及的页面/模块」清单之后，把这些 page_doc / cms_page 文档的 `getConfluencePage` **一轮全部并行发起**，不要「读一个 -> 分析 -> 再读下一个」地串行。
   - 规范页也一起并行拉：生成前要读的**用例本体规范页**（app `4260331973` / cms `4283007007`）与导航页**可以放在同一个并行批次里读**。
   - 用 `getConfluencePage` 时，**优先用 `contentFormat: markdown`** 拿精简正文（元素/字段表够用了）；只有需要保留宏或做精确 HTML 编辑时才用 `html`，以免拉下巨大的 HTML 拖慢上下文。
   - 已经读过且未变化的文档**不要重复拉取**；在同一流程内缓存已读内容复用。
3. **合并 Jira / 历史缺陷搜索**：把历史缺陷 JQL 搜索与读取已有 feature（本地 `rg`/Glob）**与页面事实搜索并行**发起；JQL 尽量收敛成一次查询（`component`/`labels`/关键词 + `issuetype=Bug`），不要拆成多次串行查询。
4. **给澄清门禁的「准备工作」提速，「交互」保持不变**：逐步追问的**交互节奏保持不变**（仍然一次一组、不超过 3 个、等用户回答），但每轮之前把需要的事实并行准备好，并给每个问题附上「推断出的默认答案」，让用户一次就能快速确认，减少额外的追问轮次。
5. **一次成稿，避免返工**：提交之前在模型侧**一次性把用例正文组织完整**，不要分多次小步往同一个页面追加。
6. **第一次就发布对，避免格式返工**（对应刚踩过的 markdown 宏失败教训）：
   - 发布/更新**默认用 `contentFormat: html`**（Confluence 原生、往返安全、表格/panel 稳定），**不要先试 markdown、再因为宏/格式失败退回来**。
   - 格式参考**只在首次阅读或不确定时**用 `getContentFormatGuide`，同一会话内复用结论，不要每次都重读。
   - 去重（`searchConfluenceUsingCql` / `getConfluencePageDescendants`）可以与「读本体规范页」并行发起；去重结果决定是建页还是更新。
   - **发布后立即读回校验，中断后先查数据源**（见「命名与发布约定」顶部的硬约束）：`create/update` 返回后立刻按 `id`/`title` 读回确认 `status=current` 与 `parentId`；如果流程被中断/没有返回，**先做一次 `searchConfluenceUsingCql`（`title ~ "<JIRA_KEY>"`）查 Confluence 里是不是已经有了**再决定是否重试，**绝不盲目重跑/重开子 agent 造成长时间无谓等待**。
7. **并行的硬性要求**：所有**彼此没有依赖**的工具调用（读多份文档、自检探测、去重 + 读规范页、JQL + 本地搜索）**必须放在同一个并行轮次里发起**；只有「结果互为输入」的调用才串行等待。

## 工作流

> **提速（见「执行加速约定」）**：下面的步骤中，**彼此没有依赖的一律并行** - 第 0 步的三个 MCP 探测并行；拿到涉及页面/模块清单后，第 4 步的多份 page_doc/cms_page + 本体规范页与第 11 步的去重**放在同一个并行批次里读**；第 6 步的 Jira 缺陷 JQL（单次查询覆盖）与本地 feature 搜索并行。发布第一次就默认用 `html`，不要先 markdown 再返工。

```
- [ ] 0. 自检 MCP（**三个探测并行发起**）：Atlassian-MCP-Server（Jira+Confluence）必须可用；探测 figma / marriott-github 并按可用性降级/标注；**读用例本体规范页（pageId `4260331973`）作为「单条用例怎么写」的基准（可与导航页/去重同批读取）**
- [ ] 1. 主动索要需求链接：如果用户没给需求链接/Jira Key，先询问；拿到后解析出 Jira Issue Key（可能多个）（或需求短名）+ 相关 Confluence 链接 + Figma 链接（可选）；**如果给了多于一个需求链接/Key，全部解析成一个清单**，并读取 .cursor/profiles/test_case_memory.yaml
- [ ] 1.5 多需求合并或拆分门禁（**仅当给了 >1 个需求时**）：把所有需求（第 2 步对每个需求循环执行）及其页面/模块事实拉取完后，**用 `AskQuestion` 询问用户**是合并成一个 Confluence 页面还是每个需求一个页面；按回答决定输出形态，绝不默默选定/丢弃；若选「合并」，按「多个需求 -> 一个合并页面」的命名/去重/结构执行；若选「每个需求一个页面」，对每个需求循环执行第 2-10 步
- [ ] 2. 拉取需求：对**每一个**给出的 Key，拉取 Jira summary / description / 验收标准 / 类型 / labels / components / 关联链接；字段缺失的与用户确认或标注 <to be supplemented>
- [ ] 3. 拉取 Figma（如果有链接）：设计的页面结构、控件、文案、状态与交互；提炼前端 UI 检查点
- [ ] 4. 搜索页面事实（按「页面事实搜索策略」）：(0) 先读 [Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)（pageId `4280157316`）对照涉及页面，定位需要的页面并判断哪些页面在知识库中缺失 -> (1) 进入 page_doc **一个并行批次读完多个命中页面的元素**（或按用户给的链接；优先 `contentFormat: markdown`）-> (2) 找不到就用 Confluence MCP 全局搜索 -> (3) 仍然没有就标注「待采集」；把需求中的页面/控件对齐到具体的页面元素
- [ ] 5. 范围分析：确定本次变更的 [前端范围]（UI/交互/文案/状态）与 [后端范围]（接口/数据/业务规则/权限）；后端影响不确定的标注为「需研发确认」
- [ ] 6. 历史缺陷与回归（**可与第 4 步的页面事实搜索并行**）：通过 Jira 搜索该模块/组件的历史缺陷（JQL 尽量一次查询覆盖 component/label/关键词 + issuetype=Bug），结合同业务域的已有 feature（本地 rg/Glob），列出 [回归重点] 与 [历史高风险点]
- [ ] 6.5 ⛔ 需求澄清门禁（见「需求澄清门禁」章节，生成用例前必做，不可跳过）：(1) 先向用户输出一份「本次涉及的页面」清单并**询问是否漏了其他受影响页面**；(2) 对需求中模糊/含糊的点逐步（一组一组）追问以澄清细节；(3) 关键模糊点澄清完毕、用户也没有补充时，**停止追问**，把澄清结论记入「第三节 依赖与假设」/ 相关用例，然后继续
- [ ] 7. 生成 [需求大纲]：需求背景/目标 -> 变更点清单（前后端分开）-> 影响范围 -> 依赖与假设 -> 风险与历史缺陷
- [ ] 8. 生成 [功能测试用例]：**严格按用例本体规范页（pageId `4260331973`）的四类测试点/字段列/步骤要求**产出每条用例；覆盖全部四类测试点（data/function/UI/regression），每个 AC/需求点至少一条用例（未覆盖的在备注列明确说明）；参考 test_case_memory.yaml 的步骤拆解习惯
- [ ] 9. 按本 skill 的「整页用例结构」（可追溯信息 + 五节）组织成页面正文（storage 格式），用例清单的字段列按本体规范页；页面标题按「命名约定」= `iOS Test Case - <JIRA_KEY> <short requirement name>`（**英文标题**）；**默认一个需求一个页面 - 或者，如果用户选择把多个需求合并，就是一个合并页面，标题 `iOS Test Case - <KEY_A> + <KEY_B> ... <collection name>`，按顺序为每个需求承载一个五节区块（见「多个需求 -> 一个合并页面」）**；不要父框架页/子用例页，不要单独的覆盖矩阵/自检/缺口文档（不确定项与页面事实缺口统一收进「第三节 依赖与假设」或用例的「备注」列）
- [ ] 10. 直接发布到 Confluence test_case 文件夹（`4261314672`）：去重（**单需求 -> 按 `<JIRA_KEY>`；合并页 -> 按所有贡献 Key 的完整组合**）-> 不存在则 `createConfluencePage`（parentId 指向该文件夹）/ 已有同 Key（或同 Key 组合）页面则 `updateConfluencePage`；**立刻按返回的 `id`/`title` 读回校验 `status=current` 且 `parentId` 落在目标文件夹**（如果被中断/没有返回，先 `searchConfluenceUsingCql` 查 Confluence 里是否已有，再决定补齐还是新建，不要盲目重跑）；把页面链接返回给用户（**不再停下来做发布前确认**；`<to be confirmed>`/「⚠️ 需研发确认」等项随页面一起发布，需要改动时按链接迭代）；需要落地脚本时交给 ai-test-agent（由用户点名）
```

## ⛔ 需求澄清门禁（生成用例前必做 - 不可跳过）

完成需求拉取、页面事实搜索、前后端范围分析与历史缺陷/回归识别（工作流第 2-6 步）之后，**在生成用例之前停下来与用户澄清需求**。目的：同时确认「涉及的页面是否完整」与「需求中的模糊点」，避免基于错误/不完整的理解产出用例。按以下顺序执行：

**第 1 步 - 输出目标页面清单，询问是否有遗漏**

- 基于需求分析 + 页面事实搜索结果，向用户列出本需求**涉及的目标页面**（尽量对齐到已有 page_doc 的 slug，例如 `property_list_page` / `review_booking_page`；缺文档的写「待采集」）。每个页面一行：`页面名(slug) | 为什么涉及（哪个变更点/需求点）| 页面事实来源（page_doc 命中/全局搜索/待采集）`。
- 明确询问用户：**「以上是我识别出的受影响页面；还有其他我没列出的受影响页面吗？」** 等用户确认或补充 - **这个问题同样用 `AskQuestion` 对话框**（选项如「清单已完整」/「需要补充其他页面」）。
- 用户补充的页面 -> 回到「页面事实搜索策略」搜索它们的页面事实，然后纳入范围分析。

**第 2 步 - 逐步追问需求中的模糊点（一次一组，澄清一批再问下一批）**

- 把需求中的**模糊 / 含糊 / 缺信息**之处收集成一份清单；典型来源：AC 不清、字段的可选/必填未定义、未描述的状态（空/错误/加载）行为、用户类型/权限差异、边界与异常、不确定的后端接口/数据规则、多平台一致性预期等。
- **分批、逐步地问**：一次只抛出一小组（建议不超过 3 个）最关键的问题，等用户回答后再问下一组，**不要把所有问题一次性堆上来**。每个问题都给出「你推断的默认答案/推断」，供用户快速确认或纠正。
- 对只有**研发才知道**的细节（后端/接口），如果用户也不确定，就当场标注「⚠️ 需研发确认」，**不要阻塞**流程，继续澄清其余部分。
- ⛔ **所有澄清都用对话框（硬性）**：第 1 步的「目标页面/模块清单是否有遗漏」与第 2 步的「逐步追问」**都必须用 `AskQuestion` 结构化对话框让用户选择**（每个问题至少 2 个选项，推荐项置前并标注「(Recommended)」，把「我推断的默认答案」作为第一个选项，复杂时用 `allow_multiple`），**不要只在正文里把问题列成文字让用户打字作答**。
- ⚠️ **子 agent 场景的代理机制**：如果本 skill 是被一个**没有 `AskQuestion` 对话框工具**的子 agent（例如 `ai-test-agent`）执行的，子 agent 应把「本组问题 + 每个问题的选项 + 推荐默认值」**结构化地回传给上游主 agent**，由主 agent **代为用 `AskQuestion` 对话框询问用户**，再把用户的选择转达给子 agent；**不要**退化成子 agent 在正文里堆文字问题让用户打字。

**第 3 步 - 澄清完毕即停止追问，进入生成**

- 当**关键模糊点全部澄清**（用户已回答，或明确标注为「待研发确认 / 待采集」）且用户对页面清单**没有进一步补充**时，**立即停止追问**，不要继续纠细节。
- 把澄清结论落进文档：页面补充 -> 「二、变更点与范围分析」的涉及页面列；需求细节澄清 -> 「一、需求概览」的需求点 / 「三、依赖与假设」；仍不确定的项 -> 相关用例的「备注」列并写明来源与原因。
- 然后继续工作流第 7 步（生成需求大纲）-> 第 8 步（生成用例）。

> **原则**：澄清门禁的要义是「问对、问全、够了就停」- **既不要不问就生成**（基于猜测），**也不要无休止地追问**（澄清到能写为止，其余带着「待确认/待研发确认」往下走）。

## 前后端范围分析（本 skill 的核心附加价值）

对每个变更点，判定其归属与对应的测试重点：

- **前端范围**（以 Figma + 页面事实为主）：新增/修改的页面、控件、文案、字段可选/必填、状态（默认/空/加载/错误/成功）、交互流程、埋点、多平台一致性。
- **后端范围**（以 Jira description + 关联 Issue + 可选的 github 为主）：接口新增/变更、字段/数据结构、业务规则与校验、权限/用户类型差异、边界与异常返回、数据持久化与展示。
- **交叉点**：前端展示所依赖的后端数据（例如 Guest Info 字段的可选性由后端配置驱动）- 这些必须同时有「前端展示检查」与「后端数据/规则检查」两类用例，并在文档中明确标注这种交叉依赖。
- **后端影响不确定**：标注为「⚠️ 需研发 / 接口文档确认」，**不要臆测**接口细节。

## 历史缺陷与回归识别

- 用 `Atlassian-MCP-Server` 以 JQL 搜索该模块/组件的历史缺陷（例如按 `component` / `labels` / 关键词 + `issuetype = Bug`），把**历史高风险点**（易复发场景）提炼成用例。
- 结合 `tests/mobile/{android,ios}/features/` 下同业务域的已有 feature，列出**本次变更可能影响的既有流程**，标记为 [回归重点]。
- 找不到任何历史缺陷时，标注「未找到相关历史缺陷」，不要编造。

## 用例本体规范 -> 以 Confluence 框架页为唯一数据源

「单条用例怎么写」的三项规范 - 四类测试点定义、用例清单表字段列、测试步骤书写要求 - 以 test_case 文件夹下的框架页为准；本 skill 不再重复：

> **`iOS 测试用例本体规范 (四类测试点/字段/步骤)`**（pageId `4260331973`，[链接](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4260331973)）- 面向 AI；生成用例前用 `getConfluencePage` 读它，并严格按其四类测试点、字段列与步骤要求产出。

- 框架页要点（便于记忆，不是数据源；细节以框架页为准）：用例必须覆盖 **data / function / UI / regression** 四类测试点；用例清单的每一行包含用例 ID / 测试标题 / 测试点类型 / 优先级 / 用户类型 / 前置条件 / 测试步骤（编号、精确到操作）/ 预期结果 / 测试结果（留空）/ 涉及页面 / 数据来源 / **备注**（不确定项写明原因）。⛔ **测试步骤的最低详细度门槛（硬性，与框架页 `4260331973` §3 对齐）**：(a) 第一步（或前几步）必须给出**导航入口** - 测试者打开哪个 tab / 页面 / 导航路径才能到达被测界面（例如「在底部导航点击"账户"进入账户页」），尽量对齐到某个 `page_doc` slug；绝不从界面中途开始；(b) 每步一个具体动作，点名**动作 + 屏幕上确切的控件（原样引用的 label）+ 具体的输入/选择**（例如「在首页"目的地"输入框输入"上海"」），而不是含糊的「操作页面/搜索目的地」；(c) **把具体数据写出来** - 实际输入的文本 / 选择的选项 / 数量；边界测试要同时写出临界值与超限值以及触发动作；(d) **功能/流程类用例需要 ≥ 3 步**（入口 → 操作 → 提交/校验）；纯单字段的 data/边界用例可以更短，但仍需要入口步骤 + 触发动作；(e) ⛔ **像「1. 清空名字；2. 点继续」这种过简步骤会被拒绝** - 必须展开；(f) **预期结果可观察且与步骤对应**（跳转到 X / 标题显示"上海" / "名字"下方出现错误 / 按钮置灰），而不是干巴巴的「正常/成功」。⚠️ 写用例前先读框架页 `4260331973` §3（最低详细度门槛 + 反例对照正例），并对齐到那个详细程度。
- **要修改「单条用例怎么写」（测试点/字段/步骤）** -> 只改框架页；**整页结构、命名、发布等由本 skill 管理**。

## 整页用例结构（由本 skill 定义 - AI 按此排版页面）

> **默认一个需求 = 一个 Confluence 页面**（用户合并多个需求时见下文「多个需求 -> 一个合并页面」）。页面精简为**顶部可追溯信息 + 五节**（与参考页 [CMS 测试用例 - GCD-326 Audio Experience 组件](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4288971388) 的格式对齐）。
> **不再**拆成「父框架页 + 子用例页」，**不再**有单独的「覆盖追溯矩阵 / 四类自检 / 页面事实缺口」文档或章节 - 相关的追溯/缺口信息收敛进「三、依赖与假设」与用例的「备注」列。框架页只管「五、用例清单」表的字段与四类覆盖要求；整页骨架在这里。

- **顶部可追溯信息**：需求链接、jira（`<JIRA_KEY>`，映射到 `https://marriottcloud.atlassian.net/browse/<JIRA_KEY>`）、figma、页面事实来源、生成来源（jira-to-test-case）与数据来源；可以像参考页那样放在一行引用块（`>`）里。
- **一、需求概览**：背景/目标；需求点（编号 R1/R2...，逐条列出每个 AC）；适用范围/用户类型；业务域/平台。
- **二、变更点与范围分析**：表格 `变更点 | 前端影响 | 后端影响 | 涉及页面（对齐页面事实）| 备注/待确认`。
- **三、依赖与假设**：前置条件/环境/数据前提；对不确定后端项的假设（标注「待确认」）；**澄清门禁的结论，以及需求涉及但没有对应 page_doc/全局搜索文档的「页面事实缺口」也统一收在这里**（每条标注「待真机采集」），不再单列缺口章节。
- **四、历史缺陷与回归重点**：历史高风险点（带 Jira Bug Key）；回归重点流程（带 feature 路径）。
- **五、功能测试用例清单**：用例表，字段列**严格按框架页第 2 节**；四类测试点必须齐全；**每个 AC/需求点至少一条用例，未覆盖的在用例「备注」列或本节末尾一行明确说明**（不再单列覆盖矩阵/自检表）。

### 多个需求 -> 一个合并页面（用户选择合并时）

> 当用户提供了多个需求链接、并在合并或拆分门禁处选了「合并成一个页面」时，页面仍然是**一个精简的 Confluence 页面**，但它**按顺序为每个需求承载一个完整的「五节」区块**。同样不拆父/子页，不单列覆盖/自检/缺口文档。

- **共享的顶部可追溯信息**（只写一次，放在最顶部）：列出**全部**贡献需求的链接 + 所有 `<JIRA_KEY>`（各自映射到 `https://marriottcloud.atlassian.net/browse/<KEY>`）、figma 链接（如有）、页面/模块事实来源、生成来源（jira-to-test-case）与数据来源；用一个引用块覆盖整个合并集合。
- **按需求分区块**：对**每一个**被合并的需求，输出一个标题明确的区块 `### <KEY_N> <short requirement name>`，后面跟该需求自己完整的**五节**（需求概览 / 变更点与范围分析 / 依赖与假设 / 历史缺陷与回归 / 功能测试用例清单），与上面的单需求版式完全一致。需求区块按用户给链接的顺序（或用户指定的顺序）排列。
- **跨区块的用例 ID 命名空间**：保持用例 ID 在**整页范围内唯一** - 按需求加前缀，使行与行永不冲突（例如 `CNAPP-383-TC-001`、`CNAPP-5664-TC-001`），或在每个用例行的可追溯信息里重述所属 Key；读者必须能分辨每条用例属于哪个需求。
- **可选的尾部跨需求集成章节**（仅当被合并的需求之间确实存在交互时 - 例如它们串成一条端到端流程，比如完整登录流程）：在所有需求区块之后，加一个简短的**「跨需求集成与端到端流程」**章节，列出集成后的流程以及任何跨需求的回归/一致性用例（明确标注它跨多个 Key）。如果这些需求只是被放在一起、彼此并无交互，就**省略**本章节 - 不要编造集成关系。
- 其余一切（英文内容约束、每个区块的四类覆盖、页面事实对齐、发布硬约束、读回校验）**对每个区块和整个页面同样适用**，不变。

## 用例设计原则（流程约束；单条用例怎么写在框架页）

- **主动索要链接，按顺序搜索页面事实**：先索要需求链接 -> **先读 [Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)（pageId `4280157316`）定位需要的页面并判断页面是否缺失** -> 进入 page_doc 读该页面的具体元素（或按用户给的链接）-> 找不到就用 Confluence MCP 全局搜索 -> 仍然没有就标注「待采集」，绝不编造元素。
- **先澄清、后生成**：生成用例前必须过「需求澄清门禁」- 先给出目标页面清单并询问遗漏，然后逐步追问模糊点，澄清完毕即停止追问再开始写；不要靠猜生成，也不要无休止追问。
- **可追溯**：每条用例都能指回某个需求点 / AC / 历史缺陷；不允许出现「没有来源」的用例，也不允许出现「没有用例」的需求点 - 未覆盖的需求点在用例「备注」列或「五、功能测试用例清单」末尾一行明确说明（**不再单列覆盖追溯矩阵/自检表**）。
- **用户类型标记仅作参考**：只参考 `tests/pytest.ini` 中已注册的用户类型（`GuestUser`/`MemberUser`/`PlatinumUser`...）作为参考；本 skill 只写文档，**不写 `@marker`**（marker 由后续 authoring 阶段按 pytest.ini 处理）。
- **对齐页面事实的 slug**：用例的「涉及页面」尽量对齐到已有 Confluence 页面元素文档的 slug（例如 `property_list_page`），以便后续落地时直接找到 Page Object；没有对应文档的写「待采集」。
- **参考已有 feature 的步骤拆解习惯**：设计测试步骤时，参考同名/同业务域的 Android feature 以及 `.cursor/profiles/test_case_memory.yaml` 的步骤拆解习惯（例如 `find hotel by location` 拆成点击地点 -> 选择卡片 -> 点击 find hotel），使用例粒度贴合团队习惯。
- **不要编造**：Jira/Figma/Confluence/代码仓库中缺失的信息一律标注 `<to be confirmed>` 或「此来源缺失」；绝不编造接口、字段或设计细节。

## 发布阶段（先澄清、直接发布、无发布前确认暂停）

> ⚠️ **「发布前确认门禁」已移除**：用例组织好后**直接发布到 Confluence**，不再停下来等用户逐条确认。保留的质量门禁是生成用例**之前**的「需求澄清门禁」（见上文）- 先澄清、后发布，中间不设确认暂停。

用例内容组织好后**直接发布**（app->test_case / cms->cms_case）：

- `<to be confirmed>` / 「⚠️ 需研发确认」/「待采集」这类不确定项**不阻塞发布**；它们照常落进「三、依赖与假设」或用例的「备注」列，并随页面一起发布。
- ⛔ **发布后立即校验，中断后先查来源**（app 与 cms 都适用）：`create/update` 返回后立刻按 `id`/`title` 读回确认页面 `status=current` 且 `parentId` 落在目标文件夹（app->`4261314672` / cms->`4282613845`）；如果发布流程被中断、超时，或黑盒子 agent 什么都没返回，**先用 `searchConfluenceUsingCql`（`title ~ "<JIRA_KEY>"`）查 Confluence 里是否已有**，存在就判定完成（不要重建），不完整就用 `updateConfluencePage` 补齐，确认不存在才重新 `createConfluencePage` - **绝不因为「没收到成功返回」就盲目重跑/重开子 agent，以免白等几十分钟**。
- 发布后向用户汇报：**唯一的正式页面链接** + 用例总数与四类分布 + 关键的 `⚠️` 待确认/待采集项清单（便于用户迭代）。
- **（仅 CMS）汇报之后，主动询问（用 `AskQuestion`）用户是否会提供一个空白 Jira Story，以便为每条用例建一个 `Test` 工单**（GCD-469 格式：summary=Function Point，description=前置条件/操作步骤/预期结果），与表格行一一对应 - 见 CMS 章节的「CMS 发布后：提议为每条用例建一个 Jira 工单」约束。**对话框中必须提示这会显著增加 agent 执行时间（每条用例一次 Jira 写入），并提供一个标注清晰的「跳过」选项。** 只有用户确认并提供父 Story Key 之后才建单；用户跳过就到 Confluence 页面链接为止；绝不自动建单。
- 如果用户要改，按汇报的链接**用 `updateConfluencePage` 迭代那一个页面**（仍遵守去重、parentId 校验等发布硬约束）。
- 落地：如果这些用例要落地成可执行脚本，由 `ai-test-agent` 的主线接手（`test-case-authoring` 基于该页面的用例清单 + 涉及页面从 Jira 生成 feature/伪代码，然后 `to-script` -> `debug`）- 本 skill 到「用例设计 + 发布」为止。

## CMS 测试目标（已完全就绪 - 可完整启用）

> ✅ **已就绪（全部）**：CMS 页面事实知识库（cms_doc 导航/规范 + cms_page 14 份模块文档）、搜索顺序（先导航页 -> 再模块文档）、需求来源（Jira MCP）、命名与发布约定（**单独发布到 [cms_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4282613845/cms_case)**，`CMS 测试用例 - ...`）、**用例本体规范（[框架页 pageId `4283007007`](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4283007007)，固定 10 列 UAT 表头 + 用户操作视角的步骤风格）**、**需求澄清门禁（模块清单 + 逐步追问）**、**整页用例结构（顶部可追溯信息 + 五节精简结构，一个需求一个页面，不要父框架页/子用例页，不要单独的覆盖矩阵/自检/缺口文档，按 CMS 定制）**，以及下游关系（只做用例设计 + 发布，不接 iOS 主线）都已定义 - 详见下面各条。
>
> 当「测试目标路由门禁」判定为 `cms` 时，进入本小节；**流程与 app 对称、可直接完整跑通**：MCP 自检 -> 索要需求链接 -> CMS 模块事实搜索（先读 [CMS Module Map 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280551711) -> 再进 cms_page 模块文档）-> 需求澄清门禁（模块清单 + 逐步追问）-> 读 [本体规范框架页 `4283007007`](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4283007007) -> 生成 CMS 用例（一个需求一个页面，可追溯信息 + 五节精简结构）-> 直接发布到 cms_case（无发布前确认暂停）。**全程使用 CMS 的（而不是 app iOS 的）cms_page 事实源、`CMS 测试用例 - ...` 命名与 cms_case 发布位置。**

CMS 约定（全部已就绪 [x]）：

- [x] ⛔ **CMS Confluence 内容语言约束（硬性，与 app 相同 - 不可跳过）**：每一个发布/更新到 [cms_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4282613845/cms_case) 的 CMS 用例页面，**本 skill 自己撰写的全部内容都必须用英文** - **页面标题**（`CMS Test Case - <JIRA_KEY> <short requirement name>`，英文）、需求概览、章节标题、表头（10 个固定列本来就是英文）以及用例单元格（Function Point / Preconditions / Test Steps / Expected Result / Notes），再加上变更点与范围分析、依赖与假设、历史缺陷与回归说明。**唯一例外**：原样引用的既有事实 - Jira Key，以及**后台内的中文 UI 文案**（`cms_page` 模块文档中采集到的菜单 / tab / 按钮 / 字段 label / 抽屉标题，例如「内容管理 > 活动内容页」「保存草稿」「提交审核」）**原样保留（中文仍是中文）并加引号**，因为测试者必须看到屏幕上确切的文字；不要翻译这些 label。即步骤/结果的叙述用英文（「In the left nav click "内容管理 > 活动内容页" to open the list page」），而被引用的后台 label 保持中文。⚠️ **不要**把整个 CMS 用例页面写成中文 - 那违反本约束。
- [x] **CMS 需求来源与 MCP**：与 app 相同 - CMS 需求同样从 **Jira**（`Atlassian-MCP-Server`）拉取（summary / description / 验收标准 / links / labels / components），并做历史缺陷搜索；页面/功能事实来自下面的 CMS 知识库；自检与 app 相同（MCP 不可用就停下，不要编造）。
- [x] **CMS 页面/功能事实来源**：CMS 的页面元素/功能知识库分两层存放，与 app 侧一致 - **导航/规范层在 [cms_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4281205569/cms_doc)（folderId `4281205569`，放 README + 导航页）**，**模块文档层在 [cms_page 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4281827573/cms_page)（folderId `4281827573`，放各模块文档）**；两者都在 `spaceId 4005003910`、`cloudId 627b9bb1-1899-4ff6-bc6e-066cf136a066`，与 app 的 `page_doc` 同一空间。CMS 是 Payload Web 后台（Marriott China CMS，`https://dxp-dev.marriott.com.cn/admin`）；模块文档命名为 **`CMS - <English module name> (<slug>)`**（英文标题，`<slug>` 是 `/admin/collections/<slug>` 或自定义视图 key），**六章结构**：Module Overview / Keywords / Module Relationships / List View / Edit Form Structure（含 `Path | Field/Block | Type | XPath | Notes` 字段表）/ Popups & Drawers（仅在有对话框时）；定位使用稳定的 **XPath**（Payload 约定：表单 `field-<name>`、列表表头 `heading-<name>`、动作按钮如 `action-save-draft`；避免 react-select 的内部 id 与长绝对路径）。搜索顺序与 app 镜像一致：**先读 [CMS Module Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280551711)（pageId `4280551711`，在 cms_doc 中）定位需要的模块（2.1 节侧边栏结构 + 2.2 节模块关系 + 第 3 节模块清单），再通过清单里的文档链接进入对应的 cms_page 模块文档看细节（字段/XPath/对话框）**；找不到就用 Confluence MCP 全局搜索；仍然没有就标注「待补充/待采集」。模块文档的结构规范见 [CMS README](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280190423)（pageId `4280190423`，在 cms_doc 中）。✅ CMS 知识库**已完整搭建**：README + 导航页 + **14 份模块文档**（13 个侧边栏模块 + 自动生成的 `sandbox-pages`），其中 11 份 ✅ 完整（字段 + XPath，部分含抽屉），`reviews`（队列为空，编辑表单待补）与 `sandbox-pages`（推断得出，编辑表单待补）为 ⚠️ 部分完成；具体采集状态以导航页第 3 节的 Capture 列为准。
- [x] **CMS 命名与发布约定**：CMS 用例文档**单独发布到 Confluence 的 [cms_case 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4282613845/cms_case)**（folderId `4282613845`、`spaceId 4005003910`、`cloudId 627b9bb1-1899-4ff6-bc6e-066cf136a066`，与 app 的 `test_case`/`page_doc` 同一空间，**但 app 用例进 test_case、CMS 用例进 cms_case，二者分开**）；页面命名镜像 app（`iOS Test Case - ...`）但变为 **`CMS Test Case - <JIRA_KEY> <short requirement name>`**（只有需求链接、没有 Key 时用 `CMS Test Case - <short requirement name>`），一个需求一个 Confluence 页面，不在本地持久化。⛔ **整个标题必须用英文**（前缀 + 英文的 `<short requirement name>`；只有 Jira Key 与不可避免的专有名词 / 产品名原样保留）。发布方式与 app 相同（去重 -> 不存在则 `createConfluencePage`（`parentId` 指向 `4282613845`）/ 已有同 Key 页面则 `updateConfluencePage`），建页用 `contentFormat: html`。发布内容遵循下面「CMS 用例本体规范」的英文/字段约定。
- [x] **CMS 与下游落地的关系**：现有的 `test-case-authoring` -> `test-case-to-script` -> `test-debug-script` 主线**只面向 iOS Appium**；CMS 是 Payload Web 后台，所以自动化应按单独的约定走 **Web（Selenium/Playwright + XPath）**，暂不接入现有的 iOS 主线。**对 CMS 目标，本 skill 同样到「用例设计 + 发布到 cms_case」为止**，不生成 feature/脚本。
- [x] **CMS 用例本体规范**：用例的**固定表格列与测试步骤书写要求**以专用框架页为准 - **[CMS Test Case Specification (Table Header / Fields / Steps)](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4283007007)（pageId `4283007007`，在 cms_case 文件夹中）**。**每次生成 CMS 用例前都用 `getConfluencePage` 读它**并严格按其规范产出。⛔ **用例清单表必须严格使用团队 UAT 参考表头 - 就是这 10 个固定列、按这个确切顺序，不增不减不改名不重排**：**Case ID (用例ID) | Module (模块) | Function Point (验证功能点) | Preconditions (前置条件) | Test Steps (操作步骤) | Expected Result (预期结果) | Pass/Fail (是否通过) | Tester (测试实施者) | Test Date (测试时间) | Notes (备注)**（表头与 [UAT test cases](https://marriottcloud.atlassian.net/wiki/spaces/CMI/pages/3822157876/UAT+test+cases) 参考 + [GCD-469](https://marriottcloud.atlassian.net/browse/GCD-469) 的 Zephyr 用例格式对齐）；列名用英文书写。**不再**有「四类测试点 / 优先级 / 角色 / 涉及模块 slug / 数据来源」那套列。**Test Steps 逐条编号并按用户操作视角书写（打开 / 点击 / 输入 / 选择 …），描述必须清楚到不用猜就能复现；步骤中不要嵌 XPath/定位器**（描述用户看到的菜单 / tab / 按钮 / 字段 label，后台内的中文 label 原样保留）。⛔ **每个步骤都必须满足框架页 `4283007007` §2 的最低详细度门槛**：第一步（或前几步）给出导航入口（打开哪个侧边栏菜单/collection/tab/页面）；每步点名动作动词 + 原样引用的屏幕上确切 label + 具体的输入/选择 + 具体数据（实际文本/文件/数量，边界测试同时给临界值与超限值，以及触发动作）；功能/流程类用例需要 ≥ 3 步（入口 → 操作 → 提交/校验）；像「1. 输30字存；2. 输第31字」这种过简步骤会被拒绝。**Expected Result 按点编号、与步骤对应，每行都是一个可观察的结果**（出现哪段文字/toast/状态/数量），而不是干巴巴的「正常/成功」；`Pass/Fail` / `Tester` / `Test Date` 在编写时留空，执行时填写。该页面只管「单条用例怎么写」；整页结构、命名、发布由本 skill 定义。
- [x] **CMS 需求澄清门禁**：镜像 app 的澄清门禁，只是把「页面」换成「模块」。生成用例前停下来：(1) 基于需求分析 + CMS 模块事实搜索，向用户列出本需求**涉及的 CMS 模块**（对齐 cms_page 的 slug，例如 `marketing-pages`/`audiences`/`reviews`；缺文档的写「待采集」），每个模块一行「模块名(slug) | 为什么涉及 | 事实来源（cms_page 命中/全局搜索/待采集）」，并明确询问**「还有其他我没列出的受影响模块吗？」**；(2) 然后逐步（一次一组、不超过 3 个）追问模糊点，优先追问这些 CMS 特有维度：**涉及哪些角色/权限（谁能配置/审核/发布）、是否要走发布审核流（草稿 -> 提交 -> 审核 -> 发布）、是否影响前端 app 渲染（要交叉验证哪个 iOS 页面）**，再加上字段可选/必填、block 结构、校验规则、边界异常；(3) 关键模糊点澄清完毕、用户对模块清单也没有补充时，**停止追问**，把结论落进整页的相关章节，然后继续。只有研发知道的细节标注「⚠️ 需研发确认」，不阻塞。⛔ **CMS 的澄清同样一律用 `AskQuestion` 对话框**（「模块清单是否有遗漏」+ 逐步追问都走对话框，推荐默认项置前并标注「(Recommended)」）；被没有对话框工具的子 agent 执行时，按上文「子 agent 场景的代理机制」把结构化问题回传给上游主 agent 代为对话框询问。
- [x] **CMS 整页用例结构**：镜像 app 的「顶部可追溯信息 + 五节」精简结构（**默认一个需求一个页面；用户合并多个需求时，一个合并页面按顺序为每个需求承载一个五节区块，标题 `CMS Test Case - <KEY_A> + <KEY_B> ... <collection name>`，按所有贡献 Key 的完整组合去重 - 与 app 的「多个需求 -> 一个合并页面」对称**；不要父框架页/子用例页，不要单独的覆盖矩阵/自检/缺口文档；与参考页 [CMS 测试用例 - GCD-326 Audio Experience 组件](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4288971388) 的格式对齐），并按 CMS 定制（把「页面」换成「模块」，把「前后端范围」换成「前端渲染/CMS 配置/后端接口」）：**顶部可追溯信息**（需求链接、jira `<JIRA_KEY>`、模块事实来源、生成来源 jira-to-test-case + 数据来源，放在一行引用块里）-> **一、需求概览**（背景/目标；需求点 R1/R2... 逐条列出每个 AC；适用角色；业务域）-> **二、变更点与范围分析**（表格 `变更点 | 前端渲染影响 | CMS 配置影响 | 后端接口影响 | 涉及模块（对齐 cms_page slug）| 备注/待确认`）-> **三、依赖与假设**（前置条件/环境/数据/角色前提；对不确定项的假设标注「待确认」；**澄清结论，以及需求涉及但没有对应 cms_page 文档的「模块事实缺口」也统一收在这里**，标注「待采集」，不单列缺口章节）-> **四、历史缺陷与回归重点**（历史高风险点，带 Jira Bug Key；回归重点模块/流程）-> **五、功能测试用例清单**（表格列**严格按框架页 pageId `4283007007` - 固定 10 列 UAT 表头：Case ID / Module / Function Point / Preconditions / Test Steps / Expected Result / Pass/Fail / Tester / Test Date / Notes，按此顺序**；每个 AC/需求点至少一条用例，未覆盖的在 Notes 列或本节末尾一行明确说明，**不单列覆盖矩阵/自检表**）。**在合并页中，保持用例 ID 跨区块唯一（加所属 Key 前缀，例如 `GCD-xxx-TC-001`），并且只在被合并的需求之间确实存在交互时才加一个尾部的「跨需求集成」章节。**
- [x] ⛔ **CMS 用例表表头与步骤硬约束（唯一数据源 - 不可跳过）**：每个 CMS 用例页面的「功能测试用例清单」表**必须**使用**恰好这 10 个固定列、按这个确切顺序，不增 / 不减 / 不改名 / 不重排**：
    1. **Case ID (用例ID)** - `TC-001` 递增，页面内唯一
    2. **Module (模块)** - 被测的 CMS 模块，对齐到某个 `cms_page` 模块 slug（例如 `marketing-pages`）；没有文档就写「待采集」
    3. **Function Point (验证功能点)** - 一句短语点名被验证的功能/行为，可追溯到某个需求点 / AC
    4. **Preconditions (前置条件)** - 执行前必须成立的状态 / 数据 / 模块 / 登录角色
    5. **Test Steps (操作步骤)** - **逐条编号，按用户操作视角书写（打开 / 点击 / 输入 / 选择 …），按真实的后台操作顺序，清楚到不用猜就能复现；不要 XPath/定位器**（描述用户看到的菜单 / tab / 按钮 / 字段 label，后台内的中文 label 原样保留）。⛔ **最低详细度门槛（硬性，与框架页 `4283007007` §2 对齐）**：(a) 第一步（或前几步）必须写明**导航入口** - 测试者打开哪个侧边栏菜单 / collection / tab / 页面才能到达被测界面（例如「在左侧导航点击"内容管理 > 活动内容页"，打开列表页」）；绝不从界面中途开始；(b) 每步一个具体动作，点名**动作动词 + 屏幕上确切的目标（原样引用的 label）+ 具体的输入/选择**（例如「在"音频标题"输入框输入…并点击"保存草稿"」），而不是「配置标题」；(c) **把具体数据写出来** - 实际文本 / 确切的文件名+格式+大小 / 确切数量；边界测试同时写出确切的临界值与超限值**以及**触发动作（失焦 / 保存草稿 / 提交审核）；(d) **功能/流程类用例需要 ≥ 3 步**（入口 → 操作 → 提交/校验）；纯单字段的边界用例可以更短，但仍需要入口步骤 + 触发动作；(e) ⛔ **像「1. 输30字存；2. 输第31字」这种过简步骤会被拒绝** - 必须展开。⚠️ 写用例前先读框架页 `4283007007` §2（最低详细度门槛 + 反例对照正例），并对齐到那个详细程度。
    6. **Expected Result (预期结果)** - **按点编号、与步骤对应**，每行都是一个可观察的结果
    7. **Pass/Fail (是否通过)** - 编写时留空，执行时填 Pass / Fail / Blocked
    8. **Tester (测试实施者)** - 编写时留空，执行时填写
    9. **Test Date (测试时间)** - 编写时留空，执行时填写
    10. **Notes (备注)** - 任何不确定项的原因 + 任何未覆盖的需求点 + 任何模块事实缺口（「待采集」）
  - 这个表头与团队 UAT 参考 [UAT test cases](https://marriottcloud.atlassian.net/wiki/spaces/CMI/pages/3822157876/UAT+test+cases) 以及 [GCD-469](https://marriottcloud.atlassian.net/browse/GCD-469) 的 Zephyr 用例风格对齐（把它的 前置条件 / 操作步骤 / 预期结果 作为步骤粒度基准）；列名用英文书写。**不再**有「四类测试点 / 优先级 / 角色 / 涉及模块 slug / 数据来源」那套列。这套表头 + 步骤规则的权威副本在框架页 `4283007007` 上；两者一旦出现分歧，**以框架页为准并回头对齐本 skill**。
- [x] ⛔ **CMS 发布后：提议为每条用例建一个 Jira 工单（在 Confluence 页面发布之后）**：**CMS 用例页面发布并读回校验通过后立刻**，本 skill 必须**主动询问用户（用 `AskQuestion` 对话框）**是否会提供一个**空白 Jira Story**，由本 skill 在其下为**每一行用例各建一个子工单**，使表格里每条用例都 1:1 映射到自己的 Jira 工单。流程：
  1. **先问（对话框，不要自动建单）**：对话框提示必须**明确警告为每条用例建一个 Jira 工单会显著增加 agent 执行时间**（每行用例一次 `createJiraIssue` 调用，所以 28 条用例的表格 ≈ 28 次以上的串行 Jira 写入），并且**用户完全可以跳过**。选项如「是 - 我会提供一个空白 Story Key（例如 GCD-xxxx），在它下面为每条用例建一个工单（⚠️ 会增加执行时间）（推荐）」/「是，但让我挑选哪些用例（会增加执行时间）」/「跳过 - 到 Confluence 页面为止（最快；我可以稍后再跑）」。**把跳过做成一等、标注清晰的选择** - 用户跳过就在汇报 Confluence 页面链接后结束，不创建任何工单。如果用户说要但还没给 Key，就索要**父 Story Key**（并确认 Jira 项目，默认该需求所在项目，例如 `GCD`）。**绝不在用户未确认并提供父 Story 的情况下建单。**
  2. **一条用例一个工单，格式参考 [GCD-469](https://marriottcloud.atlassian.net/browse/GCD-469)**：对已发布表格中的每一行 `TC-00N`，用 `Atlassian-MCP-Server` 的 `createJiraIssue` 创建一个 Jira issue，其中：
     - **issuetype = `Test`**（Zephyr Squad Test，与 GCD-469 同类型；如果该项目没有 `Test` 类型，与用户确认兜底类型 - 不要默默换一个）。
     - **summary** = 该用例的 **Function Point**（一行标题；按标题语言约束保持英文，Jira Key / 专有名词原样保留）。
     - **description** = 完全镜像 GCD-469 的三个带标签的区块 - **前置条件 (Preconditions)** / **操作步骤 (Test Steps)** / **预期结果 (Expected Result)** - 由该行的 Preconditions / Test Steps / Expected Result 单元格填充（保留编号步骤；英文叙述 + 引用的后台中文 label，与表格一致）。
     - **回链**：把父/epic 或一条 issue link 设到用户提供的那个空白 Story（如果该 Story 要求子任务式层级就用 `parent`，否则用 `createIssueLink` 的 "relates to" 指向该 Story），并在工单中放上 Confluence 用例页面链接 + `TC-00N`，使每个工单都能追溯回它对应的表格行。
  3. **一一对应且幂等**：**每行用例恰好创建一个工单（TC-001 … TC-0NN）**，按顺序；创建前先在父 Story 的子工单中按 `summary`/`TC-00N` 搜索去重，避免重跑时产生重复；创建后把已创建工单 Key 与其 `TC-00N` 的映射清单汇报给用户。
  4. ⚠️ **子 agent 代理**：如果由没有 `AskQuestion` 工具的子 agent（例如 `ai-test-agent`）执行，就把结构化问题（+ 推荐默认值）回传给上游主 agent 代为用对话框询问，再按用户的回答继续 - 不要未经询问就建单。

## 与流水线的关系

```
[本 skill] jira-to-test-case（需求 + 页面事实搜索 -> 需求澄清门禁 -> 需求大纲 + 功能测试用例 -> 直接发布到 Confluence test_case/cms_case 文件夹）
        |  （发布后，当用户点名要落地脚本时）
        v
[ai-test-agent 主线] test-case-authoring（-> feature + 伪代码）
        -> test-case-to-script（-> 可执行脚本）
        -> test-debug-script（-> 真机调试 + 经验回写）
```

> 记忆：本 skill 读取 `.cursor/profiles/test_case_memory.yaml`（步骤拆解习惯）来辅助用例粒度设计；
> 本 skill 只**读**、一般不写该记忆（如果用例设计层的经验确实值得提炼，按 test_case_memory 的条目规范追加）。




