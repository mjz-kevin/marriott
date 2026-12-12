---
name: tech-solution-spike
description: >-
  按官方调研模板撰写 Spike / 调研技术方案：背景与
  调研目标、评估维度、至少 2–3 个方案对比、PoC 验证、
  选型结论及其对估点与排期的影响、待定项、评审
  结论。当用户有 spike ticket 或尚未定论的技术问题，并要求做
  可行性研究、技术调研或方案对比时使用；
  触发词：research spike / PoC / spike 调研 / 可行性 / 技术选型 / 方案对比。
metadata:
  agent: Tech Solution Agent
---

# Tech Solution — Spike / 调研

Spike / 调研技术方案，在 Refinement 阶段针对无法直接定论的技术点产出，给出可落地的结论，供 TL 评审与后续设计使用。

| 维度 | 说明 |
| --- | ------------------------------------------------------- |
| 定位 | 评估技术可行性、对比候选路线、量化选型成本，并在 time box 内收敛到选型结论 |
| 输入 | spike ticket（含需要调研的问题）、约束与决策标准 |
| 产出 | 一份调研方案（对齐模板的 7 个章节），含方案对比、PoC 验证与选型结论；结论回写到 spike ticket |
| 边界 | 不展开到字段级设计（需要字段级设计时转入 Story 级详细方案）；不估点，只给对估点的影响；接口示例一律用 mock |

模板：[tech-solution-spike.md](references/tech-solution-spike.md)

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

## 1. 前置

| #   | 条件 |
| --- | ---------------------------------------------------- |
| 1   | 已有 spike ticket（工单类型按团队 Jira 约定），写明需要调研的问题，并已确认「无法直接定论」 |
| 2   | 已确认 time box（建议 <= 1 个 Sprint）与决策标准 |

## 2. 工作流

**AI 参与首行（强制，模板中没有）**：模板文件不含这一行——由你补上。产物的第一行必须正好是 `This document was created with AI assistance.`，独占一行，位于 `## Document Information` 之上，后跟一个空行。它是强制的产物内容；即使模板里没有，也始终补上。

**Author 填写（真实人名，向用户询问）**：Document Information 中的 `Author` 字段与 Version Change Log 的 `Author` 列记录的是**生成文档的真实人员**，不是 AI agent 名称。定稿前向用户询问姓名（例如「请输入本文档作者姓名」），并把取值原样填入这两处；若未提供姓名，留 `—`。绝不要把「AI SDLC ... Agent」或任何 AI / agent 身份写进这些字段——AI 参与声明由产物首行承载。

```
- S1 Document Information + 版本历史表；`Description` 列保持简洁（用一个短语概括变更，例如 `Initial version`），不要写成整段
- S2 第 1 章 背景与调研目标（问题 / 关键问题 / 约束）
- S3 第 2 章 评估维度（6 个维度，可扩展）
- S4 第 3 章 方案对比（>=2 个方案，每个 6 要素 + 对比矩阵）
- S5 第 4 章 验证过程（PoC：方法 / Demo+数据 / 结论）
- S6 第 5 章 选型结论与推荐（推荐 + 落选原因 + 对估点 / 排期的影响）
- S7 第 6 章 待定项与风险
- S8 第 7 章 评审结论（只留表头行空着，由评审人手工填写）
- S9 自检 + 交 TL 确认
```

### S2 背景与调研目标

- 要解决的技术问题 / 不确定性
- 调研目标（需要回答的关键问题，必须可定论）
- 约束（性能、兼容性、时间、依赖）

### S3 评估维度（模板的 6 项，逐项填写）

实现复杂度 | 多端 / 多实现一致性 | 性能 | 可维护性 / 可扩展性 | 依赖与风险 | 可复用性

- 「多端 / 多实现一致性」= 团队技术栈覆盖的各端是否产出一致的业务结果
- 「性能」= 卡顿、CPU / 内存、响应延迟；指标约定遵循团队技术栈

### S4 方案对比

每个方案填全 6 要素：思路概述 / 架构（配图）、关键实现点、优点 / 缺点、多端一致性影响、依赖与风险、可复用性。

- 至少 2 个方案。只有一个方案时，在正文中说明「为什么没有备选方案」
- 方案 >=2 个时，补一个对比矩阵

### S5 验证过程（PoC）

对每个被验证的方案，给出：验证方法、Demo / 数据、关键结论。
PoC 代码落在团队实际代码仓库中，且构建命令必须能跑通。

### S6 选型结论与推荐

- 推荐方案 + 核心理由
- 落选方案的原因
- 对估点 / 排期的影响（给出区间与影响范围；最终点数由 DEV/QA 确定）
- 关于 Story 拆分的建议（是否需要独立 Story）

## 3. 强制规则

| 规则 | 说明 |
| ----------- | ----------------------------------------------------------------- |
| time box 是硬约束 | 超过 time box 仍未收敛 -> 停在「待定项与风险」，交 TL 决策，不要无限延期 |
| 不展开到字段级设计 | 需要字段级设计时，结论转入单独的 Story 级详细方案 |
| 决策标准优先 | 没有决策标准的调研不开工 |
| 结论必须是单一选择 | 对比之后必须给出推荐；无法做单一选择时，说明评估维度或数据不足 |
| 不要估点 | 只给对估点的影响；点数由 DEV/QA 确定 |
| 示例数据必须是 mock | 与其他方案层级一致 |
| 忠于模板 | 正文从「## Document Information」开始（并在其上方加上强制首行 `This document was created with AI assistance.`，模板中没有这一行）；**产物中每一处标题与字段 / 行标签都要去掉面向撰写者的 ` (optional)` 标记**（它是「可以省略」的撰写提示，不是可见的标题文字——例如 `## 6. Open Items and Risks (optional)` → `## 6. Open Items and Risks`，`### Option C: {Name} (optional)` → `### Option C: {Name}`）；只填模板已有的章节与字段，不要增加模板未定义的说明句、引导语、注释或子章节。绝不要把 `{guidance blocks}`、`> **`Example`**` 引用块或 HTML 注释抄进产物；模板文件的标题与撰写者提示不属于产物 |
| AI 首行 | 产物第一行正好是 `This document was created with AI assistance.`（独占一行，位于 `## Document Information` 之上）；这是由本 Skill 补上的强制产物内容，模板中没有 |
| 真实作者 | `Author`（Document Information + Version Change Log 列）是生成文档的真实人员——向用户询问姓名并原样填入；绝不要写 AI / agent 名称（例如「AI SDLC ... Agent」）。若未提供姓名，留 `—` |
| 不要删章节 | 未涉及的可选项 / 章节，保留标题并写 `—`（作为「已评估、本期不需要」的清单留痕）；需要整句时用「Not applicable this cycle」；不要删掉该章节 |
| 不编造可选内容 | 没有需求 / 澄清依据时，不要主动生成可选项的内容；只有需求、澄清结论或用户明确要求时才写，否则写 `—` |

## 4. 质量门禁

- 7 个章节齐全，没有空章节
- 产物第一行正好是 `This document was created with AI assistance.`（独占一行，位于 `## Document Information` 之上）
- `Author`（Document Information + Version Change Log）是真实人员，不是 AI / agent 名称（没有「AI SDLC ... Agent」残留）
- 正文从「## Document Information」开始，没有在模板之外增加说明句、引导语或子章节
- 没有 `{guidance block}` 残留、没有 `> **`Example`**` 引用块残留、没有 HTML 注释残留；**不要**把业务领域术语本身（Bonvoy、Marriott 等）当成泄漏
- 任何标题与字段 / 行标签中都没有残留面向撰写者的 ` (optional)` 标记（它在产物中被去掉，例如 `## 6. Open Items and Risks`、`### Option C: {Name}`）
- 方案 >= 2 个，每个都填全了 6 要素
- 对比矩阵已填写（方案 >=2 个时）
- PoC 有验证方法和关键结论
- 推荐方案 + 落选原因 + 对估点 / 排期的影响都已给出
- time box 与决策标准在正文中可见

## 5. 输出与回写

命名按团队标题格式。交 TL 确认后，**必须**把下一步列为两个并行选项，平等呈现——不要只提发布，也不要把「转 PDF」弱化成脚注或省略：

- 发布：进入技术方案发布步骤（spike 模式），把结论回写到 spike ticket（Jira 写入动作由具备 Jira 写权限的建单步骤执行，见权限说明）。
- 本地转 PDF：把定稿的本地 `.md` 离线转成易读、排版良好的 PDF，供本地评审、归档，或发给不使用 Confluence 的人；不修改源文件，也不发布。

即使本轮只是对定稿方案做了一次本地修改，改完也算再次到达这个收尾步骤，仍然必须呈现上面两个并行选项——不要跳过。

## 6. 相关

- 模板：references/tech-solution-spike.md
- 上游：spike ticket（在 Refinement 阶段记录的调研问题）
- 下游：tech-solution-detail（结论细化）、tech-solution-publish
- 并行选项：md-to-pdf（把定稿的本地技术方案转成 PDF，供本地评审 / 归档）
