# 2026-04-14 Data Model Alignment

Aligned codebase with updated `docs/cms_docs/data-model-design.md`.

## Changes

- **MemberTierStyleField**: New shared field (memberTier select, color, text) added to PageNavigationBlock, SectionNavigationBlock, and PromoteCardBlock.
- **SectionNavigationItem split**: Replaced unified `SectionNavigationItemBlock` (with `style` discriminator) with separate `CampaignSectionNavigationItemBlock` and `MarketingSectionNavigationItemBlock` per business requirement.
- **AdorementItemBlock**: New block added to SectionNavigationBlock.
- **PromoteCardBlock**: Replaced single `LoyaltyStripField` group with `loyaltyStripMemberStyles` array of `MemberTierStyleField`.
- **BottomSheetItemBlock**: Replaced `overline` + `bodyTitle` + `content` (text fields) with `body` (richText) for easier editing.
- **Cleanup**: Removed `LoyaltyStripField.ts` and `SectionNavigationItem.ts`.

## Problems & Solutions

- **PostgreSQL 63-char identifier limit**: Deeply nested blocks (collection → sections → block → array → select) generated enum names exceeding 63 chars. Fixed by adding `dbName` functions on `MemberTierStyleField` select (`_mt` suffix) and `loyaltyStripMemberStyles` array (`_ls_ms` suffix) to shorten generated identifiers.
- **Auto-generated migration was full recreate**: Payload's `migration:create` generated a create-all script instead of incremental diff. Rewrote manually with proper data migration (splits old unified rows by `style` column) and full `down()`.
- **TypeScript `dbName` typing**: `DBIdentifierName` function arg types `tableName` as `string | undefined`. Used `{ tableName?: string }` to match.

## Notes

- Migration includes data migration from old `section_navigation_item` tables, splitting rows by `style` column into the new Campaign/Marketing-specific tables.
- Added "adorement" and "cobrand" to `.vscode/settings.json` cspell words.
