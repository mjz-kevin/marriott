---
schema: ai-sdlc-prd/v1
prd_id: app-group-event-landing-header
feature_name: Group Event Landing Header（团体活动落地页头部信息）
profile: app-test
team: APP
node: E5_done
status: done
round: 2
open_p0: []
figma:
  links:
    - https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3
  asked: true
  decision: provided
jira_epic: CNAPP-5661
jira_epic_confirmed: true
jira_references: []
story_inputs:
  tech_solutions: []
  refine: []
current_version: v1.1
versions:
  - version: v1.0
    file: docs/PRD_app-group-event-landing-header_v1.0_20261022-110006.md
    created_at: 2026-10-22T11:00:06+0800
    sha256: "5a667dfd30e0d35a4a964f4d43f37dd34390620e659566c6a96ae7c0860ca0f9"
    status: superseded
    confirmed_by: null
    confirmed_at: null
    stories: [US-01, US-02, US-03, US-04, US-05, US-06]
    open_items: sessions/20261022-110006_open-items-v1.0.md
    note: "First draft after QEpic CNAPP-3212 confirmed as 长篇故事; independent of sibling cms-group-event-header; superseded by v1.1 Epic swap (unpublished)"
  - version: v1.1
    file: docs/PRD_app-group-event-landing-header_v1.1_20261022-111356.md
    created_at: 2026-10-22T11:13:56+0800
    sha256: "c0b41aa637018d9dd9b26da1b4b457f1f12fdacb87c9addff3e7419336d19655"
    status: published
    confirmed_by: PO
    confirmed_at: 2026-10-22T11:17:59+0800
    stories: [US-01, US-02, US-03, US-04, US-05, US-06]
    open_items: sessions/20261022-111356_open-items-v1.1.md
    note: "Published to Confluence page 4412801243 version 3; Epic CNAPP-5661 confirmed by PO this round"
published:
  url: "https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661"
  page_id: "4412801243"
  page_version: 3
  title: "APP-PRD-CNAPP-5661"
  version: v1.1
  published_sha256: "c0b41aa637018d9dd9b26da1b4b457f1f12fdacb87c9addff3e7419336d19655"
  published_at: 2026-10-22T11:26:34+0800
history:
  - version: v1.1
    file: docs/PRD_app-group-event-landing-header_v1.1_20261022-111356.md
    url: "https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661"
    page_id: "4412801243"
    page_version: 3
    at: 2026-10-22T11:26:34+0800
clarify_sessions:
  - sessions/20261022-105052_clarify-r1.md
  - sessions/20261022-105052_clarify-r2.md
clarify_conclusion: sessions/20261022-110006_clarify-conclusion.md
spawned_from: cms-group-event-header
created_at: 2026-10-22T10:50:52+0800
updated_at: 2026-10-22T11:27:50+0800
note: "Published v1.1 under CNAPP-5661; sibling cms-group-event-header Confluence unchanged"
---

# Operation log (append-only)

- 2026-10-22 10:50 created, profile=app-test (team=APP)；PO Q1=new_prd vs published sibling cms-group-event-header
- 2026-10-22 10:50 raw requirement copied from sibling change input after sensitive-data-guard; Figma already provided
- 2026-10-22 10:50 round-1 answers persisted (verbatim). Closed: Q1 new_prd, Q2 previous_page_all, Q4 ios_only, Q5 figma_skeleton, Q6 ac_as_goal, Q7 more_then_collapse. OPEN P0: QEpic paste_other with no key → round 2 asks only QEpic. jira_epic=null, jira_epic_confirmed=false. No PRD written.
- 2026-10-22 11:00 PO round-2 reply verbatim `CNAPP-3212`. Jira MCP: type=长篇故事, summary=China App | Local Payment - WeChat Prepay, status=Backlog, parent not returned. jira_epic=CNAPP-3212, jira_epic_confirmed=true. Conclusion sessions/20261022-110006_clarify-conclusion.md. E2 wrote docs/PRD_app-group-event-landing-header_v1.0_20261022-110006.md (US-01–US-06) + 4 Figma PNGs. open-items sessions/20261022-110006_open-items-v1.0.md. waiting_confirm E3. Did not publish. Sibling cms-group-event-header Confluence unchanged.
- 2026-10-22 11:09 PO wrap-up = export_pdf only (verbatim). NOT sign-off. Did not publish. Source md/images unchanged (sha256 5a667dfd…). sensitive-data-guard CLEAN. export_pdf.py --orientation portrait: ok=true, mermaid_pending=[], images_missing=[], exit 0. PDF: docs/PRD_app-group-event-landing-header_v1.0_20261022-110006.pdf. Session: sessions/20261022-110729_export-pdf-v1.0.md. Still E3 waiting_confirm.
- 2026-10-22 11:13 PO wrap-up=change_epic, print_file=print_none, follow-up verbatim `5661` → CNAPP-5661. Jira MCP layer-1: type=长篇故事, summary=Group Booking | China iOS, status=Backlog, parent=PORT-352 (计划). jira_epic=CNAPP-5661, jira_epic_confirmed=true. E3 change comments → unpublished minor v1.1 docs/PRD_app-group-event-landing-header_v1.1_20261022-111356.md (sha256 c0b41aa6…). v1.0 superseded (md/pdf untouched). O2/O8 closed. Session sessions/20261022-111356_review-v1.0.md + open-items-v1.1. Did not publish. Sibling Confluence unchanged. Still E3 waiting_confirm.
- 2026-10-22 11:17 PO wrap-up=confirm_publish (verbatim), print_file=print_none. Explicit sign-off. Fingerprint v1.1 md matches state sha256 c0b41aa6…. sensitive-data-guard CLEAN. Marked v1.1 confirmed_by=PO. Enter E4 in_progress. Session sessions/20261022-111759_signoff-v1.1.md. Epic this round=CNAPP-5661.
- 2026-10-22 11:26 E4 publish via upload_confluence_v2.py --epic CNAPP-5661 --initiative PORT-352. Dry-run ok. First two REST runs hit SSL/disconnect after page create; third run action=update page_id=4412801243 version=3 mermaid_pending=[] image_pending=[] stats h2=13 stories=6 ac=44 mermaid=2 images=10. URL https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661. Title tail dropped on successful update (unique prefix kept). Session sessions/20261022-112750_publish-v1.1.md. Sibling Confluence unchanged. E5 done.
