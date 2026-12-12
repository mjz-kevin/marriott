import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  CREATE TYPE "public"."enum_audit_logs_user_action" AS ENUM('create', 'login', 'logout', 'saveDraft', 'autosave', 'submitForReview', 'startReview', 'takeOverReview', 'approve', 'requestChanges', 'recall', 'publish', 'unpublish');
  ALTER TABLE "audit_logs" ADD COLUMN "user_action" "enum_audit_logs_user_action";
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "audit_logs" DROP COLUMN "user_action";
  DROP TYPE "public"."enum_audit_logs_user_action";
  `)
}
