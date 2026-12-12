/**
 * Parameter type drives which operators a rule can use against the parameter.
 */
export type AudienceParameterType = 'text' | 'number' | 'boolean' | 'enum' | 'dateTime'

export interface AudienceParameterOption {
  value: string
  label: string
}

/**
 * Where a parameter's value comes from at request time.
 * - `wire`: from the viewer-supplied `AudienceContext`.
 * - `server`: computed server-side via `serverProvider`. Wire values for
 *   server-sourced keys are ignored (can't be spoofed by the frontend).
 */
export type AudienceParameterSource = 'wire' | 'server'

/**
 * Built-in fact the server can compute when a parameter has
 * `source: 'server'`. Today the only provider is `currentDateTime` —
 * extend this union (and `buildServerFacts`) to add new ones.
 */
export type AudienceServerProvider = 'currentDateTime'

export interface AudienceParameter {
  id: number
  key: string
  label: string
  type: AudienceParameterType
  activeInd: boolean
  options: AudienceParameterOption[]
  source: AudienceParameterSource
  serverProvider?: AudienceServerProvider
}

/**
 * Operator catalog. Names track Adobe Target's "Custom Parameters" doc verbatim
 * where Adobe defines them, with type-symmetric extensions for parity. See
 * §3.4 of the plan for the canonical list.
 */
export type TextOperator =
  | 'equals'
  | 'doesNotEqual'
  | 'equalsCaseSensitive'
  | 'doesNotEqualCaseSensitive'
  | 'contains'
  | 'doesNotContain'
  | 'containsCaseSensitive'
  | 'doesNotContainCaseSensitive'
  | 'startsWith'
  | 'doesNotStartWith'
  | 'endsWith'
  | 'doesNotEndWith'
  | 'matchesRegex'
  | 'isOneOf'
  | 'isNotOneOf'

export type NumberOperator =
  | 'equals'
  | 'doesNotEqual'
  | 'greaterThan'
  | 'greaterThanOrEqual'
  | 'lessThan'
  | 'lessThanOrEqual'
  | 'between'
  | 'notBetween'
  | 'isOneOf'
  | 'isNotOneOf'

export type BooleanOperator = 'isTrue' | 'isFalse'

export type EnumOperator = 'equals' | 'doesNotEqual' | 'isOneOf' | 'isNotOneOf'

export type DateTimeOperator = 'before' | 'after'

export type Operator =
  | TextOperator
  | NumberOperator
  | BooleanOperator
  | EnumOperator
  | DateTimeOperator

export interface RuleLeaf {
  parameterId: number
  operator: Operator
  /** Shape depends on operator — see plan §3.5. */
  value?: unknown
}

export interface RuleGroup {
  combinator: 'and' | 'or'
  not?: boolean
  children: Array<RuleGroup | RuleLeaf>
}

export type RuleTree = RuleGroup

/**
 * Wire-shape input: free-form key/value carrying the viewer's parameter
 * context. Keys must match an `audience-parameters.key`; values must coerce
 * to the parameter's `type`.
 */
export type AudienceContext = Record<string, unknown>

export interface ResolveCtx {
  context: AudienceContext
  matchedAudienceIds: Set<number | string>
}
