import type { CollectionBeforeDeleteHook, PayloadRequest } from 'payload'

import { and, eq, isNotNull } from '@payloadcms/db-postgres/drizzle'
import { APIError } from 'payload'

/**
 * Blocks deletion of an audience that content still references.
 *
 * Audiences are referenced from `*AudVar` variant arrays and `audienceTargeting`
 * blocks, which can sit at any depth inside a page's block tree. Every such
 * reference lands in the owning collection's `_rels` table as an `audiences_id`
 * row, so we detect references by querying those tables rather than walking the
 * (dynamic, deeply nested) field paths — Payload exposes no reverse-relationship
 * query for nested relationships.
 *
 * The query runs through Drizzle's builder over Payload's runtime schema
 * (`payload.db.tables`): no hand-written SQL, values are parameterized, and the
 * referencing tables are discovered from the schema so new collections are
 * covered automatically.
 *
 * Without this guard the `audiences_id` foreign keys cascade on delete,
 * silently stripping the reference from published pages and leaving content
 * pointing at an audience that no longer exists.
 *
 * Two states count as "in use", so deletion is allowed only once the audience
 * has been removed from both:
 * - the live `_rels` row (the published / last-written state served publicly), and
 * - the latest version's `_rels` row (the current draft an editor is working on).
 *
 * References that survive only in older, superseded versions do not block
 * deletion — once usage is changed away in the current state, the audience can
 * be removed.
 */
export const preventDeleteWhenReferenced: CollectionBeforeDeleteHook = async ({ id, req }) => {
  const audienceId = typeof id === 'string' ? Number(id) : id
  if (!Number.isFinite(audienceId)) return

  const { db, tables } = await getDrizzle(req)

  // Map a content table name back to its owning collection slug (for labels).
  const collectionByBaseTable = new Map(
    req.payload.config.collections.map((c) => [c.slug.replace(/-/g, '_'), c.slug] as const),
  )

  const docIdsByCollection = new Map<string, Set<number>>()
  for (const relsTableName of audienceRelsTableNames(tables)) {
    const docIds = await findReferencingDocIds(db, tables, relsTableName, audienceId)
    if (docIds.length === 0) continue

    const baseTable = baseTableOf(relsTableName)
    const slug = collectionByBaseTable.get(baseTable) ?? baseTable
    const set = docIdsByCollection.get(slug) ?? new Set<number>()
    docIds.forEach((docId) => set.add(docId))
    docIdsByCollection.set(slug, set)
  }

  if (docIdsByCollection.size === 0) return

  const references = await describeReferences(req, docIdsByCollection)
  // `isPublic: true` (4th arg) surfaces the message in the admin toast; a bare
  // Error is swallowed as a generic 500 "Something went wrong." 409 Conflict
  // reflects "cannot delete due to a referencing conflict".
  throw new APIError(
    `Cannot delete this audience because it is still referenced by ${references.count} ` +
      `content item(s): ${references.summary}. Remove these references first, then delete.`,
    409,
    undefined,
    true,
  )
}

// Structural views of the Drizzle table objects and query builder we use. The
// runtime objects from `payload.db.tables` are untyped (generic discovery can't
// know which table it holds), so we narrow to just the columns/methods touched.
type Column = Parameters<typeof eq>[0]
type RelsTable = { audiencesID: Column; parent: Column }
type VersionTable = { id: Column; latest: Column; parent: Column }
type Tables = Record<string, Record<string, Column>>

type DistinctRow = { docId: number | null }
type RefQueryDB = {
  selectDistinct: (fields: { docId: Column }) => {
    from: (table: object) => {
      innerJoin: (
        table: object,
        on: unknown,
      ) => { where: (where: unknown) => Promise<DistinctRow[]> }
      where: (where: unknown) => Promise<DistinctRow[]>
    }
  }
}

const RELS_SUFFIX = '_rels'
const VERSION_RELS_SUFFIX = '_v_rels'

/** Returns the request's transaction-bound Drizzle instance plus the runtime table map. */
const getDrizzle = async (req: PayloadRequest): Promise<{ db: RefQueryDB; tables: Tables }> => {
  const adapter = req.payload.db as unknown as {
    drizzle: RefQueryDB
    sessions?: Record<string, { db: RefQueryDB }>
    tables: Tables
  }
  const transactionID = req.transactionID ? await req.transactionID : undefined
  const db = (transactionID && adapter.sessions?.[String(transactionID)]?.db) || adapter.drizzle
  return { db, tables: adapter.tables }
}

/** Every `_rels` table carrying an `audiences_id` column, except the shared locked-documents table. */
const audienceRelsTableNames = (tables: Tables): string[] =>
  Object.keys(tables).filter(
    (name) =>
      name.endsWith(RELS_SUFFIX) &&
      name !== 'payload_locked_documents_rels' &&
      'audiencesID' in tables[name],
  )

const isVersionRelsTable = (name: string): boolean => name.endsWith(VERSION_RELS_SUFFIX)

/** Strips the `_rels` wrapper to the owning content table name (e.g. `marketing_pages`). */
const baseTableOf = (name: string): string =>
  isVersionRelsTable(name)
    ? name.slice(1, -VERSION_RELS_SUFFIX.length)
    : name.slice(0, -RELS_SUFFIX.length)

/** Content document IDs whose live or latest-draft state references the audience. */
const findReferencingDocIds = async (
  db: RefQueryDB,
  tables: Tables,
  relsTableName: string,
  audienceId: number,
): Promise<number[]> => {
  const rels = tables[relsTableName] as RelsTable

  // `eq(audiencesID, id)` is parameterized and skips NULLs; for live `_rels` the
  // `parent` column is the content doc id.
  const rows = isVersionRelsTable(relsTableName)
    ? // Version rels point at a version row; only the `latest` one reflects
      // current state, and that row's `parent` is the content doc id.
      await (() => {
        const version = tables[relsTableName.slice(0, -RELS_SUFFIX.length)] as VersionTable
        return db
          .selectDistinct({ docId: version.parent })
          .from(rels)
          .innerJoin(version, eq(version.id, rels.parent))
          .where(
            and(
              eq(rels.audiencesID, audienceId),
              eq(version.latest, true),
              isNotNull(version.parent),
            ),
          )
      })()
    : await db
        .selectDistinct({ docId: rels.parent })
        .from(rels)
        .where(and(eq(rels.audiencesID, audienceId), isNotNull(rels.parent)))

  return rows.map((row) => Number(row.docId)).filter(Number.isFinite)
}

/**
 * Builds a human-readable summary of the referencing documents. To keep the
 * message short, it names only the most recently updated few (across all
 * collections) and appends "and N more" for the rest.
 */
const describeReferences = async (
  req: PayloadRequest,
  docIdsByCollection: Map<string, Set<number>>,
): Promise<{ count: number; summary: string }> => {
  const MAX_TITLES = 5
  let count = 0
  const candidates: { title: string; updatedAt: number }[] = []

  for (const [slug, idSet] of docIdsByCollection) {
    count += idSet.size
    const collection = req.payload.collections[slug as keyof typeof req.payload.collections]?.config
    const titleField = collection?.admin?.useAsTitle ?? 'id'
    const label =
      typeof collection?.labels?.singular === 'string' ? collection.labels.singular : slug

    // Fetch only the newest MAX_TITLES per collection; the global newest are a
    // subset of these, so the cross-collection merge below stays correct.
    const found = await req.payload.find({
      collection: slug as Parameters<typeof req.payload.find>[0]['collection'],
      where: { id: { in: [...idSet] } },
      depth: 0,
      limit: MAX_TITLES,
      sort: '-updatedAt',
      req,
      overrideAccess: true,
    })
    for (const doc of found.docs) {
      const record = doc as unknown as Record<string, unknown>
      const updatedAt = typeof record.updatedAt === 'string' ? Date.parse(record.updatedAt) : 0
      candidates.push({
        title: `"${String(record[titleField] ?? `#${record.id}`)}" (${label})`,
        updatedAt: Number.isFinite(updatedAt) ? updatedAt : 0,
      })
    }
  }

  candidates.sort((a, b) => b.updatedAt - a.updatedAt)
  const shown = candidates.slice(0, MAX_TITLES)
  const summary =
    shown.map((c) => c.title).join(', ') +
    (count > shown.length ? `, and ${count - shown.length} more` : '')
  return { count, summary }
}
