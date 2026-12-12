import { OPERATOR_IMPLEMENTATIONS } from './operators'
import { toEpochMilliseconds } from './dateTime'
import type {
  AudienceContext,
  AudienceParameter,
  AudienceParameterType,
  RuleGroup,
  RuleLeaf,
  RuleTree,
} from './types'

const isPlainObject = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isLeaf = (node: RuleGroup | RuleLeaf): node is RuleLeaf =>
  typeof (node as RuleLeaf).parameterId === 'number' &&
  typeof (node as RuleLeaf).operator === 'string'

const coerce = (raw: unknown, type: AudienceParameterType): unknown => {
  if (raw === null || raw === undefined) return undefined
  if (type === 'dateTime') return toEpochMilliseconds(raw)
  if (type === 'number') {
    if (typeof raw === 'number') return Number.isFinite(raw) ? raw : undefined
    if (typeof raw === 'string') {
      const parsed = Number(raw)
      return Number.isFinite(parsed) ? parsed : undefined
    }
    return undefined
  }
  if (type === 'boolean') {
    if (typeof raw === 'boolean') return raw
    if (raw === 'true') return true
    if (raw === 'false') return false
    return undefined
  }
  if (typeof raw === 'string') return raw
  if (typeof raw === 'number' || typeof raw === 'boolean') return String(raw)
  return undefined
}

const evaluateLeaf = (
  leaf: RuleLeaf,
  params: Map<number, AudienceParameter>,
  context: AudienceContext,
): boolean => {
  const parameter = params.get(leaf.parameterId)
  if (!parameter || !parameter.activeInd) return false

  const raw = context[parameter.key]
  const ctxValue = coerce(raw, parameter.type)
  const fn = OPERATOR_IMPLEMENTATIONS[leaf.operator]
  if (!fn) return false
  return fn(ctxValue, leaf.value)
}

const evaluateGroup = (
  group: RuleGroup,
  params: Map<number, AudienceParameter>,
  context: AudienceContext,
): boolean => {
  if (group.children.length === 0) return false
  let result: boolean
  if (group.combinator === 'and') {
    result = true
    for (const child of group.children) {
      const ok = isLeaf(child)
        ? evaluateLeaf(child, params, context)
        : evaluateGroup(child, params, context)
      if (!ok) {
        result = false
        break
      }
    }
  } else {
    result = false
    for (const child of group.children) {
      const ok = isLeaf(child)
        ? evaluateLeaf(child, params, context)
        : evaluateGroup(child, params, context)
      if (ok) {
        result = true
        break
      }
    }
  }
  return group.not ? !result : result
}

/**
 * Pure rule-tree walk. Returns whether the viewer context satisfies the
 * audience's rule tree.
 *
 * Side-effect-free. Caller is responsible for pre-loading all referenced
 * parameters into `params` (keyed by id).
 */
export const evaluateAudience = (
  tree: RuleTree,
  context: AudienceContext,
  params: Map<number, AudienceParameter>,
): boolean => {
  if (!isPlainObject(tree)) return false
  return evaluateGroup(tree, params, context)
}

/**
 * Collects every `parameterId` referenced by a rule tree's leaves. Lets the
 * resolver load only the parameters a doc's audiences actually need, instead
 * of the whole active-parameter set.
 */
export const collectParameterIds = (tree: RuleTree, into: Set<number> = new Set()): Set<number> => {
  const walk = (group: RuleGroup): void => {
    for (const child of group.children) {
      if (isLeaf(child)) into.add(child.parameterId)
      else walk(child)
    }
  }
  if (isPlainObject(tree)) walk(tree)
  return into
}

/**
 * Counts the number of leaf rules in a tree. Used for specificity tiebreaks
 * when multiple matching audiences want to claim the same variant slot —
 * preserves today's "more constraints win" behavior.
 */
export const countLeaves = (tree: RuleTree): number => {
  let count = 0
  const walk = (group: RuleGroup): void => {
    for (const child of group.children) {
      if (isLeaf(child)) count++
      else walk(child)
    }
  }
  walk(tree)
  return count
}
