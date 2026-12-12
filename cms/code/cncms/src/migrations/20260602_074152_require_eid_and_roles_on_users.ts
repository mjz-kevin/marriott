import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  // Backfill any existing users with NULL eid using their id as a placeholder
  await db.execute(sql`
  UPDATE "users" SET "eid" = 'UNKNOWN_' || "id" WHERE "eid" IS NULL;
  `)
  await db.execute(sql`
  ALTER TABLE "users" ALTER COLUMN "eid" SET NOT NULL;
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "users" ALTER COLUMN "eid" DROP NOT NULL;
  `)
}
