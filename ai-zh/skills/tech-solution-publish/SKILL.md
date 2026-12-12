---
name: tech-solution-publish
description: >-
  把团队技术方案发布到 Confluence 并通过回写闭环：prd 级回写到
  需求文档，spike 级把结论回写到 spike ticket，story
  级回链 Jira Story。正文往往超出 MCP 单次写入上限，因此统一使用
  scripts/upload_confluence_v2.py 上传。落点、命名与路径遵循
  团队配置。当用户要求把技术方案发布、同步或推送到 Confluence 时使用；
  触发词：publish tech solution / 技术方案上传 / 发布技术方案 / 同步技术方案。
metadata:
  agent: Tech Solution Agent
---

# Tech Solution Publish — 发布与回写

把已确认的技术方案（三个层级之一）写入指定的 Confluence 路径，并通过回写需求文档或工单来闭环。

**发布方式**：正文往往超出 MCP 单次写入上限，因此统一使用本目录下的 `scripts/upload_confluence_v2.py`，通过 Confluence REST API 一次性提交完整正文（幂等去重、版本递增、mermaid 转图片、完整度统计）。

**归档位置**：与 PRD 同在一个 `{epic}` 文件夹下；脚本会自动在 Jira 中查找该 epic 的父级，决定是否包含 `{initiative}` 层级，缺失的文件夹会自动创建：

```
{folder_layout.level1}              一级根目录（parent_pages.root）
└── {initiative}                    Initiative 文件夹，标题为「Jira key-summary」（没有父级时省略）
    └── {epic}                      Epic 文件夹，标题为「Jira key-summary」，例如 CNAPP-5661-会员权益重构
        ├── {epic}-PRD              → PRD 文档
        └── {epic}-Tech Solution    → prd / spike / detail 文档
```

`{epic}` 取 Jira Epic key（不是功能名 / slug）。三个层级只有标题不同，都落在 `{epic}-Tech Solution` 文件夹下。`{initiative}` 与 `{epic}` 文件夹标题由脚本依据 Jira summary 自动组装成「key-summary」；幂等去重按 Jira key 前缀匹配，命中后自动改名为最新的 summary。Initiative 层级可以用 `--initiative <key>` 覆盖，或用 `--initiative none` 强制关闭。

**唯一性（标题）**：三个层级页面标题的唯一键 = **固定前缀 + Jira key**（PRD 级 = Epic key，spike = Spike key，detail = Story key），由 `naming.tech_solution_{prd|spike|detail}` 模板给出，形如 `APP-TS-Prd-CNAPP-5661`。脚本会查找 Jira summary 并自动把标题补成「prefix-summary」（形如 `APP-TS-Prd-CNAPP-5661-会员权益重构`）：**去重只按前缀匹配**，因此 summary 文案变化不会产生新页面；命中后若当前标题与最新 summary 不一致，脚本会自动改名，保持标题是最新的。**日期与版本不进标题**，只进正文与 `--version-msg`。所以「一个对象一个页面」由固定的「前缀+key」保证，与 summary 是否变化无关。

| 维度 | 说明 |
|------|------|
| 定位 | 把技术方案发布到按 epic 分层的 `{epic}-Tech Solution` 文件夹下，并按层级回写到关联对象 |
| 输入 | 经人工确认的技术方案（prd / spike / detail 之一）、其 Jira Epic key，以及团队的 Confluence 配置 |
| 产出 | 一个 Confluence 页面（新建或更新）；返回 URL、版本、完整度统计与待回写内容 |
| 权限 | 本 Agent 对 Jira 工单只读（不建单 / 不改字段 / 不流转状态 / 不评论）。**唯一例外**：发布 detail/spike 后，它通过脚本的 `--jira-remote-link` REST 模式，自行把技术方案回链写成 Jira **Web remote link**（按 `globalId` 幂等）；这是它执行的唯一一次 Jira 写入。工单字段 / 状态不动，属于建单步骤的职责 |

三个层级落在同一个 Confluence 位置（同一 epic 文件夹下的 `{epic}-Tech Solution`），但回写到不同目标：

| mode | Confluence 落点 | 回写目标 |
|------|-----------------|----------|
| `prd` | `{epic}-Tech Solution` 文件夹（prd 级方案页） | 需求文档（PRD 页面或 Story 描述，按团队约定） |
| `spike` | `{epic}-Tech Solution` 文件夹（Spike 结论页） | Spike 工单上的 Jira Web remote link（由本 Agent 写入） |
| `detail` | `{epic}-Tech Solution` 文件夹（Story 详细方案页） | Story 上的 Jira Web remote link（由本 Agent 写入） |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

| 定位 | Key / 来源 |
|------|----|
| Confluence 站点根 | `profiles/{profile}.yaml` → `mcp.confluence.base_url`（脚本实际从 `.cursor/mcp.json` → `confluenceRest.base_url` 读取；两者应保持一致） |
| 目标空间（key） | `profiles/{profile}.yaml` → `mcp.confluence.space`，对应脚本 `--space` |
| 一级根页面 ID | `profiles/{profile}.yaml` → `mcp.confluence.parent_pages.root`，对应脚本 `--root`（根名称见 `folder_layout.level1`；取值为 `TBD` 时阻塞） |
| 文件夹分层约定 | `profiles/{profile}.yaml` → `mcp.confluence.folder_layout`（一级根 ->〔epic 有父级时〕`{initiative}` → `{epic}` → `{epic}-Tech Solution`；epic 没有父级时省略 `{initiative}` 层，三个层级共用最内层文件夹） |
| 技术方案父文件夹 ID（旧版兜底） | `profiles/{profile}.yaml` → `mcp.confluence.parent_pages.tech_solution`，仅供没有 `root` 的团队使用，对应脚本 `--parent` |
| PRD 父文件夹 ID（用于 prd 回写） | `profiles/{profile}.yaml` → `mcp.confluence.parent_pages.prd` |
| prd 标题模板 | `profiles/{profile}.yaml` → `mcp.confluence.naming.tech_solution_prd` |
| spike 标题模板 | `profiles/{profile}.yaml` → `mcp.confluence.naming.tech_solution_spike` |
| detail 标题模板 | `profiles/{profile}.yaml` → `mcp.confluence.naming.tech_solution_detail` |
| 正文格式 | `profiles/{profile}.yaml` → `mcp.confluence.content_format` |
| 需要回链的资产 | `profiles/{profile}.yaml` → `mcp.jira.links` |
| 发布凭证 | `.cursor/mcp.json` → `confluenceRest`（`base_url` / `email` / `api_token` 三项都不为空；路径不同时用 `--mcp` 指定），由脚本读取，不打印、不泄漏。同一账号 / token 也覆盖 `--jira-remote-link` 用到的 Jira REST（站点根 = `base_url` 去掉结尾的 `/wiki`，Jira REST 在 `<site>/rest/api/3`） |

任何必需的落点键（`space` / `parent_pages.root`）为空或为 `TBD` 时，停止并要求补全；不要写到空间根目录。没有 `root` 的团队回退到 `parent_pages.tech_solution` 直挂模式。

## 1. 前置检查

| # | 检查项 |
|---|------|
| 1 | 模板章节齐全、没有空章节；没有 `[Enter ...]` / `{guidance block}` / `> **`Example`**` 引用块 / HTML 注释 / `TODO` 残留（业务领域术语本身，如 Bonvoy，不视为泄漏） |
| 2 | 全文没有真实密钥、内部域名、真实会员 ID 或真实手机号（命中即阻塞） |
| 3 | 人工确认已完成（prd->TL；spike->TL；detail->DEV） |
| 4 | 目标空间、一级根页面（`parent_pages.root`）与 Jira Epic key 都齐备（取值为 TBD 时硬阻塞） |
| 5 | `.cursor/mcp.json` 中 `confluenceRest` 的三项都不为空，且 `api_token` 不会被回显到会话或日志 |
| 6 | 技术方案已保存为本地 `.md` 文件（脚本只接受文件作为发布源） |

## 2. 工作流

```
- S1 前置检查
- S2 解析落点（space / root / epic / kind / title）
- S3 环境预检（--check-env：存在 mermaid 时，确认渲染工具链——离线 mmdc/Chromium 或 npx——已就绪）
- S4 Dry-run 预检（核对统计与完整度）
- S5 脚本上传到 Confluence（幂等新建 / 更新，完整正文）
- S6 回写（prd->需求文档链接回写 / spike & detail->Jira Web remote link，由本 Agent 通过 --jira-remote-link 写入）
- S7 报告
```

### S2 解析落点

```text
space     : mcp.confluence.space
root      : mcp.confluence.parent_pages.root             （一级根页面 ID）
epic      : Jira Epic key（例如 CNAPP-5661）              （容器文件夹 = {epic}，叶子文件夹 = {epic}-Tech Solution）
kind      : tech_solution                                 （三个层级共用同一个叶子文件夹）
title     : 按 mode 从 naming.tech_solution_{prd|spike|detail} 渲染，只渲染到「前缀+key」（唯一键），不含 summary/日期/版本
title-key : 标题唯一键对应的 Jira key（PRD 级 = Epic key，spike = Spike key，detail = Story key），供脚本查 summary 并补上可读后缀
```

脚本按文首「归档位置」的规则，用 `--root/--epic/--kind tech_solution` 自动分层：查找 epic 的直接父级来决定四级 / 三级，把 Jira summary 追加到 `{initiative}` 与 `{epic}` 文件夹标题上，缺失的容器页面自动创建，然后把方案页落在最内层的 `{epic}-Tech Solution` 文件夹下。`--initiative <key>` 手动指定 Initiative 层级，`--initiative none` 强制关闭。没有 `root` 的团队回退：传 `--parent <parent_pages.tech_solution>` 直挂。

`--title` 只携带「前缀+key」（唯一键），`--title-key` 携带该 key 用于查 summary：脚本会把标题补成「prefix-summary」，按前缀去重，命中时改名为 summary。省略 `--title-key` 时，文件夹模式回退到 `--epic` 的 summary，旧版模式回退到纯前缀。

### S3 环境预检

包含 mermaid 的方案，发布前先跑 `--check-env`（不写 Confluence），确认本机能渲染图表。脚本优先使用 AI-SDLC 运行时铺设的离线渲染工具链（`runtime/tools/mermaid-cli` + 离线 `runtime/tools/chromium`，由内置 Node 运行——完全离线，不需要系统 Chrome），仅在缺失时回退到 `npx -y`；报告里的 `offline_mmdc` / `npx_available` 显示当前生效的是哪一个。它输出 `ready_to_publish`：`true` -> 继续；`false` -> 按它的 `hint` 处理（安装 AI-SDLC 运行时以获得离线包，或安装含 `npx` 的 Node.js 作为回退），然后重跑本步骤，直到 `ready_to_publish` 为 `true`。不含 mermaid 的方案，本步骤恒为 `true`。

```bash
python .cursor/skills/tech-solution-publish/scripts/upload_confluence_v2.py --md "<path to tech-solution.md>" --space "<space>" --root "<parent_pages.root>" --epic "<Jira Epic key, e.g. CNAPP-5661>" --kind tech_solution --title "<prefix+key, e.g. APP-TS-Prd-CNAPP-5661>" --title-key "<title key: PRD level = Epic key / spike = Spike key / detail = Story key>" --check-env
```

### S4 Dry-run 预检

先跑 `--dry-run`；脚本不写 Confluence，只输出标题（`title` 是补上 summary 后的完整标题，`title_prefix` 是唯一键前缀）、`stats`（h2 章节数、Story 数、AC 数、mermaid 图数）、`storage_chars` 与 `target`（root/initiative/epic/kind）。核对 `title_prefix` 是预期的「前缀+key」、`stats` 与本地确认的版本一致、`target.epic` 指向预期的 epic、`target.initiative`（脚本从 Jira 自动查到的父级；有值 -> 四级归档，`null` -> 三级）符合预期，然后再真正上传。

> **命令形式（跨平台统一）**：命令写成单行、不带续行符，可以直接在 Windows PowerShell / CMD、macOS 与 Linux 下运行。下面示例中的 `python` 是从 `.cursor/profiles/setup.json` 解析出的解释器的占位符：运行前先读这个短文件，取与当前平台匹配的小节（`windows` / `macos` / `linux`）中的 `python` 字段，回退到 `common` 小节（展开开头的 `~`）；只有两者都为空（或文件缺失）时，才回退到 PATH 上的 `python` / `python3`。渲染 mermaid 时，脚本会从同一个 `setup.json` / AI-SDLC 运行时自动解析工具链（优先离线 mmdc + Chromium，`npx` 回退），因此命令里不需要指定 Node 路径。

```bash
python .cursor/skills/tech-solution-publish/scripts/upload_confluence_v2.py --md "<path to tech-solution.md>" --space "<space>" --root "<parent_pages.root>" --epic "<Jira Epic key, e.g. CNAPP-5661>" --kind tech_solution --title "<prefix+key, e.g. APP-TS-Prd-CNAPP-5661>" --title-key "<title key>" --dry-run
```

### S5 脚本上传

脚本按文首「归档位置」的规则自动分层并幂等去重：查找 epic 的直接父级，确保每一层的文件夹都存在（返回 JSON 的 `folders` 列出每层文件夹的 id 以及是否是新建的），然后在最内层的 `{epic}-Tech Solution` 文件夹下**按标题前缀（前缀+key）去重**：命中则 `update`、递增版本并写入 `--version-msg`，若当前标题与最新 summary 不一致会先自动改名（结果 JSON 的 `renamed_from` 记录原标题）；未命中则用完整的「prefix-summary」标题 `create`。去掉 `--dry-run` 并加上 `--version-msg` 后，正式发布：

```bash
python .cursor/skills/tech-solution-publish/scripts/upload_confluence_v2.py --md "<path to tech-solution.md>" --space "<space>" --root "<parent_pages.root>" --epic "<Jira Epic key, e.g. CNAPP-5661>" --kind tech_solution --title "<prefix+key>" --title-key "<title key>" --version-msg "<mode> tech solution published: <change note>"
```

- **完整正文，禁止用 MCP 写页面（硬约束，无例外）**：脚本一次性提交整份 storage，不受 MCP 体积上限约束。发布 / 更新一律走这个脚本经 REST 执行；禁止人工概括或裁剪章节，也禁止通过 Atlassian MCP 的 `updateConfluencePage`/`createConfluencePage` 写页面，**在任何场景下都禁止，包括 S6 回写**（整页替换会截断正文、丢图并破坏 storage——已观测到一次事故：一次 MCP 回写把完整 PRD 抹成了一张表）。脚本报错时只修参数或凭证并重跑——不要回退到 MCP。唯一允许的差异是 mermaid 转图片与 markdown 转 storage HTML；MCP 的只读查询（定位页面、回读校验）不受此约束。
- **图表**：mermaid 由 mmdc 渲染成高分辨率图片附件并内联，支持所有图表类型；结果记录在 `mermaid_pending`（为空表示全部成功）。存在 mermaid 时，本机需要渲染工具链——`runtime/tools/` 下的离线包（mmdc + Chromium，无网络 / 不需要系统 Chrome），或在其缺失时用 Node.js（`npx`，首次运行会联网下载）；两者都没有则阻塞（`--allow-degraded-diagrams` 显式降级，默认关闭）。

### S6 回写

**prd -> 需求文档**

prd 层级的方案摘要 + 链接需要回写到 PRD Appendix 的 `• Technical solution links:` 条目（模板里这个标签的准确写法是英文——见 `prd-template.md`，`• Technical solution links (Optional): {link}`——脚本按这个英文标签匹配，不是中文标签）。写方案的人可能并不持有 PRD 的本地 `.md` 源文件；常规做法是下面的「无本地源」路径，「有本地源」路径是例外。回写遵循附录统一的链接约定：填了 URL 就写成可点击的超链接，并去掉「（可选）」/「(Optional)」；只有空条目才保留占位符。

- **只有链接、没有本地源**（常规情况——技术方案作者通常不持有 PRD 的 `.md`，它属于 PO/BA）：**通过发布脚本的链接回写模式经 REST 回写，绝不要通过 MCP 覆盖页面。** 给定 PRD 的 `pageId`，脚本按该 id 取回整份 PRD storage，以程序方式只替换 Appendix 中的「Technical solution links」条目，再把整页写回——不需要本地源，无损（图表 / 图片 / 其他章节原样保留），幂等（链接已存在时返回 `noop`）。它有两道保护：**写前完整性校验**（除非新 storage 的长度与 `<h2>`/`<ri:attachment>`/`<ac:image>` 的数量都 ≥ 原值，否则中止）和**写后回读校验**（重新读取页面，确认目标链接存在且没有任何结构计数下降，否则 `ok=false`）。脚本只接受 `--page-id`（它不负责查找页面），所以先自己通过 MCP 只读查询解析出 PRD 的 `pageId`，按 **PRD 标题前缀** `naming.prd` 匹配（前缀+Epic key，形如 `APP-PRD-CNAPP-5661`；按前缀匹配，不要按全名，因为标题带有 Jira summary 后缀），然后运行：

```bash
python .cursor/skills/tech-solution-publish/scripts/upload_confluence_v2.py --writeback-link --page-id "<PRD pageId>" --link-url "<tech-solution Confluence URL>" --link-title "<tech-solution page title>"
```

  检查结果 JSON：`action=update, ok=true`（已写入）、`action=noop, ok=true`（链接已存在），或 `ok=false`（完整性校验失败 / 未找到条目——不要盲目重试；转入下面的人工回写）。
- **持有 PRD 本地源**（仅当同一作者同时持有 PRD 的 `.md` 时）：把 `[solution title](URL)` 写入本地 PRD 的 `• Technical solution links:` 条目，去掉「（可选）」/「(Optional)」，然后用发布脚本 `update` 整份 PRD（经 REST，不走 MCP）。这同样是无损的，但属于例外而非常规，因为技术方案作者通常没有 PRD 源文件。
- **失败时交接——绝不做 MCP 整页写入**：MCP 写页面的禁令（见 S5）在这里同样适用，没有例外——不要手工拼装页面 `body`，也不要做「小范围试写」（已观测到一次事故：一次正文被截断的单条目 MCP 回写把完整 PRD 抹成了一张表）。如果脚本的链接回写返回 `ok=false` 且无法解决（例如页面里缺少该 Appendix 条目），停止并产出**待回写内容**（可直接粘贴的 `[solution title](URL)`，以及目标 PRD 页面 URL 和准确的附录条目），交 PO 手工补上。
- **没有独立 PRD 页面时**：把方案摘要写入 Story 描述的「技术方案」小节（由建单步骤执行）。

**spike / detail -> Jira Web remote link（由本 Agent 直接写入）**

spike（写到 spike 工单上）与 detail（写到 Story 上）的回链落地方式相同：**一个指向 Confluence 方案页的 Jira 原生 Web remote link**。理由：外部 URL 应该放在 Jira 的 **Web links** 区域，而不是「Linked Work Items」（Issue Links 只接受 issue↔issue），也不是描述小节。Atlassian MCP 没有暴露写 remote link 的工具，因此本 Agent 通过发布脚本的 `--jira-remote-link` 模式经 Jira REST 创建（凭证复用 `confluenceRest`，按 `globalId` 幂等）：

> **为什么这次回写不是可选的（可发现性）。** 对 detail 层级来说，这个 Web remote link 是**下游获取方案的主要途径**——开发步骤从 Story 的 links / remote-web-links 解析出它的技术方案。如果这次回写被跳过或静默失败（只留下「待回写」），方案从 Story 的视角就实际上不可见了：它在 Confluence 里，但工单上没有任何指向它的入口，下游可能错误地得出「不存在技术方案」的结论。所以在 detail 层级，**要把 remote link 回写失败当成一个需要闭环的已报告缺口**，而不是软性的可选项——在报告的回写行里把它显出来，并交接待回写内容，让人工闭环。


```bash
python .cursor/skills/tech-solution-publish/scripts/upload_confluence_v2.py --jira-remote-link --issue "<Story key (detail) / Spike key (spike)>" --link-url "<Confluence solution URL>" --link-title "<solution page title>" --relationship "Tech Solution" --icon-url "https://<site>/wiki/favicon.ico"
```

检查结果 JSON：`ok=true` 且 `action=create`（新建）或 `action=update`（同一个 `globalId` 重跑，不产生重复）。`ok=false` 时，按结果中的 HTTP 状态修正并重跑（幂等，可安全重复）；只有在修正凭证 / key 之后仍然失败时，才回退到**待回写内容**，交建单步骤手工补上，并在报告中记录这个缺口。不要把链接塞进评论，不要复制方案正文，也不要写进描述小节；结论要点在 Confluence 方案页上查看。

> 这是本 Agent 执行的**唯一**一次 Jira 写入。它绝不建单 / 改单 / 流转状态、不改字段、不加评论——这些仍归建单步骤。

### S6.5 结果校验

这张门禁表校验的是 **S5 发布**的结果。（S6 的链接回写在 S6 内部通过各自的 `ok=true/false` 就地校验——脚本已经做了写前与写后的完整性校验；`ok=false` 时转入人工待回写。）

解析脚本输出的 JSON，确认退出码为 0，且 `action`、`page_id`、`version`、`url` 都有返回，`url` 可访问。下面任何一条门禁不通过，这次发布就算没达标，必须修好并重跑——不要以降级版本收尾；如果确实因环境限制无法达标，在报告中标注具体项、原因与后续动作。

| 门禁 | 通过标准 | 不通过时的处理 |
|------|---------|-------------|
| 正文完整度 | `stats`（章节 / Story / AC）与本地确认的版本一致 | 修本地 `.md`，然后重跑更新 |
| 图表 | `mermaid_pending` 为空 | 按图表编号定位（工具链不可用 -> 安装 AI-SDLC 运行时离线包或 Node.js；只有 npx 回退需要联网；源码语法），修好后重跑 |
| 标题命中 | 在叶子文件夹（`{epic}-Tech Solution`）下按标题前缀（前缀+key）唯一命中（更新，`action=update`）或未命中（新建，`action=create`）；改名命中时，`renamed_from` 记录原标题 | 前缀匹配返回多条（>=2）时，停下来交用户决策，不要自行创建重复页面 |
| 调用通道 | 全部经脚本走 REST | 退出码非 0 或包含 `error` 时，按 HTTP 状态修正并重跑；禁止回退到 MCP 的 `updateConfluencePage` / `createConfluencePage` |

## 3. 强制规则

- **按源文档正文发布**：逐章节映射到技术方案模板，不要添加模板之外的内容（例如文首的 Source/Owner/Status 脚注，或「上游 PRD/Jira」信息行）。链接放在模板已有的位置（评审结论回写项、PRD 附录回链），不要单开一段。
- 敏感信息命中即阻塞；不要脱敏后继续。
- 不要删除已有页面；脚本在叶子文件夹下按标题前缀（前缀+key）命中并更新+递增版本，自动改名为 Jira summary；同一个对象的多次迭代复用同一个「前缀+key」，保证只有一个页面，不产生重复页面。
- 不要自动提交。
- Jira 写入仅限技术方案的 **Web remote link**（spike/detail，通过 `--jira-remote-link`）；这是经授权的例外。绝不建单 / 改单 / 流转状态、不改字段、不加评论——那是越权，仍归建单步骤。
- space / 父页面 / 命名全部来自团队配置；禁止硬编码。

## 4. 输出报告

```markdown
技术方案已发布（mode={mode}）

- **URL**：{Confluence URL}
- **动作**：create / update（版本 {version}）
- **源文件**：{path}
- **完整度**：章节 {h2} / Story {stories} / AC {ac}（与本地确认的版本一致）
- **图表**：mermaid_pending={...}（为空表示全部渲染成功）
- **回写**：
  - （prd）需求文档附录技术方案链接：updated / noop / pending
  - （spike/detail）Jira Web remote link：action=create/update，id={remote link id}（由本 Agent 通过 --jira-remote-link 写入）/ 失败时为 pending
- **待回写内容**：（仅当某次回写失败时；附上可直接粘贴的文本）
```

> 完整度与图表必须先通过 S6.5 的门禁表，然后才报告。

## 5. 相关

- 上游：tech-solution-prd、tech-solution-spike、tech-solution-detail
- 回写执行者：本步骤自行通过 `--jira-remote-link` 写入 spike/detail 的 Jira Web remote link；prd 层级的需求文档附录链接回写同样在这里经 REST 完成。建单 / 改单 / 状态流转仍归建单步骤（user-story-publish）
- 权限：对 Jira 工单只读，唯一的例外是写入技术方案的 Web remote link（仅 remote link，绝不涉及工单字段 / 状态 / 评论）
