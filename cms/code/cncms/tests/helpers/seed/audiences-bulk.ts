import type { Payload } from 'payload'

import type { RuleTree } from '@/federation/audiences/types'

/** Minimal node-postgres pool surface — avoids a direct dependency on `pg`. */
interface QueryPool {
  query<R = Record<string, unknown>>(text: string, params?: unknown[]): Promise<{ rows: R[] }>
}

/**
 * Seeds the `audiences` collection to production scale — tens of thousands of
 * audiences composed from thousands of parameters — so the scoped-resolution
 * performance test runs against a realistically large table.
 *
 * Everything is written with raw SQL through the node-postgres pool, NOT the
 * Local API. Two reasons:
 *   1. Speed — 30k audiences land in a single `INSERT … SELECT generate_series`
 *      instead of 30k round-trips.
 *   2. It bypasses the `validateRuleTree` hook, whose own `limit: 1000`
 *      parameter lookup would reject control audiences referencing a parameter
 *      created beyond the first 1000 rows (the very limitation this work fixes).
 *
 * The thousands of "noise" parameters/audiences exist only to bloat the table.
 * The few "control" rows have known ids and deterministic rules so the test can
 * assert correct variant selection and targeting against a known matched set.
 */

interface BulkSeedOptions {
  /** Unique per-file namespace; prefixes every key/slug for parallel-safe cleanup. */
  ns: string
  /** Number of noise parameters (the "thousands of params"). */
  paramCount: number
  /** Number of noise audiences (the "tens of thousands of audiences"). */
  audienceCount: number
}

export interface BulkSeedResult {
  /** Wire key of the control `number` parameter the control audiences gate on. */
  scoreKey: string
  scoreParamId: number
  /** Control audience: matches when `score >= 50`. */
  audGold: number
  /** Control audience: matches when `score >= 100`. */
  audPlatinum: number
  /** Control audience: matches when `score >= 1000`. */
  audStaff: number
  /**
   * Extra control audiences (all gate `score >= 10`, so they match whenever the
   * three named controls' lower bound does) for the doc to reference across its
   * fields, letting the test exercise a realistic "many refs" doc.
   */
  fillerAudiences: number[]
  totalAudiences: number
  totalParameters: number
}

/** Extra control audiences beyond the three named ones (gold/platinum/staff). */
const FILLER_COUNT = 47

const poolOf = (payload: Payload): QueryPool => (payload.db as unknown as { pool: QueryPool }).pool

const scoreRule = (parameterId: number, threshold: number): RuleTree => ({
  combinator: 'and',
  children: [{ parameterId, operator: 'greaterThanOrEqual', value: threshold }],
})

export async function seedBulkAudiences(
  payload: Payload,
  { ns, paramCount, audienceCount }: BulkSeedOptions,
): Promise<BulkSeedResult> {
  const pool = poolOf(payload)

  // 1) Control parameter (low id, known) + control audiences referencing it.
  const scoreKey = `${ns}Score`
  const {
    rows: [{ id: scoreParamId }],
  } = await pool.query<{ id: number }>(
    `INSERT INTO audience_parameters (key, type, source, active_ind, updated_at, created_at)
     VALUES ($1, 'number', 'wire', true, now(), now())
     RETURNING id`,
    [scoreKey],
  )

  const insertControlAudience = async (suffix: string, threshold: number): Promise<number> => {
    const {
      rows: [{ id }],
    } = await pool.query<{ id: number }>(
      `INSERT INTO audiences (name, slug, active_ind, rules, updated_at, created_at)
       VALUES ($1, $2, true, $3::jsonb, now(), now())
       RETURNING id`,
      [`${ns} ${suffix}`, `${ns}-c-${suffix}`, JSON.stringify(scoreRule(scoreParamId, threshold))],
    )
    return id
  }

  const audGold = await insertControlAudience('gold', 50)
  const audPlatinum = await insertControlAudience('platinum', 100)
  const audStaff = await insertControlAudience('staff', 1000)

  // 1b) Filler control audiences — known ids, all gating `score >= 10`, for the
  //     doc to reference across its fields (variant overlays + targeted blocks).
  await pool.query(
    `INSERT INTO audiences (name, slug, active_ind, rules, updated_at, created_at)
     SELECT $1 || g, $2 || g, true,
       jsonb_build_object(
         'combinator', 'and',
         'children', jsonb_build_array(
           jsonb_build_object('parameterId', $3::int, 'operator', 'greaterThanOrEqual', 'value', 10)
         )
       ),
       now(), now()
     FROM generate_series(1, $4) g`,
    [`${ns} filler `, `${ns}-f-`, scoreParamId, FILLER_COUNT],
  )
  const { rows: fillerRows } = await pool.query<{ id: number }>(
    `SELECT id FROM audiences WHERE slug LIKE $1 ORDER BY id`,
    [`${ns}-f-%`],
  )
  const fillerAudiences = fillerRows.map((row) => row.id)

  // 2) Noise parameters — bulk insert (never referenced by the test doc).
  await pool.query(
    `INSERT INTO audience_parameters (key, type, source, active_ind, updated_at, created_at)
     SELECT $1 || g, 'number', 'wire', true, now(), now()
     FROM generate_series(1, $2) g`,
    [`${ns}_np_`, paramCount],
  )
  const {
    rows: [{ min: minNoiseParamId, span }],
  } = await pool.query<{ min: number; span: number }>(
    `SELECT min(id)::int AS min, (max(id) - min(id) + 1)::int AS span
     FROM audience_parameters WHERE key LIKE $1`,
    [`${ns}_np_%`],
  )

  // 3) Noise audiences — bulk insert, each gating on a random noise parameter.
  await pool.query(
    `INSERT INTO audiences (name, slug, active_ind, rules, updated_at, created_at)
     SELECT $1 || g, $2 || g, true,
       jsonb_build_object(
         'combinator', 'and',
         'children', jsonb_build_array(
           jsonb_build_object(
             'parameterId', ($3 + floor(random() * $4)::int),
             'operator', 'greaterThan',
             'value', 0
           )
         )
       ),
       now(), now()
     FROM generate_series(1, $5) g`,
    [`${ns} noise `, `${ns}-na-`, minNoiseParamId, span, audienceCount],
  )

  return {
    scoreKey,
    scoreParamId,
    audGold,
    audPlatinum,
    audStaff,
    fillerAudiences,
    totalAudiences: audienceCount + 3 + FILLER_COUNT,
    totalParameters: paramCount + 1,
  }
}

export async function cleanupBulkAudiences(payload: Payload, ns: string): Promise<void> {
  const pool = poolOf(payload)
  await pool.query(`DELETE FROM audiences WHERE slug LIKE $1`, [`${ns}-%`])
  await pool.query(`DELETE FROM audience_parameters WHERE key LIKE $1`, [`${ns}%`])
}
