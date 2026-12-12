# Publication Workflow + RBAC Integration

## Summary

Integrated `@payloadcms/plugin-publication-workflows` (v1.3.6) with the existing
RBAC system. Content pages now follow a Draft → In Review → Approved → Published
workflow with RBAC-enforced access control.

## Approach

- **Option B**: Fully override plugin's built-in role check with RBAC Gate 1
  access control on the review collection.
- **Single review step**: "Content Review" — expandable to N steps later.
- **Denormalized `workflowStatus`**: Added to content collections because
  Payload `Where` clauses cannot do cross-collection joins. Maintained by hooks.

## Files Created

- `src/workflows/review-workflow.ts` — review step config + RBAC-delegated access
- `src/fields/submittedBy.ts` — relationship field for tracking submitter
- `src/fields/workflowStatus.ts` — select field for access control queries
- `src/hooks/workflow/publish-workflow.ts` — Gate 2 self-publish guard
- `src/migrations/20260507_122956_add_publication_workflow.ts` — DB migration

## Files Modified

- `src/payload.config.ts` — plugin registration, cache/audit config
- 4 content collections (PageLayouts, LoyaltyPages, MarketingPages, MoreChoicesPages) — added fields + hooks
- `src/access/rbac/gate1/scope-constraints.ts` — replaced placeholder constraints

## Problems & Solutions

1. **Plugin types not exported**: `BeforeRequestReviewHook` etc. are not
   publicly exported. Used `PayloadRequest` directly and type assertions for
   plugin-created collections.
2. **Where type inference conflict**: TS infers `{ status: ..., and?: undefined }`
   which conflicts with Where index signature. Fixed by assigning to explicit
   `const where: Where` variable.
3. **No `afterApproved` hook**: Plugin has no dedicated approval hook. Detected
   approval via review collection `afterChange` hook checking status transition.
4. **`campaign-pages` excluded**: Does not have `versions.drafts` enabled.
   Needs follow-up to add drafts before adding to workflow.

## Notes

- Migration not yet applied — run `pnpm payload migrate` before testing.
- Integration tests still need to be written (planned in session).
- Cache invalidation for review/workflow collections is TTL-only (no hook-based
  invalidation); these collections are excluded from the cache manager.
