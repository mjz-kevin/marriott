import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

import { ALL_PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  removePermissionKeysByPrefix,
  seedPermissionKeys,
} from './helpers/rbac-seed'

/**
 * Seed RBAC defaults: permission entries and three default roles.
 * Also migrates existing users to isAdmin: true for backward compatibility.
 *
 * Idempotent — skips existing records by key/slug.
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }

  // 1. Seed all permission keys
  await seedPermissionKeys(ctx, ALL_PERMISSION_KEYS)

  // 2. Create/update default roles
  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)

  // 3. Migrate existing users to isAdmin: true for backward compatibility
  await db.execute(sql`UPDATE "users" SET "is_admin" = true WHERE "is_admin" IS NOT true`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  const ctx = { db, payload, req }

  // Remove default roles
  await db.execute(
    sql`DELETE FROM "rbac_roles_rels" WHERE "parent_id" IN (
      SELECT "id" FROM "rbac_roles" WHERE "is_default" = true
    )`,
  )
  await db.execute(sql`DELETE FROM "rbac_roles" WHERE "is_default" = true`)

  // Remove all permission entries
  await removePermissionKeysByPrefix(ctx, '%')
}
