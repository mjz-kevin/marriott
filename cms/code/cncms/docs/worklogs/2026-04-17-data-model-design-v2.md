# Data Model Design V2 Alignment

Aligned block/field schema with the updated `docs/cms_docs/data-model-design.md`.

## Changes

### TagField → Polymorphic Blocks

- Converted `TagField` from a simple group (icon + text) to a blocks field with
  3 block types: `RegularTagBlock`, `PointsPerNightTagBlock`,
  `AuctionQualifierTagBlock`.
- Created new files in `src/blocks/tags/`.
- Affects BannerBlock, PromoteCardBlock, VerticalCardBlock.

### Additive Field Changes

- **BannerBlock** — added `destination` (UrlField).
- **CampaignPageNavigationItemBlock** — added `targetId` (text) and `url`
  (UrlField).
- **MarketingPageNavigationItemBlock** — added `targetId` (text).
- **BottomSheetBlock** — added `title` (text).

### Structural Changes

- **MiniCardBlock** — `target` changed from text to group with `type` (select:
  openDeeplink, openBottomSheet) and `value` (text). Migration renames existing
  `target` column to `target_value` to preserve data.
- **BottomSheetItemBlock** — renamed `headTitle` → `title`. Migration renames
  the column to preserve data.

## Notes

- Migration `20260417_010002_data_model_design_v2.ts` covers all schema changes
  including new tag block tables, enum types, column additions, and renames.
- All types regenerated via `pnpm generate:all`.
- Lint and tsc pass with 0 errors.
