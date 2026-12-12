# Fix document duplication failing with "Value must be unique" on id

## Problem

An editor attempting to duplicate a marketing page (e.g. `/admin/collections/marketing-pages/6`) received:

```
ValidationError: The following field is invalid: id
  → "Value must be unique" on path "id"
```

The underlying PostgreSQL error was a primary key collision on the `marketing_pages_blks_mkt_section_sub_sec` table — nested array row IDs were not being regenerated during the duplicate operation.

## Root cause

The `listFilterAllowlistPlugin` (`src/plugins/list-filter-allowlist.ts`) injected a bare stub `id` field into every array/block's fields:

```ts
{ name: 'id', type: 'text', admin: { disableListFilter: true, hidden: true } }
```

This stub has **no hooks** and **no `defaultValue`**.

Payload's field sanitizer checks for an existing `id` field before pushing its own `baseIDField` (which carries the critical `beforeDuplicate` hook that regenerates IDs):

```ts
const hasCustomID = field.fields.some((f) => 'name' in f && f.name === 'id')
if (!hasCustomID) {
  field.fields.push(baseIDField) // ← skipped because stub already exists
}
```

Result: array row IDs (subSections, ctas, hotelCodes, bottomSheet.items, etc.) kept their original values when duplicated → PK collision.

Blocks were NOT affected because Payload concatenates `baseBlockFields` (which includes `baseIDField`) unconditionally — so blocks ended up with two `id` fields (the stub + the proper one), and the proper one's hooks still fired.

## Fix

**`src/plugins/list-filter-allowlist.ts`:**

1. Replaced `injectIdStub` with `injectArrayIdField` that spreads `baseIDField` and adds only `disableListFilter: true` — preserving `beforeDuplicate`, `beforeChange` hooks and `defaultValue`.
2. Removed stub injection for blocks (unnecessary since `baseBlockFields` handles it).
3. Added `import { baseIDField } from 'payload'`.

## Existing data

No data migration needed. The bug only manifested during the duplicate operation, which is transactional — failed duplicates roll back entirely. No orphaned or corrupted rows exist.

## Tests

Added `tests/int/duplicate-document.int.spec.ts` with 5 cases:
- Basic duplicate succeeds (no PK collision)
- Block row IDs regenerated (sections)
- Array row IDs regenerated (subSections)
- Deeply nested block row IDs regenerated (cardList inside subSections)
- Multiple duplicates of the same source succeed

## Notes

- The `listFilterAllowlistPlugin` affects all collections with `custom.listFilterAllowlist` — the fix applies globally.
- 106 out of 202 `id` fields in the `marketing-pages` collection tree were broken stubs prior to this fix.
- The pattern of "stub field that pre-empts a Payload auto-injected field" is fragile; future plugins should extend `baseIDField` rather than create bare stubs.
