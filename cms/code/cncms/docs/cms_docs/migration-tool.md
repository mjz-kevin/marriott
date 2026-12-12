# Migration Tool

`scripts/migration.ts` is the project's migration toolchain. It replaces `payload migrate:create` end-to-end and exposes four commands:

| Command | Role |
|---|---|
| `pnpm migration:create <name>` | Generate a new migration. Auto-detects additive vs. needs-intent diffs. |
| `pnpm migration:drift` | Verify the latest committed snapshot still matches Payload's runtime schema. |
| `pnpm migration:drift-db` | Verify the live DB at `DATABASE_URL` matches the latest committed snapshot. Catches migrations whose `.ts` didn't apply what their `.json` claims. |
| `pnpm payload run scripts/migration.ts -- plan --out=…` | Write a skeleton plan listing diff ambiguities for the author to resolve. |

## Full workflow

1. **`pnpm migration:create <name>`** — tries to produce the migration directly. If the diff is pure-additive (only new entities/columns/enum values), writes the `.ts` + `.json` and you're done. If the diff has any delete, refuses with a structured listing of what's pending and the exact next commands.
2. **`plan`** *(only when create refuses)* — `pnpm payload run scripts/migration.ts -- plan --out=/tmp/plan.json`. Writes a skeleton with a `_pending` section listing every diff-ambiguous (added, deleted) pair.
3. **edit** — author moves entries from `_pending` into `renames` / `drops` / `columnRenames` / `renames.enumValues` / `drops.enumValues` with explicit intent.
4. **`pnpm migration:create <name> -- --plan=/tmp/plan.json`** — re-run create with the plan. Validates the plan covers every ambiguity, then writes the `.ts` + `.json` + archives the `.plan.json` under `src/migrations/plans/`.
5. **`pnpm payload migrate`** — Payload's untouched apply step. Runs the new migration's `up()` against the DB.
6. **`pnpm migration:drift`** — verifies the freshly-committed snapshot matches Payload's runtime schema. Exits 0 clean, 1 with a structured diff if anything's off.

The tool exists because Payload's default `migrate:create` (drizzle-kit under the hood) produces destructive or oscillating SQL for several common change shapes. The sections below name each failure mode and what our tool does instead.

## Failure modes Payload's `migrate:create` has, and how we handle them

### 1. Renames look like drop+add

drizzle-kit can't tell a rename from a drop+create — it sees `campaign_pages` deleted and `camp_templates` added and prompts interactively for every table, column, enum, schema, sequence, role, policy, or view. On TTY one wrong key is destructive; in CI the prompt aborts silently.

Declare the rename in the plan:

```json
"renames": {
  "tables": { "public.campaign_pages": "public.camp_templates" },
  "enums":  { "public.enum_campaign_pages_status": "public.enum_camp_templates_status" }
}
```

The tool patches `prev` so drizzle's diff finds nothing ambiguous, then emits `ALTER TABLE/TYPE … RENAME TO …` itself.

### 2. Column renames look like drop+add

Same shape, one level deeper. Use `columnRenames`, keyed by post-rename table name:

```json
"columnRenames": {
  "public.camp_templates": { "old_col": "new_col" }
}
```

Emitter writes `ALTER TABLE … RENAME COLUMN …`.

### 3. Entity drops cascade silently

drizzle-kit auto-emits `DROP TABLE … CASCADE` (and similar for enums, etc.) for anything missing from the source. FKs, indexes, and dependent objects vanish without confirmation. AGENTS.md forbids destructive migrations on production, but Payload's default flow doesn't enforce that.

Declare intentional drops:

```json
"drops": {
  "tables": ["public.legacy_thing"],
  "enums":  ["public.enum_unused"]
}
```

The tool emits explicit `DROP … CASCADE` so the destruction shows up in code review.

### 4. Column drops sequence wrong relative to type drops

Payload's emitter orders column drops after type drops. When the column references the type being modified, Postgres refuses (`cannot drop type X because other objects depend on it`). We hit this on the first attempt at `fix_drift`.

Declare column drops in the plan and the tool emits them **before** any type-touching SQL:

```json
"drops": {
  "columns": {
    "public.camp_templates":     ["status"],
    "public._camp_templates_v":  ["version_status"]
  }
}
```

### 5. Dropping a value from an in-use enum

Postgres has no `ALTER TYPE … DROP VALUE`. drizzle-kit's diff sees fewer values in cur than in prev and emits a drop-and-recreate that fails to cast any row still using the dropped value — the whole migration explodes mid-transaction.

Declare the drop with a per-value row mapping:

```json
"drops": {
  "enumValues": {
    "public.enum_camp_templates_status": { "archived": null }
  }
}
```

| Mapping value | Behavior |
|---|---|
| `"archived": "draft"` | `UPDATE … SET col = 'draft' WHERE col = 'archived'` for every referencing column, then EMC |
| `"archived": null` | Pre-flight `SELECT count(*); RAISE EXCEPTION` if any row still has it, then EMC |

Use `null` when the value should already be unused — it converts a silent destructive cast into a loud assertion. Use a replacement when you genuinely want to consolidate.

The emitter runs the full expand-migrate-contract: rename the type to a temp name, create the new type, cast every surviving column via text, restore defaults, drop the temp. Columns listed in `drops.columns` are excluded from the cast — no work wasted on something about to disappear.

### 6. Renaming a value within an enum looks like drop+add

drizzle-kit sees the old value gone and the new one added — interprets as #5 above. Declare it explicitly:

```json
"renames": {
  "enumValues": {
    "public.enum_subscription_state": { "trial": "trialing" }
  }
}
```

Emitter uses Postgres 10+'s `ALTER TYPE … RENAME VALUE` — in place, all rows updated atomically, no EMC dance.

### 7. Snapshot lies about what the .ts actually did

`migration:create` and `drift` both treat the latest `.json` snapshot as truth — they diff snapshot ↔ runtime code, never snapshot ↔ DB. If a prior migration's `.ts` script forgot to emit one of the ALTERs its own `.json` declared, the snapshot keeps insisting the column/enum/value exists. Every subsequent diff is clean, but the DB stays broken — every query touching the missing object 500s on deployed envs.

In practice the most common cause is **`.ts` files post-edited by AI** without re-running the tool — treat any `.ts` edit as a regenerate trigger, or wrap manual additions in a separate `db.execute()` block with a comment so the next regeneration doesn't silently clobber them.

Real example: `20260525_052723_modify_camp_template.ts` added `background_color` to `camp_templates` but missed `version_background_color` on `_camp_templates_v`. The snapshot declared both. `migration:create` saw no diff. `drift` saw no diff. Dev's `camp-templates` list view 500'd for a full day before anyone noticed.

`drift-db` is the third leg of the diff that catches this. It introspects the live DB at `DATABASE_URL` and compares to the latest committed `.json` (to point it at a deployed env, pull that env's DB locally with the `debug-cncms` skill's "Cloning a deployed DB locally" workflow, restore into a fresh local DB, and set `DATABASE_URL` to it before running):

```
$ pnpm migration:drift-db

Missing from DB (snapshot claims they exist):
  columns in public._camp_templates_v:
    - version_background_color

Extra in DB (snapshot doesn't list them; usually dev-push or Payload-internal):
  columns in public.camp_templates:                       + status
  values in public.enum_camp_templates_status:            + 'archived'
```

Two directions, different meanings:

- **Missing from DB** is the dangerous one — snapshot lies; a corrective migration must add what's gone.
- **Extra in DB** is usually harmless — Payload's dev push adds columns to local DBs from the runtime schema before they're migrated; deployed envs (no push) don't have them. Also covers Payload-managed tables that aren't in the snapshot. Investigate before assuming, but don't reflexively migrate them away.

Where the corrective migration goes is judgment: if there's an open feature-branch migration already reconciling the same surface, **add the ALTER to that migration's `.ts`** in its own `db.execute()` block with a comment explaining the manual addition (so a future tool regeneration doesn't silently clobber it) — the snapshot doesn't need to change because it already claims the column. If the affected migration is already on `main`, write a new follow-up migration instead; the snapshot still doesn't need to change.

Wire `drift-db` into CI against a freshly-migrated test DB to catch the next instance before merge — the snapshot lie is invisible to local lint/tsc/test.

## How the pattern is enforced

The unsafe-default paths in Payload's `migrate:create` are physically unreachable from `pnpm migration:create`: the auto-detect refuses any diff with deletes, and our emitter is the only code path that produces SQL. To do anything destructive you have to write it into a plan, which becomes a reviewable artifact checked into `src/migrations/plans/` next to the migration it generated.

## Where "cur" comes from

`cur` is **Payload's runtime drizzle schema**, obtained by booting Payload with `disableDBConnect: true` and serializing `payload.db.schema` via drizzle-kit's `generateDrizzleJson()`. Boot is ~100 ms; no DB connection, no `pushSchema`, no prompts.

**Not** from `src/generated/payload-generated-schema.ts`. That file is produced by a different Payload code path (`createSchemaGenerator.js`) which hardcodes some identifiers differently from the runtime path (`init.js`) — e.g. `enum__locales` in the generated file vs `_locales` at runtime, same Payload version. Sourcing cur from the file led us to generate a migration that fought the runtime; using the runtime directly eliminates that whole class of bug.

## Plan reference

```typescript
{
  "version": 1,
  "_comment": "Reviewer notes — recommended.",
  "renames": {
    "tables":     { "public.<old>": "public.<new>" },
    "enums":      { "public.<old>": "public.<new>" },
    "enumValues": { "public.<enum>": { "<old_value>": "<new_value>" } },
    // schemas, sequences, roles, policies, views: same shape
  },
  "drops": {
    "tables":     ["public.<name>"],
    "enums":      ["public.<name>"],
    "columns":    { "public.<table>": ["<col1>", "<col2>"] },
    "enumValues": {
      "public.<enum>": {
        "<value_to_drop>": "<replacement>",
        "<another>": null
      }
    },
    // schemas, sequences, roles, policies, views: array of names
  },
  "columnRenames": { "public.<table>": { "<from_col>": "<to_col>" } },
  "dataMigrations": [
    { "phase": "before", "sql": "UPDATE …", "comment": "why" },
    { "phase": "after",  "sql": "UPDATE …" }
  ]
}
```

All sections are optional except `version`. Strict zod validation rejects unknown keys at every layer — typos surface as clear errors, not silent no-ops. `_pending` (added by `plan` mode) is informational; `create` strips it from the archived `.plan.json`.

### Emit order

The tool concatenates SQL in dependency-respecting order:

1. Renames (tables, enums, columns, enum values)
2. Column drops — clears references so the next step can touch types
3. Enum-value renames (in place)
4. Enum-value drops (EMC, with data mapping)
5. Entity drops (`DROP … CASCADE`)
6. `dataMigrations.phase: "before"`
7. drizzle's auto-emitted diff (additive changes)
8. `dataMigrations.phase: "after"`

`down()` reverses with two best-effort caveats: dropped columns aren't reconstructable, and enum values mapped via a replacement can't be restored to their original distribution. The emitter writes comments in `down()` calling this out.

## Diagnostics

Three layers catch plan mistakes before SQL is emitted:

- **Zod**: structural typos (`renames.table` missing the `s`, wrong nesting, unknown keys).
- **Entity-name "did you mean"**: Levenshtein hint when a plan references something not in prev or cur (`public.campagn_pages` → suggests `public.campaign_pages`).
- **Post-patch validation**: if any entity kind still has both added and deleted entries after patching, the plan is incomplete — the tool lists exactly what's still ambiguous.

## What it doesn't do

- **Apply to the DB.** Generating writes files; applying is still `pnpm payload migrate`.
- **Non-trivial type casts** (`varchar` → `uuid`, `text` → `jsonb`). drizzle's auto-emitted `USING` may not compile. Hand-edit the result when this comes up; add tool support when it's common.
- **Schema-to-schema moves.** Defer until used.
- **Index renames.** drizzle's diff handles indexes correctly (drop+create is fine — indexes are stateless).

## See also

- [Writing Migration Scripts](../../AGENTS.md#writing-migration-scripts) — per-migration rules.
- [Branch Sync & Migration Rebase Workflow](../../AGENTS.md#branch-sync--migration-rebase-workflow) — keeping the snapshot chain linear.
- [Detecting Migration Drift](../../AGENTS.md#detecting-migration-drift) — when to run drift checks.
- [Debugging migrations against a dumped dev DB](./debug-test-dumped-dev-db-migrations.md) — testing before deploy.
