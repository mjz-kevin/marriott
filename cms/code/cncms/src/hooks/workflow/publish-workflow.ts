/**
 * Publication Workflow Hooks for Content Collections
 *
 * These hooks maintain the `workflowStatus` field and enforce
 * publish-permission checks as defense-in-depth.
 *
 * Self-action guards (preventing users from publishing their own submissions)
 * are handled by Gate 1 scope constraints — see `not-submitter-and-workflow-approved`
 * scope in `scope-constraints.ts`.
 */

import type { CollectionAfterChangeHook, CollectionBeforeChangeHook, CollectionSlug } from 'payload'
import { APIError } from 'payload'

import { PERMISSION_KEYS } from '@/access/rbac/permission-keys'
import { resolveActiveRole } from '@/access/rbac/resolve-active-role'
import {
  revalidateFrontendAfterPublish,
  type FrontendRevalidationCollectionConfig,
} from '@/utilities/frontendRevalidation'

type FrontendRevalidationPublishArgs = {
  collectionSlug: string
  frontendRevalidation: FrontendRevalidationCollectionConfig
  slug?: string
}

type PublishDoc = {
  _status?: unknown
  slug?: unknown
}

function readSlug(value: unknown): string | undefined {
  return typeof value === 'string' && value.trim().length > 0 ? value.trim() : undefined
}

export function buildFrontendRevalidationArgsForPublish({
  collectionSlug,
  doc,
  frontendRevalidation,
}: {
  collectionSlug: string
  doc: PublishDoc
  frontendRevalidation?: FrontendRevalidationCollectionConfig
}): FrontendRevalidationPublishArgs | null {
  if (doc._status !== 'published' || !frontendRevalidation) {
    return null
  }

  if (frontendRevalidation.requiresSlug) {
    const slug = readSlug(doc.slug)
    return slug ? { collectionSlug, frontendRevalidation, slug } : null
  }

  return { collectionSlug, frontendRevalidation }
}

/**
 * beforeChange hook that:
 * 1. Verifies the user has a publish permission key before publishing
 *    (defense-in-depth — Gate 1 scope already handles this)
 * 2. Sets `workflowStatus: 'published'` when the doc transitions to published
 * 3. Resets `workflowStatus` to 'draft' when a published doc is saved as draft
 *    (new draft version)
 */
export const publishWorkflowBeforeChange: CollectionBeforeChangeHook = async ({
  collection,
  context,
  data,
  originalDoc,
  req,
  operation,
}) => {
  if (operation !== 'create' && operation !== 'update') return data

  // Workflow-internal updates save metadata to the versions table via draft:true.
  // Without this guard, the isDraftingFromPublished branch would reset
  // workflowStatus when the latest version happens to be the published one
  // (e.g., submit-for-review immediately after publish with no draft edits).
  if (context.workflowInternalUpdate) return data

  const wasPublished = originalDoc?._status === 'published'
  const isPublishing = data._status === 'published' && !wasPublished
  const isDraftingFromPublished = data._status !== 'published' && wasPublished

  if (isPublishing) {
    // Defense-in-depth: verify the acting user has a publish permission key.
    // Runs on create as well as update — otherwise a low-priv author can publish
    // by setting `_status: 'published'` directly on creation, since the publish
    // permission would only ever be checked on a subsequent update.
    // System contexts (no authenticated user — seeds, migrations, internal
    // overrideAccess writes) are trusted and skip the check.
    if (req.user) {
      // When drafts are enabled, originalDoc is the latest *version* (possibly a
      // draft), not the main table row. "Revert to Published" in the admin UI sends
      // the published body via PATCH, which looks like a draft→published transition
      // here even though the main table row is already published. Check the main
      // table to distinguish a genuine first-publish from a revert.
      let alreadyPublishedInMain = false
      if (operation === 'update' && originalDoc?.id != null && collection.versions?.drafts) {
        const mainDoc = await req.payload.findByID({
          id: originalDoc.id,
          collection: collection.slug as CollectionSlug,
          depth: 0,
          overrideAccess: true,
          req,
        })
        alreadyPublishedInMain = (mainDoc as { _status?: string } | null)?._status === 'published'
      }

      if (!alreadyPublishedInMain) {
        const slug = collection.slug as CollectionSlug
        const keys = PERMISSION_KEYS[slug as keyof typeof PERMISSION_KEYS]
        if (keys && 'publishAny' in keys) {
          const rbacCtx = await resolveActiveRole(req)
          if (
            !rbacCtx.isAdmin &&
            !rbacCtx.activeRole?.permissions.has(keys.publishAny) &&
            !rbacCtx.activeRole?.permissions.has(keys.publish)
          ) {
            throw new APIError('You do not have permission to publish this document.', 403)
          }
        }
      }
    }

    data.workflowStatus = 'published'
  }

  if (isDraftingFromPublished) {
    // Starting a new draft from a published doc resets the workflow.
    // Note: unpublish permission is enforced by the custom /unpublish endpoint,
    // NOT here — this branch also fires when an editor saves a new draft on a
    // published doc, which only requires updatePublished (not unpublish).
    data.workflowStatus = 'draft'
    data.submittedBy = null
  }

  return data
}

/**
 * afterChange hook that marks associated review docs as `completed`
 * when the content document is published.
 *
 * Targets only approved review docs — not the freshly pre-staged
 * `awaitingRequest` review doc created by the plugin's resetWorkflow hook.
 */
export const publishWorkflowAfterChange: CollectionAfterChangeHook = async ({
  collection,
  doc,
  previousDoc,
  req,
}) => {
  if (doc._status !== 'published') return doc

  const revalidationArgs = buildFrontendRevalidationArgsForPublish({
    collectionSlug: collection.slug,
    doc,
    frontendRevalidation: collection.custom?.frontendRevalidation,
  })

  if (previousDoc?._status !== 'published') {
    const reviewQuery = await req.payload.find({
      collection: 'reviews' as CollectionSlug,
      depth: 0,
      req,
      where: {
        and: [
          { 'relatedDoc.value': { equals: doc.id } },
          { 'relatedDoc.relationTo': { equals: collection.slug } },
          { status: { equals: 'approved' } },
        ],
      },
      pagination: false,
    })

    for (const review of reviewQuery.docs) {
      await req.payload.update({
        id: (review as { id: number }).id,
        collection: 'reviews' as CollectionSlug,
        data: { reviewStatus: 'completed' },
        req,
        overrideAccess: true,
      })
    }
  }

  if (revalidationArgs) {
    revalidateFrontendAfterPublish({
      ...revalidationArgs,
      docId: doc.id,
      logger: req.payload.logger,
    })
  }

  return doc
}
