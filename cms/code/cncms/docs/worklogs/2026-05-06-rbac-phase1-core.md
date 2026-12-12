# RBAC Phase 1 — Core Role-Based Access Control

## Summary

Implemented the Phase 1 RBAC system as defined in `docs/cms_docs/rbac-design.md`. This introduces hardcoded roles and permissions with a two-gate access control architecture. No admin UI for permission management (that's Phase 2).

## Changes

- **Permission Key Registry** (`src/access/rbac/permission-keys.ts`) — 80+ hardcoded permission keys covering all collections, grouped by collection with type-safe accessors and role default functions.
- **RBAC Collections** — `rbac-permissions` (stores permission key entries) and `rbac-roles` (named sets of permissions, uses slugField).
- **User Collection** — Added `roles` (relationship to rbac-roles, hasMany) and `isAdmin` (checkbox) fields with admin-only write access.
- **System Settings Global** (`src/globals/SystemSettings/`) — `selfActionGuards.review` and `selfActionGuards.publish` booleans for toggling separation-of-duties enforcement.
- **Active Role Resolution** (`src/access/rbac/resolve-active-role.ts`) — Reads active role from `payload-preferences`, validates against assigned roles, builds permission Set, caches on `req.context`.
- **Gate 1 Access Factory** (`src/access/rbac/gate1/`) — `createCollectionAccess()` checks permission keys and applies scope constraints (`:own`, `:own-draft`, `:published`, etc.) as Payload Where queries. Multiple scoped keys OR'd together.
- **Gate 2 Hooks** (`src/hooks/rbac/self-action-guard.ts`) — `enforceSelfActionGuard` blocks self-approve/self-publish; `enforceRecallGuard` blocks recall after step approval. Admin exempt.
- **Role Switcher Component** (`src/components/admin/RoleSwitcher/`) — Client-side dropdown in admin sidebar for switching active role.
- **Audit Trail Enhancement** — Added `activeRole` and `matchedPermission` fields to audit-logs; restricted audit-log access to admin users.
- **Seed Migration** — Creates all permission entries + Editor/Reviewer/Publisher default roles. Migrates existing users to `isAdmin: true`.
- **Tests** — 24 passing unit tests for permission key registry; integration test suites for Gate 1 and Gate 2.

## Problems and Solutions

1. **payload-auditor doesn't support globals** — System-settings audit logging is done via a manual `afterChange` hook that creates an audit-log entry directly.
2. **Generated types lag behind new collections** — After adding collections, `pnpm generate:payload-types` + `pnpm generate:payload-db-schema` must run before TypeScript compiles.
3. **Scope constraint typing** — Payload's `Where` type doesn't like inline `and` arrays with narrowed object literals; solved with explicit `as Where` casts.

## Notes

- Gate 1 access functions are created but **not yet wired** to existing collections. Wiring should be done incrementally per collection to avoid breaking changes.
- Gate 2 hooks reference `submittedBy` and `workflowState` fields that don't exist on content collections yet — they'll activate once the publication workflow is implemented.
- The `workflow-in-review` and `workflow-approved` scope constraints are placeholders pending workflow field design.
- Run `pnpm generate:all` after merging to regenerate all artifacts.
- A DB migration (`20260506_070000_seed_rbac_defaults`) will run on next `pnpm payload migrate`.
