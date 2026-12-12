<!-- ppt-master-schema: spec-lock/v1 -->
# Execution Lock

## canvas
- viewBox: 0 0 1280 720
- format: PPT 16:9

## communication
- primary_language: zh-CN
- audience: 研发管理层与技术负责人，以及参与调研讨论的安全、平台团队
- objective: 汇报自研统一 MCP 的方案调研：讲清网关直连各系统 REST API 的架构与 AI 专用 token，用原型实测确认可行，并给出 2 名开发、14 周的 P1 工作排期与配合方
- core_message: 装一个 MCP，接入所有内部系统；一个 AI 专用 token 可追溯到申请人；网关用本人凭证直连各系统 REST API，2 名开发 14 周可完成 P1 试点
- consumption_mode: balanced

## mode
- mode: custom
- mode_references: pyramid
- mode_behavior: 以 pyramid 为基底，用一条贯穿全篇的「请求链路」视觉主线串联：每页标题都是结论，链路标记随章节推进（背景 → 方案 → 身份 → 可行性 → 排期），结尾给出工作排期与下一步。

## visual_style
- visual_style: custom
- visual_style_references: editorial, swiss-minimal
- visual_style_behavior: 浅灰底 + KPMG 深蓝标题带：页面为浅灰 #F2F4F7，顶部（封面为上半部）一条 KPMG 深蓝 #00338D 色带承载白字标题、眉题与章节进度，亮蓝 #00B8F5 只用于带内竖线与眉题；内容区为白色卡片配黑字，KPMG 蓝 #005EB8 只点亮关键词与编号，KPMG 浅蓝 #0091DA 用于连线与图表；扁平无阴影。

## colors
- background: #F2F4F7
- secondary_bg: #FFFFFF
- primary: #1B1F24
- accent: #005EB8
- secondary_accent: #0091DA
- body_text: #1B1F24
- secondary_text: #5B6675
- divider: #C9D2DD
- band: #00338D
- band_accent: #00B8F5
- positive: #00A3A1
- warning: #F5A524

## typography
- font_family: "Microsoft YaHei", Arial, sans-serif
- title_family: "Microsoft YaHei", Arial, sans-serif
- body_family: "Microsoft YaHei", Arial, sans-serif
- code_family: Consolas, "Microsoft YaHei", monospace
- body: 22
- title: 38
- subtitle: 30
- annotation: 18
- kicker: 16
- footnote: 14
- code: 16
- display: 72

## icons
- library: tabler-outline
- stroke_width: 2
- inventory: tabler-outline/lock, tabler-outline/key, tabler-outline/shield-check, tabler-outline/user-check, tabler-outline/alert-triangle, tabler-outline/route, tabler-outline/plug-connected, tabler-outline/server-2, tabler-outline/users, tabler-outline/calendar-time, tabler-outline/circle-check, tabler-outline/eye, tabler-outline/login, tabler-outline/refresh, tabler-outline/ban, tabler-outline/arrow-right, simple-icons/github, simple-icons/jira, simple-icons/confluence, simple-icons/figma

## page_rhythm
- P01: anchor
- P02: dense
- P03: dense
- P04: dense
- P05: dense

## page_visualizations
- P04: table/comparison_matrix
- P05: chart/gantt_chart

## pptx_structure
- mode: flat

## forbidden
- `mask`, `<style>`, `class`, external CSS, `<foreignObject>`, `textPath`, `@font-face`, `<animate*>`, `<set>`, `<script>` / event attributes, `<iframe>`
- HTML named entities in text; write typography as raw Unicode and escape XML reserved characters
