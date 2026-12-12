import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  // Manual addition outside the tool-emitted block below. 20260525_052723_modify_camp_template's
  // .ts script added background_color to camp_templates but missed version_background_color on
  // _camp_templates_v, even though its .json snapshot declared both. The snapshot lie hides this
  // from migration:create and drift (both treat the snapshot as truth); drift-db found it. Fixing
  // it here keeps the camp_templates schema reconciliation in one migration.
  await db.execute(sql`
  ALTER TABLE "public"."_camp_templates_v" ADD COLUMN IF NOT EXISTS "version_background_color" varchar;
  `)

  await db.execute(sql`
  ALTER TABLE "public"."camp_templates" DROP COLUMN IF EXISTS "status";
  ALTER TABLE "public"."_camp_templates_v" DROP COLUMN IF EXISTS "version_status";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."camp_templates" WHERE "_status" = 'archived'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''archived'' from public.enum_camp_templates_status: % rows in "public"."camp_templates"."_status" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum_camp_templates_status" RENAME TO "__emc_enum_camp_templates_status";
  CREATE TYPE "public"."enum_camp_templates_status" AS ENUM('draft', 'published');
  ALTER TABLE "public"."camp_templates" ALTER COLUMN "_status" DROP DEFAULT;
  ALTER TABLE "public"."camp_templates" ALTER COLUMN "_status" TYPE "public"."enum_camp_templates_status" USING "_status"::text::"public"."enum_camp_templates_status";
  ALTER TABLE "public"."camp_templates" ALTER COLUMN "_status" SET DEFAULT 'draft';
  DROP TYPE "public"."__emc_enum_camp_templates_status";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_camp_templates_v" WHERE "version__status" = 'archived'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''archived'' from public.enum__camp_templates_v_version_status: % rows in "public"."_camp_templates_v"."version__status" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__camp_templates_v_version_status" RENAME TO "__emc_enum__camp_templates_v_version_status";
  CREATE TYPE "public"."enum__camp_templates_v_version_status" AS ENUM('draft', 'published');
  ALTER TABLE "public"."_camp_templates_v" ALTER COLUMN "version__status" DROP DEFAULT;
  ALTER TABLE "public"."_camp_templates_v" ALTER COLUMN "version__status" TYPE "public"."enum__camp_templates_v_version_status" USING "version__status"::text::"public"."enum__camp_templates_v_version_status";
  ALTER TABLE "public"."_camp_templates_v" ALTER COLUMN "version__status" SET DEFAULT 'draft';
  DROP TYPE "public"."__emc_enum__camp_templates_v_version_status";
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TYPE "public"."enum__camp_templates_v_version_status" ADD VALUE IF NOT EXISTS 'archived';
  ALTER TYPE "public"."enum_camp_templates_status" ADD VALUE IF NOT EXISTS 'archived';
  -- column "version_status" of "public"."_camp_templates_v" was dropped by up(); data is not recoverable.
  -- column "status" of "public"."camp_templates" was dropped by up(); data is not recoverable.
  `)

  // Reverses the manual addition from up().
  await db.execute(sql`
  ALTER TABLE "public"."_camp_templates_v" DROP COLUMN IF EXISTS "version_background_color";
  `)
}
