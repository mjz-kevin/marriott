/**
 * Review Workflow Configuration
 *
 * Defines a single "Content Review" step using the
 * @payloadcms/plugin-publication-workflows plugin. Access control on the
 * review collection is delegated entirely to our RBAC Gate 1 system (Option B)
 * — the plugin's built-in role check is overridden.
 *
 * Plugin hooks are used to:
 * - Record `submittedBy` on the content document when review is requested
 * - Enforce self-action guards (Gate 2) via custom endpoint middleware
 */

import type { Access, CollectionSlug, PayloadRequest, Where } from 'payload'
import { APIError } from 'payload'
import { ReviewWorkflowStep } from '@payloadcms/plugin-publication-workflows'

import type { Review, User } from '@/generated/payload-types'
import type { WorkflowStatus } from '@/fields/workflowStatus'
import { CONTENT_PAGE_COLLECTIONS, PERMISSION_KEYS } from '@/access/rbac'
import { resolveActiveRole } from '@/access/rbac/resolve-active-role'
import { updateWorkflowMetadata } from '@/workflows/updateWorkflowMetadata'

/** Shared shape for content docs with workflow fields (used in hook type assertions) */
interface ContentDocWithWorkflow {
  id: number
  workflowStatus?: WorkflowStatus | null
  submittedBy?: number | User | null
}

// All :approve permission keys across content page collections
const APPROVE_KEYS = CONTENT_PAGE_COLLECTIONS.map((slug) => PERMISSION_KEYS[slug].approve)
const WORKFLOW_IN_REVIEW_KEYS = CONTENT_PAGE_COLLECTIONS.map(
  (slug) => PERMISSION_KEYS[slug].readWorkflowInReview,
)

/** Check if the resolved role has any of the given permission keys */
function hasAny(permissions: Set<string>, keys: string[]): boolean {
  return keys.some((k) => permissions.has(k))
}

// ---------------------------------------------------------------------------
// Review collection access — delegated to RBAC Gate 1
// ---------------------------------------------------------------------------

/**
 * Read access for the reviews collection.
 * - Admins: full access
 * - Users with `:approve` permission on ANY content page collection: see
 *   active reviews (not completed)
 * - Users with `:read:workflow-in-review`: see their own active submissions
 * - Otherwise: denied
 *
 * Uses `reviewStatus` as the single source of truth for filtering.
 * Completed reviews (content already published) are hidden from the list.
 */
const reviewReadAccess: Access = async ({ req }) => {
  const user = req.user
  if (!user) return false

  const rbac = await resolveActiveRole(req)
  if (rbac.isAdmin) return true
  if (!rbac.activeRole) return false

  const { permissions } = rbac.activeRole

  // Reviewer can see all active reviews (not completed or initialized)
  if (hasAny(permissions, APPROVE_KEYS)) {
    const where: Where = {
      and: [
        { reviewStatus: { not_equals: 'completed' } },
        { reviewStatus: { not_equals: 'initialized' } },
      ],
    }
    return where
  }

  // Editor can see their own active submissions (to check status)
  if (hasAny(permissions, WORKFLOW_IN_REVIEW_KEYS)) {
    const where: Where = {
      and: [
        { reviewStatus: { not_equals: 'completed' } },
        { reviewStatus: { not_equals: 'initialized' } },
        { 'requestedBy.value': { equals: user.id } },
      ],
    }
    return where
  }

  return false
}

/**
 * Update access for reviews — only users with approve permission.
 * The plugin's endpoints (approve, request-changes) call payload.update on
 * the review doc, so this gate controls who can approve/request changes.
 */
const reviewUpdateAccess: Access = async ({ req }) => {
  const user = req.user
  if (!user) return false

  const rbac = await resolveActiveRole(req)
  if (rbac.isAdmin) return true
  if (!rbac.activeRole) return false

  return hasAny(rbac.activeRole.permissions, APPROVE_KEYS)
}

/**
 * Delete access — admin only (reviews are managed by the plugin).
 */
const reviewDeleteAccess: Access = ({ req }) => {
  return Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin)
}

// ---------------------------------------------------------------------------
// Workflow step hooks — record submittedBy on content doc
// ---------------------------------------------------------------------------

/**
 * beforeRequestReview: populate `submittedBy` on the content document.
 * This is called before the review status changes to `awaitingReview`.
 *
 * Note: We do NOT update the review doc here — that would cause a double-update
 * (our update + plugin's own update), which triggers Payload's "Document modified"
 * stale-data warning. Instead, `reviewBeforeChange` handles setting `reviewStatus`
 * when the plugin transitions the review doc's `status` to `awaitingReview`.
 */
const onBeforeRequestReview = async ({
  collection,
  docID,
  req,
}: {
  collection: string
  docID: number | string
  req: PayloadRequest
  workflowDocID: number | string
}) => {
  if (!req.user?.id) return

  // Set userAction for audit trail
  req.context.userAction = 'submitForReview'

  // Ensure RBAC context is resolved for audit trail. The plugin's endpoint
  // bypasses Gate 1, so req.rbac may not be populated yet.
  const rbac = await resolveActiveRole(req)
  const keys = PERMISSION_KEYS[collection as keyof typeof PERMISSION_KEYS]
  if (keys && 'submit' in keys && !rbac.isAdmin) {
    rbac.matchedPermission = keys.submit
  }

  // Use updateWorkflowMetadata to avoid overwriting published content.
  await updateWorkflowMetadata(req, collection as CollectionSlug, docID as number, {
    workflowStatus: 'awaitingReview',
    submittedBy: req.user.id,
  })
}

/**
 * afterChangesRequested: clear `submittedBy` on content doc and `lastReviewedBy`
 * on the review doc so the editor can resubmit fresh.
 */
const onAfterChangesRequested = async ({
  req,
  reviewDocID,
}: {
  req: PayloadRequest
  reviewDocID: number | string
}) => {
  const review = await req.payload.findByID({
    id: reviewDocID,
    collection: 'reviews',
    depth: 0,
    req,
  })

  const relatedDoc = (review as Review).relatedDoc

  // Set userAction for audit trail
  req.context.userAction = 'requestChanges'

  // Ensure RBAC context is resolved for audit trail. The plugin's endpoint
  // bypasses Gate 1, so req.rbac may not be populated yet.
  const rbac = await resolveActiveRole(req)
  if (relatedDoc?.relationTo) {
    const keys = PERMISSION_KEYS[relatedDoc.relationTo as keyof typeof PERMISSION_KEYS]
    if (keys && 'approve' in keys && !rbac.isAdmin) {
      rbac.matchedPermission = keys.approve
    }
  }
  if (relatedDoc?.value && relatedDoc?.relationTo) {
    const docId =
      typeof relatedDoc.value === 'number'
        ? relatedDoc.value
        : (relatedDoc.value as { id: number }).id

    // Use updateWorkflowMetadata to avoid overwriting published content.
    await updateWorkflowMetadata(req, relatedDoc.relationTo as CollectionSlug, docId, {
      workflowStatus: 'draft',
      submittedBy: null,
    })
  }

  // Clear lastReviewedBy and update status/reviewStatus on the review doc.
  // Setting `status` here (server-side) mirrors how the approve endpoint sets
  // `status: 'approved'`, so the client can simply reload after the endpoint.
  await req.payload.update({
    id: reviewDocID,
    collection: 'reviews',
    data: { lastReviewedBy: null, reviewStatus: 'changesRequested', status: 'changesRequested' },
    req,
    overrideAccess: true,
  })
}

// ---------------------------------------------------------------------------
// Review collection beforeChange hook — defense-in-depth for start-review gate
// ---------------------------------------------------------------------------

/**
 * Ensures that when a review doc's status changes to `approved` or
 * `changesRequested`, the related content document's workflowStatus is
 * already `inReview`. If it's still `awaitingReview`, auto-transitions it.
 *
 * Also enforces reviewer lock: once `lastReviewedBy` is set on the review
 * doc, only that reviewer (or admin) can approve/request changes.
 * If another reviewer wants to take action, they must "Take Over" first
 * (which updates `lastReviewedBy` via the start-review endpoint).
 */
const reviewBeforeChange: import('payload').CollectionBeforeChangeHook = async ({
  data,
  originalDoc,
  req,
}) => {
  // Only act on status transitions
  const newStatus = data?.status as Review['status'] | undefined
  const oldStatus = (originalDoc as Review)?.status
  if (!newStatus || newStatus === oldStatus) return data

  // When plugin transitions to awaitingReview (re-submission), reset review lifecycle fields.
  // matchedPermission is already set to :submit by onBeforeRequestReview for the normal path.
  if (newStatus === 'awaitingReview') {
    data.reviewStatus = 'awaitingReview'
    data.lastReviewedBy = null
    return data
  }

  if (newStatus !== 'approved' && newStatus !== 'changesRequested') return data

  // Set userAction for audit trail
  req.context.userAction = newStatus === 'approved' ? 'approve' : 'requestChanges'

  // Require non-empty feedback when requesting changes.
  // `data` is partial (changed fields only), so fall back to originalDoc for
  // the case where feedback was saved separately before the status transition.
  if (newStatus === 'changesRequested') {
    const feedback = (data.feedback ?? (originalDoc as Review)?.feedback) as
      | Array<{ topic?: string }>
      | undefined
      | null
    const hasValidFeedback =
      Array.isArray(feedback) &&
      feedback.some((entry) => typeof entry?.topic === 'string' && entry.topic.trim().length > 0)
    if (!hasValidFeedback) {
      throw new APIError(
        'At least one feedback point with a non-blank topic is required when requesting changes.',
        400,
      )
    }
  }

  const relatedDoc = (originalDoc as Review)?.relatedDoc
  if (!relatedDoc?.value || !relatedDoc?.relationTo) return data

  // Ensure RBAC context has matchedPermission for audit trail.
  // reviewUpdateAccess resolves activeRole but doesn't record which :approve key matched.
  const rbac = await resolveActiveRole(req)
  if (relatedDoc.relationTo) {
    const keys = PERMISSION_KEYS[relatedDoc.relationTo as keyof typeof PERMISSION_KEYS]
    if (keys && 'approve' in keys && !rbac.isAdmin) {
      rbac.matchedPermission = keys.approve
    }
  }

  const docId =
    typeof relatedDoc.value === 'number'
      ? relatedDoc.value
      : (relatedDoc.value as ContentDocWithWorkflow).id

  const contentDoc = (await req.payload.findByID({
    id: docId,
    collection: relatedDoc.relationTo as CollectionSlug,
    depth: 0,
    req,
  })) as ContentDocWithWorkflow

  // Auto-transition if still awaiting review (defense-in-depth).
  // Uses updateWorkflowMetadata to avoid overwriting published content.
  if (contentDoc.workflowStatus === 'awaitingReview') {
    await updateWorkflowMetadata(req, relatedDoc.relationTo as CollectionSlug, contentDoc.id, {
      workflowStatus: 'inReview',
    })
  }

  // Reviewer lock: only the reviewer who last started/took over can approve/request changes.
  // If another reviewer wants to act, they must use "Take Over" first (which updates lastReviewedBy).
  const lastReviewedBy = (originalDoc as { lastReviewedBy?: number | User | null }).lastReviewedBy
  const reviewerId =
    typeof lastReviewedBy === 'number'
      ? lastReviewedBy
      : ((lastReviewedBy as User | null)?.id ?? null)

  const isAdmin = Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin)
  if (reviewerId && !isAdmin && reviewerId !== req.user?.id) {
    throw new APIError(
      'This review is currently assigned to another reviewer. Please use "Take Over" before taking action.',
      403,
    )
  }

  // Persist reviewStatus on the review doc to match the lifecycle transition
  if (newStatus === 'approved') {
    data.reviewStatus = 'approved'
  } else if (newStatus === 'changesRequested') {
    data.reviewStatus = 'changesRequested'
  }

  return data
}

// ---------------------------------------------------------------------------
// Review collection afterChange hook — detect approval to update content doc
// ---------------------------------------------------------------------------

/**
 * When the review status changes to `approved`, update the content document's
 * `workflowStatus` to `approved`. The plugin's approve endpoint doesn't
 * provide a dedicated hook, so we detect it here.
 */
const reviewAfterChange: import('payload').CollectionAfterChangeHook = async ({
  doc,
  previousDoc,
  req,
}) => {
  // Only act when status transitions to 'approved'
  if (doc.status !== 'approved' || previousDoc?.status === 'approved') return doc

  const relatedDoc = (doc as Review).relatedDoc
  if (!relatedDoc?.value || !relatedDoc?.relationTo) return doc

  // relatedDoc.value may be populated (full object) or a raw ID depending on depth
  const docId =
    typeof relatedDoc.value === 'number'
      ? relatedDoc.value
      : (relatedDoc.value as ContentDocWithWorkflow).id

  // Use updateWorkflowMetadata to avoid overwriting published content.
  await updateWorkflowMetadata(req, relatedDoc.relationTo as CollectionSlug, docId, {
    workflowStatus: 'approved',
  })

  return doc
}

// ---------------------------------------------------------------------------
// Export workflow config
// ---------------------------------------------------------------------------

export const contentReviewStep = new ReviewWorkflowStep({
  name: 'contentReview',
  label: 'Content Review',
  hooks: {
    beforeRequestReview: [onBeforeRequestReview],
    afterChangesRequested: [onAfterChangesRequested],
  },
  reviewCollection: {
    admin: {
      group: {
        zh: '工作流',
        en: 'Workflow',
      },
    },
    graphQL: { singularName: 'Review' },
    labels: {
      singular: { en: 'Review', zh: '待审核' },
      plural: { en: 'Reviews', zh: '待审核列表' },
    },
    access: {
      read: reviewReadAccess,
      update: reviewUpdateAccess,
      delete: reviewDeleteAccess,
      // create is always false (managed by plugin)
    },
    // NOTE: Do NOT add endpoints here — deepMerge replaces arrays, which
    // would wipe the plugin's built-in endpoints. Custom endpoints are
    // appended in rbacPublishButtonPlugin instead.
    hooks: {
      beforeChange: [reviewBeforeChange],
      afterChange: [reviewAfterChange],
    },
    disableBulkEdit: true,
  },
})

/**
 * The review workflow config to pass to publicationWorkflowsPlugin.
 * Single step: "Content Review".
 */
export const reviewWorkflow = {
  steps: [contentReviewStep],
}
