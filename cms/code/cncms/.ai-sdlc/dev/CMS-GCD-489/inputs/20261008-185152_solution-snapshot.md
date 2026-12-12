This document was created with AI assistance.

## Document Information

| Item | Content |
|------|---------|
| Product / Feature Name | Assemble MBY Audio campaign page (CMS-MBY-P1-S01 / GCD-489) |
| Version | v1.0 |
| Author | — |
| Date | 2026-10-08 |
| Status | Draft |

## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
|---------|-------------|-------------|-------------|--------|----------|
| V1.0.0 | 2026/10/08 | A | Initial version | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Background and Goals

- **Business Background:** Content Ops cannot assemble an MBY Audio H5 campaign page on Campaign Templates (`camp-templates`, Admin label 活动内容). The live `pageSections` allowlist is Hero, Campaign Info Bar, Navigation Banner, Promo Banner, and Footer. There is no Audio Experience block. App Page Navigation Bar (`page-navigation-bar`) exists in the repo but is not registered on this collection. Story [GCD-489](https://marriottcloud.atlassian.net/browse/GCD-489) (CMS-MBY-P1-S01) is the page-assembly slice of [CMS-PRD-GCD-359-CMS AI SDLC](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4222747350/CMS-PRD-GCD-359-CMS+AI+SDLC) (page version 6). List schema is [GCD-490](https://marriottcloud.atlassian.net/browse/GCD-490). Preview player is [GCD-491](https://marriottcloud.atlassian.net/browse/GCD-491). Tracking is [GCD-492](https://marriottcloud.atlassian.net/browse/GCD-492). Public `audioRef` is [GCD-493](https://marriottcloud.atlassian.net/browse/GCD-493).
- **Goals for This Cycle:** Add Audio Experience to the shared Campaign Templates page-section picker; keep Page Navigation Bar off the picker with an explicit deny; persist authored section order; render that order in the existing Admin Preview (402 by 874) as a structural stub; omit unused optional chrome; never silently drop a configured section. Do not ship playlist fields, player UX, Feature Flag, playable URLs, or a public `audioRef` contract.

## 2. Technical Solution

- **Overall Approach:** Keep one `camp-templates` collection. Extend the existing `pageSections` blocks array (see `src/collections/Campaigns/CampaignTemplates.ts`) with a new `audio-experience` block wrapped by `withAudienceTargeting`, same as Hero / Campaign Info Bar / Navigation Banner / Promo Banner / Footer. Extract a shared allowlist and denylist. The Payload `blocks` array is the picker source. A `beforeValidate` hook rejects any `pageSections[].blockType` on the denylist (including `page-navigation-bar`) or off the allowlist. Admin Preview stays on `/preview/campaign-pages/[slug]` via `CampaignPagePreviewRenderer` and `campaignPagesPreviewRegistry`. Register an `audio-experience` preview module so the section is a labeled stub, not `UnsupportedBlockPreview`. Public subgraph query `campaignTemplate` is unchanged this Story; `pnpm generate:all` may add a native union member with no playable URL fields.
- **Architecture / Flow:**

```mermaid
flowchart TD
  A["Open Experience tab"] --> B["Open page-section picker"]
  B --> C{"Slug on allowlist"}
  C -->|"yes"| D["Add or reorder pageSections"]
  C -->|"no or denylist"| E["Slug not listed"]
  D --> F["Save draft"]
  F --> G{"blockType allowed"}
  G -->|"yes"| H["Persist order"]
  G -->|"no"| I["ValidationError on pageSections"]
  H --> J["Open Admin Preview"]
  J --> K{"Section present"}
  K -->|"configured"| L["Render stub in authored order"]
  K -->|"unused optional"| M["Omit that chrome"]
  L --> N["Keep all configured neighbors"]
  M --> N
```

| Focus | Description |
|-------|-------------|
| Content Storage | PostgreSQL via Payload / Drizzle. Collection `camp-templates`. New block table(s) for `audio-experience` under `pageSections`. |
| Publishing Method | Existing drafts, versions, autosave (`AUTOSAVE_INTERVAL_MS`), and `reviewWorkflow` on `camp-templates`. No schedule publish. This Story does not change publish rules. |
| Consumption Method | Admin: Payload Local / REST on `camp-templates`. Preview: `src/app/(frontend)/preview/campaign-pages/[slug]/page.tsx` plus `src/components/preview/CampaignPages/CampaignPagePreviewRenderer.tsx`. Public GraphQL: existing `campaignTemplate` on `/api/subgraph`; no custom SDL this Story. |

## 3. Key Design

**3.1 Content Model**

| Content Type | Purpose | Key Fields | Draft / Version | Multilingual |
|--------------|---------|------------|-----------------|--------------|
| `camp-templates` | Existing campaign page document. This Story only changes which slugs `pageSections` may hold. | Unchanged document fields: `title`, `description`, `slug`, `startDate`, `endDate`, `backgroundImage`, `backgroundColor`, page `tracking`, `pageSections[]`. Allowlist slugs: `hero`, `campaign-info-bar`, `navigation-banner`, `promo-banner`, `footer`, `audio-experience`. Denylist slugs: `page-navigation-bar`. | Yes (existing drafts / versions) | Site locale is `zh` only (`payload.config.ts`). No new localized fields this Story. |
| `audio-experience` | Selectable stub block so editors can place the section. List title, `playlistVisible`, items, duration, Media, Audio ID, and tracking are out of scope (GCD-490 / GCD-492). | `blockType` = `audio-experience` (required). `id` (system). `audienceTargeting` from `withAudienceTargeting` (optional; existing audience hide/show). No `items`, no `playlistVisible`, no Media, no playable URL. | Stored on the parent draft / version | No new localized fields this Story. Missing locale fallback is unchanged (`zh` only, `fallback: false`). |

**3.2 Permissions and Publishing Workflow**

| Role | Read | Write | Publish | Description |
|------|------|-------|---------|-------------|
| editor | ✓ | ✓ | | Existing `contentPageAccess('camp-templates')`. Assembles drafts. Cannot publish. |
| reviewer | ✓ | | ✓ | Existing review workflow. Preview uses the same section order. |
| publisher | ✓ | | ✓ | Existing publish keys on `camp-templates`. Unchanged. |
| viewer | ✓ | | | Existing read keys. Unchanged. |
| admin | ✓ | ✓ | ✓ | Full access. Unchanged. |

- **Publishing workflow:** Existing `reviewWorkflow` on `camp-templates`: draft → submit → review → published. Rejection stays on the current workflow. This Story adds no RBAC keys and no new workflow states. `create` of a published seed still skips the publish-permission hook (update-only); not required for this Story.

**3.3 Interfaces and Consumers**

| Consumer | Read Method | Key Field Contract | Null / Failure Fallback |
|----------|-------------|--------------------|-------------------------|
| Admin Experience tab picker | Payload Admin config (`pageSections.blocks`) | Trigger: editor opens the block picker. Fields: allowlist slugs `hero`, `campaign-info-bar`, `navigation-banner`, `promo-banner`, `footer`, `audio-experience`. Denylist: `page-navigation-bar`. Picker lists allowlist labels within 1 second. | Slug not on allowlist → not listed. No silent add. |
| Admin save / autosave | Payload REST / Local API `POST` or `PATCH` `/api/camp-templates/{id}` (mock host `https://api.example.com`) | Trigger: save draft or autosave. Body `pageSections[]` each has `blockType`, `id`. Order is array order. Success 200: persisted `pageSections` matches the submitted order. | `blockType` on denylist or unknown → `ValidationError` on `pageSections.{index}`; HTTP 400; document not saved. Empty `pageSections` is valid in draft. |
| Admin Preview | `GET /preview/campaign-pages/{slug}` (mock `https://api.example.com/preview/campaign-pages/sample-mby-audio`) | Trigger: editor or reviewer opens live Preview. Uses draft when draft mode is on. Renders `pageSections` in saved order inside 402x874. `audio-experience` shows a labeled structural stub. Configured Hero / Campaign Info Bar / Audio Experience stay visible. Unused Promo Banner is not in the array → no Promo Banner chrome. | Empty `pageSections` → existing empty copy "No campaign page sections configured." Unknown slug → `UnsupportedBlockPreview` (not dropped). Render throw → existing "Failed to render {blockType}" (section not omitted). Media / player errors are out of scope. Structure visible within 3 seconds. |
| Public `campaignTemplate` | Existing subgraph query; no custom resolver change | Trigger: not this Story. Incidental native union member may appear after `generate:all`. Stub type has `id`, `blockType`, no playable URL, no `audioRef`, no `playlistVisible`. | Miss → existing `null`. This Story does not add a permanent playable audio URL field. |

Success save mock (Admin, draft):

```json
{
  "id": 1001,
  "title": "Sample MBY Audio Campaign",
  "slug": "sample-mby-audio",
  "_status": "draft",
  "pageSections": [
    { "id": "s-hero", "blockType": "hero" },
    { "id": "s-info", "blockType": "campaign-info-bar" },
    { "id": "s-audio", "blockType": "audio-experience" }
  ]
}
```

Denied-block error mock (Admin save):

```json
{
  "errors": [
    {
      "name": "ValidationError",
      "data": {
        "collection": "camp-templates",
        "errors": [
          {
            "path": "pageSections.0",
            "message": "Block slug page-navigation-bar is not allowed on Campaign Templates."
          }
        ]
      }
    }
  ]
}
```

Preview empty mock: HTTP 200, no section frames, empty message "No campaign page sections configured."

Preview unknown-neighbor mock: HTTP 200; configured `audio-experience` stub remains; unknown slug shows "Unsupported block" and is not removed.

**3.3.1 GraphQL Contract (Content API)**

| Item | Content |
|------|---------|
| Subgraph / Schema | Existing CNCMS subgraph. No new `defineFedQuery`. After `pnpm generate:all`, native union `CNCmsCampTemplate_PageSections` may add `CNCmsAudioExperience`. Do not add custom SDL, playable URL fields, or `audioRef`. |
| Data Type | Incidental `CNCmsAudioExperience` (native): `id`, `blockType`. No `items`, `playlistVisible`, Media URL, or `audioRef` this Story. |
| Endpoint | Existing public `/api/subgraph` (mock `https://api.example.com/api/subgraph`). Admin `/api/graphql` is internal only. |
| Query Definition | Unchanged: `campaignTemplate(slug: String!, audience: JSON, previewSecret: String): CNCmsCampTemplate`. Public path: `_status = published`, no `draft`. Preview path (secret): `draft: true`. |
| Retrieval by Segment | Unchanged `audience` JSON. `audienceTargeting` stays hidden from the public SDL. No new segment argument. |

Public query mock (this Story does not require callers to select the new type):

```json
{
  "query": "query CampaignTemplate($slug: String!) { campaignTemplate(slug: $slug) { slug pageSections { __typename } } }",
  "variables": { "slug": "sample-mby-audio" }
}
```

Published miss mock:

```json
{
  "data": { "campaignTemplate": null }
}
```

**3.4 Data Migration**

| Change Type | Object (Collection / Field) | Description | Migration Method |
|-------------|-----------------------------|-------------|------------------|
| Add | `camp-templates.pageSections` block `audio-experience` | New block table(s) and versions sibling(s) for the stub (plus `audienceTargeting` relation if required by `withAudienceTargeting`). Additive. No backfill. Historical documents keep current sections. Editors add the block only when they choose it. | `pnpm generate:all` then `pnpm migration:create add_audio_experience_block`. Apply with `pnpm payload migrate`. `down()` drops only the new block table(s). Do not edit committed DDL. If an identifier exceeds 63 characters, use `blockDbName(...)` / `arrayDbName(...)` from `@/utilities/dbName`. |

## 4. Task Breakdown

| Item | Technical Task | Acceptance / Comments |
|------|----------------|-----------------------|
| T-01 | Add `src/collections/Campaigns/pageSectionAllowlist.ts` (name may vary) with allowlist slugs `hero`, `campaign-info-bar`, `navigation-banner`, `promo-banner`, `footer`, `audio-experience` and denylist slug `page-navigation-bar`. Register `AudioExperience` in `CampaignTemplates` `pageSections.blocks` via `withAudienceTargeting`. Do not import `PageNavigationBar`. | Block picker on a `camp-templates` document lists exactly those six labels and does not list Page Navigation Bar or other App-only slugs. Unit test fails if the registered slugs diverge from the allowlist or include the denylist. |
| T-02 | Add `src/blocks/campaign/AudioExperience/config.ts` with slug `audio-experience`, American English / zh labels "Audio Experience" / "音频体验", thumbnail under `public/static/img/blocks/thumbnails/audio-experience.jpeg` (600x400 progressive JPEG quality 90). Fields: none beyond `withAudienceTargeting`. No `items`, `playlistVisible`, Media, duration, Audio ID, tracking, or thumbnail field. | Editor can add, remove, and reorder the block. Saved document stores `blockType: "audio-experience"`. GCD-490 fields are absent. |
| T-03 | Add `beforeValidate` on `camp-templates` that throws `ValidationError` (field path `pageSections.{index}`) when any `blockType` is on the denylist or off the allowlist. Pass `req` only; collect all index errors in one throw. | Saving a document that contains `page-navigation-bar` (or any unknown slug) returns HTTP 400 with the path and message. Valid allowlist documents save. |
| T-04 | Add `audioExperiencePreviewModule` (`slug: "audio-experience"`) under `src/components/preview/blocks/audio-experience/`. Register it in `allBlocks` and in `campaignPagesPreviewRegistry`. Render a labeled structural stub (`PreviewBlockFrame`, label "Audio Experience"). Do not invent Playlist or Player chrome. Do not add `page-navigation-bar` to the campaign registry. | A saved Hero → Campaign Info Bar → Audio Experience draft opens Admin Preview in that order within 3 seconds. Audio Experience is not "Unsupported block". Unused Promo Banner is absent. A configured Audio Experience section is never omitted. |
| T-05 | Run `pnpm generate:all` and `pnpm migration:create add_audio_experience_block`. Confirm `pnpm migration:drift` is clean. No Feature Flag. No new RBAC seed. No custom subgraph module. | Drift exit 0. Latest snapshot is a superset of the previous snapshot. Public payload has no permanent playable audio URL field from this Story. Existing camp-templates documents open without backfill. |
| T-06 | Add unit tests for allowlist / denylist helpers and the validate hook (synthetic documents only). Add or extend an integration spec that saves the three-section order and reads it back; Preview mapping keeps that order. Follow `SLUG_NS` namespacing. | `pnpm test` covers picker membership, deny rejection, persist order, and "configured section not dropped". No production member data. |

## 5. Dependencies and Risks

**Dependencies and Prerequisites**

| Dependency | Purpose | Status / Prerequisite |
|------------|---------|-----------------------|
| DB | New `audio-experience` block tables on `camp-templates` / versions. Additive migration required before Admin can persist the stub. | Required. Create and apply this Story's migration on a dedicated worktree database. |
| CDN | Existing Media / static thumbnail hosting only. No new audio CDN and no playable URL. | Existing. Thumbnail is a static Admin asset. |
| Downstream Interface | H5 live player and public `audioRef` are not this Story. Sibling Hero / Intro / page-header schemas stay on their tickets. Old PRD-level TS CDN URL contract is superseded for this Story (TL Q5). | GCD-490 / GCD-491 / GCD-493 not started. This Story does not wait on them. |
| Feature Flag / Configuration | None this Story (TL Q4). Key: none. Default: N/A. Behavior on read failure: N/A — there is no flag to read; the picker always uses the shared allowlist. Do not add a local default-on flag. | Confirmed none. |

**Risks**

| Risk | Impact | Response |
|------|--------|----------|
| R-01 | `pnpm generate:all` adds `CNCmsAudioExperience` to the public union before GCD-493. | Keep the stub field set free of playable URLs. Do not write custom SDL. GCD-493 owns `audioRef`. |
| R-02 | No Figma this cycle. Stub chrome may differ from a later design. | Stub is a labeled frame only. Player chrome is GCD-491. |
| R-03 | AC2 / AC3 / AC4 mention playlistVisible, items, and Media-read hints. | TL Q3: this Story accepts structure / order / no silent drop only. Field and player ACs stay on GCD-490 / GCD-491. |
| R-04 | Frontend adapter `campaignTemplateToViewModel` does not map `campaign-info-bar` or the new stub. | Out of this Story. Admin Preview uses `campaignPagesPreviewRegistry`, not that adapter. |
| R-05 | [CMS-TS-Prd-GCD-359-CMS AI SDLC](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4222583645/CMS-TS-Prd-GCD-359-CMS+AI+SDLC) still describes CDN playable URLs. | Follow PRD v1.1 for this Story. Do not implement that URL contract. |

## 6. Non-Functional Design

| Dimension | Requirement / Description |
|-----------|---------------------------|
| Performance | Block picker lists allowlist slugs within 1 second. Reorder persists on save within 2 seconds (existing autosave interval). Admin Preview shows configured section order and the Audio Experience stub within 3 seconds of load. |
| Caching | Existing `camp-templates` cache invalidation on `id` and `slug` (`custom.cache.cacheInvalidation`). This Story adds no new cache key. Preview is draft live Preview, not the public Redis read-through path. Public subgraph TTL / invalidation unchanged. |
| Security | Existing `contentPageAccess('camp-templates')`. Preview continues to authenticate the editor session and use `overrideAccess: false` on Local API reads from the preview route. No new auth service. No production playback credential. No permanent playable audio URL field. `ValidationError` for denied slugs (4xx, field path). `audienceTargeting` remains hidden from the public SDL. |

## 7. Review Conclusion

| Conclusion | Action Item | Owner | Due Date |
|------------|-------------|-------|----------|
| | | | |
