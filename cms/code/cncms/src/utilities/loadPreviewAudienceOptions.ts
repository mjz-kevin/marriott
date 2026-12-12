import { headers as nextHeaders } from 'next/headers'

import type { AudienceOption } from '@/components/PreviewAudiencePicker'
import { collectAudienceRefs } from '@/federation/audiences/resolveDocAudiences'
import getCMS from '@/utilities/getCMS'

/**
 * Walks a fetched preview doc, collects every audience referenced by
 * `*AudVar` overlays or `audienceTargeting` blocks, and returns the matching
 * active audiences sorted by most-recently-updated — the shape the preview
 * banner's picker expects. Returns `[]` when the doc references no audiences,
 * which the banner uses as a signal to hide the picker entirely.
 */
export const loadPreviewAudienceOptions = async (doc: unknown): Promise<AudienceOption[]> => {
  const ids = collectAudienceRefs(doc)
  if (ids.length === 0) return []

  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'audiences',
    where: {
      and: [{ id: { in: ids } }, { activeInd: { equals: true } }],
    },
    sort: '-updatedAt',
    depth: 0,
    limit: ids.length,
    pagination: false,
    user,
    overrideAccess: false,
  })

  return result.docs.map((d) => ({ id: d.id, label: d.name }))
}
