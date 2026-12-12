---
name: prd-publish
description: >-
  把本地 PRD 发布或同步到 Confluence。PRD 正文常常超出 MCP 单次写入限制，
  因此统一使用 scripts/upload_confluence_v2.py：从团队配置解析目标空间与父目录，
  按标题幂等创建或更新页面，保持正文完整，
  并返回页面 URL。
  适用于用户要求把 PRD 发布、同步或推送到 Confluence 时；
  触发词：PRD 上传 / 发布 PRD / 同步到 Confluence / publish PRD。
metadata:
  agent: Eval Agent
---

# PRD Publish — 发布到 Confluence

把写好的 PRD 写入指定的 Confluence 空间与父目录，用命名模板生成标题，并保留指向相关资产的回链；发布时按 `--epic` 自动把指向该 Jira Epic 的回链填入附录的「Jira link」条目，这样本地 `.md` 无需人工回填。

**发布方式**：正文常常超出 MCP 单次写入限制，因此统一用 `scripts/upload_confluence_v2.py` 通过 Confluence REST API 一次性提交完整正文（幂等去重、版本递增、mermaid 转图、图片转附件）。

**归档位置**：按 initiative -> epic 分层；脚本会自动在 Jira 中查询 epic 的父级，以决定是否包含 `{initiative}` 层级，缺失的目录自动创建：

```
{folder_layout.level1}              一级根（parent_pages.root）
└── {initiative}                    Initiative 目录，标题为「Jira key-摘要」（无父级时省略）
    └── {epic}                      Epic 目录，标题为「Jira key-摘要」，例如 CNAPP-5661-会员权益重构
        ├── {epic}-PRD              → PRD 文档
        └── {epic}-Tech Solution    → 技术方案文档
```

`{epic}` 取 Jira Epic key（不是功能名/slug）；**除非用户显式给出，必须主动询问确认**（见步骤 3）。`{initiative}` 与 `{epic}` 的目录标题由脚本根据 Jira 摘要自动拼成「key-摘要」；幂等去重按 Jira key 前缀匹配，因此摘要文字变化不会产生重复目录。Initiative 层级可用 `--initiative <key>` 覆盖，或用 `--initiative none` 强制关闭。

| 维度 | 说明 |
| --- | --- |
| 定位 | 按空间与命名规则，把 PRD 幂等发布到指定的 Confluence 路径 |
| 输入 | PO 已确认的本地 PRD `.md` 与团队的 Confluence 配置 |
| 产出 | 一个 Confluence 页面（创建或更新）；返回标题、URL、版本、完整性统计与回链清单 |
| 方式 | `scripts/upload_confluence_v2.py`（REST 上传，不受 MCP 体积限制，提交完整正文） |
| 边界 | 命中敏感信息立即停止；正文必须与本地已确认版本逐节一致，不得裁剪；空间、父页面与命名全部来自团队配置，绝不硬编码 |

## 0. 配置取值

`{profile}` 是当前 profile 的文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

| 用途 | 键 / 来源 |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| Confluence 站点根 | `profiles/{profile}.yaml` → `mcp.confluence.base_url`（脚本实际从 `.cursor/mcp.json` → `confluenceRest.base_url` 读取；两者应一致） |
| 目标空间（key） | `profiles/{profile}.yaml` → `mcp.confluence.space`，对应脚本 `--space` |
| 一级根页面 ID | `profiles/{profile}.yaml` → `mcp.confluence.parent_pages.root`，对应脚本 `--root`（根名在 `folder_layout.level1`；值为 `TBD` 时阻塞） |
| 目录分层约定 | `profiles/{profile}.yaml` → `mcp.confluence.folder_layout`（一级根 ->〔epic 有父级时〕`{initiative}` → `{epic}` → `{epic}-PRD` / `{epic}-Tech Solution`；epic 无父级时省略 `{initiative}` 层级） |
| PRD 父目录 ID（旧版兜底） | `profiles/{profile}.yaml` → `mcp.confluence.parent_pages.prd`，仅供没有 `root` 的团队使用，对应脚本 `--parent` |
| 标题命名模板 | `profiles/{profile}.yaml` → `mcp.confluence.naming.prd` |
| 正文格式 | `profiles/{profile}.yaml` → `mcp.confluence.content_format` |
| 需要回链的资产 | `profiles/{profile}.yaml` → `mcp.confluence` / `mcp.jira` 下的 `links` |
| 发布凭证 | `.cursor/mcp.json` → `confluenceRest`（`base_url` / `email` / `api_token`，三者均非空；路径不同用 `--mcp` 指定） |

## 1. 前置：敏感信息扫描

发布前对 PRD 正文做敏感信息扫描（真实密钥、内部域名、会员 ID、订单号、手机号）；命中立即停止写入并报告位置与类型——不要脱敏后自动继续。同时确认 `.cursor/mcp.json` 的 `confluenceRest.api_token` 不会被回显到会话或日志中。

## 2. 工作流

```
发布进度：
- [ ] 步骤 1：加载团队配置（root / folder_layout / naming）
- [ ] 步骤 2：敏感信息扫描，确认凭证未泄漏
- [ ] 步骤 3：定位本地 PRD .md，并与用户确认其 Jira Epic key（必须询问，不要假定）
- [ ] 步骤 4：生成标题前缀（{team}-PRD-{epic}，即唯一键；摘要由脚本自动追加）
- [ ] 步骤 5：Dry-run 预检（统计章节/Story/AC 数，核验完整性与目标目录）
- [ ] 步骤 6：运行脚本上传（自动创建 epic 目录与 -PRD 目录，幂等创建/更新，正文完整）
- [ ] 步骤 7：核验回链、正文完整性与结果；返回 URL
```

### 步骤 3：定位本地 PRD 并确定 epic

- 以 PO 已确认的本地 `.md` 文件全文作为发布源；脚本会逐节把它转换为 Confluence storage。
- 若 PRD 还在会话中、尚未落盘，先保存为本地 `.md` 再发布。脚本只以文件作为发布源。
- **确定 epic（硬约束，必须主动询问用户）**：PRD 按 epic 归档，因此发布前必须知道其 **Jira Epic key**（如 `CNAPP-5661`，不是功能名或中文 slug），作为脚本 `--epic` 传入，它决定 `{epic}` 与 `{epic}-PRD` 目录。
  - **除非用户在本轮已显式给出 Epic key，否则一律先询问确认**；不要自行推断、沿用历史或留空。从 PRD 内容、Jira 父子关系或 `state.md` 推断出的候选只是「建议默认值」，必须标注其来源（如「GCD-105 的父级 Epic」），并交用户确认；存在多个候选时全部列出交用户决定——不要静默挑一个。
  - 报告中如实记录「Epic 由用户确认」，不要表述为自行推断。

### 步骤 4：生成标题前缀

用 `mcp.confluence.naming.prd` 模板生成**标题前缀**（即唯一键）。当前模板是 `{team}-PRD-{epic}`（如 `APP-PRD-CNAPP-5661`）；只需把 `{epic}` 替换为步骤 3 确认的 Jira Epic key。

| 占位符 | 含义 | 取值来源 |
| ------- | ------------- | ----------------------- |
| `{epic}` | Jira Epic key | 用户在步骤 3 确认的 Epic key（必须询问） |

该前缀作为脚本 `--title` 传入，**同时也是幂等去重的唯一键**。脚本会查询 Jira 摘要，自动把页面标题补成「前缀-摘要」（如 `APP-PRD-CNAPP-5661-会员权益重构`）；去重只按前缀匹配，因此摘要文字变化不会新建页面；命中时若摘要已变更，脚本会自动重命名。**功能名、日期与版本号绝不进标题**——功能名写在正文的「文档信息」里，日期/版本写在正文的版本历史表与 `--version-msg` 中。因此「每个 Epic 一个 PRD 页面」由固定的 `{team}-PRD-{epic}` 保证。

### 步骤 5：Dry-run 预检

先跑 `--dry-run`。脚本不写入 Confluence，只输出标题（`title` 是追加摘要后的完整标题，`title_prefix` 是唯一键前缀）、`stats`（h2 章节数、Story 数、AC 数、mermaid 图数、图片数）、`storage_chars` 与 `target`（目标 root/initiative/epic/kind）。核验 `title_prefix` 是预期的 `{team}-PRD-{epic}`、`stats` 与本地已确认版本一致、`target.epic` **与用户在步骤 3 确认的 Epic key 完全一致**、`target.initiative`（脚本从 Jira 自动查到的父级；存在 -> 四级归档，`null` -> 三级）符合预期，然后再真正上传；若 epic 或 initiative 不符合预期，停止并重新确认——不要用未确认的路径上传。

> **命令形态（跨平台统一）**：命令为单行、无续行符，可直接在 Windows PowerShell / CMD、macOS 与 Linux 中运行。下面示例中的 `python` 是从 `.cursor/profiles/setup.json` 解析出的解释器的占位符：运行前读取这个短文件，取与当前平台匹配的小节（`windows` / `macos` / `linux`）中的 `python` 字段，回退到 `common` 小节（展开开头的 `~`）；只有两者都为空（或文件缺失）时，才回退到 PATH 上的 `python` / `python3`。渲染 mermaid 时，脚本会从同一份 `setup.json` / AI-SDLC 运行时自动解析工具链（优先离线 mmdc + Chromium，`npx` 兜底），因此命令中无需指定 Node 路径。

```bash
python .cursor/skills/prd-publish/scripts/upload_confluence_v2.py --md "<absolute or relative path to PRD.md>" --space "<mcp.confluence.space>" --root "<mcp.confluence.parent_pages.root>" --epic "<Jira Epic key, e.g. CNAPP-5661>" --kind prd --title "<the title prefix from step 4, e.g. APP-PRD-CNAPP-5661>" --dry-run
```

### 步骤 6：运行上传

去掉 `--dry-run`，加上描述本次变更的 `--version-msg`，然后真正发布。

```bash
python .cursor/skills/prd-publish/scripts/upload_confluence_v2.py --md "<path to PRD.md>" --space "<space>" --root "<parent_pages.root>" --epic "<Jira Epic key, e.g. CNAPP-5661>" --kind prd --title "<title prefix>" --version-msg "PRD v1.1: add §3 Story"
```

- **自动目录分层**：按文首「归档位置」的规则由脚本完成布局——`--root` 是一级根，脚本自动查询 epic 的直接父级以决定四级/三级，`{initiative}` 与 `{epic}` 目录标题会追加 Jira 摘要，缺失目录自动创建为空容器页，最后在最内层的 `{epic}-PRD` 目录下创建/更新 PRD。返回 JSON 的 `folders` 字段列出每一层的目录 id 及其是否为本次新建。`--initiative <key>` 手动指定 Initiative 层级，`--initiative none` 强制关闭；Jira 查询失败时静默回退为无该层级（不阻塞发布）。
- **幂等创建或更新（按前缀+key）**：脚本在三级的 `{epic}-PRD` 目录下**按标题前缀（`--title`）去重**。命中则 `update`，递增版本并写入 `--version-msg`；若当前标题与最新摘要不一致，会先自动重命名（结果 JSON 的 `renamed_from` 记录原标题）；未命中则以完整的「前缀-摘要」标题 `create`。需求迭代复用同一 epic 与前缀来更新原页面，而不是新建重复页面。
- **旧版兜底**：未配置 `parent_pages.root` 的团队（如 CMS）仍可用 `--parent <parent_pages.prd>` 直接挂到固定父页面下，绕过目录分层。
- **正文完整，禁止用 MCP 写页面（硬约束）**：脚本一次性提交完整 storage，不受 MCP 体积限制。发布/更新一律走该脚本的 REST 通道；禁止人工概括、裁剪章节或 AC 文字，禁止用 Atlassian MCP 的 `updateConfluencePage`/`createConfluencePage` 写页面（单次写入限制会截断正文、丢图并损坏 storage）。脚本报错时只修参数或凭证后重跑——不要回退到 MCP。唯一允许的差异是 mermaid 转图与 markdown 转 storage HTML；MCP 的只读查询不受此限制。
- **正文格式**：脚本内置 markdown 到 Confluence storage 的转换（标题、表格、列表、引用、代码宏、行内粗体/代码/链接）。保持 `content_format` 为 `markdown`，直接使用本地 `.md`。
- **图表**：mermaid 由 mmdc 渲染为高分辨率图片附件并内联，支持全部图类型；结果记录在 `mermaid_pending`（为空表示全部成功），本地 `.md` 保留源码。存在 mermaid 时机器需要渲染工具链 —— `runtime/tools/` 下的离线包（mmdc + Chromium，无网络 / 无系统 Chrome），或退而使用首次运行会下载的 Node.js（`npx`）；两者都没有则阻塞（`--allow-degraded-diagrams` 可显式降级，默认关闭）。
- **图片附件**：markdown 的 `![alt](path)` 自动处理——本地相对路径上传为附件，网络图片外链引用，失败或不支持的项记录在 `image_pending`。被引用的设计稿/截图必须与 `.md` 位于同一目录，体积与格式按撰写步骤的设计图适配规范控制。
- **回链 / 附录链接兼容性**（硬约束 —— `upload_confluence_v2.py`）：

| 本地 `.md` 中的附录输入 | 在 Confluence 上发布后的结果 |
| --- | --- |
| Markdown 链接 `[GCD-400](https://…/browse/GCD-400)` | 可点击的 `<a href>`，显示文字 = key（优先；见 GCD-359） |
| 裸 URL `https://…/browse/GCD-400` | `_autolink_bare_urls` 包成可点击的 `<a>`；`inject_epic_link` 把标签规范化为 Epic key |
| `• Jira link:` 之后为空的占位 | `inject_epic_link` 按 `--epic` 填入 `<a href=…/browse/EPIC>EPIC</a>` |
| 中文列表 `- **Jira link**：[KEY](url)` | 与 markdown 链接相同（支持列表 + `<strong>` 格式） |

- **Jira Epic 注入（`--epic`）**：自动填充附录的 `Jira link` 条目（英文 `• Jira link:` 段落或中文 `**Jira link**` 列表项）。只有在已存在**规范锚点**（`<a href=…/browse/EPIC>EPIC</a>`）时才幂等；裸文本 URL 或 `<a>完整URL</a>` 仍会被规范化。若不存在标准附录条目，则退而在正文顶部插入信息横幅。`--no-epic-link` 关闭注入。报告 `epic_link_injected` / `epic_url`。
- **其他附录链接**（Reference document / Technical solution / Figma）：尽量写成 markdown `[title](url)`；裸 URL 也会自动加链接。技术方案的回填由 `tech-solution-publish` 稍后写入 `Technical solution links`。

### 步骤 7：核验与报告

**结果核验**：解析脚本输出的 JSON，确认退出码为 0，且 `action`（create/update）、`page_id`、`version`、`url` 均已返回且 `url` 可访问。下面任一门禁不通过，本次发布即算未达标，必须修复后重跑——不要以降级版本收尾；若确因环境限制无法达标，在报告中标注具体条目、原因与后续动作，不要静默放过。

| 门禁 | 通过标准 | 不通过时的处理 |
| ----- | ----------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| 正文完整性 | `stats`（章节 / Story / AC 数）与本地已确认版本一致，且每条 AC 的完整文字（前置条件/动作/可观测结果）都已完整写入 | 修复本地 `.md`，然后重跑更新 |
| 图表 | `mermaid_pending` 为空 | 按图号定位：工具链不可用 -> 安装 AI-SDLC 运行时离线包（mmdc + Chromium）或 Node.js/`npx`；只有 npx 兜底需要网络来下载 mermaid-cli 与 Chromium（网络受限 -> 用离线包或预热缓存）；源码语法错误 -> 修复 mermaid 后重跑 |
| 图片附件 | `image_pending` 为空 | 按记录定位：路径缺失 -> 修正相对路径或补上文件；扩展名不支持 -> 转换为 png / jpg / jpeg / gif / svg / webp；上传失败 -> 修复后重跑 |
| 调用通道 | 全部经脚本走 REST | 退出码非 0 或 JSON 含 `error` 时，按 HTTP 状态修复（401 凭证 / 403 权限 / 404 父页面或空间）后重跑；禁止回退到 MCP 的 `updateConfluencePage` / `createConfluencePage` |

**报告**：页面标题、URL、版本、本次是创建还是更新、`stats` 完整性核验结果、`mermaid_pending` 与 `image_pending` 状态，以及正文中建立的回链清单（含 Epic 顶部回链是否已注入，以 `epic_link_injected` / `epic_url` 为准）。

## 3. 相关

- 上游：prd-authoring
- 协作：tech-solution-publish（同一 `{epic}` 目录下的 `{epic}-Tech Solution`）
- 脚本：scripts/upload_confluence_v2.py
- 凭证：.cursor/mcp.json → confluenceRest
