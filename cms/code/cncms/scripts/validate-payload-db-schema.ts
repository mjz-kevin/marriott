// Validate the generated Payload Drizzle schema for Postgres-incompatible
// identifiers. Run after `payload generate:db-schema`; exits non-zero on any
// violation.
//
// Checks:
//   - length <= 63 chars (Postgres NAMEDATALEN-1) for: tables, columns,
//     indexes, unique indexes, enum types, foreign keys, enum labels.
//     (over-limit -> silent truncation -> name collisions in migrate / push)
//   - enum labels are valid identifiers: /^[A-Za-z_][A-Za-z0-9_]*$/
//     (Postgres + GraphQL + JavaScript intersection; no hyphens, no leading
//     digit, no punctuation -> else the SDL-first subgraph can't serialize the
//     value, e.g. `Enum "X" cannot represent value: "fine-print"`)
//
// Note: schema names, database names, function names, and custom operator
// names are also bound by the same length limit, but this Drizzle schema file
// does not declare any of them — they would only appear in raw migration SQL.

import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

// ─── Constants ───────────────────────────────────────────────────────────────

const SCHEMA_PATH = resolve(process.cwd(), 'src/generated/payload-generated-schema.ts')
const PG_IDENT_LIMIT = 63

// ─── Patterns ────────────────────────────────────────────────────────────────
// All source-scanning regexes, declared together. The "literal-arg" patterns
// each use the `g` flag and capture the identifier in group 1; `matchAll`
// copies the regex internally, so sharing these module-level consts is safe.

// `pgTable('<name>', ...)`
const PG_TABLE = /pgTable\(\s*['"]([^'"]+)['"]/g
// Column declarations follow `<key>: <typeFn>('<db_col>')`. Anchoring to the
// start of an indented line avoids false-positives on chained calls like
// `.default('File')` or constraint args like `onDelete('cascade')`.
const DB_COLUMN = /^\s+\w+:\s*\w+\(\s*['"]([^'"]+)['"]/gm
// `index('<name>')`. Lookbehind prevents matching inside `uniqueIndex(`.
const INDEX = /(?<![A-Za-z_$])index\(\s*['"]([^'"]+)['"]/g
// `uniqueIndex('<name>')`
const UNIQUE_INDEX = /(?<![A-Za-z_$])uniqueIndex\(\s*['"]([^'"]+)['"]/g
// `pgEnum('<name>', ...)`
const PG_ENUM = /pgEnum\(\s*['"]([^'"]+)['"]/g
// `foreignKey({ ... name: '<name>' ... })`. Generated foreignKey objects never
// contain nested braces, so `[^}]*` safely scopes the lookup to one block.
const FOREIGN_KEY = /foreignKey\(\{[^}]*name:\s*['"]([^'"]+)['"]/g
// Whole `pgEnum('<name>', [<labels>])` block; group 1 is the label-array body.
const PG_ENUM_BLOCK = /pgEnum\(\s*['"][^'"]+['"]\s*,\s*\[([\s\S]*?)\]/g
// A single quoted label inside a pgEnum label array.
const ENUM_LABEL = /['"]([^'"]+)['"]/g
// Valid identifier across Postgres, GraphQL, and JavaScript: a leading letter
// or underscore, then alphanumerics/underscores. Enum values must match this —
// a value like "fine-print" is a legal Postgres label but an invalid GraphQL
// enum value name, so the SDL-first subgraph sanitizes the name to "fine_print"
// and then can't serialize the raw value (`Enum "X" cannot represent value:
// "fine-print"` at query time).
const VALID_IDENTIFIER = /^[A-Za-z_][A-Za-z0-9_]*$/

// Enum labels defined by a dependency rather than our own config, so we can't
// rename them. `cleanup-payload-auditor-log` is the payload-auditor plugin's
// job task slug; it lives only in the internal payload_jobs enum and is never
// exposed in the public subgraph, so it can't trigger the serialization bug.
const ALLOWED_NON_IDENTIFIER = new Set(['cleanup-payload-auditor-log'])

// ─── Rules ─────────────────────────────────────────────────────────────────
// Each rule is a function `(src) => Match[]`. Most rules are one-liners that
// pull a string-literal capture group out of a Drizzle call; one rule needs
// nested matching to walk the labels inside a `pgEnum(..., [...])` array.

type Match = { kind: string; name: string; line: number }
type Rule = (src: string) => Match[]

// Convert a single-capture-group regex into a rule.
const literalArg =
  (kind: string, regex: RegExp): Rule =>
  (src) =>
    [...src.matchAll(regex)].map((m) => ({ kind, name: m[1], line: lineAt(src, m.index ?? 0) }))

// Walk every `pgEnum(name, [labels...])` block and emit one match per label.
// Labels are the in-array string literals; we report each label's own line so
// the offender is locatable in long enum arrays.
const enumLabels: Rule = (src) => {
  const out: Match[] = []
  for (const block of src.matchAll(PG_ENUM_BLOCK)) {
    const arrayStart = (block.index ?? 0) + block[0].indexOf('[') + 1
    for (const label of block[1].matchAll(ENUM_LABEL)) {
      out.push({
        kind: 'enumLabel',
        name: label[1],
        line: lineAt(src, arrayStart + (label.index ?? 0)),
      })
    }
  }
  return out
}

const RULES: Rule[] = [
  literalArg('table', PG_TABLE),
  literalArg('column', DB_COLUMN),
  literalArg('index', INDEX),
  literalArg('uniqueIndex', UNIQUE_INDEX),
  literalArg('enum', PG_ENUM),
  literalArg('foreignKey', FOREIGN_KEY),
  enumLabels,
]

// ─── Validator ─────────────────────────────────────────────────────────────
// Read the schema file once, run every rule over it, check each match against
// both axes, then print and exit. The file lives in the repo so we read it as
// plain text rather than importing it — this stays framework-free.

const src = readFileSync(SCHEMA_PATH, 'utf8')
const rel = SCHEMA_PATH.startsWith(process.cwd())
  ? SCHEMA_PATH.slice(process.cwd().length + 1)
  : SCHEMA_PATH

const allMatches = RULES.flatMap((rule) => rule(src))
const lengthViolations = allMatches.filter((m) => m.name.length > PG_IDENT_LIMIT)
const identifierViolations = allMatches.filter(
  (m) =>
    m.kind === 'enumLabel' && !VALID_IDENTIFIER.test(m.name) && !ALLOWED_NON_IDENTIFIER.has(m.name),
)

if (lengthViolations.length === 0 && identifierViolations.length === 0) {
  console.log(
    `✓ ${rel}: identifiers within Postgres ${PG_IDENT_LIMIT}-char limit; enum values are valid identifiers`,
  )
  process.exit(0)
}

if (lengthViolations.length > 0) {
  lengthViolations.sort((a, b) => b.name.length - a.name.length || a.kind.localeCompare(b.kind))
  console.error(
    `✗ ${lengthViolations.length} identifier(s) exceed the Postgres ${PG_IDENT_LIMIT}-char limit in ${rel}.`,
  )
  console.error(
    '  Postgres silently truncates these, causing rename/conflict errors during migration and dev schema push.\n',
  )
  for (const v of lengthViolations) {
    console.error(`  ${rel}:${v.line}  ${v.name.length} chars  ${v.kind}  ${v.name}`)
  }
  console.error(
    '\nFix by shortening the offending collection/block/field names, or set `dbName` overrides in Payload to emit shorter identifiers.\n',
  )
}

if (identifierViolations.length > 0) {
  identifierViolations.sort((a, b) => a.name.localeCompare(b.name))
  console.error(
    `✗ ${identifierViolations.length} enum value(s) are not valid identifiers in ${rel}.`,
  )
  console.error(
    `  Select/radio option values must match ${VALID_IDENTIFIER} so they are valid in Postgres, GraphQL, and JavaScript.`,
  )
  console.error(
    '  Hyphens and other punctuation break the SDL-first subgraph: graphql-js cannot serialize the raw value.\n',
  )
  for (const v of identifierViolations) {
    console.error(`  ${rel}:${v.line}  ${v.name}`)
  }
  console.error(
    '\nFix by renaming the option value in the field config (e.g. "fine-print" -> "finePrint"). Renaming an existing value also needs an enum-value migration.',
  )
}

process.exit(1)

// ─── Helpers ─────────────────────────────────────────────────────────────────

function lineAt(src: string, offset: number): number {
  let line = 1
  for (let i = 0; i < offset; i++) if (src.charCodeAt(i) === 10) line++
  return line
}
