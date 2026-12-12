import { headers as nextHeaders } from 'next/headers'

import { countLeaves } from '@/federation/audiences/evaluator'
import type { ResolveCtx } from '@/federation/audiences/resolveDocAudiences'
import type { RuleTree } from '@/federation/audiences/types'
import type { Audience } from '@/generated/payload-types'
import getCMS from '@/utilities/getCMS'

/**
 * Parse the `?aud=12,7,4` search param into a flat list of audience ids.
 * The picker always emits comma-joined values, so this only handles that
 * shape. Numeric strings become numbers (collection ids are `Int` in this
 * project); non-numeric values pass through as strings.
 */
export const readPreviewAudienceIds = (
  raw: string | string[] | undefined,
): Array<number | string> => {
  const value = Array.isArray(raw) ? raw[0] : raw
  if (!value) return []
  const out: Array<number | string> = []
  for (const part of value.split(',')) {
    const trimmed = part.trim()
    if (!trimmed) continue
    const asNumber = Number(trimmed)
    out.push(Number.isFinite(asNumber) ? asNumber : trimmed)
  }
  return out
}

/**
 * Parse the `?skipAud=1` search param. Truthy = preview should render every
 * targeted block regardless of audience match (the "Skip audience matching"
 * checkbox). Kept separate from `?aud=` so the editor's picks stay visible
 * (and restorable) while skip mode is on.
 */
export const readPreviewSkipAudience = (raw: string | string[] | undefined): boolean => {
  const value = Array.isArray(raw) ? raw[0] : raw
  if (!value) return false
  return value === '1' || value === 'true'
}

/**
 * Build the request-time `ResolveCtx` that drives `resolveDocAudiences` for
 * a preview render. The picked audience(s) become the entire matched set —
 * preview short-circuits the evaluator so editors can step into any
 * audience's view regardless of their own session context.
 *
 * Empty input → empty ctx: variants fall back to defaults and
 * `audienceTargeting`-gated blocks drop, matching the "no audience matched"
 * state at request time.
 *
 * Loads the picked audiences in a single `payload.find({ where: { id: { in: ... } } })`
 * with the caller's user + access enforced, then derives each one's
 * specificity from its rule-tree leaf count — same value the subgraph derives
 * per request, so per-variant tie-breaks match prod.
 */
export const buildPreviewAudienceCtx = async (
  audienceIds: Array<number | string>,
  options: { skipTargeting?: boolean } = {},
): Promise<ResolveCtx> => {
  const matchedAudienceIds = new Set<number | string>()
  const audienceSpecificity = new Map<number | string, number>()
  const skipTargeting = options.skipTargeting === true

  if (audienceIds.length === 0) {
    return { context: {}, matchedAudienceIds, audienceSpecificity, skipTargeting }
  }

  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'audiences',
    where: { id: { in: audienceIds } },
    depth: 0,
    limit: audienceIds.length,
    pagination: false,
    user,
    overrideAccess: false,
  })

  for (const doc of (result.docs ?? []) as Audience[]) {
    const rules = (doc.rules ?? null) as RuleTree | null
    matchedAudienceIds.add(doc.id)
    audienceSpecificity.set(doc.id, rules ? countLeaves(rules) : 0)
  }

  return { context: {}, matchedAudienceIds, audienceSpecificity, skipTargeting }
}
