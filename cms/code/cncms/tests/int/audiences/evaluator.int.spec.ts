import { describe, expect, it } from 'vitest'

import { evaluateAudience } from '@/federation/audiences/evaluator'
import { OPERATORS_BY_TYPE } from '@/federation/audiences/operators'
import type {
  AudienceContext,
  AudienceParameter,
  Operator,
  RuleTree,
} from '@/federation/audiences/types'

/**
 * Unit-style spec under tests/int (kept here so it runs in the same vitest
 * suite as the other integration specs). Pure logic — no DB.
 */

const paramsMap = (params: AudienceParameter[]): Map<number, AudienceParameter> => {
  const m = new Map<number, AudienceParameter>()
  for (const p of params) m.set(p.id, p)
  return m
}

const textParam: AudienceParameter = {
  id: 1,
  key: 'geoCity',
  label: 'Geo City',
  type: 'text',
  options: [],
  activeInd: true,
  source: 'wire',
}
const numberParam: AudienceParameter = {
  id: 2,
  key: 'memberPoints',
  label: 'Points',
  type: 'number',
  options: [],
  activeInd: true,
  source: 'wire',
}
const boolParam: AudienceParameter = {
  id: 3,
  key: 'isStaff',
  label: 'Staff',
  type: 'boolean',
  options: [],
  activeInd: true,
  source: 'wire',
}
const enumParam: AudienceParameter = {
  id: 4,
  key: 'memberLevel',
  label: 'Level',
  type: 'enum',
  options: [
    { value: 'silver', label: 'S' },
    { value: 'gold', label: 'G' },
  ],
  activeInd: true,
  source: 'wire',
}

const params = paramsMap([textParam, numberParam, boolParam, enumParam])

const tree = (parameterId: number, operator: Operator, value: unknown): RuleTree => ({
  combinator: 'and',
  children: [{ parameterId, operator, value }],
})

const evalCase = (t: RuleTree, ctx: AudienceContext): boolean => evaluateAudience(t, ctx, params)

describe('audience evaluator — text operators', () => {
  it('equals (case-insensitive by default)', () => {
    expect(evalCase(tree(1, 'equals', 'Shanghai'), { geoCity: 'shanghai' })).toBe(true)
    expect(evalCase(tree(1, 'equals', 'shanghai'), { geoCity: 'beijing' })).toBe(false)
  })

  it('doesNotEqual', () => {
    expect(evalCase(tree(1, 'doesNotEqual', 'shanghai'), { geoCity: 'beijing' })).toBe(true)
    expect(evalCase(tree(1, 'doesNotEqual', 'shanghai'), { geoCity: 'shanghai' })).toBe(false)
  })

  it('equalsCaseSensitive distinguishes case', () => {
    expect(evalCase(tree(1, 'equalsCaseSensitive', 'shanghai'), { geoCity: 'Shanghai' })).toBe(
      false,
    )
    expect(evalCase(tree(1, 'equalsCaseSensitive', 'shanghai'), { geoCity: 'shanghai' })).toBe(true)
  })

  it('contains', () => {
    expect(evalCase(tree(1, 'contains', 'shang'), { geoCity: 'Shanghai' })).toBe(true)
    expect(evalCase(tree(1, 'contains', 'foo'), { geoCity: 'shanghai' })).toBe(false)
  })

  it('startsWith / endsWith', () => {
    expect(evalCase(tree(1, 'startsWith', 'shang'), { geoCity: 'shanghai' })).toBe(true)
    expect(evalCase(tree(1, 'endsWith', 'hai'), { geoCity: 'shanghai' })).toBe(true)
    expect(evalCase(tree(1, 'startsWith', 'xyz'), { geoCity: 'shanghai' })).toBe(false)
  })

  it('matchesRegex', () => {
    expect(evalCase(tree(1, 'matchesRegex', '^sh.*ai$'), { geoCity: 'shanghai' })).toBe(true)
    expect(evalCase(tree(1, 'matchesRegex', '[invalid'), { geoCity: 'shanghai' })).toBe(false)
  })

  it('isOneOf / isNotOneOf', () => {
    expect(evalCase(tree(1, 'isOneOf', ['shanghai', 'beijing']), { geoCity: 'shanghai' })).toBe(
      true,
    )
    expect(evalCase(tree(1, 'isNotOneOf', ['shanghai']), { geoCity: 'chengdu' })).toBe(true)
  })
})

describe('audience evaluator — number operators', () => {
  it('comparisons', () => {
    expect(evalCase(tree(2, 'greaterThan', 100), { memberPoints: 200 })).toBe(true)
    expect(evalCase(tree(2, 'greaterThanOrEqual', 200), { memberPoints: 200 })).toBe(true)
    expect(evalCase(tree(2, 'lessThan', 100), { memberPoints: 50 })).toBe(true)
    expect(evalCase(tree(2, 'lessThanOrEqual', 100), { memberPoints: 100 })).toBe(true)
  })

  it('between is inclusive', () => {
    expect(evalCase(tree(2, 'between', [100, 200]), { memberPoints: 100 })).toBe(true)
    expect(evalCase(tree(2, 'between', [100, 200]), { memberPoints: 200 })).toBe(true)
    expect(evalCase(tree(2, 'between', [100, 200]), { memberPoints: 250 })).toBe(false)
    expect(evalCase(tree(2, 'notBetween', [100, 200]), { memberPoints: 250 })).toBe(true)
  })

  it('coerces string numbers from context', () => {
    expect(evalCase(tree(2, 'greaterThan', 100), { memberPoints: '200' })).toBe(true)
  })

  it('isOneOf works on numbers', () => {
    expect(evalCase(tree(2, 'isOneOf', [100, 200, 300]), { memberPoints: 200 })).toBe(true)
    expect(evalCase(tree(2, 'isOneOf', [100, 200]), { memberPoints: 50 })).toBe(false)
  })
})

describe('audience evaluator — boolean operators', () => {
  it('isTrue / isFalse', () => {
    expect(evalCase(tree(3, 'isTrue', null), { isStaff: true })).toBe(true)
    expect(evalCase(tree(3, 'isTrue', null), { isStaff: false })).toBe(false)
    expect(evalCase(tree(3, 'isFalse', null), { isStaff: false })).toBe(true)
  })

  it('coerces string booleans', () => {
    expect(evalCase(tree(3, 'isTrue', null), { isStaff: 'true' })).toBe(true)
  })
})

describe('audience evaluator — enum operators', () => {
  it('equals + isOneOf', () => {
    expect(evalCase(tree(4, 'equals', 'gold'), { memberLevel: 'gold' })).toBe(true)
    expect(evalCase(tree(4, 'isOneOf', ['gold', 'silver']), { memberLevel: 'silver' })).toBe(true)
  })
})

describe('audience evaluator — tree shapes', () => {
  it('AND group requires all children', () => {
    const t: RuleTree = {
      combinator: 'and',
      children: [
        { parameterId: 1, operator: 'equals', value: 'shanghai' },
        { parameterId: 2, operator: 'greaterThan', value: 100 },
      ],
    }
    expect(evalCase(t, { geoCity: 'shanghai', memberPoints: 200 })).toBe(true)
    expect(evalCase(t, { geoCity: 'shanghai', memberPoints: 50 })).toBe(false)
  })

  it('OR group needs only one child', () => {
    const t: RuleTree = {
      combinator: 'or',
      children: [
        { parameterId: 1, operator: 'equals', value: 'shanghai' },
        { parameterId: 1, operator: 'equals', value: 'beijing' },
      ],
    }
    expect(evalCase(t, { geoCity: 'shanghai' })).toBe(true)
    expect(evalCase(t, { geoCity: 'beijing' })).toBe(true)
    expect(evalCase(t, { geoCity: 'chengdu' })).toBe(false)
  })

  it('negated group inverts match', () => {
    const t: RuleTree = {
      combinator: 'and',
      not: true,
      children: [{ parameterId: 1, operator: 'equals', value: 'shanghai' }],
    }
    expect(evalCase(t, { geoCity: 'shanghai' })).toBe(false)
    expect(evalCase(t, { geoCity: 'beijing' })).toBe(true)
  })

  it('nested groups: (A AND B) OR C', () => {
    const t: RuleTree = {
      combinator: 'or',
      children: [
        {
          combinator: 'and',
          children: [
            { parameterId: 1, operator: 'equals', value: 'shanghai' },
            { parameterId: 2, operator: 'greaterThan', value: 100 },
          ],
        },
        { parameterId: 3, operator: 'isTrue', value: null },
      ],
    }
    expect(evalCase(t, { geoCity: 'shanghai', memberPoints: 200 })).toBe(true)
    expect(evalCase(t, { geoCity: 'beijing', isStaff: true })).toBe(true)
    expect(evalCase(t, { geoCity: 'beijing', isStaff: false, memberPoints: 50 })).toBe(false)
  })
})

describe('audience evaluator — catalogs', () => {
  it('lists distinct operators per type', () => {
    expect(OPERATORS_BY_TYPE.text.length).toBe(15)
    expect(OPERATORS_BY_TYPE.number.length).toBe(10)
    expect(OPERATORS_BY_TYPE.boolean.length).toBe(2)
    expect(OPERATORS_BY_TYPE.enum.length).toBe(4)
  })
})
