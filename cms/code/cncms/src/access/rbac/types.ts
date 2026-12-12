/**
 * RBAC type definitions for the permission system.
 *
 * Permission keys follow the pattern: `collection:action[:scope]`
 * - collection: The target collection slug
 * - action: CRUD action or workflow action (create/read/update/delete/submit/recall/approve/publish/unpublish)
 * - scope: Optional constraint qualifier (own, own-editable-draft, published, etc.)
 */

/** Standard CRUD + workflow actions */
export const PERMISSION_ACTIONS = [
  'create',
  'read',
  'update',
  'delete',
  'submit',
  'recall',
  'approve',
  'publish',
  'unpublish',
] as const

export type PermissionAction = (typeof PERMISSION_ACTIONS)[number]

/** Scope qualifiers that encode structural conditions into the permission key */
export const PERMISSION_SCOPES = [
  'own',
  'own-editable-draft',
  'own-record',
  'editable-draft',
  'workflow-in-review',
  'workflow-approved',
  'published',
  // compound scopes (self-guard + workflow state)
  'not-submitter-and-workflow-in-review',
  'not-submitter-and-workflow-approved',
] as const

export type PermissionScope = (typeof PERMISSION_SCOPES)[number]

/** Parsed representation of a permission key */
export interface ParsedPermissionKey {
  collection: string
  action: PermissionAction
  scope?: PermissionScope
}

import type { RbacRole, User } from '@/generated/payload-types'

/** ID type for rbac-roles collection (derived from generated types) */
export type RoleId = RbacRole['id']

/** ID type for users collection (derived from generated types) */
export type UserId = User['id']

/** A resolved role with its permission set */
export interface ResolvedRole {
  id: RoleId
  name: string
  slug: string
  permissions: Set<string>
}

/** Result of active role resolution, attached to req.context */
export interface RbacContext {
  /** The resolved active role (null for admin bypass) */
  activeRole: ResolvedRole | null
  /** Whether the user is an admin (bypasses both gates) */
  isAdmin: boolean
  /** The permission key that granted access (set by Gate 1) */
  matchedPermission?: string
}

/** Collection slugs that participate in the permission system (derived from PERMISSION_KEYS) */
export type { RbacCollectionSlug } from './permission-keys'

declare module 'payload' {
  interface PayloadRequest {
    rbac?: RbacContext
  }
}
