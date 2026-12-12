import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TYPE "public"."enum_audit_logs_user_action" ADD VALUE 'delete' BEFORE 'login';
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "audit_logs" ALTER COLUMN "user_action" SET DATA TYPE text;
  DROP TYPE "public"."enum_audit_logs_user_action";
  CREATE TYPE "public"."enum_audit_logs_user_action" AS ENUM('create', 'login', 'logout', 'saveDraft', 'autosave', 'submitForReview', 'startReview', 'takeOverReview', 'approve', 'requestChanges', 'recall', 'publish', 'unpublish');
  ALTER TABLE "audit_logs" ALTER COLUMN "user_action" SET DATA TYPE "public"."enum_audit_logs_user_action" USING "user_action"::"public"."enum_audit_logs_user_action";
  `)
}
