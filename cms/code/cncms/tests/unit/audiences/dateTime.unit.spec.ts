import { describe, expect, it } from 'vitest'

import { buildServerFacts } from '@/federation/audiences/buildServerFacts'
import { toEpochMilliseconds } from '@/federation/audiences/dateTime'
import { evaluateAudience } from '@/federation/audiences/evaluator'
import { OPERATOR_IMPLEMENTATIONS } from '@/federation/audiences/operators'
import type { AudienceParameter, RuleTree } from '@/federation/audiences/types'
import { validateTree } from '@/federation/audiences/validateTree'

const parameter: AudienceParameter = {
  id: 1,
  key: 'currentTime',
  label: 'Current time',
  type: 'dateTime',
  activeInd: true,
  options: [],
  source: 'server',
  serverProvider: 'currentDateTime',
}
const params = new Map([[parameter.id, parameter]])
const beijing = '2026-09-08T10:00:00+08:00'
const instant = 1788832800000
const tree = (value: unknown): RuleTree => ({
  combinator: 'and',
  children: [{ parameterId: parameter.id, operator: 'after', value }],
})

const { before, after } = OPERATOR_IMPLEMENTATIONS

describe('audience date/time instants', () => {
  it('compares milliseconds at the boundary without an offset delay', () => {
    expect(before(instant - 1, instant)).toBe(true)
    expect(after(instant - 1, instant)).toBe(false)
    expect(before(instant, instant)).toBe(false)
    expect(after(instant, instant)).toBe(false)
    expect(after(instant + 1, instant)).toBe(true)
    expect(before(instant + 1, instant)).toBe(false)
  })

  it.each([
    null,
    undefined,
    '',
    'invalid',
    '2026-13-08T10:00:00Z',
    String(instant),
    true,
    [],
    {},
    NaN,
    Infinity,
    8.64e15 + 1,
    1.5,
  ])('rejects invalid timestamps: %j', (value) => {
    expect(toEpochMilliseconds(value)).toBeUndefined()
    expect(before(value, instant)).toBe(false)
    expect(after(instant, value)).toBe(false)
    expect(() => validateTree(tree(value), params)).toThrow('dateTime operator expects')
  })

  it.each([beijing, '2026-09-08T02:00:00.000Z', '2026-09-07T22:00:00-04:00'])(
    'reads legacy ISO instant %s and compares mixed representations',
    (value) => {
      expect(toEpochMilliseconds(value)).toBe(instant)
      expect(before(value, instant)).toBe(false)
      expect(after(instant, value)).toBe(false)
      expect(before(value, instant + 1)).toBe(true)
      expect(after(instant + 1, value)).toBe(true)
      expect(before(value, '2026-09-08T02:00:01Z')).toBe(true)
      expect(() => validateTree(tree(value), params)).not.toThrow()
      expect(evaluateAudience(tree(value), { currentTime: instant + 1 }, params)).toBe(true)
    },
  )

  it.each(['2026-09-08T10:00:00', '2026-09-08'])(
    'accepts date string %s using native Date.parse semantics',
    (value) => {
      expect(toEpochMilliseconds(value)).toBe(Date.parse(value))
      expect(() => validateTree(tree(value), params)).not.toThrow()
    },
  )

  it('accepts epoch zero and instants before 1970', () => {
    expect(toEpochMilliseconds(0)).toBe(0)
    expect(before(-1, 0)).toBe(true)
    expect(() => validateTree(tree(0), params)).not.toThrow()
  })

  it('evaluates server milliseconds', () => {
    const threshold = instant
    expect(() => validateTree(tree(threshold), params)).not.toThrow()
    const context = buildServerFacts(params, new Date(instant + 1))
    expect(context.currentTime).toBe(instant + 1)
    expect(evaluateAudience(tree(threshold), context, params)).toBe(true)
  })

  it('accepts numbers and timezone-qualified ISO strings from wire parameters', () => {
    expect(evaluateAudience(tree(instant), { currentTime: instant + 60_000 }, params)).toBe(true)
    expect(evaluateAudience(tree(instant), { currentTime: false }, params)).toBe(false)
    expect(evaluateAudience(tree(instant - 1), { currentTime: beijing }, params)).toBe(true)
  })
})
