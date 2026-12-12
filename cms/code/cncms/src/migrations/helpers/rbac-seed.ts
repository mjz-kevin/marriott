/**
 * Shared helpers for RBAC seed migrations.
 *
 * Uses raw SQL to avoid Payload's Local API, which builds queries based on
 * the current source schema. This prevents failures when the DB state doesn't
 * yet match the source schema (e.g., a column added by a later migration).
 *
 * Tables used:
 * - rbac_permissions (id, key, collection, action, scope, updated_at, created_at)
 * - rbac_roles (id, name, slug, slug_lock_ind, is_default, updated_at, created_at)
 * - rbac_roles_rels (id, order, parent_id, path, rbac_permissions_id)
 */

import type { BasePayload, PayloadRequest } from 'payload'
import type { MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

import {
  getEditorPermissions,
  getPublisherPermissions,
  getReviewerPermissions,
  getViewerPermissions,
  parsePermissionKey,
} from '@/access/rbac'

interface SeedContext {
  payload: BasePayload
  req: PayloadRequest
  db: MigrateUpArgs['db']
}

// ---------------------------------------------------------------------------
// 1. Seed permission keys (idempotent — skips existing)
// ---------------------------------------------------------------------------

/**
 * Seeds the given permission keys into rbac-permissions.
 * Skips any key that already exists in the database.
 */
export async function seedPermissionKeys({ payload, db }: SeedContext, keys: string[]) {
  const existingRows = await db.execute(sql`SELECT "key" FROM "rbac_permissions"`)
  const existingKeys = new Set((existingRows.rows as Array<{ key: string }>).map((r) => r.key))

  const toCreate = keys.filter((key) => !existingKeys.has(key))

  for (const key of toCreate) {
    const parsed = parsePermissionKey(key)
    if (!parsed) {
      payload.logger.warn(`Skipping invalid permission key: ${key}`)
      continue
    }

    await db.execute(
      sql`INSERT INTO "rbac_permissions" ("key", "collection", "action", "scope", "updated_at", "created_at")
          VALUES (${key}, ${parsed.collection}, ${parsed.action}, ${parsed.scope ?? ''}, NOW(), NOW())`,
    )
  }

  return toCreate.length
}

// ---------------------------------------------------------------------------
// 2. Build key → ID lookup map
// ---------------------------------------------------------------------------

/**
 * Returns a Map from permission key string to its database ID.
 */
export async function buildKeyToIdMap({ db }: SeedContext) {
  const result = await db.execute(sql`SELECT "id", "key" FROM "rbac_permissions"`)
  const map = new Map<string, number>()
  for (const row of result.rows as Array<{ id: number; key: string }>) {
    map.set(row.key, row.id)
  }
  return map
}

// ---------------------------------------------------------------------------
// 3. Ensure default roles have expected permissions
// ---------------------------------------------------------------------------

const DEFAULT_ROLE_DEFS = [
  { name: 'Editor', slug: 'editor', getKeys: getEditorPermissions },
  { name: 'Reviewer', slug: 'reviewer', getKeys: getReviewerPermissions },
  { name: 'Publisher', slug: 'publisher', getKeys: getPublisherPermissions },
  { name: 'Viewer', slug: 'viewer', getKeys: getViewerPermissions },
] as const

/**
 * Creates or updates the default roles so their permission sets match
 * the current code definitions.
 *
 * - If a role doesn't exist yet, creates it with `is_default: true`.
 * - If a role exists but is missing permissions, appends only the missing IDs.
 */
export async function ensureDefaultRolePermissions(
  { payload, db }: SeedContext,
  keyToId: Map<string, number>,
) {
  for (const roleDef of DEFAULT_ROLE_DEFS) {
    const expectedIds = roleDef
      .getKeys()
      .map((key) => keyToId.get(key))
      .filter((id): id is number => id !== undefined)

    const roleResult = await db.execute(
      sql`SELECT "id" FROM "rbac_roles" WHERE "slug" = ${roleDef.slug} LIMIT 1`,
    )

    if (roleResult.rows.length === 0) {
      // Create the role
      const insertResult = await db.execute(
        sql`INSERT INTO "rbac_roles" ("name", "slug", "slug_lock_ind", "is_default", "updated_at", "created_at")
            VALUES (${roleDef.name}, ${roleDef.slug}, true, true, NOW(), NOW())
            RETURNING "id"`,
      )
      const roleId = (insertResult.rows[0] as { id: number }).id

      // Insert permission relationships
      for (let i = 0; i < expectedIds.length; i++) {
        await db.execute(
          sql`INSERT INTO "rbac_roles_rels" ("order", "parent_id", "path", "rbac_permissions_id")
              VALUES (${i + 1}, ${roleId}, ${'permissions'}, ${expectedIds[i]})`,
        )
      }

      payload.logger.info(`Created role "${roleDef.name}" with ${expectedIds.length} permissions.`)
      continue
    }

    // Update existing role — append only missing IDs
    const roleId = (roleResult.rows[0] as { id: number }).id

    const existingRels = await db.execute(
      sql`SELECT "rbac_permissions_id" FROM "rbac_roles_rels"
          WHERE "parent_id" = ${roleId} AND "path" = 'permissions'`,
    )
    const currentIds = new Set(
      (existingRels.rows as Array<{ rbac_permissions_id: number }>).map(
        (r) => r.rbac_permissions_id,
      ),
    )

    const newIds = expectedIds.filter((id) => !currentIds.has(id))
    if (newIds.length === 0) {
      payload.logger.info(`Role "${roleDef.name}" already up to date, skipping.`)
      continue
    }

    // Get the current max order for this role's permissions
    const maxOrderResult = await db.execute(
      sql`SELECT COALESCE(MAX("order"), 0) AS "max_order" FROM "rbac_roles_rels"
          WHERE "parent_id" = ${roleId} AND "path" = 'permissions'`,
    )
    let nextOrder = (maxOrderResult.rows[0] as { max_order: number }).max_order + 1

    for (const permId of newIds) {
      await db.execute(
        sql`INSERT INTO "rbac_roles_rels" ("order", "parent_id", "path", "rbac_permissions_id")
            VALUES (${nextOrder}, ${roleId}, ${'permissions'}, ${permId})`,
      )
      nextOrder++
    }

    payload.logger.info(`Updated role "${roleDef.name}" with ${newIds.length} new permissions.`)
  }
}

// ---------------------------------------------------------------------------
// 4. Remove permission keys by prefix (for down migrations)
// ---------------------------------------------------------------------------

/**
 * Removes permission keys matching a prefix from default roles and deletes
 * the permission entries. Pass `'%'` to match all keys (full teardown).
 */
export async function removePermissionKeysByPrefix(
  { payload, db }: SeedContext,
  likePattern: string,
) {
  const permsResult = await db.execute(
    sql`SELECT "id" FROM "rbac_permissions" WHERE "key" LIKE ${likePattern}`,
  )
  const permIds = (permsResult.rows as Array<{ id: number }>).map((r) => r.id)

  if (permIds.length === 0) {
    payload.logger.info(`No permission entries matching "${likePattern}" to delete.`)
    return
  }

  // Remove matching permission relationships from all roles
  for (const permId of permIds) {
    await db.execute(
      sql`DELETE FROM "rbac_roles_rels"
          WHERE "path" = 'permissions' AND "rbac_permissions_id" = ${permId}`,
    )
  }

  // Delete the permission entries themselves
  for (const permId of permIds) {
    await db.execute(sql`DELETE FROM "rbac_permissions" WHERE "id" = ${permId}`)
  }

  payload.logger.info(`Deleted ${permIds.length} permission entries matching "${likePattern}".`)
}
