/**
 * Migration with explicit intent
 *
 * Drizzle's `migrate:create` infers DDL from a snapshot diff and treats every
 * missing-from-new as DROP, every new as CREATE. The only way to say "this
 * old thing became that new thing" is to answer 100s of TTY prompts; the
 * output is 1000s of lines of SQL nobody can audit.
 *
 * This tool replaces the prompts with a plan JSON. For each old/new pair the
 * diff would otherwise drop-then-create, the author states the intent —
 * `rename`, `drop`, or `columnRename` — and the script applies it.
 *
 * Three roles:
 *   1. Script   — mechanics. Same plan + same input → same SQL.
 *   2. Agent    — semantics. Writes the plan: pairings and intents.
 *   3. Reviewer — intent.    Audits the plan (small), trusts the SQL (mechanical).
 *
 * How it works (snapshot-patching, no prompts triggered):
 *
 *   1. Load prev snapshot from src/migrations/<latest>.json
 *      (or --prev=<file> override).
 *   2. Generate cur snapshot by booting Payload with disableDBConnect=true
 *      and serializing its runtime drizzle schema (payload.db.schema) via
 *      drizzle-kit's generateDrizzleJson(). This is the *runtime* schema —
 *      the same object Payload uses for queries and that `migrate:create`
 *      diffs against. Importing src/generated/payload-generated-schema.ts
 *      directly would be a different schema (different code path in
 *      Payload, hardcoded different names for some enums) — sourcing from
 *      there leads to migrations that fight the runtime. The boot costs
 *      ~100ms; no DB connection, no pushSchema, no prompts.
 *   3. Patch prev per the plan so drizzle's diff finds no unresolved overlaps.
 *   4. Call generateMigration(patched, cur). Drizzle's internal
 *      promptNamedConflict early-returns when missingItems or newItems is
 *      empty, so no prompts fire.
 *   5. Prepend our ALTER...RENAME / DROP CASCADE SQL for the changes
 *      patching erased from the diff.
 *   6. Wrap with Payload's getMigrationTemplate, write .ts + .json (next to
 *      each other in src/migrations/) + .plan.json (under src/migrations/
 *      plans/ — out of the way of Payload's flat snapshot scan), and update
 *      src/migrations/index.ts via writeMigrationIndex.
 *
 * Workflow — three steps, `plan → edit → create`:
 *   1. `plan` writes a skeleton with a `_pending` section listing what's
 *      diff-ambiguous (the things drizzle would otherwise prompt about).
 *   2. Author (human or agent) edits the plan: move entries from `_pending`
 *      into `renames` / `drops` / `columnRenames` with explicit intent.
 *   3. `create` validates the plan is complete (nothing ambiguous remains
 *      that would hang drizzle on a prompt), then writes the migration.
 *      Same role as `payload migrate:create` — replaces it for our flow.
 *
 * Plus two one-shot diagnostic modes:
 *
 *   `drift`    — boots Payload and structurally diffs the latest committed
 *                .json snapshot against runtime code. Catches "edited a
 *                collection and forgot to regenerate". Exits 0 clean, 1 if
 *                anything changed.
 *
 *   `drift-db` — introspects the live DB at DATABASE_URL and diffs it
 *                against the latest committed .json snapshot. Catches
 *                migrations whose .ts script never applied what their .json
 *                claims — the snapshot says a column exists but the DB
 *                doesn't have it, so neither `migration:create` nor `drift`
 *                can detect the gap (both treat the snapshot as truth).
 *                Exits 0 clean, 1 if anything diverges.
 *
 * Both modes use the entity/column/enum-value diff from buildPlanSkeleton;
 * no drizzle-kit diff, no resolvers, no prompts.
 *
 * `pnpm payload migrate` then applies the resulting migration to the DB —
 * that's the conventional "apply to state" step, separate from generating
 * the file. We deliberately don't reuse the word `apply` here.
 *
 * Usage (via Payload's TS runner; `--` separator forwards flags past payload):
 *   pnpm payload run scripts/migration.ts -- plan     --out=<plan>.json [--prev=<snapshot>.json]
 *   pnpm payload run scripts/migration.ts -- create   <name> [--plan=<plan>.json] [--prev=<snapshot>.json]
 *   pnpm payload run scripts/migration.ts -- drift    [--prev=<snapshot>.json]
 *   pnpm payload run scripts/migration.ts -- drift-db [--prev=<snapshot>.json]
 *
 * `create` accepts the migration name positionally or via `--name=`. If
 * `--plan` is omitted, the diff must be pure-additive (only new entities /
 * columns / values, no deletes). Any delete in the diff is either a rename
 * or a destructive drop — both need a plan to declare intent. The error
 * lists what's pending and the exact next command to run.
 */

import fs from 'node:fs'
import path from 'node:path'
import { createRequire } from 'node:module'
import { fileURLToPath } from 'node:url'

import prettier from 'prettier'
import { writeMigrationIndex } from 'payload'

import { type DrizzleSnapshot, EMPTY_SNAPSHOT, loadPrevSnapshot } from './migration_utils/snapshot'
import {
  type Plan,
  type PlanIssue,
  buildPlanSkeleton,
  patchPrev,
  validatePatched,
} from './migration_utils/plan'
import { PlanSchema } from './migration_utils/plan-schema'
import {
  emitColumnDropSql,
  emitDropSql,
  emitEnumValueDropSql,
  emitEnumValueRenameSql,
  emitRenameSql,
  formatTimestamp,
  getMigrationTemplate,
} from './migration_utils/emit'
import { loadRuntimeSchema } from './migration_utils/runtime-schema'
import { introspectDb } from './migration_utils/db-introspect'

const require = createRequire(import.meta.url)
const drizzleKit = require('drizzle-kit/api') as {
  generateMigration: (prev: DrizzleSnapshot, cur: DrizzleSnapshot) => Promise<string[]>
}

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const PROJECT_ROOT = path.resolve(__dirname, '..')
const MIGRATIONS_DIR = path.join(PROJECT_ROOT, 'src/migrations')
const PACKAGE_NAME = '@payloadcms/db-postgres'

function reportPlanIssues(issues: PlanIssue[]): void {
  if (issues.length === 0) return
  const errors = issues.filter((i) => i.severity === 'error')
  const warnings = issues.filter((i) => i.severity === 'warning')
  console.error('\nPlan issues:')
  for (const i of issues) {
    const tag = i.severity === 'error' ? 'ERROR' : 'WARN '
    const suggest = i.suggestion ? `  (did you mean "${i.suggestion}"?)` : ''
    console.error(`  ${tag}  ${i.location}: ${i.message}${suggest}`)
  }
  console.error(
    `\n  ${errors.length} error${errors.length === 1 ? '' : 's'}, ${warnings.length} warning${warnings.length === 1 ? '' : 's'}.`,
  )
}

// Same pattern as src/federation/scripts/generate-payload-native-resolvers.ts.
async function writeFormattedFile(filePath: string, content: string): Promise<void> {
  const prettierConfig = (await prettier.resolveConfig(filePath)) ?? {}
  const formatted = await prettier.format(content, {
    ...prettierConfig,
    filepath: filePath,
  })
  fs.writeFileSync(filePath, formatted)
}

function parseFlags(argv: string[]): Record<string, string> {
  const out: Record<string, string> = {}
  for (const arg of argv) {
    if (!arg.startsWith('--')) continue
    const eq = arg.indexOf('=')
    if (eq === -1) out[arg.slice(2)] = 'true'
    else out[arg.slice(2, eq)] = arg.slice(eq + 1)
  }
  return out
}

async function runPlan(args: Record<string, string>): Promise<void> {
  if (!args.out) throw new Error('plan: --out is required')
  console.error('[migration] booting Payload to read runtime schema...')
  const cur = await loadRuntimeSchema()
  const { snap: prev, sourceFile } = loadPrevSnapshot(MIGRATIONS_DIR, EMPTY_SNAPSHOT, args.prev)
  console.error(
    `[migration] prev=${sourceFile} (tables=${Object.keys(prev.tables ?? {}).length}); cur tables=${Object.keys(cur.tables ?? {}).length}`,
  )

  const plan = buildPlanSkeleton(prev, cur)
  fs.writeFileSync(args.out, JSON.stringify(plan, null, 2))

  const entityPending = plan._pending?.entities ?? {}
  const colPending = plan._pending?.columns ?? {}
  console.log(`Wrote plan skeleton: ${args.out}`)
  for (const [kind, lists] of Object.entries(entityPending)) {
    console.log(`  ${kind}: ${lists.deleted.length} deleted, ${lists.added.length} added`)
  }
  console.log(`  column-rename candidates: ${Object.keys(colPending).length} table(s)`)
  for (const [table, lists] of Object.entries(colPending).slice(0, 10)) {
    console.log(`    ${table}: -${lists.deleted.join(',')} +${lists.added.join(',')}`)
  }
}

async function runCreate(args: Record<string, string>, positional: string[]): Promise<void> {
  const name = args.name ?? positional[0]
  if (!name) throw new Error('create: a migration name is required (positional or --name)')

  console.error('[migration] booting Payload to read runtime schema...')
  const cur = await loadRuntimeSchema()
  const { snap: prev, sourceFile } = loadPrevSnapshot(MIGRATIONS_DIR, EMPTY_SNAPSHOT, args.prev)
  console.error(`[migration] prev=${sourceFile ?? '(empty)'}`)

  let plan: Plan
  if (args.plan) {
    const raw = JSON.parse(fs.readFileSync(args.plan, 'utf-8'))
    const parsed = PlanSchema.safeParse(raw)
    if (!parsed.success) {
      console.error('\nPlan is structurally invalid:')
      for (const issue of parsed.error.issues) {
        const where = issue.path.length ? issue.path.join('.') : '(root)'
        console.error(`  ${where}: ${issue.message}`)
      }
      console.error(
        '\nFix the structural errors above (likely a typo in a field name or wrong nesting), then re-run.',
      )
      process.exit(1)
    }
    plan = parsed.data as Plan
  } else {
    // No plan given. Auto-detect: if the diff is pure-additive (no entity,
    // column, or enum-value deletes), the migration is safe to generate
    // without explicit intent. Anything with deletes — pure drops OR rename
    // ambiguity — requires a plan so the author declares what to do.
    const skeleton = buildPlanSkeleton(prev, cur)
    const pending = skeleton._pending ?? {}
    const hasDeletes =
      Object.values(pending.entities ?? {}).some((b) => b.deleted.length > 0) ||
      Object.values(pending.columns ?? {}).some((b) => b.deleted.length > 0) ||
      Object.values(pending.enumValues ?? {}).some((b) => b.deleted.length > 0)
    if (hasDeletes) {
      console.error('\nThe diff contains entities, columns, or enum values that would be removed.')
      console.error(
        'These need explicit intent — either a rename (declaring what the entity became)',
      )
      console.error('or an explicit drop (declaring that the data is going away). Without that,')
      console.error('drizzle would silently emit destructive DROP CASCADE SQL.\n')
      console.error('What the diff sees:\n')
      for (const [kind, b] of Object.entries(pending.entities ?? {})) {
        if (b.deleted.length === 0 && b.added.length === 0) continue
        console.error(`  ${kind}:`)
        for (const n of b.deleted) console.error(`    - ${n}    (removed in source)`)
        for (const n of b.added) console.error(`    + ${n}    (new in source)`)
      }
      for (const [table, b] of Object.entries(pending.columns ?? {})) {
        if (b.deleted.length === 0 && b.added.length === 0) continue
        console.error(`  columns in ${table}:`)
        for (const n of b.deleted) console.error(`    - ${n}    (removed)`)
        for (const n of b.added) console.error(`    + ${n}    (new)`)
      }
      for (const [enumName, b] of Object.entries(pending.enumValues ?? {})) {
        if (b.deleted.length === 0 && b.added.length === 0) continue
        console.error(`  values in ${enumName}:`)
        for (const v of b.deleted) console.error(`    - '${v}'    (removed)`)
        for (const v of b.added) console.error(`    + '${v}'    (new)`)
      }
      console.error('\nWrite a plan to declare intent, then re-run with --plan:\n')
      console.error('  # 1. Write a plan skeleton with the pending diffs')
      console.error('  pnpm payload run scripts/migration.ts -- plan --out=/tmp/plan.json\n')
      console.error('  # 2. Edit /tmp/plan.json — move each pending entry into:')
      console.error('  #      renames.<kind>          if the entity was renamed')
      console.error('  #      drops.<kind>            if it really should be removed')
      console.error('  #      columnRenames           for column-level renames')
      console.error('  #      renames/drops.enumValues for enum value changes\n')
      console.error('  # 3. Re-run create with the plan')
      console.error(
        `  pnpm payload run scripts/migration.ts -- create --plan=/tmp/plan.json ${name}`,
      )
      console.error('\nSee docs/cms_docs/migration-tool.md for the plan reference.')
      process.exit(1)
    }
    plan = { version: 1, renames: {}, drops: {} }
  }

  const { patched, issues } = patchPrev(prev, plan, cur)
  reportPlanIssues(issues)
  // Treat any error-severity plan issue as a hard fail — these always mean
  // the plan refers to entities that don't exist and the rename/drop would
  // be silently dropped.
  if (issues.some((i) => i.severity === 'error')) {
    console.error(
      '\nPlan references entities that do not exist. Fix the typos above (check the "did you mean" hints) and re-run.',
    )
    process.exit(1)
  }
  const validationErrors = validatePatched(patched, cur)
  if (validationErrors.length > 0) {
    console.error('Plan is incomplete — drizzle would still prompt for the following:')
    for (const e of validationErrors) console.error('  ' + e)
    console.error(
      '\nResolve each by adding entries to plan.renames / drops / columnRenames, then re-run.',
    )
    process.exit(1)
  }

  // Defense: validatePatched above should have caught anything ambiguous,
  // but if it missed a case drizzle's resolver would prompt on (hanji
  // readline). Closing stdin turns the hang into an abort — drizzle hits
  // EOF, prints "ERROR", and process.exit(1)s before we can wrap the
  // failure. The breadcrumb below is what the user sees right before that
  // exit, so they know what to attach to a bug report.
  console.error(
    '[migration] running drizzle diff; if this aborts with "ERROR" right after, ' +
      'validatePatched has a gap — file a bug with the prev/cur snapshots',
  )
  if (process.stdin.isTTY) process.stdin.destroy()
  console.error('[migration] generating up SQL from drizzle...')
  const upStatements = await drizzleKit.generateMigration(patched, cur)
  console.error('[migration] generating down SQL from drizzle...')
  const downStatements = await drizzleKit.generateMigration(cur, patched)
  const renames = emitRenameSql(plan, prev, cur)
  const columnDrops = emitColumnDropSql(plan)
  const enumValueRenames = emitEnumValueRenameSql(plan)
  const enumValueDrops = emitEnumValueDropSql(plan, prev, cur)
  const drops = emitDropSql(plan)

  const before = (plan.dataMigrations ?? []).filter((d) => d.phase === 'before').map((d) => d.sql)
  const after = (plan.dataMigrations ?? []).filter((d) => d.phase === 'after').map((d) => d.sql)

  const totalOps =
    upStatements.length +
    downStatements.length +
    renames.up.length +
    columnDrops.up.length +
    enumValueRenames.up.length +
    enumValueDrops.up.length +
    drops.length +
    before.length +
    after.length
  if (totalOps === 0) {
    console.log('No changes — snapshot already matches runtime schema. Nothing written.')
    return
  }

  // Up ordering matters: column drops first (frees references that the EMC
  // step would otherwise refuse to drop), then enum-value rewrites in place,
  // then enum-value EMC, then entity drops, then drizzle's auto-emitted diff.
  const upSql = [
    ...renames.up,
    ...columnDrops.up,
    ...enumValueRenames.up,
    ...enumValueDrops.up,
    ...drops,
    ...before,
    ...upStatements,
    ...after,
  ].join('\n')
  const downSql = [
    ...downStatements,
    ...enumValueDrops.down,
    ...enumValueRenames.down,
    ...columnDrops.down,
    ...renames.down,
  ].join('\n')

  const ts = formatTimestamp(new Date())
  const safeName = name.replace(/\W/g, '_')
  const filename = `${ts}_${safeName}`
  const tsPath = path.join(MIGRATIONS_DIR, `${filename}.ts`)
  const jsonPath = path.join(MIGRATIONS_DIR, `${filename}.json`)
  // Plan files live under src/migrations/plans/ rather than next to the
  // .ts/.json migration files. Payload's migrate:create scans the
  // migrations directory with `endsWith('.json')` to find the latest
  // snapshot, so a `.plan.json` next to the migration would shadow the
  // real snapshot (alphabetic sort puts `.plan.json` after `.json`). The
  // subdirectory is invisible to that flat scan.
  const plansDir = path.join(MIGRATIONS_DIR, 'plans')
  if (!fs.existsSync(plansDir)) fs.mkdirSync(plansDir, { recursive: true })
  const planOutPath = path.join(plansDir, `${filename}.plan.json`)

  const fileBody = getMigrationTemplate({
    upSQL: 'await db.execute(sql`\n' + upSql + '\n`)',
    downSQL: 'await db.execute(sql`\n' + downSql + '\n`)',
    packageName: PACKAGE_NAME,
  })

  await writeFormattedFile(tsPath, fileBody)
  fs.writeFileSync(jsonPath, JSON.stringify(cur, null, 2))
  // Copy the plan alongside, stripped of `_pending` since those have been resolved.
  const planForRecord: Plan = { ...plan }
  delete planForRecord._pending
  fs.writeFileSync(planOutPath, JSON.stringify(planForRecord, null, 2))

  writeMigrationIndex({ migrationsDir: MIGRATIONS_DIR })

  console.log(`Wrote: ${tsPath}`)
  console.log(`Wrote: ${jsonPath}`)
  console.log(`Wrote: ${planOutPath}`)
  console.log(`Updated: ${path.join(MIGRATIONS_DIR, 'index.ts')}`)
}

async function runDrift(args: Record<string, string>): Promise<void> {
  console.error('[migration] booting Payload to read runtime schema...')
  const cur = await loadRuntimeSchema()
  const { snap: prev, sourceFile } = loadPrevSnapshot(MIGRATIONS_DIR, EMPTY_SNAPSHOT, args.prev)
  console.error(`[migration] prev=${sourceFile ?? '(empty)'}`)

  // buildPlanSkeleton already populates _pending with exactly the diffs we
  // care about — entity-level adds/deletes, column-level adds/deletes,
  // enum-value adds/deletes. No drizzle-kit diff, no resolvers, no prompts.
  const plan = buildPlanSkeleton(prev, cur)
  const entityPending = plan._pending?.entities ?? {}
  const colPending = plan._pending?.columns ?? {}
  const enumValPending = plan._pending?.enumValues ?? {}

  const hasEntityDrift = Object.values(entityPending).some(
    (b) => b.added.length > 0 || b.deleted.length > 0,
  )
  const hasColumnDrift = Object.values(colPending).some(
    (b) => b.added.length > 0 || b.deleted.length > 0,
  )
  const hasEnumValueDrift = Object.values(enumValPending).some(
    (b) => b.added.length > 0 || b.deleted.length > 0,
  )

  if (!hasEntityDrift && !hasColumnDrift && !hasEnumValueDrift) {
    console.log('No drift — snapshot matches runtime schema.')
    return
  }

  console.log('\nDrift detected:')
  for (const [kind, b] of Object.entries(entityPending)) {
    if (b.added.length === 0 && b.deleted.length === 0) continue
    console.log(`\n  ${kind}:`)
    for (const n of b.deleted) console.log(`    - ${n}`)
    for (const n of b.added) console.log(`    + ${n}`)
  }
  for (const [table, b] of Object.entries(colPending)) {
    if (b.added.length === 0 && b.deleted.length === 0) continue
    console.log(`\n  columns in ${table}:`)
    for (const n of b.deleted) console.log(`    - ${n}`)
    for (const n of b.added) console.log(`    + ${n}`)
  }
  for (const [enumName, b] of Object.entries(enumValPending)) {
    if (b.added.length === 0 && b.deleted.length === 0) continue
    console.log(`\n  values in ${enumName}:`)
    for (const v of b.deleted) console.log(`    - '${v}'`)
    for (const v of b.added) console.log(`    + '${v}'`)
  }
  console.log(
    '\nNext step: run `pnpm payload run scripts/migration.ts -- plan --out=<plan>.json`,\n' +
      'fill in the plan with intent (renames/drops/columnRenames/enumValues), then generate.',
  )
  process.exit(1)
}

async function runDriftDb(args: Record<string, string>): Promise<void> {
  const url = process.env.DATABASE_URL
  if (!url) throw new Error('drift-db: DATABASE_URL is required')
  console.error('[migration] introspecting DB schema from DATABASE_URL...')
  const dbSnap = await introspectDb(url)
  const { snap: prev, sourceFile } = loadPrevSnapshot(MIGRATIONS_DIR, EMPTY_SNAPSHOT, args.prev)
  console.error(`[migration] snapshot=${sourceFile ?? '(empty)'}`)

  // Reuse buildPlanSkeleton with prev=committed snapshot, cur=DB. The
  // resulting diff has flipped semantics from `drift` (which uses runtime
  // code as cur):
  //   `deleted` = present in snapshot, missing from DB. Dangerous — means
  //               a prior migration's .ts didn't apply what its .json
  //               claims. The bug class this command exists to catch.
  //   `added`   = present in DB, missing from snapshot. Usually dev push
  //               artifacts on local clones; in deployed envs it's almost
  //               always Payload-internal tables we don't manage.
  const plan = buildPlanSkeleton(prev, dbSnap)
  const entityPending = plan._pending?.entities ?? {}
  const colPending = plan._pending?.columns ?? {}
  const enumValPending = plan._pending?.enumValues ?? {}

  const has = (b: { added: string[]; deleted: string[] }): boolean =>
    b.added.length > 0 || b.deleted.length > 0
  const hasAny =
    Object.values(entityPending).some(has) ||
    Object.values(colPending).some(has) ||
    Object.values(enumValPending).some(has)

  if (!hasAny) {
    console.log('No drift — DB schema matches snapshot.')
    return
  }

  let printedMissing = false
  const printMissingHeader = (): void => {
    if (printedMissing) return
    console.log('\nMissing from DB (snapshot claims they exist):')
    printedMissing = true
  }
  for (const [kind, b] of Object.entries(entityPending)) {
    if (b.deleted.length === 0) continue
    printMissingHeader()
    console.log(`  ${kind}:`)
    for (const n of b.deleted) console.log(`    - ${n}`)
  }
  for (const [table, b] of Object.entries(colPending)) {
    if (b.deleted.length === 0) continue
    printMissingHeader()
    console.log(`  columns in ${table}:`)
    for (const c of b.deleted) console.log(`    - ${c}`)
  }
  for (const [enumName, b] of Object.entries(enumValPending)) {
    if (b.deleted.length === 0) continue
    printMissingHeader()
    console.log(`  values in ${enumName}:`)
    for (const v of b.deleted) console.log(`    - '${v}'`)
  }

  let printedExtra = false
  const printExtraHeader = (): void => {
    if (printedExtra) return
    console.log(`\nExtra in DB (snapshot doesn't list them; usually dev-push or Payload-internal):`)
    printedExtra = true
  }
  for (const [kind, b] of Object.entries(entityPending)) {
    if (b.added.length === 0) continue
    printExtraHeader()
    console.log(`  ${kind}:`)
    for (const n of b.added) console.log(`    + ${n}`)
  }
  for (const [table, b] of Object.entries(colPending)) {
    if (b.added.length === 0) continue
    printExtraHeader()
    console.log(`  columns in ${table}:`)
    for (const c of b.added) console.log(`    + ${c}`)
  }
  for (const [enumName, b] of Object.entries(enumValPending)) {
    if (b.added.length === 0) continue
    printExtraHeader()
    console.log(`  values in ${enumName}:`)
    for (const v of b.added) console.log(`    + '${v}'`)
  }

  process.exit(1)
}

// Top-level await — `payload run` uses ESM and the wrapper exits when the
// module finishes. Wrapping in `void main()` would race the async work.
const args = parseFlags(process.argv.slice(2))
const cmd = process.argv[2]
const positional = process.argv.slice(3).filter((a) => !a.startsWith('--'))
try {
  if (cmd === 'plan') {
    await runPlan(args)
  } else if (cmd === 'create') {
    await runCreate(args, positional)
  } else if (cmd === 'drift') {
    await runDrift(args)
  } else if (cmd === 'drift-db') {
    await runDriftDb(args)
  } else {
    console.error(
      'Usage:\n' +
        '  pnpm payload run scripts/migration.ts -- plan     --out=<plan>.json [--prev=<snapshot>]\n' +
        '  pnpm payload run scripts/migration.ts -- create   <name> [--plan=<plan>.json] [--prev=<snapshot>]\n' +
        '  pnpm payload run scripts/migration.ts -- drift    [--prev=<snapshot>]\n' +
        '  pnpm payload run scripts/migration.ts -- drift-db [--prev=<snapshot>]\n' +
        '\nWithout --plan, create requires the diff to be pure-additive. If the diff\n' +
        'contains drops or rename candidates, create refuses and points at plan.\n' +
        '\ndrift compares snapshot vs runtime code (catches "forgot to regenerate").\n' +
        'drift-db compares snapshot vs the live DB at DATABASE_URL (catches\n' +
        'migrations whose .ts script never applied what their .json claims).',
    )
    process.exit(1)
  }
  process.exit(0)
} catch (err) {
  console.error('[migration] FAILED:', err instanceof Error ? err.message : String(err))
  if (err instanceof Error && err.stack) console.error(err.stack)
  process.exit(1)
}
