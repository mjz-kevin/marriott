import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { sql } from '@payloadcms/db-postgres'

/**
 * Reconcile the default audience parameters with the canonical set:
 *  - rename the mis-spelled `memberNightNextLevel` key → `memberNightsNextLevel`, and
 *  - add the `currentTime` server-computed parameter, which was only ever created by
 *    hand in some environments and never seeded.
 *
 * Data-only (no schema change), idempotent, raw SQL only (no Payload runtime) per
 * migration rules. Depends on the `source` / `server_provider` columns and the
 * `dateTime` type value added by `20260512_124140_audience_parameters_time_source`.
 */

const OLD_KEY = 'memberNightNextLevel'
const NEW_KEY = 'memberNightsNextLevel'

export async function up({ db }: MigrateUpArgs): Promise<void> {
  // Rename the mis-spelled key, but only when the corrected key is free (avoids
  // a unique-constraint clash if the environment already has the new key).
  await db.execute(
    sql`UPDATE "audience_parameters"
        SET "key" = ${NEW_KEY}, "updated_at" = NOW()
        WHERE "key" = ${OLD_KEY}
          AND NOT EXISTS (SELECT 1 FROM "audience_parameters" WHERE "key" = ${NEW_KEY})`,
  )

  // Add the currentTime server-computed parameter if it does not already exist.
  const inserted = await db.execute(
    sql`INSERT INTO "audience_parameters"
          ("key", "type", "source", "server_provider", "active_ind", "updated_at", "created_at")
        VALUES ('currentTime', 'dateTime', 'server', 'currentDateTime', true, NOW(), NOW())
        ON CONFLICT ("key") DO NOTHING
        RETURNING "id"`,
  )
  if (inserted.rows.length === 0) return

  const parentId = (inserted.rows[0] as { id: number }).id
  await db.execute(
    sql`INSERT INTO "audience_parameters_locales" ("label", "description", "_locale", "_parent_id")
        VALUES (
          '时间窗',
          '服务端计算的当前 UTC 时间。用于按时间窗发布内容(例如未来生效的活动页)。',
          'zh',
          ${parentId}
        )`,
  )
}

export async function down({ db }: MigrateDownArgs): Promise<void> {
  // Remove only what this migration added.
  const found = await db.execute(
    sql`SELECT "id" FROM "audience_parameters" WHERE "key" = 'currentTime' LIMIT 1`,
  )
  if (found.rows.length > 0) {
    const parentId = (found.rows[0] as { id: number }).id
    await db.execute(
      sql`DELETE FROM "audience_parameters_locales" WHERE "_parent_id" = ${parentId}`,
    )
    await db.execute(sql`DELETE FROM "audience_parameters" WHERE "id" = ${parentId}`)
  }

  // Reverse the rename, again guarding against a clash with the old key.
  await db.execute(
    sql`UPDATE "audience_parameters"
        SET "key" = ${OLD_KEY}, "updated_at" = NOW()
        WHERE "key" = ${NEW_KEY}
          AND NOT EXISTS (SELECT 1 FROM "audience_parameters" WHERE "key" = ${OLD_KEY})`,
  )
}
