import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

import { getViewerPermissions } from '@/access/rbac'
import { buildKeyToIdMap, ensureDefaultRolePermissions } from './helpers/rbac-seed'

/**
 * Extend the Viewer role with read permissions for content collections.
 *
 * Adds read access to: page-layouts, marketing-pages, loyalty-pages,
 * more-choices-pages, camp-templates, legal-pages, json-pages, media,
 * audiences, and audience-parameters.
 *
 * All permission keys already exist in the DB — this migration only
 * appends the role→permission links for the Viewer role.
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }
  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  // Restore Viewer to original minimal permissions (users:read + users:update:own-record)
  const roleResult = await db.execute(
    sql`SELECT "id" FROM "rbac_roles" WHERE "slug" = 'viewer' LIMIT 1`,
  )

  if (roleResult.rows.length === 0) {
    payload.logger.info('Viewer role not found, nothing to revert.')
    return
  }

  const roleId = (roleResult.rows[0] as { id: number }).id

  // Get the permission IDs that should remain (users:read, users:update:own-record)
  const keepKeys = ['users:read', 'users:update:own-record']
  const keepResult = await db.execute(
    sql`SELECT "id" FROM "rbac_permissions" WHERE "key" IN ('users:read', 'users:update:own-record')`,
  )
  const keepIds = new Set((keepResult.rows as Array<{ id: number }>).map((r) => r.id))

  // Get all viewer's new read permission IDs that were added by this migration
  const newKeys = getViewerPermissions().filter((k) => !keepKeys.includes(k))
  const newKeysResult = await db.execute(sql`SELECT "id", "key" FROM "rbac_permissions"`)
  const allKeyMap = new Map<string, number>()
  for (const row of newKeysResult.rows as Array<{ id: number; key: string }>) {
    allKeyMap.set(row.key, row.id)
  }

  const idsToRemove = newKeys.map((k) => allKeyMap.get(k)).filter((id): id is number => !!id)

  for (const permId of idsToRemove) {
    await db.execute(
      sql`DELETE FROM "rbac_roles_rels"
          WHERE "parent_id" = ${roleId}
            AND "path" = 'permissions'
            AND "rbac_permissions_id" = ${permId}`,
    )
  }

  payload.logger.info(`Reverted Viewer role: removed ${idsToRemove.length} read permission links.`)
}
