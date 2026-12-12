/**
 * Recall Endpoint — POST /api/reviews/recall
 *
 * Allows the submitter (or admin) to withdraw a document from review,
 * resetting it to draft state. Enforces RBAC permission check and
 * submitter identity verification.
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

export const recallHandler: PayloadHandler = async (req) => {
  if (!req) {
    return Response.json({ error: 'Request is required' }, { status: 400 })
  }

  if (typeof req.json !== 'function') {
    return Response.json({ error: 'Request body is required' }, { status: 400 })
  }

  const { relatedCollection, relatedDocID } = (await req.json()) as {
    relatedCollection?: string
    relatedDocID?: number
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

  // Verify the collection is a content page collection with recall permission
  const keys = PERMISSION_KEYS[relatedCollection as keyof typeof PERMISSION_KEYS]
  if (!keys || !('recall' in keys)) {
    return Response.json(
      { error: `Collection '${relatedCollection}' does not support recall` },
      { status: 400 },
    )
  }

  // Check recall permission
  const rbac = await resolveActiveRole(req)
  if (!rbac.isAdmin) {
    if (!rbac.activeRole?.permissions.has(keys.recall)) {
      return Response.json(
        { error: 'You do not have permission to recall submissions.' },
        { status: 403 },
      )
    }
    rbac.matchedPermission = keys.recall
  }

  // Set userAction for audit trail
  req.context.userAction = 'recall'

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
    if (workflowStatus !== 'awaitingReview') {
      throw new APIError(
        'Document is not in a recallable state. Only documents awaiting review can be recalled.',
        400,
      )
    }

    // Only the submitter or admin can recall
    const submittedById =
      typeof (doc as { submittedBy?: number | { id: number } }).submittedBy === 'number'
        ? (doc as { submittedBy: number }).submittedBy
        : ((doc as { submittedBy?: { id: number } }).submittedBy?.id ?? null)

    if (!rbac.isAdmin && submittedById !== req.user.id) {
      throw new APIError('Only the original submitter can recall this submission.', 403)
    }

    // No workflow-step completion guard here. The workflowStatus check above is
    // sufficient — once the reviewer approves, workflowStatus transitions to
    // 'approved' and recall is already blocked. Checking step.complete would
    // incorrectly block recall on re-submissions (published → new draft → inReview)
    // where steps carry stale `complete: true` from the previous publish cycle.

    // Fetch the workflow doc for resetting step completion after recall
    const workflowQuery = await req.payload.find({
      collection: 'workflows' as CollectionSlug,
      depth: 0,
      req,
      where: {
        and: [
          { 'doc.value': { equals: relatedDocID } },
          { 'doc.relationTo': { equals: relatedCollection } },
        ],
      },
      limit: 1,
    })

    const workflow = workflowQuery.docs[0] as
      | { id: number; steps?: Array<{ complete?: boolean; step?: string }> }
      | undefined

    // Reset the content document. Uses updateWorkflowMetadata to avoid
    // overwriting published content on the main row.
    await updateWorkflowMetadata(req, relatedCollection as CollectionSlug, relatedDocID, {
      workflowStatus: 'draft',
      submittedBy: null,
    })

    // Reset the review status back to initialized (pre-submission state)
    const reviewQuery = await req.payload.find({
      collection: 'reviews' as CollectionSlug,
      depth: 0,
      req,
      where: {
        and: [
          { 'relatedDoc.value': { equals: relatedDocID } },
          { 'relatedDoc.relationTo': { equals: relatedCollection } },
        ],
      },
      limit: 1,
      sort: '-createdAt',
    })

    if (reviewQuery.docs.length > 0) {
      const reviewDoc = reviewQuery.docs[0] as { id: number }
      await req.payload.update({
        id: reviewDoc.id,
        collection: 'reviews' as CollectionSlug,
        data: { status: 'awaitingRequest', lastReviewedBy: null, reviewStatus: 'initialized' },
        req,
        overrideAccess: true,
      })
    }

    // Reset workflow step completion
    if (workflow) {
      const resetSteps = (workflow.steps ?? []).map((s) => ({
        ...s,
        complete: false,
      })) as Array<{
        step?: 'contentReview' | 'readyToPublish'
        enteredOn?: string
        complete?: boolean | null
        id?: string | null
      }>
      await req.payload.update({
        id: workflow.id,
        collection: 'workflows' as CollectionSlug,
        data: { steps: resetSteps },
        req,
        overrideAccess: true,
      })
    }

    await commitTransaction(req)

    // Return the updated document
    const updatedDoc = await req.payload.findByID({
      id: relatedDocID,
      collection: relatedCollection as CollectionSlug,
      depth: 0,
    })

    return Response.json(updatedDoc, { status: 200 })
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
