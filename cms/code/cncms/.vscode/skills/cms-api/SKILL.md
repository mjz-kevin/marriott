---
name: cms-api
description: 'Call the cncms Payload REST API — local (http://localhost:3000) or any deployed environment (dxp-dev, stage, prod) — using a base URL + a payload-token. Authenticates as the current logged-in user with their existing RBAC permissions (no escalation). Use when asked to create, update, or query documents via curl/REST against any cncms instance, for example seeding audience parameters on dxp-dev, fixing a record in dev, or verifying an endpoint locally.'
user-invocable: true
---

# CMS API

## Keywords

cms api, cncms api, payload rest, payload-token, call cms, curl cms, local cms api, deployed cms api, dxp-dev, dxp dev, hit /api/, remote create, audience parameters via REST

## When to use

The user wants to read/write documents against a cncms Payload instance — local or remote — through the REST API. You only need two things: a **base URL** and a **payload-token**.

Common cases:

- Creating demo content on `dxp-dev` for stakeholder review
- Quickly verifying a deployed endpoint behaves as expected
- Fixing one record in any environment without a DB session
- Hitting the local server when seed-content scripts would be overkill

For bulk content creation from designs/screenshots/specs against the **local** dev server, prefer the `seed-content` skill — it understands schemas and uploads media. Use this skill when you specifically want to talk to the HTTP API (e.g. against a deployed env where you don't have DB access).

## Inputs you must collect

Before making any API call, confirm:

1. **Base URL** — e.g. `http://localhost:3000`, `https://dxp-dev.marriott.com.cn`, `https://dxp-stage…`, `https://dxp-prod…`. If only "the CMS" was mentioned, ask which one.
2. **`payload-token`** — see "How to get the token" below. If the user didn't provide one, **stop and ask** rather than guessing or reusing a stale one.

Optional: target locale (`zh` | `en`) — only matters for localized fields.

## Critical: auth header, not cookie

Send the token via header — `Authorization: JWT <token>`. The `payload-token` cookie alone is not picked up by the REST API on the SSO-enabled deployments.

```
Authorization: JWT eyJhbGciOi...
```

This works against any cncms instance (local or deployed) because Payload's local JWT strategy is always enabled (`disableLocalStrategy: false` in `src/payload.config.ts`).

Symptoms when you get the auth wrong:

- `GET /api/users/me` → `{"user":null,...}`
- Any protected endpoint → `403 {"errors":[{"message":"您无权执行此操作。"}]}` (or English equivalent depending on locale)

Sanity check before doing anything destructive:

```sh
curl -s "$BASE/api/users/me" -H "Authorization: JWT $TOKEN" | head -c 300
# Expect: {"user":{"id":...,"email":"...","roles":[...]}}
```

If `user` is `null`, the token is invalid/expired — ask for a fresh one.

## How to get the token

Tokens are short-lived (~15 min `exp`). Always ask the user for a fresh one — never reuse one from an earlier session, even within the same conversation if more than a few minutes have passed.

**If the user has not provided a token, stop and ask for one before making any API calls.** Don't guess, don't proceed without it. Use this prompt verbatim (or close to it):

> I need a fresh `payload-token` to call the CMS REST API. To grab one:
>
> 1. Open the target CMS admin in Chrome (e.g. `http://localhost:3000/admin` for local, or `https://dxp-dev.marriott.com.cn/admin` for dxp-dev) — log in if you aren't already.
> 2. Open DevTools → **Application** tab → **Storage** → **Cookies** → select the site origin.
> 3. Find the `payload-token` cookie and copy its **Value** (the long `eyJ…` string).
> 4. Paste it here, along with the base URL if it's not obvious.
>
> Token expires ~15 minutes after issue, so grab it right before pasting.

If a call later returns `401` or `users/me` returns `{"user":null}` mid-session, the token has expired — ask for a fresh one rather than retrying.

## Generic patterns

```sh
BASE='https://dxp-dev.marriott.com.cn'   # or http://localhost:3000
TOKEN='<paste payload-token value here>'

# List
curl -s "$BASE/api/<slug>?limit=20" -H "Authorization: JWT $TOKEN"

# Filter by field
curl -s "$BASE/api/<slug>?where[key][equals]=memberLevel&limit=1" \
  -H "Authorization: JWT $TOKEN"

# Read one
curl -s "$BASE/api/<slug>/<id>" -H "Authorization: JWT $TOKEN"

# Create
curl -s -X POST "$BASE/api/<slug>?locale=zh" \
  -H "Authorization: JWT $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{ "...": "..." }'

# Update (partial)
curl -s -X PATCH "$BASE/api/<slug>/<id>?locale=zh" \
  -H "Authorization: JWT $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{ "...": "..." }'

# Delete (most collections deny this — check access control first)
curl -s -X DELETE "$BASE/api/<slug>/<id>" -H "Authorization: JWT $TOKEN"
```

For localized fields, **always pass `?locale=<zh|en>`** — without it Payload writes to the default locale (`zh`) only, and you can't easily tell which locale a value ended up in.

## Recipe — audience parameters

Collection slug: `audience-parameters`. Fields are defined in `src/collections/AudienceParameters/index.ts`. Key things:

- `label` / `description` / option `label` are **localized** — pass `?locale=zh` (or `en`).
- `type` is one of `text | number | boolean | enum | dateTime`.
- `source` is `wire` (frontend supplies value) or `server` (computed). When `server`, also set `serverProvider` (today only `currentDateTime`).
- `options` array only applies when `type === "enum"`. Each option needs `value` (stable wire identifier) and `label` (localized display).

Number parameter:

```sh
curl -s -X POST "$BASE/api/audience-parameters?locale=zh" \
  -H "Authorization: JWT $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "key": "memberPointsBalance",
    "label": "会员积分余额",
    "description": "会员当前可用积分余额(整数)。",
    "type": "number",
    "source": "wire",
    "activeInd": true
  }'
```

Enum parameter (member levels — values match `code` in `.content-dump/member-levels.json`):

```sh
curl -s -X POST "$BASE/api/audience-parameters?locale=zh" \
  -H "Authorization: JWT $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "key": "memberLevel",
    "label": "会员等级",
    "type": "enum",
    "source": "wire",
    "activeInd": true,
    "options": [
      { "value": "member",     "label": "会员" },
      { "value": "silver",     "label": "银卡会员" },
      { "value": "gold",       "label": "金卡会员" },
      { "value": "platinum",   "label": "白金卡会员" },
      { "value": "titanium",   "label": "钛金卡会员" },
      { "value": "ambassador", "label": "大使卡会员" }
    ]
  }'
```

Server-computed parameter (current time, used for future-publishing windows):

```sh
curl -s -X POST "$BASE/api/audience-parameters?locale=zh" \
  -H "Authorization: JWT $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "key": "currentTime",
    "label": "当前时间",
    "type": "dateTime",
    "source": "server",
    "serverProvider": "currentDateTime",
    "activeInd": true
  }'
```

## Safety

- **Confirm the target environment** before any write. Local and `dxp-dev` are usually fine; `stage`/`prod` writes need explicit go-ahead from the user.
- **Dedupe before create** — `GET …?where[<uniqueField>][equals]=…&limit=1` first, especially for collections with a unique key (e.g. `audience-parameters.key`).
- **Don't escalate on 403** — if create/update returns `403`, the logged-in user lacks the relevant RBAC permission. Ask the user to switch roles or have an admin grant access; never try to bypass.
- **Mind RBAC at field level too** — some collections expose fields only to specific roles, so a 200 response doesn't necessarily mean all your data landed. Re-read the document to verify if it matters.
