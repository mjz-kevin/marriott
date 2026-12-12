import type { Payload } from 'payload'

import type {
  AudienceParameter,
  AudienceParameterType,
  Operator,
  RuleTree,
} from '@/federation/audiences/types'

/**
 * Per-file namespace prefix. Integration test files share one database and run
 * in parallel forks, so two files seeding the same audience slugs / parameter
 * keys would clobber each other — one file's `cleanupAudiences` deletes the
 * other's just-seeded rows mid-test (FK violations on the version `_rels`
 * tables). Each caller passes a unique `ns` to isolate its own rows. Must be
 * lowercase alphanumeric: it prefixes both kebab-case slugs (`${ns}-${suffix}`)
 * and lowerCamelCase parameter keys (`${ns}${Capitalized}`).
 */
const capitalize = (s: string) => s.charAt(0).toUpperCase() + s.slice(1)

interface ParameterSeed {
  key: string
  label: string
  type: AudienceParameterType
  options?: Array<{ value: string; label: string }>
}

interface AudienceSeed {
  name: string
  slugSuffix: string
  rules: (paramsByKey: Record<string, number>) => RuleTree
}

const parameterSeeds: ParameterSeed[] = [
  {
    key: 'memberLevel',
    label: 'Member Level',
    type: 'enum',
    options: [
      { value: 'silver', label: 'Silver' },
      { value: 'gold', label: 'Gold' },
      { value: 'platinum', label: 'Platinum' },
      { value: 'titanium', label: 'Titanium' },
      { value: 'ambassador', label: 'Ambassador' },
    ],
  },
  { key: 'memberPoints', label: 'Member Points', type: 'number' },
  { key: 'geoCity', label: 'Geo City', type: 'text' },
  { key: 'isStaff', label: 'Is Staff', type: 'boolean' },
]

const leaf = (
  parameterId: number,
  operator: Operator,
  value: unknown,
): RuleTree['children'][number] => ({
  parameterId,
  operator,
  value: value === undefined ? null : value,
})

const audienceSeeds: AudienceSeed[] = [
  {
    name: 'Gold members in Shanghai',
    slugSuffix: 'gold-shanghai',
    rules: (p) => ({
      combinator: 'and',
      children: [leaf(p.memberLevel, 'equals', 'gold'), leaf(p.geoCity, 'equals', 'shanghai')],
    }),
  },
  {
    name: 'High-value members',
    slugSuffix: 'high-value',
    rules: (p) => ({
      combinator: 'and',
      children: [leaf(p.memberPoints, 'between', [3000, 10000])],
    }),
  },
  {
    name: 'Staff only',
    slugSuffix: 'staff',
    rules: (p) => ({
      combinator: 'and',
      children: [leaf(p.isStaff, 'isTrue', null)],
    }),
  },
  {
    name: 'Bi-city sprint',
    slugSuffix: 'bi-city',
    rules: (p) => ({
      combinator: 'and',
      children: [
        leaf(p.geoCity, 'isOneOf', ['shanghai', 'chengdu']),
        leaf(p.memberPoints, 'between', [3000, 10000]),
      ],
    }),
  },
]

export interface SeededAudiences {
  parametersByKey: Record<string, AudienceParameter>
  audienceIdBySuffix: Record<string, number>
}

export async function seedAudiences(payload: Payload, ns: string): Promise<SeededAudiences> {
  const parametersByKey: Record<string, AudienceParameter> = {}

  for (const seed of parameterSeeds) {
    const nsKey = `${ns}${capitalize(seed.key)}`
    const doc = await payload.create({
      collection: 'audience-parameters',
      data: {
        key: nsKey,
        label: seed.label,
        type: seed.type,
        options: seed.options ?? [],
        activeInd: true,
        source: 'wire',
      } as never,
      overrideAccess: true,
    })
    // Map stays keyed by the semantic key (`memberLevel`) so rule builders can
    // resolve parameter ids by meaning; the DB row carries the namespaced key.
    parametersByKey[seed.key] = {
      id: doc.id as number,
      key: nsKey,
      label: seed.label,
      type: seed.type,
      options: (seed.options ?? []) as AudienceParameter['options'],
      activeInd: true,
      source: 'wire',
    }
  }

  const paramIdByKey: Record<string, number> = {}
  for (const [key, p] of Object.entries(parametersByKey)) paramIdByKey[key] = p.id

  const audienceIdBySuffix: Record<string, number> = {}
  for (const seed of audienceSeeds) {
    const doc = await payload.create({
      collection: 'audiences',
      data: {
        name: seed.name,
        slug: `${ns}-${seed.slugSuffix}`,
        activeInd: true,
        rules: seed.rules(paramIdByKey) as unknown as Record<string, unknown>,
      },
      overrideAccess: true,
    })
    audienceIdBySuffix[seed.slugSuffix] = doc.id as number
  }

  return { parametersByKey, audienceIdBySuffix }
}

export async function cleanupAudiences(payload: Payload, ns: string): Promise<void> {
  await payload.delete({
    collection: 'audiences',
    where: { slug: { like: `${ns}-` } },
    overrideAccess: true,
  })
  await payload.delete({
    collection: 'audience-parameters',
    where: { key: { in: parameterSeeds.map((p) => `${ns}${capitalize(p.key)}`) } },
    overrideAccess: true,
  })
}
