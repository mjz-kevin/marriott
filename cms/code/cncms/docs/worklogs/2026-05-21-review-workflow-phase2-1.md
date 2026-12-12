# 2026-05-21 Review Workflow Phase 2.1 — Persist Review Status

## Summary

Fixed a bug where the reviews list always showed "Awaiting Review" after a reviewer clicked "Request Changes", and eliminated "Document modified" stale-data warnings caused by double-updates to the review doc.

## Changes

- Converted `reviewStatus` from virtual text field (populated via `afterRead` hook) to a real persisted `text` field with `defaultValue: 'awaitingReview'`
- Removed `reviewAfterRead` hook entirely — no more cross-collection reads or N+1 on list view
- Updated all workflow transition points to write `reviewStatus` on the review doc:
  - `reviewBeforeChange`: sets `approved`, `changesRequested`, or resets to `awaitingReview`
  - `start-review` endpoint: sets `inReview`
  - `onAfterChangesRequested`: sets `changesRequested`
  - `recall` endpoint: resets to `awaitingReview`
- Simplified `ReviewActions` component: reads `reviewStatus` from own form field instead of polling content doc API
- Removed `lockDocuments: { duration: 300 }` from reviews collection (redundant with custom gating)
- Fixed "Document modified" warnings by:
  - Moving review doc reset from `onBeforeRequestReview` into `reviewBeforeChange` (same save operation)
  - Using `window.location.reload()` after start-review/take-over to pick up new `updatedAt`

## Problems & Solutions

| Problem | Solution |
|---------|----------|
| Virtual field reads content doc `workflowStatus` which is `draft` after request-changes → Cell shows "Awaiting Review" | Persisted `reviewStatus` tracks review lifecycle independently |
| `ReviewActions` polled content doc API — reviewer has no access to draft docs | Read `reviewStatus` from review doc's own form field |
| `onBeforeRequestReview` + plugin both update review doc → double `updatedAt` bump → stale-data warning | Moved logic into `reviewBeforeChange` hook (piggybacks on plugin's save) |
| `start-review` endpoint updates doc behind form's back → stale `updatedAt` | Reload page after successful start-review so form picks up new state |
| `useFormFields` doesn't auto-update after endpoint calls | Page reload makes local state override unnecessary |

## Notes

- Content doc `workflowStatus` is still needed for RBAC access control (database-level WHERE constraints) — cannot be removed
- The two status fields serve different purposes: content doc's = "who can access this doc", review doc's = "what happened in this review"
- Migration adds `review_status` varchar column (default `'awaitingReview'`) and `last_reviewed_by_id` FK to `reviews` table
- The `users_sessions.expires_at DROP NOT NULL` in the migration is pre-existing schema drift, unrelated to our changes
