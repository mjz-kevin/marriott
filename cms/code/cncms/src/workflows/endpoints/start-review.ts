/**
 * Start Review Endpoint — POST /api/reviews/start-review
 *
 * Allows a reviewer to explicitly start reviewing a document, transitioning
 * its workflowStatus from 'awaitingReview' to 'inReview'. Records the
 * reviewer's identity on the review document for audit purposes.
 *
 * Also supports "take over" — when another reviewer has already started,
 * a new reviewer can take over by passing `takeOver: true`.
 *
 * After this transition, the editor can no longer recall the submission.
 */

import type { CollectionSlug, PayloadHandler } from 'payload'
import {
  APIError,
  AuthenticationError,
  commitTransaction,
  initTransaction,
  killTransaction,
} from 'payload'

import { PERMISSION_KEYS } from '@/access/rbac/permission-keys'
import { resolveActiveRole } from '@/access/rbac/resolve-active-role'
import { updateWorkflowMetadata } from '@/workflows/updateWorkflowMetadata'

export const startReviewHandler: PayloadHandler = async (req) => {
  if (!req) {
    return Response.json({ error: 'Request is required' }, { status: 400 })
  }

  if (typeof req.json !== 'function') {
    return Response.json({ error: 'Request body is required' }, { status: 400 })
  }

  const { relatedCollection, relatedDocID, reviewDocID, takeOver } = (await req.json()) as {
    relatedCollection?: string
    relatedDocID?: number
    reviewDocID?: number
    takeOver?: boolean
  }

  if (!req.user) {
    throw new AuthenticationError()
  }

  if (!relatedCollection || !relatedDocID) {
    return Response.json(
      { error: 'relatedCollection and relatedDocID are required' },
      { status: 400 },
    )
  }

  // Verify the collection is a content page collection
  const keys = PERMISSION_KEYS[relatedCollection as keyof typeof PERMISSION_KEYS]
  if (!keys || !('approve' in keys)) {
    return Response.json(
      { error: `Collection '${relatedCollection}' does not support review` },
      { status: 400 },
    )
  }

  // Check approve permission (reviewers have the approve key)
  const rbac = await resolveActiveRole(req)
  if (!rbac.isAdmin) {
    if (!rbac.activeRole?.permissions.has(keys.approve)) {
      return Response.json(
        { error: 'You do not have permission to review documents in this collection.' },
        { status: 403 },
      )
    }
    rbac.matchedPermission = keys.approve
  }

  // Set userAction for audit trail
  req.context.userAction = takeOver ? 'takeOverReview' : 'startReview'

  try {
    await initTransaction(req)

    // Fetch the content document
    const doc = await req.payload.findByID({
      id: relatedDocID,
      collection: relatedCollection as CollectionSlug,
      depth: 0,
      req,
    })

    if (!doc) {
      throw new APIError('Document not found.', 404)
    }

    const workflowStatus = (doc as { workflowStatus?: string }).workflowStatus

    // Allow start when awaitingReview, or take-over when already inReview
    if (workflowStatus === 'inReview' && !takeOver) {
      throw new APIError(
        'This document is already being reviewed. Use "Take Over" if you want to continue.',
        400,
      )
    }

    if (workflowStatus !== 'awaitingReview' && workflowStatus !== 'inReview') {
      throw new APIError(
        'Document is not in a reviewable state. Only documents in "awaiting review" or "in review" state can be started.',
        400,
      )
    }

    // Self-action guard: reviewer cannot start reviewing their own submission
    const submittedById =
      typeof (doc as { submittedBy?: number | { id: number } }).submittedBy === 'number'
        ? (doc as { submittedBy: number }).submittedBy
        : ((doc as { submittedBy?: { id: number } }).submittedBy?.id ?? null)

    if (!rbac.isAdmin && submittedById === req.user.id) {
      throw new APIError('You cannot review your own submission.', 403)
    }

    // Transition the content document to inReview (if not already).
    // Uses updateWorkflowMetadata to avoid overwriting published content.
    if (workflowStatus === 'awaitingReview') {
      await updateWorkflowMetadata(req, relatedCollection as CollectionSlug, relatedDocID, {
        workflowStatus: 'inReview',
      })
    }

    // Record the reviewer on the review document and set reviewStatus
    if (reviewDocID) {
      await req.payload.update({
        id: reviewDocID,
        collection: 'reviews',
        data: { lastReviewedBy: req.user.id, reviewStatus: 'inReview' },
        req,
        overrideAccess: true,
      })
    }

    await commitTransaction(req)

    return Response.json({ success: true, workflowStatus: 'inReview' }, { status: 200 })
  } catch (err) {
    await killTransaction(req)

    if (err instanceof APIError) {
      return Response.json({ error: err.message }, { status: err.status })
    }
    if (err instanceof AuthenticationError) {
      return Response.json({ error: 'Unauthorized' }, { status: 401 })
    }

    return Response.json({ error: (err as Error).message || 'An error occurred' }, { status: 500 })
  }
}
