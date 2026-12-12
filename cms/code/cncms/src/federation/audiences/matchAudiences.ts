import type { Payload } from 'payload'

import type { CacheManager } from '@/plugins/cache-manager'

import { buildServerFacts } from './buildServerFacts'
import { collectParameterIds, countLeaves, evaluateAudience } from './evaluator'
import { loadRawDocsByIds } from './loadByIds'
import type { NormalizedAudience } from './resolveDocAudiences'
import type { AudienceContext, AudienceParameter, RuleTree } from './types'

export interface MatchedAudiences {
  /**
   * Ids of audiences the viewer satisfies — a subset of the ids the doc
   * references, never the global active set.
   */
  matchedAudienceIds: Set<number | string>

  /**
   * Audience id → leaf-rule count. Tiebreaks competing `*AudVar` variants;
   * higher count wins.
   */
  audienceSpecificity: Map<number | string, number>

  /**
   * Sorted matched-id list, comma-joined. Deterministic identifier for the
   * matched set; empty string when nothing matched.
   */
  audCacheKey: string
}

const EMPTY_MATCH: MatchedAudiences = {
  matchedAudienceIds: new Set(),
  audienceSpecificity: new Map(),
  audCacheKey: '',
}

const normalizeAudience = (doc: Record<string, unknown>): NormalizedAudience | null => {
  const id = doc.id
  if (typeof id !== 'number' && typeof id !== 'string') return null
  if (doc.activeInd === false) return null
  const rules = doc.rules
  if (!rules || typeof rules !== 'object') return null
  return {
    id,
    slug: typeof doc.slug === 'string' ? doc.slug : '',
    activeInd: true,
    rules: rules as RuleTree,
    ruleLeafCount: countLeaves(rules as RuleTree),
  }
}

const normalizeParameter = (doc: Record<string, unknown>): AudienceParameter | null => {
  const id = doc.id
  if (typeof id !== 'number') return null
  const options = Array.isArray(doc.options)
    ? (doc.options as Array<{ value?: unknown; label?: unknown }>)
        .map((row) => ({
          value: typeof row?.value === 'string' ? row.value : '',
          label: typeof row?.label === 'string' ? row.label : '',
        }))
        .filter((row) => row.value.length > 0)
    : []
  const source = (doc.source === 'server' ? 'server' : 'wire') as AudienceParameter['source']
  const serverProvider =
    source === 'server' && typeof doc.serverProvider === 'string'
      ? (doc.serverProvider as AudienceParameter['serverProvider'])
      : undefined
  return {
    id,
    key: typeof doc.key === 'string' ? doc.key : '',
    label: typeof doc.label === 'string' ? doc.label : '',
    type: (doc.type ?? 'text') as AudienceParameter['type'],
    activeInd: doc.activeInd !== false,
    options,
    source,
    serverProvider,
  }
}

/**
 * Evaluates only the audiences a doc references against the viewer's context.
 *
 * `refIds` comes from `collectAudienceRefs(doc)` — the handful of audiences
 * attached to the doc's variant fields and targeted blocks. Both the audiences
 * and (only) the parameters their rules reference are loaded by id through the
 * shared per-id cache, so the cost is O(refs), independent of how many
 * audiences exist in total. This is the scaling-critical path: it stays flat as
 * the `audiences` collection grows into the tens of thousands.
 */
export const matchAudiencesForDoc = async (
  cache: CacheManager,
  payload: Payload,
  context: AudienceContext,
  refIds: ReadonlyArray<number | string>,
): Promise<MatchedAudiences> => {
  if (refIds.length === 0) return EMPTY_MATCH

  const rawAudiences = await loadRawDocsByIds(cache, payload, 'audiences', refIds)
  const audiences: NormalizedAudience[] = []
  for (const id of refIds) {
    const raw = rawAudiences.get(id)
    if (!raw) continue
    const normalized = normalizeAudience(raw)
    if (normalized) audiences.push(normalized)
  }
  if (audiences.length === 0) return EMPTY_MATCH

  // Load only the parameters these audiences actually reference.
  const paramIds = new Set<number>()
  for (const audience of audiences) collectParameterIds(audience.rules, paramIds)
  const rawParams = await loadRawDocsByIds(cache, payload, 'audience-parameters', [...paramIds])
  const params = new Map<number, AudienceParameter>()
  for (const raw of rawParams.values()) {
    const parameter = normalizeParameter(raw)
    if (parameter) params.set(parameter.id, parameter)
  }

  // Server-sourced parameters (e.g. `currentDateTime`) override any wire value
  // for the same key — the frontend cannot spoof server-derived facts.
  const fullContext: AudienceContext = {
    ...context,
    ...buildServerFacts(params, new Date()),
  }

  const matchedAudienceIds = new Set<number | string>()
  const audienceSpecificity = new Map<number | string, number>()
  for (const audience of audiences) {
    if (evaluateAudience(audience.rules, fullContext, params)) {
      matchedAudienceIds.add(audience.id)
      audienceSpecificity.set(audience.id, audience.ruleLeafCount)
    }
  }

  const audCacheKey = [...matchedAudienceIds].map(String).sort().join(',')
  return { matchedAudienceIds, audienceSpecificity, audCacheKey }
}
