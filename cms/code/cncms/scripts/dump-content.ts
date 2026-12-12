/**
 * Dump Payload content (with transitive relationships) to JSON files.
 *
 * Usage:
 *   pnpm payload run scripts/dump-content.ts [spec ...]
 *
 * Each spec is one of:
 *   <collection>                    — all docs in the collection
 *   <collection>:id=<id>            — single doc by id
 *   <collection>:slug=<slug>        — single doc by slug
 *
 * With no specs, dumps every collection in full. In either case, every
 * relationship/upload reference encountered is followed transitively so the
 * output contains a closed graph.
 */
import fs from 'node:fs/promises'
import path from 'node:path'
import configPromise from '@payload-config'
import { getPayload, type CollectionSlug, type Field } from 'payload'

const OUT_DIR = path.resolve(process.cwd(), '.content-dump')
const PER_PAGE = 100

type Spec = { collection: string; id?: string | number; slug?: string }
type Ref = { collection: string; id: string | number }
type Doc = Record<string, unknown>

const asSlug = (s: string) => s as CollectionSlug
const asDoc = (v: unknown) => v as Doc

function parseArgs(argv: string[]): Spec[] {
  const specs: Spec[] = []
  for (const a of argv) {
    const colon = a.indexOf(':')
    if (colon === -1) {
      specs.push({ collection: a })
      continue
    }
    const collection = a.slice(0, colon)
    const rest = a.slice(colon + 1)
    const eq = rest.indexOf('=')
    if (eq === -1) throw new Error(`Bad spec "${a}" — expected <collection>[:id=<v>|:slug=<v>]`)
    const key = rest.slice(0, eq)
    const value = rest.slice(eq + 1)
    if (key === 'id') specs.push({ collection, id: value })
    else if (key === 'slug') specs.push({ collection, slug: value })
    else throw new Error(`Unsupported filter "${key}" in "${a}" (use id= or slug=)`)
  }
  return specs
}

function* walkRefs(fields: Field[], data: unknown): Generator<Ref> {
  if (!data || typeof data !== 'object') return
  const rec = data as Record<string, unknown>
  for (const field of fields) {
    const f = field as unknown as Record<string, unknown>
    const type = f.type as string

    if (type === 'row' || type === 'collapsible') {
      yield* walkRefs(f.fields as Field[], data)
      continue
    }
    if (type === 'tabs') {
      for (const tab of (f.tabs as Array<Record<string, unknown>>) ?? []) {
        const tabFields = tab.fields as Field[]
        if (typeof tab.name === 'string') {
          yield* walkRefs(tabFields, rec[tab.name])
        } else {
          yield* walkRefs(tabFields, data)
        }
      }
      continue
    }

    const name = typeof f.name === 'string' ? f.name : undefined
    if (!name) continue
    const value = rec[name]
    if (value == null) continue

    if (type === 'group') {
      yield* walkRefs(f.fields as Field[], value)
    } else if (type === 'array') {
      if (Array.isArray(value)) {
        for (const item of value) yield* walkRefs(f.fields as Field[], item)
      }
    } else if (type === 'blocks') {
      if (!Array.isArray(value)) continue
      const blocks = (f.blocks as Array<Record<string, unknown>>) ?? []
      const bySlug = new Map(blocks.map((b) => [b.slug as string, b]))
      for (const item of value) {
        if (!item || typeof item !== 'object') continue
        const block = bySlug.get((item as Record<string, unknown>).blockType as string)
        if (block) yield* walkRefs(block.fields as Field[], item)
      }
    } else if (type === 'relationship' || type === 'upload') {
      const rel = f.relationTo as string | string[]
      const hasMany = Boolean(f.hasMany)
      const items = hasMany && Array.isArray(value) ? value : [value]
      for (const v of items) {
        if (v == null) continue
        if (Array.isArray(rel)) {
          if (typeof v === 'object') {
            const poly = v as Record<string, unknown>
            const target = poly.relationTo
            const raw = poly.value
            const id = raw && typeof raw === 'object' ? (raw as Record<string, unknown>).id : raw
            if (typeof target === 'string' && (typeof id === 'string' || typeof id === 'number')) {
              yield { collection: target, id }
            }
          }
        } else {
          const id = typeof v === 'object' ? (v as Record<string, unknown>).id : v
          if (typeof id === 'string' || typeof id === 'number') {
            yield { collection: rel, id }
          }
        }
      }
    }
  }
}

console.log('[dump] starting, OUT_DIR =', OUT_DIR)

try {
  const specs = parseArgs(process.argv.slice(2))
  const payload = await getPayload({ config: configPromise })
  await fs.mkdir(OUT_DIR, { recursive: true })

  const allSlugs = new Set<string>(payload.config.collections.map((c) => c.slug))
  const store: Record<string, Map<string | number, unknown>> = {}
  const seen = new Set<string>()
  const queue: Ref[] = []

  const remember = (slug: string, doc: Doc) => {
    const id = doc.id as string | number
    ;(store[slug] ??= new Map()).set(id, doc)
    seen.add(`${slug}:${id}`)
  }

  const enqueue = (ref: Ref) => {
    const key = `${ref.collection}:${ref.id}`
    if (seen.has(key)) return
    seen.add(key)
    queue.push(ref)
  }

  const fetchPage = async (slug: string, page: number) =>
    payload.find({
      collection: asSlug(slug),
      depth: 0,
      limit: PER_PAGE,
      page,
      overrideAccess: true,
      draft: true,
      locale: 'all',
    })

  const dumpAll = async (slug: string) => {
    let page = 1
    let totalPages = 1
    let count = 0
    while (page <= totalPages) {
      const res = await fetchPage(slug, page)
      totalPages = res.totalPages
      for (const doc of res.docs) {
        remember(slug, asDoc(doc))
        count += 1
      }
      page += 1
    }
    console.log(`[dump] ${slug}: seeded ${count} doc(s)`)
  }

  if (specs.length === 0) {
    for (const slug of allSlugs) await dumpAll(slug)
  } else {
    for (const spec of specs) {
      if (!allSlugs.has(spec.collection)) {
        throw new Error(`Unknown collection: ${spec.collection}`)
      }
      if (spec.id != null) {
        enqueue({ collection: spec.collection, id: spec.id })
      } else if (spec.slug != null) {
        const res = await payload.find({
          collection: asSlug(spec.collection),
          where: { slug: { equals: spec.slug } },
          depth: 0,
          limit: 1,
          overrideAccess: true,
          draft: true,
          locale: 'all',
        })
        const doc = res.docs[0]
        if (!doc) throw new Error(`No ${spec.collection} with slug="${spec.slug}"`)
        remember(spec.collection, asDoc(doc))
      } else {
        await dumpAll(spec.collection)
      }
    }
  }

  for (const [slug, map] of Object.entries(store)) {
    const fields = payload.collections[asSlug(slug)].config.fields
    for (const doc of map.values()) {
      for (const ref of walkRefs(fields, doc)) enqueue(ref)
    }
  }

  while (queue.length > 0) {
    const { collection, id } = queue.shift()!
    if (!allSlugs.has(collection)) {
      console.warn(`[dump] skipping ref to unknown collection ${collection}`)
      continue
    }
    if (store[collection]?.has(id)) continue
    try {
      const doc = asDoc(
        await payload.findByID({
          collection: asSlug(collection),
          id: id as number,
          depth: 0,
          overrideAccess: true,
          draft: true,
          locale: 'all',
        }),
      )
      remember(collection, doc)
      const fields = payload.collections[asSlug(collection)].config.fields
      for (const ref of walkRefs(fields, doc)) enqueue(ref)
    } catch (err) {
      console.warn(`[dump] ${collection}:${id} skipped:`, err instanceof Error ? err.message : err)
    }
  }

  const summary: Record<string, { total: number; file: string }> = {}
  for (const [slug, map] of Object.entries(store)) {
    const docs = Array.from(map.values())
    const file = path.join(OUT_DIR, `${slug}.json`)
    await fs.writeFile(file, JSON.stringify(docs, null, 2))
    summary[slug] = { total: docs.length, file }
    console.log(`[dump] ${slug}: ${docs.length} doc(s) → ${file}`)
  }
  await fs.writeFile(path.join(OUT_DIR, '_summary.json'), JSON.stringify(summary, null, 2))
  console.log('[dump] complete.')
} catch (err) {
  console.error('[dump] fatal:', err instanceof Error ? err.stack : err)
  process.exit(1)
}

process.exit(0)
