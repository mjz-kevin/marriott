import { sql } from '@payloadcms/db-postgres'
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import { evaluateAudience } from '@/federation/audiences/evaluator'
import type { AudienceParameter, RuleTree } from '@/federation/audiences/types'
import getCMS from '@/utilities/getCMS'

const SLUG_NS = 'audience-epoch-int-spec'
const instant = 1788832800000
let parameter: AudienceParameter

const cleanup = async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'audiences',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
}

beforeAll(async () => {
  await cleanup()
  const payload = await getCMS()
  const parameters = await payload.find({
    collection: 'audience-parameters',
    where: { key: { equals: 'currentTime' } },
    limit: 1,
    overrideAccess: true,
  })
  const currentTime = parameters.docs[0]
  expect(currentTime).toBeDefined()
  expect(currentTime.type).toBe('dateTime')
  parameter = {
    id: currentTime.id,
    key: currentTime.key,
    label: currentTime.label,
    type: 'dateTime',
    activeInd: true,
    options: [],
    source: 'server',
    serverProvider: 'currentDateTime',
  }
})

afterAll(cleanup)

describe('persisted audience date/time rules', () => {
  it.each([
    [instant, instant],
    [0, 0],
    ['2026-09-08T10:00:00+08:00', instant],
    ['2026-09-08T02:00:00Z', instant],
  ])('saves %s as JSON milliseconds, including nested rules', async (value, expected) => {
    const payload = await getCMS()
    const rules = {
      combinator: 'and' as const,
      children: [
        {
          combinator: 'or' as const,
          children: [{ parameterId: parameter.id, operator: 'after' as const, value }],
        },
      ],
    }
    const doc = await payload.create({
      collection: 'audiences',
      data: {
        name: 'Date/time persistence test',
        slug: `${SLUG_NS}-${value}`,
        rules,
      },
      overrideAccess: true,
    })
    const saved = await payload.findByID({
      collection: 'audiences',
      id: doc.id,
      overrideAccess: true,
    })
    expect(saved.rules).toEqual({
      combinator: 'and',
      children: [
        {
          combinator: 'or',
          children: [{ parameterId: parameter.id, operator: 'after', value: expected }],
        },
      ],
    })
    const savedRules = saved.rules as unknown as RuleTree
    const params = new Map([[parameter.id, parameter]])
    expect(evaluateAudience(savedRules, { currentTime: Number(expected) - 1 }, params)).toBe(false)
    expect(evaluateAudience(savedRules, { currentTime: Number(expected) + 1 }, params)).toBe(true)
  })
  it('reads an untouched legacy rule and normalizes it when only the audience name changes', async () => {
    const payload = await getCMS()
    const doc = await payload.create({
      collection: 'audiences',
      data: {
        name: 'Legacy date/time test',
        slug: `${SLUG_NS}-legacy-existing`,
        rules: {
          combinator: 'and',
          children: [{ parameterId: parameter.id, operator: 'after', value: instant }],
        },
      },
      overrideAccess: true,
    })
    // Simulate data written by the old application, bypassing the new save normalizer.
    await payload.db.drizzle.execute(sql`
      UPDATE audiences SET rules = jsonb_set(rules, '{children,0,value}', ${JSON.stringify('2026-09-08T10:00:00+08:00')}::jsonb)
      WHERE id = ${doc.id}
    `)
    const legacy = await payload.findByID({
      collection: 'audiences',
      id: doc.id,
      overrideAccess: true,
    })
    const tree = legacy.rules as unknown as RuleTree
    expect(tree.children[0]).toMatchObject({ value: '2026-09-08T10:00:00+08:00' })
    expect(
      evaluateAudience(tree, { currentTime: instant + 1 }, new Map([[parameter.id, parameter]])),
    ).toBe(true)
    await payload.update({
      collection: 'audiences',
      id: doc.id,
      data: { name: 'Legacy date/time renamed' },
      overrideAccess: true,
    })
    const saved = await payload.findByID({
      collection: 'audiences',
      id: doc.id,
      overrideAccess: true,
    })
    expect((saved.rules as unknown as RuleTree).children[0]).toMatchObject({ value: instant })
  })
})
