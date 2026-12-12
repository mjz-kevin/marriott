<!-- ppt-master-schema: design-spec/v1 -->
# Marriott MCP Gateway 方案调研 - Design Spec

## I. Project Information

| Item | Value |
| --- | --- |
| Project Name | mcp_gateway_proposal |
| Canvas Format | ppt169 (1280×720) |
| Page Count | 5 |
| Primary Language | zh-CN |
| Target Audience | 研发管理层与技术负责人，以及参与调研讨论的安全、平台团队 |
| Communication Intent | 方案调研汇报：说明为什么自研一个统一 MCP（用户只装一个，网关用本人凭证直连各系统 REST API）和 AI 专用 token 的设计，用原型实测确认可行性，再按方案设计给出工作排期与资源 |
| Desired Audience Outcome | 听众理解网关直连 REST API 的架构与 AI 专用 token，确认方案可行，清楚 2 名开发 14 周的排期与配合方 |
| Core Message / Ask / Action | 装一个 MCP，接入所有内部系统；一个 AI 专用 token 可追溯到申请人；原型已用真实凭证验证，2 名开发 14 周可完成 P1 试点 |
| Delivery Context | 主要为有主讲的 10 分钟方案调研汇报会；次要为会后独立阅读的立项材料 |
| Artifact Afterlife | 作为立项审批依据、安全评审输入和后续开发的方案基线 |
| Reading Mode | balanced |
| Content Strategy | balanced default（未指定，按 pyramid 重组源材料，保留全部实质内容） |
| Design Style | custom mode（pyramid 基底 + 章节编号）· 浅灰底 + KPMG 深蓝标题带 |
| AI Image Acquisition Path | not applicable |
| Generation Mode | continuous |
| Spec Refinement | disabled |
| Speaker Notes | enabled — final Stage-2 proactive policy |
| Custom Animations | disabled — final Stage-2 proactive policy |
| Narration Audio | disabled — final Stage-2 proactive policy |
| Created Date | 2026-11-20 |

## II. Canvas Specification

| Property | Value |
| --- | --- |
| Format | PPT 16:9 |
| Dimensions | 1280 × 720 |
| viewBox | `0 0 1280 720` |
| Margins | 64 px left/right, 48 px top/bottom |
| Content Area | x 64–1216, y 48–672 |

## III. Visual Theme

### Theme Style

- **Mode**: custom
- **Mode References**: pyramid
- **Mode Behavior**: 以 pyramid 为基底，用一条贯穿全篇的「请求链路」视觉主线串联：每页标题都是结论，链路标记随章节推进（背景 → 方案 → 身份 → 可行性 → 排期），结尾给出工作排期与下一步。
- **Visual style**: custom
- **Visual Style References**: editorial, swiss-minimal
- **Visual Style Behavior**: 浅灰底 + KPMG 深蓝标题带：页面为浅灰 #F2F4F7，顶部（封面为上半部）一条 KPMG 深蓝 #00338D 色带承载白字标题、眉题与章节进度，亮蓝 #00B8F5 只用于带内竖线与眉题；内容区为白色卡片配黑字，KPMG 蓝 #005EB8 只点亮关键词与编号，KPMG 浅蓝 #0091DA 用于连线与图表；扁平无阴影。
- **Theme**: KPMG 深蓝整页，半透明白色分层面板，亮蓝点亮关键信息
- **Tone**: 专业、克制、有质感

**Motif**: 图纸外框 + 右下角图签；页顶请求链路（背景 · 方案 · 身份 · 可行性 · 排期）以方形节点标出当前章节（琥珀实心）。

### Color Scheme

| Role | HEX | Purpose |
| --- | --- | --- |
| Background | #F2F4F7 | 浅灰页面 |
| Secondary background | #FFFFFF | 白色内容卡片 |
| Primary | #1B1F24 | 标题与正文（内容区） |
| Accent | #005EB8 | KPMG 蓝：内容区关键词与编号 |
| Secondary accent | #0091DA | KPMG 浅蓝：连线、图表条 |
| Body text | #1B1F24 | 正文 |
| Secondary text | #5B6675 | 注释、来源、页脚 |
| Divider | #C9D2DD | 细规则线、表格线 |
| Band | #00338D | KPMG 深蓝标题带（白字） |
| Band accent | #00B8F5 | 标题带内竖线与眉题 |

Semantic roles: positive #00A3A1（已验证 / 通过），warning #F5A524（风险）。

## IV. Typography System

### Font Plan

| Role | Character (Reference) | Primary | English if non-English | Fallback tail |
| --- | --- | --- | --- | --- |
| Title | 中性无衬线，粗体，紧凑 | Microsoft YaHei | Arial | sans-serif |
| Body | 中性无衬线，常规 | Microsoft YaHei | Arial | sans-serif |
| Code | 等宽，用于组件名、端点与标注 | Consolas | Consolas | monospace |

- **Title stack**: "Microsoft YaHei", Arial, sans-serif
- **Body stack**: "Microsoft YaHei", Arial, sans-serif
- **Code stack**: Consolas, "Microsoft YaHei", monospace
- **Role rationale**: Code 角色承载 `/mcp`、`/authorize` 等端点与组件名，延续确认的「Consolas 标注」。

### Font Size Hierarchy

| Purpose | Anchor Size (px) |
| --- | ---: |
| Body | 22 |
| Title | 38 |
| Subtitle | 30 |
| Annotation | 18 |
| Kicker | 16 |
| Footnote | 14 |
| Code | 16 |
| Display | 72 |

## V. Layout Principles

### Deck-wide Direction

- **Hierarchy direction**: 眉题（链路章节）→ 结论标题 → 一句导语 → 证据区；视线从左上进入，证据区左右或上下分栏
- **Composition tendency**: 非对称分栏、细规则线分隔、少量线框容器；图解（架构、流程、甘特）占据页面主导区域
- **Cross-page continuity**: 页顶链路主线、眉题位置、页脚（来源 · 页码）全篇一致；当前章节节点变化
- **Spacing posture**: 内容页信息较密但留足栏距；封面与原型页放松
- **Spacing anchors**: page margin 64 px · block gap 24 px · column gutter 32 px · corner radius 2 px · body leading 1.5

## VI. Icon Usage Specification

- **Primary bundled library**: tabler-outline
- **Stroke Width**: 2
- **Brand-logo library**: simple-icons

| Icon Path | Suitable Scenarios |
| --- | --- |
| icons/tabler-outline/lock.svg | |
| icons/tabler-outline/key.svg | |
| icons/tabler-outline/shield-check.svg | |
| icons/tabler-outline/user-check.svg | |
| icons/tabler-outline/alert-triangle.svg | |
| icons/tabler-outline/route.svg | |
| icons/tabler-outline/plug-connected.svg | |
| icons/tabler-outline/server-2.svg | |
| icons/tabler-outline/users.svg | |
| icons/tabler-outline/calendar-time.svg | |
| icons/tabler-outline/circle-check.svg | |
| icons/tabler-outline/eye.svg | |
| icons/tabler-outline/login.svg | |
| icons/tabler-outline/refresh.svg | |
| icons/tabler-outline/ban.svg | |
| icons/tabler-outline/arrow-right.svg | |
| icons/simple-icons/github.svg | |
| icons/simple-icons/jira.svg | |
| icons/simple-icons/confluence.svg | |
| icons/simple-icons/figma.svg | |

## VII. Visualization Reference List

| Page | Family | Template | Usage |
| --- | --- | --- | --- |
| P04 | table | comparison_matrix | 4 个系统 REST API 的个人凭证与调用方式对比 |
| P05 | chart | gantt_chart | 14 周 P1 排期：5 个阶段按周次排布并标出试点上线里程碑 |

## VIII. Image Resource List

| Filename | Dimensions | Ratio | Purpose | Type | Image pattern | Crop Policy | Acquire Via | Status | Reference | text_policy | page_role |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |

## IX. Content Outline

### Part 1: 调研背景与方案

#### Slide 01 - 封面

- **Audience move**: 不知道本次调研讨论什么 → 带着「装一个 MCP，接入所有内部系统」的主张进入
- **Relationships**: 入口 → 网关 → 4 个系统 REST API order/link；目录 5 节 order
- **Composition**: 整页中蓝底，左侧主张，右侧入口 → 网关 → 各系统 REST API 示意，底部 5 节目录
- **Title**: 装一个 MCP，接入所有内部系统
- **Core message**: 一个自研 MCP 网关 + 一个 AI 专用 token，用本人凭证直连各系统 REST API
- **Content**:
  - 主张：装一个 MCP，接入所有内部系统 · 副标题：一个 AI 专用 token，每次调用都能追溯到申请人
  - 目录：调研背景 · 方案设计 · AI 身份 · 可行性验证 · 工作排期
- **Cover impact**: 用「装一个 MCP」对比现状每人装多套 MCP

#### Slide 02 - 调研背景与方案设计

- **Audience move**: 认为各装各的也行 → 看清分散接入的代价，理解网关直连 REST API 的方案
- **Relationships**: 现状 3 个痛点 contrast 方案；客户端 → 网关（3 层）→ 各系统 REST API order/link
- **Composition**: 左栏痛点，右侧网关直连 REST API 架构（半透明白色面板）
- **Title**: 自研一个 MCP 网关，直接调用各系统 REST API
- **Core message**: 用户只装一个 MCP、只申请一个 token；网关用本人凭证调 REST API 并统一审计
- **Content**:
  - 现状：每人装 4–5 个 MCP、维护多个 PAT · 凭证散落在本地配置，无法统一吊销 · 不知道 AI 以谁的身份调了什么
  - 网关三层：AI 专用 token 校验 · 工具适配层（把工具调用转成各系统 REST 请求） · 审计日志
  - 下游：Harness / GitHub 企业版 / Atlassian / Figma 的 REST API，按需扩展更多系统

### Part 2: AI 身份

#### Slide 03 - AI 专用 token

- **Audience move**: 担心 AI 调用不可控 → 相信每次调用都可识别为 AI、可追溯到申请人、可吊销
- **Relationships**: token 4 类字段 membership；申请流程 order；安全措施 membership
- **Composition**: 左侧 token 字段表，右侧申请与管控
- **Title**: 一个 AI 专用 token：知道是 AI，也知道是谁申请的
- **Core message**: token 明确标记 AI 身份与申请人，凭证加密封装，可一键吊销
- **Content**:
  - 字段：sub / email = 申请人 · act.sub = 哪个 AI 客户端 · sub_profile = ai_agent（标记 AI 调用） · bound = 可访问的系统
  - 申请：门户或 Cursor 一键登录（OAuth 2.1）→ 逐个校验 PAT 属于本人 → 签发
  - 管控：access token 1 小时、refresh 轮换 · PAT 加密封装进 token · 一键吊销 · 每次调用写审计日志

### Part 3: 可行性与工作排期

#### Slide 04 - 可行性验证

- **Audience move**: 怀疑能否落地 → 确认 REST API 方式可行，各系统都支持个人凭证
- **Relationships**: 实测结果 membership；4 个系统 × 凭证类型 / 调用方式 / 状态 contrast
- **Composition**: 左侧原型实测结果，右侧各系统 REST API 接入方式表
- **Title**: REST API 方式可行：4 个系统都支持个人凭证
- **Core message**: Jira、Confluence、Harness、GitHub、Figma 均已用本人凭证实测；无需代管 OAuth token
- **Content**:
  - 实测：Jira / Confluence 用本人 Atlassian API token 查询成功 · Harness、GitHub、Figma 用本人凭证查询成功（Harness 查到 54 条流水线） · 每次调用写审计日志
  - 接入：Harness API Key（x-api-key）· GitHub 企业版 PAT（Bearer · GHES API）· Atlassian 邮箱 + API token（Basic）· Figma PAT（X-Figma-Token）
  - 结论：都能用个人凭证直连 REST，工作量主要在逐个实现工具
- **Visualization**: auth-matrix — 4 个系统 × 个人凭证 / REST 调用方式 / 状态 对比表
- **Native-ready**: auth-matrix=no
- **Fact IDs**: 原型实测（各系统本人真实凭证）

#### Slide 05 - 工作排期与资源

- **Audience move**: 确认可行 → 清楚工期、人力、依赖与下一步
- **Relationships**: 5 个阶段 order（周次决定位置）；资源 membership；风险 membership
- **Composition**: 上方 14 周甘特，下方资源与风险
- **Title**: 2 名开发、14 周完成 P1 试点
- **Core message**: 第 11 周试点上线；关键依赖是第 7 周前的 SSO 注册
- **Content**:
  - 排期：前期调研 第 1–2 周 · 开发 第 3–8 周 · 集成与安全 第 9–10 周 · 试点 第 11–12 周 · 缓冲 第 13–14 周
  - 资源：2 名开发 · 安全团队 · 平台团队 · IAM 团队 · 试点用户 5–10 人
  - 风险：工具需逐个开发，覆盖面决定工作量 · SSO 延误 +1–2 周 · 各系统区分 AI 调用需管理员配合
- **Visualization**: p1-schedule — 甘特图，5 个阶段按第 1–14 周排布，第 11 周里程碑
- **Native-ready**: p1-schedule=no
- **Closing impact**: 以「2 名开发、14 周，第 11 周试点上线」收束

## X. Speaker Notes Requirements

- **Generation**: enabled
- **Filename**: match each SVG filename under `notes/`
- **Content**: 依据源材料 `sources/mcp-gateway-proposal.md` 撰写主讲口播，补充页面未展开的解释与过渡，不引入源外事实
- **Total duration**: 10 分钟（每页约 2 分钟）
- **Notes style**: 正式、口语化的调研汇报
- **Presentation purpose**: 方案调研汇报：说明调研背景与统一 MCP 网关的方案设计和安全保障，用已跑通的原型确认可行性，再根据方案设计给出 P1 试点的工作排期与资源
