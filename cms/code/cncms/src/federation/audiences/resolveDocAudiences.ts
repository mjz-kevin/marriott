import type { AudienceContext, RuleTree } from './types'

const VARIANTS_SUFFIX = 'AudVar'
const AUDIENCE_TARGETING_FIELD = 'audienceTargeting'

type PlainObject = Record<string, unknown>

const isPlainObject = (value: unknown): value is PlainObject =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const idOf = (ref: unknown): number | string | null => {
  if (typeof ref === 'number' || typeof ref === 'string') return ref
  if (isPlainObject(ref) && (typeof ref.id === 'number' || typeof ref.id === 'string')) {
    return ref.id
  }
  return null
}

/**
 * Flat shape used by the resolver. `ruleLeafCount` is the tree's leaf count —
 * higher counts win when multiple matching audiences land on the same
 * variant slot (specificity tiebreak).
 */
export interface NormalizedAudience {
  id: number | string
  slug: string
  activeInd: boolean
  rules: RuleTree
  ruleLeafCount: number
}

export interface ResolveCtx {
  context: AudienceContext
  matchedAudienceIds: Set<number | string>
  /** id → specificity (leaf count). Used to break variant ties. */
  audienceSpecificity: Map<number | string, number>
  /**
   * Preview-only escape hatch: when true, every `audienceTargeting` check
   * passes regardless of matched audiences, so targeted blocks render even
   * though no audience is matched. Variant overlays still fall back to their
   * base values (same as the "no audience matched" path) — this flag only
   * suppresses the visibility filter, not the overlay logic.
   */
  skipTargeting?: boolean
}

type VariantEntry = {
  audiences?: unknown
  value?: unknown
}

/**
 * Given a variants array for one audience-overlay field, returns the
 * winning variant's `value` — or undefined if no variant's audiences match.
 *
 * Winner = variant whose best matching audience has the highest specificity
 * (leaf count). Ties broken by editor order (first wins).
 */
const pickWinningVariant = (variants: unknown, ctx: ResolveCtx): unknown => {
  if (!Array.isArray(variants) || variants.length === 0) return undefined

  let bestSpecificity = -1
  let winnerValue: unknown

  for (const entry of variants as VariantEntry[]) {
    const audiencesField = Array.isArray(entry?.audiences) ? entry.audiences : []
    let variantBest = -1

    for (const audienceRef of audiencesField) {
      const audienceId = idOf(audienceRef)
      if (audienceId === null) continue
      if (!ctx.matchedAudienceIds.has(audienceId)) continue
      const specificity = ctx.audienceSpecificity.get(audienceId) ?? 0
      if (specificity > variantBest) variantBest = specificity
    }

    if (variantBest > bestSpecificity) {
      bestSpecificity = variantBest
      winnerValue = entry.value
    }
  }

  if (bestSpecificity < 0) return undefined
  return winnerValue
}

/**
 * Returns true when a targeted node should be kept (no `audienceTargeting`
 * list, or at least one targeted audience matches the viewer).
 */
const passesAudienceTargeting = (node: PlainObject, ctx: ResolveCtx): boolean => {
  const targets = node[AUDIENCE_TARGETING_FIELD]
  if (!Array.isArray(targets) || targets.length === 0) return true
  for (const ref of targets) {
    const id = idOf(ref)
    if (id === null) continue
    if (ctx.matchedAudienceIds.has(id)) return true
  }
  return false
}

/**
 * Recursively walks a fetched doc and:
 * 1. For every `<name>` with sibling `<name>AudVar`, picks the winning variant
 *    and writes it to `<name>`.
 * 2. Drops every `*AudVar` key from the output.
 * 3. Drops targeted blocks whose `audienceTargeting` does not match.
 * 4. Recurses into nested arrays/objects.
 */
export const resolveDocAudiences = <T>(node: T, ctx: ResolveCtx): T => {
  // Preview "Skip audience matching" — return the doc untouched. Renderers
  // only read public-shape fields, so the unfiltered `*AudVar` /
  // `audienceTargeting` keys riding along are harmless and avoid a full walk.
  if (ctx.skipTargeting) return node

  if (Array.isArray(node)) {
    const kept: unknown[] = []
    for (const item of node) {
      if (isPlainObject(item) && !passesAudienceTargeting(item, ctx)) continue
      kept.push(resolveDocAudiences(item, ctx))
    }
    return kept as unknown as T
  }

  if (!isPlainObject(node)) return node

  const keys = Object.keys(node)
  const variantKeys = keys.filter((key) => key.endsWith(VARIANTS_SUFFIX) && key !== VARIANTS_SUFFIX)
  const baseNames = new Set(
    variantKeys.map((key) => key.slice(0, key.length - VARIANTS_SUFFIX.length)),
  )

  const result: PlainObject = {}

  for (const key of keys) {
    if (key.endsWith(VARIANTS_SUFFIX) && key !== VARIANTS_SUFFIX) continue
    if (key === AUDIENCE_TARGETING_FIELD) continue

    if (baseNames.has(key)) {
      const variantsKey = `${key}${VARIANTS_SUFFIX}`
      const winnerValue = pickWinningVariant(node[variantsKey], ctx)
      const chosen = winnerValue !== undefined ? winnerValue : node[key]
      result[key] = resolveDocAudiences(chosen, ctx)
      continue
    }

    result[key] = resolveDocAudiences(node[key], ctx)
  }

  return result as unknown as T
}

/**
 * Walks a fetched doc and collects every audience id referenced by
 * `*AudVar[].audiences` or `audienceTargeting`. Used to batch-load candidate
 * audiences for evaluation.
 */
export const collectAudienceRefs = (node: unknown): Array<number | string> => {
  const ids = new Set<number | string>()
  const walk = (value: unknown): void => {
    if (Array.isArray(value)) {
      value.forEach(walk)
      return
    }
    if (!isPlainObject(value)) return
    for (const [key, child] of Object.entries(value)) {
      if (key === AUDIENCE_TARGETING_FIELD && Array.isArray(child)) {
        for (const ref of child) {
          const id = idOf(ref)
          if (id !== null) ids.add(id)
        }
        continue
      }
      if (key.endsWith(VARIANTS_SUFFIX) && key !== VARIANTS_SUFFIX && Array.isArray(child)) {
        for (const variant of child as VariantEntry[]) {
          if (Array.isArray(variant?.audiences)) {
            for (const aud of variant.audiences) {
              const id = idOf(aud)
              if (id !== null) ids.add(id)
            }
          }
          walk(variant?.value)
        }
        continue
      }
      walk(child)
    }
  }
  walk(node)
  return [...ids]
}
