import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_enabled" boolean DEFAULT true;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_scope" varchar DEFAULT 'block';
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_event_name" varchar DEFAULT '';
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_track_impression" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_track_click" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_tracking_id" varchar;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD COLUMN "tracking_additional_metadata" jsonb;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_enabled" boolean DEFAULT true;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_scope" varchar DEFAULT 'block';
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_event_name" varchar DEFAULT '';
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_track_impression" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_track_click" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_tracking_id" varchar;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_additional_metadata" jsonb;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_enabled" boolean DEFAULT true;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_scope" varchar DEFAULT 'block';
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_event_name" varchar DEFAULT '';
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_track_impression" boolean DEFAULT false;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_track_click" boolean DEFAULT false;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_tracking_id" varchar;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD COLUMN "tracking_additional_metadata" jsonb;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_enabled" boolean DEFAULT true;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_scope" varchar DEFAULT 'block';
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_event_name" varchar DEFAULT '';
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_track_impression" boolean DEFAULT false;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_track_click" boolean DEFAULT false;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_tracking_id" varchar;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD COLUMN "tracking_additional_metadata" jsonb;
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_enabled";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_scope";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_event_name";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_track_impression";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_track_click";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_tracking_id";
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DROP COLUMN "tracking_additional_metadata";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_enabled";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_scope";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_event_name";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_track_impression";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_track_click";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_tracking_id";
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_additional_metadata";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_enabled";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_scope";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_event_name";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_track_impression";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_track_click";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_tracking_id";
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DROP COLUMN "tracking_additional_metadata";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_enabled";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_scope";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_event_name";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_track_impression";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_track_click";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_tracking_id";
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DROP COLUMN "tracking_additional_metadata";
  `)
}
