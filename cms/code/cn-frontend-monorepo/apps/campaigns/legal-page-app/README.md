# Legal Page App

This app serves CMS-backed Legal Pages with Next standalone SSG and ISR.
Known slugs are pre-rendered at build time, then served from the Next cache by
the standalone server. CMS is not called on every normal page visit.

## Rendering Flow

1. Build runs with `LEGAL_PAGE_STATIC_SLUGS`.
2. `generateStaticParams()` pre-renders those known slugs.
3. Legal rich text is converted to HTML on the server during static generation.
4. The standalone Next server serves the cached static HTML.
5. An external webhook calls the revalidate endpoint after CMS content changes.
6. Next marks the path stale; the next page visit regenerates that slug from CMS.
7. Later visits use the refreshed cached HTML.

`LEGAL_PAGE_STATIC_SLUGS` is a pre-render list, not a hard public allowlist.
The public route keeps `dynamicParams` enabled so webhook revalidation can
regenerate an invalidated slug instead of falling back to a cached 404. Slugs
that are not in CMS public data still return not found.

## Required Build-Time Env

```sh
CN_CMS_SUBGRAPH_URL=https://dxp-dev.marriott.com.cn/api/subgraph
LEGAL_PAGE_STATIC_SLUGS=personal-information-collection;product-articles;program-terms-and-conditions;terms;china-mainland-privacy-policy-abstract;china-mainland-privacy-policy
NEXT_PUBLIC_ASSET_PREFIX=/legal-pages
NEXT_PUBLIC_CMS_SERVER_URL=https://dxp-dev.marriott.com.cn
NEXT_PUBLIC_SERVER_URL=https://travelpartner-dev.marriott.com.cn
MEDIA_ASSETS_BASE_URL=https://media.middleware.dev.marriott.com.cn
```

The target public URL shape is mounted under `/legal-pages`:

```text
https://travelpartner-dev.marriott.com.cn/legal-pages/terms
```

Use semicolons between `LEGAL_PAGE_STATIC_SLUGS` values in deployment config to
avoid CI/CD tools splitting comma-separated strings. Commas remain accepted for
backward compatibility with older local env values. Include high-traffic and
contracted slugs here so they are ready at deploy time; newly published slugs
can still be generated at runtime when CMS public data exists.

Do not set a Next `basePath` for this app. The external gateway can route the
browser-visible `/legal-pages` prefix to this container without stripping it.
The app rewrites the mounted paths to root-based internal Next routes:

```text
/legal-pages/<slug> -> /<slug>
/legal-pages/preview/<slug> -> /preview/<slug>
/legal-pages/api/draft/legal-page -> /api/draft/legal-page
/legal-pages/api/revalidate/legal-page -> /api/revalidate/legal-page
/legal-pages/_next/* -> /_next/*
```

The internal SSG route is `/<slug>`, not `/legal-pages/<slug>`. This keeps the
generated Next route independent from the deployment mount and avoids a doubled
browser path such as `/legal-pages/legal-page/<slug>`.

The app disables Next's automatic trailing-slash redirect. This avoids a 308
from `/legal-pages/terms` to `/legal-pages/terms/` on
deployments where the redirected path is not routed to the same container.

For the expected deployment, build with the legal-page mount path as the asset
prefix:

```sh
NEXT_PUBLIC_ASSET_PREFIX=/legal-pages
```

This is the default in `.env.example` and `Dockerfile.legal-page`. Generated
asset URLs resolve to `/legal-pages/_next/static/...`. The app includes rewrites
that map mounted asset requests back to Next's internal `/_next/*` assets.

The deployment should route these paths to the legal-page container:

```text
/legal-pages/<slug>
/legal-pages/_next/static/*
/legal-pages/_next/image/*
/legal-pages/preview/<slug>
/legal-pages/api/draft/legal-page
/legal-pages/api/revalidate/legal-page
```

Preview pages use the same asset prefix, so they also load shared Next assets
from `/legal-pages/_next/*`.

If the ingress can route root `/_next/*` requests to this app, the build-time
asset prefix may be set to an empty value instead:

```sh
NEXT_PUBLIC_ASSET_PREFIX=
```

Avoid `NEXT_PUBLIC_ASSET_PREFIX=.` for the public URL. From
`/legal-pages/terms`, browser-relative `./_next/*` resolves to
`/legal-pages/_next/*`, which is the same path configured by the asset prefix.

## Required Runtime Env

```sh
CN_CMS_SUBGRAPH_URL=https://dxp-dev.marriott.com.cn/api/subgraph
LEGAL_PAGE_PUBLIC_BASE_PATH=/legal-pages
LEGAL_PAGE_REVALIDATE_SECRET=<strong-random-secret>
```

`CN_CMS_SUBGRAPH_URL` is needed at runtime because ISR regeneration calls CMS
after a revalidation event.

`LEGAL_PAGE_PUBLIC_BASE_PATH` is the browser-visible mount path used by the
draft entry route redirect at runtime and by `next.config.js` rewrites at build
time. Leave it empty for a root-mounted local/dev deployment. Set it to
`/legal-pages` when the public app URL is mounted under that path.

## Optional Env

```sh
LEGAL_PAGE_PREVIEW_SECRET=<cncms-preview-secret>
LEGAL_PAGE_DRAFT_MODE_SECRET=<strong-random-secret>
```

Set both values when CMS draft preview is enabled.
`LEGAL_PAGE_DRAFT_MODE_SECRET` is the browser-facing entry secret shared with
CMS preview URL generation. `LEGAL_PAGE_PREVIEW_SECRET` stays server-side and
is only sent from the legal-page app to the cncms subgraph.

Leave `LEGAL_PAGE_DRAFT_MODE_SECRET` empty only when draft preview should be
disabled. The draft entry route rejects requests when either preview secret is
missing, so an empty draft-mode secret does not create an unprotected preview
entry.

## Preview Strategy

Preview uses Next Draft Mode and does not use SSG. CMS should open the
legal-page app draft entry route:

```text
https://your-legal-page-host.example.com/legal-pages/api/draft/legal-page?secret=<draft-mode-secret>&slug=terms
```

The route verifies `LEGAL_PAGE_DRAFT_MODE_SECRET`, verifies the requested slug
through the cncms subgraph using `LEGAL_PAGE_PREVIEW_SECRET`, enables Next Draft
Mode, and redirects to `${LEGAL_PAGE_PUBLIC_BASE_PATH}/preview/<slug>`.

That first request exists to set the Next draft-mode cookie in the browser. CMS
should link to the draft entry URL for the current mount, not directly to the
preview page. After the cookie is set, the browser can request the matching
preview URL and render the draft page. Opening
`/preview/<slug>` directly without the draft-mode cookie returns not found.

When deployed under `/legal-pages`, CMS should open the prefixed draft entry URL
shown above. The gateway should forward it to the legal-page container. The app
rewrites it to the internal `/api/draft/legal-page` route, and the redirect
returns the browser to `/legal-pages/preview/<slug>`.

Internally, `/preview/<slug>` only renders when the draft-mode cookie is
present. It fetches draft content from the existing subgraph API on each request
with `cache: 'no-store'`, then renders the existing rich-text Legal Page HTML.

## External Webhook Revalidation

Recommended webhook request:

```sh
curl -X POST 'https://your-legal-page-host.example.com/api/revalidate/legal-page' \
  -H 'content-type: application/json' \
  -H 'x-legal-page-revalidate-secret: <strong-random-secret>' \
  -d '{"slug":"terms"}'
```

Response example:

```json
{
  "path": "/terms",
  "revalidated": true
}
```

For the `/legal-pages` mounted deployment, call the external prefixed URL:

```sh
curl -X POST 'https://your-legal-page-host.example.com/legal-pages/api/revalidate/legal-page' \
  -H 'content-type: application/json' \
  -H 'x-legal-page-revalidate-secret: <strong-random-secret>' \
  -d '{"slug":"terms"}'
```

The endpoint accepts the secret from `x-legal-page-revalidate-secret`,
`x-revalidate-secret`, or a Bearer token. Prefer the
`x-legal-page-revalidate-secret` header. Avoid putting secrets in query strings.
The response `path` is the internal Next path that was invalidated.

## Docker Build

```sh
docker build -f Dockerfile.legal-page \
  --secret id=ARTIFACTORY_TOKEN,env=ARTIFACTORY_TOKEN \
  --build-arg CN_CMS_SUBGRAPH_URL="$CN_CMS_SUBGRAPH_URL" \
  --build-arg LEGAL_PAGE_STATIC_SLUGS="$LEGAL_PAGE_STATIC_SLUGS" \
  --build-arg LEGAL_PAGE_PUBLIC_BASE_PATH="${LEGAL_PAGE_PUBLIC_BASE_PATH:-/legal-pages}" \
  --build-arg NEXT_PUBLIC_ASSET_PREFIX="${NEXT_PUBLIC_ASSET_PREFIX:-/legal-pages}" \
  --build-arg NEXT_PUBLIC_CMS_SERVER_URL="$NEXT_PUBLIC_CMS_SERVER_URL" \
  --build-arg NEXT_PUBLIC_SERVER_URL="$NEXT_PUBLIC_SERVER_URL" \
  --build-arg MEDIA_ASSETS_BASE_URL="$MEDIA_ASSETS_BASE_URL" \
  -t legal-page-app .
```

## Runtime

```sh
docker run --rm -p 3000:3000 \
  -e CN_CMS_SUBGRAPH_URL="$CN_CMS_SUBGRAPH_URL" \
  -e LEGAL_PAGE_PUBLIC_BASE_PATH="$LEGAL_PAGE_PUBLIC_BASE_PATH" \
  -e LEGAL_PAGE_REVALIDATE_SECRET="$LEGAL_PAGE_REVALIDATE_SECRET" \
  legal-page-app
```

If CMS draft preview is enabled, also pass:

```sh
-e LEGAL_PAGE_PREVIEW_SECRET="$LEGAL_PAGE_PREVIEW_SECRET" \
-e LEGAL_PAGE_DRAFT_MODE_SECRET="$LEGAL_PAGE_DRAFT_MODE_SECRET"
```
