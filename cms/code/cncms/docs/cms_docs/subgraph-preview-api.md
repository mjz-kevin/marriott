# Subgraph Preview API

Date: 2026-05-19
Updated: 2026-05-20
Status: Active
Scope: `src/federation/queries/`, `src/app/(payload)/api/subgraph/route.ts`,
`src/collections/ApiKeys/`

## Problem

The federation subgraph (`/api/subgraph`) currently serves only published
content. App-side consumers (e.g., Bonvoy mobile app) need the ability to query
the latest draft of a document for preview purposes — for example, viewing
in-progress loyalty page edits before they are published.

Drafts must not be exposed without authorization because:

1. Draft content is not ready for end users and may be incomplete or incorrect.
2. Aggressive Redis caching on the public path conflicts with high-frequency
   autosave writes (every 1 second).
3. There is no authentication gate on public queries today.

## Design: API Key–Based Draft Access

Each query accepts an optional `previewSecret` argument. When a valid API key is
provided, the resolver fetches the latest draft and skips cache. When
`previewSecret` is absent or omitted, the query returns published content as
usual.

This replaces the previous Authorization header + user whitelist approach with a
simpler, self-contained mechanism:

- **No HTTP header parsing** — the secret travels inside the GraphQL operation.
- **No JWT/Basic decoding** — the key is validated by direct lookup in the
  `api-keys` collection.
- **Per-key revocability** — deactivate or delete a key without affecting others.
- **Built-in audit trail** — every key usage is logged with collection, slug,
  and timestamp.

### Schema Shape

Existing queries gain an optional `previewSecret` argument:

```graphql
extend type CNCmsQuery {
  loyaltyPage(slug: String!, audience: JSON, previewSecret: String): CNCmsLoyaltyPage
  marketingPage(slug: String!, audience: JSON, previewSecret: String): CNCmsMarketingPage
  # ... same pattern for all draft-enabled collections
}
```

Consumers query **published content** (default — no key):

```graphql
query {
  cncms {
    loyaltyPage(slug: "member-benefits") {
      title
      sections { ... }
    }
  }
}
```

Consumers query **draft content** (with key):

```graphql
query {
  cncms {
    loyaltyPage(slug: "member-benefits", previewSecret: "cncms_pk_abc123...") {
      title
      sections { ... }
    }
  }
}
```

No additional HTTP headers are required.

### Authentication via API Key

#### Flow

```
Request → GraphQL operation contains previewSecret arg
       → Resolver validates key against `api-keys` collection
       → Valid & active → fetch draft, skip cache, log usage
       → Invalid / inactive / expired → throw UNAUTHORIZED error
       → Absent → normal published query path
```

#### Key validation logic

When `previewSecret` is present in a query:

1. Look up the key value in the `api-keys` collection (`key` field, exact
   match, `active: true`).
2. If no match → throw `UNAUTHORIZED` GraphQL error.
3. If the key has an `expiresAt` date in the past → throw `UNAUTHORIZED`.
4. If valid → proceed with draft fetch.
5. After fetching, asynchronously update `lastUsedAt` and `lastUsedInfo` on
   the key record, and create an audit log entry.

When `previewSecret` is absent or `null`, the query returns published content
exactly as before — no validation occurs.

### API Keys Collection

A new Payload collection `api-keys` (slug: `api-keys`) manages preview access
keys. This replaces the previous `preview-access-whitelist` collection.

#### Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `name` | text | ✅ | Human-readable label (e.g., "Bonvoy App - Staging") |
| `key` | text | ✅ | The API key value. Auto-generated on create (crypto-random, prefixed `cncms_pk_`). Unique, indexed. |
| `active` | checkbox | ✅ | Toggle to revoke access without deleting the record. Default: `true`. |
| `expiresAt` | date | ❌ | Optional expiration. Null = never expires. |
| `lastUsedAt` | date | ❌ | Timestamp of the last successful draft access using this key. Updated automatically. |
| `lastUsedInfo` | json | ❌ | Context of last usage: `{ collection, slug, timestamp }`. Updated automatically. |

#### Key generation

Keys are generated server-side on document creation using `crypto.randomBytes`:

```
cncms_pk_ + 32 bytes hex = 72 characters total
```

The prefix `cncms_pk_` makes keys identifiable in logs and configuration. The
key is displayed to the user once on creation (via admin UI). After creation,
the full key is visible in the admin panel to authorized users (Reviewer/Admin).

#### Admin UI

- `useAsTitle: 'name'`
- Default columns: `name`, `active`, `expiresAt`, `lastUsedAt`, `updatedAt`
- Group: `系统管理` (System Management)
- The `key` field is read-only after creation (set via `beforeChange` hook on
  create, not editable afterward).

### RBAC: Permission Keys

Following the pattern established by `audiences` and `audience-parameters`, the
`api-keys` collection gets its own permission keys:

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `api-keys:create` | Create new API keys | — |
| `api-keys:read` | Read API key records (including the key value) | — |
| `api-keys:update` | Update API key metadata (name, active, expiresAt) | — |
| `api-keys:delete` | Delete API keys | — |

#### Default Role Assignments

| Role | Permissions |
|------|-------------|
| **Admin** | Full access (via `isAdmin` bypass) |
| **Reviewer** | `api-keys:create`, `api-keys:read`, `api-keys:update`, `api-keys:delete` |
| **Editor** | (none) |
| **Publisher** | (none) |
| **Viewer** | (none) |

**Rationale for Reviewer access:** Reviewers are responsible for validating
content before publication. They need to manage preview keys to grant/revoke
preview access for app teams who are verifying draft content. This aligns with
the Reviewer role's responsibility of overseeing content quality before it
reaches Publisher.

### Audit Logging

Every successful draft access via API key is logged using the existing auditor
plugin infrastructure.

#### Audit log entry structure

| Field | Value |
|-------|-------|
| `action` | `preview-access` |
| `collection` | The queried collection (e.g., `loyalty-pages`) |
| `documentId` | The document slug or ID accessed |
| `apiKeyId` | ID of the API key used |
| `apiKeyName` | Name/label of the API key (for readability) |
| `timestamp` | ISO 8601 timestamp |

#### Last-used tracking

In addition to the audit log, the `api-keys` record itself is updated with
`lastUsedAt` and `lastUsedInfo` to provide at-a-glance visibility in the admin
panel without querying audit logs.

The update is performed asynchronously (fire-and-forget after the draft response
is returned) to avoid adding latency to the preview query.

### Caching

When a valid `previewSecret` is provided, resolvers **skip the Redis cache
entirely**. Rationale:

1. Drafts change on every autosave (sub-second intervals during active editing).
2. Stale draft content defeats the purpose of preview.
3. Cache invalidation hooks intentionally skip draft-only transitions for the
   public cache scope.

When `previewSecret` is absent, caching behavior is unchanged — existing
`readThrough(...)` logic applies as before.

### Payload Query Behavior

When a valid `previewSecret` is provided, resolvers pass `draft: true` to
Payload's Local API:

```
payload.find({ collection, where, draft: true, ... })
```

This instructs Payload to return the latest version of the document regardless
of publication status. If the document has never been published, it returns the
draft. If it has been published and then edited, it returns the unpublished
edits.

`overrideAccess: true` is retained because access control is handled at the
resolver layer (API key validation), not at the Payload query layer.

### Audience Resolution

Draft queries support the same `audience: JSON` argument as their public
counterparts. The audience resolution pipeline (`matchAudiencesForContext` →
`resolveDocAudiences`) runs identically on the draft document. This allows
content authors to preview audience-targeted variants before publishing.

## Scope and Extensibility

Any collection with `versions.drafts` enabled can add `previewSecret: String`
to its query. The pattern is:

1. Add `previewSecret: String` argument to the existing query field.
2. In the resolver, if `previewSecret` is present, validate the key and fetch
   with `draft: true` + cache bypass + audit log. Otherwise, fetch published.
3. No schema or infra changes needed — key validation is a shared utility.

Initial collections to support:

- `loyalty-pages`
- `marketing-pages`
- `page-layouts`
- `campaign-pages`
- `more-choices-pages`
- `legal-pages`

## Architecture: Current and Future

```
Current:  App → CMS subgraph (/api/subgraph)
                └─ App passes previewSecret in query args
                └─ CMS validates key against api-keys collection

Future:   App → Akana (API gateway) → UXL (GraphQL router) → CMS subgraph
                                        └─ previewSecret passes through as a query argument
                                        └─ CMS validates key against api-keys collection
```

The design is forward-compatible: the `previewSecret` argument travels inside
the GraphQL operation body and passes through any gateway/router transparently.
No header forwarding configuration needed at the gateway layer.

## Migration from Previous Design

The previous design used:
- `Authorization` header (Bearer JWT / Basic) → decode user ID
- `preview-access-whitelist` collection → user ID lookup
- `requestDraft: Boolean` flag

The new design replaces all of these with:
- `previewSecret: String` query argument → direct key lookup in `api-keys`
- No HTTP headers needed
- No token decoding logic

**Breaking changes:**
- `requestDraft: Boolean` argument removed from all queries.
- `Authorization` header is no longer processed for preview purposes.
- `preview-access-whitelist` collection is deprecated and replaced by `api-keys`.

**Migration steps:**
1. Create `api-keys` collection with RBAC permissions.
2. Generate API keys for each app that previously used the whitelist.
3. Update resolvers to use `previewSecret` argument instead of context-based
   `previewUser`.
4. Remove `decodePreviewToken` and `preview-access-whitelist` collection.
5. Update app-side clients to pass `previewSecret` instead of Authorization
   header.

## Considerations

### Security

- **Key exposure in logs**: API keys in query arguments may appear in server
  access logs or GraphQL introspection tooling. Mitigations:
  - Ensure production logging does not capture full GraphQL operation bodies.
  - The `cncms_pk_` prefix makes keys easy to identify and redact in log
    pipelines.
  - Keys can be rotated at any time without downtime (create new → distribute →
    deactivate old).
- **Key storage**: Keys are stored in plaintext in the database (needed for
  exact-match lookup). Access to the collection is restricted to Reviewer and
  Admin roles via RBAC.
- **Expiration**: Optional `expiresAt` allows time-limited keys for contractors
  or temporary integrations.
- Rate limiting on requests with `previewSecret` is recommended.

### Error Handling

- `previewSecret` provided but invalid → `UNAUTHORIZED` GraphQL error.
- `previewSecret` provided but key is inactive → `UNAUTHORIZED` GraphQL error.
- `previewSecret` provided but key is expired → `UNAUTHORIZED` GraphQL error.
- Document not found → return `null` (consistent with public query behavior).
- `previewSecret` on a collection without drafts → ignore, return published
  version.
- `previewSecret` absent → normal published path (no error).

### Monitoring

- Log every draft request with API key ID/name and queried collection/slug.
- Alert on requests with invalid or expired keys (potential leak/attack).
- Dashboard showing key usage frequency (via `lastUsedAt` and audit logs).
- Alert on keys that haven't been used in > 90 days (candidates for cleanup).

## Out of Scope

- Real-time subscriptions for draft changes (WebSocket/SSE).
- Per-document access control (e.g., "this key can only access loyalty-pages")
  — all keys grant access to all draft-enabled collections.
- Key hashing/encryption at rest — plaintext storage is acceptable given RBAC
  restrictions.
- Cache invalidation for draft queries (intentionally uncached).
- Automatic key rotation schedules.
