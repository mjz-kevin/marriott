# Add LegalPages Collection

## Summary

Added a new `LegalPages` collection with RBAC permissions and database migrations.

## Changes

- **Collection**: `src/collections/LegalPages/index.ts` — Modeled after LoyaltyPages. Experience tab has two sub-tabs: Contents (localized richText) and Extra (backgroundImage upload).
- **RBAC**: Added `legal-pages` to `CONTENT_PAGE_COLLECTIONS` in `permission-keys.ts`. Default roles (Editor, Reviewer, Publisher) auto-include it.
- **Config**: Registered in `payload.config.ts` — collections array, publication workflow plugin, auditor.
- **Migrations**:
  - `20260518_054510_add_legal_pages.ts` — DDL (tables, indexes, foreign keys).
  - `20260518_054511_seed_legal_pages_rbac.ts` — DML (seed permission keys, update default roles).
- **Docs**: Updated `rbac-design.md` and `data-model-design.md`.

## Problems & Solutions

### Seeding new permission keys without modifying committed migrations

**Problem**: The existing seed migration (`seed_rbac_defaults`) already seeds all permission keys from `ALL_PERMISSION_KEYS`. Adding `legal-pages` to the code changes what that migration would produce, but we cannot edit committed migrations.

**Solution**: Created a separate DML migration that uses the same idempotent pattern (check existence, skip if present) to seed only the new `legal-pages:*` keys and append them to existing default roles. Both migrations produce the correct state whether run individually or via `migrate:fresh`.

## Notes

- The DDL and DML migrations are intentionally separate for clarity.
- The seed migration imports the shared RBAC helpers (`getEditorPermissions`, etc.) so role definitions stay in sync with code.
