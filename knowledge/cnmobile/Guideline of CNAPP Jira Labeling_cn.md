https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/3386999508/Guideline+of+CNAPP+Jira+Labeling

# CNAPP Jira 标签使用指南

本指南说明中国 APP 团队如何为 Jira 工单添加标签。

请注意：

Jira 的 ***`Labels`*** 字段区分大小写，请务必使用准确的大小写格式。

如需新增标签，请先与 TL/SM 沟通并达成一致，然后将新标签补充到本页面。


| **#** | **类别** | **标签** | **是否必填？** | **同一类别内单选或多选** | **负责人** | **时间/方式** |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 业务领域 | `Commerce`<br>`Loyalty`<br>`Trips`<br>~~`Content`~~（已合并至 `Loyalty`）<br>`Platform` | 是 | 单选 | PO 或工单报告人 | PO 或工单报告人需要在创建工单时添加对应的业务领域标签。如果开发人员或 QA 不确定应使用哪个标签，请咨询 TL 或 Lian。 |
| 2 | PI Planning 优先级 | `Q2SignatureWin`<br>`Q2OutcomePriority`<br>`Q3SignatureWin`<br>`Q3OutcomePriority`<br>`Q4SignatureWin`<br>`Q4OutcomePriority` | 否 | 单选 | PO 或 Epic/工单报告人 | 此类别的标签以季度 PI Planning（项目增量规划）结果为准。未标记 `QnSignatureWin` 或 `QnOutcomePriority` 的工单，优先级低于带有这些标签的工单。 |
| 2.1 | 临时紧急/关键请求 | `AdhocRequest` | 否 | 单选 | 工单报告人 | 适用于未在规划中识别为 `QnSignatureWin` 或 `QnOutcomePriority` 的紧急/关键请求，其优先级可能等同于或高于 SignatureWin 或 OutcomePriority。此类工单需要添加 `AdhocRequest` 标签。 |
| 3 | Sprint Planning | `UnplannedSprintTicket` | 否 | 多选 | SM | Sprint 启动后，如果工单才被纳入该 Sprint，则添加此标签。<br><br>注意：如果工单没有 `UnplannedSprintTicket` 或 `CrossSprint` 标签，则视为该 Sprint 已承诺交付的工单。 |
|  |  | `CrossSprint`<br>`CrossSprintCommitted` | 否 | 多选 | SM | 工单生命周期跨越多个 Sprint。典型情况包括回归测试 Story、发布就绪检查任务，或依赖全球团队且预计前置周期将跨越多个 Sprint 的工单，例如 CBDT 或 CNClientID 工单。<br><br>注意：<br>1. 如果工单没有 `UnplannedSprintTicket` 或 `CrossSprint` 标签，则视为该 Sprint 已承诺交付的工单。<br>2. 如果带有 `CrossSprint` 标签的工单同时带有 `CrossSprintCommittted` 标签，则也视为该 Sprint 已承诺交付的工单。 |
|  |  | `CarryOver` | 否 | 多选 | SM | 工单从当前 Sprint 顺延到后续 Sprint 时，添加此标签，以便后续 Sprint 校准。`CarryOver` 与 `CrossSprint` 冲突，不能同时使用。 |
|  |  | `DevOnly`<br>`QAOnly` | 否 | 单选 | 工单报告人或 TL | `DevOnly` 工单不需要投入 QA 工作；`QAOnly` 工单不需要投入开发工作。 |
| 4 | 技术依赖 | （已弃用）`BackendIssue` | 否 | 多选 | 工单报告人 | 工单依赖后端问题解决。对于 Bug，Jira 字段 `Root Cause Analysis` 应选择 `MiddleWare Issue`。 |
| 5 | 合规问题 | `Compliance` | 否 | 多选 | 工单报告人 | 对于分布在多个 Epic/领域下的工单，应添加此标签，以便简化查询等操作。 |
| 6 | Android Bug 审查 | `NoCodeChanges`<br>`BugReviewed` | 否 | 多选 | 工单报告人 | `NoCodeChanges` 标签用于[发布就绪工作流](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2606469281/Release+Readiness+Work+Flow#1.5.1-Tag-fixVersion)。<br>`BugReviewed` 标签用于 <https://marriottcloud.atlassian.net/jira/dashboards/73232>。 |
| 7 | 设计/VQA | `Design`<br>`VQA` | 否 | 多选 | 设计团队 | 所有与设计工作相关的工单均使用 `Design` 标签；VQA Bug 使用 `VQA` 标签。 |
| 8 | Bug 类别 | `StoryBug`<br>`RegressionBug`<br>`ProdKnownIssue`<br>`ProdIncident` | 对所有非后端问题导致的 Bug 必填 | 单选 | 报告人 | 对于并非由后端问题导致的 Bug（不含本表第 4 类），必须添加 Bug 类别标签。<br><br>1. `StoryBug`：Story 开发期间发现的 Bug。<br>2. `RegressionBug`：发布回归测试期间发现，且问题尚未出现在生产环境（PROD）的 Bug。<br>3. `ProdKnownIssue`：并非由当前版本工作引入的 Bug。<br>4. `ProdIncident`：与生产事故关联的 Bug。<br><br>根据事故处理流程，Production Incident / Issue 会报告给 Osborn。如果初步分析后需要 APP 团队进一步分析或修复，Osborn 会创建带有此标签的 Jira 工单。此流程并不适用于所有事故；无需 APP 团队分析或修复的事故，将直接通过 Incident 流程跟踪。 |
