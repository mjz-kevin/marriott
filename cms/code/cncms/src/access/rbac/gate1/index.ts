/**
 * Gate 1 — Access Control Factory
 *
 * Creates Payload access control functions that check the user's active role
 * permission set and apply scope constraints.
 *
 * Usage:
 * ```ts
 * import { createCollectionAccess } from '@/access/rbac/gate1'
 *
 * const access = createCollectionAccess({
 *   read: ['page-layouts:read:own', 'page-layouts:read:published'],
 *   create: ['page-layouts:create'],
 *   update: ['page-layouts:update:own-editable-draft'],
 *   delete: ['page-layouts:delete:own-editable-draft'],
 * })
 * ```
 */

import type { Access, AccessResult, PayloadRequest, Where } from 'payload'

import { parsePermissionKey } from '../permission-keys'
import { resolveActiveRole } from '../resolve-active-role'
import type { RbacContext } from '../types'

import { SCOPE_CONSTRAINTS } from './scope-constraints'

/** Permission keys grouped by Payload CRUD action */
export interface CollectionAccessConfig {
  create?: string[]
  read?: string[]
  update?: string[]
  delete?: string[]
}

interface CollectionAccessFunctions {
  create: Access
  read: Access
  update: Access
  delete: Access
}

/**
 * Creates a full set of Payload access functions for a collection.
 * Each action checks the user's active role for matching permission keys
 * and applies scope constraints as query filters.
 */
export function createCollectionAccess(config: CollectionAccessConfig): CollectionAccessFunctions {
  return {
    create: buildAccessFn(config.create ?? []),
    read: buildAccessFn(config.read ?? []),
    update: buildAccessFn(config.update ?? []),
    delete: buildAccessFn(config.delete ?? []),
  }
}

/**
 * Creates a single access function for one CRUD action.
 * Exported for cases where only specific actions need RBAC (e.g., custom workflows).
 */
export function buildAccessFn(permissionKeys: string[]): Access {
  return async ({ req }): Promise<AccessResult> => {
    // Unauthenticated — deny
    if (!req.user) return false

    // Resolve active role (cached on req.context)
    const rbacCtx = await resolveActiveRole(req)

    // Admin bypass
    if (rbacCtx.isAdmin) return true

    // No active role or no roles assigned — deny
    if (!rbacCtx.activeRole) return false

    // Check which permission keys match the active role
    const matchingKeys = permissionKeys.filter((key) => rbacCtx.activeRole!.permissions.has(key))

    if (matchingKeys.length === 0) return false

    // Build scope constraints from matching keys
    const constraints = buildScopeConstraints(matchingKeys, req)

    // Record the first matched permission for audit trail
    setMatchedPermission(rbacCtx, matchingKeys[0])

    // If any key is unscoped, grant full access (no constraint)
    if (constraints === true) return true

    // Return OR'd constraints
    return constraints
  }
}

/**
 * Builds query constraints from matching permission keys.
 * Returns `true` if any key is unscoped (no constraint needed).
 * Returns a Where clause if all keys are scoped (OR'd together).
 */
function buildScopeConstraints(matchingKeys: string[], req: PayloadRequest): true | Where {
  const whereConditions: Where[] = []

  for (const key of matchingKeys) {
    const parsed = parsePermissionKey(key)
    if (!parsed) continue

    // No scope — unscoped permission grants full access
    if (!parsed.scope) return true

    // Get the scope constraint function
    const constraintFn = SCOPE_CONSTRAINTS[parsed.scope]
    if (constraintFn) {
      whereConditions.push(constraintFn(req))
    }
  }

  // If no constraints were generated (shouldn't happen), deny
  if (whereConditions.length === 0) return { id: { equals: -1 } }

  // Single constraint — return directly
  if (whereConditions.length === 1) return whereConditions[0]

  // Multiple constraints — OR them together
  return { or: whereConditions }
}

function setMatchedPermission(ctx: RbacContext, key: string): void {
  ctx.matchedPermission = key
}
