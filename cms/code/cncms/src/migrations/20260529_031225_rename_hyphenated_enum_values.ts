import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TYPE "public"."enum_sandbox_pages_blocks_hero_variant" RENAME VALUE 'with-countdown' TO 'withCountdown';
  ALTER TYPE "public"."enum_sandbox_pages_blocks_disclaimer_display" RENAME VALUE 'fine-print' TO 'finePrint';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'top-left' TO 'topLeft';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'top-right' TO 'topRight';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'bottom-left' TO 'bottomLeft';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'bottom-right' TO 'bottomRight';
  ALTER TYPE "public"."enum__sandbox_pages_v_blocks_hero_variant" RENAME VALUE 'with-countdown' TO 'withCountdown';
  ALTER TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_display" RENAME VALUE 'fine-print' TO 'finePrint';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'top-left' TO 'topLeft';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'top-right' TO 'topRight';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottom-left' TO 'bottomLeft';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottom-right' TO 'bottomRight';
  ALTER TYPE "public"."enum_camp_templates_blocks_hero_variant" RENAME VALUE 'with-countdown' TO 'withCountdown';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'top-left' TO 'topLeft';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'top-right' TO 'topRight';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'bottom-left' TO 'bottomLeft';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'bottom-right' TO 'bottomRight';
  ALTER TYPE "public"."enum_camp_templates_blocks_disclaimer_display" RENAME VALUE 'fine-print' TO 'finePrint';
  ALTER TYPE "public"."enum__camp_templates_v_blocks_hero_variant" RENAME VALUE 'with-countdown' TO 'withCountdown';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'top-left' TO 'topLeft';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'top-right' TO 'topRight';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottom-left' TO 'bottomLeft';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottom-right' TO 'bottomRight';
  ALTER TYPE "public"."enum__camp_templates_v_blocks_disclaimer_display" RENAME VALUE 'fine-print' TO 'finePrint';
  ALTER TABLE "sandbox_pages_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'finePrint';
  ALTER TABLE "sandbox_pages_blks_bnft_card" ALTER COLUMN "tag_placement" SET DEFAULT 'topRight';
  ALTER TABLE "_sandbox_pages_v_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'finePrint';
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v" ALTER COLUMN "tag_placement" SET DEFAULT 'topRight';
  ALTER TABLE "camp_templates_blks_bnft_card" ALTER COLUMN "tag_placement" SET DEFAULT 'topRight';
  ALTER TABLE "camp_templates_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'finePrint';
  ALTER TABLE "_camp_templates_blks_bnft_card_v" ALTER COLUMN "tag_placement" SET DEFAULT 'topRight';
  ALTER TABLE "_camp_templates_v_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'finePrint';
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "sandbox_pages_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'fine-print';
  ALTER TABLE "sandbox_pages_blks_bnft_card" ALTER COLUMN "tag_placement" SET DEFAULT 'top-right';
  ALTER TABLE "_sandbox_pages_v_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'fine-print';
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v" ALTER COLUMN "tag_placement" SET DEFAULT 'top-right';
  ALTER TABLE "camp_templates_blks_bnft_card" ALTER COLUMN "tag_placement" SET DEFAULT 'top-right';
  ALTER TABLE "camp_templates_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'fine-print';
  ALTER TABLE "_camp_templates_blks_bnft_card_v" ALTER COLUMN "tag_placement" SET DEFAULT 'top-right';
  ALTER TABLE "_camp_templates_v_blocks_disclaimer" ALTER COLUMN "display" SET DEFAULT 'fine-print';
  ALTER TYPE "public"."enum__camp_templates_v_blocks_disclaimer_display" RENAME VALUE 'finePrint' TO 'fine-print';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottomRight' TO 'bottom-right';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottomLeft' TO 'bottom-left';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'topRight' TO 'top-right';
  ALTER TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" RENAME VALUE 'topLeft' TO 'top-left';
  ALTER TYPE "public"."enum__camp_templates_v_blocks_hero_variant" RENAME VALUE 'withCountdown' TO 'with-countdown';
  ALTER TYPE "public"."enum_camp_templates_blocks_disclaimer_display" RENAME VALUE 'finePrint' TO 'fine-print';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'bottomRight' TO 'bottom-right';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'bottomLeft' TO 'bottom-left';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'topRight' TO 'top-right';
  ALTER TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" RENAME VALUE 'topLeft' TO 'top-left';
  ALTER TYPE "public"."enum_camp_templates_blocks_hero_variant" RENAME VALUE 'withCountdown' TO 'with-countdown';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottomRight' TO 'bottom-right';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'bottomLeft' TO 'bottom-left';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'topRight' TO 'top-right';
  ALTER TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" RENAME VALUE 'topLeft' TO 'top-left';
  ALTER TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_display" RENAME VALUE 'finePrint' TO 'fine-print';
  ALTER TYPE "public"."enum__sandbox_pages_v_blocks_hero_variant" RENAME VALUE 'withCountdown' TO 'with-countdown';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'bottomRight' TO 'bottom-right';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'bottomLeft' TO 'bottom-left';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'topRight' TO 'top-right';
  ALTER TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" RENAME VALUE 'topLeft' TO 'top-left';
  ALTER TYPE "public"."enum_sandbox_pages_blocks_disclaimer_display" RENAME VALUE 'finePrint' TO 'fine-print';
  ALTER TYPE "public"."enum_sandbox_pages_blocks_hero_variant" RENAME VALUE 'withCountdown' TO 'with-countdown';
  `)
}
