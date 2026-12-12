# HTTP Cache Policy

CDN cache policy for the production cncms deployment. Use this document when
applying for CDN onboarding.

## Production topology

- **CMS CDN** — sits in front of the cncms application (Next.js + Payload).
  This document defines its cache policy.
- **Asset CDN** — sits in front of the OSS (S3) bucket used by the `Media`
  collection. Served from a separate asset domain. **Not in scope here** —
  cache headers for `/media/*` are set by the bucket / OSS configuration, not
  by the CMS.

## Summary

Reviewer-friendly version. The CMS CDN can be onboarded with just two rules:

### Default: no cache

Everything is `Cache-Control: private, no-store` unless explicitly listed in
the long-cache section below. This covers all page renders, all API routes,
the admin panel, GraphQL endpoints, preview routes, etc.

Rationale:
- Pages are personalized/segmented and may carry auth or preview cookies.
- All meaningful read caching already happens server-side: Redis read-through
  for `/api/subgraph`, Next.js Data Cache for page renders.
- An HTTP cache miss on these routes is cheap; an HTTP cache hit on the wrong
  variant leaks personalized or draft content. The asymmetry favors no-cache.

### Long cache: build artifacts and committed static assets

Path-prefix matches, all immutable:

| Path prefix | `Cache-Control` |
|---|---|
| `/_next/static/*` | `public, max-age=31536000, immutable` |
| `/_next/image` | `public, max-age=31536000, immutable` |
| `/static/*` | `public, max-age=31536000, immutable` |

These are produced at build time (`/_next/static/*`, `/_next/image`) or
committed under `public/static/` (logos, block thumbnails, IE fallback page).
All are either content-hashed or change only on deploy, so `immutable` is
safe.

## Details (path-by-path)

For reviewers who want explicit per-path configuration instead of a default
rule. Same policy, expanded.

### Long cache — build artifacts and committed assets

| Path | `Cache-Control` | Notes |
|---|---|---|
| `/_next/static/*` | `public, max-age=31536000, immutable` | Hashed filenames produced by `next build` |
| `/_next/image` | `public, max-age=31536000, immutable` | Image optimizer; URL params (`url`, `w`, `q`) form the cache key |
| `/static/*` | `public, max-age=31536000, immutable` | Committed assets under `public/static/`: logos, block thumbnails, `ie-incompatible.html` |

### No cache — pages

| Path | `Cache-Control` | Notes |
|---|---|---|
| `/` (home) | `private, no-store` | Personalized/segmented; rendered per request |
| `/page-layouts/[slug]` | `private, no-store` | Same |
| `/sandbox-pages/[slug]` | `private, no-store` | Unstable test content |
| `/next/preview` | `private, no-store` | Sets the Next draft-mode cookie; must always run |
| `/next/exit-preview` | `private, no-store` | Clears the draft-mode cookie; must always run |

### No cache — admin and APIs

| Path | `Cache-Control` | Notes |
|---|---|---|
| `/admin/*` | `private, no-store` | Auth-gated, user-specific |
| `/api/graphql` | `private, no-store` | Internal only (admin panel) |
| `/api/graphql-playground` | `private, no-store` | Disable in prod |
| `/api/subgraph` | `private, no-store` | Caching lives in the Redis read-through layer; the HTTP response itself is per-request |
| `/api/subgraph-playground` | `private, no-store` | Disable in prod |
| `/api/sandbox-pages/try` | `private, no-store` | Mutation / test endpoint |
| `/api/[...slug]` (Payload REST) | `private, no-store` | Auth-gated CRUD |

## CDN behavior

- **Default rule:** `private, no-store` (no caching) for all paths.
- **Override rules:** the four long-cache prefixes listed above.
- **Vary:** `Accept-Encoding`. No other headers need to vary because cached
  paths are all static, content-addressed assets.
- **Bypass cookies:** not required — non-cacheable paths are non-cacheable by
  default rule, so cookie-based bypass is unnecessary.

## Out of scope

- **`/media/*` (OSS uploads).** Served from a separate asset domain with its
  own CDN. Cache headers are configured at the OSS bucket / asset CDN, not
  here.
- **Resolver-level caching for `/api/subgraph`.** Implemented inside the
  application via Redis read-through; see
  [`subgraph-caching-strategy.md`](./subgraph-caching-strategy.md).
- **Next.js Data Cache / `revalidateTag`.** A server-side cache internal to
  the application, not visible to the CDN.
