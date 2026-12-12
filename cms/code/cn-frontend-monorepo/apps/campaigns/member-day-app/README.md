# Member Day App

This app serves one CMS-backed Member Day page with Next standalone SSG and
ISR. The configured slug is pre-rendered at build time, then served from the
Next cache by the standalone server. CMS is not called on every normal page
visit.

## Rendering Flow

1. Build runs with `MEMBER_DAY_STATIC_SLUGS`.
2. The root page pre-renders the configured slug.
3. The standalone Next server serves the cached static HTML.
4. An external webhook calls the revalidate endpoint after CMS content changes.
5. Next marks the root path stale; the next page visit regenerates it from CMS.
6. Later visits use the refreshed cached HTML.

`MEMBER_DAY_STATIC_SLUGS` must contain exactly one slug because this deployment
uses the default route instead of a slug path segment.

## Recommended Revalidation Flow

```text
cncms publish/update event
  -> webhook call to /api/revalidate/member-day
  -> Next verifies MEMBER_DAY_REVALIDATE_SECRET
  -> Next marks the member-day root path stale
  -> next request to that path calls CMS and regenerates static HTML
  -> later requests serve the refreshed cached HTML
  -> CDN cache is purged for affected paths if HTML is cached outside Next
```

This is the normal flow for content-only updates. Switching to a different CMS
slug still requires updating `MEMBER_DAY_STATIC_SLUGS` and rebuilding the
deployment.

## Required Build-Time Env

```sh
CN_CMS_SUBGRAPH_URL=https://dxp-dev.marriott.com.cn/api/subgraph
MEMBER_DAY_STATIC_SLUGS=member-day1
NEXT_PUBLIC_ASSET_PREFIX=/member-day
NEXT_PUBLIC_CMS_SERVER_URL=https://dxp-dev.marriott.com.cn
NEXT_PUBLIC_SERVER_URL=https://travelpartner-dev.marriott.com.cn
MEDIA_ASSETS_BASE_URL=https://media.middleware.dev.marriott.com.cn
```

## Asset Routing

The target public URL shape is mounted under `/member-day`:

```text
https://travelpartner-dev.marriott.com.cn/member-day
```

Do not set a Next `basePath` for this app. The external gateway can route the
browser-visible `/member-day` prefix to this container without stripping it.
The app rewrites the mounted paths to the existing root-based Next routes:

```text
/member-day -> /
/member-day/preview -> /preview
/member-day/api/draft/member-day -> /api/draft/member-day
/member-day/api/revalidate/member-day -> /api/revalidate/member-day
/member-day/_next/* -> /_next/*
```

The app disables Next's automatic trailing-slash redirect. This avoids a 308
inside the container on deployments where redirected paths are not routed to the
same container.

For the expected deployment, build with the member-day mount path as the asset
prefix:

```sh
NEXT_PUBLIC_ASSET_PREFIX=/member-day
```

This is the default in `.env.example` and `Dockerfile.member-day`. Generated
asset URLs resolve to `/member-day/_next/static/...`. The app includes rewrites
that map mounted asset requests back to Next's internal `/_next/*` assets.

The deployment should route these paths to the member-day container:

```text
/member-day
/member-day/_next/static/*
/member-day/_next/image/*
/member-day/api/draft/member-day
/member-day/preview
/member-day/api/revalidate/member-day
```

Preview pages use the same asset prefix, so they also load shared Next assets
from `/member-day/_next/*`.

If the ingress can route root `/_next/*` requests to this app, the build-time
asset prefix may be set to an empty value instead:

```sh
NEXT_PUBLIC_ASSET_PREFIX=
```

Avoid `NEXT_PUBLIC_ASSET_PREFIX=.` for the public URL. From
`/member-day`, browser-relative `./_next/*` resolves under the mount path only
when the deployment also routes that asset prefix to this container.

## Required Runtime Env

```sh
CN_CMS_SUBGRAPH_URL=https://dxp-dev.marriott.com.cn/api/subgraph
MEMBER_DAY_STATIC_SLUGS=member-day1
MEMBER_DAY_PUBLIC_BASE_PATH=/member-day
MEMBER_DAY_REVALIDATE_SECRET=<strong-random-secret>
```

`CN_CMS_SUBGRAPH_URL` and `MEMBER_DAY_STATIC_SLUGS` are needed at runtime
because ISR regeneration, draft preview, and revalidation use the configured
CMS slug.

`MEMBER_DAY_PUBLIC_BASE_PATH` is the browser-visible mount path used by the
draft entry route redirect at runtime and by `next.config.js` rewrites at build
time. Leave it empty for a root-mounted local/dev deployment. Set it to
`/member-day` when the public app URL is mounted under that path.

## Optional Env

```sh
MEMBER_DAY_PREVIEW_SECRET=<cncms-preview-secret>
MEMBER_DAY_DRAFT_MODE_SECRET=<strong-random-secret>
```

Set both values when CMS draft preview is enabled. `MEMBER_DAY_DRAFT_MODE_SECRET`
is the browser-facing entry secret shared with CMS preview URL generation.
`MEMBER_DAY_PREVIEW_SECRET` stays server-side and is only sent from the
member-day app to the cncms subgraph.

Leave `MEMBER_DAY_DRAFT_MODE_SECRET` empty only when draft preview should be
disabled. The draft entry route rejects requests when either preview secret is
missing, so an empty draft-mode secret does not create an unprotected preview
entry.

## Preview Strategy

Preview uses Next Draft Mode and does not use SSG. CMS should open the
member-day app draft entry route:

```text
https://your-member-day-host.example.com/member-day/api/draft/member-day?secret=<draft-mode-secret>
```

The route verifies `MEMBER_DAY_DRAFT_MODE_SECRET`, verifies the configured slug
through the cncms subgraph using `MEMBER_DAY_PREVIEW_SECRET`, enables Next Draft
Mode, and redirects to `${MEMBER_DAY_PUBLIC_BASE_PATH}/preview`.

That first request exists to set the Next draft-mode cookie in the browser. CMS
should link to the draft entry URL for the current mount, not directly to the
preview page. After the cookie is set, the browser can request the matching
preview URL and render the draft page. Opening `/preview` directly
without the draft-mode cookie returns not found.

When deployed under `/member-day`, CMS should open the prefixed draft entry URL
shown above. The gateway should forward it to the member-day container. The app
rewrites it to the internal `/api/draft/member-day` route, and the redirect
returns the browser to `/member-day/preview`.

`/preview` only renders when the draft-mode cookie is present. It fetches
draft content from the existing subgraph API on each request with `cache:
'no-store'`, then renders the existing `MemberDayPage` component. Mapping
diagnostics are hidden by default; pass `showDiagnostics` to `MemberDayPage`
when troubleshooting CMS content issues.

## External Webhook Revalidation

Recommended webhook request:

```sh
curl -X POST 'https://your-member-day-host.example.com/api/revalidate/member-day' \
  -H 'x-member-day-revalidate-secret: <strong-random-secret>'
```

Response example:

```json
{
  "path": "/",
  "revalidated": true
}
```

For the `/member-day` mounted deployment, call the external prefixed URL:

```sh
curl -X POST 'https://your-member-day-host.example.com/member-day/api/revalidate/member-day' \
  -H 'x-member-day-revalidate-secret: <strong-random-secret>'
```

The endpoint accepts the secret from `x-member-day-revalidate-secret`,
`x-revalidate-secret`, or a Bearer token. Prefer the
`x-member-day-revalidate-secret` header. Avoid putting secrets in query strings.
The response `path` is the internal Next path that was invalidated.

## Docker Build

```sh
docker build -f Dockerfile.member-day \
  --secret id=ARTIFACTORY_TOKEN,env=ARTIFACTORY_TOKEN \
  --build-arg CN_CMS_SUBGRAPH_URL="$CN_CMS_SUBGRAPH_URL" \
  --build-arg MEMBER_DAY_STATIC_SLUGS="$MEMBER_DAY_STATIC_SLUGS" \
  --build-arg MEMBER_DAY_PUBLIC_BASE_PATH="${MEMBER_DAY_PUBLIC_BASE_PATH:-/member-day}" \
  --build-arg NEXT_PUBLIC_ASSET_PREFIX="${NEXT_PUBLIC_ASSET_PREFIX:-/member-day}" \
  --build-arg NEXT_PUBLIC_CMS_SERVER_URL="$NEXT_PUBLIC_CMS_SERVER_URL" \
  --build-arg NEXT_PUBLIC_SERVER_URL="$NEXT_PUBLIC_SERVER_URL" \
  --build-arg MEDIA_ASSETS_BASE_URL="$MEDIA_ASSETS_BASE_URL" \
  -t member-day-app .
```

## Runtime

```sh
docker run --rm -p 3000:3000 \
  -e CN_CMS_SUBGRAPH_URL="$CN_CMS_SUBGRAPH_URL" \
  -e MEMBER_DAY_STATIC_SLUGS="$MEMBER_DAY_STATIC_SLUGS" \
  -e MEMBER_DAY_PUBLIC_BASE_PATH="$MEMBER_DAY_PUBLIC_BASE_PATH" \
  -e MEMBER_DAY_REVALIDATE_SECRET="$MEMBER_DAY_REVALIDATE_SECRET" \
  member-day-app
```

If CMS draft preview is enabled, also pass:

```sh
-e MEMBER_DAY_PREVIEW_SECRET="$MEMBER_DAY_PREVIEW_SECRET" \
-e MEMBER_DAY_DRAFT_MODE_SECRET="$MEMBER_DAY_DRAFT_MODE_SECRET"
```
