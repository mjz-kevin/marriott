# Adapt Data Model to Container Block Architecture

## What

Restructured the Loyalty, Campaign, and Marketing collections to match the
updated data model design (`docs/cms_docs/data-model-design.md`). The main
shift: from per-section layouts (Header/Body/Footer tabs with named fields) to
a flat `layout` blocks field per collection, using new container blocks that
wrap inner blocks.

## Problems & Solutions

**Explore agent reported stale file contents**
The explore agent cached file contents that differed from actual disk state
(e.g. tab labels were `'Meta'` not `'Settings'`). Edits failed with "No match
found". Fixed by reading files directly with `view` before editing.

**Race between mkdir and parallel file creates**
`mkdir -p` and 6 `create` calls issued in the same turn — the directory didn't
exist yet when `create` ran. Fixed by sequencing: mkdir first, then create in a
follow-up turn.

## Changes

- 3 obsolete fields deleted (SectionHeaderField, SubSectionHeaderField, SectionTabField)
- TermsAndConditionsField deleted — promoted to TermsAndConditionsBlock
- TagField: removed `condition` number field
- CtaField: renamed `destination` → `target`
- HeroBannerBlock → BannerBlock (renamed)
- PageLink blocks → PageNavigationItem blocks (renamed + moved to items/)
- GenericSectionBlock removed
- 3 new section blocks: SectionHeader, SubSectionHeader, TermsAndConditions
- 3 new navigation item blocks: CampaignPageNavigationItem, MarketingPageNavigationItem, SectionNavigationItem
- 6 new container blocks: Carousel, PageNavigation, SectionNavigation, CardList, OptionList, BottomSheet
- 3 collections rewritten with Settings + Layout tabs

## Notes

- Container blocks are thin wrappers with a single `layout` blocks field.
- Collections now have 2 tabs: Settings (common meta) and Layout (blocks).
- Complex inner blocks (Banner, CampaignCard, PromoteCard, BottomSheetItem) retain their own tabs.
