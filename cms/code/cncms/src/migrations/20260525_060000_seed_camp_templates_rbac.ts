import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { ALL_PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  removePermissionKeysByPrefix,
  seedPermissionKeys,
} from './helpers/rbac-seed'

const CAMP_TEMPLATES_PREFIX = 'camp-templates:'

/**
 * Seed RBAC entries for the camp-templates collection.
 *
 * - Creates permission keys for camp-templates (idempotent — skips existing).
 * - Appends new keys to the three default roles (Editor, Reviewer, Publisher).
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }
  const campTemplateKeys = ALL_PERMISSION_KEYS.filter((k) => k.startsWith(CAMP_TEMPLATES_PREFIX))
  await seedPermissionKeys(ctx, campTemplateKeys)

  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await removePermissionKeysByPrefix({ db, payload, req }, 'camp-templates:%')
}
