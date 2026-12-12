# Worklog: Dynamic RBAC Plugin Design

**Date:** 2026-04-06
**Task:** Design a dynamic RBAC plugin for runtime-configurable access control
**Status:** Plan — refined, ready for implementation

---

## Problem

The CMS has no roles or permissions. All collections are either fully public or use Payload defaults. Marriott needs runtime-configurable access control where admins can create roles, assign permissions, and attach developer-defined conditions — without redeploying.

## Features

### What's Supported

- **Dynamic role creation** — admins create/edit/delete roles via admin UI at runtime
- **Dynamic permission management** — CRUD permissions per collection, assignable to roles
- **Composite roles** — roles can include child roles, inheriting all their permissions recursively. Circular dependencies are detected at save time (beforeValidate rejects) and at resolution time (visited set breaks cycles during flattening)
- **Developer-defined conditions** — code-level functions (e.g. `is-creator`) that return Payload `Where` clauses, attachable to permissions by admins
- **Multiple roles per user** — permissions merged from all assigned roles
- **Denormalized access checks** — zero DB queries at request time
- **Admin permissions grid** — custom admin view for visual permission management
- **Admin role** — protected role with full access, auto-seeded by migration
- **Anti-lockout protection** — prevents removing the last admin's role
- **Allowlist model** — no explicit Deny; absence of permission = denied
- **Deny by default** — ALL collections are RBAC-protected unless explicitly excluded. Prevents accidental exposure when new collections are added.

### What's NOT Supported (by design)

- Explicit Deny rules (like AWS IAM)
- Condition composition logic (AND/OR between conditions) — all conditions on a permission use OR
- Field-level permissions (Payload field access only returns boolean, no query constraints)
- Per-document permission overrides

## How Permissions Work

### Permission Structure

Each permission represents a single action on a single collection:

```
Format: {collection-slug}:{action}
Examples: page-layouts:create, page-layouts:read, media:delete
```

A permission record contains:

| Field | Type | Description |
|---|---|---|
| `label` | text | Human-readable name (e.g. "Edit Page Layouts") |
| `slug` | text, unique, indexed | Machine name (e.g. `page-layouts:update`) |
| `scope` | text | Collection slug this applies to (e.g. `page-layouts`) |
| `action` | select | `create`, `read`, `update`, `delete` |
| `conditions` | select, hasMany | Condition names from the code registry (e.g. `['is-creator']`) |

### Conditions

Conditions are functions defined in code that return a Payload `Where` clause. They narrow the scope of a permission.

Example: a permission `page-layouts:update` with condition `is-creator` means "can update page layouts, but only ones they created."

```ts
// Defined by developers in code
registry.register('is-creator', {
  label: 'Created by this user',
  fn: (user) => ({ createdBy: { equals: user.id } }),
})
```

- Conditions are **registered in code** at boot time (safe, not arbitrary user input)
- Admins **attach** conditions to permissions via the admin UI
- Multiple conditions on one permission are combined with **OR** logic
- The registry dynamically populates the `conditions` select field options on the permissions collection

Initial condition: `is-creator` only. Department-based conditions (`same-department`) to be added later.

## How Roles Work

### Role Structure

| Field | Type | Description |
|---|---|---|
| `name` | text, unique | Role name (e.g. "Content Editor") |
| `slug` | text, unique, indexed | Machine name (e.g. `content-editor`) |
| `permissions` | relationship to `permissions`, hasMany | Direct permissions |
| `childRoles` | relationship to `roles`, hasMany | Inherits all permissions from child roles |
| `isProtected` | checkbox, admin readOnly | Prevents deletion (for admin) |

### Composite Roles

Roles can include child roles. Permissions are resolved recursively:

```
Admin
├── Content Manager (child role)
│   ├── page-layouts:create
│   ├── page-layouts:read
│   ├── page-layouts:update
│   └── page-layouts:delete
├── Media Manager (child role)
│   ├── media:create
│   ├── media:read
│   └── media:delete
└── (direct permissions)
    └── users:read
```

A user with "Admin" role inherits all permissions from Content Manager + Media Manager + its own direct permissions.

### Cycle Detection

A `beforeValidate` hook on the roles collection walks the child role graph and rejects saves that would create circular references (e.g. Role A → child Role B → child Role A).

### Protected Roles

The `isProtected` flag prevents deletion. The admin role is created with this flag on first init.

## How Users Are Managed

### Fields Injected by Plugin

| Field | Type | Description |
|---|---|---|
| `roles` | relationship to `roles`, hasMany | Assigned roles |
| `resolvedPermissions` | json, admin readOnly | Denormalized flat permissions array |
| `isAdmin` | checkbox, admin readOnly | Denormalized flag for fast bypass |

### `resolvedPermissions` Format

```ts
[
  { action: 'page-layouts:read', conditions: [] },              // unconditional
  { action: 'page-layouts:update', conditions: ['is-creator'] }, // conditional
  { action: 'media:read', conditions: [] },
]
```

This is a **read-only computed field**. Admins don't edit it directly — it's recomputed whenever the user's roles or the roles/permissions themselves change.

### SSO Users

New users created via SSO login start with `resolvedPermissions: []` (no access). An admin must assign roles manually after the user's first login.

## Denormalization Flow

The core design: **expensive resolution at write time, zero-cost checks at read time.**

### When a Role Changes

```
Role afterChange hook fires
  → Recursively resolve all permissions (walk childRoles, detect cycles)
  → Find all users with this role assigned
  → Find users with any ancestor role (roles that include this role as a child)
  → For each affected user:
      → Collect permissions from ALL their assigned roles
      → Deduplicate
      → Write resolvedPermissions + isAdmin to user
      → Pass context: { rbacSkipDenormalize: true } to prevent infinite loops
      → Pass req for transaction safety
  → Paginate user updates in batches of 100
```

### When a Permission Changes

```
Permission afterChange hook fires
  → Find all roles that include this permission
  → For each affected role, trigger the role resolution flow above
```

### When a User's Roles Change

```
User afterChange hook fires (if roles field changed)
  → Check context.rbacSkipDenormalize (skip if set, prevents loops)
  → Collect permissions from all assigned roles (recursive resolution)
  → Write resolvedPermissions + isAdmin to user
```

### When a Role is Deleted

```
Role beforeDelete hook fires
  → Block if role.isProtected
  → Find all users with this role
  → Remove role from users, recompute their permissions
```

### When a Permission is Deleted

```
Permission afterDelete hook fires
  → Find all roles containing this permission
  → Remove permission from roles
  → Trigger role resolution for affected users
```

## Access Control at Runtime

### Factory Function

```ts
// Auto-applied to protected collections by the plugin:
access: {
  read: createAccessControl('page-layouts', 'read'),
  create: createAccessControl('page-layouts', 'create'),
  update: createAccessControl('page-layouts', 'update'),
  delete: createAccessControl('page-layouts', 'delete'),
}
```

### Runtime Logic (zero DB queries)

```
1. No user? → return false
2. user.isAdmin? → return true
3. Find entry in user.resolvedPermissions where action === '{scope}:{action}'
4. Not found? → return false
5. Found, no conditions? → return true (full access)
6. Found with conditions? →
   → Look up each condition function from the registry
   → Call each with the user
   → Merge returned Where clauses: { or: [condition1, condition2, ...] }
   → Return the merged Where clause (Payload filters at DB level)
```

### Example: Department-Based Access (future)

Same permission slug, different behavior per role:

| Role | Permission | Conditions | Result |
|---|---|---|---|
| Global Editor | `page-layouts:update` | (none) | Can edit all page layouts |
| Regional Editor | `page-layouts:update` | `same-department` | Can only edit their department's page layouts |
| Content Author | `page-layouts:update` | `is-creator` | Can only edit page layouts they created |

## Bootstrapping

1. **`onInit` hook**: If no `admin` role exists, create it with all permissions for all protected collections (no conditions). Assign to the first user.
2. **Anti-lockout hook**: `beforeChange` on Users blocks removing admin role if the user is the last admin.
3. **Fallback**: If `user.resolvedPermissions` is undefined (pre-migration users), treat as no permissions. `isAdmin` flag ensures admin access is never lost.

## Plugin Config API

```ts
// In payload.config.ts
rbacPlugin({
  conditions: conditionRegistry,
  // Collections excluded from RBAC enforcement (all others are protected by default)
  excludedCollections: [
    'payload-jobs', 'payload-kv', 'payload-locked-documents',
    'payload-migrations', 'payload-preferences',
  ],
  adminRoleSlug: 'admin',
})
// Excluded collections are NOT public — they retain Payload's default access
// (requires authenticated user). They are simply not managed by RBAC.
```

The plugin:
1. Adds `permissions` and `roles` collections to Payload config
2. Injects `roles`, `resolvedPermissions`, `isAdmin` fields onto Users collection
3. Attaches afterChange/beforeDelete hooks to `roles` and `permissions`
4. Attaches afterChange hook to Users (role assignment changes)
5. Wraps **all collections** (except `excludedCollections`) with `createAccessControl()` for each CRUD operation — deny by default
6. Registers `onInit` hook to seed admin role
7. Adds the permissions grid admin view

## Plugin Structure

```
src/plugins/rbac/
├── index.ts                    # Plugin entrypoint
├── types.ts                    # Type definitions + declare module augmentation
├── collections/
│   ├── permissions.ts          # Permissions collection config
│   └── roles.ts                # Roles collection config
├── conditions/
│   ├── registry.ts             # ConditionRegistry class
│   ├── is-creator.ts           # Built-in condition
│   └── index.ts                # Default conditions + export
├── hooks/
│   ├── resolve-permissions.ts  # Core resolution logic (shared)
│   ├── role-after-change.ts    # Role changed → update affected users
│   ├── permission-after-change.ts  # Permission changed → update affected roles/users
│   ├── user-after-change.ts    # User roles changed → recompute their permissions
│   ├── role-before-delete.ts   # Prevent deleting protected roles, cleanup users
│   └── seed-admin.ts     # onInit: create admin role + assign to first user
├── access/
│   ├── check-permission.ts     # Access control factory
│   └── index.ts
└── components/
    └── PermissionsGrid/        # Admin UI (custom view)
        ├── index.tsx            # Server component — data fetching
        ├── Grid.tsx             # Client component — interactive grid
        └── styles.scss
```

## Admin Permissions Grid

Custom admin view at `/admin/permissions-grid`:

- **Rows**: Roles
- **Columns**: Permissions grouped by collection (page-layouts:create, page-layouts:read, etc.)
- **Cells**: Checkbox (granted/not) + optional condition selector dropdown
- **Actions**: Create role, delete role, assign child roles

Registered via `admin.components.views` with a nav link in `afterNavLinks`.

## Performance

| Operation | Cost |
|---|---|
| Access check (per request) | 0 DB queries — reads `user.resolvedPermissions` in memory |
| Role change | O(R + U) queries — R = role graph depth, U = affected user count (paginated in batches of 100) |
| Permission change | O(P + R + U) — P = roles containing permission, then same as role change |

## Migration

After implementing the plugin collections and fields, run `pnpm migration:create rbac-plugin` to auto-generate the migration. The migration will include:

1. Create `rbac_permissions` and `rbac_roles` tables (plus join tables for relationships)
2. Add `roles`, `resolved_permissions`, `is_admin` columns to `users` table
3. Seed initial data (CRUD permissions per protected collection, admin role) via the `onInit` hook — not in the migration script itself

## Implementation Steps (from refined plan)

1. Condition registry (`src/plugins/rbac/conditions/`)
2. Collections — `rbac-permissions`, `rbac-roles` (admin group: "Access Control")
3. Types + module augmentation (`src/plugins/rbac/types.ts`)
4. Core resolution logic (`src/plugins/rbac/hooks/resolve-permissions.ts`)
5. Denormalization hooks (role, permission, user afterChange)
6. Access control factory (`src/plugins/rbac/access/check-permission.ts`)
7. Plugin entrypoint — follows `cacheManagerPlugin` pattern
8. Seed/bootstrap — `onInit` creates admin role + assigns to first user
9. Anti-lockout — `beforeChange` on Users blocks removing last admin
10. Admin permissions grid UI
11. Register in `payload.config.ts` + update auditor and cache-manager configs
12. Migration
13. Integration tests (`tests/int/rbac/rbac.int.spec.ts`)

## TODOs After RBAC Implementation

- Update auditor plugin's `customAccess` to use RBAC instead of `!!req.user`. The `payload-auditor` plugin's built-in default checks `req.user?.role === 'admin'` which doesn't work with our Users collection — replace with RBAC permission check.
- Review whether any collections need public `read` on the Payload access layer. Currently all collections require authentication. The subgraph uses `overrideAccess: true` so public frontend access is unaffected.

## Design Guidelines

### Don't hardcode permissions to roles

Roles are configured by admins at runtime, not in code. Don't write collection access rules that check for specific role names (e.g. `if (user.role === 'editor')`). The RBAC plugin handles all access via `createAccessControl()` — collections should not have their own complex access logic.

### Default roles and permissions via migration

Seed sensible defaults using migration scripts:
- **Admin** — full access to everything
- **Editor** — CRUD on content collections
- **Viewer** — read-only on content collections

Admins assign these roles to users via the admin UI. New roles can be created at runtime without code changes.

### Users collection access

The Users collection is **not managed by RBAC** — it has its own hardcoded access rules using two default roles seeded by migration: `admin` and `user`.

- **admin** — can read and edit all users
- **user** — can read all users, can only edit their own profile

These checks live directly in the Users collection access config, not through the RBAC plugin.

### Use developer-defined conditions for conditional access

Don't write per-collection access functions for conditional logic. Instead, define conditions in the registry and let admins attach them to permissions:

- **Global conditions** — apply to any collection (e.g. `is-creator`: `{ createdBy: { equals: user.id } }`)
- **Collection-specific conditions** — only relevant to certain collections (e.g. `is-published` for page-layouts: `{ _status: { equals: 'published' } }`, or a future `same-department` for department-scoped content)

The permissions collection's `scope` field determines which collection a permission applies to. A condition attached to a `page-layouts:read` permission only affects page-layouts queries, even if the same condition name exists for other collections.

## Notes

- Inspired by Strapi's RBAC model but adapted for Payload's query-based access control
- Strapi evaluates permissions dynamically; we denormalize for zero-query runtime checks
- Conditions are code-defined (safe) but admin-attachable (flexible)
- Multi-instance safe — no global server memory, all state in DB
- Collection slugs prefixed with `rbac-` to avoid conflicts
- Must preserve existing hooks on Users (auditor plugin also attaches hooks)
