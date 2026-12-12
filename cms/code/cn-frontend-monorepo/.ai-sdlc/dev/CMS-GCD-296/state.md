---
schema: ai-sdlc-dev/v1
dev_id: CMS-GCD-296
story_key: GCD-296
profile: cms-test
team: CMS
title_hint: Reusable APP Download Page
node: D6
status: waiting_user
attempt: 1
retry_cap: 3
sources:
  tech_solution:
    url: null
    page_id: null
    page_version: null
    read_at: null
    snapshot: null
  story:
    key: GCD-296
    type: 故事
    updated: 2026-11-11T01:41:48.356-0500
    snapshot: inputs/20261201-115146_story-snapshot.md
  prd:
    url: null
    page_version: null
  figma: []
  gcd495: inputs/20261201-115146_gcd495-snapshot.md
  workload_estimate:
    url: https://marriottcloud.atlassian.net/wiki/pages/viewpage.action?pageId=4223074368
    page_id: "4223074368"
    page_version: 15
    note: estimate only, not a Story-level tech solution
clarify:
  status: released
  mode: initial
  round: 1
  open_p0: 0
  record: docs/CLARIFY_CMS-GCD-296_r1_20261201-120858.md
  questions_file: sessions/20261201-115146_clarify-questions-r1.md
  answers_file: sessions/20261201-120858_clarify-answers-r1.md
  assumptions:
    - {id: A1, text: "Unknown slug / subgraph failure / missing GraphQL type → Next notFound()", cost_to_overturn: "Add branded error state"}
    - {id: A2, text: "Empty optional panel fields omitted; missing required fields → 404", cost_to_overturn: "Show placeholders / change required set"}
    - {id: A3, text: "Campaign image 100% width, height auto, no crop; vertical scroll if taller than viewport", cost_to_overturn: "Change crop or fixed height"}
    - {id: A4, text: "No extra chrome header", cost_to_overturn: "Add a header"}
    - {id: A5, text: "GCD-89 Link Button + Footer out of scope", cost_to_overturn: "Implement GCD-89 later"}
    - {id: A6, text: "No feature flag", cost_to_overturn: "Wrap in a flag"}
    - {id: A7, text: "Published GraphQL fetch only; draft/preview/revalidate out of scope this Story", cost_to_overturn: "Add member-day-style draft routes"}
    - {id: A8, text: "Next basePath defaults to /camp-utilities", cost_to_overturn: "Switch to empty basePath"}
    - {id: A9, text: "Dedicated cncms GraphQL query by slug; camelCase Story fields; tests mock; exact type name TBD until GCD-496", cost_to_overturn: "Rename to match live schema"}
    - {id: A10, text: "Public domain via Next standalone + Dockerfile/env-yaml like mby-app/member-day-app", cost_to_overturn: "Different ingress"}
    - {id: A11, text: "No real secrets/PII in repo; .env.example placeholders only", cost_to_overturn: "Real keys stay in deploy secrets"}
  upstream:
    - {id: U1, what: "No Story-level tech solution for GCD-296", owner: TL, interim_choice: "Story-AC-driven frontend"}
    - {id: U2, what: "AC6 EN/ZH CMS comment vs H5 chrome", owner: PO, interim_choice: "cms_copy_only — no in-page switcher"}
  released_at: 2026-12-01T12:08:58+0800
repo:
  name: monorepo
  baseline_ref: "60c896376440b2b240371f301d8f787b550ff7a0"
  baseline_sha: "60c896376440b2b240371f301d8f787b550ff7a0"
  proposed_baseline_sha: "60c896376440b2b240371f301d8f787b550ff7a0"
  proposed_baseline_ref: "60c896376440b2b240371f301d8f787b550ff7a0"
  baseline_verified: true
  baseline_note: "D2 in-place: W1 直接在现有工作区切换. Locked parent of first GCD-296 frontend (PR #187). feat-ai/GCD-302-Mby-Audio local ref kept."
  feature_branch: feat-ai/GCD-296-App-Download
  branch_created: true
  head_sha: "60c896376440b2b240371f301d8f787b550ff7a0"
  pushed_sha: null
  workspace_at_d1: feat-ai/GCD-302-Mby-Audio
  working_tree_porcelain: dirty-uncommitted
  d2_blocked_reason: null
  worktree_prompt: sessions/20261201-120858_worktree-confirm.md
  worktree_answer: sessions/20261201-121639_worktree-answer-w1.md
tasks:
  - id: T1
    desc: "New camp-utilities app + public /app-launcher/[campaign] slug route for uninstalled-APP Umeng landing"
    acceptance: "Precondition: camp-utilities Next app exists and a CMS page is published with slug S. Action: uninstalled-APP user opens /app-launcher/S (plus deploy basePath if any). Observable: the App Download Page renders from CMS for that slug; each campaign has its own URL; no extra Back/Close."
    clarify_refs: [C1, C5, A8, A10]
    status: done
    unit_tests: [UT1]
  - id: T2
    desc: "GraphQL fetch of Story CMS fields (title, image, download action panel) with mocked subgraph tests"
    acceptance: "Precondition: CN_CMS_SUBGRAPH_URL is set. Action: page fetches a dedicated download-page GraphQL query by slug. Observable: Page Title, Campaign Image, Panel Background Image, Benefit/CTA Intro Copy, Primary CTA Label, and optional Supporting Copy render from the response with no campaign-specific hardcoded frontend; optional CTA Destination is unused for the jump. Missing type, unknown slug, or GraphQL/HTTP failure → Next notFound() (404), not MBY fallback copy. Unit tests mock the subgraph."
    clarify_refs: [C2, A1, A2, A9]
    status: done
    unit_tests: [UT2, UT3]
  - id: T3
    desc: "Campaign Image layout: 100% container width, no crop, height auto, vertical scroll if taller than viewport"
    acceptance: "Precondition: CMS returns a campaign image whose intrinsic height exceeds the viewport. Action: page renders the image. Observable: width 100% of container, no crop, height auto from aspect ratio, page scrolls vertically when taller than the viewport."
    clarify_refs: [A3]
    status: done
    unit_tests: [UT4]
  - id: T4
    desc: "Download CTA via Umeng OneLink JS SDK; destination optional; no fallback on SDK failure"
    acceptance: "Precondition: page has a Primary CTA from CMS. Action: OneLink UMD loads afterInteractive from https://o.alicdn.com/um-f2e/onelink-sdk-stable/onelink-sdk.umd.min.js; user taps CTA. Observable: click is delegated to Umeng SDK (OS-dynamic App Store); CMS CTA Destination is not required. SDK load or call failure: stay on page, no fallback URL, no toast. .env.example documents NEXT_PUBLIC_UMENG_* as empty placeholders (no real keys)."
    clarify_refs: [C3]
    status: done
    unit_tests: [UT5, UT6]
  - id: T5
    desc: "No extra page-level Back/Close control; native browser back only"
    acceptance: "Precondition: App Download Page is open. Action: inspect page chrome. Observable: no extra page-level Back or Close control; only native browser navigation."
    clarify_refs: [C5, A4]
    status: done
    unit_tests: [UT7]
  - id: T6
    desc: "EN/ZH via CMS copy only; no in-page language switcher"
    acceptance: "Precondition: CMS payload includes localized copy/images for the request locale. Action: page renders. Observable: that copy/images show; html lang is the CMS locale or zh-CN; no in-page EN/ZH switcher."
    clarify_refs: [C4]
    status: done
    unit_tests: [UT8]
verify:
  attempt_head_sha: "60c896376440b2b240371f301d8f787b550ff7a0"
  checks:
    build: { status: pass, at: 2026-12-01T12:24:20+0800, evidence: tmp/build-a1.log, note: "lint+build camp-utilities; typecheck skipped (no target); Next build ran tsc" }
    contract: { status: skipped, at: 2026-12-01T12:25:04+0800, deviations: [] }
    unit_test: { status: pass, pass_rate: "30/30", coverage: "lines 93/93 branches 44/44", failed: [] }
    acceptance: { status: pass, per_task: [{task: T1, status: pass, reason: "camp-utilities + /app-launcher/[campaign]"}, {task: T2, status: pass, reason: "mocked GraphQL; 404 on missing type/slug/HTTP"}, {task: T3, status: pass, reason: "image 100% width height auto object-fit contain; page overflow-y auto"}, {task: T4, status: pass, reason: "OneLink UMD afterInteractive; CTA launchFromRefId; empty NEXT_PUBLIC_UMENG_*; fail stays on page"}, {task: T5, status: pass, reason: "only native nav; no extra Back/Close"}, {task: T6, status: pass, reason: "html lang zh-CN or CMS locale; no in-page switcher"}, {task: sensitive, status: pass, reason: "sensitive-data-guard CLEAN"}] }
  last_verdict: pass
  last_verdict_at: 2026-12-01T12:25:04+0800
  last_verdict_file: sessions/20261201-122504_verify-verdict-a1.md
  last_report: docs/VERIFY-REPORT_CMS-GCD-296_a1_20261201-122504.md
  history:
    - {attempt: 1, verdict: pass, at: 2026-12-01T12:25:04+0800, head_sha: "60c896376440b2b240371f301d8f787b550ff7a0", failed_items: [], report: docs/VERIFY-REPORT_CMS-GCD-296_a1_20261201-122504.md}
commit:
  message: null
  committed_sha: null
pr:
  url: null
  number: null
  repo: null
review_feedback:
  round: 0
  read_head_sha: null
  snapshot: null
  triage: null
  decision_file: null
  items: []
  fix_attempt: null
  replies_payload: null
  replies_confirmed: false
  replies_result: null
  rerequest: null
ci_failure:
  round: 0
  source: null
  sheet: null
  decision_file: null
  items: []
  fix_attempt: null
  reproduced: []
created_at: 2026-12-01T11:51:46+0800
updated_at: 2026-12-01T12:25:04+0800
note: "D5 a1 pass. D6 waiting_user: DEV must approve commit (and separately push). No commit/push this turn."
---

# Operation log (append-only)

- 2026-12-01 11:51 created, profile=cms-test (team=CMS), remembered via profile.py show
- 2026-12-01 11:51 D0 reused cms-test; python runtime from setup.json missing, used system python3
- 2026-12-01 11:51 D1 read Story GCD-296 (故事, updated 2026-11-11) + subtask GCD-495; remote link only MBY workload estimate; Confluence search found no Story-level tech solution
- 2026-12-01 11:51 verified baseline: first GCD-296 frontend is PR #187 6776d75 (2026-09-22 mby download page draft ui); proposed baseline_sha=60c896376440b2b240371f301d8f787b550ff7a0 (parent). 2837c07 is a later camp-utilities move.
- 2026-12-01 11:51 kb-query: repo has no .kb/ bundle
- 2026-12-01 11:51 D1_clarify initial full scan; 5 P0 open; waiting_user
- 2026-12-01 12:08 D1_clarify r1 answers appended verbatim (C1 new_camp_utilities, C2 graphql_story_fields, C3 onelink_umd_no_fallback, C4 cms_copy_only, C5 app_launcher_slug); re-scan unlocked no new P0; released
- 2026-12-01 12:08 D2 stopped waiting_user: confirm sibling git worktree; this workspace remains feat-ai/GCD-302-Mby-Audio (porcelain empty); no checkout/reset
- 2026-12-01 12:16 W1 verbatim: 直接在现有工作区切换. D2 in-place checkout of 60c896376440b2b240371f301d8f787b550ff7a0; D3 created feat-ai/GCD-296-App-Download from that SHA; feat-ai/GCD-302-Mby-Audio kept; no reset --hard; not pushed. HARD GATE passed. D4 started.
- 2026-12-01 12:23 D4 a1: generated apps/campaigns/camp-utilities via @nx/next:application; implemented T1–T6 (route, GraphQL, OneLink, tests). Did not copy origin/main camp-utilities dump.
- 2026-12-01 12:25 D5 a1 pass: build pass, contract skipped, unit tests 30/30 lines 100% branches 100%, acceptance T1–T6 + no secrets. D6 waiting_user for commit approval; push not requested.
