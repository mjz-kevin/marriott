# 2026-04-24 Data Model Alignment v3

## Task
Align codebase with updated `docs/cms_docs/data-model-design.md` — add new collection, restructure MarketingPages, and clean up obsolete blocks.

## Changes

### New files
- `src/collections/MoreChoicesPages/index.ts` — new collection with OptionCardBlock sections
- `src/fields/BottomSheetField.ts` — shared group field replacing BottomSheetBlock
- `src/fields/CardListField.ts` — reusable segment-targeted card blocks field
- `src/blocks/common/sections/MarketingSection.ts` — composite block with nested subSections using CardListField

### Modified files
- `src/collections/MarketingPages/index.ts` — sections now MarketingSectionBlock only + top-level bottomSheet
- `src/blocks/common/cards/index.ts` — added OptionCardBlock export
- `src/blocks/index.ts` — removed deleted blocks, added MarketingSectionBlock
- `src/payload.config.ts` — registered MoreChoicesPages in collections + auditor
- `docs/cms_docs/data-model-design.md` — removed CardListBlock, added CardListField

### Deleted files
- `src/blocks/common/containers/BottomSheet.ts`
- `src/blocks/common/containers/CardList.ts`
- `src/blocks/common/items/BottomSheetItem.ts`
- `src/blocks/common/sections/TermsAndConditions.ts`
- `src/blocks/common/sections/SectionHeader.ts`
- `src/blocks/common/sections/SubSectionHeader.ts`

## Problems & Solutions
- **CardListBlock duplication**: MarketingSectionBlock's subSections.cardList duplicated CardListBlock's card list. Resolved by extracting a shared `CardListField` and removing `CardListBlock` entirely (only used by MarketingPages).
- **Obsolete blocks**: BottomSheetBlock, BottomSheetItemBlock, TermsAndConditionsBlock, SectionHeaderBlock, SubSectionHeaderBlock were all replaced by MarketingSectionBlock + BottomSheetField. Safely deleted after confirming no other references.

## Notes
- Database migration skipped — DB will be reset from scratch separately.
- Federation queries for MoreChoicesPages and updated MarketingPages are out of scope for this task.
