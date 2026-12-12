# Fix Publish Button Visibility & Autosave During Review

## Summary

Fixed two bugs in the publication workflow: editors could see the "Publish
Changes" button and autosaved drafts were reaching reviewers during review.

## Problems

1. **Editor sees Publish button**: Payload determines `hasPublishPermission` by
   checking if the user has `update` access on a simulated `_status: 'published'`
   document. The editor's `update:new-draft` scope (`_status = published`)
   matched this simulation, so Payload showed the button.

2. **Autosave reaches reviewer**: The `own-draft` scope only checked
   `createdBy + _status = draft` — it didn't exclude documents with
   `workflowStatus: inReview`. The editor retained update access after
   submitting, and autosave kept running.

## Solutions

### Autosave Lock (Issue 2)

Added `workflowStatus: { not_in: ['inReview', 'approved'] }` to the `own-draft`
scope constraint. Editor loses update access immediately upon submission, so
autosave and manual edits are blocked until they recall.

### Publish Button (Issue 1)

Two-layer fix:
- **API (defense-in-depth)**: `publishWorkflowBeforeChange` hook now verifies
  the user's active role has `{collection}:publish` before allowing
  `_status → published` transitions.
- **UI**: Created `RbacPublishButton` client component that checks RBAC
  permissions and only renders the plugin's `CustomPublishButton` when the user
  has publish permission. Registered via `rbacPublishButtonPlugin` (runs after
  the workflows plugin to override its button assignment).

## Files Created

- `src/components/admin/PublishButton/index.tsx` — RBAC-aware PublishButton
- `src/plugins/rbac-publish-button.ts` — Plugin to override button on content collections

## Files Modified

- `src/access/rbac/gate1/scope-constraints.ts` — Tightened `own-draft` scope
- `src/hooks/workflow/publish-workflow.ts` — Added publish permission check
- `src/payload.config.ts` — Registered rbacPublishButtonPlugin
- `tests/int/rbac/workflow-lifecycle.int.spec.ts` — Updated + added tests (19 cases)
- `docs/cms_docs/rbac-design.md` — Documented `ACTION_IMPLIED_SCOPES` concept

## Notes

- Payload conflates "update a published doc" with "publish a draft" because both
  are `update` operations. The custom component is the definitive UI fix; the
  hook is the API safety net.
- When autosave fires on a submitted doc, the editor sees a permission-denied
  toast. This is acceptable UX — the doc is locked for review.
- The `ACTION_IMPLIED_SCOPES` pattern (publish → workflow-approved, approve →
  workflow-in-review) keeps the permission grid simple while auto-narrowing
  update access for workflow actions.
