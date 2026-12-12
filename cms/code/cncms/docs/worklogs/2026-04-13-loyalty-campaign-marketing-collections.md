# Add Loyalty, Campaign, Marketing Collections with Localization

## What

Implemented the data model from `docs/cms_docs/data-model-design.md`:
- 3 new collections: Loyalty, Campaign, Marketing
- 8 shared field definitions in `src/fields/`
- 13 shared block definitions in `src/blocks/`
- Localization support (zh/en) enabled project-wide

## Problems & Solutions

**Payload Locale type uses `code` not `value`**
Initial config used `{ label, value }` objects. Payload v3 Locale type requires `{ label, code }`.

**UrlField TypeScript union narrowing**
`Partial<TextField>` with spread caused `hasMany` union conflicts. Fixed by accepting only a `{ name }` override instead of full `Partial<TextField>`.

**CollectionSlug type errors for new collections**
Relationship fields referencing `'campaign'` and `'marketing'` failed before type generation. Resolved after `pnpm generate:all` regenerated `payload-types.ts`.

## Notes

- Tabs field is used at collection level (unnamed tabs for flat storage) and inside complex blocks (5+ fields) to organize the admin UI.
- Only text-type fields are localized. Selects, numbers, dates, uploads, and relationships stay locale-independent.
- `serverTime` field excluded from common fields per stakeholder decision — not CMS-managed.
- Open questions from data model doc remain: SectionTabField CMS vs app ownership, tag condition semantics, GenericSectionBlock subCards scope.
