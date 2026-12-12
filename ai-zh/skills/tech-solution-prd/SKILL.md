---
name: tech-solution-prd
description: >-
  按 PRD 模板撰写 PRD 级技术方案：边界、端到端架构、
  关键流程、接口与数据契约概览、依赖及 STB/ARB 触发判定、
  交付与非功能需求、风险、评审结论。本层级不做任务
  拆解。技术栈、代码仓库与评审触发条件
  全部遵循团队配置。当用户要求 PRD 级技术方案、高层
  设计，或某个功能的架构方案时使用；
  触发词：prd tech solution / HLD / PRD 技术方案 / 高层设计 / 架构方案。
metadata:
  agent: Tech Solution Agent
---

# Tech Solution — PRD 级

PRD 级高层技术方案，在需求收集与设计阶段基于 PRD 产出，用于确定实现方向、架构与边界，供 TL 评审，并回写到 PRD 附录中的技术方案链接。

| 维度 | 说明 |
| --- | ------------------------------------------------------------------ |
| 定位 | PRD 粒度的架构图、技术选型、关键接口定义与整体设计 |
| 输入 | PRD（含 Figma 链接）、代码仓库上下文、已有接口文档 |
| 产出 | 一份 PRD 级技术方案（对齐模板的 7 个章节），发布到 Confluence 并回写到 PRD |
| 判定 | 判断引入新的云服务 / 第三方库是否触发 STB / ARB；无法定论的复杂点转成 spike ticket |
| 边界 | 只定方向与边界，不做任务拆解（任务拆解属于 Story 级详细方案）；接口示例一律用 mock，不含真实密钥 / 内部域名 / 会员 ID |

模板：[tech-solution-prd.md](references/tech-solution-prd.md)

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

| 定位 | Key |
| -------- | ------------------------------------------------------- |
| 图表语言 | 默认 mermaid |

## 1. 前置

| #   | 条件 |
| --- | ---------------------- |
| 1   | 已有需求文档（PRD），且带 Figma 链接 |
| 2   | 已阅读相关代码仓库上下文与已有接口文档 |

> Figma 设计稿阅读：存在 Figma 链接时，必须通过 Figma MCP 读取设计内容，作为架构、组件边界与契约的依据，而不是只从链接推断；读取失败记为风险，不要编造。

## 2. 工作流

> 撰写前先在会话内澄清待定问题，并理解 PRD 与代码上下文，再按模板撰写。

**AI 参与首行（强制，模板中没有）**：模板文件不含这一行——由你补上。产物的第一行必须正好是 `This document was created with AI assistance.`，独占一行，位于 `## Document Information` 之上，后跟一个空行。它是强制的产物内容；即使模板里没有，也始终补上。

**Author 填写（真实人名，向用户询问）**：Document Information 中的 `Author` 字段与 Version Change Log 的 `Author` 列记录的是**生成文档的真实人员**，不是 AI agent 名称。定稿前向用户询问姓名（例如「请输入本文档作者姓名」），并把取值原样填入这两处；若未提供姓名，留 `—`。绝不要把「AI SDLC ... Agent」或任何 AI / agent 身份写进这些字段——AI 参与声明由产物首行承载。

```
- S1 Document Information + 版本历史表（A/M/D）；`Description` 列保持简洁（用一个短语概括变更，例如 `Initial version`），不要写成整段
- S2 第 1 章 背景与业务目标（承接 PRD，说明「为什么是现在」）
- S3 第 2 章 边界（In Scope / 关键场景 / 约束）
- S4 第 3 章 核心技术方案（架构图 + 主流程 + 契约概览）
- S5 第 4 章 依赖（含 STB/ARB 触发判定行）
- S6 第 5 章 交付与非功能需求（含上线后监控、版本兼容策略）
- S7 第 6 章 风险与待定项
- S8 第 7 章 评审结论（只留表头行空着，由评审人手工填写）
- S9 自检 + 交 TL 确认
```

### S3 边界

- **In Scope**：本 PRD 覆盖的能力 / 场景
- **关键场景**：主要使用场景清单
- **约束**：性能、平台、时间等约束（补上团队技术栈的兼容性与覆盖范围要求）

### S4 核心技术方案

| 子项 | 要求 |
| ---------------- | ------------------------------------------------------------ |
| 整体架构 | 模块划分、上游 / 下游依赖、数据流，并配架构图（图表语言按团队配置，默认 mermaid）；可引用 Confluence 地址 |
| 关键流程 / 时序 | 端到端主流程 + 整体功能时序图（可选） |
| 接口与数据契约 | 只定边界（接口 / 方法 / 用途 / 上下游）；字段级留给 Story 级详细方案 |
| 后端技术方案 | 可选 |
| 关键用例的兜底 | 可选 |

引用代码事实时给出真实路径（仓库按团队实际代码库）；没找到时写「no existing implementation found」，不要编造检索结果。

### S5 依赖（必须给出 STB/ARB 判定）

逐行填写模板第 4 章的表格；STB/ARB 触发判定行必须给出结论。
逐项走查评审触发条件；某项为空表示该变更项不适用。

无法确定时按「触发」处理（保守）；判定为触发的项必须在发布计划中预留评审时间。
无法定论的技术点记为 spike ticket 去调研（说明问题、验证方式、time box、决策标准）。

### S6 交付与非功能需求

| 行 | 要点 |
| ---------- | -------------------------------- |
| 非功能需求 | 性能 P95、稳定性、兼容性、缓存与鉴权 |
| 发布依赖 | 需要加 safelist 的接口、完整配置项清单、缓存刷新范围与时机 |
| 发布计划 | 发布节奏与放量方式，按团队发布约定撰写 |
| 上线后监控 | 埋点 + 性能与稳定性指标 + 发布成功率 |
| 版本兼容策略 | 新旧版本并存时的兼容处理 |

## 3. 强制规则

| 规则 | 说明 |
| ------------ | ----------------------------------------------------------------- |
| 不做任务拆解 | 任务拆解属于 Story 级详细方案 |
| 接口示例必须是 mock | 域名用 `api.example.com`；做法按团队示例数据约定 |
| 架构图用 mermaid | 便于 Confluence 渲染与 diff |
| 引用真实代码路径 | 引用前先实际检索 |
| 不要估点 | 只给影响范围与建议拆分方向；点数由 DEV/QA/PO 确定 |
| 不要写业务规则 | 业务规则属于 PRD；技术方案只写技术实现 |
| 不要删章节 | 未涉及的可选项 / 章节，保留标题并写 `—`（作为「已评估、本期不需要」的清单留痕）；需要整句时用「Not applicable this cycle」；不要删掉该章节 |
| 不编造可选内容 | 没有需求 / 澄清依据时，不要主动生成可选项的内容；只有需求、澄清结论或用户明确要求时才写，否则写 `—` |
| 忠于模板 | 正文从「## Document Information」开始（并在其上方加上强制首行 `This document was created with AI assistance.`，模板中没有这一行）；**产物中每一处标题与字段 / 行标签都要去掉面向撰写者的 ` (optional)` 标记**（它是「可以省略」的撰写提示，不是可见的标题文字——例如 `## 6. Risks and Open Items (optional)` → `## 6. Risks and Open Items`，`STB / ARB Trigger Assessment (optional)` → `STB / ARB Trigger Assessment`）；只填模板已有的章节与字段，不要增加模板未定义的说明句、引导语、注释或子章节。绝不要把 `{guidance blocks}`、`> **`Example`**` 引用块或 HTML 注释抄进产物；模板文件的标题与撰写者提示不属于产物 |
| AI 首行 | 产物第一行正好是 `This document was created with AI assistance.`（独占一行，位于 `## Document Information` 之上）；这是由本 Skill 补上的强制产物内容，模板中没有 |
| 真实作者 | `Author`（Document Information + Version Change Log 列）是生成文档的真实人员——向用户询问姓名并原样填入；绝不要写 AI / agent 名称（例如「AI SDLC ... Agent」）。若未提供姓名，留 `—` |

## 4. 质量门禁

- 7 个章节齐全，没有空章节
- 产物第一行正好是 `This document was created with AI assistance.`（独占一行，位于 `## Document Information` 之上）
- `Author`（Document Information + Version Change Log）是真实人员，不是 AI / agent 名称（没有「AI SDLC ... Agent」残留）
- 正文从「## Document Information」开始，没有在模板之外增加说明句、引导语或子章节
- 没有 `{guidance block}` 残留、没有 `> **`Example`**` 引用块残留、没有 HTML 注释残留；**不要**把业务领域术语本身（Bonvoy、Marriott 等）当成泄漏
- 任何标题与字段 / 行标签中都没有残留面向撰写者的 ` (optional)` 标记（它在产物中被去掉，例如 `## 6. Risks and Open Items`、`STB / ARB Trigger Assessment`）
- 没有 `[Enter ...]` / `{feature_name}` / `{author}` / `TODO` 占位符残留
- 存在架构图（mermaid 或 Confluence 引用）
- STB/ARB 触发判定行有明确结论（不确定时按触发处理）
- 已写上线后监控与版本兼容策略
- 风险与待定项有 Owner 和截止时间
- 评审结论表只保留表头与空行，评审前不预填（内容由评审人在评审时手工填写）
- 没有真实密钥 / 内部域名 / 真实会员 ID

## 5. 输出

命名按团队标题格式。
交接后停下来等 TL 确认（回写 PRD 附录链接在 TL 确认后直接执行；不需要 PO 确认）。确认后，**必须**把下一步列为两个并行选项，平等呈现——不要只提发布，也不要把「转 PDF」弱化成脚注或省略：

- 发布：进入技术方案发布步骤（prd 模式）。
- 本地转 PDF：把定稿的本地 `.md` 离线转成易读、排版良好的 PDF，供本地评审、归档，或发给不使用 Confluence 的人；不修改源文件，也不发布。

即使本轮只是对定稿方案做了一次本地修改，改完也算再次到达这个收尾步骤，仍然必须呈现上面两个并行选项——不要跳过。

## 6. 相关

- 模板：references/tech-solution-prd.md
- 上游：prd-authoring（PRD）
- 下游：tech-solution-detail（细化）、tech-solution-spike（调研）、tech-solution-publish
- 并行选项：md-to-pdf（把定稿的本地技术方案转成 PDF，供本地评审 / 归档）
