---
name: user-story-publish
description: >-
  依据准备好的 Story 清单在 Jira 建单：幂等去重、填写必填字段、建立链接（父 Epic
  加上团队配置声明的链接集）、执行技术方案发布步骤遗留的回写项，并把 Story 留在
  团队配置的初始状态。另按需把 Figma UI 设计图补充到已建好的 Story 上（从链接解析
  node、确认、附件 + 内联），复用与建单相同的嵌入路径。当用户要求创建 Jira 工单、
  推送 Story 到 Jira、同步 Story，或给已有 Story 添加 / 补充设计图时使用；
  触发词：创建 Jira / 建工单 / 推送 Story 到 Jira / 建单 /
  补充设计图 / 给 Story 补图 / create jira ticket / supplement design image / add figma image to story。
metadata:
  agent: UserStory Agent
---

# User Story Publish — Jira 建单

依据已确认的 Story 清单在 Jira 建单、填写字段、建立回链，并代为执行技术方案发布步骤遗留的回写项。

| 维度 | 说明 |
|------|------|
| 定位 | 幂等建单 + 填写字段 + 建立链接（Parent Epic + 团队声明的链接集）+ 状态流转。侧入口：按需把 Figma UI 设计图补充到已建好的 Story 上，走同一条 `figma_embed` 嵌入路径 |
| 输入 | 上游 User Story 编写步骤产出的 Story 清单（已经 PO 确认）+ 团队的 Jira 配置 |
| 产出 | Jira 工单（已创建 / 已跳过）+ 一份报告（含待回写内容） |
| 权限 | 本步骤有 Jira 写权限；对 Confluence 只读，因此需求文档附录的回写只产出内容，交由有权限的步骤执行 |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

| 定位 | Key |
|------|----|
| Jira 站点 | `profiles/{profile}.yaml` → `mcp.jira.host` |
| Jira 项目 | 默认由 Parent Epic key 前缀推导（如 Parent=CNAPP-5661 → 项目 CNAPP）；当 `profiles/{profile}.yaml` → `mcp.jira.project_key` 存在时，以它为覆盖值 |
| 工单类型 | `profiles/{profile}.yaml` → `mcp.jira.issue_type` |
| Summary 平台前缀 | `profiles/{profile}.yaml` → `mcp.jira.summary_prefix`（如 `android: "[Android]"` / `ios: "[iOS]"`）；按工单所属平台前置，已有则不重复添加，团队配置无 `summary_prefix` 时省略 |
| 创建后的初始状态 | `profiles/{profile}.yaml` → `mcp.jira.initial_status` |
| Agile Team 默认值 | `profiles/{profile}.yaml` → `mcp.jira.agile_team`（为空表示无默认值，需人工填写） |
| Label 枚举与自动填充策略 | `profiles/{profile}.yaml` → `mcp.jira.labels`（合法枚举、大小写敏感性、允许自动填充的 `auto_fill` 类别） |
| 需要建立的链接集 | `profiles/{profile}.yaml` → `mcp.jira.links` |
| Figma 嵌入策略 | `profiles/{profile}.yaml` → `mcp.jira.figma_embed`（`mode`：`embed` = 通过 ADF media 把 UI 设计图内联进描述——**优先复用上游已在 Story 来源（PRD / Story 清单设计字段）中产出的设计 PNG**，兜底才把 Figma node 导出为 PNG；`link` = 仅可点击链接。`png_scale` 导出倍率；`heading` 内联图片前的标题文本）。缺失或 `mode: link` ⇒ 仅链接、不放图 |
| Jira REST 凭证（用于 Web 远程链接） | `.cursor/mcp.json` → `confluenceRest`（`base_url` / `email` / `api_token`）；同一个 Atlassian 账号与 token 同样适用于 Jira REST——站点根地址为 `base_url` 去掉末尾的 `/wiki`，Jira REST 位于 `<site>/rest/api/3`。由脚本读取，绝不打印 |
| Web 远程链接脚本 | `.cursor/skills/user-story-publish/scripts/upload_confluence_v2.py --jira-remote-link`（纯标准库、跨平台、按 `globalId` 幂等） |
| Figma 图片附件 / 嵌入脚本 | `.cursor/skills/user-story-publish/scripts/upload_confluence_v2.py --jira-attach-image`（通过 Jira REST 把本地 PNG 上传为 Jira 附件，并以 ADF media 内联进描述；按文件名 + media id 幂等）。图片先由 Figma 图片下载能力（`download_figma_images`）产出到本地路径 |

## 1. 前置检查

| # | 检查项 |
|---|------|
| 1 | 每个 Story 都有 Parent、>= 3 条 AC、无字段缺失 |
| 2 | 任何位置都没有真实密钥、内部域名、真实会员 ID 或真实手机号 |
| 3 | **PO 已确认** Story 清单（批量建单前必须有明确确认） |
| 4 | 目标 Jira 项目可确定：每个 Story 都有可解析的 Parent Epic key（据此推导项目），或已配置 `mcp.jira.project_key` 作为覆盖值；两者都没有则停止并要求补齐 |
| 5 | **Label 按 `mcp.jira.labels` 完整解析**：每个 `mandatory` 类别都有取值（`business_domain` 对照 `labels.source` 上的官方领域定义判定；`filter_gate` 为 true 时缺失即停止），且每个工单的 Component 与 `platform` 标签一致（Component=`iOS` ⇒ `iOS` 标签）。此处有缺口即停止建单，不要猜 |
| 6 | Jira 认证可用（`mcp_auth` 失败则停止） |

## 2. 工作流

```
- S1 前置检查
- S2 逐条去重（Parent + summary）
- S3 创建工单
- S4 填写字段
- S5 建立链接（Epic + 遍历团队配置的链接集）
- S6 回写（需求文档附录 + 技术方案遗留的回链）
- S7 状态：留在初始状态
- S8 报告
```

### S2 幂等去重

创建前逐条去重，避免重复工单。`{project}` 来自 Parent Epic key 前缀（或 `mcp.jira.project_key` 覆盖值）。当检索会返回描述时，传 `responseContentFormat: "markdown"`：

```text
project = "{project}" AND summary ~ "{summary}" AND parent = "{Epic key}"
```

| 结果 | 动作 |
|------|------|
| 0 | 创建 |
| 1 | 跳过，报告已有 key，不更新（避免覆盖人工编辑） |
| >=2 | 停止并交由用户决定 |

> 当已存在时，默认**不更新**。只有用户明确要求更新时才进入编辑流程。
>
> **设计图补充是被许可的编辑入口**：当用户要求给已有 Story 添加 / 补充 Figma 设计图时（无论它是否经由本建单流程创建），直接在该 Story 上操作——按 S5「Figma node 解析」+「在已建好的 Story 上补图」解析并内联图片。此操作只触及附件与 `figma_embed.heading` 图片块，绝不重写其他字段。

### S3/S4 字段

**提交通道（硬约束）**：只通过 Atlassian MCP（`createJiraIssue` / `editJiraIssue`）创建和编辑工单。禁止使用 REST API、临时脚本和 shell 子 agent。MCP 报错时只修正参数后重试——不要退化到其他通道。**例外**（两者都走发布脚本经 Jira REST，因为 MCP 没有暴露对应的写工具）：（1）Jira **Web 远程链接**（Links 区域的外部 URL），通过 `--jira-remote-link`（见 S5）；（2）**附加 + 内联 Figma UI 设计图**（二进制附件上传 + 描述中的 ADF `media` 节点），通过 `--jira-attach-image`（见 S5，仅当 `figma_embed.mode: embed` 时）。这些例外只覆盖远程链接与图片附件 / 内联；工单的创建 / 编辑仍然只走 MCP。

**字段提交格式**（Markdown 进 / Markdown 出；绝不用 Wiki）：

| 调用 / 字段 | 格式 |
|------|------|
| 写入（`createJiraIssue` / `editJiraIssue`） | 始终传 `contentFormat: "markdown"`（Jira 会转成 ADF）。不要省略——该工具的默认值并不固定 |
| 读取（`getJiraIssue` / `searchJiraIssuesUsingJql`） | 始终传 `responseContentFormat: "markdown"`。不要省略——省略可能返回 Wiki 源码（`h2.`、`{{code}}`、`[url\|url\|smart-link]`），看起来就像未替换的占位符 |
| `description` | Markdown 正文 + `contentFormat: "markdown"`；不要把 `**xxx**` 或 `[title](url)` 当纯文本提交 |
| Acceptance Criteria 字段 | 提交 Markdown；若该字段不接受（仅支持 ADF），则改为提交 ADF `doc` 对象 |
| Parent | 创建时设置；通过 `editJiraIssue` 变更父级 |

Wiki 标记是 ADF 的读取 / 导出序列化形式，不是写入格式。只编写并提交 Markdown；绝不要把 Wiki 记号复制进字段：

| 含义 | Markdown（必须） | Wiki（禁止） |
|------|------|------|
| 二级标题 | `## Background` | `h2. Background` |
| 加粗 | `**6.13.0**` | `*6.13.0*` |
| 行内代码 | `` `CrashReporter.kt` `` | `{{CrashReporter.kt}}` |
| 含 `{ }` 的行内代码 | `` `swazzler { }` ``（一对反引号，花括号为字面量） | `{{swazzler { }}}`（嵌套的 Wiki 花括号 → 渲染出多余的 `}` / `{}}`） |
| 链接 | `[text](url)` | `[url\|url\|smart-link]` |

`{{x}}` 是 Wiki 等宽代码，不是模板占位符（`{guidance}` 用单层花括号）。当工单是人工创建、未经编写 agent 处理时，带花括号的代码片段是产生多余 `{}}` 的首要原因——把它包进一对反引号、花括号保持字面量（`` `swazzler { }` ``），绝不写成 `{{swazzler { }}}`。判断工单是否「坏了」时，先用 `responseContentFormat: "markdown"` 重读：若返回的是 `##` / 反引号，则存储的 ADF 是正常的。

按 Story 模板的字段表写入：

| 字段 | 处理方式 |
|------|------|
| Type | 取 `mcp.jira.issue_type` |
| Summary | 按 `mcp.jira.summary_prefix` 前置平台前缀（Android 工单 ⇒ `[Android]`，iOS 工单 ⇒ `[iOS]`），与工单的 Component/`platform` 标签保持一致。若给定 summary 已带前缀则不重复添加；团队配置无 `summary_prefix` 或平台不适用时省略 |
| Parent | 必须填写 Epic |
| Agile Team | 按 `mcp.jira.agile_team`：有值则填，为空则留空待人工填写 |
| Component | 按 `mcp.jira.components.platform_rule`；未配置 `components` 的团队不处理。当 Component 解析为 `iOS` 时，同步设置 `labels.platform` 中的 `iOS` 标签（保持 Component ↔ platform 标签一致） |
| Priority | 不填 |
| Labels | 按 `mcp.jira.labels`（合法枚举、`case_sensitive`、`auto_fill` 类别、`business_domain` 门禁、`platform` 标签以及 `ai_provenance` 来源标签均由该配置键定义）。**建单时强制**：带 `auto_apply: always` 的类别（如 `ai_provenance` → `AIGenerated`）无条件应用；每个 `mandatory: true` 的类别都必须解析出取值——`business_domain` 按 Story 的功能性质对照 `labels.source` 上的官方领域定义判定（不按标题字面措辞），且当 `business_domain.filter_gate` 为 true 时，缺失 / 无法解析则**停止建单**；`platform` 标签遵循 `platform.platform_binding`——**Component 为 `iOS` 的工单必须同时带 `iOS` platform 标签**。命中枚举之外的标签即停止；按 `labels.source` 对齐 |
| Acceptance Criteria | 支持 Markdown；按 Story 清单给定的内容写入 AC 文本（三要素：前置条件 / 动作 / 可观测结果） |
| Description | 当团队要求描述自包含时，必须带完整背景；见下方版式规范 |
| 估点字段 / 发布字段 | 不填（由发布流程回填） |

**描述版式规范**：

- 用户故事句式关键词（`As a` / `When`（或 `For`）/ `I will be able to` / `So that`）与各小节标题加粗。标题语言遵循 `doc.body_language`：`en-US` 用 `Linked Work Items / Reference Documents`，`zh-CN` 用 `链接的工作项 / 参考文档`。
- 提交方式：Jira 描述是 ADF，纯文本里的 `**` 不会渲染成加粗。用 `editJiraIssue` / `createJiraIssue` 配合 `contentFormat: "markdown"`（Jira 自动转成 ADF），或直接构造 ADF `strong` mark；不要把 `**xxx**` 当纯文本提交。

**回链小节模板**（填写团队配置的链接集；标题语言依 `doc.body_language`）。`tech_solution` 在此刻意缺席——它落在 Jira Web 远程链接里，而不是描述里（见 S5 回链落点规范）：

```markdown
**Linked Work Items / Reference Documents**

* PRD: [{PRD title}]({PRD URL})
* Figma: [{design title}]({design URL})
```

### S5 建立链接

先建立 Parent（Epic，层级关系），再遍历团队配置的链接集逐一建立；链接类型遵循团队配置：

| link | 目标 |
|------|------|
| `prd` | Confluence 上的 PRD 页面（仅当团队配置要求此链接时） |
| `figma` | 设计 URL |
| `tech_solution` | Confluence 上的技术方案页面（已由技术方案发布步骤落为 Web 远程链接；本步骤只作为兜底重做一次） |

> 不在团队配置链接集中的条目自动不建链接；无需在流程中单独写分支。

**回链落点规范**（`prd` / `figma` / `tech_solution` 指向 Confluence 页面或外部 URL，不是 Jira issue）：

- **Parent（Epic）**：用层级父子关系（`parent` 字段，issue<->issue），正常建立。
- **`prd` / `figma` —— 描述小节**：通过 MCP `editJiraIssue` 写入目标工单描述的回链小节（标题语言依 `doc.body_language`；模板见上）。**必须是可点击的超链接**：markdown 提交写 `[display text](URL)`，或构造带 `link` mark 的 ADF；禁止裸 URL（只靠前端自动识别链接，在导出 / API 读取时会退化成不可点击的文本）。
- **`figma` —— 内联 UI 设计图（当 `figma_embed.mode: embed` 时）**：除了上面的可点击 Figma 链接，还要把 UI 设计图内联进描述，使其在工单正文中渲染。按以下优先级解析图片来源，然后通过 `--jira-attach-image` 上传 + 内联（把 PNG 上传为 Jira 附件，再经 Jira REST 在描述中 `figma_embed.heading` 标题下追加一个 ADF `media` 块）：
  1. **复用 Story 来源中已有的设计图（优先）**：当 Story 带有上游产出的设计图时（PRD / Story 清单设计字段已有本地设计 PNG，且屏幕↔Story 映射已解析），直接取用同一张本地 PNG——不要从 Figma 重新导出。这样工单里的图与需求文档中评审过的那张完全一致，也避免重新识别 node。
  2. **从 Figma node 导出（兜底）**：当 Story 没有上游设计图但带有 Figma 链接时，通过 Figma 图片下载能力（`download_figma_images`，倍率依 `figma_embed.png_scale`）把映射到的 node 导出为本地 PNG。node 的识别顺序为：（a）链接中带精确 `node-id`（URL `1-3` ⇒ node `1:3`）则直接采用；（b）文件级链接且屏幕↔Story 映射未解析时**不要**猜——读取文件的画板结构，基于该 Story（其 summary / 描述 / AC）提出最可能的画板并给出理由，由用户确认 node 后再导出；不要自动挑选并内联。

  幂等：同名文件复用附件，同一 media id 不重复内联。当 `figma_embed` 缺失或 `mode: link` 时，跳过本项、保持仅链接。若没有解析出任何图片来源，或导出 / 上传失败，保留可点击的 Figma 链接并在报告中注明图片缺口——不要阻塞建单。

```bash
python .cursor/skills/user-story-publish/scripts/upload_confluence_v2.py --jira-attach-image --issue "<ticket key>" --image "<local PNG path>" --embed-heading "UI Design"
```

**在已建好的 Story 上补图（侧入口，同一条嵌入路径）**：当用户要求给一个已存在的 Story 添加 / 补充设计图时——包括从未经过本建单流程、因而没有记录屏幕↔Story 映射的工单——不要新建工单，也不要重写其他字段。步骤如下，复用上述全部逻辑：

1. 以 `figma_embed.mode: embed` 为门禁（与建单路径一致）。为 `link` 或缺失时没有内联能力——只写入 / 保留可点击的 Figma 链接，并如实说明。
2. 通过 `getJiraIssue`（`responseContentFormat: "markdown"`）读取目标 Story 的 summary / 描述 / AC，为匹配提供依据。
3. 按上述优先级解析 node（复用上游图片 → 精确 `node-id` → 文件级链接 ⇒ 读取画板结构，**推荐最可能的画板并各给一行理由，由用户确认**后再导出）。当用户直接指定了 node-id / 画板时，按其给定使用并跳过推荐。
4. 按 `figma_embed.png_scale` 导出，然后通过 `--jira-attach-image` 在 `figma_embed.heading` 标题下附加 + 内联。幂等，因此重跑是安全的。
5. 确认回链小节中也存在可点击的 Figma 链接（缺失则按上述 `figma` 落点规范补上）。

该侧入口与团队无关——它完全由 `figma_embed` 驱动，因此对任何 profile 中设置了 `mode: embed` 的团队都适用。

- **`tech_solution` —— 已由技术方案发布步骤落地（默认不重写）**：技术方案回链由技术方案发布步骤自身写成 Jira **Web 远程链接**（在它把 detail/spike 发布到 Confluence 之后立即写入），因此本步骤默认**不**写它。仅作为**兜底**——当该步骤报告远程链接写入失败 / 待办时——在此通过发布脚本的 `--jira-remote-link` 模式经 Jira REST 创建（按 `globalId` 幂等，因此即便已写过，重跑也只是安全的 `action=update`，不会重复；凭证复用 `confluenceRest`）：

```bash
python .cursor/skills/user-story-publish/scripts/upload_confluence_v2.py --jira-remote-link --issue "<ticket key>" --link-url "<Confluence URL>" --link-title "<page title>" --relationship "Tech Solution" --icon-url "https://<site>/wiki/favicon.ico"
```

  检查结果 JSON：`ok=true` 且 `action=create`/`action=update`。绝不要把 tech_solution 链接写进描述小节或评论里；它只存在于 Web links 区域。
- **不要塞进评论**：评论不是合适的回链落点，而且很容易被淹没。
- 若 `prd` / `figma` 类别没有对应链接，写占位文字「未提供（待补充）」；不要留空，不要编造。

### S6 回写

1. **需求文档附录的 Jira 链接**：把本 PRD 的 **Epic key** 回写到需求文档附录的 Jira 链接字段（该字段只放 Epic，不放 Story key）。每个 Story 自身的回链已在 S5 挂到它身上，不再反向灌回 PRD 附录。
2. **技术方案回链（仅兜底）**：技术方案发布步骤已自行写入 spike/detail 的 Web 远程链接。本步骤**仅在**该步骤报告远程链接写入失败 / 待办时作为兜底重做——通过 `--jira-remote-link` 脚本（按 `globalId` 幂等，detail 挂到 Story / spike 挂到 spike 工单）。绝不要把 tech_solution 链接写进描述小节或评论里。

> 回写到 Confluence 需要写权限，而本步骤对 Confluence 只读（R）：它只产出回写内容与提示，由具备 Confluence 写权限的步骤执行。

### S7 状态流转

创建后留在 `mcp.jira.initial_status` 指定的初始状态。
不要自动向前流转；排期由 PO 决定。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 只走 MCP 通道 | 只通过 MCP `createJiraIssue` / `editJiraIssue` 创建 / 编辑工单；禁止 REST API、临时脚本和 shell 子 agent。例外（MCP 无法写入的部分）：Jira Web 远程链接（Links 区域的外部 URL）通过 `--jira-remote-link`，以及 Figma UI 设计图附件 + ADF media 内联通过 `--jira-attach-image`（仅当 `figma_embed.mode: embed` 时） |
| 批量建单需 PO 确认 | 未确认不执行 |
| 不删除、不重构字段 | 只填值、建链接、加评论；不改字段结构 |
| 已存在则跳过 | 不覆盖人工编辑 |
| 补图是受限编辑 | 给已有 Story 补充 Figma 设计图是对已建工单唯一被许可的编辑：只触及附件 + `figma_embed.heading` 图片块（以及补上缺失的 Figma 回链），绝不重写其他字段。要求 `figma_embed.mode: embed`；无映射的文件级链接须先由用户确认 node（依 S5） |
| 失败即停止 | 部分失败时报告已创建清单，不要重试已成功的条目 |
| 敏感信息阻断 | 命中真实密钥 / 真实会员 ID 即停止；不要脱敏后继续 |
| 不估点 | 任何需要人工估点的字段留空 |
| 不写死常量 | 目标项目由 Parent Epic key 推导（或团队配置覆盖）；链接类型 / 初始状态来自团队配置 |
| Markdown 进 / Markdown 出 | 写入：始终 `contentFormat: "markdown"`。读取：始终 `responseContentFormat: "markdown"`。绝不编写或重新提交 Wiki（`h2.`、`{{code}}`、`[url\|url\|smart-link]`） |

## 4. Wiki 读取 / 渲染核验

Wiki 是 ADF 的读取 / 导出序列化形式，绝不是写入格式。当读取返回 Wiki 记号，或有人声称某工单「渲染坏了」时，先核验再下结论——多数 Wiki 记号是正确的序列化，不是损坏。

**第 1 步 —— 先按 Markdown 重读（下任何结论前强制执行）**：用 `getJiraIssue` 配合 `responseContentFormat: "markdown"` 重新获取。若返回 `##` 标题 / 反引号行内代码 / `[text](url)` 链接，则存储的 ADF 完好——先前看到的 Wiki 视图只是序列化，不必处理。只有当 Markdown 读取本身显示出缺陷时才继续往下走。

**第 2 步 —— 对所见内容分类**（不要把正确的序列化当成 bug）：

| 观察到的记号 | 判定 | 含义 |
|------|------|------|
| `h2. Heading` | 正确 | ADF 标题的 Wiki 序列化；在 UI 中渲染正常 |
| `{{CrashReporter.kt}}` | 正确 | Wiki 等宽 / 行内代码；`{{x}}` **不是**未替换的 `{guidance}` 占位符 |
| `*bold*` / `[url\|url\|smart-link]` | 正确 | Wiki 加粗 / smart-link 序列化；渲染正常 |
| Markdown 读取结果中出现单层 `{role}` / `{Figma link}` | **坏** | 真正从模板泄漏出来的未替换 `{guidance}` 占位符——修正内容 |
| 渲染正文中代码术语旁出现多余的 `}` / `{}}` | **坏** | 带花括号的代码片段被嵌套的 Wiki 花括号包裹（`{{swazzler { }}}`）——修正该记号 |
| 渲染正文中字面显示 `**xxx**` | **坏** | Markdown 未带 `contentFormat: "markdown"` 就当纯文本提交——重新提交 |

**第 3 步 —— 只修真实缺陷，且只走写入通道**：绝不要手工把 Wiki 回填进字段。用 Markdown 重写受影响的文本，并通过 `editJiraIssue` 配合 `contentFormat: "markdown"` 重新提交（Jira 会重新转成 ADF）。对带花括号的代码片段，写成一对反引号加字面花括号（`` `swazzler { }` ``），绝不写成 `{{swazzler { }}}`。

> 经验法则：`{{...}}` 双层花括号 = Wiki 等宽代码（正确）；在 Markdown 读取结果中仍残留的 `{...}` 单层花括号 = 泄漏的引导占位符（需修）。区分二者正是「先按 Markdown 读取」的全部意义。

## 5. 输出报告

```markdown
已创建 {n} 个 Story（跳过 {m} 个重复）

| Story | Jira Key | 状态 |
|-------|----------|------|
| {summary} | {key} | {initial status} |

- **已跳过**：{summary} 已存在 → {key}
- **链接**：Epic 已建立 / {链接集各项的状态：prd/figma 已写入描述小节；tech_solution Web 远程链接已由技术方案步骤完成，或在此兜底 action=create/update}
- **待回写**：{需求文档附录的 Jira 链接需由具备 Confluence 写权限的步骤写入 / 无}
- **未填字段**：{需要人工估点的字段清单}
```

## 6. 排障

| 症状 | 处理方式 |
|------|------|
| 认证失败 | 执行 `mcp_auth` 后重试一次；仍失败则报告 |
| 因必填字段缺失导致创建失败 | 停止，列出缺失字段，不要猜取值 |
| 网络超时 | 报告已创建与未创建清单，不要重复创建 |
| 链接类型不存在 | 告警并跳过该链接，不阻塞建单 |
| 回链渲染成纯文本（`[title](url)` 或被转义的 `\[`） | 通过 `editJiraIssue` 配合 `contentFormat: "markdown"` 整体重写描述 |
| 渲染正文中代码术语旁出现多余的 `}` / `{}}` | 由带花括号的代码片段被嵌套 Wiki 花括号包裹所致（`{{swazzler { }}}`）。把该术语改写成一对反引号加字面花括号（`` `swazzler { }` ``），然后用 `editJiraIssue` 配合 `contentFormat: "markdown"` 提交 |
| Web 远程链接 `ok=false`（脚本） | 按结果 JSON 中的 HTTP 状态码修正（认证 / issue key / URL）后重跑；它按 `globalId` 幂等，重跑不会重复。若仍失败，保留描述小节的回链，并在报告中注明远程链接缺口 |
| Figma 图片附件 / 内联 `ok=false`（`--jira-attach-image`） | 检查结果 JSON 的 `uploads[].error` / `embed.error`：文件未找到 ⇒ 先重新解析图片来源——Story 来源中若有上游设计 PNG 则复用，否则重新把 Figma node 导出为 PNG（对映射未解析的文件级链接，须由用户确认 node，不要猜）；附件 4xx ⇒ 修正 issue key / 认证；描述 PUT 失败 ⇒ 重试。幂等（同名文件复用附件，同一 media id 不重复内联），因此重跑是安全的。若仍失败，保留可点击的 Figma 链接并在报告中注明图片缺口——不要阻塞建单 |
| 外部 URL 被「Linked Work Items」拒绝 | 符合预期——Issue Links 只接受 issue↔issue；改用 `--jira-remote-link` 把外部 URL 放进 Web links |
| 团队常量缺失 | 停止，说明缺失项与对应的补齐责任人 |

## 7. 相关

- 输入格式：上游 User Story 编写步骤产出的 Story 清单（其模板中的字段表）
- 上游：user-story-authoring
- 协作：tech-solution-publish、prd-publish
