/**
 * Unpublish Endpoint — POST /api/{collection}/unpublish
 *
 * RBAC-gated endpoint that transitions a published document back to draft.
 * Enforces the `{collection}:unpublish` permission key so that the action
 * cannot be performed via direct API calls without proper authorization.
 *
 * This is intentionally separate from the beforeChange hook because the
 * published→draft transition also fires when an editor saves a new draft
 * on a published doc (which only requires updatePublished, not unpublish).
 */

import type { CollectionSlug, PayloadHandler } from 'payload'
import { APIError, AuthenticationError } from 'payload'

import { PERMISSION_KEYS } from '@/access/rbac/permission-keys'
import { resolveActiveRole } from '@/access/rbac/resolve-active-role'

export const unpublishHandler: PayloadHandler = async (req) => {
  if (!req) {
    return Response.json({ error: 'Request is required' }, { status: 400 })
  }

  if (typeof req.json !== 'function') {
    return Response.json({ error: 'Request body is required' }, { status: 400 })
  }

  if (!req.user) {
    throw new AuthenticationError()
  }

  const { id } = (await req.json()) as { id?: number }

  if (!id) {
    return Response.json({ error: 'id is required' }, { status: 400 })
  }

  // Derive the collection slug from the request URL
  const collectionSlug = req.payload.collections
    ? Object.keys(req.payload.collections).find((slug) =>
        req.url?.includes(`/api/${slug}/unpublish`),
      )
    : undefined

  if (!collectionSlug) {
    return Response.json({ error: 'Could not determine collection' }, { status: 400 })
  }

  // Verify the collection has an unpublish permission key
  const keys = PERMISSION_KEYS[collectionSlug as keyof typeof PERMISSION_KEYS]
  if (!keys || !('unpublish' in keys)) {
    return Response.json(
      { error: `Collection '${collectionSlug}' does not support unpublish` },
      { status: 400 },
    )
  }

  // Check unpublish permission
  const rbac = await resolveActiveRole(req)
  if (!rbac.isAdmin) {
    if (!rbac.activeRole?.permissions.has(keys.unpublish)) {
      return Response.json(
        { error: 'You do not have permission to unpublish this document.' },
        { status: 403 },
      )
    }
    rbac.matchedPermission = keys.unpublish
  }

  // Set userAction for audit trail
  req.context.userAction = 'unpublish'

  try {
    // Fetch the document and verify it is currently published
    const doc = await req.payload.findByID({
      id,
      collection: collectionSlug as CollectionSlug,
      depth: 0,
      draft: true,
      req,
    })

    if (!doc) {
      throw new APIError('Document not found.', 404)
    }

    if ((doc as { _status?: string })._status !== 'published') {
      throw new APIError('Document is not published.', 400)
    }

    // Perform the unpublish — overrideAccess is safe since we already checked RBAC.
    // Use unpublishAllLocales instead of draft:true so the main row is actually
    // updated (draft:true only writes to the versions table, leaving the main row
    // published). This matches Payload's own tested unpublish pattern.
    const updatedDoc = await req.payload.update({
      id,
      collection: collectionSlug as CollectionSlug,
      data: { _status: 'draft' },
      depth: 0,
      unpublishAllLocales: true,
      req,
      overrideAccess: true,
    })

    return Response.json(updatedDoc, { status: 200 })
  } catch (err) {
    if (err instanceof APIError) {
      return Response.json({ error: err.message }, { status: err.status })
    }
    if (err instanceof AuthenticationError) {
      return Response.json({ error: 'Unauthorized' }, { status: 401 })
    }

    return Response.json({ error: (err as Error).message || 'An error occurred' }, { status: 500 })
  }
}
