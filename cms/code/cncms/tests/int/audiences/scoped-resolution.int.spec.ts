import type { Payload } from 'payload'
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import { getCacheManager } from '@/plugins/cache-manager'
import { collectAudienceRefs } from '@/federation/audiences/resolveDocAudiences'
import { resolveDocForAudience } from '@/federation/audiences/resolveForAudience'
import type { CacheManager } from '@/plugins/cache-manager'
import getCMS from '@/utilities/getCMS'
import {
  cleanupBulkAudiences,
  seedBulkAudiences,
  type BulkSeedResult,
} from '@test-helpers/seed/audiences-bulk'

/**
 * Proves the audience resolve step — everything *after* the doc is fetched and
 * *before* it is returned to the frontend — stays correct with the `audiences`
 * collection at production scale (tens of thousands of audiences built from
 * thousands of parameters), and reports its timing for inspection.
 *
 * The whole point of doc-scoped resolution is that this cost is O(audiences the
 * doc references), independent of the total count — so the giant table below is
 * deliberately never loaded in full.
 *
 * Precise timing is logged, not asserted: the warm path is dominated by Redis
 * round-trip latency, which varies too much across machines for a tight
 * wall-clock threshold to be stable. Read the median/p95 from the log when
 * tuning. Only a generous hard cap is asserted — loose enough for any machine,
 * but an accidental O(total audiences) load would still blow through it.
 */

const NS = 'perfscope'
const PARAM_COUNT = 2_000
const AUDIENCE_COUNT = 30_000

const HARD_CAP_MS = 200
const ITERATIONS = 300
const DOC_AUDIENCE_REFS = 50

let payload: Payload
let cache: CacheManager
let seed: BulkSeedResult

/**
 * In-memory doc standing in for a fetched page. References 50 distinct audiences
 * spread across different parts of the doc — top-level variant fields, targeted
 * blocks, a nested block group with its own variants, and a separate targeted
 * array — to mirror a heavily personalized page. Still a tiny fraction of the
 * 30k in the table: the resolve only touches what the doc references.
 *
 * The three named controls (gold / platinum / staff) drive the asserted
 * variant/targeting behavior; the rest are filler controls (all match at
 * `score >= 10`) placed in fields the correctness assertions don't inspect.
 */
const buildDoc = () => {
  const f = seed.fillerAudiences // 47 filler controls
  return {
    id: 999,
    slug: `${NS}-doc`,
    heroTitle: 'BASE',
    heroTitleAudVar: [
      { audiences: [seed.audGold], value: 'GOLD' },
      { audiences: [seed.audPlatinum], value: 'PLATINUM' },
    ],
    // Variant field referencing a batch of fillers (different part of the doc).
    subtitle: 'BASE SUB',
    subtitleAudVar: f.slice(0, 10).map((id, i) => ({ audiences: [id], value: `SUB${i}` })),
    sections: [
      { blockType: 'staffOnly', audienceTargeting: [seed.audStaff], text: 'staff' },
      { blockType: 'everyone', text: 'everyone' },
      { blockType: 'goldOnly', audienceTargeting: [seed.audGold], text: 'gold' },
    ],
    // Nested block group: each child carries its own targeting + variant field.
    regions: [
      {
        blockType: 'group',
        children: f.slice(10, 25).map((id, i) => ({
          blockType: 'promo',
          audienceTargeting: [id],
          headline: `BASE${i}`,
          headlineAudVar: [{ audiences: [id], value: `H${i}` }],
        })),
      },
    ],
    // Separate top-level targeted array (another part of the doc).
    promos: f.slice(25, 47).map((id, i) => ({
      blockType: 'promo',
      audienceTargeting: [id],
      text: `promo${i}`,
    })),
  }
}

// Viewer context: score 80 → gold (>=50) matches; platinum (>=100) and
// staff (>=1000) do not.
const CONTEXT = () => ({ [seed.scoreKey]: 80 })

beforeAll(async () => {
  payload = await getCMS()
  cache = getCacheManager()
  const start = performance.now()
  seed = await seedBulkAudiences(payload, {
    ns: NS,
    paramCount: PARAM_COUNT,
    audienceCount: AUDIENCE_COUNT,
  })
  console.log(
    `[scoped-resolution] seed ${seed.totalAudiences} audiences + ${seed.totalParameters} params ` +
      `in ${(performance.now() - start).toFixed(0)}ms`,
  )
}, 180_000)

afterAll(async () => {
  const start = performance.now()
  await cleanupBulkAudiences(payload, NS)
  console.log(`[scoped-resolution] cleanup in ${(performance.now() - start).toFixed(0)}ms`)
}, 180_000)

describe('doc-scoped audience resolution', () => {
  it('seeded the audiences collection to scale', async () => {
    const pool = (
      payload.db as unknown as {
        pool: { query<R>(text: string): Promise<{ rows: R[] }> }
      }
    ).pool
    const {
      rows: [{ count }],
    } = await pool.query<{ count: number }>(`SELECT count(*)::int AS count FROM audiences`)
    expect(Number(count)).toBeGreaterThanOrEqual(AUDIENCE_COUNT)
  })

  it(`references ${DOC_AUDIENCE_REFS} distinct audiences across the doc`, () => {
    expect(collectAudienceRefs(buildDoc())).toHaveLength(DOC_AUDIENCE_REFS)
  })

  it('resolves variants and targeting correctly against the matched set', async () => {
    const resolved = (await resolveDocForAudience(cache, payload, buildDoc(), CONTEXT())) as Record<
      string,
      unknown
    >

    // Variant overlay: only the gold variant matches → its value wins, and the
    // `*AudVar` sibling is stripped from the output.
    expect(resolved.heroTitle).toBe('GOLD')
    expect(resolved.heroTitleAudVar).toBeUndefined()

    // Targeting: staff-only block dropped (not matched); everyone + gold kept.
    const sections = resolved.sections as Array<Record<string, unknown>>
    expect(sections.map((s) => s.blockType)).toEqual(['everyone', 'goldOnly'])
    // `audienceTargeting` is stripped from the kept blocks.
    expect(sections.every((s) => !('audienceTargeting' in s))).toBe(true)
  })

  it('falls back to base values when nothing matches', async () => {
    const resolved = (await resolveDocForAudience(cache, payload, buildDoc(), {
      [seed.scoreKey]: 0,
    })) as Record<string, unknown>

    expect(resolved.heroTitle).toBe('BASE')
    const sections = resolved.sections as Array<Record<string, unknown>>
    // Both targeted blocks drop; only the untargeted one survives.
    expect(sections.map((s) => s.blockType)).toEqual(['everyone'])
  })

  it(`resolves in under ${HARD_CAP_MS}ms at ${AUDIENCE_COUNT.toLocaleString()} audiences`, async () => {
    const doc = buildDoc()
    const context = CONTEXT()

    // Warm the per-id cache for the referenced audiences + their parameter.
    await resolveDocForAudience(cache, payload, doc, context)

    const durations: number[] = []
    for (let i = 0; i < ITERATIONS; i++) {
      const start = performance.now()
      await resolveDocForAudience(cache, payload, doc, context)
      durations.push(performance.now() - start)
    }

    durations.sort((a, b) => a - b)
    const median = durations[Math.floor(durations.length / 2)]
    const p95 = durations[Math.floor(durations.length * 0.95)]
    const max = durations[durations.length - 1]

    console.log(
      `[scoped-resolution] audiences=${seed.totalAudiences} params=${seed.totalParameters} ` +
        `docRefs=${collectAudienceRefs(doc).length} ` +
        `median=${median.toFixed(3)}ms p95=${p95.toFixed(3)}ms max=${max.toFixed(3)}ms`,
    )

    expect(median).toBeLessThan(HARD_CAP_MS)
  }, 60_000)
})
