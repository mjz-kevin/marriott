---
name: test-run-report-bug
description: 先主动询问用户要跑 iOS / Android / All / Custom（给出选项），然后自动运行所选平台的全部 feature（跑对应的 plan/debug.py），把 pytest 运行结果报告发布到 Confluence test_report 文件夹（https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261085398/test_report），分析报告中失败/错误的根因并把错误原因放在文档最顶部，报告生成且根因分析完成后，为失败用例在 Jira 上提对应的 Bug（`test-run-report-bug`）。当用户说「跑用例出报告 / 跑全部 iOS 或 Android feature 并生成运行报告 / 把运行结果发到 test_report / 运行报告 + 错误分析 / 为失败用例提 Jira bug」时使用。
---

# test-run-report-bug：选平台 -> 跑全部 feature -> 生成运行报告 -> 发布到 Confluence（错误原因置顶）-> 为失败用例提 Jira Bug

本 skill 负责「**先让用户选平台（iOS / Android / All / Custom）-> 自动运行该平台全部 feature -> 收集 pytest 运行结果 -> 分析失败根因 -> 作为 Confluence 页面发布到 test_report 文件夹（错误原因置顶）-> 报告生成且根因分析完成后，为失败用例在 Jira 上提对应的 Bug**」。它是主线（authoring -> to-script -> debug）之外的独立阶段，面向「执行 + 报告 + 归因 + 提单」。

> ⛔ **Confluence / Jira 内容语言约束（硬性，不可跳过）**：把运行报告发布到 [test_report 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261085398/test_report) 以及为失败用例提 Jira Bug 时，**本 skill 生成的所有内容必须用英文** - 包括报告页面标题、错误原因摘要、章节标题、表头、根因分析与修复建议、Jira Bug 的 Summary / Description 等。唯一例外：从测试产物中**原样引用的机器输出**（异常类型、traceback 关键行、junitxml 片段、终端输出、feature/step 原句、用例名等）**原样保留、不翻译** - 它们是真实的运行证据，改写会失真。即「本 skill 自己写的叙述用英文，引用的机器/证据文本原样保留」。

> **边界**：本 skill 只做「执行、报告、归因、提单」。它**不修改** `tests/mobile/{ios,android}/` 下的 pages/steps/features/conftest；如果报告显示需要改代码来修 bug，交回 `test-debug-script`（本 skill 只在报告里给出根因判断与建议，并把失败项提成 Jira Bug 工单）。

## 启动行为（调用时执行）

1. **第一步永远是**：读本文件 + `.cursor/agents/ai-test-agent.md`（落地/运行约定）+ `.cursor/profiles/test_script_memory.yaml`（用「常见根因」规则辅助归因）。
2. **主动询问运行平台（硬前置，不可跳过）**：**先停下来询问用户要跑 iOS / Android / All / Custom**，用 `AskQuestion` 给出选项（见「(1) 主动询问运行平台」）。**用户选定平台之前，不要运行任何 pytest。**
3. **MCP 自检**：用 `GetDynamicTools` 确认 `Atlassian-MCP-Server`（Jira + Confluence 工具）可用；若不可用，先跑测试、把报告存到本地，并提示用户配置 `.cursor/mcp.json`，**不要伪造发布/提单成功**。

## 工作流（必须按顺序遵守）

```
- [ ] 0. 读 `.cursor/agents/ai-test-agent.md` + `.cursor/profiles/test_script_memory.yaml`；用 GetDynamicTools 确认 Atlassian-MCP-Server（Jira+Confluence）可用
- [ ] 1. ⛔ 用 AskQuestion 主动询问运行平台：iOS / Android / All / Custom（默认 iOS）
- [ ] 2. 按所选平台确定运行目标：iOS->tests/mobile/ios/plan/debug.py；Android->tests/mobile/android/plan/debug.py；All->两个都跑；Custom->按用户给的文件/marker
- [ ] 3. 确认环境：Appium /status 在线、对应真机/模拟器已连接、对应 env 就绪（iOS：config/env/.env.ios.lle；不满足先提示，不要盲跑）
- [ ] 4. 运行 pytest（见「(2) 运行脚本」，跑该平台全部已注册 feature），产出 allure-results/ + junitxml + 终端输出
- [ ] 5. 收集运行结果：解析 pass/fail/error/skip 统计，以及每条失败用例的步骤 / 异常类型 / traceback 关键行 / 失败截图路径
- [ ] 6. 分析失败根因：逐条失败对照 test_script_memory.yaml 的「常见根因速查表」归类，给出「根因 + 命中规则 + 修复建议」
- [ ] 7. 组织 Confluence 页面正文（storage 格式，见「(4) 整页报告结构」）：⚠️ 错误原因摘要放在文档最顶部
- [ ] 8. 发布到 Confluence test_report 文件夹（见「(5) 发布约定」）：去重 -> createConfluencePage / updateConfluencePage；把页面链接返回给用户（选 All 时每个平台一个页面）
- [ ] 9. ⛔ 报告发布 + 根因分析完成后，为失败用例在 Jira 上提对应 Bug（见「(6) 提 Jira Bug」）：按固定配置建单（project CNAPP / issuetype Bug / Severity / Replication Steps），**建单前必须用 `AskQuestion` 卡片对话框与用户确认（不是只在正文里列个清单）**，然后 `createJiraIssue` 并用 `Blocks` 把每个 Bug 关联到 Story CNAPP-7206，把 bug key/链接回填到报告页面
- [ ] 10. 如果失败需要改代码：提示用户接入 test-debug-script 修复（本 skill 不改代码）
```

## (1) 主动询问运行平台（门禁，不可跳过）

进入本 skill 后**第一件事**就是用 `AskQuestion` 让用户选择运行范围，选项至少包括（推荐项置前并标注「(Recommended)」）：

- **iOS（推荐）** - 运行 `tests/mobile/ios/plan/debug.py` 中注册的**全部 feature**（`--app-platform ios`）。
- **Android** - 运行 `tests/mobile/android/plan/debug.py` 中注册的**全部 feature**（`--app-platform android`）。
- **All（iOS + Android）** - 依次跑两个平台的 `plan/debug.py`。
- **Custom** - 用户自定义的运行目标（例如单个 `features/<JIRA_KEY>.feature`、加 `-k`/`-m` 配合 `pytest.ini` 中已注册的 marker，或指定平台+文件）。

选定后，把「平台 + 运行目标文件 + 额外参数」记录为报告页面的可追溯信息。**不要猜要跑哪个平台/文件**；当用户选了「Custom」但没给具体文件时，先问再跑。

## (2) 运行脚本

- 两个平台的运行入口相同：跑对应平台的 `plan/debug.py`（其 `scenarios(...)` 注册了该平台要跑的**全部 feature**）；由 pytest 选项 **`--app-platform ios|android`** 决定加载哪个平台的 env/conftest（**不要用 `PLATFORM=...` 环境变量** —— 在本项目里无效）。marker 只用 `tests/pytest.ini` 中已注册的，**不要写 `-m ios`/`-m android`**（未注册）。
- pytest 已在 `tests/pytest.ini` 中配置了 `--alluredir allure-results`（每次 `--clean-alluredir`）。**加上 `--junitxml`** 以便稳定解析统计与失败明细，不依赖 allure 二进制。

**iOS（跑全部 iOS feature）**：

```bash
source .venv/bin/activate
.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py -v --app-platform ios \
  --junitxml=tests/mobile/ios/log/last_run_report.xml
```

**Android（跑全部 Android feature）**：

```bash
source .venv/bin/activate
.venv/bin/python -m pytest tests/mobile/android/plan/debug.py -v --app-platform android \
  --junitxml=tests/mobile/android/log/last_run_report.xml
```

**All（iOS + Android）**：依次执行上面两条命令（各自的 junitxml 分别持久化），分别收集结果、分别归因。

**Custom**：把上面命令中的目标文件替换成用户指定的 `features/<JIRA_KEY>.feature`，或加上用户给的 `-k`/`-m`（marker 必须已在 `pytest.ini` 注册），`--app-platform` 设为用户选择的平台。

- 运行前做一次环境自检（Appium `/status`，iOS 用 `xcrun devicectl list devices` 且 `.env.ios.lle` 与 `plan/ios_test_config.py` 一致，Android 用 `adb devices`）；不满足先提示用户，不要盲跑。
- 允许长耗时：真机用例跑得慢，必要时用更长的前台等待、或放到后台运行并轮询进度；运行结束前不要下结论。

## (3) 收集与分析运行结果

**收集来源（按优先级）**：
1. `--junitxml` 产物（iOS：`tests/mobile/ios/log/last_run_report.xml`；Android：`tests/mobile/android/log/last_run_report.xml`）：解析 total / pass / fail / error / skip，以及每个 testcase 的 `<failure>`/`<error>` message 与 traceback。
2. pytest 终端输出（终端文件）：失败步骤、`assert` 上下文、pytest-bdd 的 `Scenario`/`Step` 位置。
3. `screenshots/` 下的失败自动截图（conftest 在失败时保存，按用例名命名）- **仅作为本地人工排查证据，不写入 Confluence 报告正文**。
4. `allure-results/` 中的原始结果（需要更细粒度时用 `allure open` 查看，可选）。

> 选择「All（iOS + Android）」时，**按平台分别收集、分别归因**（分别解析 junitxml/终端输出），不要把两个平台混成一份统计。

**根因分析（本 skill 的核心附加价值）**：对每条 failure/error，对照 `.cursor/profiles/test_script_memory.yaml` 中的「常见根因」规则归类，产出三段式输出：

- **根因**：一句话说明为什么失败（例如「在跳转未稳定前就断言上一个页面的控件，抓到了残帧」）。
- **命中规则**：指向对应的 `RULE_00X`（如果命中）；对照下文的「常见根因速查表」。
- **修复建议**：最小改动方向（改哪个定位器 / 等待策略 / 断言归一化），并注明「代码修复由 `test-debug-script` 接手」。

当根因无法从证据判断时，标注「根因待复核」并说明还缺什么证据（例如「需要把真机停在该页面核验元素」），**不要编造根因**。

### 常见根因速查表（对照 test_script_memory.yaml）

| 异常/现象 | 可能根因 | 规则 |
|-----------|--------------|----------|
| `TimeoutException` 在某页面长时间卡住 | 隐式+显式等待叠加 / 硬 sleep / idle 拖慢 | RULE_005 / RULE_001 / RULE_018 / RULE_020 |
| `NoSuchElementException` 定位不到 | 定位器失效（含 hash / 深层 xpath）/ 没滚动到可见区域 / name 猜错 | RULE_002 / RULE_003 / RULE_015 / RULE_009 |
| `StaleElementReferenceException` / 'not present in current view' | 持续刷新的页面元素被重建，复用了旧引用 | RULE_016 |
| `AssertionError` 文本不相等但肉眼看起来一样 | 渲染出空格/格式差异，断言未归一化 | RULE_008 |
| `AssertionError` 在成功页面上断言失败 / 抓到残帧 | 在跳转未稳定前就断言上一个页面的控件（竞态） | RULE_010 |
| 选项/结果匹配到了相似的另一个 | 用 CONTAINS 匹配到了更长的那个，应该 BEGINSWITH/精确 | RULE_013 |
| 点了却没跳转 / click 很慢 | 事件没绑在文本/容器上，或被等待 idle 拖慢，应该用坐标 mobile:tap | RULE_014 |
| 输入框掉字 | 一次性 send_keys 太快，应该逐字符输入 | RULE_017 |
| `StepDefinitionNotFoundError` | 同一条 step 语句用了不同关键字，但只注册了 @given | RULE_019 |

## (4) 整页报告结构（AI 按此排版页面 - storage 格式，遵循 `用例报告模板` pageId `4261053064`）

**⚠️ 硬约束：错误原因摘要必须放在文档最顶部（正文第一节，在标题之下、其他一切之前）。报告正文不写图片/截图（Confluence 建页无法写图片）；失败证据一律用文字表达。**

- **顶部：⚠️ 错误原因摘要（置顶，最先出现）**：
  - 一句话总体结论（例如「3 条用例失败，其中 2 条同因：跳转竞态；1 条定位器失效」）。
  - 逐条列出失败用例：`用例/场景名 | 失败步骤 | 异常类型 | 根因 | 命中规则 | 修复建议 | Jira Bug`（表格；`Jira Bug` 列在「(6) 提 Jira Bug」建单后回填 bug key + 链接）。
  - 如果全部通过，本节写「本次运行全部通过，无错误」。
- **一、运行概览**：运行目标文件 + 额外参数、运行时间、环境（设备/BUNDLE_ID/账号类型）、命令行。
- **二、结果统计**：`total | pass | fail | error | skip | 通过率 | 总耗时`（表格）。
- **三、用例明细**：每个 testcase 一行：`场景/用例 | 结果 | 耗时 | 失败步骤 | 异常摘要`。
- **四、失败明细与 traceback**：对每条 failure/error，贴出 traceback 关键行、失败步骤、pytest-bdd 位置（**纯文本，不放截图**）。
- **五、根因分析与建议**：逐条展开三段式输出（根因 / 命中规则 / 修复建议）；对需要改代码的明确标注「交由 test-debug-script 修复」。
- **六、附录**：junitxml 路径、allure-results 说明、原始终端输出片段（截断，保留关键部分）。

> 顶部摘要与「五、根因分析」内容一致，但顶部只放**精炼结论 + 失败清单**，便于一眼看清所有错误原因。

## (5) 发布约定（Confluence test_report 文件夹）

**产物位置**：Confluence [test_report 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4261085398/test_report)（folderId `4261085398`，与 `test_case` / `page_doc` 同一空间，`spaceId 4005003910`，`cloudId 627b9bb1-1899-4ff6-bc6e-066cf136a066`）。**一次运行产出一个 Confluence 页面**，不在本地持久化（junitxml 等中间材料留在本地供追溯）。

**统一模板（iOS / Android 共用）**：所有运行报告都**按 [`用例报告模板`](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261053064)（pageId `4261053064`）的排版与章节结构输出** - 错误原因摘要置顶 + 六个章节（运行概览 / 结果统计 / 用例明细 / 失败明细与 traceback / 根因分析与建议 / 附录）。**报告正文不写图片/截图**（Confluence 建页无法写图片）；失败证据一律用文字表达（异常类型、traceback 关键行、失败步骤、根因分析）；截图路径只供本地人工查看，不进 Confluence 正文。

**页面命名约定（可追溯性与 test_case 标题如 `iOS Test Case - <JIRA_KEY> ...` 对齐；报告标题中 `<platform>` = iOS / Android）**：

- 跑某平台全部 feature（默认）：**`<platform> 运行报告 - 全部用例 <YYYY-MM-DD HH:mm>`**，例如 `iOS 运行报告 - 全部用例 2026-09-27 17:40`。
- 自定义跑单个 feature（带 Jira Key）：**`<platform> 运行报告 - <JIRA_KEY> <YYYY-MM-DD HH:mm>`**，例如 `iOS 运行报告 - CNAPP-383 2026-09-27 17:40`。
- **选择「All（iOS + Android）」时**：**每个平台一个页面**（各自标题带各自的平台名），不合并；把每个链接都返回给用户。
- 报告带时间戳，使同一平台/用例的多次运行都留痕、互不覆盖（默认新建；只有用户明确要求「更新最近一份」时才更新）。

**发布方式（用 `Atlassian-MCP-Server` 的 Confluence 工具，传 `cloudId` `627b9bb1-1899-4ff6-bc6e-066cf136a066`）**：

1. 先在 test_report 文件夹中去重（`getConfluencePageDescendants` 列出文件夹子页 / `searchConfluenceUsingCql` 按标题搜索）。
2. **默认新建** -> `createConfluencePage`（`spaceId 4005003910`、`parentId 4261085398`、`title` 按命名约定、`body` 用 storage 格式；⚠️ 错误原因摘要章节放在 body 最顶部）。选「All」时每个平台建一个页面。
3. **用户要求更新同名/最近一份报告** -> `updateConfluencePage` 覆盖。
4. 发布成功后把 **Confluence 页面链接**返回给用户（多平台则每页一个链接）；如有失败用例，提示「要修复请接入 `test-debug-script`」。

> **⭐ 更新已有报告页优先用「增量编辑」而不是整页替换（避免发布变慢）**：对一个**又大又含表格/panel 宏**的报告页做**局部更新**时（例如在步骤 (6) 创建 Jira Bug 后，把 Bug Key + 链接回填到顶部摘要表的 `Jira Bug` 列，或追加一行失败用例），**不要**用 `updateConfluencePage` 整页重发 - 大 payload 会把工具调用参数撑爆，极慢甚至卡死/超时。改用**细粒度编辑**（`updateConfluenceContent` 的局部编辑：只提交「改某个单元格 / 给某张表追加一行 / 在某处追加一段」的最小改动），payload 极小，一次写入即成。只有**首次建页**或确实需要整页重排时才整页写入。

> 需要时先用 `getContentFormatGuide` 确认 storage 格式；提交前把 Markdown 表格转成 Confluence storage 表格。MCP 不可用时，把报告保存到对应平台的 `tests/mobile/<platform>/log/last_run_report.md` 并提示用户手动发布。

## (6) 提 Jira Bug（在报告生成 + 根因分析完成后执行）

**触发时机（硬约束）**：**只有在 pytest 报告已生成、Confluence 报告页已发布、且每条失败的根因分析都已完成之后**，才为失败用例在 Jira 上提对应的 Bug。**全部通过时不提任何单。**

### Jira Bug 固定配置（已确定，照此建单）

本 skill 产出的所有 Bug 都用以下**固定配置**（无需再问用户；只有用户临时指定覆盖时才听用户的）：

- **cloudId**：`627b9bb1-1899-4ff6-bc6e-066cf136a066`
- **project**：`CNAPP`（China App，projectId `12164`）
- **issue type**：`缺陷` / Bug（id `10007`）
- **Severity（`customfield_10136`）**：按根因严重度映射，默认 `3-Medium`（id `10217`）；可按严重度调整（阻塞主流程 -> 调高；只是细节/样式 -> 调低）。
- **Environments（`customfield_10042`）**：**本项目建单表单必填**，固定为 `Test`（id `10278`）- 自动化运行属于测试环境。
- **Replication Steps（`customfield_10086`）**：填失败用例的复现步骤（失败步骤序列 + 复现命令 `PLATFORM=<platform> pytest <target> -v`）。
- **其他字段**（assignee / components / labels）：默认留空，除非用户指定。

> ⛔ **关联 Story（硬约束）**：**每个产出的 Bug 都必须关联到 Story [CNAPP-7206](https://marriottcloud.atlassian.net/browse/CNAPP-7206)**（回归缺陷归集 story）。关联关系：用 `Blocks` 链接（link type id `10000`），方向为 **Bug `Blocks` -> CNAPP-7206**（新建的 Bug 作为 outward「Blocks」，CNAPP-7206 作为被阻塞的「Is blocked by」）。建单后立刻用 `createIssueLink` 建链接；如果 `createJiraIssue` 支持建单时带 `issuelinks`，就一起建。**链接失败视为未完成** - 必须重试或报告，不可跳过。

**工单粒度**：默认**每条失败用例（scenario）一个 Bug**；对「一个根因命中多条用例」的情况，可按用户偏好合并为一个 Bug，并在描述中列出所有受影响用例（默认拆开，合并需用户确认）。

**去重（避免重复提单）**：建单前用 `searchJiraIssuesUsingJql` 按「project + 用例名/feature Key + 关键异常 + `issuetype = Bug`」去重；如果已存在未关闭的同因 Bug，**改用 `addCommentToJiraIssue` 追加本次运行的复现信息**（运行时间、报告链接、traceback），而不是重复建单。

**工单内容（每个 Bug）**：
- **Summary**：`[<platform>][Automation] <feature/scenario 名> failed - <异常类型/一句话根因>`。
- **Description**（结构化）：失败步骤、异常类型与关键 traceback、根因（对照「常见根因速查表」）+ 命中规则 `RULE_00X`、修复建议、复现命令（`PLATFORM=<platform> pytest <target> -v`）、运行环境（设备/账号类型）、**Confluence 运行报告链接**。证据以文字为主（traceback/异常信息），不塞图片。
- **字段**：project `CNAPP`（projectId `12164`）、issuetype `缺陷`/Bug（id `10007`）、`Severity`（`customfield_10136`）默认 `3-Medium`（id `10217`，按严重度调整）、`Environments`（`customfield_10042`）**必填**固定 `Test`（id `10278`）、`Replication Steps`（`customfield_10086`）填复现步骤；assignee/components/labels 默认留空（除非用户指定）。
- **关联 Story（必做）**：建单后，用 `Blocks`（link type id `10000`）把该 Bug 关联到 Story [CNAPP-7206](https://marriottcloud.atlassian.net/browse/CNAPP-7206)（Bug `Blocks` -> CNAPP-7206）。

**建单流程（用 `Atlassian-MCP-Server` 的 Jira 工具，传 `cloudId` `627b9bb1-1899-4ff6-bc6e-066cf136a066`）**：

1. 字段已固定（见「Jira Bug 固定配置」）：project `CNAPP`、issuetype `缺陷`(id `10007`)、`Severity`/`Replication Steps` 等；可先用 `getJiraProjectIssueTypesMetadata` / `getJiraIssueTypeMetaWithFields` 核对目标项目的 Bug 必填字段清单，确认无遗漏再建单。
2. 对每条失败先去重（`searchJiraIssuesUsingJql`）-> 没有未关闭的同因工单就 `createJiraIssue` 建 Bug；已有就 `addCommentToJiraIssue` 追加复现信息。
3. ⛔ **关联 Story**：每个新 Bug 创建后立刻用 `createIssueLink` 以 `Blocks`（link type id `10000`）把它关联到 Story [CNAPP-7206](https://marriottcloud.atlassian.net/browse/CNAPP-7206)（新 Bug 作为 outward「Blocks」，CNAPP-7206 作为「Is blocked by」）。链接失败需要重试或明确报告，不可跳过。
4. 创建成功后取得 **Bug Key + 链接**，回填到 Confluence 报告页顶部摘要表的 `Jira Bug` 列（增量编辑），并返回给用户（注明已关联 CNAPP-7206）。
5. ⛔ **确认门禁（必须用卡片对话框，不是只给文字）**：批量建单之前，**必须用 `AskQuestion` 工具弹出卡片对话框**让用户确认，**严禁只在聊天正文里列成文字让用户回复**。做法：
   - **先**在正文里给出「待创建 Bug」的明细（每条：`summary + 目标用例 + 待填字段（project/type/Severity/Replication Steps）+ 将通过 Blocks 关联 CNAPP-7206`）作为卡片的上下文。
   - **然后**调用 `AskQuestion` 弹出结构化选择卡片来收集决定。每个待创建的 Bug 可以是一个问题（或在一个问题里用 `allow_multiple: true` 勾选要创建哪些），选项至少包括：
     - **确认创建（推荐）** - 按清单创建 Bug + `createIssueLink` 关联 CNAPP-7206。
     - **跳过这条 / 全都不创建** - 不创建。
     - **调整后再创建** - 需要改严重度 / summary / 描述（用户可在 Other 中补充）。
   - **只有用户在卡片中选了「确认创建」之后**，才真正执行 `createJiraIssue` + `createIssueLink`（避免误建一堆工单）。当用户在正文中明确说「直接建 / 不用问」时，可以跳过卡片直接创建。

> 提 Jira 单只针对失败：**通过的用例不提单，没有失败就不要进入本节**。建单后仍要提示「代码修复请走 `test-debug-script`」。

## 与流水线的关系

```
[主线] authoring -> to-script -> debug（真机调试通过，保存用例）
                                   |
                                   v
[本 skill] test-run-report-bug（询问跑 iOS/Android/All/Custom -> 跑该平台全部 feature -> 收集结果 -> 归因 -> 发布 test_report（错误原因置顶）-> 为失败用例提 Jira Bug）
                                   |  如果报告显示需要改代码
                                   v
[回到主线] test-debug-script（定位失败根因 -> 最小修复 -> 重跑 -> 经验回写）
```

> 记忆：本 skill 只**读** `.cursor/profiles/test_script_memory.yaml`（用「常见根因」辅助归因），一般不写；真正的代码修复与经验提炼由 `test-debug-script` 接手。
> Jira Bug 配置是固定的（project `CNAPP` / issuetype `缺陷` / Severity 默认 3-Medium / Replication Steps / 通过 `Blocks` 关联 Story [CNAPP-7206](https://marriottcloud.atlassian.net/browse/CNAPP-7206)，参考 [CNAPP-7207](https://marriottcloud.atlassian.net/browse/CNAPP-7207)），见「(6) 提 Jira Bug」；每个产出的 Bug 都必须关联到 CNAPP-7206。


