# Worklog: @payloadcms/plugin-oauth2 Integration

**Date:** 2026-04-06
**Task:** Replace custom ssoPlugin with official @payloadcms/plugin-oauth2 for Auth0 SSO login

---

## Problem

Migrating from the custom `ssoPlugin` (in `src/plugins/sso/`) to the official `@payloadcms/plugin-oauth2` package. Several issues were encountered during integration with Auth0.

Auth0 is just the first step, next we will integrate with Marriott SSO once deployed.

## Issues and Solutions

### 1. Callback URL mismatch

The plugin constructs its callback URL as `/api/users/{strategyName}/login`, not a fixed path like the old plugin's `/api/auth/sso/callback`. With `strategyName: 'marriott-sso'`, the callback becomes `/api/users/marriott-sso/login`. Must be registered in Auth0's Allowed Callback URLs.

### 2. Auth0 access_token is opaque (no JWT header)

The plugin defaults to storing the `access_token` in its cookie. Auth0 returns an opaque access token (no `kid` in header) unless a custom API audience is configured. The strategy's `jwtVerify` fails with "No key found in token header".

**Fix:** `token: 'id_token'` — the OIDC id_token is always a proper JWT with JWKS support.

### 3. Missing `preferred_username` claim

The plugin's `defaultVerify` looks for `preferred_username` in the token to match/create users. Auth0's id_token (especially for social logins like Google) does not include this claim. Result: `defaultVerify` silently returns `{user: null}`.

**Fix:** `usernameField: { name: 'email', type: 'email' }` to match users by email instead.

### 4. `usernameField` string lookup fails for implicit auth fields

Setting `usernameField: 'email'` as a string causes the plugin to search `collection.fields` for a field named `email`. But `email` is an implicit auth field in Payload — it's not in the explicit fields array. The plugin throws: `Username field "email" not found in collection "users"`.

**Fix:** Pass the field as an object `{ name: 'email', type: 'email' }` to bypass the field lookup entirely.

### 5. LoginButton placement

The plugin injects `LoginButton` into Payload's `beforeLogin` slot (above the login form). To place it below the Login button, set `LoginButton: false` on the plugin and register the component manually via `afterLogin` in admin config, hardcoding `endpointSlug` and `disabled` props.

### 6. `auth: true` vs `auth: {}` for oAuth2Plugin compatibility

The plugin's `defaultVerify` checks `typeof collection.auth === 'object'` to decide whether to set a random password for SSO-created users. With `auth: true` (boolean), the check fails, password is never set, and `payload.create` throws `ValidationError: password is required`.

**Fix:** `auth: {}` — functionally identical to `auth: true` but passes the plugin's type check.

### 7. Migration — keeping the `name` field

The auto-generated migration initially dropped all old ssoPlugin fields including `name`. Since Auth0's id_token includes a `name` claim and the plugin's `defaultVerify` spreads `...token` onto the user, we added `name` as an explicit field on Users so it's auto-populated on login. The final migration only drops `oauth_sub` and `oauth_data`.

## Files Changed

- `src/payload.config.ts` — oAuth2Plugin config, removed old ssoPlugin import
- `src/collections/Users.ts` — `auth: {}`, added `name` field with index
- `src/components/admin/SSOLoginButton.tsx` — Custom login button component
- `src/components/admin/SSOLoginButton.scss` — Button styles using Marriott brand colors
- `src/app/(payload)/custom.scss` — CSS variables (`--marriott-orange`, `--marriott-orange-hover`)
- `src/migrations/20260406_041607_oauth2_plugin_fields.ts` — Drops old ssoPlugin fields
- `.env.example` — Removed `SSO_BUTTON_TEXT`

## Notes

- `disableLocalStrategy: false` — local password login kept as fallback in case SSO is unavailable.
- Brand CSS variables in `custom.scss` are reusable across any admin component.
- The old `ssoPlugin` code in `src/plugins/sso/` can be removed once the new plugin is confirmed working in all environments.
- The `preferred_username` column added by the plugin's dev-mode push can be dropped in a future migration if `usernameField: email` is confirmed as the final approach.