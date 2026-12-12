# Extend Viewer Role Read Permissions & Fix Custom Field Read-Only

## Problem

1. The Viewer role only had `users:read` and `users:update:own-record` permissions.
   Viewers couldn't browse any content collections in the admin panel.

2. Custom field components (`UrlFieldComponent`, `AudienceVariantsField`,
   `AudienceRuleBuilder`) ignored the form-level disabled state, so fields
   remained editable even when the logged-in user had no update permission.

## Solution

### Viewer Role Permissions

Updated `getViewerPermissions()` in `src/access/rbac/permission-keys.ts` to
include read access for all content collections:

- All 6 content page collections via `CONTENT_PAGE_COLLECTIONS` (page-layouts,
  marketing-pages, loyalty-pages, more-choices-pages, camp-templates,
  legal-pages)
- json-pages, media, audiences, audience-parameters

Created seed migration `20260727_083400_extend_viewer_role_read_permissions.ts`
that calls `ensureDefaultRolePermissions()` to append the new permission links
to the existing Viewer role. Data-only migration — no schema changes.

### Custom Field Read-Only Fix

**Root cause:** Payload sanitizes field permissions by deleting denied operations
(`update: false`) and collapsing remaining permissions to `true`. Custom field
components that only check the `readOnly` prop from server-side form state miss
the "no update" signal. Payload's built-in fields work because they also check
the Form component's `disabled` state, which reflects `!hasSavePermission`.

**Fix:** Added `useForm().disabled` from `@payloadcms/ui` to each custom
component to derive read-only state:

- **`UrlFieldComponent`** — `isReadOnly = readOnlyFromProps || formDisabled`,
  passed to `<TextInput readOnly>`.
- **`AudienceVariantsField`** — `isReadOnly` passed to inner `<ArrayField
  readOnly>`. The `DrawerToggler` remains clickable so viewers can open the
  drawer to inspect existing overrides.
- **`AudienceRuleBuilder`** — `isReadOnly` passed as `disabled` to
  `<QueryBuilder>`, which cascades to all child controls (selectors, value
  editors, add/remove buttons).

## Notes

- `useForm()` defaults to `{}` when no Form context exists, so `formDisabled`
  is `undefined` (falsy) — safe for any future use outside a form.
- `useField().disabled` only reflects `processing || initializing`, NOT the
  form's permission-based disabled state — that's why `useForm().disabled` is
  the correct source.
- All permission keys already existed in the DB from prior seed migrations;
  the new migration only inserts `rbac_roles_rels` rows.
