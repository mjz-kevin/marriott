import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" DROP CONSTRAINT IF EXISTS "loyalty_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk";
ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" DROP CONSTRAINT IF EXISTS "_loyalty_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk";
ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" DROP CONSTRAINT IF EXISTS "sandbox_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk";
ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" DROP CONSTRAINT IF EXISTS "_sandbox_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk";
ALTER TABLE "reviews_rels" DROP CONSTRAINT IF EXISTS "reviews_rels_campaign_pages_fk";
ALTER TABLE "workflows_rels" DROP CONSTRAINT IF EXISTS "workflows_rels_campaign_pages_fk";
ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_campaign_pages_fk";
ALTER TYPE "public"."enum_campaign_pages_blocks_hero_variant" RENAME TO "enum_camp_templates_blocks_hero_variant";
ALTER TYPE "public"."enum_campaign_pages_blocks_promo_card_variant" RENAME TO "enum_camp_templates_blks_prm_card_variant";
ALTER TYPE "public"."enum_campaign_pages_blocks_promo_content_layout_type" RENAME TO "enum_camp_templates_blks_promo_cnt_layout_type";
ALTER TYPE "public"."enum_campaign_pages_status" RENAME TO "enum_camp_templates_status";
ALTER TYPE "public"."enum_campaign_pages_workflow_status" RENAME TO "enum_camp_templates_workflow_status";
ALTER TYPE "public"."enum__campaign_pages_v_blocks_hero_variant" RENAME TO "enum__camp_templates_v_blocks_hero_variant";
ALTER TYPE "public"."enum__campaign_pages_v_blocks_promo_card_variant" RENAME TO "enum__camp_templates_blks_prm_card_v_variant";
ALTER TYPE "public"."enum__campaign_pages_v_blocks_promo_content_layout_type" RENAME TO "enum__camp_templates_blks_promo_cnt_v_layout_type";
ALTER TYPE "public"."enum__campaign_pages_v_version_status" RENAME TO "enum__camp_templates_v_version_status";
ALTER TYPE "public"."enum__campaign_pages_v_version_workflow_status" RENAME TO "enum__camp_templates_v_version_workflow_status";
ALTER TYPE "public"."enum__campaign_pages_v_published_locale" RENAME TO "enum__camp_templates_v_published_locale";
ALTER TYPE "public"."enum_camp_templates_status" ADD VALUE IF NOT EXISTS 'archived';
ALTER TYPE "public"."enum__camp_templates_v_version_status" ADD VALUE IF NOT EXISTS 'archived';
ALTER TABLE "campaign_pages" RENAME TO "camp_templates";
ALTER TABLE "_campaign_pages_v" RENAME TO "_camp_templates_v";
ALTER TABLE "campaign_pages_rels" RENAME TO "camp_templates_rels";
ALTER TABLE "_campaign_pages_v_rels" RENAME TO "_camp_templates_v_rels";
ALTER TABLE "campaign_pages_blocks_hero" RENAME TO "camp_templates_blocks_hero";
ALTER TABLE "campaign_pages_blocks_hero_images" RENAME TO "camp_templates_blocks_hero_images";
ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" RENAME TO "camp_templates_blocks_hero_headline_aud_var";
ALTER TABLE "campaign_pages_blocks_cta_text" RENAME TO "camp_templates_blocks_cta_text";
ALTER TABLE "campaign_pages_blocks_cta_button" RENAME TO "camp_templates_blocks_cta_button";
ALTER TABLE "campaign_pages_blocks_cta" RENAME TO "camp_templates_blocks_cta";
ALTER TABLE "campaign_pages_blocks_navigation_banner" RENAME TO "camp_templates_blks_nav_banner";
ALTER TABLE "campaign_pages_blocks_promo_card_image" RENAME TO "camp_templates_blocks_prm_crd_img";
ALTER TABLE "campaign_pages_blocks_promo_card" RENAME TO "camp_templates_blks_prm_card";
ALTER TABLE "campaign_pages_blocks_promo_card_icon" RENAME TO "camp_templates_blocks_bnft_crd_icon";
ALTER TABLE "campaign_pages_blocks_promo_image" RENAME TO "camp_templates_blocks_promo_image";
ALTER TABLE "campaign_pages_blocks_promo_content" RENAME TO "camp_templates_blks_promo_cnt";
ALTER TABLE "campaign_pages_blocks_promo_banner" RENAME TO "camp_templates_blks_prm_banner";
ALTER TABLE "_campaign_pages_v_blocks_hero" RENAME TO "_camp_templates_v_blocks_hero";
ALTER TABLE "_campaign_pages_v_blocks_hero_images" RENAME TO "_camp_templates_v_blocks_hero_images";
ALTER TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" RENAME TO "_camp_templates_v_blocks_hero_headline_aud_var";
ALTER TABLE "_campaign_pages_v_blocks_cta_text" RENAME TO "_camp_templates_v_blocks_cta_text";
ALTER TABLE "_campaign_pages_v_blocks_cta_button" RENAME TO "_camp_templates_v_blocks_cta_button";
ALTER TABLE "_campaign_pages_v_blocks_cta" RENAME TO "_camp_templates_v_blocks_cta";
ALTER TABLE "_campaign_pages_v_blocks_navigation_banner" RENAME TO "_camp_templates_blks_nav_banner_v";
ALTER TABLE "_campaign_pages_v_blocks_promo_card_image" RENAME TO "_camp_templates_v_blocks_prm_crd_img";
ALTER TABLE "_campaign_pages_v_blocks_promo_card" RENAME TO "_camp_templates_blks_prm_card_v";
ALTER TABLE "_campaign_pages_v_blocks_promo_card_icon" RENAME TO "_camp_templates_v_blocks_bnft_crd_icon";
ALTER TABLE "_campaign_pages_v_blocks_promo_image" RENAME TO "_camp_templates_v_blocks_promo_image";
ALTER TABLE "_campaign_pages_v_blocks_promo_content" RENAME TO "_camp_templates_blks_promo_cnt_v";
ALTER TABLE "_campaign_pages_v_blocks_promo_banner" RENAME TO "_camp_templates_blks_prm_banner_v";
ALTER INDEX "reviews_rels_campaign_pages_id_idx" RENAME TO "reviews_rels_camp_templates_id_idx";
ALTER INDEX "workflows_rels_campaign_pages_id_idx" RENAME TO "workflows_rels_camp_templates_id_idx";
ALTER INDEX "payload_locked_documents_rels_campaign_pages_id_idx" RENAME TO "payload_locked_documents_rels_camp_templates_id_idx";
ALTER TABLE "reviews_rels" RENAME COLUMN "campaign_pages_id" TO "camp_templates_id";
ALTER TABLE "workflows_rels" RENAME COLUMN "campaign_pages_id" TO "camp_templates_id";
ALTER TABLE "payload_locked_documents_rels" RENAME COLUMN "campaign_pages_id" TO "camp_templates_id";
ALTER TABLE "camp_templates" ADD COLUMN IF NOT EXISTS "background_color" varchar;
ALTER TABLE "camp_templates_blks_promo_cnt" ADD COLUMN IF NOT EXISTS "background_image_id" integer;
ALTER TABLE "_camp_templates_blks_promo_cnt_v" ADD COLUMN IF NOT EXISTS "background_image_id" integer;
ALTER TABLE "camp_templates_blocks_cta_button" RENAME COLUMN "label" TO "cta_text";
ALTER TABLE "_camp_templates_v_blocks_cta_button" RENAME COLUMN "label" TO "cta_text";
   CREATE TYPE "public"."enum_sandbox_pages_blocks_hero_banner_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_campaign_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_cobrand_card_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_promotion_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blks_mkt_section_sub_sec_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_cta_group_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_disclaimer_display" AS ENUM('fine-print', 'notice', 'callout');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_disclaimer_semantic_role" AS ENUM('disclaimer', 'note', 'footnote');
  CREATE TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement" AS ENUM('top-left', 'top-right', 'bottom-left', 'bottom-right');
  CREATE TYPE "public"."enum_sandbox_pages_blks_bnft_card_body_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_camp_info_bar_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_sandbox_pages_blks_prm_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_cpn_crd_amt_currency" AS ENUM('CNY', 'USD', 'EUR', 'GBP', 'AUD', 'CAD', 'CHF', 'JPY');
  CREATE TYPE "public"."enum_sandbox_pages_blks_promo_cnt_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_hero_banner_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_cobrand_card_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_promotion_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_blks_mkt_section_sub_sec_v_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_cta_group_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_display" AS ENUM('fine-print', 'notice', 'callout');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_semantic_role" AS ENUM('disclaimer', 'note', 'footnote');
  CREATE TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement" AS ENUM('top-left', 'top-right', 'bottom-left', 'bottom-right');
  CREATE TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_body_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_camp_info_bar_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__sandbox_pages_blks_prm_card_v_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_cpn_crd_amt_currency" AS ENUM('CNY', 'USD', 'EUR', 'GBP', 'AUD', 'CAD', 'CHF', 'JPY');
  CREATE TYPE "public"."enum__sandbox_pages_blks_promo_cnt_v_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum_loyalty_pages_blocks_hero_banner_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__loyalty_pages_v_blocks_hero_banner_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_marketing_pages_blocks_campaign_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_marketing_pages_blocks_promotion_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_marketing_pages_blocks_cobrand_card_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_marketing_pages_blks_mkt_section_sub_sec_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_marketing_pages_bottom_sheet_items_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_promotion_card_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_cobrand_card_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__marketing_pages_blks_mkt_section_sub_sec_v_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__marketing_pages_v_version_bottom_sheet_items_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_camp_templates_blocks_camp_info_bar_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_camp_templates_blocks_cta_group_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement" AS ENUM('top-left', 'top-right', 'bottom-left', 'bottom-right');
  CREATE TYPE "public"."enum_camp_templates_blks_bnft_card_body_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum_camp_templates_blocks_cpn_crd_amt_currency" AS ENUM('CNY', 'USD', 'EUR', 'GBP', 'AUD', 'CAD', 'CHF', 'JPY');
  CREATE TYPE "public"."enum_camp_templates_blocks_disclaimer_display" AS ENUM('fine-print', 'notice', 'callout');
  CREATE TYPE "public"."enum_camp_templates_blocks_disclaimer_semantic_role" AS ENUM('disclaimer', 'note', 'footnote');
  CREATE TYPE "public"."enum__camp_templates_v_blocks_camp_info_bar_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__camp_templates_v_blocks_cta_group_ctas_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement" AS ENUM('top-left', 'top-right', 'bottom-left', 'bottom-right');
  CREATE TYPE "public"."enum__camp_templates_blks_bnft_card_v_body_cta_cta_type" AS ENUM('button', 'link');
  CREATE TYPE "public"."enum__camp_templates_v_blocks_cpn_crd_amt_currency" AS ENUM('CNY', 'USD', 'EUR', 'GBP', 'AUD', 'CAD', 'CHF', 'JPY');
  CREATE TYPE "public"."enum__camp_templates_v_blocks_disclaimer_display" AS ENUM('fine-print', 'notice', 'callout');
  CREATE TYPE "public"."enum__camp_templates_v_blocks_disclaimer_semantic_role" AS ENUM('disclaimer', 'note', 'footnote');
  CREATE TABLE "sandbox_pages_blocks_cta_group_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_type" "enum_sandbox_pages_blocks_cta_group_ctas_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false
  );
  
  CREATE TABLE "sandbox_pages_blocks_cta_group_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_cta_group" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_footer_background_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_footer_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_footer_disclaimer_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"disclaimer_text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_disclaimer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"heading" varchar,
  	"body" jsonb,
  	"display" "enum_sandbox_pages_blocks_disclaimer_display" DEFAULT 'fine-print',
  	"semantic_role" "enum_sandbox_pages_blocks_disclaimer_semantic_role" DEFAULT 'disclaimer',
  	"collapsible" boolean DEFAULT false,
  	"default_expanded" boolean DEFAULT false,
  	"anchor_id" varchar,
  	"last_updated" timestamp(3) with time zone,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_bnft_card_tag_av" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" jsonb
  );
  
  CREATE TABLE "sandbox_pages_blocks_bnft_crd_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_bnft_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"tag_placement" "enum_sandbox_pages_blks_bnft_card_tag_placement" DEFAULT 'top-right',
  	"tag" jsonb,
  	"header_eyebrow" jsonb,
  	"header_title" jsonb,
  	"header_subtitle" jsonb,
  	"body_collapsible" boolean DEFAULT false,
  	"body_default_expanded" boolean DEFAULT false,
  	"body_content" jsonb,
  	"body_cta_cta_type" "enum_sandbox_pages_blks_bnft_card_body_cta_cta_type",
  	"body_cta_target" varchar,
  	"body_cta_disabled" boolean DEFAULT false,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_bnft_card_locales" (
  	"body_cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_camp_info_bar_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_camp_info_bar_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_type" "enum_sandbox_pages_blocks_camp_info_bar_cta_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_camp_info_bar_cta_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blks_info_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_nav_banner_ttl_av" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" jsonb
  );
  
  CREATE TABLE "sandbox_pages_blocks_nav_itm_icn" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_nav_itm_main_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"main_title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_nav_itm_sub_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"sub_title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_nav_itm_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_nav_itm_url" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_nav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"anchor_id" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_navbar_ftr_notes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"notes" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_nav_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_hdr_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title_group_icon_id" integer,
  	"title_group_title" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_hdr_sub" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"subtitle_group_icon_id" integer,
  	"subtitle_group_subtitle" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_prm_hdr" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_crd_cnt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_crd_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_prm_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"variant" "enum_sandbox_pages_blks_prm_card_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_tab_cnt_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_tabs_rtxt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_prm_tabs_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_promo_tabs_tabs" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_promo_tabs" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cpn_crd_desc" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cpn_crd_amt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"currency" "enum_sandbox_pages_blocks_cpn_crd_amt_currency",
  	"amount" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cpn_crd_lbl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_cpn_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_promo_cnt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"layout_type" "enum_sandbox_pages_blks_promo_cnt_layout_type",
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_promo_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_prm_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta_group_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_type" "enum__sandbox_pages_v_blocks_cta_group_ctas_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta_group_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta_group" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_footer_background_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_footer_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_footer_disclaimer_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"disclaimer_text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_disclaimer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"heading" varchar,
  	"body" jsonb,
  	"display" "enum__sandbox_pages_v_blocks_disclaimer_display" DEFAULT 'fine-print',
  	"semantic_role" "enum__sandbox_pages_v_blocks_disclaimer_semantic_role" DEFAULT 'disclaimer',
  	"collapsible" boolean DEFAULT false,
  	"default_expanded" boolean DEFAULT false,
  	"anchor_id" varchar,
  	"last_updated" timestamp(3) with time zone,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_bnft_card_tag_av_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" jsonb,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_bnft_crd_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_bnft_card_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"tag_placement" "enum__sandbox_pages_blks_bnft_card_v_tag_placement" DEFAULT 'top-right',
  	"tag" jsonb,
  	"header_eyebrow" jsonb,
  	"header_title" jsonb,
  	"header_subtitle" jsonb,
  	"body_collapsible" boolean DEFAULT false,
  	"body_default_expanded" boolean DEFAULT false,
  	"body_content" jsonb,
  	"body_cta_cta_type" "enum__sandbox_pages_blks_bnft_card_v_body_cta_cta_type",
  	"body_cta_target" varchar,
  	"body_cta_disabled" boolean DEFAULT false,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_bnft_card_v_locales" (
  	"body_cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_camp_info_bar_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_type" "enum__sandbox_pages_v_blocks_camp_info_bar_cta_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_blks_info_bar_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_nav_banner_ttl_av_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" jsonb,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_nav_itm_icn" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_nav_itm_main_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"main_title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_nav_itm_sub_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"sub_title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_nav_itm_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_nav_itm_url" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_nav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"anchor_id" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_navbar_ftr_notes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"notes" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_nav_banner_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_hdr_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title_group_icon_id" integer,
  	"title_group_title" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_hdr_sub" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"subtitle_group_icon_id" integer,
  	"subtitle_group_subtitle" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_prm_hdr_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_crd_cnt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_crd_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_prm_card_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"variant" "enum__sandbox_pages_blks_prm_card_v_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_tab_cnt_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_tabs_rtxt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_prm_tabs_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_promo_tabs_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cpn_crd_desc" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cpn_crd_amt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"currency" "enum__sandbox_pages_v_blocks_cpn_crd_amt_currency",
  	"amount" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cpn_crd_lbl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_cpn_card_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_promo_cnt_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"layout_type" "enum__sandbox_pages_blks_promo_cnt_v_layout_type",
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_promo_footer_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_prm_banner_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_camp_info_bar_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_camp_info_bar_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_type" "enum_camp_templates_blocks_camp_info_bar_cta_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_camp_info_bar_cta_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "camp_templates_blks_info_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_nav_banner_ttl_av" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" jsonb
  );
  
  CREATE TABLE "camp_templates_blocks_nav_itm_icn" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_nav_itm_main_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"main_title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_nav_itm_sub_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"sub_title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_nav_itm_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_nav_itm_url" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_nav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"anchor_id" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_navbar_ftr_notes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"notes" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_prm_hdr_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title_group_icon_id" integer,
  	"title_group_title" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_prm_hdr_sub" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"subtitle_group_icon_id" integer,
  	"subtitle_group_subtitle" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_prm_hdr" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_cta_group_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_type" "enum_camp_templates_blocks_cta_group_ctas_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false
  );
  
  CREATE TABLE "camp_templates_blocks_cta_group_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "camp_templates_blocks_cta_group" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_prm_crd_cnt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_bnft_card_tag_av" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" jsonb
  );
  
  CREATE TABLE "camp_templates_blks_bnft_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"tag_placement" "enum_camp_templates_blks_bnft_card_tag_placement" DEFAULT 'top-right',
  	"tag" jsonb,
  	"header_eyebrow" jsonb,
  	"header_title" jsonb,
  	"header_subtitle" jsonb,
  	"body_collapsible" boolean DEFAULT false,
  	"body_default_expanded" boolean DEFAULT false,
  	"body_content" jsonb,
  	"body_cta_cta_type" "enum_camp_templates_blks_bnft_card_body_cta_cta_type",
  	"body_cta_target" varchar,
  	"body_cta_disabled" boolean DEFAULT false,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_bnft_card_locales" (
  	"body_cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "camp_templates_blocks_tab_cnt_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_prm_tabs_rtxt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_prm_tabs_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_promo_tabs_tabs" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" varchar
  );
  
  CREATE TABLE "camp_templates_blks_promo_tabs" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_cpn_crd_desc" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_cpn_crd_amt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"currency" "enum_camp_templates_blocks_cpn_crd_amt_currency",
  	"amount" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_cpn_crd_lbl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_cpn_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_disclaimer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"heading" varchar,
  	"body" jsonb,
  	"display" "enum_camp_templates_blocks_disclaimer_display" DEFAULT 'fine-print',
  	"semantic_role" "enum_camp_templates_blocks_disclaimer_semantic_role" DEFAULT 'disclaimer',
  	"collapsible" boolean DEFAULT false,
  	"default_expanded" boolean DEFAULT false,
  	"anchor_id" varchar,
  	"last_updated" timestamp(3) with time zone,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_promo_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_footer_background_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_footer_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_footer_disclaimer_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"disclaimer_text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_camp_info_bar_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_camp_info_bar_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_type" "enum__camp_templates_v_blocks_camp_info_bar_cta_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_camp_info_bar_cta_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_camp_templates_blks_info_bar_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_nav_banner_ttl_av_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" jsonb,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_nav_itm_icn" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_nav_itm_main_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"main_title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_nav_itm_sub_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"sub_title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_nav_itm_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_nav_itm_url" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_nav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"anchor_id" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_navbar_ftr_notes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"notes" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_prm_hdr_ttl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title_group_icon_id" integer,
  	"title_group_title" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_prm_hdr_sub" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"subtitle_group_icon_id" integer,
  	"subtitle_group_subtitle" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_prm_hdr_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cta_group_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_type" "enum__camp_templates_v_blocks_cta_group_ctas_cta_type",
  	"target" varchar,
  	"disabled" boolean DEFAULT false,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cta_group_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cta_group" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_prm_crd_cnt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_bnft_card_tag_av_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" jsonb,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_bnft_card_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"tag_placement" "enum__camp_templates_blks_bnft_card_v_tag_placement" DEFAULT 'top-right',
  	"tag" jsonb,
  	"header_eyebrow" jsonb,
  	"header_title" jsonb,
  	"header_subtitle" jsonb,
  	"body_collapsible" boolean DEFAULT false,
  	"body_default_expanded" boolean DEFAULT false,
  	"body_content" jsonb,
  	"body_cta_cta_type" "enum__camp_templates_blks_bnft_card_v_body_cta_cta_type",
  	"body_cta_target" varchar,
  	"body_cta_disabled" boolean DEFAULT false,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_bnft_card_v_locales" (
  	"body_cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_camp_templates_v_blocks_tab_cnt_ttls" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_prm_tabs_rtxt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_prm_tabs_img" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_promo_tabs_tabs_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_promo_tabs_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cpn_crd_desc" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cpn_crd_amt" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"currency" "enum__camp_templates_v_blocks_cpn_crd_amt_currency",
  	"amount" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_cpn_crd_lbl" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_cpn_card_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_disclaimer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"heading" varchar,
  	"body" jsonb,
  	"display" "enum__camp_templates_v_blocks_disclaimer_display" DEFAULT 'fine-print',
  	"semantic_role" "enum__camp_templates_v_blocks_disclaimer_semantic_role" DEFAULT 'disclaimer',
  	"collapsible" boolean DEFAULT false,
  	"default_expanded" boolean DEFAULT false,
  	"anchor_id" varchar,
  	"last_updated" timestamp(3) with time zone,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_promo_footer_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_footer_background_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_footer_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_footer_disclaimer_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"disclaimer_text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  ALTER TABLE "camp_info_bar" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_navigation_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_promo_header" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_promo_card_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_benefit_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_info_bar_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_header" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_benefit_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_card_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_benefit_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_navigation_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_navigation_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_header" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_card_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_card_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_promo_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_benefit_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_navigation_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_navigation_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_header" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_banner" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "camp_info_bar" CASCADE;
  DROP TABLE "campaign_pages_blocks_navigation_item" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_header" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_card_content" CASCADE;
  DROP TABLE "campaign_pages_blocks_benefit_card" CASCADE;
  DROP TABLE "_camp_info_bar_v" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_navigation_item" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_header" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_card_content" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_benefit_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_icon" CASCADE;
  DROP TABLE "sandbox_pages_blocks_benefit_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_navigation_item" CASCADE;
  DROP TABLE "sandbox_pages_blocks_navigation_banner" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_header" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_content" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_image" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_content" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_icon" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_benefit_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_navigation_item" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_navigation_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_header" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_content" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_image" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_content" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_banner" CASCADE;
  ALTER TABLE "loyalty_pages_blocks_hero_banner" ADD COLUMN "cta_cta_type" "enum_loyalty_pages_blocks_hero_banner_cta_cta_type";
  ALTER TABLE "loyalty_pages_blocks_hero_banner" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" ADD COLUMN "cta_cta_type" "enum__loyalty_pages_v_blocks_hero_banner_cta_cta_type";
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas" ADD COLUMN "cta_type" "enum_marketing_pages_blocks_campaign_card_ctas_cta_type";
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas" ADD COLUMN "cta_type" "enum_marketing_pages_blocks_promotion_card_ctas_cta_type";
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "marketing_pages_blocks_cobrand_card" ADD COLUMN "cta_cta_type" "enum_marketing_pages_blocks_cobrand_card_cta_cta_type";
  ALTER TABLE "marketing_pages_blocks_cobrand_card" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec" ADD COLUMN "cta_cta_type" "enum_marketing_pages_blks_mkt_section_sub_sec_cta_cta_type";
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "marketing_pages_bottom_sheet_items" ADD COLUMN "cta_cta_type" "enum_marketing_pages_bottom_sheet_items_cta_cta_type";
  ALTER TABLE "marketing_pages_bottom_sheet_items" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas" ADD COLUMN "cta_type" "enum__marketing_pages_v_blocks_campaign_card_ctas_cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas" ADD COLUMN "cta_type" "enum__marketing_pages_v_blocks_promotion_card_ctas_cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" ADD COLUMN "cta_cta_type" "enum__marketing_pages_v_blocks_cobrand_card_cta_cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" ADD COLUMN "cta_cta_type" "enum__marketing_pages_blks_mkt_section_sub_sec_v_cta_cta_type";
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" ADD COLUMN "cta_cta_type" "enum__marketing_pages_v_version_bottom_sheet_items_cta_cta_type";
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blocks_hero_banner" ADD COLUMN "cta_cta_type" "enum_sandbox_pages_blocks_hero_banner_cta_cta_type";
  ALTER TABLE "sandbox_pages_blocks_hero_banner" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas" ADD COLUMN "cta_type" "enum_sandbox_pages_blocks_campaign_card_ctas_cta_type";
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" ADD COLUMN "cta_cta_type" "enum_sandbox_pages_blocks_cobrand_card_cta_cta_type";
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas" ADD COLUMN "cta_type" "enum_sandbox_pages_blocks_promotion_card_ctas_cta_type";
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec" ADD COLUMN "cta_cta_type" "enum_sandbox_pages_blks_mkt_section_sub_sec_cta_cta_type";
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "sandbox_pages_blocks_cta_button" ADD COLUMN "cta_text" varchar;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" ADD COLUMN "cta_cta_type" "enum__sandbox_pages_v_blocks_hero_banner_cta_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" ADD COLUMN "cta_type" "enum__sandbox_pages_v_blocks_campaign_card_ctas_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" ADD COLUMN "cta_cta_type" "enum__sandbox_pages_v_blocks_cobrand_card_cta_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" ADD COLUMN "cta_type" "enum__sandbox_pages_v_blocks_promotion_card_ctas_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" ADD COLUMN "disabled" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" ADD COLUMN "cta_cta_type" "enum__sandbox_pages_blks_mkt_section_sub_sec_v_cta_cta_type";
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" ADD COLUMN "cta_disabled" boolean DEFAULT false;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" ADD COLUMN "cta_text" varchar;
  ALTER TABLE "sandbox_pages_blocks_cta_group_ctas" ADD CONSTRAINT "sandbox_pages_blocks_cta_group_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_cta_group"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_group_ctas_locales" ADD CONSTRAINT "sandbox_pages_blocks_cta_group_ctas_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_cta_group_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_group" ADD CONSTRAINT "sandbox_pages_blocks_cta_group_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer_background_image" ADD CONSTRAINT "sandbox_pages_blocks_footer_background_image_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer_background_image" ADD CONSTRAINT "sandbox_pages_blocks_footer_background_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer_image" ADD CONSTRAINT "sandbox_pages_blocks_footer_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer_image" ADD CONSTRAINT "sandbox_pages_blocks_footer_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer_disclaimer_text" ADD CONSTRAINT "sandbox_pages_blocks_footer_disclaimer_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_disclaimer" ADD CONSTRAINT "sandbox_pages_blocks_disclaimer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_bnft_card_tag_av" ADD CONSTRAINT "sandbox_pages_blks_bnft_card_tag_av_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_bnft_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_bnft_crd_icon" ADD CONSTRAINT "sandbox_pages_blocks_bnft_crd_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_bnft_crd_icon" ADD CONSTRAINT "sandbox_pages_blocks_bnft_crd_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_bnft_card" ADD CONSTRAINT "sandbox_pages_blks_bnft_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_bnft_card_locales" ADD CONSTRAINT "sandbox_pages_blks_bnft_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_bnft_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_text" ADD CONSTRAINT "sandbox_pages_blocks_camp_info_bar_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_cta" ADD CONSTRAINT "sandbox_pages_blocks_camp_info_bar_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_cta_locales" ADD CONSTRAINT "sandbox_pages_blocks_camp_info_bar_cta_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_camp_info_bar_cta"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_info_bar" ADD CONSTRAINT "sandbox_pages_blks_info_bar_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_info_bar" ADD CONSTRAINT "sandbox_pages_blks_info_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_nav_banner_ttl_av" ADD CONSTRAINT "sandbox_pages_blks_nav_banner_ttl_av_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_nav_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_icn" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_icn_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_icn" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_icn_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_main_ttl" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_main_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_sub_ttl" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_sub_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_ttls" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_url" ADD CONSTRAINT "sandbox_pages_blocks_nav_itm_url_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_nav_item" ADD CONSTRAINT "sandbox_pages_blks_nav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_navbar_ftr_notes" ADD CONSTRAINT "sandbox_pages_blocks_navbar_ftr_notes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_nav_banner" ADD CONSTRAINT "sandbox_pages_blks_nav_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_ttl" ADD CONSTRAINT "sandbox_pages_blocks_prm_hdr_ttl_title_group_icon_id_media_id_fk" FOREIGN KEY ("title_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_ttl" ADD CONSTRAINT "sandbox_pages_blocks_prm_hdr_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_sub" ADD CONSTRAINT "sandbox_pages_blocks_prm_hdr_sub_subtitle_group_icon_id_media_id_fk" FOREIGN KEY ("subtitle_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_sub" ADD CONSTRAINT "sandbox_pages_blocks_prm_hdr_sub_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_prm_hdr" ADD CONSTRAINT "sandbox_pages_blks_prm_hdr_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_prm_hdr" ADD CONSTRAINT "sandbox_pages_blks_prm_hdr_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_crd_cnt" ADD CONSTRAINT "sandbox_pages_blocks_prm_crd_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_crd_img" ADD CONSTRAINT "sandbox_pages_blocks_prm_crd_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_crd_img" ADD CONSTRAINT "sandbox_pages_blocks_prm_crd_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_prm_card" ADD CONSTRAINT "sandbox_pages_blks_prm_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_prm_card" ADD CONSTRAINT "sandbox_pages_blks_prm_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_tab_cnt_ttls" ADD CONSTRAINT "sandbox_pages_blocks_tab_cnt_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_tabs_rtxt" ADD CONSTRAINT "sandbox_pages_blocks_prm_tabs_rtxt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_tabs_img" ADD CONSTRAINT "sandbox_pages_blocks_prm_tabs_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_prm_tabs_img" ADD CONSTRAINT "sandbox_pages_blocks_prm_tabs_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" ADD CONSTRAINT "sandbox_pages_blks_promo_tabs_tabs_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_promo_tabs"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_promo_tabs" ADD CONSTRAINT "sandbox_pages_blks_promo_tabs_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_desc" ADD CONSTRAINT "sandbox_pages_blocks_cpn_crd_desc_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_amt" ADD CONSTRAINT "sandbox_pages_blocks_cpn_crd_amt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_lbl" ADD CONSTRAINT "sandbox_pages_blocks_cpn_crd_lbl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_cpn_card" ADD CONSTRAINT "sandbox_pages_blks_cpn_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_promo_cnt" ADD CONSTRAINT "sandbox_pages_blks_promo_cnt_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_promo_cnt" ADD CONSTRAINT "sandbox_pages_blks_promo_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_promo_footer" ADD CONSTRAINT "sandbox_pages_blks_promo_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_prm_banner" ADD CONSTRAINT "sandbox_pages_blks_prm_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group_ctas" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_group_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_cta_group"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group_ctas_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_group_ctas_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_cta_group_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_group_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_background_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_background_image_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_background_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_background_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_disclaimer_text" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_disclaimer_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_disclaimer" ADD CONSTRAINT "_sandbox_pages_v_blocks_disclaimer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_tag_av_v" ADD CONSTRAINT "_sandbox_pages_blks_bnft_card_tag_av_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_bnft_card_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_bnft_crd_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_bnft_crd_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_bnft_crd_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_bnft_crd_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v" ADD CONSTRAINT "_sandbox_pages_blks_bnft_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v_locales" ADD CONSTRAINT "_sandbox_pages_blks_bnft_card_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_bnft_card_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_text" ADD CONSTRAINT "_sandbox_pages_v_blocks_camp_info_bar_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta" ADD CONSTRAINT "_sandbox_pages_v_blocks_camp_info_bar_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_camp_info_bar_cta_locales_parent__fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_camp_info_bar_cta"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_info_bar_v" ADD CONSTRAINT "_sandbox_pages_blks_info_bar_v_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_info_bar_v" ADD CONSTRAINT "_sandbox_pages_blks_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_nav_banner_ttl_av_v" ADD CONSTRAINT "_sandbox_pages_blks_nav_banner_ttl_av_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_nav_banner_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_icn" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_icn_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_icn" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_icn_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_main_ttl" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_main_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_sub_ttl" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_sub_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_ttls" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_url" ADD CONSTRAINT "_sandbox_pages_v_blocks_nav_itm_url_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_nav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_nav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_navbar_ftr_notes" ADD CONSTRAINT "_sandbox_pages_v_blocks_navbar_ftr_notes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_nav_banner_v" ADD CONSTRAINT "_sandbox_pages_blks_nav_banner_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_ttl" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_hdr_ttl_title_group_icon_id_media_id_fk" FOREIGN KEY ("title_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_ttl" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_hdr_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_sub" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_hdr_sub_subtitle_group_icon_id_media_id_fk" FOREIGN KEY ("subtitle_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_sub" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_hdr_sub_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_prm_hdr_v" ADD CONSTRAINT "_sandbox_pages_blks_prm_hdr_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_prm_hdr_v" ADD CONSTRAINT "_sandbox_pages_blks_prm_hdr_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_crd_cnt" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_crd_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_crd_img" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_crd_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_crd_img" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_crd_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_prm_card_v" ADD CONSTRAINT "_sandbox_pages_blks_prm_card_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_prm_card_v" ADD CONSTRAINT "_sandbox_pages_blks_prm_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_tab_cnt_ttls" ADD CONSTRAINT "_sandbox_pages_v_blocks_tab_cnt_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_tabs_rtxt" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_tabs_rtxt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_tabs_img" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_tabs_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_tabs_img" ADD CONSTRAINT "_sandbox_pages_v_blocks_prm_tabs_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" ADD CONSTRAINT "_sandbox_pages_blks_promo_tabs_tabs_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_promo_tabs_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_v" ADD CONSTRAINT "_sandbox_pages_blks_promo_tabs_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_desc" ADD CONSTRAINT "_sandbox_pages_v_blocks_cpn_crd_desc_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_amt" ADD CONSTRAINT "_sandbox_pages_v_blocks_cpn_crd_amt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_lbl" ADD CONSTRAINT "_sandbox_pages_v_blocks_cpn_crd_lbl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_cpn_card_v" ADD CONSTRAINT "_sandbox_pages_blks_cpn_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_promo_cnt_v" ADD CONSTRAINT "_sandbox_pages_blks_promo_cnt_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_promo_cnt_v" ADD CONSTRAINT "_sandbox_pages_blks_promo_cnt_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_promo_footer_v" ADD CONSTRAINT "_sandbox_pages_blks_promo_footer_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_prm_banner_v" ADD CONSTRAINT "_sandbox_pages_blks_prm_banner_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_hero_headline_aud_var" ADD CONSTRAINT "camp_templates_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_hero_images" ADD CONSTRAINT "camp_templates_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_hero_images" ADD CONSTRAINT "camp_templates_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_hero" ADD CONSTRAINT "camp_templates_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_text" ADD CONSTRAINT "camp_templates_blocks_camp_info_bar_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_cta" ADD CONSTRAINT "camp_templates_blocks_camp_info_bar_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_cta_locales" ADD CONSTRAINT "camp_templates_blocks_camp_info_bar_cta_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blocks_camp_info_bar_cta"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_info_bar" ADD CONSTRAINT "camp_templates_blks_info_bar_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_info_bar" ADD CONSTRAINT "camp_templates_blks_info_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_nav_banner_ttl_av" ADD CONSTRAINT "camp_templates_blks_nav_banner_ttl_av_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blks_nav_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_icn" ADD CONSTRAINT "camp_templates_blocks_nav_itm_icn_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_icn" ADD CONSTRAINT "camp_templates_blocks_nav_itm_icn_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_main_ttl" ADD CONSTRAINT "camp_templates_blocks_nav_itm_main_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_sub_ttl" ADD CONSTRAINT "camp_templates_blocks_nav_itm_sub_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_ttls" ADD CONSTRAINT "camp_templates_blocks_nav_itm_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_nav_itm_url" ADD CONSTRAINT "camp_templates_blocks_nav_itm_url_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_nav_item" ADD CONSTRAINT "camp_templates_blks_nav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_text" ADD CONSTRAINT "camp_templates_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_button" ADD CONSTRAINT "camp_templates_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_button" ADD CONSTRAINT "camp_templates_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta" ADD CONSTRAINT "camp_templates_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_navbar_ftr_notes" ADD CONSTRAINT "camp_templates_blocks_navbar_ftr_notes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_nav_banner" ADD CONSTRAINT "camp_templates_blks_nav_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_hdr_ttl" ADD CONSTRAINT "camp_templates_blocks_prm_hdr_ttl_title_group_icon_id_media_id_fk" FOREIGN KEY ("title_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_hdr_ttl" ADD CONSTRAINT "camp_templates_blocks_prm_hdr_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_hdr_sub" ADD CONSTRAINT "camp_templates_blocks_prm_hdr_sub_subtitle_group_icon_id_media_id_fk" FOREIGN KEY ("subtitle_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_hdr_sub" ADD CONSTRAINT "camp_templates_blocks_prm_hdr_sub_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_prm_hdr" ADD CONSTRAINT "camp_templates_blks_prm_hdr_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_prm_hdr" ADD CONSTRAINT "camp_templates_blks_prm_hdr_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_group_ctas" ADD CONSTRAINT "camp_templates_blocks_cta_group_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blocks_cta_group"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_group_ctas_locales" ADD CONSTRAINT "camp_templates_blocks_cta_group_ctas_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blocks_cta_group_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cta_group" ADD CONSTRAINT "camp_templates_blocks_cta_group_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_crd_cnt" ADD CONSTRAINT "camp_templates_blocks_prm_crd_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_crd_img" ADD CONSTRAINT "camp_templates_blocks_prm_crd_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_crd_img" ADD CONSTRAINT "camp_templates_blocks_prm_crd_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_prm_card" ADD CONSTRAINT "camp_templates_blks_prm_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_prm_card" ADD CONSTRAINT "camp_templates_blks_prm_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_bnft_card_tag_av" ADD CONSTRAINT "camp_templates_blks_bnft_card_tag_av_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blks_bnft_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_bnft_crd_icon" ADD CONSTRAINT "camp_templates_blocks_bnft_crd_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_bnft_crd_icon" ADD CONSTRAINT "camp_templates_blocks_bnft_crd_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_bnft_card" ADD CONSTRAINT "camp_templates_blks_bnft_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_bnft_card_locales" ADD CONSTRAINT "camp_templates_blks_bnft_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blks_bnft_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_promo_image" ADD CONSTRAINT "camp_templates_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_promo_image" ADD CONSTRAINT "camp_templates_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_tab_cnt_ttls" ADD CONSTRAINT "camp_templates_blocks_tab_cnt_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_tabs_rtxt" ADD CONSTRAINT "camp_templates_blocks_prm_tabs_rtxt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_tabs_img" ADD CONSTRAINT "camp_templates_blocks_prm_tabs_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_prm_tabs_img" ADD CONSTRAINT "camp_templates_blocks_prm_tabs_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" ADD CONSTRAINT "camp_templates_blks_promo_tabs_tabs_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates_blks_promo_tabs"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_promo_tabs" ADD CONSTRAINT "camp_templates_blks_promo_tabs_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cpn_crd_desc" ADD CONSTRAINT "camp_templates_blocks_cpn_crd_desc_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cpn_crd_amt" ADD CONSTRAINT "camp_templates_blocks_cpn_crd_amt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_cpn_crd_lbl" ADD CONSTRAINT "camp_templates_blocks_cpn_crd_lbl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_cpn_card" ADD CONSTRAINT "camp_templates_blks_cpn_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_disclaimer" ADD CONSTRAINT "camp_templates_blocks_disclaimer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_promo_cnt" ADD CONSTRAINT "camp_templates_blks_promo_cnt_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_promo_cnt" ADD CONSTRAINT "camp_templates_blks_promo_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_promo_footer" ADD CONSTRAINT "camp_templates_blks_promo_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_prm_banner" ADD CONSTRAINT "camp_templates_blks_prm_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer_background_image" ADD CONSTRAINT "camp_templates_blocks_footer_background_image_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer_background_image" ADD CONSTRAINT "camp_templates_blocks_footer_background_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer_image" ADD CONSTRAINT "camp_templates_blocks_footer_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer_image" ADD CONSTRAINT "camp_templates_blocks_footer_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer_disclaimer_text" ADD CONSTRAINT "camp_templates_blocks_footer_disclaimer_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_footer" ADD CONSTRAINT "camp_templates_blocks_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates" ADD CONSTRAINT "camp_templates_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates" ADD CONSTRAINT "camp_templates_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates" ADD CONSTRAINT "camp_templates_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_rels" ADD CONSTRAINT "camp_templates_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_rels" ADD CONSTRAINT "camp_templates_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_hero_headline_aud_var" ADD CONSTRAINT "_camp_templates_v_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_hero_images" ADD CONSTRAINT "_camp_templates_v_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_hero_images" ADD CONSTRAINT "_camp_templates_v_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_hero" ADD CONSTRAINT "_camp_templates_v_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_text" ADD CONSTRAINT "_camp_templates_v_blocks_camp_info_bar_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_cta" ADD CONSTRAINT "_camp_templates_v_blocks_camp_info_bar_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_cta_locales" ADD CONSTRAINT "_camp_templates_v_blocks_camp_info_bar_cta_locales_parent_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v_blocks_camp_info_bar_cta"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_info_bar_v" ADD CONSTRAINT "_camp_templates_blks_info_bar_v_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_info_bar_v" ADD CONSTRAINT "_camp_templates_blks_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_nav_banner_ttl_av_v" ADD CONSTRAINT "_camp_templates_blks_nav_banner_ttl_av_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_blks_nav_banner_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_icn" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_icn_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_icn" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_icn_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_main_ttl" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_main_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_sub_ttl" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_sub_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_ttls" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_url" ADD CONSTRAINT "_camp_templates_v_blocks_nav_itm_url_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_nav_item_v" ADD CONSTRAINT "_camp_templates_blks_nav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_text" ADD CONSTRAINT "_camp_templates_v_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_button" ADD CONSTRAINT "_camp_templates_v_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_button" ADD CONSTRAINT "_camp_templates_v_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta" ADD CONSTRAINT "_camp_templates_v_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_navbar_ftr_notes" ADD CONSTRAINT "_camp_templates_v_blocks_navbar_ftr_notes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_nav_banner_v" ADD CONSTRAINT "_camp_templates_blks_nav_banner_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_ttl" ADD CONSTRAINT "_camp_templates_v_blocks_prm_hdr_ttl_title_group_icon_id_media_id_fk" FOREIGN KEY ("title_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_ttl" ADD CONSTRAINT "_camp_templates_v_blocks_prm_hdr_ttl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_sub" ADD CONSTRAINT "_camp_templates_v_blocks_prm_hdr_sub_subtitle_group_icon_id_media_id_fk" FOREIGN KEY ("subtitle_group_icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_sub" ADD CONSTRAINT "_camp_templates_v_blocks_prm_hdr_sub_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_prm_hdr_v" ADD CONSTRAINT "_camp_templates_blks_prm_hdr_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_prm_hdr_v" ADD CONSTRAINT "_camp_templates_blks_prm_hdr_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_group_ctas" ADD CONSTRAINT "_camp_templates_v_blocks_cta_group_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v_blocks_cta_group"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_group_ctas_locales" ADD CONSTRAINT "_camp_templates_v_blocks_cta_group_ctas_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v_blocks_cta_group_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cta_group" ADD CONSTRAINT "_camp_templates_v_blocks_cta_group_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_crd_cnt" ADD CONSTRAINT "_camp_templates_v_blocks_prm_crd_cnt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_crd_img" ADD CONSTRAINT "_camp_templates_v_blocks_prm_crd_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_crd_img" ADD CONSTRAINT "_camp_templates_v_blocks_prm_crd_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_prm_card_v" ADD CONSTRAINT "_camp_templates_blks_prm_card_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_prm_card_v" ADD CONSTRAINT "_camp_templates_blks_prm_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_bnft_card_tag_av_v" ADD CONSTRAINT "_camp_templates_blks_bnft_card_tag_av_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_blks_bnft_card_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_bnft_crd_icon" ADD CONSTRAINT "_camp_templates_v_blocks_bnft_crd_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_bnft_crd_icon" ADD CONSTRAINT "_camp_templates_v_blocks_bnft_crd_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_bnft_card_v" ADD CONSTRAINT "_camp_templates_blks_bnft_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_bnft_card_v_locales" ADD CONSTRAINT "_camp_templates_blks_bnft_card_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_blks_bnft_card_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_promo_image" ADD CONSTRAINT "_camp_templates_v_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_promo_image" ADD CONSTRAINT "_camp_templates_v_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_tab_cnt_ttls" ADD CONSTRAINT "_camp_templates_v_blocks_tab_cnt_ttls_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_tabs_rtxt" ADD CONSTRAINT "_camp_templates_v_blocks_prm_tabs_rtxt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_tabs_img" ADD CONSTRAINT "_camp_templates_v_blocks_prm_tabs_img_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_prm_tabs_img" ADD CONSTRAINT "_camp_templates_v_blocks_prm_tabs_img_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" ADD CONSTRAINT "_camp_templates_blks_promo_tabs_tabs_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_blks_promo_tabs_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_promo_tabs_v" ADD CONSTRAINT "_camp_templates_blks_promo_tabs_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_desc" ADD CONSTRAINT "_camp_templates_v_blocks_cpn_crd_desc_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_amt" ADD CONSTRAINT "_camp_templates_v_blocks_cpn_crd_amt_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_lbl" ADD CONSTRAINT "_camp_templates_v_blocks_cpn_crd_lbl_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_cpn_card_v" ADD CONSTRAINT "_camp_templates_blks_cpn_card_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_disclaimer" ADD CONSTRAINT "_camp_templates_v_blocks_disclaimer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_promo_cnt_v" ADD CONSTRAINT "_camp_templates_blks_promo_cnt_v_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_promo_cnt_v" ADD CONSTRAINT "_camp_templates_blks_promo_cnt_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_promo_footer_v" ADD CONSTRAINT "_camp_templates_blks_promo_footer_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_prm_banner_v" ADD CONSTRAINT "_camp_templates_blks_prm_banner_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer_background_image" ADD CONSTRAINT "_camp_templates_v_blocks_footer_background_image_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer_background_image" ADD CONSTRAINT "_camp_templates_v_blocks_footer_background_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer_image" ADD CONSTRAINT "_camp_templates_v_blocks_footer_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer_image" ADD CONSTRAINT "_camp_templates_v_blocks_footer_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer_disclaimer_text" ADD CONSTRAINT "_camp_templates_v_blocks_footer_disclaimer_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_footer" ADD CONSTRAINT "_camp_templates_v_blocks_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_parent_id_camp_templates_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_version_background_image_id_media_id_fk" FOREIGN KEY ("version_background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_rels" ADD CONSTRAINT "_camp_templates_v_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_rels" ADD CONSTRAINT "_camp_templates_v_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "sandbox_pages_blocks_cta_group_ctas_order_idx" ON "sandbox_pages_blocks_cta_group_ctas" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cta_group_ctas_parent_id_idx" ON "sandbox_pages_blocks_cta_group_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_cta_group_ctas_locales_locale_parent_id" ON "sandbox_pages_blocks_cta_group_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_group_order_idx" ON "sandbox_pages_blocks_cta_group" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cta_group_parent_id_idx" ON "sandbox_pages_blocks_cta_group" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_group_path_idx" ON "sandbox_pages_blocks_cta_group" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_footer_background_image_order_idx" ON "sandbox_pages_blocks_footer_background_image" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_footer_background_image_parent_id_idx" ON "sandbox_pages_blocks_footer_background_image" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_footer_background_image_path_idx" ON "sandbox_pages_blocks_footer_background_image" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_footer_background_image_background__idx" ON "sandbox_pages_blocks_footer_background_image" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blocks_footer_image_order_idx" ON "sandbox_pages_blocks_footer_image" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_footer_image_parent_id_idx" ON "sandbox_pages_blocks_footer_image" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_footer_image_path_idx" ON "sandbox_pages_blocks_footer_image" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_footer_image_image_idx" ON "sandbox_pages_blocks_footer_image" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blocks_footer_disclaimer_text_order_idx" ON "sandbox_pages_blocks_footer_disclaimer_text" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_footer_disclaimer_text_parent_id_idx" ON "sandbox_pages_blocks_footer_disclaimer_text" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_footer_disclaimer_text_path_idx" ON "sandbox_pages_blocks_footer_disclaimer_text" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_disclaimer_order_idx" ON "sandbox_pages_blocks_disclaimer" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_disclaimer_parent_id_idx" ON "sandbox_pages_blocks_disclaimer" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_disclaimer_path_idx" ON "sandbox_pages_blocks_disclaimer" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_bnft_card_tag_av_order_idx" ON "sandbox_pages_blks_bnft_card_tag_av" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_bnft_card_tag_av_parent_id_idx" ON "sandbox_pages_blks_bnft_card_tag_av" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_bnft_crd_icon_order_idx" ON "sandbox_pages_blocks_bnft_crd_icon" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_bnft_crd_icon_parent_id_idx" ON "sandbox_pages_blocks_bnft_crd_icon" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_bnft_crd_icon_path_idx" ON "sandbox_pages_blocks_bnft_crd_icon" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_bnft_crd_icon_icon_idx" ON "sandbox_pages_blocks_bnft_crd_icon" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blks_bnft_card_order_idx" ON "sandbox_pages_blks_bnft_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_bnft_card_parent_id_idx" ON "sandbox_pages_blks_bnft_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_bnft_card_path_idx" ON "sandbox_pages_blks_bnft_card" USING btree ("_path");
  CREATE UNIQUE INDEX "sandbox_pages_blks_bnft_card_locales_locale_parent_id_unique" ON "sandbox_pages_blks_bnft_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_text_order_idx" ON "sandbox_pages_blocks_camp_info_bar_text" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_text_parent_id_idx" ON "sandbox_pages_blocks_camp_info_bar_text" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_text_path_idx" ON "sandbox_pages_blocks_camp_info_bar_text" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_cta_order_idx" ON "sandbox_pages_blocks_camp_info_bar_cta" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_cta_parent_id_idx" ON "sandbox_pages_blocks_camp_info_bar_cta" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_camp_info_bar_cta_path_idx" ON "sandbox_pages_blocks_camp_info_bar_cta" USING btree ("_path");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_camp_info_bar_cta_locales_locale_parent" ON "sandbox_pages_blocks_camp_info_bar_cta_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blks_info_bar_order_idx" ON "sandbox_pages_blks_info_bar" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_info_bar_parent_id_idx" ON "sandbox_pages_blks_info_bar" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_info_bar_path_idx" ON "sandbox_pages_blks_info_bar" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_info_bar_logo_idx" ON "sandbox_pages_blks_info_bar" USING btree ("logo_id");
  CREATE INDEX "sandbox_pages_blks_nav_banner_ttl_av_order_idx" ON "sandbox_pages_blks_nav_banner_ttl_av" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_nav_banner_ttl_av_parent_id_idx" ON "sandbox_pages_blks_nav_banner_ttl_av" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_icn_order_idx" ON "sandbox_pages_blocks_nav_itm_icn" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_icn_parent_id_idx" ON "sandbox_pages_blocks_nav_itm_icn" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_icn_path_idx" ON "sandbox_pages_blocks_nav_itm_icn" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_icn_icon_idx" ON "sandbox_pages_blocks_nav_itm_icn" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_main_ttl_order_idx" ON "sandbox_pages_blocks_nav_itm_main_ttl" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_main_ttl_parent_id_idx" ON "sandbox_pages_blocks_nav_itm_main_ttl" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_main_ttl_path_idx" ON "sandbox_pages_blocks_nav_itm_main_ttl" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_sub_ttl_order_idx" ON "sandbox_pages_blocks_nav_itm_sub_ttl" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_sub_ttl_parent_id_idx" ON "sandbox_pages_blocks_nav_itm_sub_ttl" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_sub_ttl_path_idx" ON "sandbox_pages_blocks_nav_itm_sub_ttl" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_ttls_order_idx" ON "sandbox_pages_blocks_nav_itm_ttls" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_ttls_parent_id_idx" ON "sandbox_pages_blocks_nav_itm_ttls" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_ttls_path_idx" ON "sandbox_pages_blocks_nav_itm_ttls" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_url_order_idx" ON "sandbox_pages_blocks_nav_itm_url" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_url_parent_id_idx" ON "sandbox_pages_blocks_nav_itm_url" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_nav_itm_url_path_idx" ON "sandbox_pages_blocks_nav_itm_url" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_nav_item_order_idx" ON "sandbox_pages_blks_nav_item" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_nav_item_parent_id_idx" ON "sandbox_pages_blks_nav_item" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_nav_item_path_idx" ON "sandbox_pages_blks_nav_item" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_navbar_ftr_notes_order_idx" ON "sandbox_pages_blocks_navbar_ftr_notes" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_navbar_ftr_notes_parent_id_idx" ON "sandbox_pages_blocks_navbar_ftr_notes" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_navbar_ftr_notes_path_idx" ON "sandbox_pages_blocks_navbar_ftr_notes" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_nav_banner_order_idx" ON "sandbox_pages_blks_nav_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_nav_banner_parent_id_idx" ON "sandbox_pages_blks_nav_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_nav_banner_path_idx" ON "sandbox_pages_blks_nav_banner" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_ttl_order_idx" ON "sandbox_pages_blocks_prm_hdr_ttl" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_ttl_parent_id_idx" ON "sandbox_pages_blocks_prm_hdr_ttl" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_ttl_path_idx" ON "sandbox_pages_blocks_prm_hdr_ttl" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_ttl_title_group_title_group_idx" ON "sandbox_pages_blocks_prm_hdr_ttl" USING btree ("title_group_icon_id");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_sub_order_idx" ON "sandbox_pages_blocks_prm_hdr_sub" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_sub_parent_id_idx" ON "sandbox_pages_blocks_prm_hdr_sub" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_sub_path_idx" ON "sandbox_pages_blocks_prm_hdr_sub" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_hdr_sub_subtitle_group_subtitle_idx" ON "sandbox_pages_blocks_prm_hdr_sub" USING btree ("subtitle_group_icon_id");
  CREATE INDEX "sandbox_pages_blks_prm_hdr_order_idx" ON "sandbox_pages_blks_prm_hdr" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_prm_hdr_parent_id_idx" ON "sandbox_pages_blks_prm_hdr" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_prm_hdr_path_idx" ON "sandbox_pages_blks_prm_hdr" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_prm_hdr_background_image_idx" ON "sandbox_pages_blks_prm_hdr" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_cnt_order_idx" ON "sandbox_pages_blocks_prm_crd_cnt" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_cnt_parent_id_idx" ON "sandbox_pages_blocks_prm_crd_cnt" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_cnt_path_idx" ON "sandbox_pages_blocks_prm_crd_cnt" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_img_order_idx" ON "sandbox_pages_blocks_prm_crd_img" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_img_parent_id_idx" ON "sandbox_pages_blocks_prm_crd_img" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_img_path_idx" ON "sandbox_pages_blocks_prm_crd_img" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_crd_img_image_idx" ON "sandbox_pages_blocks_prm_crd_img" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blks_prm_card_order_idx" ON "sandbox_pages_blks_prm_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_prm_card_parent_id_idx" ON "sandbox_pages_blks_prm_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_prm_card_path_idx" ON "sandbox_pages_blks_prm_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_prm_card_background_image_idx" ON "sandbox_pages_blks_prm_card" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blocks_tab_cnt_ttls_order_idx" ON "sandbox_pages_blocks_tab_cnt_ttls" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_tab_cnt_ttls_parent_id_idx" ON "sandbox_pages_blocks_tab_cnt_ttls" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_tab_cnt_ttls_path_idx" ON "sandbox_pages_blocks_tab_cnt_ttls" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_rtxt_order_idx" ON "sandbox_pages_blocks_prm_tabs_rtxt" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_rtxt_parent_id_idx" ON "sandbox_pages_blocks_prm_tabs_rtxt" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_rtxt_path_idx" ON "sandbox_pages_blocks_prm_tabs_rtxt" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_img_order_idx" ON "sandbox_pages_blocks_prm_tabs_img" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_img_parent_id_idx" ON "sandbox_pages_blocks_prm_tabs_img" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_img_path_idx" ON "sandbox_pages_blocks_prm_tabs_img" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_prm_tabs_img_image_idx" ON "sandbox_pages_blocks_prm_tabs_img" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blks_promo_tabs_tabs_order_idx" ON "sandbox_pages_blks_promo_tabs_tabs" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_promo_tabs_tabs_parent_id_idx" ON "sandbox_pages_blks_promo_tabs_tabs" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_promo_tabs_order_idx" ON "sandbox_pages_blks_promo_tabs" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_promo_tabs_parent_id_idx" ON "sandbox_pages_blks_promo_tabs" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_promo_tabs_path_idx" ON "sandbox_pages_blks_promo_tabs" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_desc_order_idx" ON "sandbox_pages_blocks_cpn_crd_desc" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_desc_parent_id_idx" ON "sandbox_pages_blocks_cpn_crd_desc" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_desc_path_idx" ON "sandbox_pages_blocks_cpn_crd_desc" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_amt_order_idx" ON "sandbox_pages_blocks_cpn_crd_amt" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_amt_parent_id_idx" ON "sandbox_pages_blocks_cpn_crd_amt" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_amt_path_idx" ON "sandbox_pages_blocks_cpn_crd_amt" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_lbl_order_idx" ON "sandbox_pages_blocks_cpn_crd_lbl" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_lbl_parent_id_idx" ON "sandbox_pages_blocks_cpn_crd_lbl" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cpn_crd_lbl_path_idx" ON "sandbox_pages_blocks_cpn_crd_lbl" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_cpn_card_order_idx" ON "sandbox_pages_blks_cpn_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_cpn_card_parent_id_idx" ON "sandbox_pages_blks_cpn_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_cpn_card_path_idx" ON "sandbox_pages_blks_cpn_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_promo_cnt_order_idx" ON "sandbox_pages_blks_promo_cnt" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_promo_cnt_parent_id_idx" ON "sandbox_pages_blks_promo_cnt" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_promo_cnt_path_idx" ON "sandbox_pages_blks_promo_cnt" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_promo_cnt_background_image_idx" ON "sandbox_pages_blks_promo_cnt" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blks_promo_footer_order_idx" ON "sandbox_pages_blks_promo_footer" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_promo_footer_parent_id_idx" ON "sandbox_pages_blks_promo_footer" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_promo_footer_path_idx" ON "sandbox_pages_blks_promo_footer" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_prm_banner_order_idx" ON "sandbox_pages_blks_prm_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_prm_banner_parent_id_idx" ON "sandbox_pages_blks_prm_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_prm_banner_path_idx" ON "sandbox_pages_blks_prm_banner" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_group_ctas_order_idx" ON "_sandbox_pages_v_blocks_cta_group_ctas" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_group_ctas_parent_id_idx" ON "_sandbox_pages_v_blocks_cta_group_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_cta_group_ctas_locales_locale_parent" ON "_sandbox_pages_v_blocks_cta_group_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_group_order_idx" ON "_sandbox_pages_v_blocks_cta_group" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_group_parent_id_idx" ON "_sandbox_pages_v_blocks_cta_group" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_group_path_idx" ON "_sandbox_pages_v_blocks_cta_group" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_background_image_order_idx" ON "_sandbox_pages_v_blocks_footer_background_image" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_background_image_parent_id_idx" ON "_sandbox_pages_v_blocks_footer_background_image" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_background_image_path_idx" ON "_sandbox_pages_v_blocks_footer_background_image" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_background_image_backgrou_idx" ON "_sandbox_pages_v_blocks_footer_background_image" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_image_order_idx" ON "_sandbox_pages_v_blocks_footer_image" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_image_parent_id_idx" ON "_sandbox_pages_v_blocks_footer_image" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_image_path_idx" ON "_sandbox_pages_v_blocks_footer_image" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_image_image_idx" ON "_sandbox_pages_v_blocks_footer_image" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_disclaimer_text_order_idx" ON "_sandbox_pages_v_blocks_footer_disclaimer_text" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_disclaimer_text_parent_id_idx" ON "_sandbox_pages_v_blocks_footer_disclaimer_text" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_disclaimer_text_path_idx" ON "_sandbox_pages_v_blocks_footer_disclaimer_text" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_disclaimer_order_idx" ON "_sandbox_pages_v_blocks_disclaimer" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_disclaimer_parent_id_idx" ON "_sandbox_pages_v_blocks_disclaimer" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_disclaimer_path_idx" ON "_sandbox_pages_v_blocks_disclaimer" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_bnft_card_tag_av_v_order_idx" ON "_sandbox_pages_blks_bnft_card_tag_av_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_bnft_card_tag_av_v_parent_id_idx" ON "_sandbox_pages_blks_bnft_card_tag_av_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_bnft_crd_icon_order_idx" ON "_sandbox_pages_v_blocks_bnft_crd_icon" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_bnft_crd_icon_parent_id_idx" ON "_sandbox_pages_v_blocks_bnft_crd_icon" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_bnft_crd_icon_path_idx" ON "_sandbox_pages_v_blocks_bnft_crd_icon" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_bnft_crd_icon_icon_idx" ON "_sandbox_pages_v_blocks_bnft_crd_icon" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_blks_bnft_card_v_order_idx" ON "_sandbox_pages_blks_bnft_card_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_bnft_card_v_parent_id_idx" ON "_sandbox_pages_blks_bnft_card_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_bnft_card_v_path_idx" ON "_sandbox_pages_blks_bnft_card_v" USING btree ("_path");
  CREATE UNIQUE INDEX "_sandbox_pages_blks_bnft_card_v_locales_locale_parent_id_uni" ON "_sandbox_pages_blks_bnft_card_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_text_order_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_text" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_text_parent_id_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_text" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_text_path_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_text" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_cta_order_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_cta" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_cta_parent_id_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_cta" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_camp_info_bar_cta_path_idx" ON "_sandbox_pages_v_blocks_camp_info_bar_cta" USING btree ("_path");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_camp_info_bar_cta_locales_locale_par" ON "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_blks_info_bar_v_order_idx" ON "_sandbox_pages_blks_info_bar_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_info_bar_v_parent_id_idx" ON "_sandbox_pages_blks_info_bar_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_info_bar_v_path_idx" ON "_sandbox_pages_blks_info_bar_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_info_bar_v_logo_idx" ON "_sandbox_pages_blks_info_bar_v" USING btree ("logo_id");
  CREATE INDEX "_sandbox_pages_blks_nav_banner_ttl_av_v_order_idx" ON "_sandbox_pages_blks_nav_banner_ttl_av_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_nav_banner_ttl_av_v_parent_id_idx" ON "_sandbox_pages_blks_nav_banner_ttl_av_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_icn_order_idx" ON "_sandbox_pages_v_blocks_nav_itm_icn" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_icn_parent_id_idx" ON "_sandbox_pages_v_blocks_nav_itm_icn" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_icn_path_idx" ON "_sandbox_pages_v_blocks_nav_itm_icn" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_icn_icon_idx" ON "_sandbox_pages_v_blocks_nav_itm_icn" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_main_ttl_order_idx" ON "_sandbox_pages_v_blocks_nav_itm_main_ttl" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_main_ttl_parent_id_idx" ON "_sandbox_pages_v_blocks_nav_itm_main_ttl" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_main_ttl_path_idx" ON "_sandbox_pages_v_blocks_nav_itm_main_ttl" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_sub_ttl_order_idx" ON "_sandbox_pages_v_blocks_nav_itm_sub_ttl" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_sub_ttl_parent_id_idx" ON "_sandbox_pages_v_blocks_nav_itm_sub_ttl" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_sub_ttl_path_idx" ON "_sandbox_pages_v_blocks_nav_itm_sub_ttl" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_ttls_order_idx" ON "_sandbox_pages_v_blocks_nav_itm_ttls" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_ttls_parent_id_idx" ON "_sandbox_pages_v_blocks_nav_itm_ttls" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_ttls_path_idx" ON "_sandbox_pages_v_blocks_nav_itm_ttls" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_url_order_idx" ON "_sandbox_pages_v_blocks_nav_itm_url" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_url_parent_id_idx" ON "_sandbox_pages_v_blocks_nav_itm_url" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_nav_itm_url_path_idx" ON "_sandbox_pages_v_blocks_nav_itm_url" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_nav_item_v_order_idx" ON "_sandbox_pages_blks_nav_item_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_nav_item_v_parent_id_idx" ON "_sandbox_pages_blks_nav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_nav_item_v_path_idx" ON "_sandbox_pages_blks_nav_item_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_navbar_ftr_notes_order_idx" ON "_sandbox_pages_v_blocks_navbar_ftr_notes" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_navbar_ftr_notes_parent_id_idx" ON "_sandbox_pages_v_blocks_navbar_ftr_notes" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_navbar_ftr_notes_path_idx" ON "_sandbox_pages_v_blocks_navbar_ftr_notes" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_nav_banner_v_order_idx" ON "_sandbox_pages_blks_nav_banner_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_nav_banner_v_parent_id_idx" ON "_sandbox_pages_blks_nav_banner_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_nav_banner_v_path_idx" ON "_sandbox_pages_blks_nav_banner_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_ttl_order_idx" ON "_sandbox_pages_v_blocks_prm_hdr_ttl" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_ttl_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_hdr_ttl" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_ttl_path_idx" ON "_sandbox_pages_v_blocks_prm_hdr_ttl" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_ttl_title_group_title_gr_idx" ON "_sandbox_pages_v_blocks_prm_hdr_ttl" USING btree ("title_group_icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_sub_order_idx" ON "_sandbox_pages_v_blocks_prm_hdr_sub" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_sub_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_hdr_sub" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_sub_path_idx" ON "_sandbox_pages_v_blocks_prm_hdr_sub" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_hdr_sub_subtitle_group_subti_idx" ON "_sandbox_pages_v_blocks_prm_hdr_sub" USING btree ("subtitle_group_icon_id");
  CREATE INDEX "_sandbox_pages_blks_prm_hdr_v_order_idx" ON "_sandbox_pages_blks_prm_hdr_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_prm_hdr_v_parent_id_idx" ON "_sandbox_pages_blks_prm_hdr_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_prm_hdr_v_path_idx" ON "_sandbox_pages_blks_prm_hdr_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_prm_hdr_v_background_image_idx" ON "_sandbox_pages_blks_prm_hdr_v" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_cnt_order_idx" ON "_sandbox_pages_v_blocks_prm_crd_cnt" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_cnt_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_crd_cnt" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_cnt_path_idx" ON "_sandbox_pages_v_blocks_prm_crd_cnt" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_img_order_idx" ON "_sandbox_pages_v_blocks_prm_crd_img" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_img_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_crd_img" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_img_path_idx" ON "_sandbox_pages_v_blocks_prm_crd_img" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_crd_img_image_idx" ON "_sandbox_pages_v_blocks_prm_crd_img" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_blks_prm_card_v_order_idx" ON "_sandbox_pages_blks_prm_card_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_prm_card_v_parent_id_idx" ON "_sandbox_pages_blks_prm_card_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_prm_card_v_path_idx" ON "_sandbox_pages_blks_prm_card_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_prm_card_v_background_image_idx" ON "_sandbox_pages_blks_prm_card_v" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_tab_cnt_ttls_order_idx" ON "_sandbox_pages_v_blocks_tab_cnt_ttls" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_tab_cnt_ttls_parent_id_idx" ON "_sandbox_pages_v_blocks_tab_cnt_ttls" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_tab_cnt_ttls_path_idx" ON "_sandbox_pages_v_blocks_tab_cnt_ttls" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_rtxt_order_idx" ON "_sandbox_pages_v_blocks_prm_tabs_rtxt" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_rtxt_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_tabs_rtxt" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_rtxt_path_idx" ON "_sandbox_pages_v_blocks_prm_tabs_rtxt" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_img_order_idx" ON "_sandbox_pages_v_blocks_prm_tabs_img" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_img_parent_id_idx" ON "_sandbox_pages_v_blocks_prm_tabs_img" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_img_path_idx" ON "_sandbox_pages_v_blocks_prm_tabs_img" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_prm_tabs_img_image_idx" ON "_sandbox_pages_v_blocks_prm_tabs_img" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_blks_promo_tabs_tabs_v_order_idx" ON "_sandbox_pages_blks_promo_tabs_tabs_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_promo_tabs_tabs_v_parent_id_idx" ON "_sandbox_pages_blks_promo_tabs_tabs_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_promo_tabs_v_order_idx" ON "_sandbox_pages_blks_promo_tabs_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_promo_tabs_v_parent_id_idx" ON "_sandbox_pages_blks_promo_tabs_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_promo_tabs_v_path_idx" ON "_sandbox_pages_blks_promo_tabs_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_desc_order_idx" ON "_sandbox_pages_v_blocks_cpn_crd_desc" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_desc_parent_id_idx" ON "_sandbox_pages_v_blocks_cpn_crd_desc" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_desc_path_idx" ON "_sandbox_pages_v_blocks_cpn_crd_desc" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_amt_order_idx" ON "_sandbox_pages_v_blocks_cpn_crd_amt" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_amt_parent_id_idx" ON "_sandbox_pages_v_blocks_cpn_crd_amt" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_amt_path_idx" ON "_sandbox_pages_v_blocks_cpn_crd_amt" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_lbl_order_idx" ON "_sandbox_pages_v_blocks_cpn_crd_lbl" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_lbl_parent_id_idx" ON "_sandbox_pages_v_blocks_cpn_crd_lbl" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cpn_crd_lbl_path_idx" ON "_sandbox_pages_v_blocks_cpn_crd_lbl" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_cpn_card_v_order_idx" ON "_sandbox_pages_blks_cpn_card_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_cpn_card_v_parent_id_idx" ON "_sandbox_pages_blks_cpn_card_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_cpn_card_v_path_idx" ON "_sandbox_pages_blks_cpn_card_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_promo_cnt_v_order_idx" ON "_sandbox_pages_blks_promo_cnt_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_promo_cnt_v_parent_id_idx" ON "_sandbox_pages_blks_promo_cnt_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_promo_cnt_v_path_idx" ON "_sandbox_pages_blks_promo_cnt_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_promo_cnt_v_background_image_idx" ON "_sandbox_pages_blks_promo_cnt_v" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_blks_promo_footer_v_order_idx" ON "_sandbox_pages_blks_promo_footer_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_promo_footer_v_parent_id_idx" ON "_sandbox_pages_blks_promo_footer_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_promo_footer_v_path_idx" ON "_sandbox_pages_blks_promo_footer_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_prm_banner_v_order_idx" ON "_sandbox_pages_blks_prm_banner_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_prm_banner_v_parent_id_idx" ON "_sandbox_pages_blks_prm_banner_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_prm_banner_v_path_idx" ON "_sandbox_pages_blks_prm_banner_v" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_hero_headline_aud_var_order_idx" ON "camp_templates_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_hero_headline_aud_var_parent_id_idx" ON "camp_templates_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_hero_images_order_idx" ON "camp_templates_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_hero_images_parent_id_idx" ON "camp_templates_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_hero_images_image_idx" ON "camp_templates_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "camp_templates_blocks_hero_order_idx" ON "camp_templates_blocks_hero" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_hero_parent_id_idx" ON "camp_templates_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_hero_path_idx" ON "camp_templates_blocks_hero" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_text_order_idx" ON "camp_templates_blocks_camp_info_bar_text" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_text_parent_id_idx" ON "camp_templates_blocks_camp_info_bar_text" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_text_path_idx" ON "camp_templates_blocks_camp_info_bar_text" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_cta_order_idx" ON "camp_templates_blocks_camp_info_bar_cta" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_cta_parent_id_idx" ON "camp_templates_blocks_camp_info_bar_cta" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_camp_info_bar_cta_path_idx" ON "camp_templates_blocks_camp_info_bar_cta" USING btree ("_path");
  CREATE UNIQUE INDEX "camp_templates_blocks_camp_info_bar_cta_locales_locale_paren" ON "camp_templates_blocks_camp_info_bar_cta_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "camp_templates_blks_info_bar_order_idx" ON "camp_templates_blks_info_bar" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_info_bar_parent_id_idx" ON "camp_templates_blks_info_bar" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_info_bar_path_idx" ON "camp_templates_blks_info_bar" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_info_bar_logo_idx" ON "camp_templates_blks_info_bar" USING btree ("logo_id");
  CREATE INDEX "camp_templates_blks_nav_banner_ttl_av_order_idx" ON "camp_templates_blks_nav_banner_ttl_av" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_nav_banner_ttl_av_parent_id_idx" ON "camp_templates_blks_nav_banner_ttl_av" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_icn_order_idx" ON "camp_templates_blocks_nav_itm_icn" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_nav_itm_icn_parent_id_idx" ON "camp_templates_blocks_nav_itm_icn" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_icn_path_idx" ON "camp_templates_blocks_nav_itm_icn" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_nav_itm_icn_icon_idx" ON "camp_templates_blocks_nav_itm_icn" USING btree ("icon_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_main_ttl_order_idx" ON "camp_templates_blocks_nav_itm_main_ttl" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_nav_itm_main_ttl_parent_id_idx" ON "camp_templates_blocks_nav_itm_main_ttl" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_main_ttl_path_idx" ON "camp_templates_blocks_nav_itm_main_ttl" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_nav_itm_sub_ttl_order_idx" ON "camp_templates_blocks_nav_itm_sub_ttl" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_nav_itm_sub_ttl_parent_id_idx" ON "camp_templates_blocks_nav_itm_sub_ttl" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_sub_ttl_path_idx" ON "camp_templates_blocks_nav_itm_sub_ttl" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_nav_itm_ttls_order_idx" ON "camp_templates_blocks_nav_itm_ttls" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_nav_itm_ttls_parent_id_idx" ON "camp_templates_blocks_nav_itm_ttls" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_ttls_path_idx" ON "camp_templates_blocks_nav_itm_ttls" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_nav_itm_url_order_idx" ON "camp_templates_blocks_nav_itm_url" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_nav_itm_url_parent_id_idx" ON "camp_templates_blocks_nav_itm_url" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_nav_itm_url_path_idx" ON "camp_templates_blocks_nav_itm_url" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_nav_item_order_idx" ON "camp_templates_blks_nav_item" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_nav_item_parent_id_idx" ON "camp_templates_blks_nav_item" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_nav_item_path_idx" ON "camp_templates_blks_nav_item" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cta_text_order_idx" ON "camp_templates_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cta_text_parent_id_idx" ON "camp_templates_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cta_text_path_idx" ON "camp_templates_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cta_button_order_idx" ON "camp_templates_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cta_button_parent_id_idx" ON "camp_templates_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cta_button_path_idx" ON "camp_templates_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cta_button_icon_idx" ON "camp_templates_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "camp_templates_blocks_cta_order_idx" ON "camp_templates_blocks_cta" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cta_parent_id_idx" ON "camp_templates_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cta_path_idx" ON "camp_templates_blocks_cta" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_navbar_ftr_notes_order_idx" ON "camp_templates_blocks_navbar_ftr_notes" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_navbar_ftr_notes_parent_id_idx" ON "camp_templates_blocks_navbar_ftr_notes" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_navbar_ftr_notes_path_idx" ON "camp_templates_blocks_navbar_ftr_notes" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_nav_banner_order_idx" ON "camp_templates_blks_nav_banner" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_nav_banner_parent_id_idx" ON "camp_templates_blks_nav_banner" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_nav_banner_path_idx" ON "camp_templates_blks_nav_banner" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_hdr_ttl_order_idx" ON "camp_templates_blocks_prm_hdr_ttl" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_hdr_ttl_parent_id_idx" ON "camp_templates_blocks_prm_hdr_ttl" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_hdr_ttl_path_idx" ON "camp_templates_blocks_prm_hdr_ttl" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_hdr_ttl_title_group_title_grou_idx" ON "camp_templates_blocks_prm_hdr_ttl" USING btree ("title_group_icon_id");
  CREATE INDEX "camp_templates_blocks_prm_hdr_sub_order_idx" ON "camp_templates_blocks_prm_hdr_sub" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_hdr_sub_parent_id_idx" ON "camp_templates_blocks_prm_hdr_sub" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_hdr_sub_path_idx" ON "camp_templates_blocks_prm_hdr_sub" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_hdr_sub_subtitle_group_subtitl_idx" ON "camp_templates_blocks_prm_hdr_sub" USING btree ("subtitle_group_icon_id");
  CREATE INDEX "camp_templates_blks_prm_hdr_order_idx" ON "camp_templates_blks_prm_hdr" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_prm_hdr_parent_id_idx" ON "camp_templates_blks_prm_hdr" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_prm_hdr_path_idx" ON "camp_templates_blks_prm_hdr" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_prm_hdr_background_image_idx" ON "camp_templates_blks_prm_hdr" USING btree ("background_image_id");
  CREATE INDEX "camp_templates_blocks_cta_group_ctas_order_idx" ON "camp_templates_blocks_cta_group_ctas" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cta_group_ctas_parent_id_idx" ON "camp_templates_blocks_cta_group_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "camp_templates_blocks_cta_group_ctas_locales_locale_parent_i" ON "camp_templates_blocks_cta_group_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "camp_templates_blocks_cta_group_order_idx" ON "camp_templates_blocks_cta_group" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cta_group_parent_id_idx" ON "camp_templates_blocks_cta_group" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cta_group_path_idx" ON "camp_templates_blocks_cta_group" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_crd_cnt_order_idx" ON "camp_templates_blocks_prm_crd_cnt" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_crd_cnt_parent_id_idx" ON "camp_templates_blocks_prm_crd_cnt" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_crd_cnt_path_idx" ON "camp_templates_blocks_prm_crd_cnt" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_crd_img_order_idx" ON "camp_templates_blocks_prm_crd_img" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_crd_img_parent_id_idx" ON "camp_templates_blocks_prm_crd_img" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_crd_img_path_idx" ON "camp_templates_blocks_prm_crd_img" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_crd_img_image_idx" ON "camp_templates_blocks_prm_crd_img" USING btree ("image_id");
  CREATE INDEX "camp_templates_blks_prm_card_order_idx" ON "camp_templates_blks_prm_card" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_prm_card_parent_id_idx" ON "camp_templates_blks_prm_card" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_prm_card_path_idx" ON "camp_templates_blks_prm_card" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_prm_card_background_image_idx" ON "camp_templates_blks_prm_card" USING btree ("background_image_id");
  CREATE INDEX "camp_templates_blks_bnft_card_tag_av_order_idx" ON "camp_templates_blks_bnft_card_tag_av" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_bnft_card_tag_av_parent_id_idx" ON "camp_templates_blks_bnft_card_tag_av" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_bnft_crd_icon_order_idx" ON "camp_templates_blocks_bnft_crd_icon" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_bnft_crd_icon_parent_id_idx" ON "camp_templates_blocks_bnft_crd_icon" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_bnft_crd_icon_path_idx" ON "camp_templates_blocks_bnft_crd_icon" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_bnft_crd_icon_icon_idx" ON "camp_templates_blocks_bnft_crd_icon" USING btree ("icon_id");
  CREATE INDEX "camp_templates_blks_bnft_card_order_idx" ON "camp_templates_blks_bnft_card" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_bnft_card_parent_id_idx" ON "camp_templates_blks_bnft_card" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_bnft_card_path_idx" ON "camp_templates_blks_bnft_card" USING btree ("_path");
  CREATE UNIQUE INDEX "camp_templates_blks_bnft_card_locales_locale_parent_id_uniqu" ON "camp_templates_blks_bnft_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "camp_templates_blocks_promo_image_order_idx" ON "camp_templates_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_promo_image_parent_id_idx" ON "camp_templates_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_promo_image_path_idx" ON "camp_templates_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_promo_image_image_idx" ON "camp_templates_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "camp_templates_blocks_tab_cnt_ttls_order_idx" ON "camp_templates_blocks_tab_cnt_ttls" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_tab_cnt_ttls_parent_id_idx" ON "camp_templates_blocks_tab_cnt_ttls" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_tab_cnt_ttls_path_idx" ON "camp_templates_blocks_tab_cnt_ttls" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_tabs_rtxt_order_idx" ON "camp_templates_blocks_prm_tabs_rtxt" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_tabs_rtxt_parent_id_idx" ON "camp_templates_blocks_prm_tabs_rtxt" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_tabs_rtxt_path_idx" ON "camp_templates_blocks_prm_tabs_rtxt" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_tabs_img_order_idx" ON "camp_templates_blocks_prm_tabs_img" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_prm_tabs_img_parent_id_idx" ON "camp_templates_blocks_prm_tabs_img" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_prm_tabs_img_path_idx" ON "camp_templates_blocks_prm_tabs_img" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_prm_tabs_img_image_idx" ON "camp_templates_blocks_prm_tabs_img" USING btree ("image_id");
  CREATE INDEX "camp_templates_blks_promo_tabs_tabs_order_idx" ON "camp_templates_blks_promo_tabs_tabs" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_promo_tabs_tabs_parent_id_idx" ON "camp_templates_blks_promo_tabs_tabs" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_promo_tabs_order_idx" ON "camp_templates_blks_promo_tabs" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_promo_tabs_parent_id_idx" ON "camp_templates_blks_promo_tabs" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_promo_tabs_path_idx" ON "camp_templates_blks_promo_tabs" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cpn_crd_desc_order_idx" ON "camp_templates_blocks_cpn_crd_desc" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cpn_crd_desc_parent_id_idx" ON "camp_templates_blocks_cpn_crd_desc" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cpn_crd_desc_path_idx" ON "camp_templates_blocks_cpn_crd_desc" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cpn_crd_amt_order_idx" ON "camp_templates_blocks_cpn_crd_amt" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cpn_crd_amt_parent_id_idx" ON "camp_templates_blocks_cpn_crd_amt" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cpn_crd_amt_path_idx" ON "camp_templates_blocks_cpn_crd_amt" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_cpn_crd_lbl_order_idx" ON "camp_templates_blocks_cpn_crd_lbl" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_cpn_crd_lbl_parent_id_idx" ON "camp_templates_blocks_cpn_crd_lbl" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_cpn_crd_lbl_path_idx" ON "camp_templates_blocks_cpn_crd_lbl" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_cpn_card_order_idx" ON "camp_templates_blks_cpn_card" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_cpn_card_parent_id_idx" ON "camp_templates_blks_cpn_card" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_cpn_card_path_idx" ON "camp_templates_blks_cpn_card" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_disclaimer_order_idx" ON "camp_templates_blocks_disclaimer" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_disclaimer_parent_id_idx" ON "camp_templates_blocks_disclaimer" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_disclaimer_path_idx" ON "camp_templates_blocks_disclaimer" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_promo_cnt_order_idx" ON "camp_templates_blks_promo_cnt" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_promo_cnt_parent_id_idx" ON "camp_templates_blks_promo_cnt" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_promo_cnt_path_idx" ON "camp_templates_blks_promo_cnt" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_promo_cnt_background_image_idx" ON "camp_templates_blks_promo_cnt" USING btree ("background_image_id");
  CREATE INDEX "camp_templates_blks_promo_footer_order_idx" ON "camp_templates_blks_promo_footer" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_promo_footer_parent_id_idx" ON "camp_templates_blks_promo_footer" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_promo_footer_path_idx" ON "camp_templates_blks_promo_footer" USING btree ("_path");
  CREATE INDEX "camp_templates_blks_prm_banner_order_idx" ON "camp_templates_blks_prm_banner" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_prm_banner_parent_id_idx" ON "camp_templates_blks_prm_banner" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_prm_banner_path_idx" ON "camp_templates_blks_prm_banner" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_footer_background_image_order_idx" ON "camp_templates_blocks_footer_background_image" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_footer_background_image_parent_id_idx" ON "camp_templates_blocks_footer_background_image" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_footer_background_image_path_idx" ON "camp_templates_blocks_footer_background_image" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_footer_background_image_background_idx" ON "camp_templates_blocks_footer_background_image" USING btree ("background_image_id");
  CREATE INDEX "camp_templates_blocks_footer_image_order_idx" ON "camp_templates_blocks_footer_image" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_footer_image_parent_id_idx" ON "camp_templates_blocks_footer_image" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_footer_image_path_idx" ON "camp_templates_blocks_footer_image" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_footer_image_image_idx" ON "camp_templates_blocks_footer_image" USING btree ("image_id");
  CREATE INDEX "camp_templates_blocks_footer_disclaimer_text_order_idx" ON "camp_templates_blocks_footer_disclaimer_text" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_footer_disclaimer_text_parent_id_idx" ON "camp_templates_blocks_footer_disclaimer_text" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_footer_disclaimer_text_path_idx" ON "camp_templates_blocks_footer_disclaimer_text" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_footer_order_idx" ON "camp_templates_blocks_footer" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_footer_parent_id_idx" ON "camp_templates_blocks_footer" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_footer_path_idx" ON "camp_templates_blocks_footer" USING btree ("_path");
  CREATE UNIQUE INDEX "camp_templates_title_idx" ON "camp_templates" USING btree ("title");
  CREATE INDEX "camp_templates_background_image_idx" ON "camp_templates" USING btree ("background_image_id");
  CREATE INDEX "camp_templates_slug_idx" ON "camp_templates" USING btree ("slug");
  CREATE INDEX "camp_templates_created_by_idx" ON "camp_templates" USING btree ("created_by_id");
  CREATE INDEX "camp_templates_submitted_by_idx" ON "camp_templates" USING btree ("submitted_by_id");
  CREATE INDEX "camp_templates_updated_at_idx" ON "camp_templates" USING btree ("updated_at");
  CREATE INDEX "camp_templates_created_at_idx" ON "camp_templates" USING btree ("created_at");
  CREATE INDEX "camp_templates__status_idx" ON "camp_templates" USING btree ("_status");
  CREATE INDEX "camp_templates_rels_order_idx" ON "camp_templates_rels" USING btree ("order");
  CREATE INDEX "camp_templates_rels_parent_idx" ON "camp_templates_rels" USING btree ("parent_id");
  CREATE INDEX "camp_templates_rels_path_idx" ON "camp_templates_rels" USING btree ("path");
  CREATE INDEX "camp_templates_rels_audiences_id_idx" ON "camp_templates_rels" USING btree ("audiences_id");
  CREATE INDEX "_camp_templates_v_blocks_hero_headline_aud_var_order_idx" ON "_camp_templates_v_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_hero_headline_aud_var_parent_id_idx" ON "_camp_templates_v_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_hero_images_order_idx" ON "_camp_templates_v_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_hero_images_parent_id_idx" ON "_camp_templates_v_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_hero_images_image_idx" ON "_camp_templates_v_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "_camp_templates_v_blocks_hero_order_idx" ON "_camp_templates_v_blocks_hero" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_hero_parent_id_idx" ON "_camp_templates_v_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_hero_path_idx" ON "_camp_templates_v_blocks_hero" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_text_order_idx" ON "_camp_templates_v_blocks_camp_info_bar_text" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_text_parent_id_idx" ON "_camp_templates_v_blocks_camp_info_bar_text" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_text_path_idx" ON "_camp_templates_v_blocks_camp_info_bar_text" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_cta_order_idx" ON "_camp_templates_v_blocks_camp_info_bar_cta" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_cta_parent_id_idx" ON "_camp_templates_v_blocks_camp_info_bar_cta" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_camp_info_bar_cta_path_idx" ON "_camp_templates_v_blocks_camp_info_bar_cta" USING btree ("_path");
  CREATE UNIQUE INDEX "_camp_templates_v_blocks_camp_info_bar_cta_locales_locale_pa" ON "_camp_templates_v_blocks_camp_info_bar_cta_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_camp_templates_blks_info_bar_v_order_idx" ON "_camp_templates_blks_info_bar_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_info_bar_v_parent_id_idx" ON "_camp_templates_blks_info_bar_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_info_bar_v_path_idx" ON "_camp_templates_blks_info_bar_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_info_bar_v_logo_idx" ON "_camp_templates_blks_info_bar_v" USING btree ("logo_id");
  CREATE INDEX "_camp_templates_blks_nav_banner_ttl_av_v_order_idx" ON "_camp_templates_blks_nav_banner_ttl_av_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_nav_banner_ttl_av_v_parent_id_idx" ON "_camp_templates_blks_nav_banner_ttl_av_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_icn_order_idx" ON "_camp_templates_v_blocks_nav_itm_icn" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_icn_parent_id_idx" ON "_camp_templates_v_blocks_nav_itm_icn" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_icn_path_idx" ON "_camp_templates_v_blocks_nav_itm_icn" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_icn_icon_idx" ON "_camp_templates_v_blocks_nav_itm_icn" USING btree ("icon_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_main_ttl_order_idx" ON "_camp_templates_v_blocks_nav_itm_main_ttl" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_main_ttl_parent_id_idx" ON "_camp_templates_v_blocks_nav_itm_main_ttl" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_main_ttl_path_idx" ON "_camp_templates_v_blocks_nav_itm_main_ttl" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_sub_ttl_order_idx" ON "_camp_templates_v_blocks_nav_itm_sub_ttl" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_sub_ttl_parent_id_idx" ON "_camp_templates_v_blocks_nav_itm_sub_ttl" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_sub_ttl_path_idx" ON "_camp_templates_v_blocks_nav_itm_sub_ttl" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_ttls_order_idx" ON "_camp_templates_v_blocks_nav_itm_ttls" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_ttls_parent_id_idx" ON "_camp_templates_v_blocks_nav_itm_ttls" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_ttls_path_idx" ON "_camp_templates_v_blocks_nav_itm_ttls" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_url_order_idx" ON "_camp_templates_v_blocks_nav_itm_url" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_url_parent_id_idx" ON "_camp_templates_v_blocks_nav_itm_url" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_nav_itm_url_path_idx" ON "_camp_templates_v_blocks_nav_itm_url" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_nav_item_v_order_idx" ON "_camp_templates_blks_nav_item_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_nav_item_v_parent_id_idx" ON "_camp_templates_blks_nav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_nav_item_v_path_idx" ON "_camp_templates_blks_nav_item_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cta_text_order_idx" ON "_camp_templates_v_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cta_text_parent_id_idx" ON "_camp_templates_v_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_text_path_idx" ON "_camp_templates_v_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cta_button_order_idx" ON "_camp_templates_v_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cta_button_parent_id_idx" ON "_camp_templates_v_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_button_path_idx" ON "_camp_templates_v_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cta_button_icon_idx" ON "_camp_templates_v_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_order_idx" ON "_camp_templates_v_blocks_cta" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cta_parent_id_idx" ON "_camp_templates_v_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_path_idx" ON "_camp_templates_v_blocks_cta" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_navbar_ftr_notes_order_idx" ON "_camp_templates_v_blocks_navbar_ftr_notes" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_navbar_ftr_notes_parent_id_idx" ON "_camp_templates_v_blocks_navbar_ftr_notes" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_navbar_ftr_notes_path_idx" ON "_camp_templates_v_blocks_navbar_ftr_notes" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_nav_banner_v_order_idx" ON "_camp_templates_blks_nav_banner_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_nav_banner_v_parent_id_idx" ON "_camp_templates_blks_nav_banner_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_nav_banner_v_path_idx" ON "_camp_templates_blks_nav_banner_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_ttl_order_idx" ON "_camp_templates_v_blocks_prm_hdr_ttl" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_ttl_parent_id_idx" ON "_camp_templates_v_blocks_prm_hdr_ttl" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_ttl_path_idx" ON "_camp_templates_v_blocks_prm_hdr_ttl" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_ttl_title_group_title_g_idx" ON "_camp_templates_v_blocks_prm_hdr_ttl" USING btree ("title_group_icon_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_sub_order_idx" ON "_camp_templates_v_blocks_prm_hdr_sub" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_sub_parent_id_idx" ON "_camp_templates_v_blocks_prm_hdr_sub" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_sub_path_idx" ON "_camp_templates_v_blocks_prm_hdr_sub" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_hdr_sub_subtitle_group_subt_idx" ON "_camp_templates_v_blocks_prm_hdr_sub" USING btree ("subtitle_group_icon_id");
  CREATE INDEX "_camp_templates_blks_prm_hdr_v_order_idx" ON "_camp_templates_blks_prm_hdr_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_prm_hdr_v_parent_id_idx" ON "_camp_templates_blks_prm_hdr_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_prm_hdr_v_path_idx" ON "_camp_templates_blks_prm_hdr_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_prm_hdr_v_background_image_idx" ON "_camp_templates_blks_prm_hdr_v" USING btree ("background_image_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_group_ctas_order_idx" ON "_camp_templates_v_blocks_cta_group_ctas" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cta_group_ctas_parent_id_idx" ON "_camp_templates_v_blocks_cta_group_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_camp_templates_v_blocks_cta_group_ctas_locales_locale_paren" ON "_camp_templates_v_blocks_cta_group_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_group_order_idx" ON "_camp_templates_v_blocks_cta_group" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cta_group_parent_id_idx" ON "_camp_templates_v_blocks_cta_group" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cta_group_path_idx" ON "_camp_templates_v_blocks_cta_group" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_cnt_order_idx" ON "_camp_templates_v_blocks_prm_crd_cnt" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_cnt_parent_id_idx" ON "_camp_templates_v_blocks_prm_crd_cnt" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_cnt_path_idx" ON "_camp_templates_v_blocks_prm_crd_cnt" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_img_order_idx" ON "_camp_templates_v_blocks_prm_crd_img" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_img_parent_id_idx" ON "_camp_templates_v_blocks_prm_crd_img" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_img_path_idx" ON "_camp_templates_v_blocks_prm_crd_img" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_crd_img_image_idx" ON "_camp_templates_v_blocks_prm_crd_img" USING btree ("image_id");
  CREATE INDEX "_camp_templates_blks_prm_card_v_order_idx" ON "_camp_templates_blks_prm_card_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_prm_card_v_parent_id_idx" ON "_camp_templates_blks_prm_card_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_prm_card_v_path_idx" ON "_camp_templates_blks_prm_card_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_prm_card_v_background_image_idx" ON "_camp_templates_blks_prm_card_v" USING btree ("background_image_id");
  CREATE INDEX "_camp_templates_blks_bnft_card_tag_av_v_order_idx" ON "_camp_templates_blks_bnft_card_tag_av_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_bnft_card_tag_av_v_parent_id_idx" ON "_camp_templates_blks_bnft_card_tag_av_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_bnft_crd_icon_order_idx" ON "_camp_templates_v_blocks_bnft_crd_icon" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_bnft_crd_icon_parent_id_idx" ON "_camp_templates_v_blocks_bnft_crd_icon" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_bnft_crd_icon_path_idx" ON "_camp_templates_v_blocks_bnft_crd_icon" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_bnft_crd_icon_icon_idx" ON "_camp_templates_v_blocks_bnft_crd_icon" USING btree ("icon_id");
  CREATE INDEX "_camp_templates_blks_bnft_card_v_order_idx" ON "_camp_templates_blks_bnft_card_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_bnft_card_v_parent_id_idx" ON "_camp_templates_blks_bnft_card_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_bnft_card_v_path_idx" ON "_camp_templates_blks_bnft_card_v" USING btree ("_path");
  CREATE UNIQUE INDEX "_camp_templates_blks_bnft_card_v_locales_locale_parent_id_un" ON "_camp_templates_blks_bnft_card_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_promo_image_order_idx" ON "_camp_templates_v_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_promo_image_parent_id_idx" ON "_camp_templates_v_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_promo_image_path_idx" ON "_camp_templates_v_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_promo_image_image_idx" ON "_camp_templates_v_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "_camp_templates_v_blocks_tab_cnt_ttls_order_idx" ON "_camp_templates_v_blocks_tab_cnt_ttls" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_tab_cnt_ttls_parent_id_idx" ON "_camp_templates_v_blocks_tab_cnt_ttls" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_tab_cnt_ttls_path_idx" ON "_camp_templates_v_blocks_tab_cnt_ttls" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_rtxt_order_idx" ON "_camp_templates_v_blocks_prm_tabs_rtxt" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_rtxt_parent_id_idx" ON "_camp_templates_v_blocks_prm_tabs_rtxt" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_rtxt_path_idx" ON "_camp_templates_v_blocks_prm_tabs_rtxt" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_img_order_idx" ON "_camp_templates_v_blocks_prm_tabs_img" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_img_parent_id_idx" ON "_camp_templates_v_blocks_prm_tabs_img" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_img_path_idx" ON "_camp_templates_v_blocks_prm_tabs_img" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_prm_tabs_img_image_idx" ON "_camp_templates_v_blocks_prm_tabs_img" USING btree ("image_id");
  CREATE INDEX "_camp_templates_blks_promo_tabs_tabs_v_order_idx" ON "_camp_templates_blks_promo_tabs_tabs_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_promo_tabs_tabs_v_parent_id_idx" ON "_camp_templates_blks_promo_tabs_tabs_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_promo_tabs_v_order_idx" ON "_camp_templates_blks_promo_tabs_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_promo_tabs_v_parent_id_idx" ON "_camp_templates_blks_promo_tabs_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_promo_tabs_v_path_idx" ON "_camp_templates_blks_promo_tabs_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_desc_order_idx" ON "_camp_templates_v_blocks_cpn_crd_desc" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_desc_parent_id_idx" ON "_camp_templates_v_blocks_cpn_crd_desc" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_desc_path_idx" ON "_camp_templates_v_blocks_cpn_crd_desc" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_amt_order_idx" ON "_camp_templates_v_blocks_cpn_crd_amt" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_amt_parent_id_idx" ON "_camp_templates_v_blocks_cpn_crd_amt" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_amt_path_idx" ON "_camp_templates_v_blocks_cpn_crd_amt" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_lbl_order_idx" ON "_camp_templates_v_blocks_cpn_crd_lbl" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_lbl_parent_id_idx" ON "_camp_templates_v_blocks_cpn_crd_lbl" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_cpn_crd_lbl_path_idx" ON "_camp_templates_v_blocks_cpn_crd_lbl" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_cpn_card_v_order_idx" ON "_camp_templates_blks_cpn_card_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_cpn_card_v_parent_id_idx" ON "_camp_templates_blks_cpn_card_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_cpn_card_v_path_idx" ON "_camp_templates_blks_cpn_card_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_disclaimer_order_idx" ON "_camp_templates_v_blocks_disclaimer" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_disclaimer_parent_id_idx" ON "_camp_templates_v_blocks_disclaimer" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_disclaimer_path_idx" ON "_camp_templates_v_blocks_disclaimer" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_promo_cnt_v_order_idx" ON "_camp_templates_blks_promo_cnt_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_promo_cnt_v_parent_id_idx" ON "_camp_templates_blks_promo_cnt_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_promo_cnt_v_path_idx" ON "_camp_templates_blks_promo_cnt_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_promo_cnt_v_background_image_idx" ON "_camp_templates_blks_promo_cnt_v" USING btree ("background_image_id");
  CREATE INDEX "_camp_templates_blks_promo_footer_v_order_idx" ON "_camp_templates_blks_promo_footer_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_promo_footer_v_parent_id_idx" ON "_camp_templates_blks_promo_footer_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_promo_footer_v_path_idx" ON "_camp_templates_blks_promo_footer_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_blks_prm_banner_v_order_idx" ON "_camp_templates_blks_prm_banner_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_prm_banner_v_parent_id_idx" ON "_camp_templates_blks_prm_banner_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_prm_banner_v_path_idx" ON "_camp_templates_blks_prm_banner_v" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_footer_background_image_order_idx" ON "_camp_templates_v_blocks_footer_background_image" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_footer_background_image_parent_id_idx" ON "_camp_templates_v_blocks_footer_background_image" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_background_image_path_idx" ON "_camp_templates_v_blocks_footer_background_image" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_footer_background_image_backgro_idx" ON "_camp_templates_v_blocks_footer_background_image" USING btree ("background_image_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_image_order_idx" ON "_camp_templates_v_blocks_footer_image" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_footer_image_parent_id_idx" ON "_camp_templates_v_blocks_footer_image" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_image_path_idx" ON "_camp_templates_v_blocks_footer_image" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_footer_image_image_idx" ON "_camp_templates_v_blocks_footer_image" USING btree ("image_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_disclaimer_text_order_idx" ON "_camp_templates_v_blocks_footer_disclaimer_text" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_footer_disclaimer_text_parent_id_idx" ON "_camp_templates_v_blocks_footer_disclaimer_text" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_disclaimer_text_path_idx" ON "_camp_templates_v_blocks_footer_disclaimer_text" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_footer_order_idx" ON "_camp_templates_v_blocks_footer" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_footer_parent_id_idx" ON "_camp_templates_v_blocks_footer" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_footer_path_idx" ON "_camp_templates_v_blocks_footer" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_parent_idx" ON "_camp_templates_v" USING btree ("parent_id");
  CREATE INDEX "_camp_templates_v_version_version_title_idx" ON "_camp_templates_v" USING btree ("version_title");
  CREATE INDEX "_camp_templates_v_version_version_background_image_idx" ON "_camp_templates_v" USING btree ("version_background_image_id");
  CREATE INDEX "_camp_templates_v_version_version_slug_idx" ON "_camp_templates_v" USING btree ("version_slug");
  CREATE INDEX "_camp_templates_v_version_version_created_by_idx" ON "_camp_templates_v" USING btree ("version_created_by_id");
  CREATE INDEX "_camp_templates_v_version_version_submitted_by_idx" ON "_camp_templates_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "_camp_templates_v_version_version_updated_at_idx" ON "_camp_templates_v" USING btree ("version_updated_at");
  CREATE INDEX "_camp_templates_v_version_version_created_at_idx" ON "_camp_templates_v" USING btree ("version_created_at");
  CREATE INDEX "_camp_templates_v_version_version__status_idx" ON "_camp_templates_v" USING btree ("version__status");
  CREATE INDEX "_camp_templates_v_created_at_idx" ON "_camp_templates_v" USING btree ("created_at");
  CREATE INDEX "_camp_templates_v_updated_at_idx" ON "_camp_templates_v" USING btree ("updated_at");
  CREATE INDEX "_camp_templates_v_snapshot_idx" ON "_camp_templates_v" USING btree ("snapshot");
  CREATE INDEX "_camp_templates_v_published_locale_idx" ON "_camp_templates_v" USING btree ("published_locale");
  CREATE INDEX "_camp_templates_v_latest_idx" ON "_camp_templates_v" USING btree ("latest");
  CREATE INDEX "_camp_templates_v_autosave_idx" ON "_camp_templates_v" USING btree ("autosave");
  CREATE INDEX "_camp_templates_v_rels_order_idx" ON "_camp_templates_v_rels" USING btree ("order");
  CREATE INDEX "_camp_templates_v_rels_parent_idx" ON "_camp_templates_v_rels" USING btree ("parent_id");
  CREATE INDEX "_camp_templates_v_rels_path_idx" ON "_camp_templates_v_rels" USING btree ("path");
  CREATE INDEX "_camp_templates_v_rels_audiences_id_idx" ON "_camp_templates_v_rels" USING btree ("audiences_id");
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_page_id_camp_templates_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."camp_templates"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_page_id_camp_templates_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."camp_templates"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_page_id_camp_templates_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."camp_templates"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_page_id_camp_templates_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."camp_templates"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_camp_templates_fk" FOREIGN KEY ("camp_templates_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_camp_templates_fk" FOREIGN KEY ("camp_templates_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_camp_templates_fk" FOREIGN KEY ("camp_templates_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_button" DROP COLUMN "label";
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" DROP COLUMN "label";
  DROP TYPE "public"."camp_info_bar_msg_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_promo_card_variant";
  DROP TYPE "public"."enum_sandbox_pages_blocks_promo_content_layout_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_promo_card_variant";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_promo_content_layout_type";`)
}

export async function down({ db }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."enum_campaign_pages_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."camp_info_bar_msg_type" AS ENUM('text', 'cta');
  CREATE TYPE "public"."enum_campaign_pages_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum_campaign_pages_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum_campaign_pages_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum_campaign_pages_workflow_status" AS ENUM('draft', 'awaitingReview', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum__campaign_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_version_workflow_status" AS ENUM('draft', 'awaitingReview', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TABLE "campaign_pages_blocks_hero_headline_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_hero_images" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer
  );
  
  CREATE TABLE "campaign_pages_blocks_hero" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"variant" "enum_campaign_pages_blocks_hero_variant",
  	"headline" varchar,
  	"sub_headline" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_info_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"message_type" "camp_info_bar_msg_type",
  	"text" jsonb,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_navigation_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"label" varchar,
  	"url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_cta_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_cta_button" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"url" varchar,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_navigation_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_header" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_card_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_card_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"variant" "enum_campaign_pages_blocks_promo_card_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_card_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_benefit_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"eyebrow" varchar,
  	"description" varchar,
  	"tag" varchar,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"layout_type" "enum_campaign_pages_blocks_promo_content_layout_type",
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" varchar,
  	"status" "enum_campaign_pages_status" DEFAULT 'draft',
  	"start_date" timestamp(3) with time zone,
  	"end_date" timestamp(3) with time zone,
  	"background_image_id" integer,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"created_by_id" integer,
  	"submitted_by_id" integer,
  	"workflow_status" "enum_campaign_pages_workflow_status" DEFAULT 'draft',
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_campaign_pages_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "campaign_pages_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"audiences_id" integer
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_hero_images" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_hero" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"variant" "enum__campaign_pages_v_blocks_hero_variant",
  	"headline" varchar,
  	"sub_headline" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_info_bar_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"logo_id" integer,
  	"message_type" "camp_info_bar_msg_type",
  	"text" jsonb,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_navigation_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"label" varchar,
  	"url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_cta_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_cta_button" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"url" varchar,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_navigation_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_header" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_card_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_card_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"variant" "enum__campaign_pages_v_blocks_promo_card_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_card_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_benefit_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"eyebrow" varchar,
  	"description" varchar,
  	"tag" varchar,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"layout_type" "enum__campaign_pages_v_blocks_promo_content_layout_type",
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v_blocks_promo_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_campaign_pages_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_title" varchar,
  	"version_description" varchar,
  	"version_status" "enum__campaign_pages_v_version_status" DEFAULT 'draft',
  	"version_start_date" timestamp(3) with time zone,
  	"version_end_date" timestamp(3) with time zone,
  	"version_background_image_id" integer,
  	"version_slug" varchar,
  	"version_slug_lock_ind" boolean DEFAULT true,
  	"version_created_by_id" integer,
  	"version_submitted_by_id" integer,
  	"version_workflow_status" "enum__campaign_pages_v_version_workflow_status" DEFAULT 'draft',
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__campaign_pages_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__campaign_pages_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "_campaign_pages_v_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"audiences_id" integer
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_card_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_benefit_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"eyebrow" varchar,
  	"description" varchar,
  	"tag" varchar,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_navigation_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"label" varchar,
  	"url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_navigation_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_header" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_card_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_card_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"variant" "enum_sandbox_pages_blocks_promo_card_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"layout_type" "enum_sandbox_pages_blocks_promo_content_layout_type",
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promo_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_card_icon" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_benefit_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"eyebrow" varchar,
  	"description" varchar,
  	"tag" varchar,
  	"cta_label" varchar,
  	"cta_url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_navigation_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"label" varchar,
  	"url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_navigation_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_header" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_card_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_card_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"variant" "enum__sandbox_pages_v_blocks_promo_card_variant" DEFAULT 'horizontal',
  	"background_image_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"layout_type" "enum__sandbox_pages_v_blocks_promo_content_layout_type",
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  ALTER TABLE "sandbox_pages_blocks_cta_group_ctas" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_cta_group_ctas_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_cta_group" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_footer_background_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_footer_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_footer_disclaimer_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_disclaimer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_bnft_card_tag_av" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_bnft_crd_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_bnft_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_bnft_card_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_camp_info_bar_cta_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_info_bar" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_nav_banner_ttl_av" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_icn" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_main_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_sub_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_nav_itm_url" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_nav_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_navbar_ftr_notes" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_nav_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_hdr_sub" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_prm_hdr" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_crd_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_crd_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_prm_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_tab_cnt_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_tabs_rtxt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_prm_tabs_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_promo_tabs_tabs" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_promo_tabs" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_desc" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_amt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_cpn_crd_lbl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_cpn_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_promo_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_promo_footer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_prm_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group_ctas" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group_ctas_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_group" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_background_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_footer_disclaimer_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_disclaimer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_tag_av_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_bnft_crd_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_bnft_card_v_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_info_bar_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_nav_banner_ttl_av_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_icn" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_main_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_sub_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_nav_itm_url" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_nav_item_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_navbar_ftr_notes" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_nav_banner_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_hdr_sub" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_prm_hdr_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_crd_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_crd_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_prm_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_tab_cnt_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_tabs_rtxt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_prm_tabs_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_promo_tabs_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_desc" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_amt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_cpn_crd_lbl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_cpn_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_promo_cnt_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_promo_footer_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_blks_prm_banner_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_hero_images" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_hero" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_camp_info_bar_cta_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_info_bar" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_nav_banner_ttl_av" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_nav_itm_icn" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_nav_itm_main_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_nav_itm_sub_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_nav_itm_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_nav_itm_url" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_nav_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta_button" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_navbar_ftr_notes" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_nav_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_hdr_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_hdr_sub" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_prm_hdr" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta_group_ctas" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta_group_ctas_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cta_group" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_crd_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_crd_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_prm_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_bnft_card_tag_av" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_bnft_crd_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_bnft_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_bnft_card_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_promo_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_tab_cnt_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_tabs_rtxt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_prm_tabs_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_promo_tabs_tabs" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_promo_tabs" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cpn_crd_desc" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cpn_crd_amt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_cpn_crd_lbl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_cpn_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_disclaimer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_promo_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_promo_footer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blks_prm_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_footer_background_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_footer_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_footer_disclaimer_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_blocks_footer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "camp_templates_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_hero_images" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_hero" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_camp_info_bar_cta_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_info_bar_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_nav_banner_ttl_av_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_icn" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_main_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_sub_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_nav_itm_url" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_nav_item_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta_button" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_navbar_ftr_notes" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_nav_banner_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_ttl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_hdr_sub" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_prm_hdr_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta_group_ctas" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta_group_ctas_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cta_group" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_crd_cnt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_crd_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_prm_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_bnft_card_tag_av_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_bnft_crd_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_bnft_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_bnft_card_v_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_promo_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_tab_cnt_ttls" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_tabs_rtxt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_prm_tabs_img" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_promo_tabs_tabs_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_promo_tabs_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_desc" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_amt" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_cpn_crd_lbl" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_cpn_card_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_disclaimer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_promo_cnt_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_promo_footer_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_blks_prm_banner_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_footer_background_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_footer_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_footer_disclaimer_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_blocks_footer" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_camp_templates_v_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" DROP CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_page_id_camp_templates_id_fk";
  
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" DROP CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_page_id_camp_templates_id_fk";
  
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" DROP CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_page_id_camp_templates_id_fk";
  
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" DROP CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_page_id_camp_templates_id_fk";
  
  ALTER TABLE "reviews_rels" DROP CONSTRAINT "reviews_rels_camp_templates_fk";
  
  ALTER TABLE "workflows_rels" DROP CONSTRAINT "workflows_rels_camp_templates_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_camp_templates_fk";
  
  DROP TABLE "sandbox_pages_blocks_cta_group_ctas" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cta_group_ctas_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cta_group" CASCADE;
  DROP TABLE "sandbox_pages_blocks_footer_background_image" CASCADE;
  DROP TABLE "sandbox_pages_blocks_footer_image" CASCADE;
  DROP TABLE "sandbox_pages_blocks_footer_disclaimer_text" CASCADE;
  DROP TABLE "sandbox_pages_blocks_disclaimer" CASCADE;
  DROP TABLE "sandbox_pages_blks_bnft_card_tag_av" CASCADE;
  DROP TABLE "sandbox_pages_blocks_bnft_crd_icon" CASCADE;
  DROP TABLE "sandbox_pages_blks_bnft_card" CASCADE;
  DROP TABLE "sandbox_pages_blks_bnft_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_camp_info_bar_text" CASCADE;
  DROP TABLE "sandbox_pages_blocks_camp_info_bar_cta" CASCADE;
  DROP TABLE "sandbox_pages_blocks_camp_info_bar_cta_locales" CASCADE;
  DROP TABLE "sandbox_pages_blks_info_bar" CASCADE;
  DROP TABLE "sandbox_pages_blks_nav_banner_ttl_av" CASCADE;
  DROP TABLE "sandbox_pages_blocks_nav_itm_icn" CASCADE;
  DROP TABLE "sandbox_pages_blocks_nav_itm_main_ttl" CASCADE;
  DROP TABLE "sandbox_pages_blocks_nav_itm_sub_ttl" CASCADE;
  DROP TABLE "sandbox_pages_blocks_nav_itm_ttls" CASCADE;
  DROP TABLE "sandbox_pages_blocks_nav_itm_url" CASCADE;
  DROP TABLE "sandbox_pages_blks_nav_item" CASCADE;
  DROP TABLE "sandbox_pages_blocks_navbar_ftr_notes" CASCADE;
  DROP TABLE "sandbox_pages_blks_nav_banner" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_hdr_ttl" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_hdr_sub" CASCADE;
  DROP TABLE "sandbox_pages_blks_prm_hdr" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_crd_cnt" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_crd_img" CASCADE;
  DROP TABLE "sandbox_pages_blks_prm_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_tab_cnt_ttls" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_tabs_rtxt" CASCADE;
  DROP TABLE "sandbox_pages_blocks_prm_tabs_img" CASCADE;
  DROP TABLE "sandbox_pages_blks_promo_tabs_tabs" CASCADE;
  DROP TABLE "sandbox_pages_blks_promo_tabs" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cpn_crd_desc" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cpn_crd_amt" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cpn_crd_lbl" CASCADE;
  DROP TABLE "sandbox_pages_blks_cpn_card" CASCADE;
  DROP TABLE "sandbox_pages_blks_promo_cnt" CASCADE;
  DROP TABLE "sandbox_pages_blks_promo_footer" CASCADE;
  DROP TABLE "sandbox_pages_blks_prm_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta_group_ctas" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta_group_ctas_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta_group" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_footer_background_image" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_footer_image" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_footer_disclaimer_text" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_disclaimer" CASCADE;
  DROP TABLE "_sandbox_pages_blks_bnft_card_tag_av_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_bnft_crd_icon" CASCADE;
  DROP TABLE "_sandbox_pages_blks_bnft_card_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_bnft_card_v_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_camp_info_bar_text" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" CASCADE;
  DROP TABLE "_sandbox_pages_blks_info_bar_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_nav_banner_ttl_av_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_nav_itm_icn" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_nav_itm_main_ttl" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_nav_itm_sub_ttl" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_nav_itm_ttls" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_nav_itm_url" CASCADE;
  DROP TABLE "_sandbox_pages_blks_nav_item_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_navbar_ftr_notes" CASCADE;
  DROP TABLE "_sandbox_pages_blks_nav_banner_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_hdr_ttl" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_hdr_sub" CASCADE;
  DROP TABLE "_sandbox_pages_blks_prm_hdr_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_crd_cnt" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_crd_img" CASCADE;
  DROP TABLE "_sandbox_pages_blks_prm_card_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_tab_cnt_ttls" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_tabs_rtxt" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_prm_tabs_img" CASCADE;
  DROP TABLE "_sandbox_pages_blks_promo_tabs_tabs_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_promo_tabs_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cpn_crd_desc" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cpn_crd_amt" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cpn_crd_lbl" CASCADE;
  DROP TABLE "_sandbox_pages_blks_cpn_card_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_promo_cnt_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_promo_footer_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_prm_banner_v" CASCADE;
  DROP TABLE "camp_templates_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "camp_templates_blocks_hero_images" CASCADE;
  DROP TABLE "camp_templates_blocks_hero" CASCADE;
  DROP TABLE "camp_templates_blocks_camp_info_bar_text" CASCADE;
  DROP TABLE "camp_templates_blocks_camp_info_bar_cta" CASCADE;
  DROP TABLE "camp_templates_blocks_camp_info_bar_cta_locales" CASCADE;
  DROP TABLE "camp_templates_blks_info_bar" CASCADE;
  DROP TABLE "camp_templates_blks_nav_banner_ttl_av" CASCADE;
  DROP TABLE "camp_templates_blocks_nav_itm_icn" CASCADE;
  DROP TABLE "camp_templates_blocks_nav_itm_main_ttl" CASCADE;
  DROP TABLE "camp_templates_blocks_nav_itm_sub_ttl" CASCADE;
  DROP TABLE "camp_templates_blocks_nav_itm_ttls" CASCADE;
  DROP TABLE "camp_templates_blocks_nav_itm_url" CASCADE;
  DROP TABLE "camp_templates_blks_nav_item" CASCADE;
  DROP TABLE "camp_templates_blocks_cta_text" CASCADE;
  DROP TABLE "camp_templates_blocks_cta_button" CASCADE;
  DROP TABLE "camp_templates_blocks_cta" CASCADE;
  DROP TABLE "camp_templates_blocks_navbar_ftr_notes" CASCADE;
  DROP TABLE "camp_templates_blks_nav_banner" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_hdr_ttl" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_hdr_sub" CASCADE;
  DROP TABLE "camp_templates_blks_prm_hdr" CASCADE;
  DROP TABLE "camp_templates_blocks_cta_group_ctas" CASCADE;
  DROP TABLE "camp_templates_blocks_cta_group_ctas_locales" CASCADE;
  DROP TABLE "camp_templates_blocks_cta_group" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_crd_cnt" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_crd_img" CASCADE;
  DROP TABLE "camp_templates_blks_prm_card" CASCADE;
  DROP TABLE "camp_templates_blks_bnft_card_tag_av" CASCADE;
  DROP TABLE "camp_templates_blocks_bnft_crd_icon" CASCADE;
  DROP TABLE "camp_templates_blks_bnft_card" CASCADE;
  DROP TABLE "camp_templates_blks_bnft_card_locales" CASCADE;
  DROP TABLE "camp_templates_blocks_promo_image" CASCADE;
  DROP TABLE "camp_templates_blocks_tab_cnt_ttls" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_tabs_rtxt" CASCADE;
  DROP TABLE "camp_templates_blocks_prm_tabs_img" CASCADE;
  DROP TABLE "camp_templates_blks_promo_tabs_tabs" CASCADE;
  DROP TABLE "camp_templates_blks_promo_tabs" CASCADE;
  DROP TABLE "camp_templates_blocks_cpn_crd_desc" CASCADE;
  DROP TABLE "camp_templates_blocks_cpn_crd_amt" CASCADE;
  DROP TABLE "camp_templates_blocks_cpn_crd_lbl" CASCADE;
  DROP TABLE "camp_templates_blks_cpn_card" CASCADE;
  DROP TABLE "camp_templates_blocks_disclaimer" CASCADE;
  DROP TABLE "camp_templates_blks_promo_cnt" CASCADE;
  DROP TABLE "camp_templates_blks_promo_footer" CASCADE;
  DROP TABLE "camp_templates_blks_prm_banner" CASCADE;
  DROP TABLE "camp_templates_blocks_footer_background_image" CASCADE;
  DROP TABLE "camp_templates_blocks_footer_image" CASCADE;
  DROP TABLE "camp_templates_blocks_footer_disclaimer_text" CASCADE;
  DROP TABLE "camp_templates_blocks_footer" CASCADE;
  DROP TABLE "camp_templates" CASCADE;
  DROP TABLE "camp_templates_rels" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_hero_images" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_hero" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_camp_info_bar_text" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_camp_info_bar_cta" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_camp_info_bar_cta_locales" CASCADE;
  DROP TABLE "_camp_templates_blks_info_bar_v" CASCADE;
  DROP TABLE "_camp_templates_blks_nav_banner_ttl_av_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_nav_itm_icn" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_nav_itm_main_ttl" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_nav_itm_sub_ttl" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_nav_itm_ttls" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_nav_itm_url" CASCADE;
  DROP TABLE "_camp_templates_blks_nav_item_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta_text" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta_button" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_navbar_ftr_notes" CASCADE;
  DROP TABLE "_camp_templates_blks_nav_banner_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_hdr_ttl" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_hdr_sub" CASCADE;
  DROP TABLE "_camp_templates_blks_prm_hdr_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta_group_ctas" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta_group_ctas_locales" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cta_group" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_crd_cnt" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_crd_img" CASCADE;
  DROP TABLE "_camp_templates_blks_prm_card_v" CASCADE;
  DROP TABLE "_camp_templates_blks_bnft_card_tag_av_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_bnft_crd_icon" CASCADE;
  DROP TABLE "_camp_templates_blks_bnft_card_v" CASCADE;
  DROP TABLE "_camp_templates_blks_bnft_card_v_locales" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_promo_image" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_tab_cnt_ttls" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_tabs_rtxt" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_prm_tabs_img" CASCADE;
  DROP TABLE "_camp_templates_blks_promo_tabs_tabs_v" CASCADE;
  DROP TABLE "_camp_templates_blks_promo_tabs_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cpn_crd_desc" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cpn_crd_amt" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_cpn_crd_lbl" CASCADE;
  DROP TABLE "_camp_templates_blks_cpn_card_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_disclaimer" CASCADE;
  DROP TABLE "_camp_templates_blks_promo_cnt_v" CASCADE;
  DROP TABLE "_camp_templates_blks_promo_footer_v" CASCADE;
  DROP TABLE "_camp_templates_blks_prm_banner_v" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_footer_background_image" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_footer_image" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_footer_disclaimer_text" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_footer" CASCADE;
  DROP TABLE "_camp_templates_v" CASCADE;
  DROP TABLE "_camp_templates_v_rels" CASCADE;
  DROP INDEX "reviews_rels_camp_templates_id_idx";
  DROP INDEX "workflows_rels_camp_templates_id_idx";
  DROP INDEX "payload_locked_documents_rels_camp_templates_id_idx";
  ALTER TABLE "sandbox_pages_blocks_cta_button" ADD COLUMN "label" varchar;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" ADD COLUMN "label" varchar;
  ALTER TABLE "reviews_rels" ADD COLUMN "campaign_pages_id" integer;
  ALTER TABLE "workflows_rels" ADD COLUMN "campaign_pages_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "campaign_pages_id" integer;
  ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" ADD CONSTRAINT "campaign_pages_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero_images" ADD CONSTRAINT "campaign_pages_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero_images" ADD CONSTRAINT "campaign_pages_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero" ADD CONSTRAINT "campaign_pages_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_info_bar" ADD CONSTRAINT "camp_info_bar_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_info_bar" ADD CONSTRAINT "camp_info_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_navigation_item" ADD CONSTRAINT "campaign_pages_blocks_navigation_item_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_navigation_item" ADD CONSTRAINT "campaign_pages_blocks_navigation_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_cta_text" ADD CONSTRAINT "campaign_pages_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_cta_button" ADD CONSTRAINT "campaign_pages_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_cta_button" ADD CONSTRAINT "campaign_pages_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_cta" ADD CONSTRAINT "campaign_pages_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_navigation_banner" ADD CONSTRAINT "campaign_pages_blocks_navigation_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_header" ADD CONSTRAINT "campaign_pages_blocks_promo_header_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_header" ADD CONSTRAINT "campaign_pages_blocks_promo_header_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card_content" ADD CONSTRAINT "campaign_pages_blocks_promo_card_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card_image" ADD CONSTRAINT "campaign_pages_blocks_promo_card_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card_image" ADD CONSTRAINT "campaign_pages_blocks_promo_card_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card" ADD CONSTRAINT "campaign_pages_blocks_promo_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card" ADD CONSTRAINT "campaign_pages_blocks_promo_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card_icon" ADD CONSTRAINT "campaign_pages_blocks_promo_card_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_card_icon" ADD CONSTRAINT "campaign_pages_blocks_promo_card_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_benefit_card" ADD CONSTRAINT "campaign_pages_blocks_benefit_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_image" ADD CONSTRAINT "campaign_pages_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_image" ADD CONSTRAINT "campaign_pages_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_content" ADD CONSTRAINT "campaign_pages_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_promo_banner" ADD CONSTRAINT "campaign_pages_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages" ADD CONSTRAINT "campaign_pages_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages" ADD CONSTRAINT "campaign_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages" ADD CONSTRAINT "campaign_pages_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_images" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_images" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_item" ADD CONSTRAINT "_campaign_pages_v_blocks_navigation_item_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_item" ADD CONSTRAINT "_campaign_pages_v_blocks_navigation_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_cta_text" ADD CONSTRAINT "_campaign_pages_v_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_cta_button" ADD CONSTRAINT "_campaign_pages_v_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_cta_button" ADD CONSTRAINT "_campaign_pages_v_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_cta" ADD CONSTRAINT "_campaign_pages_v_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_banner" ADD CONSTRAINT "_campaign_pages_v_blocks_navigation_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_header" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_header_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_header" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_header_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_content" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_image" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_image" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_card_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_benefit_card" ADD CONSTRAINT "_campaign_pages_v_blocks_benefit_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_image" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_image" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_content" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_promo_banner" ADD CONSTRAINT "_campaign_pages_v_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v" ADD CONSTRAINT "_campaign_pages_v_parent_id_campaign_pages_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v" ADD CONSTRAINT "_campaign_pages_v_version_background_image_id_media_id_fk" FOREIGN KEY ("version_background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v" ADD CONSTRAINT "_campaign_pages_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v" ADD CONSTRAINT "_campaign_pages_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_rels" ADD CONSTRAINT "_campaign_pages_v_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_rels" ADD CONSTRAINT "_campaign_pages_v_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card_icon" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card_icon" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_benefit_card" ADD CONSTRAINT "sandbox_pages_blocks_benefit_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_navigation_item" ADD CONSTRAINT "sandbox_pages_blocks_navigation_item_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_navigation_item" ADD CONSTRAINT "sandbox_pages_blocks_navigation_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_navigation_banner" ADD CONSTRAINT "sandbox_pages_blocks_navigation_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_header" ADD CONSTRAINT "sandbox_pages_blocks_promo_header_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_header" ADD CONSTRAINT "sandbox_pages_blocks_promo_header_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card_content" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card_image" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card_image" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_card" ADD CONSTRAINT "sandbox_pages_blocks_promo_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_content" ADD CONSTRAINT "sandbox_pages_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_banner" ADD CONSTRAINT "sandbox_pages_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_benefit_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_benefit_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_navigation_item" ADD CONSTRAINT "_sandbox_pages_v_blocks_navigation_item_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_navigation_item" ADD CONSTRAINT "_sandbox_pages_v_blocks_navigation_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_navigation_banner" ADD CONSTRAINT "_sandbox_pages_v_blocks_navigation_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_header" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_header_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_header" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_header_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_content" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_content" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_banner" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "campaign_pages_blocks_hero_headline_aud_var_order_idx" ON "campaign_pages_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_headline_aud_var_parent_id_idx" ON "campaign_pages_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_images_order_idx" ON "campaign_pages_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_images_parent_id_idx" ON "campaign_pages_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_images_image_idx" ON "campaign_pages_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "campaign_pages_blocks_hero_order_idx" ON "campaign_pages_blocks_hero" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_parent_id_idx" ON "campaign_pages_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_path_idx" ON "campaign_pages_blocks_hero" USING btree ("_path");
  CREATE INDEX "camp_info_bar_order_idx" ON "camp_info_bar" USING btree ("_order");
  CREATE INDEX "camp_info_bar_parent_id_idx" ON "camp_info_bar" USING btree ("_parent_id");
  CREATE INDEX "camp_info_bar_path_idx" ON "camp_info_bar" USING btree ("_path");
  CREATE INDEX "camp_info_bar_logo_idx" ON "camp_info_bar" USING btree ("logo_id");
  CREATE INDEX "campaign_pages_blocks_navigation_item_order_idx" ON "campaign_pages_blocks_navigation_item" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_navigation_item_parent_id_idx" ON "campaign_pages_blocks_navigation_item" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_navigation_item_path_idx" ON "campaign_pages_blocks_navigation_item" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_navigation_item_icon_idx" ON "campaign_pages_blocks_navigation_item" USING btree ("icon_id");
  CREATE INDEX "campaign_pages_blocks_cta_text_order_idx" ON "campaign_pages_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_cta_text_parent_id_idx" ON "campaign_pages_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_cta_text_path_idx" ON "campaign_pages_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_cta_button_order_idx" ON "campaign_pages_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_cta_button_parent_id_idx" ON "campaign_pages_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_cta_button_path_idx" ON "campaign_pages_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_cta_button_icon_idx" ON "campaign_pages_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "campaign_pages_blocks_cta_order_idx" ON "campaign_pages_blocks_cta" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_cta_parent_id_idx" ON "campaign_pages_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_cta_path_idx" ON "campaign_pages_blocks_cta" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_navigation_banner_order_idx" ON "campaign_pages_blocks_navigation_banner" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_navigation_banner_parent_id_idx" ON "campaign_pages_blocks_navigation_banner" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_navigation_banner_path_idx" ON "campaign_pages_blocks_navigation_banner" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_header_order_idx" ON "campaign_pages_blocks_promo_header" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_header_parent_id_idx" ON "campaign_pages_blocks_promo_header" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_header_path_idx" ON "campaign_pages_blocks_promo_header" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_header_background_image_idx" ON "campaign_pages_blocks_promo_header" USING btree ("background_image_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_content_order_idx" ON "campaign_pages_blocks_promo_card_content" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_card_content_parent_id_idx" ON "campaign_pages_blocks_promo_card_content" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_content_path_idx" ON "campaign_pages_blocks_promo_card_content" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_card_image_order_idx" ON "campaign_pages_blocks_promo_card_image" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_card_image_parent_id_idx" ON "campaign_pages_blocks_promo_card_image" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_image_path_idx" ON "campaign_pages_blocks_promo_card_image" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_card_image_image_idx" ON "campaign_pages_blocks_promo_card_image" USING btree ("image_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_order_idx" ON "campaign_pages_blocks_promo_card" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_card_parent_id_idx" ON "campaign_pages_blocks_promo_card" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_path_idx" ON "campaign_pages_blocks_promo_card" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_card_background_image_idx" ON "campaign_pages_blocks_promo_card" USING btree ("background_image_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_icon_order_idx" ON "campaign_pages_blocks_promo_card_icon" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_card_icon_parent_id_idx" ON "campaign_pages_blocks_promo_card_icon" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_card_icon_path_idx" ON "campaign_pages_blocks_promo_card_icon" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_card_icon_icon_idx" ON "campaign_pages_blocks_promo_card_icon" USING btree ("icon_id");
  CREATE INDEX "campaign_pages_blocks_benefit_card_order_idx" ON "campaign_pages_blocks_benefit_card" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_benefit_card_parent_id_idx" ON "campaign_pages_blocks_benefit_card" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_benefit_card_path_idx" ON "campaign_pages_blocks_benefit_card" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_image_order_idx" ON "campaign_pages_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_image_parent_id_idx" ON "campaign_pages_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_image_path_idx" ON "campaign_pages_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_image_image_idx" ON "campaign_pages_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "campaign_pages_blocks_promo_content_order_idx" ON "campaign_pages_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_content_parent_id_idx" ON "campaign_pages_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_content_path_idx" ON "campaign_pages_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "campaign_pages_blocks_promo_banner_order_idx" ON "campaign_pages_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_promo_banner_parent_id_idx" ON "campaign_pages_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_promo_banner_path_idx" ON "campaign_pages_blocks_promo_banner" USING btree ("_path");
  CREATE UNIQUE INDEX "campaign_pages_title_idx" ON "campaign_pages" USING btree ("title");
  CREATE INDEX "campaign_pages_background_image_idx" ON "campaign_pages" USING btree ("background_image_id");
  CREATE INDEX "campaign_pages_slug_idx" ON "campaign_pages" USING btree ("slug");
  CREATE INDEX "campaign_pages_created_by_idx" ON "campaign_pages" USING btree ("created_by_id");
  CREATE INDEX "campaign_pages_submitted_by_idx" ON "campaign_pages" USING btree ("submitted_by_id");
  CREATE INDEX "campaign_pages_updated_at_idx" ON "campaign_pages" USING btree ("updated_at");
  CREATE INDEX "campaign_pages_created_at_idx" ON "campaign_pages" USING btree ("created_at");
  CREATE INDEX "campaign_pages__status_idx" ON "campaign_pages" USING btree ("_status");
  CREATE INDEX "campaign_pages_rels_order_idx" ON "campaign_pages_rels" USING btree ("order");
  CREATE INDEX "campaign_pages_rels_parent_idx" ON "campaign_pages_rels" USING btree ("parent_id");
  CREATE INDEX "campaign_pages_rels_path_idx" ON "campaign_pages_rels" USING btree ("path");
  CREATE INDEX "campaign_pages_rels_audiences_id_idx" ON "campaign_pages_rels" USING btree ("audiences_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_headline_aud_var_order_idx" ON "_campaign_pages_v_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_headline_aud_var_parent_id_idx" ON "_campaign_pages_v_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_order_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_parent_id_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_image_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_order_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_parent_id_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_path_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_path");
  CREATE INDEX "_camp_info_bar_v_order_idx" ON "_camp_info_bar_v" USING btree ("_order");
  CREATE INDEX "_camp_info_bar_v_parent_id_idx" ON "_camp_info_bar_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_info_bar_v_path_idx" ON "_camp_info_bar_v" USING btree ("_path");
  CREATE INDEX "_camp_info_bar_v_logo_idx" ON "_camp_info_bar_v" USING btree ("logo_id");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_item_order_idx" ON "_campaign_pages_v_blocks_navigation_item" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_item_parent_id_idx" ON "_campaign_pages_v_blocks_navigation_item" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_item_path_idx" ON "_campaign_pages_v_blocks_navigation_item" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_item_icon_idx" ON "_campaign_pages_v_blocks_navigation_item" USING btree ("icon_id");
  CREATE INDEX "_campaign_pages_v_blocks_cta_text_order_idx" ON "_campaign_pages_v_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_cta_text_parent_id_idx" ON "_campaign_pages_v_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_cta_text_path_idx" ON "_campaign_pages_v_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_cta_button_order_idx" ON "_campaign_pages_v_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_cta_button_parent_id_idx" ON "_campaign_pages_v_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_cta_button_path_idx" ON "_campaign_pages_v_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_cta_button_icon_idx" ON "_campaign_pages_v_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "_campaign_pages_v_blocks_cta_order_idx" ON "_campaign_pages_v_blocks_cta" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_cta_parent_id_idx" ON "_campaign_pages_v_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_cta_path_idx" ON "_campaign_pages_v_blocks_cta" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_banner_order_idx" ON "_campaign_pages_v_blocks_navigation_banner" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_banner_parent_id_idx" ON "_campaign_pages_v_blocks_navigation_banner" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_navigation_banner_path_idx" ON "_campaign_pages_v_blocks_navigation_banner" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_header_order_idx" ON "_campaign_pages_v_blocks_promo_header" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_header_parent_id_idx" ON "_campaign_pages_v_blocks_promo_header" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_header_path_idx" ON "_campaign_pages_v_blocks_promo_header" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_header_background_image_idx" ON "_campaign_pages_v_blocks_promo_header" USING btree ("background_image_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_content_order_idx" ON "_campaign_pages_v_blocks_promo_card_content" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_content_parent_id_idx" ON "_campaign_pages_v_blocks_promo_card_content" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_content_path_idx" ON "_campaign_pages_v_blocks_promo_card_content" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_image_order_idx" ON "_campaign_pages_v_blocks_promo_card_image" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_image_parent_id_idx" ON "_campaign_pages_v_blocks_promo_card_image" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_image_path_idx" ON "_campaign_pages_v_blocks_promo_card_image" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_image_image_idx" ON "_campaign_pages_v_blocks_promo_card_image" USING btree ("image_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_order_idx" ON "_campaign_pages_v_blocks_promo_card" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_parent_id_idx" ON "_campaign_pages_v_blocks_promo_card" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_path_idx" ON "_campaign_pages_v_blocks_promo_card" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_background_image_idx" ON "_campaign_pages_v_blocks_promo_card" USING btree ("background_image_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_icon_order_idx" ON "_campaign_pages_v_blocks_promo_card_icon" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_icon_parent_id_idx" ON "_campaign_pages_v_blocks_promo_card_icon" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_icon_path_idx" ON "_campaign_pages_v_blocks_promo_card_icon" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_card_icon_icon_idx" ON "_campaign_pages_v_blocks_promo_card_icon" USING btree ("icon_id");
  CREATE INDEX "_campaign_pages_v_blocks_benefit_card_order_idx" ON "_campaign_pages_v_blocks_benefit_card" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_benefit_card_parent_id_idx" ON "_campaign_pages_v_blocks_benefit_card" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_benefit_card_path_idx" ON "_campaign_pages_v_blocks_benefit_card" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_image_order_idx" ON "_campaign_pages_v_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_image_parent_id_idx" ON "_campaign_pages_v_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_image_path_idx" ON "_campaign_pages_v_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_image_image_idx" ON "_campaign_pages_v_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_content_order_idx" ON "_campaign_pages_v_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_content_parent_id_idx" ON "_campaign_pages_v_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_content_path_idx" ON "_campaign_pages_v_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_blocks_promo_banner_order_idx" ON "_campaign_pages_v_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_promo_banner_parent_id_idx" ON "_campaign_pages_v_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_promo_banner_path_idx" ON "_campaign_pages_v_blocks_promo_banner" USING btree ("_path");
  CREATE INDEX "_campaign_pages_v_parent_idx" ON "_campaign_pages_v" USING btree ("parent_id");
  CREATE INDEX "_campaign_pages_v_version_version_title_idx" ON "_campaign_pages_v" USING btree ("version_title");
  CREATE INDEX "_campaign_pages_v_version_version_background_image_idx" ON "_campaign_pages_v" USING btree ("version_background_image_id");
  CREATE INDEX "_campaign_pages_v_version_version_slug_idx" ON "_campaign_pages_v" USING btree ("version_slug");
  CREATE INDEX "_campaign_pages_v_version_version_created_by_idx" ON "_campaign_pages_v" USING btree ("version_created_by_id");
  CREATE INDEX "_campaign_pages_v_version_version_submitted_by_idx" ON "_campaign_pages_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "_campaign_pages_v_version_version_updated_at_idx" ON "_campaign_pages_v" USING btree ("version_updated_at");
  CREATE INDEX "_campaign_pages_v_version_version_created_at_idx" ON "_campaign_pages_v" USING btree ("version_created_at");
  CREATE INDEX "_campaign_pages_v_version_version__status_idx" ON "_campaign_pages_v" USING btree ("version__status");
  CREATE INDEX "_campaign_pages_v_created_at_idx" ON "_campaign_pages_v" USING btree ("created_at");
  CREATE INDEX "_campaign_pages_v_updated_at_idx" ON "_campaign_pages_v" USING btree ("updated_at");
  CREATE INDEX "_campaign_pages_v_snapshot_idx" ON "_campaign_pages_v" USING btree ("snapshot");
  CREATE INDEX "_campaign_pages_v_published_locale_idx" ON "_campaign_pages_v" USING btree ("published_locale");
  CREATE INDEX "_campaign_pages_v_latest_idx" ON "_campaign_pages_v" USING btree ("latest");
  CREATE INDEX "_campaign_pages_v_autosave_idx" ON "_campaign_pages_v" USING btree ("autosave");
  CREATE INDEX "_campaign_pages_v_rels_order_idx" ON "_campaign_pages_v_rels" USING btree ("order");
  CREATE INDEX "_campaign_pages_v_rels_parent_idx" ON "_campaign_pages_v_rels" USING btree ("parent_id");
  CREATE INDEX "_campaign_pages_v_rels_path_idx" ON "_campaign_pages_v_rels" USING btree ("path");
  CREATE INDEX "_campaign_pages_v_rels_audiences_id_idx" ON "_campaign_pages_v_rels" USING btree ("audiences_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_icon_order_idx" ON "sandbox_pages_blocks_promo_card_icon" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_card_icon_parent_id_idx" ON "sandbox_pages_blocks_promo_card_icon" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_icon_path_idx" ON "sandbox_pages_blocks_promo_card_icon" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_card_icon_icon_idx" ON "sandbox_pages_blocks_promo_card_icon" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_benefit_card_order_idx" ON "sandbox_pages_blocks_benefit_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_benefit_card_parent_id_idx" ON "sandbox_pages_blocks_benefit_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_benefit_card_path_idx" ON "sandbox_pages_blocks_benefit_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_navigation_item_order_idx" ON "sandbox_pages_blocks_navigation_item" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_navigation_item_parent_id_idx" ON "sandbox_pages_blocks_navigation_item" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_navigation_item_path_idx" ON "sandbox_pages_blocks_navigation_item" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_navigation_item_icon_idx" ON "sandbox_pages_blocks_navigation_item" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_navigation_banner_order_idx" ON "sandbox_pages_blocks_navigation_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_navigation_banner_parent_id_idx" ON "sandbox_pages_blocks_navigation_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_navigation_banner_path_idx" ON "sandbox_pages_blocks_navigation_banner" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_header_order_idx" ON "sandbox_pages_blocks_promo_header" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_header_parent_id_idx" ON "sandbox_pages_blocks_promo_header" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_header_path_idx" ON "sandbox_pages_blocks_promo_header" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_header_background_image_idx" ON "sandbox_pages_blocks_promo_header" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_content_order_idx" ON "sandbox_pages_blocks_promo_card_content" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_card_content_parent_id_idx" ON "sandbox_pages_blocks_promo_card_content" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_content_path_idx" ON "sandbox_pages_blocks_promo_card_content" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_card_image_order_idx" ON "sandbox_pages_blocks_promo_card_image" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_card_image_parent_id_idx" ON "sandbox_pages_blocks_promo_card_image" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_image_path_idx" ON "sandbox_pages_blocks_promo_card_image" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_card_image_image_idx" ON "sandbox_pages_blocks_promo_card_image" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_order_idx" ON "sandbox_pages_blocks_promo_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_card_parent_id_idx" ON "sandbox_pages_blocks_promo_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_card_path_idx" ON "sandbox_pages_blocks_promo_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_card_background_image_idx" ON "sandbox_pages_blocks_promo_card" USING btree ("background_image_id");
  CREATE INDEX "sandbox_pages_blocks_promo_content_order_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_content_parent_id_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_content_path_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_order_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_parent_id_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_path_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_order_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_path_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_icon_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_order_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_parent_id_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_path_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_item_order_idx" ON "_sandbox_pages_v_blocks_navigation_item" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_item_parent_id_idx" ON "_sandbox_pages_v_blocks_navigation_item" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_item_path_idx" ON "_sandbox_pages_v_blocks_navigation_item" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_item_icon_idx" ON "_sandbox_pages_v_blocks_navigation_item" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_banner_order_idx" ON "_sandbox_pages_v_blocks_navigation_banner" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_banner_parent_id_idx" ON "_sandbox_pages_v_blocks_navigation_banner" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_navigation_banner_path_idx" ON "_sandbox_pages_v_blocks_navigation_banner" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_header_order_idx" ON "_sandbox_pages_v_blocks_promo_header" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_header_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_header" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_header_path_idx" ON "_sandbox_pages_v_blocks_promo_header" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_header_background_image_idx" ON "_sandbox_pages_v_blocks_promo_header" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_content_order_idx" ON "_sandbox_pages_v_blocks_promo_card_content" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_content_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_card_content" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_content_path_idx" ON "_sandbox_pages_v_blocks_promo_card_content" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_image_order_idx" ON "_sandbox_pages_v_blocks_promo_card_image" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_image_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_card_image" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_image_path_idx" ON "_sandbox_pages_v_blocks_promo_card_image" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_image_image_idx" ON "_sandbox_pages_v_blocks_promo_card_image" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_order_idx" ON "_sandbox_pages_v_blocks_promo_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_path_idx" ON "_sandbox_pages_v_blocks_promo_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_background_image_idx" ON "_sandbox_pages_v_blocks_promo_card" USING btree ("background_image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_order_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_path_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_order_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_path_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_path");
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "reviews_rels_campaign_pages_id_idx" ON "reviews_rels" USING btree ("campaign_pages_id");
  CREATE INDEX "workflows_rels_campaign_pages_id_idx" ON "workflows_rels" USING btree ("campaign_pages_id");
  CREATE INDEX "payload_locked_documents_rels_campaign_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("campaign_pages_id");
  ALTER TABLE "sandbox_pages_blocks_hero_banner" DROP COLUMN "cta_cta_type";
  ALTER TABLE "sandbox_pages_blocks_hero_banner" DROP COLUMN "cta_disabled";
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" DROP COLUMN "cta_cta_type";
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" DROP COLUMN "cta_disabled";
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec" DROP COLUMN "cta_cta_type";
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec" DROP COLUMN "cta_disabled";
  ALTER TABLE "sandbox_pages_blocks_cta_button" DROP COLUMN "cta_text";
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" DROP COLUMN "cta_disabled";
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" DROP COLUMN "cta_disabled";
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" DROP COLUMN "cta_disabled";
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" DROP COLUMN "cta_text";
  ALTER TABLE "loyalty_pages_blocks_hero_banner" DROP COLUMN "cta_cta_type";
  ALTER TABLE "loyalty_pages_blocks_hero_banner" DROP COLUMN "cta_disabled";
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" DROP COLUMN "cta_disabled";
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "marketing_pages_blocks_cobrand_card" DROP COLUMN "cta_cta_type";
  ALTER TABLE "marketing_pages_blocks_cobrand_card" DROP COLUMN "cta_disabled";
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec" DROP COLUMN "cta_cta_type";
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec" DROP COLUMN "cta_disabled";
  ALTER TABLE "marketing_pages_bottom_sheet_items" DROP COLUMN "cta_cta_type";
  ALTER TABLE "marketing_pages_bottom_sheet_items" DROP COLUMN "cta_disabled";
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas" DROP COLUMN "cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas" DROP COLUMN "disabled";
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" DROP COLUMN "cta_disabled";
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" DROP COLUMN "cta_disabled";
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" DROP COLUMN "cta_cta_type";
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" DROP COLUMN "cta_disabled";
  ALTER TABLE "reviews_rels" DROP COLUMN "camp_templates_id";
  ALTER TABLE "workflows_rels" DROP COLUMN "camp_templates_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "camp_templates_id";
  DROP TYPE "public"."enum_sandbox_pages_blocks_hero_banner_cta_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_campaign_card_ctas_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_cobrand_card_cta_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_promotion_card_ctas_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blks_mkt_section_sub_sec_cta_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_cta_group_ctas_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_disclaimer_display";
  DROP TYPE "public"."enum_sandbox_pages_blocks_disclaimer_semantic_role";
  DROP TYPE "public"."enum_sandbox_pages_blks_bnft_card_tag_placement";
  DROP TYPE "public"."enum_sandbox_pages_blks_bnft_card_body_cta_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_camp_info_bar_cta_cta_type";
  DROP TYPE "public"."enum_sandbox_pages_blks_prm_card_variant";
  DROP TYPE "public"."enum_sandbox_pages_blocks_cpn_crd_amt_currency";
  DROP TYPE "public"."enum_sandbox_pages_blks_promo_cnt_layout_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_hero_banner_cta_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_ctas_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_cobrand_card_cta_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_promotion_card_ctas_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_blks_mkt_section_sub_sec_v_cta_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_cta_group_ctas_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_display";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_disclaimer_semantic_role";
  DROP TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_tag_placement";
  DROP TYPE "public"."enum__sandbox_pages_blks_bnft_card_v_body_cta_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_camp_info_bar_cta_cta_type";
  DROP TYPE "public"."enum__sandbox_pages_blks_prm_card_v_variant";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_cpn_crd_amt_currency";
  DROP TYPE "public"."enum__sandbox_pages_blks_promo_cnt_v_layout_type";
  DROP TYPE "public"."enum_loyalty_pages_blocks_hero_banner_cta_cta_type";
  DROP TYPE "public"."enum__loyalty_pages_v_blocks_hero_banner_cta_cta_type";
  DROP TYPE "public"."enum_marketing_pages_blocks_campaign_card_ctas_cta_type";
  DROP TYPE "public"."enum_marketing_pages_blocks_promotion_card_ctas_cta_type";
  DROP TYPE "public"."enum_marketing_pages_blocks_cobrand_card_cta_cta_type";
  DROP TYPE "public"."enum_marketing_pages_blks_mkt_section_sub_sec_cta_cta_type";
  DROP TYPE "public"."enum_marketing_pages_bottom_sheet_items_cta_cta_type";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_ctas_cta_type";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_promotion_card_ctas_cta_type";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_cobrand_card_cta_cta_type";
  DROP TYPE "public"."enum__marketing_pages_blks_mkt_section_sub_sec_v_cta_cta_type";
  DROP TYPE "public"."enum__marketing_pages_v_version_bottom_sheet_items_cta_cta_type";
  DROP TYPE "public"."enum_camp_templates_blocks_hero_variant";
  DROP TYPE "public"."enum_camp_templates_blocks_camp_info_bar_cta_cta_type";
  DROP TYPE "public"."enum_camp_templates_blocks_cta_group_ctas_cta_type";
  DROP TYPE "public"."enum_camp_templates_blks_prm_card_variant";
  DROP TYPE "public"."enum_camp_templates_blks_bnft_card_tag_placement";
  DROP TYPE "public"."enum_camp_templates_blks_bnft_card_body_cta_cta_type";
  DROP TYPE "public"."enum_camp_templates_blocks_cpn_crd_amt_currency";
  DROP TYPE "public"."enum_camp_templates_blocks_disclaimer_display";
  DROP TYPE "public"."enum_camp_templates_blocks_disclaimer_semantic_role";
  DROP TYPE "public"."enum_camp_templates_blks_promo_cnt_layout_type";
  DROP TYPE "public"."enum_camp_templates_status";
  DROP TYPE "public"."enum_camp_templates_workflow_status";
  DROP TYPE "public"."enum__camp_templates_v_blocks_hero_variant";
  DROP TYPE "public"."enum__camp_templates_v_blocks_camp_info_bar_cta_cta_type";
  DROP TYPE "public"."enum__camp_templates_v_blocks_cta_group_ctas_cta_type";
  DROP TYPE "public"."enum__camp_templates_blks_prm_card_v_variant";
  DROP TYPE "public"."enum__camp_templates_blks_bnft_card_v_tag_placement";
  DROP TYPE "public"."enum__camp_templates_blks_bnft_card_v_body_cta_cta_type";
  DROP TYPE "public"."enum__camp_templates_v_blocks_cpn_crd_amt_currency";
  DROP TYPE "public"."enum__camp_templates_v_blocks_disclaimer_display";
  DROP TYPE "public"."enum__camp_templates_v_blocks_disclaimer_semantic_role";
  DROP TYPE "public"."enum__camp_templates_blks_promo_cnt_v_layout_type";
  DROP TYPE "public"."enum__camp_templates_v_version_status";
  DROP TYPE "public"."enum__camp_templates_v_version_workflow_status";
  DROP TYPE "public"."enum__camp_templates_v_published_locale";`)
}
