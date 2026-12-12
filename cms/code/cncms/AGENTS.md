# Payload CMS Development Rules

README for developers, including both humans and AI agents.

- **Keep AGENTS.md up to date** with latest best practices as the project evolves.
- **CLAUDE.md is a symlink of AGENTS.md** — always edit AGENTS.md only.

The file is organized into four parts:

1. **Core info** — principles + critical rules. Read every conversation.
2. **Workflows** — end-to-end recipes (feature dev, federation dev).
3. **Topics** — by subject (collections, tests, database, components, etc.).
4. **Additional notes** — gotchas, research/debug, references.

## Core Principles

1. **TypeScript-First**: Always use TypeScript with proper types from Payload or Federation codegen
2. **Security-Critical**: Follow all Critical Rules below
3. **Version Lockstep**: Keep `payload` and all direct `@payloadcms/*` packages on the same exact version (see Package Management)
4. **American English**: Use American English spelling and grammar in all code, comments, docs, and UI strings (e.g., "color" not "colour", "organize" not "organise")

### Planning and Communication

- The `./docs` folder is where all the docs are stored.
- Actively review and reflect on official Payload CMS docs (`docs/payload_docs/`),
  Marriott guideline docs (`docs/marriott_docs/`), CMS project docs
  (`docs/cms_docs/`), and AGENTS.md when planning or implementing features.
- Always quote original words when using documentations or online sources, cite
  the source URL or file name if applicable.

### Running Long Commands

When launching a program or script that may run longer than a few seconds
(uploads, builds, migrations, dev/test servers, batch jobs), run it as a tracked
background task (`run_in_background`, **not** a detached `&`) and use `tee` to
pipe output to a log file so it's available in both places. Do **not** pipe
in-flight commands through `tail`/`head` — piped output is buffered until the
producer exits, so the user sees nothing while the command is making progress.

```bash
pnpm <task> 2>&1 | tee /tmp/<task>.log   # run as a tracked background task
# tell the user: tail -f /tmp/<task>.log
```

Proactively clean up processes — never leave a stray. Kill background tasks and
throwaway resources you started once they're no longer needed; the exception is
something handed to the user for testing (e.g. a dev server), which stays until
they say they're done.

## Critical Rules

These rules prevent security bugs, data corruption, and infinite loops.

### 1. Local API Access Control

Local API sets `overrideAccess: true` by default — access control is **always bypassed** unless you explicitly opt in. This applies whether you pass `user` directly or `req` (which carries `req.user`).

```typescript
// WRONG: access control bypassed despite passing user/req
await payload.find({ collection: 'posts', user: someUser })
await payload.find({ collection: 'posts', req })

// CORRECT: enforces user permissions
await payload.find({ collection: 'posts', user: someUser, overrideAccess: false })
await payload.find({ collection: 'posts', req, overrideAccess: false })

// CORRECT: intentional admin bypass (no user, overrideAccess defaults to true)
await payload.find({ collection: 'posts' })
```

### 2. Transaction Safety in Hooks

ALWAYS pass `req` to nested operations in hooks. Missing `req` runs in a separate transaction, risking data corruption on rollback.

```typescript
// WRONG: separate transaction
await req.payload.create({ collection: 'audit-log', data: { docId: doc.id } })

// CORRECT: same transaction
await req.payload.create({ collection: 'audit-log', data: { docId: doc.id }, req })
```

### 3. Prevent Infinite Hook Loops

Operations in hooks can re-trigger the same hooks. Use context flags:

```typescript
hooks: {
  afterChange: [
    async ({ doc, req, context }) => {
      if (context.skipHooks) return
      await req.payload.update({
        collection: 'posts', id: doc.id,
        data: { views: doc.views + 1 },
        context: { skipHooks: true }, req,
      })
    },
  ],
}
```

### 4. Field-Level Access

Field-level access functions return **boolean only** — no query constraints allowed (unlike collection-level access).

### 5. Type Generation

Run `pnpm generate:all` after any schema changes (collections, globals, federation). This regenerates Payload types, DB schema, federation artifacts, and subgraph typings.

## Workflows

### Feature Development Workflow

For any non-trivial change (new feature, refactor, bug fix), follow this
end-to-end flow:

1. **Create a worktree.** Spin up an isolated git worktree so the change
   doesn't disturb other in-flight branches. Always create it under
   `<project_root>/worktrees/<worktree-name>` so all worktrees live in one
   predictable place.

2. **Set up the worktree env.** Worktrees share the repo but not env files.
   Copy `.env` from the project root into the worktree, then override what
   would collide with the main instance's shared infrastructure:
   - **`DATABASE_URL`** (required) — a separate database (e.g. `cncms_db` →
     `cncms_db_<worktree_name>`), or branch migrations corrupt primary dev
     data. Payload creates it on boot and migrates there.
   - **`REDIS_KEY_PREFIX`** (required if running dev/tests) — the worktree
     shares the one Redis container, so append `_<worktree_name>` to keep its
     cache/subgraph entries from colliding with main's, which are keyed
     against a different database. Otherwise `FLUSHALL` on every switch.
   - **`NEXT_PUBLIC_SERVER_URL`** (when previewing) — must match the dev
     port. Payload builds each media `url` from it, so if it stays at the
     default `:3000` while the worktree runs on another port, images load
     from `:3000` (nothing there) and break. The launch command sets it
     inline (see Previewing Locally).

   Everything else (`PAYLOAD_SECRET`, OSS/SSO) stays shared.

3. **Install dependencies.** Run `pnpm install` inside the worktree if
   `node_modules` is missing.

4. **Make changes.** Edit code and regenerate types/schemas as needed — see
   the Generated Files list under Configuration for the per-artifact regen
   commands; `pnpm generate:all` covers everything. For component-specific
   regen (e.g. importmap after admin component changes), see the relevant
   Components subsection.

5. **Validate.** Run `pnpm lint` and `pnpm lint:tsc`. Fix everything before
   moving on.

6. **Test.** Run `pnpm payload migrate` against the worktree DB first if it's
   fresh, then `pnpm test` (integration). Acknowledge any pre-existing failures
   on `main` so they aren't mistaken for regressions introduced by this branch.

7. **Preview.** Launch the app and exercise the change in a browser before
   committing — automated tests check correctness, this covers UX. See
   Previewing Locally for port selection (SSO flows need `3000`) and the
   test user setup.

8. **Commit.** First confirm `pnpm lint`, `pnpm lint:tsc`, and `pnpm test`
   (steps 5–6) all pass on the current tree — never commit or push with
   failing or unrun tests. Then generate a short Conventional Commits-style
   message and display it. Do NOT automatically commit — wait for an explicit
   "commit" from the user for this batch of changes (earlier "commit
   and push" does not carry forward). Don't add `Co-Authored-By`
   trailers for models or tools — whoever runs the commit owns it.

9. **Push.** Do NOT push automatically — wait for the user to ask, and push
   to the remote they specify.

10. **Worklog.** When the task is finished, ask the user if they want a work
    log entry in `./docs/worklogs/`. Follow existing file naming; keep it
    simple and straight to point — problems, solutions, notes.

### Branch Sync & Migration Rebase Workflow

**Two chains must stay linear: git commits AND migrations.** Each commit stacks on the previous; each migration's `.json` snapshot stacks on the previous. Forking either one breaks the other.

Migrations are what actually matter. Drizzle uses the newest `.json` snapshot as the base for the next migration's diff — if that snapshot isn't a clean superset of everything before it, the diff is wrong and the next migration corrupts production. Git linearity is the mechanism that keeps the migration chain linear: rebasing forces you to confront incoming migrations and regenerate, where merging silently absorbs them and breaks the chain.

**Rule: rebase only.** No merge commits ON your branch; they make regen impossible (git stops applying your commits as new patches and treats the merge as a single "both happened" node, leaving two snapshot lineages that the next migration can't pick between).

For a frozen production release candidate, follow
[release.md](docs/cms_docs/release.md) before syncing: a rebase changes the
candidate and requires a new build tag and verification. Do not automatically
rebase a frozen release branch merely to inspect or deploy its tested commit.

Every time you start or resume development on a branch with migrations:

1. `git fetch origin main && git rebase origin/main` (NOT `git pull`, NOT `git merge`).
2. If the rebase pulled in any new migration files from main, continue. If not, done.
3. `pnpm generate:all` to refresh the drizzle schema artifact our migration tool reads.
4. Your migration scripts must be based on the latest `.json` snapshot. If the incoming commits include any migrations, delete every migration script you added in your branch (`.ts`, `.json`, and `plans/*.plan.json`) and re-create them with `pnpm migration:create` — the new timestamps will naturally sort after the incoming ones.
5. Verify the newest snapshot in `src/migrations/*.json` is a superset of the previous one (entities + columns).
6. Run `pnpm migration:drift` (see [Detecting Migration Drift](#detecting-migration-drift)) — it must exit clean. If it prints a migration, the snapshot still disagrees with the source.
7. Run `pnpm lint`, `pnpm lint:tsc`, and `pnpm test` — all must pass before you commit or push. A clean rebase can still break the build (a deleted export, a renamed type), so never force-push an untested rebase.
8. Commit the regenerated artifacts; force-with-lease push.

At merge time: merge commit on `origin/main` or squash-merge are both fine. Merge commit ON your branch is not.

Step 4 details:

- Renames or drops (collection slug, field, block path): keep the original plan JSON from `src/migrations/plans/`, pass it back with `--plan=` when re-running `pnpm migration:create`. The intent is captured there, not in the .ts/.json — regenerating without it would refuse on the same pending diff that originally needed declaring.
- Pure data migrations (no schema change, no `.json` sibling): exempt from regen, NOT exempt from re-timestamping if they reference shapes a newly-arrived migration introduces.
- Multi-migration PRs: regenerate every migration, not just the last. Chain is `main_after_incoming → yours_1 → yours_2 → …`; each link's snapshot must reflect the previous state.

See [Writing Migration Scripts](#writing-migration-scripts) for the per-migration rules (idempotency, raw SQL only, filename-as-order, never edit committed scripts, etc.).

### Federation Development Workflow

Use this order when implementing or changing federation queries:

1. Update Payload collections/globals first (source of truth).
2. Run `pnpm generate:all` to refresh all generated artifacts.
3. Write `defineFedQuery` modules, start with `typeDefs` first.
   - Prefer `imports: [PayloadNativeTypes.<Type>]` for native Payload entity types.
4. Run `pnpm generate:subgraph-types` to refresh resolver typings.
5. Implement resolvers using generated resolver types.
6. Run `pnpm lint:tsc` to validate TypeScript correctness.

## Project Structure

```
src/
├── app/
│   ├── (frontend)/              # Frontend routes (TBD - shadcn + Marriott-style)
│   └── (payload)/               # Payload admin routes & API endpoints
├── collections/                 # Collection configs
│   └── <CollectionName>/        # Each collection gets its own folder
│       ├── index.ts             # Collection config
│       ├── blocks/              # Block definitions
│       ├── hooks/               # Collection-scoped hooks
│       └── access/              # Collection-scoped access control
├── hooks/                       # Shared hooks (used by multiple collections)
├── access/                      # Shared access control functions
├── globals/                     # Global configs
├── components/
│   ├── admin/                   # Payload admin panel components (widgets, nav, edit views)
│   ├── frontend/                # Frontend page components (Marriott-style, TBD)
│   └── preview/                 # Preview rendering components
│       └── PageLayouts/         # Preview components for page-layout collection
├── federation/                  # Subgraph schema, queries, generated types
│   ├── base-schema.ts           # Base federation SDL and resolvers
│   ├── subgraph.ts              # Subgraph config entrypoint
│   ├── codegen.ts               # GraphQL Codegen config
│   ├── queries/                 # Modular federation SDL/resolvers by domain
│   └── generated/               # Auto-generated federation artifacts
├── plugins/                     # Custom Payload plugins (auditor, cache-manager, sso)
├── queries/                     # Custom Payload GraphQL queries (admin panel only)
├── utilities/                   # Shared runtime helpers (getCMS, getURL, etc.)
├── migrations/                  # Migration artifacts
├── generated/                   # Auto-generated Payload types and schemas
└── payload.config.ts            # Main config
```

Extended paths:

- `docs/` — Payload docs, CMS project docs, Marriott corporate docs, worklogs.
- `src/app/(frontend)/` — public frontend pages/layout.
- `src/app/(payload)/api/graphql/` — Payload GraphQL endpoint handler.
- `src/app/(payload)/api/subgraph/` — Apollo Federation subgraph endpoint.
- `src/app/(payload)/admin/` — Payload admin mount points.
- `src/plugins/` — CMS-independent modules (auditor, sso, cache-manager).
- `src/generated/payload-types.ts` — generated Payload types for collections.
- `src/generated/payload-generated-schema.ts` — generated Drizzle DB schema.
- `src/federation/generated/resolvers-types.ts` — generated federation resolver types.

## Configuration

Configuration files (source of truth):

- `./src/payload.config.ts`: Main Payload CMS config — collections, globals, plugins, admin panel.
- `./src/federation/subgraph.ts`: Apollo Federation subgraph entrypoint.
- `./src/federation/codegen.ts`: Codegen config for subgraph resolver types.
- `./next.config.mjs`: Next.js config, includes redirects.
- `./src/plugins/auditor/index.ts`: Auditor plugin config for audit log logic.

Generated files (auto-generated, do not edit directly). **When these files have merge conflicts (e.g. during rebase), do not resolve manually — re-run the corresponding generation command (or `pnpm generate:all`) to regenerate them, then `git add` the result.**

- `./src/generated/payload-types.ts` — `pnpm generate:payload-types`
- `./src/generated/payload-generated-schema.ts` — `pnpm generate:payload-db-schema`
- `./src/generated/payload-generated-schema.graphql` — `pnpm generate:payload-graphql-schema`
- `./src/federation/generated/payload-reference-resolvers.ts` — `pnpm generate:subgraph-payload-resolvers`
- `./src/federation/generated/payload-entity-typedefs.ts` — `pnpm generate:subgraph-payload-resolvers`
- `./src/federation/generated/payload-native-types.ts` — `pnpm generate:subgraph-payload-resolvers`
- `./src/federation/generated/payload-codegen-mappers.ts` — `pnpm generate:subgraph-payload-resolvers`
- `./src/federation/generated/subgraph.graphql` — `pnpm generate:subgraph-schema`
- `./src/federation/generated/resolvers-types.ts` — `pnpm generate:subgraph-types`

### Current Configuration Overview

Read `./src/payload.config.ts` for the full picture. Key points:

1. PostgreSQL database via Drizzle ORM and `node-postgres`. See `docs/payload_docs/10.database.md` and `docs/payload_docs/11.migrations.md`.
2. Public GraphQL (/api/subgraph) is exposed through Apollo Router (Marriott UXL), not Payload's built-in GraphQL.
3. Payload's built-in GraphQL(/api/graphql) is internal only (admin panel). Custom admin queries in `./src/queries`.

## Collections

Collections follow Marriott's naming conventions for slugs, queries, mutations, and fields:

- `./docs/marriott_docs/marriott-naming-conventions.md`
- `./docs/marriott_docs/uxl-schema-design-standards.md`

See `docs/payload_docs/` for collection config options. See existing collections in `src/collections/` for project patterns.

For the slug field defined inside a collection's field definitions, it is suggested to use the definitions in `src/fields/slug`, see `src/collections/MarketingPages/index.ts` as an example.

After defining a new collection:

1. Create a folder `src/collections/<Name>/` with `index.ts`.
2. Register in `src/payload.config.ts`:
   - Import and add to `collections` array.
   - If it uses the publication workflow, add to `publicationWorkflowsPlugin.collections`.
   - Add to `auditor({ logResourceCollections })`. For nested collections, adding the parent is enough.
3. If the collection participates in RBAC (most content collections do):
   - **Content page collection** — add the slug to `CONTENT_PAGE_COLLECTIONS` in
     `src/access/rbac/permission-keys.ts` and add a `buildContentPageKeys()` entry
     in `PERMISSION_KEYS`. Default roles (Editor/Reviewer/Publisher) auto-include
     it because they iterate `CONTENT_PAGE_COLLECTIONS`.
   - **Non-content collection** — add a custom key object in `PERMISSION_KEYS` and
     wire up a `createCollectionAccess()` call in `collection-access.ts`.
   - Apply the access config in the collection definition (e.g.,
     `access: contentPageAccess('slug')`).
4. Create a database migration for the new tables:
   - `pnpm migration:create add_<name>` — auto-generates DDL.
5. If new RBAC permission keys were added, create a **separate** seed migration:
   - Create a new migration file (manually or via `pnpm migration:create`).
   - Use the shared helpers from `src/migrations/helpers/rbac-seed.ts`:
     `seedPermissionKeys()`, `buildKeyToIdMap()`, `ensureDefaultRolePermissions()`.
   - For `down()`, use `removePermissionKeysByPrefix()` with the collection slug.
   - Register in `src/migrations/index.ts`.
   - See `src/migrations/20260518_054511_seed_legal_pages_rbac.ts` for a concise example.
6. Update docs:
   - `docs/cms_docs/data-model-design.md` — add the collection's field definitions.
   - `docs/cms_docs/rbac-design.md` — add to Collection Categories table, Content
     Page Collections list (if applicable), and mention in Default Role Assignments.
7. Run `pnpm generate:all` to regenerate types, DB schema, and federation artifacts.
8. Run `pnpm lint:tsc` and `pnpm lint` to validate.

Auth collection RBAC: WIP — pending SSO response and configuration design.

## Fields

See `docs/payload_docs/17.fields-overview.md` for field types and patterns.

### Field Name

Use lowerCamelCase (Payload requires alphanumeric — see Field.name
TSDoc). Avoid: `status`, `locale`, `parent`, `version`, `snapshot`,
`globalType`, `id`, `createdAt`, `updatedAt`, and anything that would collapse
to `_status`, `_locale`, `_locales`, `_published_locale`, `_order`, `_path`,
`_uuid`, `_rels`, `_parent_id`. Prefer specific names (`lifecycleStatus`,
`audienceLocale`).

If a field name isn't lowerCamelCase:

- Column-backed fields (text/number/group/array/…): becomes a DB identifier;
  non-identifier chars or reserved-name collisions break the schema;
  migration:drift catches it.
- blocks-type fields: stored only as a \_path value and a JSON key; formatName()
  rewrites it for the GraphQL SDL while REST/DB keep the raw string, so the
  subgraph silently returns null and migration:drift does not catch it — only a
  runtime query does. Fix requires a data migration to rewrite \_path.

## Access Control

See `docs/payload_docs/` for access control patterns (search for "access control").

- Collection-scoped access functions → `src/collections/<Name>/access/`
- Shared access functions (multi-collection) → `src/access/`

## Hooks

See `docs/payload_docs/44.hooks-overview.md` for hook lifecycle and patterns.

- Collection-scoped hooks → `src/collections/<Name>/hooks/`
- Shared hooks (multi-collection) → `src/hooks/`

### Surfacing Validation Errors

When a `beforeValidate`/`beforeChange` hook rejects invalid input, throw
`ValidationError` — not a bare `Error`. A bare `Error` is an HTTP 500 with
`isPublic: false`, so the admin shows a generic "Something went wrong" toast
with no field context. `ValidationError` carries `{ path, message }` per field,
so Payload renders each message inline on the offending field — the same UX as
built-in `required` validation.

```typescript
import { ValidationError } from 'payload'

throw new ValidationError(
  {
    collection: 'audience-parameters',
    errors: [{ label: 'Options', message: 'At least one option is required.', path: 'options' }],
  },
  req?.t,
)
```

Collect every problem into one `errors` array and throw once, so the author sees
them all at once. For a nested array row, use a dotted `path` (`options.0.value`).
See `src/collections/Audiences/hooks/validateRuleTree.ts` for a working example.

When the rejection isn't tied to a field — an operation guard like a
`beforeDelete` that blocks deleting a protected row — there's no `path` to attach
to, so `ValidationError` doesn't fit. Throw `APIError(message, status)` with a
4xx status instead. `APIError` defaults `isPublic` to `status !== 500`, so any
non-500 status surfaces the message to the client; a bare `Error` (or an
`APIError` left at the default 500) is hidden behind the generic toast. Use `403`
for "not allowed", `404` for "not found", `400` for "invalid request". See
`src/collections/RbacRoles/index.ts` (default-role delete guard) and the workflow
endpoints in `src/workflows/endpoints/` for working examples.

This applies to admin-console mutation paths (collection hooks, admin endpoints).
On the public subgraph / bare API, returning the project's own wrapped error
shape is fine — those callers don't render Payload's admin toasts.

## Getting Payload Instance

Use the `getCMS()` wrapper to get the Payload instance. It's a thin wrapper around `getPayload({ config })` that returns a cached instance once initialized.

```typescript
import getCMS from '@/utilities/getCMS'

const payload = await getCMS()
```

## Tests

Integration tests live in `tests/int/` and run against a real database. Use
`pnpm test` to run them.

### Per-run throwaway database

`vitest.global-setup.ts` runs the suite against a fresh `<base-db>_test_<stamp>`
database (created and migrated by `payload migrate`, dropped on teardown;
`KEEP_TEST_DB=1` retains it for inspection), so every run starts from a clean,
migration-seeded baseline and never depends on dev-DB state.

### Parallel-safe namespacing

Specs share the per-run database and run in parallel forks (`pool: 'forks'`), so
every document a spec creates must carry a per-file prefix and clean up by that
prefix. Use a unique `SLUG_NS` (and a separate audience namespace where
`seedAudiences` is involved) that is not a substring of any other file's prefix in
the same collection — Payload's `like` filter is a substring match, so overlapping
prefixes let one file's cleanup delete another's rows mid-test. Globally-keyed rows
that can't be namespaced (e.g. `rbac-permissions` keys) must guard their create
against the unique-constraint race with `try/catch`.

### File layout

```
tests/
├── helpers/
│   ├── fixtures/          # Static test assets (images, etc.)
│   ├── seed/              # Seed/cleanup helpers per collection
│   └── subgraph.ts        # executeSubgraph() — in-process GraphQL executor
└── int/
    └── subgraph/          # Subgraph integration specs
```

Import helpers with the `@test-helpers/*` alias (maps to `tests/helpers/*`).

### Writing a new subgraph integration test

1. **Plan the query from the schema.** Read
   `src/federation/generated/subgraph.graphql` to see available types, fields,
   nullability, and argument signatures before writing any GQL. If schema is not
   updated, update with `pnpm generate:subgraph-schema` first.

2. **Check TypeScript types.** Read
   `src/federation/generated/resolvers-types.ts` for the exact TypeScript
   representation of each type. Key things to verify:
   - `id` scalar — this project uses `Int` (maps to `number`), not `String`.
   - Optional/nullable fields — typed `Maybe<T>` (i.e. `T | null`), so don't
     assert them as non-null without checking.

3. **Create a seed helper** in `tests/helpers/seed/<collection>.ts` if one does
   not exist. Always namespace slugs/alt text with a unique `SLUG_NS` constant
   so cleanup can use a `like` filter. Export both `seed*` and `cleanup*`
   functions.

4. **Call seed/cleanup in `beforeAll`/`afterAll`** at module scope (not inside
   a `describe` block) so they run once per file.

5. **Use `executeSubgraph`** from `@test-helpers/subgraph` to run queries
   in-process without an HTTP server.

See `tests/int/subgraph/page-layouts.int.spec.ts` for a full working example,
and `tests/helpers/seed/page-layouts.ts` + `tests/helpers/seed/media.ts` for
the corresponding seed helpers.

### Asserting non-null values safely

Never use bare `!` to cast a `find()` result — if the seed fails or the slug
changes, the test throws a cryptic `Cannot read properties of undefined` instead
of a clear assertion error. Use `expect(doc).toBeDefined()` first, then `doc!`.

### `id` type

All collection `id` fields are `Int` in the GraphQL schema and `number` in
TypeScript (`Scalars['Int']['output']` in `resolvers-types.ts`). Do **not**
cast to `String` when asserting `id`.

### E2E tests

Skipped for now — `pnpm test` runs integration only, and e2e is not yet
configured (notably DB isolation for the Playwright server). Revisit when there's
time to set it up.

## Previewing Locally

Run the app to manually try a feature in a browser. Applies to both worktrees
and the project root — automated tests cover correctness, this covers UX and
end-to-end behavior.

### Launch

Default: pick any free port and run the dev server as a tracked background task
(see Running Long Commands). Leave `3000` free unless this feature actually
needs SSO. Flush Redis using `docker restart cncms-redis-1`

```bash
PORT=<n> PUBLIC_SERVER_URL=http://localhost:<n> pnpm dev 2>&1 | tee /tmp/cncms-dev-<n>.log
# tell the user: tail -f /tmp/cncms-dev-<n>.log
```

**Only when the feature touches SSO**, bind port `3000`:

```bash
pnpm dev 2>&1 | tee /tmp/cncms-dev-3000.log   # PORT defaults to 3000
# tell the user: tail -f /tmp/cncms-dev-3000.log
```

The IdP only accepts the callback URL registered for `3000`, so SSO logins
fail on any other port. Stop whatever else is on `3000` first (only one
process per port).

### Test users

For interactive testing, run the seeder to get one local-strategy account
per RBAC role (admin, editor, reviewer, publisher, viewer) so you can
switch perspectives without leaving the browser:

```bash
pnpm payload run scripts/seed-test-users.ts
```

Idempotent — re-running updates passwords/roles in place, never deletes.
Stable credentials, printed to the console at the end for copy-paste into
the login form. Run against the active DB (worktree-specific in a worktree,
the main dev DB in the project root); apply pending migrations first if the
DB is fresh.

## Database

### Writing Migration Scripts

**Read [`docs/cms_docs/migration-tool.md`](./docs/cms_docs/migration-tool.md) before authoring any migration.** It covers the failure modes Payload's default `migrate:create` has, the plan format for declaring rename/drop intent, the `drift` and `drift-db` diagnostics, and the snapshot-can-lie class of bug.

One command, three outcomes:

```bash
pnpm migration:create <logical_name>
```

`migration:create` boots Payload, reads the runtime drizzle schema, diffs against the latest `.json` snapshot, and:

- **Pure-additive diff** (only new entities/columns/enum values): writes the migration, you're done.
- **Diff contains deletes** (renames or destructive drops): refuses with a structured "needs intent" message that lists what's pending and the exact next commands. Renames and drops both require explicit declaration in a plan — drizzle's auto-diff can't tell rename from drop+add, and a destructive `DROP CASCADE` should never happen silently.
- **No diff**: nothing to do, no file written.

When refused, run the plan flow:

```bash
# 1. Write a plan skeleton with the pending diffs.
pnpm payload run scripts/migration.ts -- plan --out=/tmp/plan.json

# 2. Edit /tmp/plan.json — move each pending entry into the right bucket:
#      renames.<kind>          if the entity was renamed
#      drops.<kind>             if it really should be dropped
#      columnRenames           for column-level renames
#      renames/drops.enumValues for enum value changes

# 3. Re-run create with the plan.
pnpm migration:create <logical_name> -- --plan=/tmp/plan.json
```

`pnpm payload migrate` then applies the resulting migration to the DB — that's the conventional "apply" step, separate from generating the file.

Verify the resulting snapshot is honest with `pnpm migration:drift` — exits 0 when the latest `.json` matches Payload's runtime schema, 1 with a structured diff otherwise. Same boot-Payload-and-diff machinery as `create`, just read-only.

The tool's "cur" comes from booting Payload with `disableDBConnect: true` and serializing `payload.db.schema` — Payload's runtime drizzle schema, not `src/generated/payload-generated-schema.ts` (which is a separate code path with different hardcoded names for some enums; sourcing from there caused oscillating migrations).

See [`docs/cms_docs/migration-tool.md`](./docs/cms_docs/migration-tool.md) for the full reference — failure modes Payload's auto-diff has, the plan JSON shape, and what each section emits. See [Branch Sync & Migration Rebase Workflow](#branch-sync--migration-rebase-workflow) for what to do when `main` grows new migrations during your PR.

Rules:

1. Never edit committed migration scripts. In an uncommitted generated `.ts`, **never change the schema-DDL emitted by the tool** (don't reword/add/delete ALTERs, CREATEs, DROPs) — the sibling `.json` was computed from that DDL; diverging them is invisible to `migration:create`/`drift` since both trust the snapshot. Re-run `migration:create` for any schema change. Adding non-schema SQL (seed data, backfills) is fine — put it in a separate `db.execute()` block with a comment so the next regeneration doesn't clobber it.
2. **One migration per task per commit.** Each commit should have a single migration script per logical task. If a commit covers multiple independent features, each feature gets its own script. Never split migration logic for the same task across multiple scripts.
3. **Squash before commit.** Before committing, check if uncommitted changes already include a migration script for the same task. If so, delete it and re-generate to maintain the one-migration-per-task rule.
4. Always use database transactions for data consistency. See `docs/payload_docs/11.migrations.md`.
5. Make migrations idempotent — safe to run multiple times.
6. Always write a corresponding `down()` to undo changes.
7. Use pagination to process all documents in a collection.
8. For large datasets, when safe, ask user about using `db.execute(sql``)` for bulk operations. Check DB Schema for exact names.
9. Add indexes after data changes, not before.
10. Migration is critical for deployment. Always do deep research and planning before writing scripts.
11. **Never use Payload runtime (`payload.find/create/update/delete`) in migration code.** Use raw SQL via `db.execute(sql`...`)` instead, even for "simple" inserts/updates. **Why:** migrations run against a DB whose schema reflects only the migrations applied so far. Going through `payload.*` builds queries from the _current source's_ collection model — it joins `payload_locked_documents_rels` against every collection (including columns that a later migration would add) and reads/writes fields defined in code. If the on-disk schema doesn't yet match the current source (e.g. a column added by migration #14 isn't there when migration #11 runs), the query 500s with "column X does not exist". Helpers in `src/migrations/helpers/` (like `rbac-seed.ts`) follow this rule.
12. **Filename order is the source of truth for migration execution order, not `src/migrations/index.ts`.** Payload's `readMigrationFiles` does `fs.readdirSync(dir).sort()` and explicitly excludes `index.ts`. The `index.ts` re-exports are decorative. Picking a timestamp prefix that sorts where you want it to is how you control order (e.g. if migration B logically depends on A's schema changes but was created later, A must have an earlier filename — rename A's file before committing, since reordering `index.ts` does nothing).

When a deployed migration is failing in a way you can't reproduce against a fresh local DB, use the `debug-cncms` skill — it has the workflow for cloning the affected env's DB locally and reproducing.

### Avoid Destructive Migrations

Destructive migrations (dropping columns, deleting data) are forbidden in production. Dropping unused indexes or enum options is allowed.

Changing column types (including non-nullable, unique) without data validation is forbidden. If absolutely necessary, use the Expand-Migrate-Contract Pattern (zero downtime) and explain to user.

If data validation has issues, throw Error.

### Run Migrations

```bash
pnpm payload migrate
```

CI/CD runs pending migrations after deployment, before starting containers.

### Detecting Migration Drift

The latest committed `.json` snapshot is the base every future `pnpm migration:create` diffs against. If it doesn't match what Payload now introspects from the source, the next migration is generated against the wrong base and emits SQL nobody intended.

```bash
pnpm migration:drift
```

Exits 0 when the snapshot matches the source. Exits 1 and prints the migration `migrate:create` would have written when it doesn't.

Run it:

- After every rebase that pulled in new migrations (step 6 of the [Branch Sync & Migration Rebase Workflow](#branch-sync--migration-rebase-workflow)).
- Before generating a new migration on a branch you haven't touched in a while.
- When `payload migrate:create` produces unexpectedly large diffs.

If your branch renames a collection, field, enum, or block path, use [`scripts/migration.ts`](#writing-migration-scripts) — its plan JSON resolves rename intent explicitly. `pnpm migration:drift` will exit 1 with no preview in that case; switch tools rather than try to interpret it.

`drift` compares snapshot ↔ runtime code. For snapshot ↔ live DB (catches migrations whose `.ts` didn't apply what their `.json` claims — typically from a hand-edited generated script), use:

```bash
pnpm migration:drift-db
```

Reads `DATABASE_URL`. Point it at a deployed env by pulling that env's DB locally with the `debug-cncms` skill, restoring into a fresh local DB, then setting `DATABASE_URL`. See [`docs/cms_docs/migration-tool.md`](./docs/cms_docs/migration-tool.md#7-snapshot-lies-about-what-the-ts-actually-did) for the full pattern and the example that motivated this command.

### Resetting The Local Database

```bash
pnpm payload migrate:fresh --force-accept-warning
```

Drops every table and re-applies the latest schema/migrations from scratch.
**Destroys all data in the configured database** — only use locally, never against shared environments.

To keep the current DB intact while working on a separate branch, use a dedicated DB per branch — see step 2 of the Feature Development Workflow.

### Postgres Identifier Length

Postgres silently truncates identifiers to `NAMEDATALEN-1` (63 chars), which causes rename/conflict errors during migration and dev schema push. `pnpm validate:payload-db-schema` runs as part of `generate:payload-db-schema` (and `generate:all`) and fails on any over-length identifier.

#### Fixing Over-Length Identifiers

Restructuring to reduce nesting is the long-term fix but currently out of scope. Until then, pick a fix based on what's overflowing:

1. **Block/array** (whether single-use or reused) → use the **function form** of `dbName` via `blockDbName(...)` / `arrayDbName(...)` from `@/utilities/dbName`. These keep the parent collection's prefix and replace only the long inner segment, so each parent that uses the block/array still gets its own physical table with its own FK. Safe under future reuse.
2. **Reserved suffix on a helper-generated array** (e.g., the variants array produced by `audienceVariantsField`) → shorten the field-name suffix itself. The reserved `AudVar` suffix on audience variants exists for this reason.

**Avoid the string form of `dbName`** on Blocks and array fields: it _replaces_ the full identifier (drops the parent prefix), so the moment that block/array is added to a second collection, both collapse into one physical table with a single FK and the second collection's writes fail.

Naming convention for the short slug passed into `blockDbName(...)` / `arrayDbName(...)`:

1. **First segment of the parent path: keep full** (handled automatically — Payload supplies it via `tableName`).
2. **Last segment: keep full** — identifies what it is (`_idx`, `_fk`, `_locales`, the column name; appended automatically).
3. **The slug you pass in: abbreviate** to short stems (drop vowels, use 3-4 char prefixes). Be consistent across related identifiers — sibling block/array overrides should use the same abbreviation style.
4. **If still over 63 even after shortening**, push the shortening one more level down (e.g., shorten a nested array's slug too). Never collapse the auto-applied parent prefix.

Example — auto-generated (70 chars) → with `blockDbName('mkt_section')` + `arrayDbName('sub_sec')` (60 chars):

```
_marketing_pages_v_blocks_marketing_section_sub_sections_parent_id_idx
_marketing_pages_blocks_mkt_section_sub_sec_v_parent_id_idx
```

## Components

Three component categories in this project:

### Admin Panel Components (`src/components/admin/`)

Components for the Payload admin UI: dashboard widgets, nav items, collection
edit view components. These use Payload's component system (Server Components
by default, Client Components with `'use client'`).

- Registered via path strings in `payload.config.ts` under `admin.components`
- After modifying, run `pnpm generate:payload-importmap`
- See `docs/payload_docs/70.swap-in-your-own-react-components.md` for component system overview
- See `docs/payload_docs/71.root-components.md` for root admin components
- See `docs/payload_docs/73.customizing-views.md` for custom admin views
- See `docs/payload_docs/76.edit-view.md` for collection edit view components

### Frontend Components (`src/components/frontend/`)

Components for public-facing pages under `src/app/(frontend)/`.
Use shadcn and custom components for Marriott-style design. (TBD)

### Preview Components (`src/components/preview/<CollectionType>/`)

Components that render collection previews (e.g., page layout live preview).
These are neither admin nor frontend — they serve the preview/draft system.

### Block Thumbnails (`public/static/img/blocks/thumbnails/`)

Compress each block-picker thumbnail to 600x400 progressive JPEG at quality 90 and save it with a `.jpeg` extension (e.g. `magick src.jpeg -resize 600x400 -sampling-factor 1x1 -interlace JPEG -quality 90 -strip out.jpeg`).

### Adding Admin Pages

Custom admin pages live under `src/app/(payload)/` and share Payload's admin
interface design. Wrap content in `DefaultTemplate` + `Gutter`. Payload does
**not** protect custom views registered in `admin.components.views` — its
internal `isCustomAdminView()` explicitly exempts them from the auth gate in
`RootPage`. Guard every custom view with `handleAdminAuthRedirect()` from
`@/utilities/handleAdminAuthRedirect` to redirect unauthenticated users to
login (with a `?redirect=` param so they return after login). See
`src/components/admin/BlockCatalog/BlockCatalogView.tsx` for a working example.
Read these before coding:

- `docs/cms_docs/custom-admin-sidebar-links.md`
- `docs/payload_docs/73.customizing-views.md`

### Adding Frontend Pages

Frontend pages live under `src/app/(frontend)/`. Specs TBD — use shadcn and
custom components to create Marriott-style design.

### Adding Navigation Items

Register a component using NavGroup and Link from @payloadcms/ui, then point to
it via admin.components.afterNavLinks (or beforeNavLinks) in your
payload.config.ts. Read `docs/cms_docs/custom-admin-sidebar-links.md` before
coding.

### Authenticating Users in Frontend Pages

When a frontend page needs to access protected resources via the Local API,
authenticate the user from their session cookie — never use `overrideAccess: true`.

```typescript
import { headers as nextHeaders } from 'next/headers'
import getCMS from '@/utilities/getCMS'

const payload = await getCMS()
const headers = await nextHeaders()
const { user } = await payload.auth({ headers })

const result = await payload.find({
  collection: 'page-layouts',
  user,
  overrideAccess: false,
})
```

**Why:** Using `overrideAccess: true` (or gating it on draft mode) lets any
authenticated user bypass access control — a user with minimal permissions
could escalate via preview mode. Always pass `user` + `overrideAccess: false`
so Payload enforces the user's actual permissions. Wrap data-fetching
functions with React `cache()` to deduplicate `payload.auth()` calls across
page and metadata renders.

See `docs/payload_docs/51.using-local-api-operations-with-server-functions.md`
for the official pattern.

## Plugins

See `docs/payload_docs/` for plugin creation patterns. Existing plugins in `src/plugins/` for reference.

Custom endpoints: see `docs/payload_docs/` (search for "endpoints").

Drafts and versions: see `docs/payload_docs/102.versions.md` and `docs/payload_docs/103.drafts.md`.

## Audience Targeting

Any field whose name ends in `AudVar` is reserved for the content-audience
system. The federation generator omits these fields from the public subgraph
SDL (and from auto-generated nested resolvers) so the storage shape (variants
array) and the API shape (single resolved value) diverge cleanly. Do not use
this suffix for normal fields.

Use `audienceVariantsField({ name, baseField })` or
`audienceVariantBlocksField({ name, blocks })` from `src/fields/audiences/`
to wrap a personalizable field — they produce the sibling array with the
correct suffix and admin row-label component automatically. The wrapper is
nestable: variants can apply at top-level or to any field at any depth, and
the recursive resolver collapses them per request.

For block-level show/hide, use `withAudienceTargeting(block)` from the same
folder. The wrapper adds an optional `audienceTargeting` relationship to
`audiences` on the block. At request time, `resolveDocAudiences` drops array
items whose `audienceTargeting` is set and does not match any of the
viewer's matched audiences. Unlike the overlay wrapper, targeting is a pure
visibility switch — one authored block, conditionally returned.

Cache invalidation for audience-resolved responses is intentionally not wired
up yet. Responses are cached by `AudienceContext` hash; when the underlying
doc, audience definitions, or parameter values change, cached entries will
become stale until their TTL elapses. Revisit when churn becomes a problem.
See "Flushing The Cache During Development" under Resolver Caching Rules for
the dev workaround.

The per-request `AudienceContext` is a free-form `JSON` object — see
`docs/cms_docs/audience-strategy.md`. Adding a new parameter is a row in the
`audience-parameters` collection, not a code change.

## Custom GraphQL Queries

This project exposes two GraphQL endpoints:

1. **`/api/graphql`** — Payload's auto-generated GraphQL API
   - Internal use only (admin panel).
   - Extended with custom queries/mutations in `src/queries/`.

2. **`/api/subgraph`** — Custom Apollo Federation subgraph
   - Hand-crafted schema exposing selected entities.
   - High performance, caching enabled.
   - Type-safe with drift prevention via codegen.
   - Custom federation queries in `src/federation/queries/`.

For federation query development, follow the Federation Development Workflow above.

For detailed instructions also read:

- `docs/cms_docs/custom-graphql-queries.md`
- `docs/cms_docs/subgraph-caching-strategy.md`

### Subgraph Exposure Defaults

Secure-by-default. Per-collection `custom.subgraph` (`{ key?, exposed?, hiddenFields? }`) is defined
and Payload-augmented in `src/federation/subgraph-tools/collection-config.ts` (see its TSDoc).

- **`exposed`** (default false) — collection may be a relationship/upload target (set on content +
  media); relations to non-exposed collections are stripped, so authors/users never traverse out.
- **`key`** (default false) — emit `@key` and make the type `_entities`-resolvable (enumerable).
- **Auto-hidden fields** (`src/federation/scripts/generator-tools/utils.ts`): `_status` + auth
  (`ALWAYS_STRIP_FIELD_NAMES`, security — locked) and `createdAt`/`updatedAt`/`prefix`
  (`AUTO_INJECTED_HIDDEN_FIELD_NAMES`, overridable). `hiddenFields` hides more by name, or
  re-enables a default via `{ field, hidden: false }` (security can't be re-enabled).
- **Endpoint** (`src/federation/subgraph-tools/`, wired in `src/app/(payload)/api/subgraph/route.ts`):
  introspection stays on (the Apollo Router needs the SDL); depth/field-count limits
  (`query-limits.ts`) + error masking (`error-masking.ts`).

### Querying Published vs Draft Content

Subgraph resolvers pass `overrideAccess: true`. Payload normally hides drafts
from the public through access control, but `overrideAccess` skips access
control entirely — so each resolver must select published vs draft itself. For
drafts enabled collections, Payload stores two copies: the _main_ collection row
(the live document) and the _versions_ table (every version).

- **Public path** — `where: { _status: { equals: 'published' } }`, **no `draft`**. Reads the main
  row and returns it only when its current status is `published` (Payload keeps the main row at the
  published version even after draft edits, so this returns published content, not a newer draft).
  This is the published-only filter; without it a plain `find` also returns `_status: 'draft'` rows
  — the leak it guards against.
- **Preview path** (gated by `previewSecret`) — `draft: true`. Returns the latest version from the
  versions table, draft or not.

The nested-read loaders apply the same `_status: published` filter for draft-enabled collections.
See `src/federation/queries/*/*.queries.ts` and `src/plugins/cache-manager/loaders.ts`.

### Resolver Caching Rules

Custom subgraph query resolvers use the shared cache manager via `readThrough(...)`.

```typescript
pageLayout: async (_parent, { slug }, { cache, payload }) => {
  const key = cache.buildCollectionFieldCacheKey({
    scope: 'public',
    collection: 'page-layouts',
    field: 'slug',
    value: slug,
  })

  return cache.readThrough({
    key,
    fetcher: async () => {
      const items = await payload.find({
        collection: 'page-layouts',
        where: { slug: { equals: slug } },
        limit: 1,
        depth: 0,
        overrideAccess: true,
      })
      return items.docs[0] ?? null
    },
  })
}
```

Two cache key patterns:

1. **Exact single-item keys** via `buildCollectionFieldCacheKey(scope, collection, field, value)` — automatic hook-based invalidation for `id` and fields listed in `custom.cache.cacheInvalidation.fields`.
2. **General query-result keys** via `buildKey()` or inline `keyParts` + `hashParts` — TTL-based only, not auto-invalidated.

Example general query-result cache:

```typescript
pageLayouts: async (_parent, args, { cache, payload }) => {
  const limit = typeof args.limit === 'number' && args.limit > 0 ? Math.floor(args.limit) : 10
  const page = typeof args.page === 'number' && args.page > 0 ? Math.floor(args.page) : 1
  const sort = args.sort?.trim() || 'slug'

  return cache.readThrough({
    key: {
      keyParts: ['public', 'page-layouts', 'find'],
      hashParts: { limit, page, sort, where },
    },
    fetcher: async () =>
      payload.find({
        collection: 'page-layouts',
        depth: 0,
        overrideAccess: true,
        limit,
        page,
        sort,
      }),
  })
}
```

Cached misses are stored as `null` with the configured negative TTL.

#### Flushing The Cache During Development

Hook-based invalidation only covers exact single-item keys (pattern 1). General
query-result keys (pattern 2) and audience-hashed responses (e.g.
`loyaltyPage` variants) are TTL-only — edits to the underlying doc, segment
definitions, or dimension values will not be reflected until the entry expires.
If a subgraph query keeps returning pre-edit content during development, flush
the Redis cache:

```bash
docker compose restart redis
```

Safe in dev — the local Redis runs with `--save '' --appendonly no`, so
there's nothing persistent to lose. Re-run the query after the restart
to confirm the updated content.

### Nested Payload Relations In Subgraph

Generated entity and relationship resolvers use `loaders.loadByID(...)`, not custom caching.

Rules:

1. Root/custom query resolvers own their own `readThrough(...)` calls.
2. Generated `__resolveReference` and relationship field resolvers use `loaders.loadByID(...)`.
3. Prefer `depth: 0` from root resolvers when generated native resolvers handle nested relationships.
4. If a nested relation fails at `depth: 0`, fix the generated native resolver layer, not the query module.

`loaders.loadByID(...)` provides request-scoped dedupe/batching and reuses the shared Redis cache for `depth: 0` `id` lookups.

## Best Practices

### Performance

1. Index frequently queried fields
2. Avoid `select` when results are cached — cache full objects instead. Use `select` only for uncached, one-off queries.
3. Set `maxDepth` on relationships to prevent over-fetching
4. Use query constraints over async operations in access control
5. Cache expensive operations in `req.context`

### Data Integrity

1. The CMS runs in a multi-instance environment — don't store global data in server memory.
2. Use `beforeValidate` for data formatting, `beforeChange` for business logic.

### Seeding / Creating / Populating Content

For anything that writes documents into Payload collections — seeding, creating,
populating, uploading media, pushing test data, bulk inserts, or building
content from a design / screenshot / spec — use the `seed-content` skill (CLI:
`pnpm content`, source: `scripts/content.ts`). Don't replace it with a one-off
`scripts/seed-*.ts` (or `scripts/tmp/seed-*.ts`) — the skill's dependency
ordering and media handling shouldn't be re-implemented per task.

Gotchas when seeding content meant to render on the public subgraph:

- Content is created is draft, ask user to publish it manually on the interface. Unless if you need to test the subgraph e2e, which requires content to be published, then you can publish it.
- `create` skips the publish-workflow permission hook (it runs on `update` only), so seeding a published doc this way needs no publish RBAC. Don't try to publish via `update` — that hook 403s with no user.
- `richText` fields need full Lexical JSON (`{ root: { children: [{ type: "paragraph", children: [{ type: "text", text, version: 1, ... }] }], ... } }`), not a plain string.
- Read the block configs in `src/blocks/` for exact slugs + field names before building the doc — `blockType` must equal the block `slug`, and nested blocks/groups go several levels deep.

### Scripts

Put temporary local scripts — one-off seeds, debug helpers, exploration code,
ad-hoc DB inspection — under `scripts/tmp/`. The folder is gitignored, so
anything there stays on your machine. Use it freely. Only promote a script
out of `scripts/tmp/` and into `scripts/` proper once it earns the right
to be a permanent, reviewed, documented tool.

### Build and Deployment

- **When preparing for a cncms production release, you MUST read and follow
  [docs/cms_docs/release.md](docs/cms_docs/release.md) before choosing a version,
  creating a release branch, or building a candidate.** Follow it throughout
  candidate iteration and the final production handoff. Ordinary Lower Level
  Environment (LLE) deployments (`dev`, `test`, `stg`, `perf`) do not require this
  release flow.
- Use the `/Dockerfile` for builds. It adds `output: 'standalone'` to next.config.mjs and disables Next.js telemetry.
- Dockerfile uses `pnpm run build:compile` instead of `build`, which only compiles the static part to build an environment-agnostic image.

### Comments

Comment the **why**, never the **what**. Use `TODO(name):`, `FIXME:`, `HACK:` tags with linked tickets.

### Package Management

- Use `pnpm add` to add packages and make sure it resolves, no errors, don't edit package.json dependencies directly.
- Keep `payload` and all `@payloadcms/*` packages on the exact same version. Never mix versions.

## MCP Servers

### Atlassian Rovo MCP

When connected to atlassian-rovo-mcp:

- **MUST** use Jira project key = CNENGG
- **MUST** use Confluence spaceId = "2604239065"
- **MUST** use cloudId = "https://marriottcloud.atlassian.net" (do NOT call getAccessibleAtlassianResources)
- **MUST** use `maxResults: 10` or `limit: 10` for ALL Jira JQL and Confluence CQL search operations.

Additional notes

1. Bonvoy Mobile App: https://marriottcloud.atlassian.net/wiki/spaces/DBU4/overview

## Additional Notes

### Common Gotchas

1. **Relationship Depth**: Default depth is 2. Set to 0 for IDs only.
2. **Draft Status**: `_status` field is auto-injected when drafts are enabled.
3. **PostgreSQL Connection Pool**: Default pool size may be too small for high-concurrency. Monitor and adjust `pool.max` in the db adapter config.
4. **Migration Locking**: PostgreSQL advisory locks prevent concurrent migrations. If a migration fails mid-way, the lock may need manual release.

### Researching and Debugging

1. Debugging with network requests: whenever an admin interface related issue happens, ask the user to record an HTTP Archive (HAR) file of requests and parse the requests to understand what's going on.
2. Check `docs/local_docs/` first for local-only references (cloned source, external docs, notes) — e.g. `cncms-harness` for Harness pipeline work.

### Official Payload Documentation

The official Payload CMS source code is available at `docs/payload_src` as a shallow clone (`--depth 1`). If the folder doesn't exist, run `pnpm generate:payload-src`. To checkout the matching version, fetch the tag on demand: `cd docs/payload_src && git fetch --depth 1 origin tag v3.xx.x && git checkout v3.xx.x`. If the fetch fails (e.g. offline, tag doesn't exist), use whatever is currently checked out but be cautious — the source may not match the installed version exactly. Cite file and code blocks when showing evidence.

The official Payload CMS documentation is available at `docs/payload_docs` in full text. If it doesn't exist, download it: `pnpm generate:payload-docs`.

When working on Payload-related parts, grep `docs/payload_docs` to read the Payload way of doing things.

### Resources

- Docs: https://payloadcms.com/docs
- LLM Context: https://payloadcms.com/llms-full.txt (downloaded to `docs/payload_docs` by chapters)
- GitHub: https://github.com/payloadcms/payload
- Examples: https://github.com/payloadcms/payload/tree/main/examples
- Templates: https://github.com/payloadcms/payload/tree/main/templates
- AGENTS.md specifications: https://agents.md/
- Collection defaults: [./docs/payload_src/packages/payload/src/collections/config/defaults.ts](./docs/payload_src/packages/payload/src/collections/config/defaults.ts)
