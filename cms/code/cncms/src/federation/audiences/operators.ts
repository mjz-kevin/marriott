import type { AudienceParameterType, Operator } from './types'
import { toEpochMilliseconds } from './dateTime'

/**
 * Per-type operator catalog. The rule-builder UI offers exactly this set per
 * parameter type; the validator and evaluator both consult it.
 */
export const OPERATORS_BY_TYPE: Record<AudienceParameterType, readonly Operator[]> = {
  text: [
    'equals',
    'doesNotEqual',
    'equalsCaseSensitive',
    'doesNotEqualCaseSensitive',
    'contains',
    'doesNotContain',
    'containsCaseSensitive',
    'doesNotContainCaseSensitive',
    'startsWith',
    'doesNotStartWith',
    'endsWith',
    'doesNotEndWith',
    'matchesRegex',
    'isOneOf',
    'isNotOneOf',
  ],
  number: [
    'equals',
    'doesNotEqual',
    'greaterThan',
    'greaterThanOrEqual',
    'lessThan',
    'lessThanOrEqual',
    'between',
    'notBetween',
    'isOneOf',
    'isNotOneOf',
  ],
  boolean: ['isTrue', 'isFalse'],
  enum: ['equals', 'doesNotEqual', 'isOneOf', 'isNotOneOf'],
  dateTime: ['after', 'before'],
}

const isFinite = (value: unknown): value is number =>
  typeof value === 'number' && Number.isFinite(value)

const asString = (value: unknown): string | null => (typeof value === 'string' ? value : null)

const ciEquals = (a: string, b: string): boolean => a.toLowerCase() === b.toLowerCase()
const ciIncludes = (haystack: string, needle: string): boolean =>
  haystack.toLowerCase().includes(needle.toLowerCase())

type OperatorFn = (ctxValue: unknown, ruleValue: unknown) => boolean

/**
 * Each operator: pure (ctxValue, ruleValue) → boolean. The caller coerces
 * ctxValue per parameter type before invoking — operators trust their inputs.
 */
export const OPERATOR_IMPLEMENTATIONS: Record<Operator, OperatorFn> = {
  // text + enum
  equals: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    if (sa !== null && sb !== null) return ciEquals(sa, sb)
    return a === b
  },
  doesNotEqual: (a, b) => !OPERATOR_IMPLEMENTATIONS.equals(a, b),
  equalsCaseSensitive: (a, b) => a === b,
  doesNotEqualCaseSensitive: (a, b) => a !== b,

  contains: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    return sa !== null && sb !== null && ciIncludes(sa, sb)
  },
  doesNotContain: (a, b) => !OPERATOR_IMPLEMENTATIONS.contains(a, b),
  containsCaseSensitive: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    return sa !== null && sb !== null && sa.includes(sb)
  },
  doesNotContainCaseSensitive: (a, b) => !OPERATOR_IMPLEMENTATIONS.containsCaseSensitive(a, b),

  startsWith: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    return sa !== null && sb !== null && sa.toLowerCase().startsWith(sb.toLowerCase())
  },
  doesNotStartWith: (a, b) => !OPERATOR_IMPLEMENTATIONS.startsWith(a, b),
  endsWith: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    return sa !== null && sb !== null && sa.toLowerCase().endsWith(sb.toLowerCase())
  },
  doesNotEndWith: (a, b) => !OPERATOR_IMPLEMENTATIONS.endsWith(a, b),

  matchesRegex: (a, b) => {
    const sa = asString(a)
    const sb = asString(b)
    if (sa === null || sb === null) return false
    try {
      return new RegExp(sb).test(sa)
    } catch {
      return false
    }
  },

  // number
  greaterThan: (a, b) => isFinite(a) && isFinite(b) && a > b,
  greaterThanOrEqual: (a, b) => isFinite(a) && isFinite(b) && a >= b,
  lessThan: (a, b) => isFinite(a) && isFinite(b) && a < b,
  lessThanOrEqual: (a, b) => isFinite(a) && isFinite(b) && a <= b,
  between: (a, b) => {
    if (!isFinite(a) || !Array.isArray(b) || b.length !== 2) return false
    const [min, max] = b as [unknown, unknown]
    return isFinite(min) && isFinite(max) && a >= min && a <= max
  },
  notBetween: (a, b) => {
    if (!isFinite(a) || !Array.isArray(b) || b.length !== 2) return false
    const [min, max] = b as [unknown, unknown]
    return isFinite(min) && isFinite(max) && (a < min || a > max)
  },

  // multi
  isOneOf: (a, b) => {
    if (!Array.isArray(b)) return false
    return b.some((rv) => OPERATOR_IMPLEMENTATIONS.equals(a, rv))
  },
  isNotOneOf: (a, b) => {
    if (!Array.isArray(b)) return false
    return !b.some((rv) => OPERATOR_IMPLEMENTATIONS.equals(a, rv))
  },

  // boolean
  isTrue: (a) => a === true,
  isFalse: (a) => a === false,

  // Compare numeric instants independently of the editor's display timezone.
  before: (a, b) => {
    const left = toEpochMilliseconds(a)
    const right = toEpochMilliseconds(b)
    return left !== undefined && right !== undefined && left < right
  },
  after: (a, b) => {
    const left = toEpochMilliseconds(a)
    const right = toEpochMilliseconds(b)
    return left !== undefined && right !== undefined && left > right
  },
}
