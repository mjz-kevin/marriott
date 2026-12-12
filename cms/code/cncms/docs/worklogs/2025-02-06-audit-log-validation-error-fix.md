# Worklog: Audit Log Validation Error Fix

**Date:** 2025-02-06
**Task:** Fix ValidationError during SSO login and add sensitive field redaction

---

## Problem

When users logged in via SSO, the console showed unhandled ValidationError:

```
Error [ValidationError]: The following field is invalid: User
```

This occurred during SSO user sync (create/update operations) before authentication completed.

---

## Root Cause

1. The `payload-auditor` plugin's audit log collection has a **required** `user` relationship field
2. During SSO sync, `req.user` doesn't exist yet (user hasn't authenticated)
3. The plugin sets `user: 'anonymous'` (string) when no user exists, but the field expects a user ID
4. This caused validation to fail when creating audit logs

**Source:** `/playground/payload-auditor/src/collections/auditor.ts:51-55` - `user` field is `required: true`

---

## Solutions Implemented

### 1. Made `user` field optional in audit logs

**File:** `src/plugins/auditor/index.ts:28-44`

- Modified `addDataFieldsToCollection()` to set `required: false` on the `user` field
- Allows audit logs to be created when user is `null`

### 2. Convert 'anonymous' string to null

**File:** `src/plugins/auditor/index.ts:6-24`

- Added `createCustomLogger()` that converts `user: 'anonymous'` to `user: null`
- Ensures the relationship field receives a valid value (null) instead of invalid string

### 3. Fixed SSO user sync transaction safety

**Files:**

- `src/plugins/sso/lib/user-sync.ts:19` - Added `req: PayloadRequest` parameter
- `src/plugins/sso/lib/user-sync.ts:43,60` - Passed `req` to all `payload.update/create()` calls
- `src/plugins/sso/endpoints/callback.ts:202` - Pass `req` when calling `syncUser()`

**Why:** As per AGENTS.md:228, must pass `req` to nested operations in hooks for transaction safety

### 4. Type cleanup

- Removed custom `SSOUser` type, now using `TypedUser` from Payload
- Updated return type: `Promise<SSOUser>` → `Promise<TypedUser>`

---

## Additional Feature: Sensitive Field Redaction

### Problem

Audit logs were storing passwords in plain text in `submittedDoc` field.

### Solution

**Files:**

- `src/plugins/auditor/utils.ts` - Created `redactSensitiveFields()` utility
- `src/plugins/auditor/index.ts` - Integrated redaction into `customLogger`

**Features:**

- Only redacts string fields
- Only applies to `submittedDoc` (not `beforeDoc` or `afterDoc`)
- Default fields: `['password', 'confirm-password']`
- Configurable via `auditor({ fieldsToRedact: [...] })`

**Usage:**

```typescript
// Default
auditor()

// Custom
auditor({ fieldsToRedact: ['password', 'ssn', 'creditCard'] })
```

---

## Notes

1. **Login/logout events still show users correctly** - These hooks have direct access to `args.user.id`
2. **Only `afterChange` hooks affected** - Login/logout don't use `customLogger`
3. **Transaction safety critical** - Without `req`, operations run in separate transactions
4. **Used `unknown` instead of `any`** - Better type safety in `redactSensitiveFields()`

---

## Testing

After fixes:

- ✅ SSO login works without ValidationError
- ✅ Audit logs created with `user: null` for SSO sync operations
- ✅ Login/logout audit logs show correct user
- ✅ Passwords redacted in audit logs
- ✅ TypeScript compilation passes

---

## References

- payload-auditor source: `/playground/payload-auditor/`
- AGENTS.md:228 - Transaction safety rules
- AGENTS.md:198 - Local API access control patterns
