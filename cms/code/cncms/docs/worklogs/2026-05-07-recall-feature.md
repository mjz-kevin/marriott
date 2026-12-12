# Recall Feature for Publication Workflow

## Summary

Added a recall endpoint and sidebar button allowing editors to withdraw
documents from review, returning them to draft state.

## Changes

- `src/workflows/endpoints/recall.ts` — POST /api/reviews/recall handler
- `src/workflows/review-workflow.ts` — registered endpoint on reviews collection
- `src/components/admin/RecallButton/index.tsx` — sidebar button (shows for submitter/admin when in review)
- `src/plugins/rbac-publish-button.ts` — injects RecallButton as sidebar UI field on content collections
- `tests/int/rbac/workflow-lifecycle.int.spec.ts` — 8 new integration tests

## Design Decisions

- Endpoint uses `overrideAccess: true` internally because editor lost update
  access on in-review docs (own-draft scope excludes inReview).
- Gate 2 checks: only submitter or admin can recall; blocked if any workflow
  step is already approved.
- Resets: workflowStatus → draft, submittedBy → null, review → awaitingRequest,
  workflow steps → complete: false.
- RecallButton checks RBAC permission (`{collection}:recall`) via active role
  API fetch, same pattern as RbacPublishButton.

## Problems & Solutions

- **TypeScript union type mismatch on workflow steps**: The `step` field is a
  generated union (`'contentReview' | 'readyToPublish'`), not `string`. Fixed
  with explicit type assertion on the reset array.
- **Plugin has no recall endpoint**: Built custom endpoint from scratch following
  the same transactional pattern as the plugin's approve/request-review endpoints.

## Notes

- 112 total tests passing after this change.
- Recall permission key (`page-layouts:recall`) already existed in the RBAC
  permission-keys system; just needed to be assigned to editor roles.
