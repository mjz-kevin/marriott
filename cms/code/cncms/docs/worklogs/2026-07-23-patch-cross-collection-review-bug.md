# Patch cross-collection review bug in publication-workflows plugin

## Problem

When a user submits a content document for review, the wrong review document
gets updated — a review belonging to a completely different collection. In our
case, submitting a loyalty-pages doc for review ended up updating a legal-pages
review instead.

The bug only surfaces when two content collections have documents sharing the
same numeric ID (e.g. both have a doc with `id: 1`), which is normal with
PostgreSQL's per-table auto-increment sequences.

## Root cause

Three queries in `@payloadcms/plugin-publication-workflows@1.4.0` look up
reviews by `relatedDoc.value` (doc ID) without also filtering by
`relatedDoc.relationTo` (collection slug):

1. **`getRequestReview.js` line 93** — finds the existing review to update
   when submitting for review.
2. **`getRequestReview.js` line 124** — fallback re-query after creating a
   review for a seed-script doc.
3. **`createWorkflow.js` line 8** — counts existing reviews to decide whether
   to create one on document update.

The `relatedDoc` field is a polymorphic relationship stored in `reviews_rels`
with per-collection FK columns (`loyalty_pages_id`, `legal_pages_id`, etc.).
Querying `relatedDoc.value = 1` matches across ALL collection columns. With
`sort: '-createdAt', limit: 1`, the most recently created review wins —
regardless of which collection it belongs to.

Contrast: 6 other queries in the same plugin correctly filter by both
`relatedDoc.value` AND `relatedDoc.relationTo` (e.g. `getReview.js`,
`deleteRelatedReviews.js`). The 3 buggy queries are an oversight, likely
originating from MongoDB (where ObjectIDs are globally unique and the bug
is invisible).

## Aggravating factor: user deletion

When the original document creator is deleted from the `users` collection, the
`reviews_rels` FK (`ON DELETE CASCADE`) silently deletes the `requestedBy`
relationship rows. This leaves review docs in an inconsistent state (required
field missing) but does not directly cause the cross-collection bug.

## Fix

Applied `pnpm patch @payloadcms/plugin-publication-workflows` to add
`relatedDoc.relationTo` filtering to all 3 buggy queries:

- `patches/@payloadcms__plugin-publication-workflows.patch`
- `package.json` — `pnpm.patchedDependencies` entry

The patch is applied automatically during every `pnpm install` (local, CI, CD).
When bumping the plugin version, verify whether the upstream fixed it; if not,
regenerate the patch.

## Tests

Added `tests/int/workflow/cross-collection-review.int.spec.ts` (6 tests):

- **Query-level** (Patches 1 & 2): forces overlapping IDs via
  `ALTER SEQUENCE ... RESTART WITH`, creates docs in both `page-layouts` and
  `loyalty-pages` with the same numeric ID, then verifies:
  - Value-only query returns the wrong (newer) review (demonstrates the bug)
  - Value + relationTo query returns the correct review per collection
  - Value-only count over-counts; patched count is correct

- **Hook-level** (Patch 3): creates a seed doc (no user → no auto-review),
  then updates it with a user. Verifies the `createWorkflow` hook creates a
  review even when another collection already has a review for the same doc ID.

## Notes

- The plugin's endpoint handler (`getRequestReviewHandler`) is not exported for
  direct import, so the endpoint path (Patches 1 & 2) is tested at the query
  pattern level rather than by calling the handler.
- If globally unique IDs were enforced (e.g. UUIDs), the bug would be
  neutralized — but that's a workaround, not a fix.
- Reported to Payload team for upstream fix.
