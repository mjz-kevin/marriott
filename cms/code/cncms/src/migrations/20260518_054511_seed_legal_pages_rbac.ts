import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { ALL_PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  removePermissionKeysByPrefix,
  seedPermissionKeys,
} from './helpers/rbac-seed'

const LEGAL_PAGES_PREFIX = 'legal-pages:'

/**
 * Seed RBAC entries for the new legal-pages collection.
 *
 * - Creates permission keys for legal-pages (idempotent — skips existing).
 * - Appends new keys to the three default roles (Editor, Reviewer, Publisher).
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }
  const legalPageKeys = ALL_PERMISSION_KEYS.filter((k) => k.startsWith(LEGAL_PAGES_PREFIX))
  await seedPermissionKeys(ctx, legalPageKeys)

  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await removePermissionKeysByPrefix({ db, payload, req }, 'legal-pages:%')
}
