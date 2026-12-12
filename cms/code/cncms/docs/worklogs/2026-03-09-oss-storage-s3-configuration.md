# Worklog: OSS Storage-S3 Configuration

**Date:** 2026-03-09
**Task:** Configure Alibaba Cloud OSS media storage for Payload CMS and document the working setup

---

## Problem

Needed to use Alibaba Cloud OSS for Payload media uploads and public file access.

Two issues showed up:

1. `@payloadcms/storage-s3` uses one S3 endpoint for upload operations and its default direct file URL generation.
2. Alibaba OSS expects the upload endpoint and the public browser URL shape to be treated differently.

This caused:

- server-side upload redirects when the configured endpoint did not match the real bucket region
- broken browser URLs when Payload generated path-style URLs
- browser `Failed to fetch` errors after enabling `S3_CLIENT_UPLOADS=true`

---

## Solution

Kept the Payload config simple and used the smallest app-level override that Payload already supports:

- `S3_ENDPOINT` remains the upload endpoint used by `@payloadcms/storage-s3`
- `S3_PUBLIC_ENDPOINT` is used only for generated public file URLs
- `generateFileURL` is used on the `media` collection to build browser-facing OSS URLs
- `buildPublicFileURL` was moved into `src/utilities/buildPublicFileURL.ts` to avoid adding too much logic into `src/payload.config.ts`

Also documented the OSS setup in `README.md` under a new `Configuration` > `OSS Configuration` section, including the required environment variables and the client upload CORS note.

---

## Quirks

### 1. Upstream adapter limitation

`@payloadcms/storage-s3` does not natively separate:

- upload SDK endpoint
- public file URL base

The lower-level cloud storage plugin supports `generateFileURL`, so that became the clean workaround without forking the adapter.

### 2. OSS public URLs are not the same as upload endpoints

Alibaba OSS may accept uploads through one endpoint shape while public browser access expects a bucket-hosted public endpoint or custom domain. Treating them as the same value caused broken direct media URLs.

### 3. `S3_CLIENT_UPLOADS=true` changes the failure mode

When `S3_CLIENT_UPLOADS=false`, Payload uploads files server-side and upload failures appear in server logs.

When `S3_CLIENT_UPLOADS=true`, Payload only signs the upload request and the browser uploads directly to OSS. That means:

- `/api/storage-s3-generate-signed-url` can return `200`
- the browser upload can still fail with `TypeError: Failed to fetch`
- the real problem is usually OSS CORS or an unreachable/mismatched endpoint

### 4. OSS CORS must be configured for browser uploads

If `S3_CLIENT_UPLOADS=true`, valid frontend domains must be added in the OSS console at:

`Bucket > 数据安全 > 跨域设置`

The rule needs:

- all required domains
- all methods enabled
- `*` in allowed headers

---

## Final Setup

- Keep `S3_FORCE_PATH_STYLE=false` for OSS
- Use `S3_ENDPOINT` for upload operations
- Use `S3_PUBLIC_ENDPOINT` for direct file URLs
- Enable `S3_CLIENT_UPLOADS` only when OSS CORS is configured correctly
- Keep the custom URL logic in a small utility, not embedded deeply inside `payload.config.ts`
