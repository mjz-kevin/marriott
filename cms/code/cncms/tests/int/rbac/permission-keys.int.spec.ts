/**
 * Unit tests for the permission key registry.
 * Tests pure functions — no database or Payload instance needed.
 */
import { describe, it, expect } from 'vitest'

import {
  ALL_PERMISSION_KEYS,
  CONTENT_PAGE_COLLECTIONS,
  getEditorPermissions,
  getPublisherPermissions,
  getReviewerPermissions,
  parsePermissionKey,
  PERMISSION_KEYS,
} from '@/access/rbac'

describe('Permission Key Registry', () => {
  describe('ALL_PERMISSION_KEYS', () => {
    it('contains no duplicate keys', () => {
      const unique = new Set(ALL_PERMISSION_KEYS)
      expect(unique.size).toBe(ALL_PERMISSION_KEYS.length)
    })

    it('has a reasonable number of keys', () => {
      // 5 content-page collections × 13 keys + sandbox(4) + media(3) + audiences(3)
      // + audience-parameters(3) + users(2) + rbac-perms(4) + rbac-roles(4) + audit(1)
      expect(ALL_PERMISSION_KEYS.length).toBeGreaterThan(70)
    })

    it('every key matches the collection:action[:scope] format', () => {
      for (const key of ALL_PERMISSION_KEYS) {
        const parsed = parsePermissionKey(key)
        expect(parsed, `Key "${key}" should be parseable`).not.toBeNull()
        expect(parsed!.collection).toBeTruthy()
        expect(parsed!.action).toBeTruthy()
      }
    })
  })

  describe('PERMISSION_KEYS structure', () => {
    it('content page collections have symmetric key sets', () => {
      const referenceKeys = Object.keys(PERMISSION_KEYS['page-layouts'])

      for (const collection of CONTENT_PAGE_COLLECTIONS) {
        const collectionKeys = Object.keys(PERMISSION_KEYS[collection])
        expect(collectionKeys).toEqual(referenceKeys)
      }
    })

    it('dimension collections have symmetric key sets', () => {
      const audienceKeys = Object.keys(PERMISSION_KEYS['audiences'])
      const paramKeys = Object.keys(PERMISSION_KEYS['audience-parameters'])
      expect(paramKeys).toEqual(audienceKeys)
    })

    it('content page keys include all workflow actions', () => {
      const keys = PERMISSION_KEYS['page-layouts']
      expect(keys.submit).toBe('page-layouts:submit')
      expect(keys.recall).toBe('page-layouts:recall')
      expect(keys.approve).toBe('page-layouts:approve:not-submitter-and-workflow-in-review')
      expect(keys.approveAny).toBe('page-layouts:approve:workflow-in-review')
      expect(keys.publish).toBe('page-layouts:publish:not-submitter-and-workflow-approved')
      expect(keys.publishAny).toBe('page-layouts:publish:workflow-approved')
      expect(keys.unpublish).toBe('page-layouts:unpublish')
    })
  })

  describe('parsePermissionKey', () => {
    it('parses unscoped key', () => {
      const result = parsePermissionKey('media:create')
      expect(result).toEqual({
        collection: 'media',
        action: 'create',
      })
    })

    it('parses scoped key with simple scope', () => {
      const result = parsePermissionKey('sandbox-pages:read:own')
      expect(result).toEqual({
        collection: 'sandbox-pages',
        action: 'read',
        scope: 'own',
      })
    })

    it('returns null for invalid keys', () => {
      expect(parsePermissionKey('')).toBeNull()
      expect(parsePermissionKey('no-action')).toBeNull()
      expect(parsePermissionKey('a:b:c:d')).toBeNull()
    })

    it('returns null for invalid action', () => {
      expect(parsePermissionKey('media:fly')).toBeNull()
    })
  })

  describe('parsePermissionKey', () => {
    it('parses compound scope (workflow-in-review)', () => {
      const result = parsePermissionKey('page-layouts:read:workflow-in-review')
      expect(result).toEqual({
        collection: 'page-layouts',
        action: 'read',
        scope: 'workflow-in-review',
      })
    })

    it('parses own-editable-draft scope', () => {
      const result = parsePermissionKey('page-layouts:update:own-editable-draft')
      expect(result).toEqual({
        collection: 'page-layouts',
        action: 'update',
        scope: 'own-editable-draft',
      })
    })

    it('parses compound self-guard scope (not-submitter-and-workflow-in-review)', () => {
      const result = parsePermissionKey('page-layouts:approve:not-submitter-and-workflow-in-review')
      expect(result).toEqual({
        collection: 'page-layouts',
        action: 'approve',
        scope: 'not-submitter-and-workflow-in-review',
      })
    })

    it('parses compound self-guard scope (not-submitter-and-workflow-approved)', () => {
      const result = parsePermissionKey('page-layouts:publish:not-submitter-and-workflow-approved')
      expect(result).toEqual({
        collection: 'page-layouts',
        action: 'publish',
        scope: 'not-submitter-and-workflow-approved',
      })
    })

    it('parses unscoped key', () => {
      const result = parsePermissionKey('audiences:create')
      expect(result).toEqual({
        collection: 'audiences',
        action: 'create',
      })
    })

    it('returns null for empty string', () => {
      expect(parsePermissionKey('')).toBeNull()
    })
  })

  describe('Default role permissions', () => {
    it('Editor has content page create/read/update:editable-draft/submit/recall but no delete', () => {
      const editorPerms = getEditorPermissions()
      const editorSet = new Set(editorPerms)

      // Has create
      expect(editorSet.has('page-layouts:create')).toBe(true)
      // Has unscoped read (all drafts, not just own)
      expect(editorSet.has('page-layouts:read')).toBe(true)
      // Has update editable-draft (all editable drafts, not just own)
      expect(editorSet.has('page-layouts:update:editable-draft')).toBe(true)
      // Does NOT have delete (editors cannot delete content pages)
      expect(editorSet.has('page-layouts:delete:editable-draft')).toBe(false)
      expect(editorSet.has('page-layouts:delete:own-editable-draft')).toBe(false)
      // Has update published (start new draft from published)
      expect(editorSet.has('page-layouts:update:published')).toBe(true)
      // Has submit
      expect(editorSet.has('page-layouts:submit')).toBe(true)
      // Has recall
      expect(editorSet.has('page-layouts:recall')).toBe(true)
      // Does NOT have narrow own-only keys (replaced by broader scopes)
      expect(editorSet.has('page-layouts:read:own')).toBe(false)
      expect(editorSet.has('page-layouts:update:own-editable-draft')).toBe(false)
      // Does NOT have approve
      expect(editorSet.has('page-layouts:approve:not-submitter-and-workflow-in-review')).toBe(false)
      // Does NOT have publish
      expect(editorSet.has('page-layouts:publish:not-submitter-and-workflow-approved')).toBe(false)
      expect(editorSet.has('page-layouts:publish:workflow-approved')).toBe(false)
    })

    it('Reviewer has approve (with self-guard) but not create/submit/publish', () => {
      const reviewerPerms = getReviewerPermissions()
      const reviewerSet = new Set(reviewerPerms)

      expect(reviewerSet.has('page-layouts:approve:not-submitter-and-workflow-in-review')).toBe(
        true,
      )
      expect(reviewerSet.has('page-layouts:read:workflow-in-review')).toBe(true)
      expect(reviewerSet.has('page-layouts:create')).toBe(false)
      expect(reviewerSet.has('page-layouts:submit')).toBe(false)
      expect(reviewerSet.has('page-layouts:publish:workflow-approved')).toBe(false)
    })

    it('Publisher has publishAny (no self-guard) but not create/approve', () => {
      const publisherPerms = getPublisherPermissions()
      const publisherSet = new Set(publisherPerms)

      // Publisher gets publishAny (workflow-approved, no self-guard)
      expect(publisherSet.has('page-layouts:publish:workflow-approved')).toBe(true)
      // Does NOT have publish with self-guard
      expect(publisherSet.has('page-layouts:publish:not-submitter-and-workflow-approved')).toBe(
        false,
      )
      expect(publisherSet.has('page-layouts:read:workflow-approved')).toBe(true)
      expect(publisherSet.has('page-layouts:create')).toBe(false)
      expect(publisherSet.has('page-layouts:approve:not-submitter-and-workflow-in-review')).toBe(
        false,
      )
    })

    it('Editor has media create/read/update', () => {
      const editorPerms = getEditorPermissions()
      const editorSet = new Set(editorPerms)

      expect(editorSet.has('media:create')).toBe(true)
      expect(editorSet.has('media:read')).toBe(true)
      expect(editorSet.has('media:update')).toBe(true)
    })

    it('All roles have users:read and users:update:own-record', () => {
      for (const getPerms of [
        getEditorPermissions,
        getReviewerPermissions,
        getPublisherPermissions,
      ]) {
        const perms = new Set(getPerms())
        expect(perms.has('users:read')).toBe(true)
        expect(perms.has('users:update:own-record')).toBe(true)
      }
    })

    it('All roles have sandbox CRUD for own pages', () => {
      for (const getPerms of [
        getEditorPermissions,
        getReviewerPermissions,
        getPublisherPermissions,
      ]) {
        const perms = new Set(getPerms())
        expect(perms.has('sandbox-pages:create')).toBe(true)
        expect(perms.has('sandbox-pages:read:own')).toBe(true)
        expect(perms.has('sandbox-pages:update:own')).toBe(true)
        expect(perms.has('sandbox-pages:delete:own')).toBe(true)
      }
    })

    it('Editor has full audiences permissions and read-only audience-parameters', () => {
      const editorPerms = getEditorPermissions()
      const editorSet = new Set(editorPerms)

      expect(editorSet.has('audiences:create')).toBe(true)
      expect(editorSet.has('audiences:read')).toBe(true)
      expect(editorSet.has('audiences:update')).toBe(true)

      expect(editorSet.has('audience-parameters:read')).toBe(true)
      expect(editorSet.has('audience-parameters:create')).toBe(false)
      expect(editorSet.has('audience-parameters:update')).toBe(false)
    })

    it('Reviewer and Publisher only have audience read', () => {
      for (const getPerms of [getReviewerPermissions, getPublisherPermissions]) {
        const perms = new Set(getPerms())
        for (const slug of ['audiences', 'audience-parameters'] as const) {
          expect(perms.has(`${slug}:read`)).toBe(true)
          expect(perms.has(`${slug}:create`)).toBe(false)
          expect(perms.has(`${slug}:update`)).toBe(false)
        }
      }
    })

    it('No role has RBAC or audit-log permissions (admin-only)', () => {
      for (const getPerms of [
        getEditorPermissions,
        getReviewerPermissions,
        getPublisherPermissions,
      ]) {
        const perms = new Set(getPerms())
        expect(perms.has('rbac-permissions:read')).toBe(false)
        expect(perms.has('rbac-roles:read')).toBe(false)
        expect(perms.has('audit-logs:read')).toBe(false)
      }
    })
  })
})
