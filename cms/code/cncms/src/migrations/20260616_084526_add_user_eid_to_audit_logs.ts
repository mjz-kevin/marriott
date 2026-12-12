import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "audit_logs" ADD COLUMN "user_eid" varchar;
  CREATE INDEX "audit_logs_user_eid_idx" ON "audit_logs" USING btree ("user_eid");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  DROP INDEX "audit_logs_user_eid_idx";
  ALTER TABLE "audit_logs" DROP COLUMN "user_eid";
  `)
}
