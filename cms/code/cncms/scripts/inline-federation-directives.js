#!/usr/bin/env node
/**
 * Reads a federation subgraph SDL that uses `extend schema @link(...)` to
 * import federation directives, and writes a self-contained SDL.
 *
 * Modes:
 *   inline (default) — strip the @link block, keep @key/@shareable/etc.
 *                      usages, and inline the directive/scalar definitions
 *                      so vanilla GraphQL parsers accept the file.
 *   strip            — strip the @link block AND remove every federation
 *                      directive usage (@key, @shareable, @external, ...).
 *                      Produces a plain GraphQL schema with no federation
 *                      surface at all.
 *
 * Usage:
 *   node scripts/inline-federation-directives.js [--mode=inline|strip] [input] [output]
 *
 * Defaults:
 *   input  = src/federation/generated/subgraph.graphql
 *   output (inline) = src/federation/generated/subgraph.complete.graphql
 *   output (strip)  = src/federation/generated/subgraph.plain.graphql
 */

import { readFileSync, writeFileSync } from 'node:fs'
import { resolve } from 'node:path'

const DEFAULT_INPUT = 'src/federation/generated/subgraph.graphql'
const DEFAULT_OUTPUT_INLINE = 'src/federation/generated/subgraph.complete.graphql'
const DEFAULT_OUTPUT_STRIP = 'src/federation/generated/subgraph.plain.graphql'

// Minimal, self-contained definitions for the federation v2 directives we
// inline. Keep these aligned with the spec at
// https://specs.apollo.dev/federation/v2.9/.
const FEDERATION_DEFINITIONS = {
  scalars: {
    FieldSet: 'scalar FieldSet',
    _Any: 'scalar _Any',
  },
  directives: {
    '@key':
      'directive @key(fields: FieldSet!, resolvable: Boolean = true) repeatable on OBJECT | INTERFACE',
    '@shareable': 'directive @shareable repeatable on OBJECT | FIELD_DEFINITION',
    '@external': 'directive @external on OBJECT | FIELD_DEFINITION',
    '@requires': 'directive @requires(fields: FieldSet!) on FIELD_DEFINITION',
    '@provides': 'directive @provides(fields: FieldSet!) on FIELD_DEFINITION',
    '@override': 'directive @override(from: String!, label: String) on FIELD_DEFINITION',
    '@tag':
      'directive @tag(name: String!) repeatable on FIELD_DEFINITION | INTERFACE | OBJECT | UNION | ARGUMENT_DEFINITION | SCALAR | ENUM | ENUM_VALUE | INPUT_OBJECT | INPUT_FIELD_DEFINITION',
    '@inaccessible':
      'directive @inaccessible on FIELD_DEFINITION | OBJECT | INTERFACE | UNION | ARGUMENT_DEFINITION | SCALAR | ENUM | ENUM_VALUE | INPUT_OBJECT | INPUT_FIELD_DEFINITION',
    '@interfaceObject': 'directive @interfaceObject on OBJECT',
    '@composeDirective': 'directive @composeDirective(name: String!) repeatable on SCHEMA',
    '@authenticated':
      'directive @authenticated on FIELD_DEFINITION | OBJECT | INTERFACE | SCALAR | ENUM',
    '@requiresScopes':
      'directive @requiresScopes(scopes: [[String!]!]!) on FIELD_DEFINITION | OBJECT | INTERFACE | SCALAR | ENUM',
    '@policy':
      'directive @policy(policies: [[String!]!]!) on FIELD_DEFINITION | OBJECT | INTERFACE | SCALAR | ENUM',
  },
  // Directives whose argument signatures use FieldSet — we always include the
  // FieldSet scalar when any of these are imported.
  fieldSetDirectives: new Set(['@key', '@requires', '@provides']),
}

function parseLinkImports(sdl) {
  // Match `extend schema @link(url: "...", import: [...])` (and `schema @link`).
  const linkBlockRe =
    /(?:extend\s+)?schema\s*@link\s*\(([\s\S]*?)\)\s*(?:@link\s*\([\s\S]*?\)\s*)*\{?[\s\S]*?\}?/m
  const m = sdl.match(linkBlockRe)
  if (!m) return { imports: [], stripped: sdl }

  // Pull every `import: [...]` arg from any `@link(...)` directive on the
  // schema. There may be multiple @link directives stacked.
  const importsListRe = /import\s*:\s*\[([^\]]*)\]/g
  const imports = new Set()
  let im
  while ((im = importsListRe.exec(sdl)) !== null) {
    for (const raw of im[1].split(',')) {
      const t = raw.trim().replace(/^"(.*)"$/, '$1')
      if (t) imports.add(t)
    }
  }

  // Strip the entire `extend schema @link(...) ...` block, including any
  // chained @link directives. Match through the last closing paren of the
  // schema-level extension.
  const stripBlockRe = /(?:extend\s+)?schema(?:\s*@link\s*\([\s\S]*?\))+\s*(?:\{[\s\S]*?\})?\s*/m
  const stripped = sdl.replace(stripBlockRe, '').replace(/^\s+/, '')

  return { imports: [...imports], stripped }
}

function buildPrelude(imports) {
  const lines = []
  const usedDirectives = []
  let needsFieldSet = false

  for (const name of imports) {
    const def = FEDERATION_DEFINITIONS.directives[name]
    if (!def) {
      console.warn(`[inline-federation-directives] Unknown @link import: ${name} (skipping)`)
      continue
    }
    usedDirectives.push(def)
    if (FEDERATION_DEFINITIONS.fieldSetDirectives.has(name)) needsFieldSet = true
  }

  if (usedDirectives.length === 0) return ''

  lines.push('# --- Federation directive definitions (inlined) ---')
  if (needsFieldSet) lines.push(FEDERATION_DEFINITIONS.scalars.FieldSet)
  lines.push(...usedDirectives)
  lines.push('# --- End federation directive definitions ---', '')
  return lines.join('\n') + '\n'
}

function stripDirectiveUsages(sdl, directiveNames) {
  // Build a regex matching `@name(...)?` for any of the known federation
  // directives. Federation directive args don't contain nested parens, so
  // `\([^)]*\)` is safe.
  const escaped = directiveNames.map((n) => n.replace(/^@/, '')).join('|')
  const re = new RegExp(`@(?:${escaped})\\b(?:\\s*\\([^)]*\\))?`, 'g')
  let out = sdl.replace(re, '')

  // Tidy up: collapse whitespace-only lines that held nothing but a directive,
  // and trim trailing spaces on lines that had a directive followed by other
  // content.
  out = out
    .split('\n')
    .map((line) => line.replace(/[ \t]+$/, ''))
    .filter((line, i, arr) => {
      // Drop a blank line that sits between a type header and its `{` if it
      // was created by removing a multi-line directive.
      if (line !== '') return true
      const prev = arr[i - 1] ?? ''
      const next = arr[i + 1] ?? ''
      if (/^type\s+\w+/.test(prev) && next.trim().startsWith('{')) return false
      return true
    })
    .join('\n')

  // Collapse 3+ consecutive blank lines down to 2.
  out = out.replace(/\n{3,}/g, '\n\n')

  // Pull a `{` that ended up on its own line back onto the preceding type
  // header (left dangling when a multi-line directive between them was
  // removed). e.g. `type Foo\n{` → `type Foo {`.
  out = out.replace(
    /(^(?:type|extend\s+type|interface|extend\s+interface)\s+\w+[^\n{]*?)\n\{/gm,
    '$1 {',
  )
  return out
}

function parseArgs(argv) {
  const args = argv.slice(2)
  let mode = 'inline'
  const positional = []
  for (const a of args) {
    if (a === '--mode=strip' || a === '--strip') mode = 'strip'
    else if (a === '--mode=inline' || a === '--inline') mode = 'inline'
    else if (a.startsWith('--mode=')) {
      const v = a.slice('--mode='.length)
      if (v !== 'inline' && v !== 'strip') {
        console.error(`Unknown --mode value: ${v} (expected 'inline' or 'strip')`)
        process.exit(1)
      }
      mode = v
    } else if (a.startsWith('--')) {
      console.error(`Unknown flag: ${a}`)
      process.exit(1)
    } else {
      positional.push(a)
    }
  }
  return { mode, inArg: positional[0], outArg: positional[1] }
}

function main() {
  const { mode, inArg, outArg } = parseArgs(process.argv)
  const defaultOutput = mode === 'strip' ? DEFAULT_OUTPUT_STRIP : DEFAULT_OUTPUT_INLINE
  const input = resolve(process.cwd(), inArg ?? DEFAULT_INPUT)
  const output = resolve(process.cwd(), outArg ?? defaultOutput)

  const sdl = readFileSync(input, 'utf8')
  const { imports, stripped } = parseLinkImports(sdl)

  if (imports.length === 0) {
    console.warn(
      '[inline-federation-directives] No @link import list found — writing input unchanged.',
    )
  }

  let result
  if (mode === 'strip') {
    // Remove every federation directive usage we know about — both those
    // imported via @link in this schema and any others that might appear.
    const allKnown = Object.keys(FEDERATION_DEFINITIONS.directives)
    result = stripDirectiveUsages(stripped, allKnown)
  } else {
    const prelude = buildPrelude(imports)
    result = prelude + stripped
  }

  writeFileSync(output, result)
  console.log(
    `Wrote ${output}\n  mode:    ${mode}\n  input:   ${input}\n  imports: ${imports.length ? imports.join(', ') : '(none)'}`,
  )
}

main()
