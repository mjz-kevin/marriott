# Clarify questions · CMS-GCD-296 · round 1 (initial)

Machine-readable list for the main conversation to render as option cards. Do not answer for the DEV.

```json
{
  "skill": "dev-clarify",
  "dev_id": "CMS-GCD-296",
  "mode": "initial",
  "round": 1,
  "questions": [
    {
      "id": "C1",
      "level": "P0",
      "kind": "ambiguity",
      "dimension": "Scope & ends",
      "task": "T1",
      "upstream": null,
      "prompt": "At the locked baseline 60c896376440b2b240371f301d8f787b550ff7a0, camp-utilities does not exist and mby-app is still the Nx welcome scaffold. Where should the GCD-495 C-end H5 App Download Page live?",
      "why": "Chooses the Nx app, public basePath, and Docker/deploy surface. Copying today's origin/main camp-utilities is forbidden; this is a green-field choice against the baseline tree.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "new_camp_utilities",
          "label": "Create a new Nx Next app apps/campaigns/camp-utilities with a public slug route (recommended: reusable template, own URL per campaign per Daniel.Zhang 2026-09-28 comment)",
          "recommended": true
        },
        {
          "id": "extend_mby",
          "label": "Implement inside existing mby-app (later PR #187 used /mby/download; couples the reusable page to MBY)"
        },
        {
          "id": "extend_member_day",
          "label": "Implement inside existing member-day-app (has CMS GraphQL/ISR conventions, but is a different product surface)"
        }
      ]
    },
    {
      "id": "C2",
      "level": "P0",
      "kind": "gap",
      "dimension": "Interface contract",
      "task": "T2",
      "upstream": "TL",
      "prompt": "GCD-496 CMS collection/schema is out of scope, there is no Story-level field-level contract, and at the baseline the download-page GraphQL type does not exist (member-day-app already fetches cncms.campaignTemplate via CN_CMS_SUBGRAPH_URL). How should this frontend consume Page Title, Campaign Image, and Download Action Panel?",
      "why": "Decides the fetch client, GraphQL/REST shape, mocks vs live subgraph, and unit-test contract. A wrong choice forces rework when GCD-496 lands.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "graphql_story_fields",
          "label": "Implement a member-day-style GraphQL fetch to CN_CMS_SUBGRAPH_URL with a dedicated download-page query (slug + Story CMS fields). Tests mock the subgraph. Missing type in env is a runtime/404, not hardcoded MBY copy.",
          "recommended": true
        },
        {
          "id": "fixture_only",
          "label": "Ship the page against local JSON fixtures only (no subgraph client this Story); CMS wiring is a follow-up"
        },
        {
          "id": "wait_schema",
          "label": "Stop and wait for a GCD-496 schema / tech-solution contract before any fetch code"
        }
      ]
    },
    {
      "id": "C3",
      "level": "P0",
      "kind": "gap",
      "dimension": "Dependencies",
      "task": "T4",
      "upstream": null,
      "prompt": "The baseline tree has no Umeng OneLink SDK. GCD-495 requires integrating UMeng JS SDK so the Download CTA is OS-dynamic and CTA Destination stays optional. How should the SDK be wired?",
      "why": "Decides script URL, env keys, click handler, and failure behaviour. GCD-89 (later) says no fallback jump and no failure toast when the SDK fails.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "onelink_umd_no_fallback",
          "label": "Load the public OneLink UMD (https://o.alicdn.com/um-f2e/onelink-sdk-stable/onelink-sdk.umd.min.js) afterInteractive; CTA click is delegated to the SDK; document NEXT_PUBLIC_UMENG_* keys in .env.example with empty placeholders; SDK load/call failure stays on the page with no fallback URL and no toast",
          "recommended": true
        },
        {
          "id": "need_appkey_now",
          "label": "Same SDK script, but block until DEV supplies the real Umeng appkey / env var names used in CN CMS (do not invent keys)"
        },
        {
          "id": "script_stub_only",
          "label": "Render the CTA UI only; stub the SDK behind an injectable function until Umeng credentials exist"
        }
      ]
    },
    {
      "id": "C4",
      "level": "P0",
      "kind": "ambiguity",
      "dimension": "Data & rules",
      "task": "T6",
      "upstream": "PO",
      "prompt": "AC6 CMS comment says new components/data fields must support EN/ZH system language switch. Baseline campaign pages (member-day-app html lang=zh-CN, copy from CMS) have no in-page language chrome. What should the H5 do?",
      "why": "Inventing a chrome switcher would contradict repo convention; ignoring CMS locale would fail AC6 if it means C-end switching.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "cms_copy_only",
          "label": "No in-page EN/ZH switcher. Render the copy/images CMS already localized for the request (Payload locale). html lang follows the CMS locale or zh-CN default. EN/ZH support is a CMS field concern (GCD-496), not H5 chrome.",
          "recommended": true
        },
        {
          "id": "accept_language",
          "label": "Select CMS locale from the browser Accept-Language / navigator.language (zh vs en) and refetch; still no visible switcher"
        },
        {
          "id": "in_page_toggle",
          "label": "Add an in-page EN/ZH control that refetches CMS content for the chosen locale"
        }
      ]
    },
    {
      "id": "C5",
      "level": "P0",
      "kind": "gap",
      "dimension": "Main flow & triggers",
      "task": "T1",
      "upstream": null,
      "prompt": "AC1 + Daniel.Zhang: each middle page needs its own slug URL for Umeng QR / paid-media landing. What public route should this frontend expose? (GCD-618 is a later basePath warning; mby-app baseline basePath is /mby.)",
      "why": "Locks the Next route, basePath, and the URL Umeng will wrap. Wrong path is a CMS/Umeng rework.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "app_launcher_slug",
          "label": "Public route /app-launcher/[campaign] on the new (or chosen) app, one slug per CMS page; Next basePath empty or /camp-utilities as needed for deploy. No extra Back/Close.",
          "recommended": true
        },
        {
          "id": "mby_download",
          "label": "Single page /download under mby-app (basePath /mby → /mby/download), one URL not per-campaign slug"
        },
        {
          "id": "root_slug",
          "label": "App-root /[campaign] with no extra prefix"
        }
      ]
    }
  ]
}
```

## Dimension scan (round 1, not released)

| # | Dimension | Judgment | Finding ids |
|---|-----------|----------|-------------|
| 1 | Scope & ends | PARTIAL — frontend-only GCD-495 in monorepo is explicit; host app at baseline is not | C1 |
| 2 | AC verifiability | PARTIAL — ACs 1–5 are observable; AC6 EN/ZH is ambiguous | C4 |
| 3 | Main flow & triggers | PARTIAL — Umeng-not-installed → slug URL is stated; exact route is not | C5 |
| 4 | UI states | PARTIAL — success layout described; loading/empty/error/image-fail not in Story | (non-blocking) |
| 5 | Data & rules | PARTIAL — CMS fields listed; i18n chrome vs CMS-copy-only open | C4 |
| 6 | Interface contract | MISSING — no tech solution; GCD-496 out of scope; no download-page type at baseline | C2 |
| 7 | Errors & fallbacks | PARTIAL — CTA Destination optional; SDK failure not in GCD-296 (GCD-89 later says no fallback) | C3 |
| 8 | Boundaries | PARTIAL — long image scroll specified; missing optional panel fields not specified | (non-blocking) |
| 9 | Feature flag & rollout | COVERED — none mentioned; assume none | |
| 10 | Compatibility & migration | COVERED — green-field page at this baseline | |
| 11 | Dependencies | PARTIAL — Umeng SDK + CMS subgraph; GCD-496 not implemented here | C3 |
| 12 | Analytics / logging | COVERED for this Story — Umeng SDK only; no extra QT in ACs | |
| 13 | Non-functional & security | PARTIAL — public H5, no member PII on page; env placeholders only | |
| 14 | Consistency with existing code | PARTIAL — member-day GraphQL/ISR is the closest convention; camp-utilities does not exist yet | C1 |
| 15 | Task checklist quality | PARTIAL until C1–C5 answered | |

Non-blocking defaults (will log as assumptions if DEV does not override):
- A1: Unknown slug / CMS 4xx/5xx → Next notFound() (no custom marketing 500 page).
- A2: Optional panel fields empty → omit, no placeholder gap (aligned with later GCD-89 display rule; GCD-296 required fields still required).
- A3: Campaign Image CSS: width 100%, height auto, object-fit contain / no crop; page overflow-y auto when taller than viewport.
- A4: No in-app Back/Close, no extra chrome header.
- A5: GCD-89 Link Button + Footer are out of scope.
- A6: No feature flag.
- A7: ISR/draft/preview may follow member-day if GraphQL is chosen; otherwise static+client is enough for fixtures.

Upstream (do not edit Story/solution):
- U1: No Story-level tech solution for GCD-296 (PO/TL). DEV may later provide one or run /tech-solution-agent. Interim: Story-AC-driven.
- U2: AC6 EN/ZH wording lives on the Story CMS comment; PO should confirm if it meant CMS fields only.
