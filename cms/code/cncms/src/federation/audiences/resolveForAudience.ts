import type { Payload } from 'payload'

import type { CacheManager } from '@/plugins/cache-manager'

import { matchAudiencesForDoc } from './matchAudiences'
import { collectAudienceRefs, resolveDocAudiences } from './resolveDocAudiences'
import type { AudienceContext } from './types'

/**
 * The audience resolve step: given an already-fetched doc and the viewer's
 * context, return the doc with variant overlays collapsed and targeted blocks
 * filtered for this viewer.
 *
 * This is the unit the performance budget covers — everything *after* the doc
 * is fetched and *before* it is returned to the frontend. It does no work
 * proportional to the total audience count: it evaluates only the audiences the
 * doc itself references (`collectAudienceRefs`), so it stays under budget with
 * the `audiences` collection at tens of thousands.
 */
export const resolveDocForAudience = async <T>(
  cache: CacheManager,
  payload: Payload,
  doc: T,
  context: AudienceContext,
): Promise<T> => {
  const refIds = collectAudienceRefs(doc)
  const { matchedAudienceIds, audienceSpecificity } = await matchAudiencesForDoc(
    cache,
    payload,
    context,
    refIds,
  )
  return resolveDocAudiences(doc, { context, matchedAudienceIds, audienceSpecificity })
}
