import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

import { getViewerPermissions, PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  seedPermissionKeys,
} from './helpers/rbac-seed'

/**
 * Seed the Viewer role and component-catalog permission key.
 *
 * - Adds the Viewer role (minimal-access default for new SSO users).
 * - Adds `component-catalog:read` permission key (Editor-only access to the
 *   Component Catalog admin view).
 * - Updates all default roles to reflect current code definitions.
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }

  // Seed new permission keys (idempotent — skips existing)
  await seedPermissionKeys(ctx, [
    ...getViewerPermissions(),
    PERMISSION_KEYS['component-catalog'].read,
  ])

  // Create/update default roles (includes Viewer now, Editor gets component-catalog:read)
  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  // Remove the Viewer role
  const roleResult = await db.execute(
    sql`SELECT "id" FROM "rbac_roles" WHERE "slug" = 'viewer' LIMIT 1`,
  )

  if (roleResult.rows.length > 0) {
    const roleId = (roleResult.rows[0] as { id: number }).id
    await db.execute(sql`DELETE FROM "rbac_roles_rels" WHERE "parent_id" = ${roleId}`)
    await db.execute(sql`DELETE FROM "rbac_roles" WHERE "id" = ${roleId}`)
    payload.logger.info('Deleted Viewer role.')
  }
}
