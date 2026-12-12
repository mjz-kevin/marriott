/**
 * Workflow Metadata Update Helper
 *
 * Updates workflow metadata fields (workflowStatus, submittedBy) on a content
 * document WITHOUT disturbing the main row's published content.
 *
 * Strategy depends on the document's current publish state:
 *
 * - **Published documents**: Uses `draft: true` to save a version (audit trail)
 *   without touching the main row content, then patches ONLY the metadata
 *   columns (workflow_status, submitted_by_id) via direct SQL.
 *
 * - **Draft-only documents** (never published): Uses a regular `payload.update()`
 *   which writes content to the main row. This is safe (no published content to
 *   protect) and necessary for the admin panel to display the document title in
 *   relationship fields and list views.
 *
 * TODO: Both paths create a new version row on every workflow transition (submit,
 * start-review, approve, request-changes). This is inherent to Payload's
 * versioning — any `payload.update()` on a versioned collection calls
 * `saveVersion()`. Consider refactoring to a SQL-only approach (skip
 * `payload.update()` entirely) to eliminate version noise for workflow-only
 * transitions. The auditor plugin still captures transitions in `audit-log`,
 * so version history isn't the only audit trail.
 */

import { sql } from '@payloadcms/db-postgres/drizzle'
import type { CollectionSlug, PayloadRequest } from 'payload'

import type { PostgresAdapter } from '@payloadcms/db-postgres'

import { CONTENT_PAGE_COLLECTIONS } from '@/access/rbac'
import type { WorkflowStatus } from '@/fields/workflowStatus'

/** Allowlist of table names derived from known workflow-enabled collections. */
const ALLOWED_TABLE_NAMES = new Set(
  [...CONTENT_PAGE_COLLECTIONS].map((slug) => slug.replace(/-/g, '_')),
)

type WorkflowMetadataUpdate = {
  workflowStatus: WorkflowStatus
  submittedBy?: number | null
}

/**
 * Updates workflow metadata on a content document.
 *
 * @param req - The PayloadRequest (carries transaction context)
 * @param collection - The content collection slug
 * @param id - The document ID
 * @param metadata - The workflow fields to update
 */
export async function updateWorkflowMetadata(
  req: PayloadRequest,
  collection: CollectionSlug,
  id: number,
  metadata: WorkflowMetadataUpdate,
): Promise<void> {
  const { payload } = req

  // Read the main row to determine the current publish state.
  const doc = await payload.findByID({
    collection,
    id,
    depth: 0,
    overrideAccess: true,
    req,
  })
  const isPublished = (doc as { _status?: string })._status === 'published'

  const updateData = {
    workflowStatus: metadata.workflowStatus,
    ...(metadata.submittedBy !== undefined ? { submittedBy: metadata.submittedBy } : {}),
  } as never

  if (!isPublished) {
    // Draft-only document: safe to update the main row directly.
    // This ensures admin panel displays (title, relationship labels) work.
    await payload.update({
      collection,
      id,
      data: updateData,
      req,
      overrideAccess: true,
    })
    return
  }

  // Published document: protect the main row's content.
  // Step 1: Save a version with draft:true (audit trail only).
  await payload.update({
    collection,
    id,
    data: updateData,
    draft: true,
    req,
    overrideAccess: true,
    context: { ...req.context, workflowInternalUpdate: true },
  })

  // Step 2: Patch the main row's workflow columns directly via SQL.
  // This keeps access-control queries working without overwriting content.
  // Note: Drizzle's query builder requires a statically-known table schema object,
  // but here the table is determined dynamically from the collection slug. The
  // allowlist validation below makes sql.raw() safe — only pre-approved table names
  // from CONTENT_PAGE_COLLECTIONS can pass through.
  const tableName = collection.replace(/-/g, '_')
  if (!ALLOWED_TABLE_NAMES.has(tableName)) {
    throw new Error(`updateWorkflowMetadata: unrecognized collection '${collection}'`)
  }

  // Use the transaction-bound drizzle instance if available
  const adapter = payload.db as unknown as PostgresAdapter
  const transactionID = req.transactionID ? await req.transactionID : undefined
  const transactionDb = transactionID ? adapter.sessions?.[String(transactionID)]?.db : undefined
  const db = transactionDb ?? adapter.drizzle

  if (metadata.submittedBy !== undefined) {
    await db.execute(
      sql`UPDATE ${sql.raw(tableName)} SET workflow_status = ${metadata.workflowStatus}, submitted_by_id = ${metadata.submittedBy} WHERE id = ${id}`,
    )
  } else {
    await db.execute(
      sql`UPDATE ${sql.raw(tableName)} SET workflow_status = ${metadata.workflowStatus} WHERE id = ${id}`,
    )
  }
}
