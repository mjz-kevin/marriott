import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { randomBytes } from 'crypto'

import { sql } from '@payloadcms/db-postgres'

/**
 * Seed the five member audience parameters (member level, points balance,
 * nights to next level, days since joining, member country) so every
 * environment shares the same wire vocabulary that audience rules compose
 * over.
 *
 * Raw SQL only (no Payload runtime) per migration rules — the on-disk schema
 * during migration need not match the current source model.
 */

interface ParameterSeed {
  key: string
  type: 'text' | 'number' | 'boolean' | 'enum' | 'dateTime'
  source: 'wire' | 'server'
  labelZh: string
  descriptionZh?: string
  options?: Array<{ value: string; labelZh: string }>
}

const PARAMETERS: ParameterSeed[] = [
  {
    key: 'memberLevel',
    type: 'enum',
    source: 'wire',
    labelZh: '会员等级',
    descriptionZh: '万豪旅享家会员等级。值为等级 code,与 member-levels 字典一致。',
    options: [
      { value: 'BASIC', labelZh: '会员' },
      { value: 'SILVER', labelZh: '银卡会员' },
      { value: 'GOLD', labelZh: '金卡会员' },
      { value: 'PLATINUM', labelZh: '白金卡会员' },
      { value: 'TITANIUM', labelZh: '钛金卡会员' },
      { value: 'AMBASSADOR', labelZh: '大使卡会员' },
    ],
  },
  {
    key: 'memberPointsBalance',
    type: 'number',
    source: 'wire',
    labelZh: '会员积分余额',
    descriptionZh: '会员当前可用积分余额(整数)。',
  },
  {
    key: 'memberNightNextLevel',
    type: 'number',
    source: 'wire',
    labelZh: '距离下一级所需间夜数',
    descriptionZh: '会员距离升级至下一会员等级所需的剩余间夜数。已达最高等级时为 0。',
  },
  {
    key: 'memberDaysSinceJoining',
    type: 'number',
    source: 'wire',
    labelZh: '会员加入天数',
    descriptionZh: '用户成为会员后的累计天数(整数,自加入日期起算)。',
  },
  {
    key: 'memberCountry',
    type: 'text',
    source: 'wire',
    labelZh: '会员国家/地区',
    descriptionZh:
      '会员资料地址中的国家/地区,值为 ISO 3166-1 alpha-2 两位国家代码(如 CN、GB),取自会员地址的国家代码(address.country.code)。',
  },
]

const KEYS = PARAMETERS.map((p) => p.key)

export async function up({ db }: MigrateUpArgs): Promise<void> {
  for (const param of PARAMETERS) {
    // ON CONFLICT keeps this idempotent and a no-op where the key already exists.
    const inserted = await db.execute(
      sql`INSERT INTO "audience_parameters" ("key", "type", "source", "active_ind", "updated_at", "created_at")
          VALUES (${param.key}, ${param.type}, ${param.source}, true, NOW(), NOW())
          ON CONFLICT ("key") DO NOTHING
          RETURNING "id"`,
    )

    if (inserted.rows.length === 0) continue
    const parentId = (inserted.rows[0] as { id: number }).id

    await db.execute(
      sql`INSERT INTO "audience_parameters_locales" ("label", "description", "_locale", "_parent_id")
          VALUES (${param.labelZh}, ${param.descriptionZh ?? null}, 'zh', ${parentId})`,
    )

    if (!param.options) continue
    for (let i = 0; i < param.options.length; i++) {
      const option = param.options[i]
      const optionId = randomBytes(12).toString('hex')
      await db.execute(
        sql`INSERT INTO "audience_parameters_options" ("_order", "_parent_id", "id", "value")
            VALUES (${i + 1}, ${parentId}, ${optionId}, ${option.value})`,
      )
      await db.execute(
        sql`INSERT INTO "audience_parameters_options_locales" ("label", "_locale", "_parent_id")
            VALUES (${option.labelZh}, 'zh', ${optionId})`,
      )
    }
  }
}

export async function down({ db }: MigrateDownArgs): Promise<void> {
  for (const key of KEYS) {
    const found = await db.execute(
      sql`SELECT "id" FROM "audience_parameters" WHERE "key" = ${key} LIMIT 1`,
    )
    if (found.rows.length === 0) continue
    const parentId = (found.rows[0] as { id: number }).id

    await db.execute(
      sql`DELETE FROM "audience_parameters_options_locales"
          WHERE "_parent_id" IN (SELECT "id" FROM "audience_parameters_options" WHERE "_parent_id" = ${parentId})`,
    )
    await db.execute(
      sql`DELETE FROM "audience_parameters_options" WHERE "_parent_id" = ${parentId}`,
    )
    await db.execute(
      sql`DELETE FROM "audience_parameters_locales" WHERE "_parent_id" = ${parentId}`,
    )
    await db.execute(sql`DELETE FROM "audience_parameters" WHERE "id" = ${parentId}`)
  }
}
