# Fix SSO Refresh-Token and Session Lifecycle

## Summary

SSO-logged-in admin users were bounced to `/admin/logout-inactivity` after a
short while and could not log out properly. Root cause was several layered
mismatches between `@payloadcms/plugin-oauth2` and Payload's session-tracking
auth. Fixed by re-shaping the SSO flow so Payload fully owns session lifecycle
(JWT signing, refresh, per-session revocation) and SSO is used only for initial
identity assertion.

## Problems (in the order we discovered them)

1. **Refresh-token 403s every SSO session.** Payload's `refresh.js` requires
   `req.user._sid` to match a row in `user.sessions`. The OAuth2 plugin's login
   flow never wrote a session row and the OAuth2 strategy never propagated the
   id_token's `sid` claim onto `req.user._sid`. Every scheduled refresh
   triggered Payload's "session gate" Forbidden and the admin UI interpreted
   that as inactivity logout.

2. **Logout button no-op after a failed refresh.** Once refresh returned 403,
   the auth provider cleared the in-memory `user`, but the cookie remained in
   the browser. The logout handler short-circuits on `if (user && user.collection)`,
   so no POST was ever sent — the user appeared stuck.

3. **Original IdP id_token has only ~15 min lifetime.** Cookies expired with no
   refresh path because Marriott's IdP rejects the `offline_access` scope, so
   no refresh_token is issued.

4. **`@payloadcms/plugin-oauth2@4.15.4` `getRefreshHook` is broken for
   `usePayloadJWT: true`.** It re-signs the JWT and returns it in the JSON
   body but **omits `setCookie: true`**, so `refreshHandler` never updates the
   `payload-token` cookie. The browser keeps the original login cookie;
   refreshes appear to succeed only within its initial window, then everything
   403s. Affects both SSO and local logins once SSO is enabled.

5. **Plugin's `collectionOptions.hooks.afterLogin` runs *before* `req.user` is
   set.** Our first attempt at writing a session row from there silently
   skipped every login. The standard collection `hooks.afterLogin` (line 274 of
   `getLoginEndpoint.js`) fires after `req.user = resolvedUser` and receives
   the resolved user directly.

6. **Confusion side-trip.** Clearing site data briefly "fixed" the issue,
   which made it look like a stale-cookie problem. It wasn't — a fresh SSO
   login produces a fresh-but-still-broken cookie. The skill's "Don't forget
   the client" guidance applies, but we should also test that the fix holds
   past the initial token's window before concluding.

## Choices

- **SSO owns identity, Payload owns session.** Rejected the "SSO owns
  everything" model (`useSessions: false`) because we want per-device session
  revocation in the admin. Set `usePayloadJWT: true` in the plugin so the
  cookie becomes a Payload-signed JWT governed by
  `Users.auth.tokenExpiration`.

- **Don't fork the plugin.** Instead, override the broken
  `getRefreshHook` by registering our own `hooks.refresh` on the Users
  collection. Payload's refresh loop breaks on the first truthy hookResult,
  and the plugin appends its hook after existing ones — so ours runs first and
  short-circuits the broken one.

- **No hard ceiling tied to IdP `exp`.** Sessions can extend indefinitely 15
  min at a time. Revocation is "delete the row, takes effect within ≤15 min."
  Acceptable for an admin CMS.

- **`tokenExpiration` is env-driven.** Default 900s (matches Marriott id_token
  lifetime). Overridable via `AUTH_TOKEN_EXPIRATION_SECONDS`.

## Solution Components

- `verifyMarriottSSO` — sets `user._sid` from the id_token's `sid` claim so
  Payload's refresh.js/logout.js can find the matching session row.
- `writeSessionAfterSSOLogin` — collection-level `afterLogin` hook that
  decodes the id_token, writes/refreshes a session row keyed by that `sid`,
  gated on `_strategy === 'marriott-sso'` so local login isn't affected.
- `refreshTokenHook` — collection-level `refresh` hook that calls Payload's
  own `getFieldsToSign` + `jwtSign` and returns `{ ...result, setCookie: true }`,
  bypassing the plugin's broken hook.
- `oAuth2Plugin` config: `usePayloadJWT: true`.
- `Users.auth.tokenExpiration` from `AUTH_TOKEN_EXPIRATION_SECONDS` env
  (default 900s).

## Files Modified

- `src/collections/Users.ts` — `tokenExpiration` from env, restored `sessions`
  array field, registered `refreshTokenHook` + `writeSessionAfterSSOLogin`.
- `src/plugins/sso/marriottSSO.ts` (renamed from `verifyMarriottSSO.ts`) —
  added `refreshTokenHook` and `writeSessionAfterSSOLogin`, set `_sid` in
  `verifyMarriottSSO`.
- `src/payload.config.ts` — `usePayloadJWT: true` on the SSO collection.
- `.env.example` — `AUTH_TOKEN_EXPIRATION_SECONDS` template.
- `src/components/admin/SessionRowLabel.tsx` — kept; used by the sessions
  field UI.

## Notes

- The `users_sessions` DB table is left as-is. Dropping it would be a
  destructive migration for no real gain.
- There's a small race window in `writeSessionAfterSSOLogin` between the read
  (in `verifyMarriottSSO`) and the update — a concurrent login from another
  browser could lose its session row. Negligible for our user base; can add a
  re-fetch right before update if it ever bites.
- If the OAuth2 plugin fixes `getRefreshHook` upstream (adds `setCookie: true`),
  our `refreshTokenHook` becomes a no-op duplicate and can be removed.
