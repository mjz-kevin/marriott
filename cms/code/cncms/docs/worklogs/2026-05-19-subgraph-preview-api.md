# Subgraph Preview API (requestDraft)

Date: 2026-05-19

## Summary

Implemented draft content access for the subgraph API, allowing app-side
consumers to query the latest unpublished version of documents via a
`requestDraft: Boolean` flag on existing queries.

## Problem

App team needed to preview draft/in-progress content from CMS before
publication. The existing subgraph only served published content with aggressive
Redis caching — incompatible with volatile draft data.

## Solution

- Added `requestDraft: Boolean` argument to all single-doc subgraph queries
- Authorization via `Authorization` header (JWT `sub` claim decoded without
  verification) checked against a `preview-access-whitelist` collection
- Draft requests bypass Redis cache entirely and pass `draft: true` to Payload
- Created shared `fetchDraftWithAudience` helper for audience-aware collections

## Files Changed

- `src/federation/types.ts` — `PreviewUser` interface, extended `SubgraphContext`
- `src/federation/preview/` — new module (decodeToken, assertDraftAccess, fetchDraftWithAudience)
- `src/app/(payload)/api/subgraph/route.ts` — inject `previewUser` into context
- `src/collections/PreviewAccessWhitelist/index.ts` — new admin-only collection
- `src/federation/queries/` — updated all 5 existing + 1 new (campaign-pages) query modules
- `src/payload.config.ts` — registered new collection
- `src/migrations/20260519_130119_add_preview_access_whitelist.ts` — DB migration

## Notes

- JWT signature is not verified (CMS has no access to IdP signing keys). This is
  a transitional trade-off — future Akana gateway integration will handle
  verification upstream.
- Design doc: `docs/cms_docs/subgraph-preview-api.md`
