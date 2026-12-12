import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

import { PERMISSION_KEYS } from '@/access/rbac/permission-keys'

const KEYS_TO_REMOVE = [
  PERMISSION_KEYS['audience-parameters'].create,
  PERMISSION_KEYS['audience-parameters'].update,
]

/**
 * Remove audience-parameters:create and audience-parameters:update from the
 * Editor role. These operations are admin-only.
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  // Find the permission IDs for the keys we want to remove
  const permsResult = await db.execute(
    sql`SELECT "id" FROM "rbac_permissions" WHERE "key" IN (${KEYS_TO_REMOVE[0]}, ${KEYS_TO_REMOVE[1]})`,
  )
  const permIdsToRemove = (permsResult.rows as Array<{ id: number }>).map((r) => r.id)

  if (permIdsToRemove.length === 0) return

  // Find the Editor role
  const roleResult = await db.execute(
    sql`SELECT "id" FROM "rbac_roles" WHERE "slug" = 'editor' LIMIT 1`,
  )
  if (roleResult.rows.length === 0) return

  const roleId = (roleResult.rows[0] as { id: number }).id

  // Remove matching permission rels from the Editor role
  for (const permId of permIdsToRemove) {
    await db.execute(
      sql`DELETE FROM "rbac_roles_rels"
          WHERE "parent_id" = ${roleId} AND "path" = 'permissions' AND "rbac_permissions_id" = ${permId}`,
    )
  }

  payload.logger.info(
    `Removed audience-parameters:create/update from Editor role (${permIdsToRemove.length} keys).`,
  )
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  // Re-add the permission IDs to the Editor role
  const permsResult = await db.execute(
    sql`SELECT "id" FROM "rbac_permissions" WHERE "key" IN (${KEYS_TO_REMOVE[0]}, ${KEYS_TO_REMOVE[1]})`,
  )
  const permIdsToAdd = (permsResult.rows as Array<{ id: number }>).map((r) => r.id)

  if (permIdsToAdd.length === 0) return

  const roleResult = await db.execute(
    sql`SELECT "id" FROM "rbac_roles" WHERE "slug" = 'editor' LIMIT 1`,
  )
  if (roleResult.rows.length === 0) return

  const roleId = (roleResult.rows[0] as { id: number }).id

  // Get current max order
  const maxOrderResult = await db.execute(
    sql`SELECT COALESCE(MAX("order"), 0) AS "max_order" FROM "rbac_roles_rels"
        WHERE "parent_id" = ${roleId} AND "path" = 'permissions'`,
  )
  let nextOrder = (maxOrderResult.rows[0] as { max_order: number }).max_order + 1

  // Check which ones are already present
  const existingRels = await db.execute(
    sql`SELECT "rbac_permissions_id" FROM "rbac_roles_rels"
        WHERE "parent_id" = ${roleId} AND "path" = 'permissions'`,
  )
  const existingPermIds = new Set(
    (existingRels.rows as Array<{ rbac_permissions_id: number }>).map((r) => r.rbac_permissions_id),
  )

  for (const permId of permIdsToAdd) {
    if (!existingPermIds.has(permId)) {
      await db.execute(
        sql`INSERT INTO "rbac_roles_rels" ("order", "parent_id", "path", "rbac_permissions_id")
            VALUES (${nextOrder}, ${roleId}, ${'permissions'}, ${permId})`,
      )
      nextOrder++
    }
  }
}
