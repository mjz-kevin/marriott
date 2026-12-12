https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/3386999508/Guideline+of+CNAPP+Jira+Labeling

# Guideline of CNAPP Jira Labeling

This guideline covers China APP team labeling on Jira tickets.

Please note:

The Jira field ***‘Labels’*** is case sensitive, so please use accurate case.

For new labels, consult TL/SM first. The new label needs be updated on this page after the alignment.


| **#** | **Category** | **Label** | **Mandatory？** | **Unique or multiselect in the same category** | **Who** | **When/How** |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Business Domain | - Commerce - Loyalty - Trips - ~~Content ~~(merged to Loyalty) - Platform | Y | unique | PO or ticket reporter | PO or the ticket reporter needs label the ticket’s biz domain when the ticket is created.If a developer or QA has no clue which label to use, please consult with TLs or Lian. |
| 2 | PI Planning Priority | - Q2SignatureWin - Q2OutcomePriority - Q3SignatureWin - Q3OutcomePriority - Q4SignatureWin - Q4OutcomePriority | N | unique | PO or Epic/ticket reporter | Labels in this category is based on the Quarterly PI Planning.If the ticket is not labeled as *QnSignatureWin *or *QnOutcomePriority*, its priority is lower than those with these labels. |
| 2.1 | Adhoc Urgent/Critcal Requst | AdhocRequest | N | unique | Ticket reporter | The case applies as the urgent/critical request, which was not identified as *QnSignatureWin *or *QnOutcomePriority*. And the priority might be equal to or higher than SignatureWin or OutcomePriority. Such ticket needs be labeled as *AdhocRequest*. |
| 3 | Sprint Planning | UnplannedSprintTicket | N | Multi | SM | The ticket is labeled when the ticket is pulled into the sprint after the sprint is activated.Note: A ticket is regarded as committed to the sprint if it is not labeled as *UnplannedSprintTicket *or *CrossSprint* |
| CrossSprintCrossSprintCommitted | N | Multi | SM | The ticket’s life cycle spans over sprints. The typical cases are regression stories, release readiness check task, or tickets dependent on global teams hence anticipated with multi-sprint lead-time CBDT or CNClientID tickets etc.Note:  1. A ticket is regarded as committed to the sprint if it is not labeled as *UnplannedSprintTicket *or *CrossSprint* 1. A CrossSprint ticket is regarded as committed to the sprint if it is also labeled as *CrossSprintCommittted.* |  |  |
| CarryOver | N | Multi | SM | When a ticket is carried over from the current sprint to a future sprint, the ticket is labeled for future sprint calibration. *CarryOver* conflicts with *CrossSprint*, they cannot coexist with each other. |  |  |
| - DevOnly - QAOnly | N | Unique | Ticket reporter or TL | A *DevOnly *ticket does not need QA effort.A *QAOnly *ticket does not need Dev effort. |  |  |
| 4 | Tech dependency | (Deprecated) BackendIssue | N | Multi | Ticket reporter | A ticket that is dependent on backend resolution.Bug Jira field *Root Cause Analysis* to be select as “MiddleWare Issue“ |
| 5 | Compliance issue | - Compliance | N | Multi | Ticket reporter | Tickets under multiple epics/domains need be labeled for simplicity on query etc. |
| 6 | Android bug review | - NoCodeChanges - BugReviewed | N | Multi | Ticket reporter | - Label *NoCodeChanges* is used for [Release Readiness Work Flow](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2606469281/Release+Readiness+Work+Flow#1.5.1-Tag-fixVersion) - Label *BugReviewed* is used for <https://marriottcloud.atlassian.net/jira/dashboards/73232> |
| 7 | Design/VQA | - Design - VQA | N | Multi | Design | - Label *Design* for all the tickets related with Design work. - Label *VQA* for the VQA bugs. |
| 8 | Bug Category | - StoryBug - RegressionBug - ProdKnownIssue - ProdIncident | Mandatory for any bug that is not due to backend issue. | Unique | Reporter | Bug Category needs be labels for those bug not due to backend issue (excluding #4 in the current table).  1. StoryBug (bug detected during Story development) 2. RegressionBug (bug detected during release regression, and the issue in not alive on PROD yet.) 3. ProdKnownIssue (bug not introduced by work in current release) 4. ProdIncident (bug linked with a production incident) As per Incident process, Production Incident / Issue will be reported to Osborn. Osborn creates the Jira ticket with this label if it requires analysis or fix from App team as part of Post initial analysis. This is not applicable for all incidents, for the incidents do not require analysis or fix by App team, they will be tracked by Incident directly. |
