import { OPERATORS_BY_TYPE } from './operators'
import { toEpochMilliseconds } from './dateTime'
import type {
  AudienceParameter,
  AudienceParameterType,
  Operator,
  RuleGroup,
  RuleLeaf,
  RuleTree,
} from './types'

const isPlainObject = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isLeaf = (node: unknown): node is RuleLeaf =>
  isPlainObject(node) && typeof node.parameterId === 'number' && typeof node.operator === 'string'

const isGroup = (node: unknown): node is RuleGroup =>
  isPlainObject(node) &&
  (node.combinator === 'and' || node.combinator === 'or') &&
  Array.isArray(node.children)

export const isRuleTree = (value: unknown): value is RuleTree => isGroup(value)

const SCALAR_VALUE_OPERATORS = new Set<Operator>([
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
  'greaterThan',
  'greaterThanOrEqual',
  'lessThan',
  'lessThanOrEqual',
  'before',
  'after',
])

const RANGE_VALUE_OPERATORS = new Set<Operator>(['between', 'notBetween'])
const LIST_VALUE_OPERATORS = new Set<Operator>(['isOneOf', 'isNotOneOf'])
const NULL_VALUE_OPERATORS = new Set<Operator>(['isTrue', 'isFalse'])

const checkScalarShape = (
  value: unknown,
  type: AudienceParameterType,
  options: AudienceParameter['options'],
  path: string,
): void => {
  if (type === 'number') {
    if (typeof value !== 'number' || !Number.isFinite(value)) {
      throw new Error(`${path}: number operator expects a finite number.`)
    }
    return
  }
  if (type === 'boolean') {
    if (typeof value !== 'boolean') {
      throw new Error(`${path}: boolean operator expects true/false.`)
    }
    return
  }
  if (type === 'dateTime') {
    if (toEpochMilliseconds(value) === undefined) {
      throw new Error(
        `${path}: dateTime operator expects Unix epoch milliseconds or a valid date/time string.`,
      )
    }
    return
  }
  if (typeof value !== 'string' || value.length === 0) {
    throw new Error(`${path}: operator expects a non-empty string value.`)
  }
  if (type === 'enum') {
    const allowed = new Set(options.map((opt) => opt.value))
    if (!allowed.has(value)) {
      throw new Error(`${path}: value "${value}" is not in the parameter's options.`)
    }
  }
}

const validateLeaf = (
  leaf: RuleLeaf,
  params: Map<number, AudienceParameter>,
  path: string,
): void => {
  const parameter = params.get(leaf.parameterId)
  if (!parameter) {
    throw new Error(`${path}: unknown audience parameter id ${leaf.parameterId}.`)
  }
  if (!parameter.activeInd) {
    throw new Error(`${path}: parameter "${parameter.key}" is inactive.`)
  }
  const allowedOperators = OPERATORS_BY_TYPE[parameter.type]
  if (!allowedOperators.includes(leaf.operator)) {
    throw new Error(
      `${path}: operator "${leaf.operator}" is not valid for "${parameter.key}" (${parameter.type}).`,
    )
  }

  if (NULL_VALUE_OPERATORS.has(leaf.operator)) {
    if (leaf.value !== null && leaf.value !== undefined) {
      throw new Error(`${path}: operator "${leaf.operator}" must omit \`value\`.`)
    }
    return
  }

  if (RANGE_VALUE_OPERATORS.has(leaf.operator)) {
    if (!Array.isArray(leaf.value) || leaf.value.length !== 2) {
      throw new Error(`${path}: "${leaf.operator}" expects [min, max].`)
    }
    const [min, max] = leaf.value as [unknown, unknown]
    if (typeof min !== 'number' || typeof max !== 'number') {
      throw new Error(`${path}: "${leaf.operator}" bounds must be numbers.`)
    }
    if (min > max) {
      throw new Error(`${path}: "${leaf.operator}" min must be <= max.`)
    }
    return
  }

  if (LIST_VALUE_OPERATORS.has(leaf.operator)) {
    if (!Array.isArray(leaf.value) || leaf.value.length === 0) {
      throw new Error(`${path}: "${leaf.operator}" expects a non-empty array of values.`)
    }
    for (const [index, item] of leaf.value.entries()) {
      checkScalarShape(item, parameter.type, parameter.options, `${path}[${index}]`)
    }
    return
  }

  if (SCALAR_VALUE_OPERATORS.has(leaf.operator)) {
    checkScalarShape(leaf.value, parameter.type, parameter.options, path)
    return
  }
}

const validateGroup = (
  group: RuleGroup,
  params: Map<number, AudienceParameter>,
  path: string,
): void => {
  if (group.children.length === 0) {
    throw new Error(`${path}: group must have at least one child.`)
  }
  for (const [index, child] of group.children.entries()) {
    const childPath = `${path}.children[${index}]`
    if (isGroup(child)) {
      validateGroup(child, params, childPath)
    } else if (isLeaf(child)) {
      validateLeaf(child, params, childPath)
    } else {
      throw new Error(`${childPath}: not a valid rule or group.`)
    }
  }
}

export const validateTree = (tree: RuleTree, params: Map<number, AudienceParameter>): void => {
  validateGroup(tree, params, 'rules')
}
