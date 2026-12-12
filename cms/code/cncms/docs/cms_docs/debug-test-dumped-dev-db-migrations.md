# Debugging and testing migration scripts

Practical reference for testing migration scripts against a dumped database —
the workflow that surfaces production-realistic failures before they hit a
deployment pipeline.

Covers both:

1. The **default flow** using `pnpm migration:create` and `pnpm payload migrate`.
2. The **snapshot-patching tool** at `scripts/migration.ts` (see [Writing Migration Scripts in AGENTS.md](../../AGENTS.md#writing-migration-scripts)) for renames / drops / restructures.

For the principle behind branch + migration linearity, see the
[Branch Sync & Migration Rebase Workflow](../../AGENTS.md#branch-sync--migration-rebase-workflow)
in AGENTS.md.

## When to test against a dumped DB

Whenever the migration:

- Renames, drops, or restructures schema (most likely place for data loss)
- Comes from an auto-generated tool whose output exceeds ~200 lines (no human can audit thoroughly)
- Replaces or follows a destructive migration that already shipped to dev/stage
- Will run against a database with non-trivial real data

Local-only `pnpm payload migrate:fresh` does not catch data-loss bugs because
fresh DBs have no data to lose.

## Shared setup

### Spin up a fresh test DB from a dump

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "DROP DATABASE IF EXISTS cncms_db_test"
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "CREATE DATABASE cncms_db_test"
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test \
  -f /path/to/dump.sql.full
```

### Point the worktree at it

```bash
sed -i '' 's|cncms_db_[a-z_]*|cncms_db_test|' .env
```

### Snapshot the loaded state for fast restore

Postgres template databases are the cheapest snapshot mechanism — clone in
under a second:

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "CREATE DATABASE cncms_db_test_snap TEMPLATE cncms_db_test"
```

To restore later (after a failed migration run):

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "DROP DATABASE cncms_db_test"
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "CREATE DATABASE cncms_db_test TEMPLATE cncms_db_test_snap"
```

### Capture BEFORE state for data-preservation verification

A green migration exit code is not the same as zero data loss. Always capture
counts and a sample of rows before migrating, diff after:

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test -c "
  SELECT 'campaign_pages' AS t, count(*) FROM campaign_pages
  UNION ALL SELECT '_campaign_pages_v', count(*) FROM _campaign_pages_v
  UNION ALL SELECT 'payload_migrations', count(*) FROM payload_migrations
  ORDER BY t;" > /tmp/before-counts.txt

docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test \
  -c "SELECT id, title, slug FROM campaign_pages ORDER BY id" > /tmp/before-rows.txt
```

## Without the tool — common pitfalls

### Prereq migrations may already be broken on main

A PR's migration may depend on fixes that are sitting in another branch. Pull
them in temporarily for the test:

```bash
git checkout origin/<branch-with-fixes> -- \
  src/migrations/<fix>.ts src/migrations/helpers/<helper>.ts
```

### Snapshot chain on main may be inconsistent

Parallel PRs merging without rebase + regenerate produce `.json` snapshots that
lie about the schema state. Symptom: drizzle's auto-generated migration
includes `CREATE TABLE X` for tables that already exist in the DB. No
mechanical fix — find the breaking PR boundary by diffing consecutive
snapshots:

```bash
python3 -c "
import json
p1 = json.load(open('src/migrations/<earlier>.json'))
p2 = json.load(open('src/migrations/<later>.json'))
missing = set(p1['tables']) - set(p2['tables'])
print('tables lost from later snapshot:', missing)"
```

A non-empty `missing` set means the chain is broken between those two
snapshots. The author needs to rebase + regenerate; you can work around it
locally by hand-editing the later snapshot to re-add the missing entries.

### `pnpm payload migrate` is per-migration atomic, NOT chain atomic

Each migration runs in its own transaction (Postgres + Drizzle handle this).
If migration #5 fails:

- Migrations 1–4 stay committed
- Migration #5 fully rolls back
- The chain is half-applied

Use the template-DB snapshot mechanism above to roll back the whole batch.

### `psql -f file.sql` without `--single-transaction` commits each statement

If you extract SQL from a generated migration and apply it directly via psql
to test in isolation, an error mid-file leaves prior statements committed —
leaving the DB in a hybrid state. Always wrap:

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test \
  -v ON_ERROR_STOP=1 --single-transaction -f /tmp/migration.sql
```

`payload migrate` does this correctly. The risk is only when bypassing it.

### Verify data, not just exit code

Re-run your before-capture queries against the post-migration state. Compare:

```bash
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test -c \
  "SELECT 'camp_templates' AS t, count(*) FROM camp_templates ..." > /tmp/after-counts.txt
diff /tmp/before-counts.txt /tmp/after-counts.txt
```

For renamed tables: also verify the same row IDs / primary keys / unique
identifiers exist post-rename (data preservation, not just "non-zero rows").

## With the snapshot-patching tool

### Generated schema must be fresh

The tool reads `src/generated/payload-generated-schema.ts` as its "current
schema" input. It bails loud if any source under `src/collections`, `src/blocks`,
`src/globals`, `src/fields`, or `src/payload.config.ts` is newer.

```bash
pnpm generate:payload-db-schema   # or pnpm generate:all
```

### Override the prev snapshot when the chain is broken

When the latest committed `.json` snapshot doesn't reflect what's actually in
the DB at migration runtime (parallel-PR breakage), build a synthetic prev by
patching the latest snapshot with anything that's missing:

```python
import json, copy
review  = json.load(open('src/migrations/<latest>.json'))
missing = json.load(open('src/migrations/<earlier-with-content>.json'))

# Restore a missing table
review['tables']['public.api_keys'] = copy.deepcopy(
    missing['tables']['public.api_keys']
)

# Restore missing columns on a surviving table
plr = review['tables']['public.payload_locked_documents_rels']
plr['columns']['api_keys_id'] = copy.deepcopy(
    missing['tables']['public.payload_locked_documents_rels']['columns']['api_keys_id']
)

json.dump(review, open('/tmp/repaired-prev.json', 'w'), indent=2)
```

Pass to both `plan` and `generate`:

```bash
pnpm payload run scripts/migration.ts -- plan \
  --out=/tmp/plan-skeleton.json --prev=/tmp/repaired-prev.json
pnpm payload run scripts/migration.ts -- create \
  --plan=/tmp/plan.json --name=<name> --prev=/tmp/repaired-prev.json
```

### Read the plan skeleton, do not skim

The `_pending` section lists everything drizzle considers ambiguous. For
renames, pair entries from `deleted` with entries from `added`. Both lists are
alphabetically sorted, so pairings often line up visually:

```
deleted:                                       added:
  public.campaign_pages_blocks_hero            public.camp_templates_blocks_hero
  public.campaign_pages_blocks_promo_card      public.camp_templates_blks_prm_card
  ...                                          ...
```

### Easy-to-miss renames worth checking explicitly

These categories cause CASCADE-induced data loss when treated as drops
instead of renames:

| Category | Where it shows up in `_pending` |
|---|---|
| Polymorphic FK columns on `*_rels` tables | `_pending.columns["public.<collection>_rels"]` and `payload_locked_documents_rels`, `reviews_rels`, `workflows_rels` |
| Shared block field renames across collections | `_pending.columns["public.<other_collection>_blocks_<block>_*"]` for sandbox / loyalty / marketing / etc. |
| Locale enum bumps (`_locales` → `enum__locales`) | `_pending.entities.enums.deleted` / `added` |
| Status / workflow enums on renamed collections | Same — must rename to preserve column type references by OID |

### Let validation guide the plan

If your plan is incomplete, `generate` exits 1 with a clear list of what
drizzle would still prompt about. Common after a first pass:

```
columns in public.sandbox_pages_blocks_cta_button: 1 added + 1 deleted left after patching —
  drizzle will prompt unless resolved via plan.columnRenames.
  added:   cta_text
  deleted: label
```

Add the missing entries to the plan and re-run. The tool's structural schema
catches field-name typos and wrong types up front; the `patchPrev`
diagnostics catch entity-name typos with "did you mean" hints.

### Iteration cleanup

Each `generate` run creates `.ts + .json + .plan.json` files and updates
`src/migrations/index.ts`. To re-run cleanly:

```bash
rm -f src/migrations/<ts>_<name>.*
git restore src/migrations/index.ts
```

### End-to-end test from snapshot

```bash
# Restore DB to snapshot state
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "DROP DATABASE cncms_db_test"
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "CREATE DATABASE cncms_db_test TEMPLATE cncms_db_test_snap"

# Apply via payload migrate (correct transaction handling + records the run)
pnpm payload migrate
```

## Quick diagnostic queries

```bash
# What migrations are recorded as applied
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test \
  -c "SELECT name FROM payload_migrations ORDER BY id"

# Does this enum / table exist?
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test \
  -c "\dT public.enum_X" -c "\d public.table_X"

# Polymorphic FK columns post-migration (verify renames vs drops)
docker exec cncms-postgres-1 psql -U shared_pg_user -d cncms_db_test -c "
  SELECT table_name, column_name FROM information_schema.columns
  WHERE table_name IN ('reviews_rels','workflows_rels','payload_locked_documents_rels')
    AND column_name LIKE '%_id'
  ORDER BY table_name, column_name"

# Schema diff between two snapshots (chain integrity check)
python3 -c "
import json
p1 = json.load(open('src/migrations/<earlier>.json'))
p2 = json.load(open('src/migrations/<later>.json'))
print('tables in p1 but not p2:', set(p1['tables']) - set(p2['tables']))
print('tables in p2 but not p1:', set(p2['tables']) - set(p1['tables']))"
```

## When to use which approach

| Scenario | Without tool | With tool |
|---|---|---|
| Add new collection / new field / new index | `pnpm migration:create` is fine | overkill |
| Rename collection slug | hangs on prompts, or destructive output | use the tool |
| Shared block field rename across N collections | hangs on N prompts, easy to mis-answer | use the tool |
| Block restructure (add + remove fields) | destructive on data | use the tool (drop + add via plan) |
| Pure data migration (seed, backfill) | write raw SQL by hand | not applicable |
| Replace a destructive migration with a safe one | hand-edit a 4000-line file | regenerate via plan |
| First-time debug of a deployed-env failure | reproduce + read SQL by hand | tool's diagnostics + plan are easier to audit |
