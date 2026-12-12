/**
 * Generic content seeding CLI for Payload CMS.
 *
 * Runs via `payload run` which provides TypeScript transpilation and path alias
 * resolution. Input is a JSON file path passed as the second positional arg.
 * Uses top-level await because `payload run` imports the script as an ESM module.
 *
 * Usage:
 *   pnpm content <command> <input.json>
 *
 * Example:
 *   pnpm content create /tmp/campaign.json
 *   pnpm content batch /tmp/batch-ops.json
 *   pnpm content list /tmp/query.json
 *
 * Output is always a JSON object on stdout:
 *   `{ ok: true, result: ... }` or `{ ok: false, error: "..." }`
 */
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'
import configPromise from '@payload-config'
import { getPayload } from 'payload'
import type { Config } from '@/generated/payload-types'

// ---------------------------------------------------------------------------
// Types — JSON input shapes for each command
// ---------------------------------------------------------------------------

type CollectionSlug = keyof Config['collections']

/** Fields shared by all single-document operations. */
interface BaseInput {
  collection: CollectionSlug
  locale?: string
  depth?: number
}

/** `create` — insert a new document. Set `draft: true` to create as draft. */
interface CreateInput extends BaseInput {
  data: Record<string, unknown>
  draft?: boolean
}

/** `upload` — create a document with a file attachment (e.g. media). */
interface UploadInput extends BaseInput {
  file: string
  data?: Record<string, unknown>
}

/** `list` — paginated query with optional `where` filter and `sort`. */
interface ListInput extends BaseInput {
  where?: Record<string, unknown>
  limit?: number
  page?: number
  sort?: string
}

/** `get` — fetch a single document by numeric ID. */
interface GetInput extends BaseInput {
  id: number
}

/** `update` — patch an existing document by numeric ID. */
interface UpdateInput extends BaseInput {
  id: number
  data: Record<string, unknown>
}

/** `delete` — remove a document by numeric ID. */
interface DeleteInput extends BaseInput {
  id: number
}

/**
 * A single operation inside a `batch` array.
 *
 * String values matching `$N.path` (e.g. `"$0.id"`) are resolved to the
 * corresponding field from the Nth prior result before execution.
 */
interface BatchOp {
  op: 'create' | 'upload' | 'update' | 'delete'
  collection: CollectionSlug
  locale?: string
  depth?: number
  draft?: boolean
  file?: string
  id?: number
  data?: Record<string, unknown>
}

// ---------------------------------------------------------------------------
// Batch reference resolution
// ---------------------------------------------------------------------------

/**
 * Recursively replaces `$N.path` reference strings with values from prior
 * batch results. For example, `"$0.id"` resolves to `results[0].id`.
 * Nested paths like `"$1.sections.0.id"` are supported.
 */
function resolveRefs(obj: unknown, results: unknown[]): unknown {
  if (typeof obj === 'string' && /^\$\d+\./.test(obj)) {
    const [indexStr, ...pathParts] = obj.slice(1).split('.')
    const index = parseInt(indexStr)
    let value: unknown = results[index]
    for (const part of pathParts) {
      if (value == null) return value
      value = (value as Record<string, unknown>)[part]
    }
    return value
  }
  if (Array.isArray(obj)) return obj.map((item) => resolveRefs(item, results))
  if (obj && typeof obj === 'object') {
    const resolved: Record<string, unknown> = {}
    for (const [key, val] of Object.entries(obj)) {
      resolved[key] = resolveRefs(val, results)
    }
    return resolved
  }
  return obj
}

// ---------------------------------------------------------------------------
// Input reader
// ---------------------------------------------------------------------------

/** Reads a JSON file from disk and returns the parsed content. */
function readInput(filePath: string): unknown {
  const absolutePath = resolve(filePath)
  const raw = readFileSync(absolutePath, 'utf-8')
  return JSON.parse(raw)
}

// ---------------------------------------------------------------------------
// Command handlers — each maps directly to a Payload Local API method
// ---------------------------------------------------------------------------

type Payload = Awaited<ReturnType<typeof getPayload>>

/** Insert a new document into any collection. */
async function handleCreate(payload: Payload, input: CreateInput) {
  const { collection, data, locale = 'zh', depth = 0, draft } = input
  if (draft) data._status = 'draft'
  return payload.create({
    collection: collection as 'media',
    data: data as never,
    locale: locale as Config['locale'],
    depth,
    overrideAccess: true,
  })
}

/** Create a document with an attached file (resolves `file` to an absolute path). */
async function handleUpload(payload: Payload, input: UploadInput) {
  const { collection, file, data = {}, locale = 'zh', depth = 0 } = input
  return payload.create({
    collection: collection as 'media',
    data: data as never,
    filePath: resolve(file),
    locale: locale as Config['locale'],
    depth,
    overrideAccess: true,
  })
}

/** Paginated query with optional `where`, `sort`, `limit`, and `page`. */
async function handleList(payload: Payload, input: ListInput) {
  const { collection, where, limit = 10, page = 1, sort, locale = 'zh', depth = 0 } = input
  return payload.find({
    collection: collection as 'media',
    where: where as never,
    limit,
    page,
    sort,
    locale: locale as Config['locale'],
    depth,
    overrideAccess: true,
  })
}

/** Fetch a single document by its numeric ID. */
async function handleGet(payload: Payload, input: GetInput) {
  const { collection, id, locale = 'zh', depth = 0 } = input
  return payload.findByID({
    collection: collection as 'media',
    id,
    locale: locale as Config['locale'],
    depth,
    overrideAccess: true,
  })
}

/** Patch an existing document by ID with partial data. */
async function handleUpdate(payload: Payload, input: UpdateInput) {
  const { collection, id, data, locale = 'zh', depth = 0 } = input
  return payload.update({
    collection: collection as 'media',
    id,
    data: data as never,
    locale: locale as Config['locale'],
    depth,
    overrideAccess: true,
  })
}

/** Delete a document by its numeric ID. */
async function handleDelete(payload: Payload, input: DeleteInput) {
  const { collection, id } = input
  return payload.delete({
    collection: collection as 'media',
    id,
    overrideAccess: true,
  })
}

// ---------------------------------------------------------------------------
// Batch handler — sequential execution with cross-operation references
// ---------------------------------------------------------------------------

/**
 * Executes an ordered array of operations, resolving `$N.field` references
 * between them. Stops on first failure and returns partial results.
 */
async function handleBatch(payload: Payload, ops: BatchOp[]) {
  const results: unknown[] = []
  for (let i = 0; i < ops.length; i++) {
    const op = resolveRefs(ops[i], results) as BatchOp
    process.stderr.write(`[content] batch ${i + 1}/${ops.length}: ${op.op} ${op.collection}\n`)
    let result: unknown
    switch (op.op) {
      case 'upload':
        result = await handleUpload(payload, op as UploadInput)
        break
      case 'create':
        result = await handleCreate(payload, { ...op, data: op.data ?? {} } as CreateInput)
        break
      case 'update':
        result = await handleUpdate(payload, op as UpdateInput)
        break
      case 'delete':
        result = await handleDelete(payload, op as DeleteInput)
        break
      default:
        throw new Error(`Unknown batch op: ${(op as { op: string }).op}`)
    }
    results.push(result)
  }
  return results
}

// ---------------------------------------------------------------------------
// Output helper
// ---------------------------------------------------------------------------

/** Writes a structured JSON result to stdout. Writes errors to stderr. */
function output(ok: boolean, data: unknown) {
  if (ok) {
    process.stdout.write(JSON.stringify({ ok: true, result: data }) + '\n')
  } else {
    process.stderr.write(JSON.stringify({ ok: false, error: String(data) }) + '\n')
    process.exit(1)
  }
}

// ---------------------------------------------------------------------------
// Payload initialization with timeout guard
// ---------------------------------------------------------------------------

const INIT_TIMEOUT_MS = Number(process.env.CMS_INIT_TIMEOUT_MS) || 10_000

/**
 * Initializes Payload with a timeout. In dev mode, `getPayload` triggers
 * Drizzle schema push which may hang on an interactive prompt if the DB schema
 * has ambiguous changes (renames, drops). All Payload logs stream to stderr in
 * real time so the user can see what's happening. If init doesn't complete
 * within the timeout, we suggest resetting the dev database.
 */
async function initPayload() {
  const timeout = new Promise<never>((_, reject) => {
    setTimeout(() => {
      reject(
        new Error(
          [
            'Payload initialization timed out.',
            'This usually means the database schema push is waiting for interactive input.',
            'To fix, reset the dev database:',
            '  pnpm payload migrate:fresh',
            'Or start the dev server to push schema interactively:',
            '  pnpm dev',
          ].join('\n'),
        ),
      )
    }, INIT_TIMEOUT_MS)
  })

  return Promise.race([getPayload({ config: configPromise }), timeout])
}

// ---------------------------------------------------------------------------
// Entry point — top-level await (required for payload run ESM context)
// ---------------------------------------------------------------------------

const command = process.argv[2]
const inputFile = process.argv[3]

if (!command || !inputFile) {
  output(false, 'Usage: pnpm content <create|upload|list|get|update|delete|batch> <input.json>')
  process.exit(1)
}

try {
  const input = readInput(inputFile)
  const payload = await initPayload()
  process.stderr.write(`[content] executing: ${command}\n`)

  switch (command) {
    case 'create':
      output(true, await handleCreate(payload, input as CreateInput))
      break
    case 'upload':
      output(true, await handleUpload(payload, input as UploadInput))
      break
    case 'list':
      output(true, await handleList(payload, input as ListInput))
      break
    case 'get':
      output(true, await handleGet(payload, input as GetInput))
      break
    case 'update':
      output(true, await handleUpdate(payload, input as UpdateInput))
      break
    case 'delete':
      output(true, await handleDelete(payload, input as DeleteInput))
      break
    case 'batch':
      output(true, await handleBatch(payload, input as BatchOp[]))
      break
    default:
      output(false, `Unknown command: ${command}`)
  }
} catch (err) {
  output(false, err instanceof Error ? err.message : String(err))
}

process.exit(0)
