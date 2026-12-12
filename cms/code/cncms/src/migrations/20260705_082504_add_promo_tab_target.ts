import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "target" varchar;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "target" varchar;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "target" varchar;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "target" varchar;
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "target";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "target";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "target";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "target";
  `)
}
