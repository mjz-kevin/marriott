import type { AudienceContext, AudienceParameter } from './types'

/**
 * Compute the values of every server-sourced parameter for this request.
 *
 * Pure function: takes `now` and the active parameter set, returns a
 * `Record<key, value>` of facts that should be merged onto the viewer's
 * wire context. Wire values for server keys are overwritten by the
 * resolver, not honored — the frontend cannot spoof these.
 *
 * Today the only provider is `currentDateTime`. New providers slot in
 * here as additional cases.
 */
export function buildServerFacts(
  params: Map<number, AudienceParameter>,
  now: Date,
): AudienceContext {
  const facts: AudienceContext = {}
  for (const param of params.values()) {
    if (param.source !== 'server') continue
    if (!param.serverProvider) continue
    if (!param.activeInd) continue
    switch (param.serverProvider) {
      case 'currentDateTime':
        facts[param.key] = now.getTime()
        break
      default: {
        // Unknown provider — keep the cache safe by leaving the key unset
        // rather than emitting an arbitrary value. The audience referring
        // to it will then fail the match (good — author error surfaces).
        const _exhaustiveCheck: never = param.serverProvider
        void _exhaustiveCheck
      }
    }
  }
  return facts
}
