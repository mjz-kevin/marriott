# Block System Improvements, Sandbox Collection & ComponentCatalog

## Summary

Migrated deprecated `imageURL` to `admin.images.thumbnail` across all blocks, completed the block barrel file, created a Sandbox collection for editors to try blocks with live preview, renamed BlockCatalog to ComponentCatalog with interactive enhancements, and added a HeroBanner preview component.

## Changes

### 1. Block Thumbnail Migration

- Replaced deprecated `imageURL` with `admin.images.thumbnail` in 22 block definitions.
- Created `src/utilities/buildBlockImageURL.ts` to construct full URLs using the `BLOCK_IMAGE_HOST` env var (falls back to relative path if unset).

### 2. Barrel File Completion

- Added 13 missing blocks to `src/blocks/index.ts` in 3 new categories:
  - **CTA & Navigation**: Cta, Footer, Hero
  - **Trackings**: MerchandiseTracking, PageTracking
  - **Campaign**: 8 campaign-specific blocks

### 3. Sandbox Collection

- Created `src/collections/Sandbox/index.ts` with live preview, all existing blocks, drafts + autosave, and 24-hour auto-expiry via `expiresAt` field.
- Uses `slugField()` from `@/fields/slug` for consistent slug handling.
- Created `src/jobs/cleanupExpiredSandbox.ts` — a scheduled Payload task (hourly cron) that deletes expired sandbox pages.
- Created frontend preview route at `src/app/(frontend)/sandbox/[slug]/page.tsx` and `src/components/SandboxRenderer.tsx` for live preview rendering.

### 4. ComponentCatalog (renamed from BlockCatalog)

- Renamed all files and references from BlockCatalog → ComponentCatalog.
- Added hover overlay with "🧪 Try it in Sandbox" hint on block cards.
- Clicking a block card navigates to `/admin/collections/sandbox/create`.
- Updated `payload.config.ts` view path to `/component-catalog`.

### 5. HeroBanner Preview Component

- Created `src/components/preview/Sandbox/common/HeroBanner.tsx` rendering background image, tag badge, title, body, CTA button (using `BaseButton`), and countdown timer.
- Registered in `src/components/preview/Sandbox/index.ts` block renderer registry.

## Problems & Solutions

| Problem | Solution |
|---------|----------|
| `imageURL` is deprecated in Payload Block type | Migrated to `admin.images.thumbnail` with `buildBlockImageURL()` for full URL support |
| Barrel file missing 13 blocks | Audited `src/blocks/` directory tree and added all missing entries |
| Live preview requires drafts + autosave | Enabled `versions.drafts.autosave` on Sandbox (with `maxPerDoc: 5` to keep lightweight) |
| Payload `AutorunCronConfig` has no `taskSlug` property | Used `schedule` on the task config instead, with `autoRun` just processing the queue |
| `CacheManagerCollectionSlug` didn't include `sandbox` before type generation | Ran `pnpm generate:all` first to regenerate types, then TypeScript resolved correctly |

## Notes

- Preview components for other blocks are deferred to another developer. The `SandboxRenderer` shows a placeholder for blocks without a preview component.
- Campaign blocks don't have thumbnail images — they appear without images in the ComponentCatalog.
- The `BLOCK_IMAGE_HOST` env var must be set in deployed environments for full thumbnail URLs (e.g., `https://cdn.example.com`). Local dev falls back to relative paths.
