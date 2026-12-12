# Add Viewer Role for New SSO Users

## Problem

When a user authenticates via Marriott SSO for the first time, a new user record
is created without any role. Since Gate 1 denies all access when no active role
is resolved, these users cannot do anything in the admin panel — not even view
or update their own profile.

## Solution

Introduced a **Viewer** role as the default role auto-assigned to new SSO users.

### Changes

- Added `getViewerPermissions()` returning minimal permissions: `users:read` and
  `users:update:own-record`.
- Added Viewer to `DEFAULT_ROLE_DEFS` in the RBAC seed helper.
- Created seed migration `20260518_131200_seed_viewer_role_rbac.ts`.
- Updated `verifyMarriottSSO.ts` to look up the Viewer role and assign it to
  newly created users.
- Created `PendingRoleBanner` client component that shows a warning on the
  dashboard for users whose only role is Viewer, prompting them to contact
  an admin.
- Registered the banner in `payload.config.ts` `beforeDashboard`.
- Updated `docs/cms_docs/rbac-design.md`.

### Additional Fix

- Fixed lint error in `tests/int/rbac/role-cache.int.spec.ts` (`Function` type).
- Added "prefs" and "resub" to cspell workspace dictionary.

## Notes

- The Viewer role is marked `isDefault: true` so it cannot be deleted by admins.
- If the Viewer role doesn't exist in the DB (edge case before migration runs),
  user creation still succeeds — just without a role assigned.
- The banner uses `useAuth()` to check user roles client-side; it only renders
  when the user's sole role is Viewer.
