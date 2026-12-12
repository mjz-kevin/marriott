---
name: prd-authoring
description: >-
  按 PRD 模板撰写 PRD：业务概述、可量化目标、范围、用户旅程、
  带 Figma 链接的 UI 概览、元素级功能表、带可测试验收标准
  （前置条件/动作/可观测结果）的 Story 清单、非功能需求、安全、数据规则、
  依赖与风险。章节集合、必需的 UI 状态与语言规则均遵循团队配置。
  适用于用户要求撰写或起草 PRD / 需求文档时；
  触发词：写 PRD / 生成 PRD / PRD 内容 / 起草需求文档 / 需求说明 / draft PRD / prd authoring。
metadata:
  agent: Eval Agent
---

# PRD Authoring — 需求文档撰写

基于已放行的澄清结论，按 PRD 模板撰写 PRD，然后交 PO 确认，再进入发布步骤。

| 维度 | 说明 |
|------|------|
| 定位 | 把澄清结论转化为结构完整、目标可量化、AC 可测试的 PRD |
| 输入 | 需求澄清结论（必需）、Figma、历史 PRD/Epic、团队知识库 |
| 产出 | 符合模板的 PRD 文件 + 待确认清单 |
| 边界 | 只写 what 与 why；how 属于技术方案步骤；待确认清单不属于正文，也不发布 |

模板、文件命名、范围拆分维度、UI 状态、语言等全部来自配置。

## 1. 前置

| #    | 条件 |
| ---- | ------------------------------- |
| 1    | 需求澄清已放行：所有 P0 项已关闭 |

若条件 1 不满足，退回需求澄清步骤；不要跳过澄清直接开写。

## 2. 输入

| 输入 | 必需 | 说明 |
| --------------- | ---- | ----------------------------------------------------------- |
| 澄清结论 | 必需 | 事实来源 |
| Figma | 按需 | 提供链接时，通过 Figma MCP 读取，作为 UI Overview、功能模块表与 Story 设计稿引用的依据 |
| 历史 PRD / Epic | 可选 | 术语与措辞的一致性 |
| 团队知识库 | 可选 | 既有业务规则与约束 |

## 3. 工作流

```
- S1  加载 prd-template.md
- S2  收集并通读输入
- S3  撰写 1. Business Overview
- S4  撰写 Scope
- S5  撰写 2. Feature Explanation
- S6  撰写 3. User Story List
- S7  撰写第 4–10 章
- S8  补充附录与待确认清单
- S9  自检
- S10 交 PO 确认
```

### S1 加载需求文档模板

读取 [prd-template.md](references/prd-template.md)。把「## Document Information」及其之后的章节视为产物骨架：原样照抄顺序与标题，但**从每个标题与字段标签中去掉面向作者的 ` (optional)` / ` (Optional)` 标记**（它是写作说明，意为「本节可省略」，不是产物标题的一部分——例如 `### Scope (Optional)` → `### Scope`，`## 4. Non-Functional Requirements (Optional)` → `## 4. Non-Functional Requirements`，`• Reference document links (Optional):` → `• Reference document links:`）；必需/可选的区分只体现为撰写行为，不体现为可见标题文字；不要自行增删章节，也不要以其他方式改动官方标题。替换模板中所有 `{placeholders}`，不留残留。对于范围外的可选项，保留（已去标记的）标题并写 `—`（或「本周期不适用」）；不要删除该节。

**AI 参与首行（强制，模板中没有）：** 模板文件不含这一行——由你添加。产物的第一行必须正好是 `This document was created with AI assistance.`，单独一行，位于 `## Document Information` 上方，后接一个空行。它是强制的产物内容；即使模板省略了，也始终要加上。

**作者填写（真实人名，向用户询问）：** Document Information 中的 `Author` 字段与 Version Change Log 的 `Author` 列记录的是**生成该文档的真实人员**，不是 AI agent 名。定稿前向用户询问其姓名（例如用一句简短提示：「请输入本文档作者姓名」），并把该值原样填入两处；若用户拒绝或未给出姓名，留 `—`，不要编造人名。绝不要把「AI SDLC ... Agent」或任何 AI/agent 身份写进这些字段——AI 参与的披露由产物首行承载。

章节层级与措辞遵循官方「PRD Template」第 1 部分。撰写约束（可量化、无占位符残留、敏感信息）只在本 skill 的质量门禁中强制。

**版本历史填写约束**：模板的「## Version Change Log」表只记录**需求级变更**——一个需求对应一份 PRD，Confluence 只保留一个 PRD 页面，发布时只上传最新版本。

- 初始版本：一行 `A (Add) · Initial version`。
- 只有在发布之后发生**真实需求变更**（范围/目标/规则/Story 增删等业务层面变化）时，才新增一行 `M` 或 `D`；一次需求变更对应一行。
- 撰写与修订过程中的**本地迭代**（重新拆分/调序/合并 User Story、措辞微调、格式修正等「编辑点」）**不记录**为版本历史行——这些是保存在本地归档中的迭代快照，不进文档表格，也不随文档外发。
- 因此对于「同一需求的 PRD」，正常情况下版本历史**只有一行**（初始版本）；行数只在发生需求变更时增长，且行数等于需求变更次数，而不是本地修订次数。
- `Description` 列保持**简洁**：一个短语/短句概括本次变更（例如 `Initial version`、`Added points-eligibility filter Story`），而不是一整段或一串编辑点清单。

**不得写进产物的内容**（这些是给作者看的元信息，不是正式章节）：

- 文件标题「# PRD Template」
- 「faithful to the official template」「enforced by quality gates」「not written into the template」这类说明
- 模板中任何 `{花括号指引块}`（如 `{Describe the current pain points…}` 或 `{Break down stories by role + scenario + acceptance criteria.}` 这类章节填写说明）——用真实内容替换；绝不要把指引文字抄进产物
- 任何 **`Example`** 引用块（`> **\`Example\`**` …）——仅供作者参考；绝不要把示例内容写进产物
- 任何写给 Agent 的 HTML 注释或 skill 名

产物正文从第一行 `This document was created with AI assistance.`（由你添加，模板中没有）开始，紧接「## Document Information」。Confluence 页面标题由命名模板生成；不要另写一个 H1「PRD Template」。

### S2 收集并通读输入

澄清结论是事实来源；若采用了其中的某个假设，把它写进对应章节并标注 `[Assumption]`。

当输入包含 Figma 链接时，必须通过 Figma MCP（`figma` server）读取设计内容，作为 UI Overview、功能模块表与 Story 设计稿引用的事实依据；不要凭链接推断。读取流程见「Figma 设计稿处理」：单个链接可能包含多个画板，因此筛出与本 PRD 覆盖页面匹配的设计稿，下载为本地图片，并插入 2.3 与对应 Story 的设计稿字段。若读取失败（无权限、链接失效、授权过期），先通过 `mcp_auth` 重试；仍失败则登记进待确认清单，并在交接时在会话中说明哪些设计稿未获取到及原因——不要编造设计细节。

### S3 撰写 1. Business Overview

- 1.1 Background：当前问题 -> 业务影响 -> 为什么是现在
- 1.2 Purpose：每个目标都必须给出当前值 -> 目标值 -> 度量方式 -> 度量时间点；不要用「提升效率」这类未量化表述

### S4 撰写 Scope

Scope 的子块是**团队自身的交付维度**，由 profile 的 `doc.scope_dimensions` 驱动（APP 团队 → `Android` / `iOS`；CMS 团队 → `CMS`）。这是团队的交付范围，**不是**「本需求涉及哪些平台」的清单。为每个已配置的维度生成一个 `**{dimension}:**` 块；**绝不要硬编码平台，也绝不要输出团队没有的维度**（例如 CMS 的 PRD 不得出现 Android / iOS / 小程序）。

**选择性显示（仅限 Scope）：** 在团队自身的维度范围内，只显示本需求实际涉及的块——未涉及的维度整块移除（`**{dimension}:**` 标题及其表格），不要用 `—` 保留。若团队的维度一个都不涉及，保留 `### Scope` 标题并在其下写 `—`。优先级只用 P1 / P2。

> 该选择性显示规则**只**适用于 Scope 内的维度块。其余所有可选章节/条目遵循通用规则：保留标题并写 `—` 作为检查留痕；不要删除它们。

### S5 撰写 2. Feature Explanation

- 2.1 产品架构图：用 mermaid 绘制，遵循下面的「图表规范」，确保本地与发布后都能渲染
- 2.2 User Journey（配流程图，同样遵循「图表规范」）
- 2.3 UI Overview：按模板，把每个页面列为一条 bullet，附其高保真设计稿/线框图图片与 Figma 链接（例如 `• **{Screen name}:** {design image} — {Figma link}`）；多个页面重复为多条 bullet。每个页面保持为图片 + 标题 + 1–3 句简短概述（它是什么、关键交互/状态）；像素级规格（尺寸、颜色、字号、圆角、渐变）放进 2.4 的表格或留给 Figma 链接，不进 2.3。多个页面共用一个 Figma 链接时，在顶部给出一次，不要逐页重复。存在 Figma 链接时，按「Figma 设计稿处理」下载并插入本 PRD 覆盖页面的设计图；图片放进正文，不要用文字说明替代图片；读取失败时按 S2 处理
- 2.4 功能模块表：每个 UI Section 一张表，每个元素一行；Operation Logic 写「用户动作 -> 系统响应」而不是实现；Data Requirement 写字段名与校验；Performance Requirement 必须可量化（指标名 + 阈值 + 度量条件），不要含糊描述

### S6 撰写 3. User Story List

按 prd-template.md 的 `## 3. User Story List` 骨架填写。不要把开头的 `{Break down stories by role + scenario + acceptance criteria.}` 指引抄进产物——直接进入 Story 块。不要添加模板未定义的说明句、引导语或子章节。

每个 Story 只填其模板块中定义的字段。**Story 1** 包含用户故事句式（形如 `As a {role}, for {scenario}, I want to {action}, so that {value}.`）、`Detailed requirement description`、`{Identify and insert the Figma design and link.}` 以及带编号 AC 的 `Acceptance Criteria`。**Story 2 及之后**遵循模板中更精简的骨架（除模板块本身包含，否则不写 `Detailed requirement description`）。`Detailed requirement description` 写成一句引导 + 按字段或按场景的 bullet，而不是一大段密集文字，并且不要复述 2.4 / 业务规则 / AC 中已有的规则——改为引用它们。AC 必须表达前置条件/动作/可观测结果三要素，且可还原为测试用例；不要求固定关键字格式。Figma 设计稿字段给出简短的核心要点概述，加上本 Story 覆盖页面的设计图与链接（保留该 Story 自己的链接，使其可独立阅读；不要复制 2.3/2.4 中已有的像素级规格），遵循「Figma 设计稿处理」。

### S7 撰写第 4–10 章

为每项 NFR 给出量化指标（性能、兼容性、离线与可用性、安全、无障碍）；安全部分遵循最小权限原则，并说明数据分级与日志留存；随后撰写业务规则与约束、数据需求、依赖、风险与开放项、优先级排序。

### S8 补充附录（待确认项不进正文）

按模板的 bullet 格式填写附录（`• Jira link:`、`• Reference document links (Optional):` 等）。**Jira 链接只指向本 PRD 对应的唯一交付 Epic**（类型 = Epic；绝不要填 Story、Sub-task 或 Initiative 的 key）。只使用澄清阶段确认的 Epic key（来自 Eval Agent 状态的 `jira_epic`）；若撰写时 Epic 尚未确认，该字段留空——不要从原始需求中引用的业务参考 Story 推断。业务上下文的 Story key（例如原始需求工单）可以放在 `• Reference document links (Optional):` 下并给出 browse URL，不要放在 `• Jira link:` 下。

**附录链接格式**（两种在发布时都可用；优先用 markdown 链接以获得可读标签）：
- 优先：`[GCD-400](https://marriottcloud.atlassian.net/browse/GCD-400)` 或中文列表 `- **Jira link**：[GCD-400](url)`
- 也接受：裸 URL `https://…/browse/GCD-400`（发布脚本会自动加链接并规范化 Epic 标签）
- `• Jira link:` 留空也可以 —— `prd-publish` 会按 `--epic` 注入

附录的每个链接字段，有值就填，没有就留空；不要写「后续由 XX 补充」或「TBD」这类说明文字。
待确认清单不写进 PRD 正文，也不发布到 Confluence；待确认项只在 S10 交接时在会话中逐条列出（带责任人）。

### S9 自检

按第 5 节的质量门禁逐条核验。

### S10 交 PO 确认

在会话中呈现产物与待确认清单（每项标注责任人，只存在于会话中，不写进文档），并且**必须**把下一步摆成两个并列选项供 PO 选择，平等呈现——不要只提发布，也不要把「转 PDF」弱化成脚注或省略：

- 发布：进入 PRD 发布步骤（PO 确认后发布/同步到 Confluence）。
- 本地转 PDF：把定稿的本地 `.md` 离线转换为排版良好、可读的 PDF，供本地评审、归档或发给不使用 Confluence 的人；不修改源文件，也不发布。

即使本轮只是对定稿 PRD 的一次本地修订（例如只重写 AC 或调整措辞），修订完成也算再次到达这个收尾步骤，仍然必须呈现上面两个并列选项——不要跳过。

撰写完成后停止并等待 PO 确认；不要自动进入下一步。

## 4. 强制规则

| 规则 | 说明 |
| ------------- | ---------------------------------------------------- |
| 模板优先 | 章节顺序与标题从「## Document Information」起遵循 prd-template.md；产物还要在其上方前置一行 `This document was created with AI assistance.`（模板中没有）。**在产物中从标题与字段标签去掉面向作者的 ` (optional)` 标记**（例如 `### Scope (Optional)` → `### Scope`）——它是写作说明，不是可见标题文字。模板文件的 H1 与作者说明不属于产物。只填模板已有的章节与字段；不要添加模板未定义的说明句、引导语、注释或子章节。绝不要把 `{指引块}`、**`Example`** 引用块或 HTML 注释抄进产物 |
| AI 首行 | 产物第一行正好是 `This document was created with AI assistance.`（单独一行，位于 `## Document Information` 上方）；这是由 skill 添加的强制产物内容，模板中并不存在 |
| 真实作者 | `Author`（Document Information + Version Change Log 列）是生成该文档的真实人员——向用户询问姓名并原样填写；绝不要写 AI/agent 名（例如「AI SDLC ... Agent」）。若未给出姓名，留 `—` |
| 未涉及的可选项 | 对未涉及的可选条目/章节，保留标题并写 `—`（作为「已评估、本周期不需要」的检查留痕）；需要整句时写「本周期不适用」；不要删除该节或该行。**例外（仅限 Scope）：** `### Scope` 内的维度块由 profile 的 `doc.scope_dimensions` 驱动，采用选择性显示——未涉及的维度块整块移除（见 S4） |
| 不编造可选内容 | 没有需求/澄清依据的可选项，不要主动生成内容；只有需求、澄清结论或用户明确要求时才写，否则写 `—` |
| 显式标注假设 | 若采用了澄清结论中的某个假设，把它写进对应章节并标注 `[Assumption]` |
| 只写 what 与 why | how 留给后续的技术方案步骤（PRD 级与 Story 级详细） |
| 目标可量化 | Purpose 与 Performance Requirement 必须有数字、指标与度量条件 |
| 不硬编码常量 | 模板、命名、维度、状态与语言来自团队配置；不要把团队标识硬编码进产物 |
| 图表可渲染 | 所有 mermaid 图遵循下面的「图表规范」，在本地与发布后都能正确显示 |

### 图表规范

产出任何 mermaid 图（架构图、流程图、时序图等）时，逐条遵循：

| 规则 | 说明 |
|------|------|
| 图类型与方向 | 第一行声明图类型与方向（如 `flowchart TD`、`sequenceDiagram`）；一张图只表达一个视角；节点过多时拆成多张图 |
| 节点文本加引号 | 节点文本一律用双引号包裹：`A["MBY Audio H5 页面"]`。含空格、括号、斜杠、中英混排或标点的文本不加引号会触发 Lexical error |
| 边标签加引号 | 边标签同样加引号：`E -->|"选择章节"| F` |
| 不用 HTML 换行 | 不要在节点文本中使用 `<br/>` 等 HTML 标签；需要换行时，把额外信息拆到括号里或单独节点，例如 `E["Audio Playlist (新增: 章节列表)"]` |
| 节点 ID 用 ASCII | 节点 ID 用 ASCII（`A`/`B`/`S1`）；中文只放在加引号的显示文本里；ID 在一张图内唯一 |
| 处理特殊字符 | 引号、尖括号等特殊字符用等价写法（如实体记法）替换或转义，避免破坏语法 |
| 判定/分支完整 | 判定节点 `X{"…?"}` 的每条分支边都带条件标签，覆盖全部出口（true/false 等），不留悬空分支 |
| 渲染自检 | 完成后用支持 mermaid 的预览器（VS Code / Cursor 的 mermaid 插件，或 mermaid live）确认无语法错误、无截断，再定稿。部分轻量预览器（如 MarkText）在连续多张图时有重叠 bug；若出现重叠，以插件或发布后的图片为准——这不是内容问题 |
| 发布一致性 | Confluence 没有 Mermaid 插件，因此发布步骤通过 mmdc 把图渲染成高分辨率 PNG 附件并内联（独立段落、固定宽度），而本地 `.md` 保留 mermaid 源码；两者语义一致。发布要求 `mermaid_pending` 为空；发布机器需要渲染工具链 —— AI-SDLC 运行时下的离线包（`runtime/tools/` 的 mmdc + Chromium，无网络 / 无系统 Chrome）或退而使用 Node.js（`npx`）跑 mmdc |

### Figma 设计稿处理

存在 Figma 链接时（2.3 UI Overview、Story 设计稿字段），读取设计事实并产出本地设计图插入正文；不要用文字说明替代图片。图片保存到调用方指定的输出路径。

| 步骤 | 约束 |
|------|------|
| 定位 | 从链接中提取 `fileKey` 与 `nodeId`（URL 中的 `1-3` 对应节点 `1:3`）；读取画板结构、页面状态、组件与文案作为事实依据；不要凭链接推断 |
| 筛选 | 单个节点可能包含多个画板；只取与本 PRD 覆盖页面匹配的；不要导出无关画板 |
| 导出 | 图片保存到调用方指定的 PRD 图片目录，使用语义化英文名；尺寸与格式按「设计图适配」控制 |
| 引用 | 在 2.3 的对应页面与 Story 设计稿字段中，用 Markdown 图片语法引用本地图片（路径相对于 PRD 文件），并保留该页面的 Figma 链接。2.3 中给出图片 + 标题 + 1–3 句简短概述（不含像素级规格，那些放 2.4 或链接）；多个页面共用一个链接时，在顶部给出一次而不是逐页重复 |
| 完整性 | PRD 覆盖的每个页面都必须有对应图片，与 PRD 一同保存，供发布步骤作为附件上传 |
| 失败 | 通过 `mcp_auth` 重试后仍失败，就在该字段登记为待确认，并在交接时在会话中说明哪些设计稿未获取到及原因；不要编造设计细节 |

#### 设计图适配

设计图的目标是「在文档预览与发布附件中可读」，不是像素级保真；控制单图与总体大小，避免加载变慢或超出附件限制。

| 维度 | 约束 |
|------|------|
| 分辨率 | 按用途选取：文档内嵌用低倍率（移动端画板 1x），只有需要放大核实细节时才用高倍率 |
| 格式 | 照片/渐变用有损格式（如 JPEG）大幅压缩体积；大面积纯色、文字、图标或需要透明时用无损格式（如 PNG） |
| 宽度 | 移动端截图在约 320–480px 下可读；不要超过承载文档的显示宽度 |
| 体积 | 单图与单文档图片总体积保持在承载平台的附件与渲染限制内；超出时先降分辨率或换有损格式，再降质量，保持文字与关键元素清晰 |
| 同步 | 改动文件名或扩展名后，更新正文中所有引用，保持链接有效 |
| 工具 | 使用运行环境中可用的图像处理能力；不要绑定特定命令或平台；保持跨平台一致 |

## 5. 质量门禁

- 从「## Document Information」起逐节与 prd-template.md 对照：章节完整、顺序一致、无空章节
- 产物第一行正好是 `This document was created with AI assistance.`（单独一行，位于 `## Document Information` 上方）
- `Author`（Document Information + Version Change Log）是真实人员，不是 AI/agent 名（无「AI SDLC ... Agent」残留）
- 没有超出模板添加的说明句、引导语或子章节；绝不要把 `{指引块}`、**`Example`** 引用块或 HTML 注释抄进产物
- 无模板元信息泄漏：「# PRD Template」「faithful to the official template」「enforced by quality gates」；无 `{指引块}` 残留；无 **`Example`** 标记残留（按 G2a）；无 HTML 注释残留；**不要**把业务领域术语本身（Bonvoy、Marriott 等）当作泄漏
- 任何标题或字段标签中都没有遗留面向作者的 ` (optional)` / ` (Optional)` 标记（它已从产物中去掉，例如 `### Scope`、`## 4. Non-Functional Requirements`、`• Reference document links:`）
- 无 `[Enter ...]` / `TBD` / `TODO` 残留
- 版本历史表只含需求级变更：初始版本只有一行，没有本地迭代（重新拆分/调序/措辞微调等编辑点）产生的版本行
- 目标可量化；AC 无含糊词，可还原为测试用例
- 所有示例数据都是虚构的，不含真实密钥、内部域名或真实会员 ID
- 同一概念全文用词一致
- 多语言字段说明了缺失译文时的兜底策略
- 所有 mermaid 图通过「图表规范」自检
- 存在 Figma 链接时，2.3 UI Overview 与相关 Story 已按「Figma 设计稿处理」插入本地设计图；读取失败项已登记为待确认，正文没有用文字说明替代图片。2.3 与 Story 设计稿字段保持简洁（图片 + 标题 + 简短概述），不承载像素级规格（那些在 2.4 或链接里），多个页面共用的 Figma 链接只给一次，不逐页重复
- 设计图的分辨率/格式/宽度/体积按「设计图适配」控制，重命名或改扩展名后正文引用已同步、链接有效

详见 [quality-gates.md](references/quality-gates.md)。

## 6. 输出

1. 产物文件，按团队的需求文档命名规则命名；其结构与标题从「## Document Information」起必须与 prd-template.md 一致（并在其上方前置强制首行 `This document was created with AI assistance.`），所有 `{placeholders}` 已替换、无残留；模板文件的 H1 或作者说明不得写进产物
2. 待确认清单，每项标注责任人（仅在会话中呈现，不写进产物文件，不发布）
3. 下一步建议：PRD 发布步骤（PO 确认后）

## 7. 相关

- 上游：requirement-clarify
- 下游：prd-publish
- 并列选项：md-to-pdf（把定稿的本地 PRD 转为 PDF，供本地评审/归档）
- references/prd-template.md
- references/quality-gates.md
