import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."_locales" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_page_layouts_blocks_didi_perk_card_member_levels" AS ENUM('member', 'silver', 'gold', 'platinum', 'titanium', 'ambassador');
  CREATE TYPE "public"."enum_page_layouts_blocks_didi_perk_card_primary_color" AS ENUM('purple', 'gold', 'dark', 'blue', 'teal');
  CREATE TYPE "public"."enum_page_layouts_blocks_didi_perk_card_list_list_type" AS ENUM('carousel', 'list');
  CREATE TYPE "public"."enum_page_layouts_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_member_levels" AS ENUM('member', 'silver', 'gold', 'platinum', 'titanium', 'ambassador');
  CREATE TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_primary_color" AS ENUM('purple', 'gold', 'dark', 'blue', 'teal');
  CREATE TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_list_list_type" AS ENUM('carousel', 'list');
  CREATE TYPE "public"."enum__page_layouts_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__page_layouts_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_loyalty_pages_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum_loyalty_pages_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__loyalty_pages_v_version_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum__loyalty_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__loyalty_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_marketing_pages_blocks_campaign_card_image_layout" AS ENUM('center', 'background');
  CREATE TYPE "public"."enum_marketing_pages_blocks_campaign_card_description_layout" AS ENUM('inner', 'outer');
  CREATE TYPE "public"."enum_marketing_pages_blocks_mini_card_style" AS ENUM('white', 'coral', 'green', 'blue', 'yellow');
  CREATE TYPE "public"."enum_marketing_pages_blocks_mini_card_target_type" AS ENUM('openDeeplink', 'openBottomSheet');
  CREATE TYPE "public"."enum_marketing_pages_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum_marketing_pages_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_image_layout" AS ENUM('center', 'background');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_description_layout" AS ENUM('inner', 'outer');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_mini_card_style" AS ENUM('white', 'coral', 'green', 'blue', 'yellow');
  CREATE TYPE "public"."enum__marketing_pages_v_blocks_mini_card_target_type" AS ENUM('openDeeplink', 'openBottomSheet');
  CREATE TYPE "public"."enum__marketing_pages_v_version_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum__marketing_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__marketing_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_more_choices_pages_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum_more_choices_pages_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__more_choices_pages_v_version_channel" AS ENUM('APP', 'MP', 'WEB');
  CREATE TYPE "public"."enum__more_choices_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__more_choices_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_campaign_pages_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."camp_info_bar_msg_type" AS ENUM('text', 'cta');
  CREATE TYPE "public"."enum_campaign_pages_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum_campaign_pages_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum_campaign_pages_status" AS ENUM('draft', 'published', 'archived');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_campaign_card_image_layout" AS ENUM('center', 'background');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_campaign_card_description_layout" AS ENUM('inner', 'outer');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_mini_card_style" AS ENUM('white', 'coral', 'green', 'blue', 'yellow');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_mini_card_target_type" AS ENUM('openDeeplink', 'openBottomSheet');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum_sandbox_pages_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum_sandbox_pages_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_image_layout" AS ENUM('center', 'background');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_description_layout" AS ENUM('inner', 'outer');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_mini_card_style" AS ENUM('white', 'coral', 'green', 'blue', 'yellow');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_mini_card_target_type" AS ENUM('openDeeplink', 'openBottomSheet');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum__sandbox_pages_v_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum__sandbox_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__sandbox_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_segments_criteria_dimension" AS ENUM('memberLevel', 'memberPointsRange', 'memberNightsNextLevel', 'memberDaysSinceJoining', 'geoCountry', 'geoCity', 'profileCountry', 'province');
  CREATE TYPE "public"."enum_audit_logs_type" AS ENUM('info', 'debug', 'warning', 'error', 'audit', 'security', 'unknown');
  CREATE TYPE "public"."enum_payload_jobs_log_task_slug" AS ENUM('inline', 'cleanupExpiredSandboxPages', 'cleanup-payload-auditor-log', 'schedulePublish');
  CREATE TYPE "public"."enum_payload_jobs_log_state" AS ENUM('failed', 'succeeded');
  CREATE TYPE "public"."enum_payload_jobs_task_slug" AS ENUM('inline', 'cleanupExpiredSandboxPages', 'cleanup-payload-auditor-log', 'schedulePublish');
  CREATE TABLE "users_sessions" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"created_at" timestamp(3) with time zone,
  	"expires_at" timestamp(3) with time zone NOT NULL
  );
  
  CREATE TABLE "users" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"name" varchar,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"email" varchar NOT NULL,
  	"reset_password_token" varchar,
  	"reset_password_expiration" timestamp(3) with time zone,
  	"salt" varchar,
  	"hash" varchar,
  	"login_attempts" numeric DEFAULT 0,
  	"lock_until" timestamp(3) with time zone
  );
  
  CREATE TABLE "media" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"prefix" varchar DEFAULT 'media',
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"url" varchar,
  	"thumbnail_u_r_l" varchar,
  	"filename" varchar,
  	"mime_type" varchar,
  	"filesize" numeric,
  	"width" numeric,
  	"height" numeric,
  	"focal_x" numeric,
  	"focal_y" numeric
  );
  
  CREATE TABLE "media_locales" (
  	"alt" varchar DEFAULT 'File',
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "page_layouts_blocks_rich_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"content" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "page_layouts_blocks_didi_perk_card_member_levels" (
  	"order" integer NOT NULL,
  	"parent_id" varchar NOT NULL,
  	"value" "enum_page_layouts_blocks_didi_perk_card_member_levels",
  	"id" serial PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "page_layouts_blocks_didi_perk_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"card_name" varchar,
  	"valid_days" numeric,
  	"primary_color" "enum_page_layouts_blocks_didi_perk_card_primary_color" DEFAULT 'purple',
  	"block_name" varchar
  );
  
  CREATE TABLE "page_layouts_blocks_didi_perk_card_list" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"list_type" "enum_page_layouts_blocks_didi_perk_card_list_list_type" DEFAULT 'carousel',
  	"block_name" varchar
  );
  
  CREATE TABLE "page_layouts_blocks_didi_call_to_action_button" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"url" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "page_layouts" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"slug" varchar,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_page_layouts_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "_page_layouts_v_blocks_rich_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"content" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_page_layouts_v_blocks_didi_perk_card_member_levels" (
  	"order" integer NOT NULL,
  	"parent_id" integer NOT NULL,
  	"value" "enum__page_layouts_v_blocks_didi_perk_card_member_levels",
  	"id" serial PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "_page_layouts_v_blocks_didi_perk_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"card_name" varchar,
  	"valid_days" numeric,
  	"primary_color" "enum__page_layouts_v_blocks_didi_perk_card_primary_color" DEFAULT 'purple',
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_page_layouts_v_blocks_didi_perk_card_list" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"list_type" "enum__page_layouts_v_blocks_didi_perk_card_list_list_type" DEFAULT 'carousel',
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_page_layouts_v_blocks_didi_call_to_action_button" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"url" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_page_layouts_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_title" varchar,
  	"version_slug" varchar,
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__page_layouts_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__page_layouts_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "loyalty_pages_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_hero_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"target" varchar,
  	"end_date_time" timestamp(3) with time zone,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blocks_hero_banner_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_blks_campaign_pgnav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"url" varchar,
  	"page_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blks_campaign_pgnav_item_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_blks_marketing_pgnav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"page_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_blks_marketing_pgnav_item_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_blocks_page_navigation_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "loyalty_pages_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "loyalty_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"channel" "enum_loyalty_pages_channel",
  	"background_image_id" integer,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_loyalty_pages_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "loyalty_pages_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_hero_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"target" varchar,
  	"end_date_time" timestamp(3) with time zone,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_hero_banner_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"url" varchar,
  	"page_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_blks_campaign_pgnav_item_v_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_blks_marketing_pgnav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"page_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_blks_marketing_pgnav_item_v_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_page_navigation_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_version_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_channel" "enum__loyalty_pages_v_version_channel",
  	"version_background_image_id" integer,
  	"version_slug" varchar,
  	"version_slug_lock_ind" boolean DEFAULT true,
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__loyalty_pages_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__loyalty_pages_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "_loyalty_pages_v_locales" (
  	"version_title" varchar,
  	"version_description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "marketing_pages_blocks_campaign_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_campaign_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_campaign_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"image_layout" "enum_marketing_pages_blocks_campaign_card_image_layout",
  	"description_layout" "enum_marketing_pages_blocks_campaign_card_description_layout",
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_campaign_card_locales" (
  	"title" varchar,
  	"subtitle" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_promotion_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_promotion_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_promotion_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"loyalty_strip_ind" boolean,
  	"loyalty_strip_text" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_promotion_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_hotel_card_hotel_codes" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"code" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_hotel_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_mini_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"style" "enum_marketing_pages_blocks_mini_card_style",
  	"icon_id" integer,
  	"target_type" "enum_marketing_pages_blocks_mini_card_target_type",
  	"target_value" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_mini_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_vertical_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_vertical_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_circular_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_circular_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_cobrand_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_cobrand_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blks_mkt_section_sub_sec" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_target" varchar
  );
  
  CREATE TABLE "marketing_pages_blks_mkt_section_sub_sec_locales" (
  	"title" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_blks_mkt_section" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "marketing_pages_blks_mkt_section_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "marketing_pages_bottom_sheet_items" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"cta_target" varchar
  );
  
  CREATE TABLE "marketing_pages_bottom_sheet_items_locales" (
  	"title" varchar,
  	"redeem_identifier" varchar,
  	"body" jsonb,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "marketing_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"channel" "enum_marketing_pages_channel",
  	"bottom_sheet_terms_and_condition_target" varchar,
  	"background_image_id" integer,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_marketing_pages_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "marketing_pages_locales" (
  	"title" varchar,
  	"description" varchar,
  	"bottom_sheet_title" varchar,
  	"bottom_sheet_terms_and_condition_title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "marketing_pages_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_campaign_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_campaign_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_campaign_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"image_layout" "enum__marketing_pages_v_blocks_campaign_card_image_layout",
  	"description_layout" "enum__marketing_pages_v_blocks_campaign_card_description_layout",
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_campaign_card_locales" (
  	"title" varchar,
  	"subtitle" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_promotion_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_promotion_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_promotion_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"loyalty_strip_ind" boolean,
  	"loyalty_strip_text" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_promotion_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_hotel_card_hotel_codes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_hotel_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_mini_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"style" "enum__marketing_pages_v_blocks_mini_card_style",
  	"icon_id" integer,
  	"target_type" "enum__marketing_pages_v_blocks_mini_card_target_type",
  	"target_value" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_mini_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_vertical_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_vertical_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_circular_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_circular_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_cobrand_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_cobrand_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_blks_mkt_section_sub_sec_v_locales" (
  	"title" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_blks_mkt_section_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_marketing_pages_blks_mkt_section_v_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_version_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_version_bottom_sheet_items" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"cta_target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_marketing_pages_v_version_bottom_sheet_items_locales" (
  	"title" varchar,
  	"redeem_identifier" varchar,
  	"body" jsonb,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_channel" "enum__marketing_pages_v_version_channel",
  	"version_bottom_sheet_terms_and_condition_target" varchar,
  	"version_background_image_id" integer,
  	"version_slug" varchar,
  	"version_slug_lock_ind" boolean DEFAULT true,
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__marketing_pages_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__marketing_pages_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "_marketing_pages_v_locales" (
  	"version_title" varchar,
  	"version_description" varchar,
  	"version_bottom_sheet_title" varchar,
  	"version_bottom_sheet_terms_and_condition_title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "more_choices_pages_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "more_choices_pages_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "more_choices_pages_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "more_choices_pages_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "more_choices_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"channel" "enum_more_choices_pages_channel",
  	"background_image_id" integer,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_more_choices_pages_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "more_choices_pages_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_more_choices_pages_v_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_more_choices_pages_v_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_more_choices_pages_v_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_more_choices_pages_v_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_more_choices_pages_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_channel" "enum__more_choices_pages_v_version_channel",
  	"version_background_image_id" integer,
  	"version_slug" varchar,
  	"version_slug_lock_ind" boolean DEFAULT true,
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__more_choices_pages_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__more_choices_pages_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "_more_choices_pages_v_locales" (
  	"version_title" varchar,
  	"version_description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "campaign_pages_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar NOT NULL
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
  	"variant" "enum_campaign_pages_blocks_hero_variant" NOT NULL,
  	"headline" varchar NOT NULL,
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
  	"title" varchar NOT NULL,
  	"description" jsonb,
  	"background_image_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_promo_card_content" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar NOT NULL,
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
  	"image_id" integer NOT NULL,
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
  	"title" varchar NOT NULL,
  	"description" varchar,
  	"status" "enum_campaign_pages_status" DEFAULT 'draft',
  	"start_date" timestamp(3) with time zone,
  	"end_date" timestamp(3) with time zone,
  	"background_image_id" integer,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "campaign_pages_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "sandbox_pages_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"target" varchar,
  	"end_date_time" timestamp(3) with time zone,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_banner_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_campaign_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_campaign_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_campaign_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"image_layout" "enum_sandbox_pages_blocks_campaign_card_image_layout",
  	"description_layout" "enum_sandbox_pages_blocks_campaign_card_description_layout",
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_campaign_card_locales" (
  	"title" varchar,
  	"subtitle" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_circular_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_circular_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_cobrand_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cobrand_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_hotel_card_hotel_codes" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"code" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_hotel_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_mini_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"style" "enum_sandbox_pages_blocks_mini_card_style",
  	"icon_id" integer,
  	"target_type" "enum_sandbox_pages_blocks_mini_card_target_type",
  	"target_value" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_mini_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_promotion_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promotion_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_promotion_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"loyalty_strip_ind" boolean,
  	"loyalty_strip_text" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_promotion_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_vertical_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_vertical_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blks_campaign_pgnav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"url" varchar,
  	"page_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_campaign_pgnav_item_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blks_marketing_pgnav_item" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"page_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_marketing_pgnav_item_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_page_navigation_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_mkt_section_sub_sec" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"cta_target" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_mkt_section_sub_sec_locales" (
  	"title" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blks_mkt_section" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_mkt_section_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_cta_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cta_button" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"label" varchar,
  	"url" varchar,
  	"icon_id" integer,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_images" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"variant" "enum_sandbox_pages_blocks_hero_variant",
  	"headline" varchar,
  	"sub_headline" varchar,
  	"block_name" varchar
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
  
  CREATE TABLE "sandbox_pages_blocks_promo_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"image_id" integer,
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
  
  CREATE TABLE "sandbox_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"created_by_id" integer,
  	"expires_at" timestamp(3) with time zone,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"_status" "enum_sandbox_pages_status" DEFAULT 'draft'
  );
  
  CREATE TABLE "sandbox_pages_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_merchandise_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"lane" varchar,
  	"type" varchar,
  	"msg" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_page_tracking" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"page_name" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_regular_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_regular_tag_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_points_per_night_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"points_per_night" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_auction_qualifier_tag" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"entry_points" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_banner" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"target" varchar,
  	"end_date_time" timestamp(3) with time zone,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_banner_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_campaign_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_campaign_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"image_layout" "enum__sandbox_pages_v_blocks_campaign_card_image_layout",
  	"description_layout" "enum__sandbox_pages_v_blocks_campaign_card_description_layout",
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_campaign_card_locales" (
  	"title" varchar,
  	"subtitle" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_circular_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"image_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_circular_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cobrand_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"cta_target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cobrand_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hotel_card_hotel_codes" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hotel_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_mini_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"style" "enum__sandbox_pages_v_blocks_mini_card_style",
  	"icon_id" integer,
  	"target_type" "enum__sandbox_pages_v_blocks_mini_card_target_type",
  	"target_value" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_mini_card_locales" (
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_option_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_option_card_locales" (
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promotion_card_ctas_locales" (
  	"text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promotion_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"loyalty_strip_ind" boolean,
  	"loyalty_strip_text" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_promotion_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"body" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_vertical_card" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"target" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_vertical_card_locales" (
  	"overline" varchar,
  	"title" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"url" varchar,
  	"page_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_campaign_pgnav_item_v_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_blks_marketing_pgnav_item_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"target_id" varchar,
  	"page_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_marketing_pgnav_item_v_locales" (
  	"name" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_page_navigation_bar" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"cta_target" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v_locales" (
  	"title" varchar,
  	"cta_text" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_blks_mkt_section_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"icon_id" integer,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_mkt_section_v_locales" (
  	"title" varchar,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta_text" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"text" jsonb,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta_button" (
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
  
  CREATE TABLE "_sandbox_pages_v_blocks_cta" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_footer" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_images" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"variant" "enum__sandbox_pages_v_blocks_hero_variant",
  	"headline" varchar,
  	"sub_headline" varchar,
  	"_uuid" varchar,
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
  
  CREATE TABLE "_sandbox_pages_v_blocks_promo_image" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"image_id" integer,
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
  
  CREATE TABLE "_sandbox_pages_v" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"parent_id" integer,
  	"version_title" varchar,
  	"version_created_by_id" integer,
  	"version_expires_at" timestamp(3) with time zone,
  	"version_slug" varchar,
  	"version_slug_lock_ind" boolean DEFAULT true,
  	"version_updated_at" timestamp(3) with time zone,
  	"version_created_at" timestamp(3) with time zone,
  	"version__status" "enum__sandbox_pages_v_version_status" DEFAULT 'draft',
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"snapshot" boolean,
  	"published_locale" "enum__sandbox_pages_v_published_locale",
  	"latest" boolean,
  	"autosave" boolean
  );
  
  CREATE TABLE "_sandbox_pages_v_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"segments_id" integer
  );
  
  CREATE TABLE "segments_criteria" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"dimension" "enum_segments_criteria_dimension" NOT NULL
  );
  
  CREATE TABLE "segments" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"name" varchar NOT NULL,
  	"description" varchar,
  	"active_ind" boolean DEFAULT true,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "segments_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"member_levels_id" integer,
  	"member_points_ranges_id" integer,
  	"member_nights_next_level_id" integer,
  	"member_days_since_joining_id" integer,
  	"geo_countries_id" integer,
  	"geo_cities_id" integer,
  	"profile_countries_id" integer,
  	"provinces_id" integer
  );
  
  CREATE TABLE "member_levels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"tier_weight" numeric,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "member_levels_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "member_points_ranges" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"min_points" numeric,
  	"max_points" numeric,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "member_points_ranges_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "member_nights_next_level" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"min_nights" numeric,
  	"max_nights" numeric,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "member_nights_next_level_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "member_days_since_joining" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"min_days" numeric,
  	"max_days" numeric,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "member_days_since_joining_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "geo_countries" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "geo_countries_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "geo_cities" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "geo_cities_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "profile_countries" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "profile_countries_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "provinces" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"code" varchar NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"sort_order" numeric DEFAULT 0,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "provinces_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "audit_logs" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"operation" varchar NOT NULL,
  	"on_collection" varchar NOT NULL,
  	"document_id" varchar,
  	"user_id" integer,
  	"user_agent" varchar,
  	"hook" varchar,
  	"type" "enum_audit_logs_type" DEFAULT 'info' NOT NULL,
  	"created_at" timestamp(3) with time zone NOT NULL,
  	"submitted_doc" jsonb,
  	"before_doc" jsonb,
  	"after_doc" jsonb
  );
  
  CREATE TABLE "payload_kv" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"key" varchar NOT NULL,
  	"data" jsonb NOT NULL
  );
  
  CREATE TABLE "payload_jobs_log" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"executed_at" timestamp(3) with time zone NOT NULL,
  	"completed_at" timestamp(3) with time zone NOT NULL,
  	"task_slug" "enum_payload_jobs_log_task_slug" NOT NULL,
  	"task_i_d" varchar NOT NULL,
  	"input" jsonb,
  	"output" jsonb,
  	"state" "enum_payload_jobs_log_state" NOT NULL,
  	"error" jsonb
  );
  
  CREATE TABLE "payload_jobs" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"input" jsonb,
  	"completed_at" timestamp(3) with time zone,
  	"total_tried" numeric DEFAULT 0,
  	"has_error" boolean DEFAULT false,
  	"error" jsonb,
  	"task_slug" "enum_payload_jobs_task_slug",
  	"queue" varchar DEFAULT 'default',
  	"wait_until" timestamp(3) with time zone,
  	"processing" boolean DEFAULT false,
  	"meta" jsonb,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "payload_locked_documents" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"global_slug" varchar,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "payload_locked_documents_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"users_id" integer,
  	"media_id" integer,
  	"page_layouts_id" integer,
  	"loyalty_pages_id" integer,
  	"marketing_pages_id" integer,
  	"more_choices_pages_id" integer,
  	"campaign_pages_id" integer,
  	"sandbox_pages_id" integer,
  	"segments_id" integer,
  	"member_levels_id" integer,
  	"member_points_ranges_id" integer,
  	"member_nights_next_level_id" integer,
  	"member_days_since_joining_id" integer,
  	"geo_countries_id" integer,
  	"geo_cities_id" integer,
  	"profile_countries_id" integer,
  	"provinces_id" integer,
  	"audit_logs_id" integer
  );
  
  CREATE TABLE "payload_preferences" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"key" varchar,
  	"value" jsonb,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "payload_preferences_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"users_id" integer
  );
  
  CREATE TABLE "payload_migrations" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"name" varchar,
  	"batch" numeric,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "payload_jobs_stats" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"stats" jsonb,
  	"updated_at" timestamp(3) with time zone,
  	"created_at" timestamp(3) with time zone
  );
  
  ALTER TABLE "users_sessions" ADD CONSTRAINT "users_sessions_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "media_locales" ADD CONSTRAINT "media_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."media"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "page_layouts_blocks_rich_text" ADD CONSTRAINT "page_layouts_blocks_rich_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "page_layouts_blocks_didi_perk_card_member_levels" ADD CONSTRAINT "page_layouts_blocks_didi_perk_card_member_levels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."page_layouts_blocks_didi_perk_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "page_layouts_blocks_didi_perk_card" ADD CONSTRAINT "page_layouts_blocks_didi_perk_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "page_layouts_blocks_didi_perk_card_list" ADD CONSTRAINT "page_layouts_blocks_didi_perk_card_list_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "page_layouts_blocks_didi_call_to_action_button" ADD CONSTRAINT "page_layouts_blocks_didi_call_to_action_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v_blocks_rich_text" ADD CONSTRAINT "_page_layouts_v_blocks_rich_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_page_layouts_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v_blocks_didi_perk_card_member_levels" ADD CONSTRAINT "_page_layouts_v_blocks_didi_perk_card_member_levels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_page_layouts_v_blocks_didi_perk_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v_blocks_didi_perk_card" ADD CONSTRAINT "_page_layouts_v_blocks_didi_perk_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_page_layouts_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v_blocks_didi_perk_card_list" ADD CONSTRAINT "_page_layouts_v_blocks_didi_perk_card_list_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_page_layouts_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v_blocks_didi_call_to_action_button" ADD CONSTRAINT "_page_layouts_v_blocks_didi_call_to_action_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_page_layouts_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_page_layouts_v" ADD CONSTRAINT "_page_layouts_v_parent_id_page_layouts_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."page_layouts"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_merchandise_tracking" ADD CONSTRAINT "loyalty_pages_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_page_tracking" ADD CONSTRAINT "loyalty_pages_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_regular_tag" ADD CONSTRAINT "loyalty_pages_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_regular_tag" ADD CONSTRAINT "loyalty_pages_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_regular_tag_locales" ADD CONSTRAINT "loyalty_pages_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_points_per_night_tag" ADD CONSTRAINT "loyalty_pages_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_points_per_night_tag" ADD CONSTRAINT "loyalty_pages_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "loyalty_pages_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "loyalty_pages_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_hero_banner" ADD CONSTRAINT "loyalty_pages_blocks_hero_banner_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_hero_banner" ADD CONSTRAINT "loyalty_pages_blocks_hero_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_hero_banner_locales" ADD CONSTRAINT "loyalty_pages_blocks_hero_banner_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_campaign_pgnav_item_locales" ADD CONSTRAINT "loyalty_pages_blks_campaign_pgnav_item_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blks_campaign_pgnav_item"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_marketing_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_marketing_pgnav_item_page_id_marketing_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."marketing_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_marketing_pgnav_item" ADD CONSTRAINT "loyalty_pages_blks_marketing_pgnav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blks_marketing_pgnav_item_locales" ADD CONSTRAINT "loyalty_pages_blks_marketing_pgnav_item_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blks_marketing_pgnav_item"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_page_navigation_bar" ADD CONSTRAINT "loyalty_pages_blocks_page_navigation_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_sections_seg_var" ADD CONSTRAINT "loyalty_pages_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages" ADD CONSTRAINT "loyalty_pages_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages_locales" ADD CONSTRAINT "loyalty_pages_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_rels" ADD CONSTRAINT "loyalty_pages_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_rels" ADD CONSTRAINT "loyalty_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_merchandise_tracking" ADD CONSTRAINT "_loyalty_pages_v_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_page_tracking" ADD CONSTRAINT "_loyalty_pages_v_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_regular_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_regular_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_regular_tag_locales" ADD CONSTRAINT "_loyalty_pages_v_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_loyalty_pages_v_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" ADD CONSTRAINT "_loyalty_pages_v_blocks_hero_banner_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner" ADD CONSTRAINT "_loyalty_pages_v_blocks_hero_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner_locales" ADD CONSTRAINT "_loyalty_pages_v_blocks_hero_banner_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_campaign_pgnav_item_v_locales" ADD CONSTRAINT "_loyalty_pages_blks_campaign_pgnav_item_v_locales_parent__fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_blks_campaign_pgnav_item_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_marketing_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_marketing_pgnav_item_v_page_id_marketing_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."marketing_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_marketing_pgnav_item_v" ADD CONSTRAINT "_loyalty_pages_blks_marketing_pgnav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_blks_marketing_pgnav_item_v_locales" ADD CONSTRAINT "_loyalty_pages_blks_marketing_pgnav_item_v_locales_parent_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_blks_marketing_pgnav_item_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_page_navigation_bar" ADD CONSTRAINT "_loyalty_pages_v_blocks_page_navigation_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_version_sections_seg_var" ADD CONSTRAINT "_loyalty_pages_v_version_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_parent_id_loyalty_pages_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_version_background_image_id_media_id_fk" FOREIGN KEY ("version_background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_locales" ADD CONSTRAINT "_loyalty_pages_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_rels" ADD CONSTRAINT "_loyalty_pages_v_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_rels" ADD CONSTRAINT "_loyalty_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card_ctas_locales" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_ctas_locales_parent__fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_campaign_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_merchandise_tracking" ADD CONSTRAINT "marketing_pages_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_page_tracking" ADD CONSTRAINT "marketing_pages_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_campaign_card_locales" ADD CONSTRAINT "marketing_pages_blocks_campaign_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_regular_tag" ADD CONSTRAINT "marketing_pages_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_regular_tag" ADD CONSTRAINT "marketing_pages_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_regular_tag_locales" ADD CONSTRAINT "marketing_pages_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_points_per_night_tag" ADD CONSTRAINT "marketing_pages_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_points_per_night_tag" ADD CONSTRAINT "marketing_pages_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "marketing_pages_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "marketing_pages_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas" ADD CONSTRAINT "marketing_pages_blocks_promotion_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_promotion_card_ctas_locales" ADD CONSTRAINT "marketing_pages_blocks_promotion_card_ctas_locales_parent_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_promotion_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_promotion_card" ADD CONSTRAINT "marketing_pages_blocks_promotion_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_promotion_card" ADD CONSTRAINT "marketing_pages_blocks_promotion_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_promotion_card_locales" ADD CONSTRAINT "marketing_pages_blocks_promotion_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_hotel_card_hotel_codes" ADD CONSTRAINT "marketing_pages_blocks_hotel_card_hotel_codes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_hotel_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_hotel_card" ADD CONSTRAINT "marketing_pages_blocks_hotel_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_mini_card" ADD CONSTRAINT "marketing_pages_blocks_mini_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_mini_card" ADD CONSTRAINT "marketing_pages_blocks_mini_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_mini_card_locales" ADD CONSTRAINT "marketing_pages_blocks_mini_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_mini_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_vertical_card" ADD CONSTRAINT "marketing_pages_blocks_vertical_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_vertical_card" ADD CONSTRAINT "marketing_pages_blocks_vertical_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_vertical_card_locales" ADD CONSTRAINT "marketing_pages_blocks_vertical_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_vertical_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_circular_card" ADD CONSTRAINT "marketing_pages_blocks_circular_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_circular_card" ADD CONSTRAINT "marketing_pages_blocks_circular_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_circular_card" ADD CONSTRAINT "marketing_pages_blocks_circular_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_circular_card_locales" ADD CONSTRAINT "marketing_pages_blocks_circular_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_circular_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_cobrand_card" ADD CONSTRAINT "marketing_pages_blocks_cobrand_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_cobrand_card" ADD CONSTRAINT "marketing_pages_blocks_cobrand_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_cobrand_card_locales" ADD CONSTRAINT "marketing_pages_blocks_cobrand_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_cobrand_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_option_card" ADD CONSTRAINT "marketing_pages_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_option_card" ADD CONSTRAINT "marketing_pages_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blocks_option_card_locales" ADD CONSTRAINT "marketing_pages_blocks_option_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec" ADD CONSTRAINT "marketing_pages_blks_mkt_section_sub_sec_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blks_mkt_section"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blks_mkt_section_sub_sec_locales" ADD CONSTRAINT "marketing_pages_blks_mkt_section_sub_sec_locales_parent_i_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blks_mkt_section_sub_sec"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blks_mkt_section" ADD CONSTRAINT "marketing_pages_blks_mkt_section_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_blks_mkt_section" ADD CONSTRAINT "marketing_pages_blks_mkt_section_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_blks_mkt_section_locales" ADD CONSTRAINT "marketing_pages_blks_mkt_section_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_blks_mkt_section"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_sections_seg_var" ADD CONSTRAINT "marketing_pages_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_bottom_sheet_items" ADD CONSTRAINT "marketing_pages_bottom_sheet_items_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_bottom_sheet_items" ADD CONSTRAINT "marketing_pages_bottom_sheet_items_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_bottom_sheet_items_locales" ADD CONSTRAINT "marketing_pages_bottom_sheet_items_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages_bottom_sheet_items"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages" ADD CONSTRAINT "marketing_pages_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages_locales" ADD CONSTRAINT "marketing_pages_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_rels" ADD CONSTRAINT "marketing_pages_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_rels" ADD CONSTRAINT "marketing_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_ctas_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_ctas_locales_pare_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_campaign_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_merchandise_tracking" ADD CONSTRAINT "_marketing_pages_v_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_page_tracking" ADD CONSTRAINT "_marketing_pages_v_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_campaign_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_campaign_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_regular_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_regular_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_regular_tag_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_marketing_pages_v_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas" ADD CONSTRAINT "_marketing_pages_v_blocks_promotion_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_ctas_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_promotion_card_ctas_locales_par_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_promotion_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card" ADD CONSTRAINT "_marketing_pages_v_blocks_promotion_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card" ADD CONSTRAINT "_marketing_pages_v_blocks_promotion_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_promotion_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_promotion_card_locales_parent_i_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_hotel_card_hotel_codes" ADD CONSTRAINT "_marketing_pages_v_blocks_hotel_card_hotel_codes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_hotel_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_hotel_card" ADD CONSTRAINT "_marketing_pages_v_blocks_hotel_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_mini_card" ADD CONSTRAINT "_marketing_pages_v_blocks_mini_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_mini_card" ADD CONSTRAINT "_marketing_pages_v_blocks_mini_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_mini_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_mini_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_mini_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_vertical_card" ADD CONSTRAINT "_marketing_pages_v_blocks_vertical_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_vertical_card" ADD CONSTRAINT "_marketing_pages_v_blocks_vertical_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_vertical_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_vertical_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_vertical_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_circular_card" ADD CONSTRAINT "_marketing_pages_v_blocks_circular_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_circular_card" ADD CONSTRAINT "_marketing_pages_v_blocks_circular_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_circular_card" ADD CONSTRAINT "_marketing_pages_v_blocks_circular_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_circular_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_circular_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_circular_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" ADD CONSTRAINT "_marketing_pages_v_blocks_cobrand_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card" ADD CONSTRAINT "_marketing_pages_v_blocks_cobrand_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_cobrand_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_cobrand_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_cobrand_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_option_card" ADD CONSTRAINT "_marketing_pages_v_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_option_card" ADD CONSTRAINT "_marketing_pages_v_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_blocks_option_card_locales" ADD CONSTRAINT "_marketing_pages_v_blocks_option_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" ADD CONSTRAINT "_marketing_pages_blks_mkt_section_sub_sec_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_blks_mkt_section_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_blks_mkt_section_sub_sec_v_locales" ADD CONSTRAINT "_marketing_pages_blks_mkt_section_sub_sec_v_locales_paren_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_blks_mkt_section_sub_sec_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_blks_mkt_section_v" ADD CONSTRAINT "_marketing_pages_blks_mkt_section_v_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_blks_mkt_section_v" ADD CONSTRAINT "_marketing_pages_blks_mkt_section_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_blks_mkt_section_v_locales" ADD CONSTRAINT "_marketing_pages_blks_mkt_section_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_blks_mkt_section_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_sections_seg_var" ADD CONSTRAINT "_marketing_pages_v_version_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" ADD CONSTRAINT "_marketing_pages_v_version_bottom_sheet_items_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items" ADD CONSTRAINT "_marketing_pages_v_version_bottom_sheet_items_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_bottom_sheet_items_locales" ADD CONSTRAINT "_marketing_pages_v_version_bottom_sheet_items_locales_par_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v_version_bottom_sheet_items"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_parent_id_marketing_pages_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_version_background_image_id_media_id_fk" FOREIGN KEY ("version_background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_locales" ADD CONSTRAINT "_marketing_pages_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_rels" ADD CONSTRAINT "_marketing_pages_v_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_rels" ADD CONSTRAINT "_marketing_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "more_choices_pages_blocks_merchandise_tracking" ADD CONSTRAINT "more_choices_pages_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "more_choices_pages_blocks_page_tracking" ADD CONSTRAINT "more_choices_pages_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "more_choices_pages_blocks_option_card" ADD CONSTRAINT "more_choices_pages_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages_blocks_option_card" ADD CONSTRAINT "more_choices_pages_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "more_choices_pages_blocks_option_card_locales" ADD CONSTRAINT "more_choices_pages_blocks_option_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."more_choices_pages_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "more_choices_pages" ADD CONSTRAINT "more_choices_pages_background_image_id_media_id_fk" FOREIGN KEY ("background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages_locales" ADD CONSTRAINT "more_choices_pages_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_blocks_merchandise_tracking" ADD CONSTRAINT "_more_choices_pages_v_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_more_choices_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_blocks_page_tracking" ADD CONSTRAINT "_more_choices_pages_v_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_more_choices_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_blocks_option_card" ADD CONSTRAINT "_more_choices_pages_v_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_blocks_option_card" ADD CONSTRAINT "_more_choices_pages_v_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_more_choices_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_blocks_option_card_locales" ADD CONSTRAINT "_more_choices_pages_v_blocks_option_card_locales_parent_i_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_more_choices_pages_v_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_parent_id_more_choices_pages_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_version_background_image_id_media_id_fk" FOREIGN KEY ("version_background_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v_locales" ADD CONSTRAINT "_more_choices_pages_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_more_choices_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero_headline_seg_var" ADD CONSTRAINT "campaign_pages_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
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
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_merchandise_tracking" ADD CONSTRAINT "sandbox_pages_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_page_tracking" ADD CONSTRAINT "sandbox_pages_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_regular_tag" ADD CONSTRAINT "sandbox_pages_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_regular_tag" ADD CONSTRAINT "sandbox_pages_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_regular_tag_locales" ADD CONSTRAINT "sandbox_pages_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_points_per_night_tag" ADD CONSTRAINT "sandbox_pages_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_points_per_night_tag" ADD CONSTRAINT "sandbox_pages_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "sandbox_pages_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_auction_qualifier_tag" ADD CONSTRAINT "sandbox_pages_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_banner" ADD CONSTRAINT "sandbox_pages_blocks_hero_banner_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_banner" ADD CONSTRAINT "sandbox_pages_blocks_hero_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_banner_locales" ADD CONSTRAINT "sandbox_pages_blocks_hero_banner_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card_ctas_locales" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_ctas_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_campaign_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_campaign_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_campaign_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_circular_card" ADD CONSTRAINT "sandbox_pages_blocks_circular_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_circular_card" ADD CONSTRAINT "sandbox_pages_blocks_circular_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_circular_card" ADD CONSTRAINT "sandbox_pages_blocks_circular_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_circular_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_circular_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_circular_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" ADD CONSTRAINT "sandbox_pages_blocks_cobrand_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cobrand_card" ADD CONSTRAINT "sandbox_pages_blocks_cobrand_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cobrand_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_cobrand_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_cobrand_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hotel_card_hotel_codes" ADD CONSTRAINT "sandbox_pages_blocks_hotel_card_hotel_codes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hotel_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hotel_card" ADD CONSTRAINT "sandbox_pages_blocks_hotel_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_mini_card" ADD CONSTRAINT "sandbox_pages_blocks_mini_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_mini_card" ADD CONSTRAINT "sandbox_pages_blocks_mini_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_mini_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_mini_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_mini_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_option_card" ADD CONSTRAINT "sandbox_pages_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_option_card" ADD CONSTRAINT "sandbox_pages_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_option_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_option_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas" ADD CONSTRAINT "sandbox_pages_blocks_promotion_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promotion_card_ctas_locales" ADD CONSTRAINT "sandbox_pages_blocks_promotion_card_ctas_locales_parent_i_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_promotion_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promotion_card" ADD CONSTRAINT "sandbox_pages_blocks_promotion_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promotion_card" ADD CONSTRAINT "sandbox_pages_blocks_promotion_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promotion_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_promotion_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_vertical_card" ADD CONSTRAINT "sandbox_pages_blocks_vertical_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_vertical_card" ADD CONSTRAINT "sandbox_pages_blocks_vertical_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_vertical_card_locales" ADD CONSTRAINT "sandbox_pages_blocks_vertical_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_vertical_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_campaign_pgnav_item_locales" ADD CONSTRAINT "sandbox_pages_blks_campaign_pgnav_item_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_campaign_pgnav_item"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_marketing_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_marketing_pgnav_item_page_id_marketing_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."marketing_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_marketing_pgnav_item" ADD CONSTRAINT "sandbox_pages_blks_marketing_pgnav_item_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_marketing_pgnav_item_locales" ADD CONSTRAINT "sandbox_pages_blks_marketing_pgnav_item_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_marketing_pgnav_item"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_page_navigation_bar" ADD CONSTRAINT "sandbox_pages_blocks_page_navigation_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec" ADD CONSTRAINT "sandbox_pages_blks_mkt_section_sub_sec_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_mkt_section"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_mkt_section_sub_sec_locales" ADD CONSTRAINT "sandbox_pages_blks_mkt_section_sub_sec_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_mkt_section_sub_sec"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_mkt_section" ADD CONSTRAINT "sandbox_pages_blks_mkt_section_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_mkt_section" ADD CONSTRAINT "sandbox_pages_blks_mkt_section_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_mkt_section_locales" ADD CONSTRAINT "sandbox_pages_blks_mkt_section_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blks_mkt_section"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_text" ADD CONSTRAINT "sandbox_pages_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_button" ADD CONSTRAINT "sandbox_pages_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta_button" ADD CONSTRAINT "sandbox_pages_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_cta" ADD CONSTRAINT "sandbox_pages_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_footer" ADD CONSTRAINT "sandbox_pages_blocks_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_headline_seg_var" ADD CONSTRAINT "sandbox_pages_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_images" ADD CONSTRAINT "sandbox_pages_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_images" ADD CONSTRAINT "sandbox_pages_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero" ADD CONSTRAINT "sandbox_pages_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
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
  ALTER TABLE "sandbox_pages_blocks_promo_image" ADD CONSTRAINT "sandbox_pages_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_image" ADD CONSTRAINT "sandbox_pages_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_content" ADD CONSTRAINT "sandbox_pages_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_promo_banner" ADD CONSTRAINT "sandbox_pages_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages" ADD CONSTRAINT "sandbox_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_rels" ADD CONSTRAINT "sandbox_pages_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_rels" ADD CONSTRAINT "sandbox_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_merchandise_tracking" ADD CONSTRAINT "_sandbox_pages_v_blocks_merchandise_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_page_tracking" ADD CONSTRAINT "_sandbox_pages_v_blocks_page_tracking_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_regular_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_regular_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_regular_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_regular_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_regular_tag_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_regular_tag_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_regular_tag"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_points_per_night_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_points_per_night_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_points_per_night_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_auction_qualifier_tag_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_auction_qualifier_tag" ADD CONSTRAINT "_sandbox_pages_v_blocks_auction_qualifier_tag_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_banner_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_banner_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_ctas_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_ctas_locales_parent_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_campaign_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_campaign_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_campaign_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_campaign_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_circular_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_circular_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_circular_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_circular_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_circular_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_circular_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_circular_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_circular_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_circular_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_cobrand_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_cobrand_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cobrand_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_cobrand_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_cobrand_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hotel_card_hotel_codes" ADD CONSTRAINT "_sandbox_pages_v_blocks_hotel_card_hotel_codes_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hotel_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hotel_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_hotel_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_mini_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_mini_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_mini_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_mini_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_mini_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_mini_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_mini_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_option_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_option_card_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_option_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_option_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_option_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_option_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_option_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" ADD CONSTRAINT "_sandbox_pages_v_blocks_promotion_card_ctas_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_ctas_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_promotion_card_ctas_locales_paren_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_promotion_card_ctas"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_promotion_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_promotion_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promotion_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_promotion_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_promotion_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_vertical_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_vertical_card_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_vertical_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_vertical_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_vertical_card_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_vertical_card_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_vertical_card"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_page_id_campaign_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."campaign_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_campaign_pgnav_item_v_locales" ADD CONSTRAINT "_sandbox_pages_blks_campaign_pgnav_item_v_locales_parent__fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_campaign_pgnav_item_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_marketing_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_marketing_pgnav_item_v_page_id_marketing_pages_id_fk" FOREIGN KEY ("page_id") REFERENCES "public"."marketing_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_marketing_pgnav_item_v" ADD CONSTRAINT "_sandbox_pages_blks_marketing_pgnav_item_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_marketing_pgnav_item_v_locales" ADD CONSTRAINT "_sandbox_pages_blks_marketing_pgnav_item_v_locales_parent_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_marketing_pgnav_item_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_page_navigation_bar" ADD CONSTRAINT "_sandbox_pages_v_blocks_page_navigation_bar_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" ADD CONSTRAINT "_sandbox_pages_blks_mkt_section_sub_sec_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_mkt_section_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v_locales" ADD CONSTRAINT "_sandbox_pages_blks_mkt_section_sub_sec_v_locales_parent__fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_mkt_section_sub_sec_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_v" ADD CONSTRAINT "_sandbox_pages_blks_mkt_section_v_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_v" ADD CONSTRAINT "_sandbox_pages_blks_mkt_section_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_mkt_section_v_locales" ADD CONSTRAINT "_sandbox_pages_blks_mkt_section_v_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_blks_mkt_section_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_text" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_text_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_button_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta_button" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_button_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_cta" ADD CONSTRAINT "_sandbox_pages_v_blocks_cta_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_footer" ADD CONSTRAINT "_sandbox_pages_v_blocks_footer_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_images" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_images" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_icon_icon_id_media_id_fk" FOREIGN KEY ("icon_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_card_icon" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_card_icon_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_benefit_card" ADD CONSTRAINT "_sandbox_pages_v_blocks_benefit_card_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_logo_id_media_id_fk" FOREIGN KEY ("logo_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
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
  ALTER TABLE "_sandbox_pages_v_blocks_promo_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_image_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_image" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_image_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_content" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_content_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_promo_banner" ADD CONSTRAINT "_sandbox_pages_v_blocks_promo_banner_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v" ADD CONSTRAINT "_sandbox_pages_v_parent_id_sandbox_pages_id_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v" ADD CONSTRAINT "_sandbox_pages_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_rels" ADD CONSTRAINT "_sandbox_pages_v_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_rels" ADD CONSTRAINT "_sandbox_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_criteria" ADD CONSTRAINT "segments_criteria_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_member_levels_fk" FOREIGN KEY ("member_levels_id") REFERENCES "public"."member_levels"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_member_points_ranges_fk" FOREIGN KEY ("member_points_ranges_id") REFERENCES "public"."member_points_ranges"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_member_nights_next_level_fk" FOREIGN KEY ("member_nights_next_level_id") REFERENCES "public"."member_nights_next_level"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_member_days_since_joining_fk" FOREIGN KEY ("member_days_since_joining_id") REFERENCES "public"."member_days_since_joining"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_geo_countries_fk" FOREIGN KEY ("geo_countries_id") REFERENCES "public"."geo_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_geo_cities_fk" FOREIGN KEY ("geo_cities_id") REFERENCES "public"."geo_cities"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_profile_countries_fk" FOREIGN KEY ("profile_countries_id") REFERENCES "public"."profile_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "segments_rels" ADD CONSTRAINT "segments_rels_provinces_fk" FOREIGN KEY ("provinces_id") REFERENCES "public"."provinces"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "member_levels_locales" ADD CONSTRAINT "member_levels_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."member_levels"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "member_points_ranges_locales" ADD CONSTRAINT "member_points_ranges_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."member_points_ranges"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "member_nights_next_level_locales" ADD CONSTRAINT "member_nights_next_level_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."member_nights_next_level"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "member_days_since_joining_locales" ADD CONSTRAINT "member_days_since_joining_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."member_days_since_joining"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "geo_countries_locales" ADD CONSTRAINT "geo_countries_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."geo_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "geo_cities_locales" ADD CONSTRAINT "geo_cities_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."geo_cities"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "profile_countries_locales" ADD CONSTRAINT "profile_countries_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."profile_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "provinces_locales" ADD CONSTRAINT "provinces_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."provinces"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "audit_logs" ADD CONSTRAINT "audit_logs_user_id_users_id_fk" FOREIGN KEY ("user_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "payload_jobs_log" ADD CONSTRAINT "payload_jobs_log_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."payload_jobs"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."payload_locked_documents"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_users_fk" FOREIGN KEY ("users_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_media_fk" FOREIGN KEY ("media_id") REFERENCES "public"."media"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_page_layouts_fk" FOREIGN KEY ("page_layouts_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_loyalty_pages_fk" FOREIGN KEY ("loyalty_pages_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_marketing_pages_fk" FOREIGN KEY ("marketing_pages_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_more_choices_pages_fk" FOREIGN KEY ("more_choices_pages_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_sandbox_pages_fk" FOREIGN KEY ("sandbox_pages_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_levels_fk" FOREIGN KEY ("member_levels_id") REFERENCES "public"."member_levels"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_points_ranges_fk" FOREIGN KEY ("member_points_ranges_id") REFERENCES "public"."member_points_ranges"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_nights_next_level_fk" FOREIGN KEY ("member_nights_next_level_id") REFERENCES "public"."member_nights_next_level"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_days_since_joining_fk" FOREIGN KEY ("member_days_since_joining_id") REFERENCES "public"."member_days_since_joining"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_geo_countries_fk" FOREIGN KEY ("geo_countries_id") REFERENCES "public"."geo_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_geo_cities_fk" FOREIGN KEY ("geo_cities_id") REFERENCES "public"."geo_cities"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_profile_countries_fk" FOREIGN KEY ("profile_countries_id") REFERENCES "public"."profile_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_provinces_fk" FOREIGN KEY ("provinces_id") REFERENCES "public"."provinces"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_audit_logs_fk" FOREIGN KEY ("audit_logs_id") REFERENCES "public"."audit_logs"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_preferences_rels" ADD CONSTRAINT "payload_preferences_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."payload_preferences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_preferences_rels" ADD CONSTRAINT "payload_preferences_rels_users_fk" FOREIGN KEY ("users_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "users_sessions_order_idx" ON "users_sessions" USING btree ("_order");
  CREATE INDEX "users_sessions_parent_id_idx" ON "users_sessions" USING btree ("_parent_id");
  CREATE INDEX "users_name_idx" ON "users" USING btree ("name");
  CREATE INDEX "users_updated_at_idx" ON "users" USING btree ("updated_at");
  CREATE INDEX "users_created_at_idx" ON "users" USING btree ("created_at");
  CREATE UNIQUE INDEX "users_email_idx" ON "users" USING btree ("email");
  CREATE INDEX "media_updated_at_idx" ON "media" USING btree ("updated_at");
  CREATE INDEX "media_created_at_idx" ON "media" USING btree ("created_at");
  CREATE UNIQUE INDEX "media_filename_idx" ON "media" USING btree ("filename");
  CREATE UNIQUE INDEX "media_locales_locale_parent_id_unique" ON "media_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "page_layouts_blocks_rich_text_order_idx" ON "page_layouts_blocks_rich_text" USING btree ("_order");
  CREATE INDEX "page_layouts_blocks_rich_text_parent_id_idx" ON "page_layouts_blocks_rich_text" USING btree ("_parent_id");
  CREATE INDEX "page_layouts_blocks_rich_text_path_idx" ON "page_layouts_blocks_rich_text" USING btree ("_path");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_member_levels_order_idx" ON "page_layouts_blocks_didi_perk_card_member_levels" USING btree ("order");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_member_levels_parent_idx" ON "page_layouts_blocks_didi_perk_card_member_levels" USING btree ("parent_id");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_order_idx" ON "page_layouts_blocks_didi_perk_card" USING btree ("_order");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_parent_id_idx" ON "page_layouts_blocks_didi_perk_card" USING btree ("_parent_id");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_path_idx" ON "page_layouts_blocks_didi_perk_card" USING btree ("_path");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_list_order_idx" ON "page_layouts_blocks_didi_perk_card_list" USING btree ("_order");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_list_parent_id_idx" ON "page_layouts_blocks_didi_perk_card_list" USING btree ("_parent_id");
  CREATE INDEX "page_layouts_blocks_didi_perk_card_list_path_idx" ON "page_layouts_blocks_didi_perk_card_list" USING btree ("_path");
  CREATE INDEX "page_layouts_blocks_didi_call_to_action_button_order_idx" ON "page_layouts_blocks_didi_call_to_action_button" USING btree ("_order");
  CREATE INDEX "page_layouts_blocks_didi_call_to_action_button_parent_id_idx" ON "page_layouts_blocks_didi_call_to_action_button" USING btree ("_parent_id");
  CREATE INDEX "page_layouts_blocks_didi_call_to_action_button_path_idx" ON "page_layouts_blocks_didi_call_to_action_button" USING btree ("_path");
  CREATE UNIQUE INDEX "page_layouts_slug_idx" ON "page_layouts" USING btree ("slug");
  CREATE INDEX "page_layouts_updated_at_idx" ON "page_layouts" USING btree ("updated_at");
  CREATE INDEX "page_layouts_created_at_idx" ON "page_layouts" USING btree ("created_at");
  CREATE INDEX "page_layouts__status_idx" ON "page_layouts" USING btree ("_status");
  CREATE INDEX "_page_layouts_v_blocks_rich_text_order_idx" ON "_page_layouts_v_blocks_rich_text" USING btree ("_order");
  CREATE INDEX "_page_layouts_v_blocks_rich_text_parent_id_idx" ON "_page_layouts_v_blocks_rich_text" USING btree ("_parent_id");
  CREATE INDEX "_page_layouts_v_blocks_rich_text_path_idx" ON "_page_layouts_v_blocks_rich_text" USING btree ("_path");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_member_levels_order_idx" ON "_page_layouts_v_blocks_didi_perk_card_member_levels" USING btree ("order");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_member_levels_parent_idx" ON "_page_layouts_v_blocks_didi_perk_card_member_levels" USING btree ("parent_id");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_order_idx" ON "_page_layouts_v_blocks_didi_perk_card" USING btree ("_order");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_parent_id_idx" ON "_page_layouts_v_blocks_didi_perk_card" USING btree ("_parent_id");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_path_idx" ON "_page_layouts_v_blocks_didi_perk_card" USING btree ("_path");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_list_order_idx" ON "_page_layouts_v_blocks_didi_perk_card_list" USING btree ("_order");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_list_parent_id_idx" ON "_page_layouts_v_blocks_didi_perk_card_list" USING btree ("_parent_id");
  CREATE INDEX "_page_layouts_v_blocks_didi_perk_card_list_path_idx" ON "_page_layouts_v_blocks_didi_perk_card_list" USING btree ("_path");
  CREATE INDEX "_page_layouts_v_blocks_didi_call_to_action_button_order_idx" ON "_page_layouts_v_blocks_didi_call_to_action_button" USING btree ("_order");
  CREATE INDEX "_page_layouts_v_blocks_didi_call_to_action_button_parent_id_idx" ON "_page_layouts_v_blocks_didi_call_to_action_button" USING btree ("_parent_id");
  CREATE INDEX "_page_layouts_v_blocks_didi_call_to_action_button_path_idx" ON "_page_layouts_v_blocks_didi_call_to_action_button" USING btree ("_path");
  CREATE INDEX "_page_layouts_v_parent_idx" ON "_page_layouts_v" USING btree ("parent_id");
  CREATE INDEX "_page_layouts_v_version_version_slug_idx" ON "_page_layouts_v" USING btree ("version_slug");
  CREATE INDEX "_page_layouts_v_version_version_updated_at_idx" ON "_page_layouts_v" USING btree ("version_updated_at");
  CREATE INDEX "_page_layouts_v_version_version_created_at_idx" ON "_page_layouts_v" USING btree ("version_created_at");
  CREATE INDEX "_page_layouts_v_version_version__status_idx" ON "_page_layouts_v" USING btree ("version__status");
  CREATE INDEX "_page_layouts_v_created_at_idx" ON "_page_layouts_v" USING btree ("created_at");
  CREATE INDEX "_page_layouts_v_updated_at_idx" ON "_page_layouts_v" USING btree ("updated_at");
  CREATE INDEX "_page_layouts_v_snapshot_idx" ON "_page_layouts_v" USING btree ("snapshot");
  CREATE INDEX "_page_layouts_v_published_locale_idx" ON "_page_layouts_v" USING btree ("published_locale");
  CREATE INDEX "_page_layouts_v_latest_idx" ON "_page_layouts_v" USING btree ("latest");
  CREATE INDEX "_page_layouts_v_autosave_idx" ON "_page_layouts_v" USING btree ("autosave");
  CREATE INDEX "loyalty_pages_blocks_merchandise_tracking_order_idx" ON "loyalty_pages_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_merchandise_tracking_parent_id_idx" ON "loyalty_pages_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_merchandise_tracking_path_idx" ON "loyalty_pages_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_page_tracking_order_idx" ON "loyalty_pages_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_page_tracking_parent_id_idx" ON "loyalty_pages_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_page_tracking_path_idx" ON "loyalty_pages_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_regular_tag_order_idx" ON "loyalty_pages_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_regular_tag_parent_id_idx" ON "loyalty_pages_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_regular_tag_path_idx" ON "loyalty_pages_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_regular_tag_icon_idx" ON "loyalty_pages_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "loyalty_pages_blocks_regular_tag_locales_locale_parent_id_un" ON "loyalty_pages_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "loyalty_pages_blocks_points_per_night_tag_order_idx" ON "loyalty_pages_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_points_per_night_tag_parent_id_idx" ON "loyalty_pages_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_points_per_night_tag_path_idx" ON "loyalty_pages_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_points_per_night_tag_icon_idx" ON "loyalty_pages_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "loyalty_pages_blocks_auction_qualifier_tag_order_idx" ON "loyalty_pages_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_auction_qualifier_tag_parent_id_idx" ON "loyalty_pages_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_auction_qualifier_tag_path_idx" ON "loyalty_pages_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_auction_qualifier_tag_icon_idx" ON "loyalty_pages_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "loyalty_pages_blocks_hero_banner_order_idx" ON "loyalty_pages_blocks_hero_banner" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_hero_banner_parent_id_idx" ON "loyalty_pages_blocks_hero_banner" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_hero_banner_path_idx" ON "loyalty_pages_blocks_hero_banner" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blocks_hero_banner_image_idx" ON "loyalty_pages_blocks_hero_banner" USING btree ("image_id");
  CREATE UNIQUE INDEX "loyalty_pages_blocks_hero_banner_locales_locale_parent_id_un" ON "loyalty_pages_blocks_hero_banner_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "loyalty_pages_blks_campaign_pgnav_item_order_idx" ON "loyalty_pages_blks_campaign_pgnav_item" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blks_campaign_pgnav_item_parent_id_idx" ON "loyalty_pages_blks_campaign_pgnav_item" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blks_campaign_pgnav_item_path_idx" ON "loyalty_pages_blks_campaign_pgnav_item" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blks_campaign_pgnav_item_page_idx" ON "loyalty_pages_blks_campaign_pgnav_item" USING btree ("page_id");
  CREATE UNIQUE INDEX "loyalty_pages_blks_campaign_pgnav_item_locales_locale_parent" ON "loyalty_pages_blks_campaign_pgnav_item_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "loyalty_pages_blks_marketing_pgnav_item_order_idx" ON "loyalty_pages_blks_marketing_pgnav_item" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blks_marketing_pgnav_item_parent_id_idx" ON "loyalty_pages_blks_marketing_pgnav_item" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blks_marketing_pgnav_item_path_idx" ON "loyalty_pages_blks_marketing_pgnav_item" USING btree ("_path");
  CREATE INDEX "loyalty_pages_blks_marketing_pgnav_item_page_idx" ON "loyalty_pages_blks_marketing_pgnav_item" USING btree ("page_id");
  CREATE UNIQUE INDEX "loyalty_pages_blks_marketing_pgnav_item_locales_locale_paren" ON "loyalty_pages_blks_marketing_pgnav_item_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "loyalty_pages_blocks_page_navigation_bar_order_idx" ON "loyalty_pages_blocks_page_navigation_bar" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_page_navigation_bar_parent_id_idx" ON "loyalty_pages_blocks_page_navigation_bar" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_blocks_page_navigation_bar_path_idx" ON "loyalty_pages_blocks_page_navigation_bar" USING btree ("_path");
  CREATE INDEX "loyalty_pages_sections_seg_var_order_idx" ON "loyalty_pages_sections_seg_var" USING btree ("_order");
  CREATE INDEX "loyalty_pages_sections_seg_var_parent_id_idx" ON "loyalty_pages_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "loyalty_pages_background_image_idx" ON "loyalty_pages" USING btree ("background_image_id");
  CREATE INDEX "loyalty_pages_slug_idx" ON "loyalty_pages" USING btree ("slug");
  CREATE INDEX "loyalty_pages_updated_at_idx" ON "loyalty_pages" USING btree ("updated_at");
  CREATE INDEX "loyalty_pages_created_at_idx" ON "loyalty_pages" USING btree ("created_at");
  CREATE INDEX "loyalty_pages__status_idx" ON "loyalty_pages" USING btree ("_status");
  CREATE UNIQUE INDEX "loyalty_pages_locales_locale_parent_id_unique" ON "loyalty_pages_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "loyalty_pages_rels_order_idx" ON "loyalty_pages_rels" USING btree ("order");
  CREATE INDEX "loyalty_pages_rels_parent_idx" ON "loyalty_pages_rels" USING btree ("parent_id");
  CREATE INDEX "loyalty_pages_rels_path_idx" ON "loyalty_pages_rels" USING btree ("path");
  CREATE INDEX "loyalty_pages_rels_segments_id_idx" ON "loyalty_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_loyalty_pages_v_blocks_merchandise_tracking_order_idx" ON "_loyalty_pages_v_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_merchandise_tracking_parent_id_idx" ON "_loyalty_pages_v_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_merchandise_tracking_path_idx" ON "_loyalty_pages_v_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_page_tracking_order_idx" ON "_loyalty_pages_v_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_page_tracking_parent_id_idx" ON "_loyalty_pages_v_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_page_tracking_path_idx" ON "_loyalty_pages_v_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_regular_tag_order_idx" ON "_loyalty_pages_v_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_regular_tag_parent_id_idx" ON "_loyalty_pages_v_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_regular_tag_path_idx" ON "_loyalty_pages_v_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_regular_tag_icon_idx" ON "_loyalty_pages_v_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_loyalty_pages_v_blocks_regular_tag_locales_locale_parent_id" ON "_loyalty_pages_v_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_points_per_night_tag_order_idx" ON "_loyalty_pages_v_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_points_per_night_tag_parent_id_idx" ON "_loyalty_pages_v_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_points_per_night_tag_path_idx" ON "_loyalty_pages_v_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_points_per_night_tag_icon_idx" ON "_loyalty_pages_v_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "_loyalty_pages_v_blocks_auction_qualifier_tag_order_idx" ON "_loyalty_pages_v_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_auction_qualifier_tag_parent_id_idx" ON "_loyalty_pages_v_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_auction_qualifier_tag_path_idx" ON "_loyalty_pages_v_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_auction_qualifier_tag_icon_idx" ON "_loyalty_pages_v_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_order_idx" ON "_loyalty_pages_v_blocks_hero_banner" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_parent_id_idx" ON "_loyalty_pages_v_blocks_hero_banner" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_path_idx" ON "_loyalty_pages_v_blocks_hero_banner" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_image_idx" ON "_loyalty_pages_v_blocks_hero_banner" USING btree ("image_id");
  CREATE UNIQUE INDEX "_loyalty_pages_v_blocks_hero_banner_locales_locale_parent_id" ON "_loyalty_pages_v_blocks_hero_banner_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_blks_campaign_pgnav_item_v_order_idx" ON "_loyalty_pages_blks_campaign_pgnav_item_v" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_blks_campaign_pgnav_item_v_parent_id_idx" ON "_loyalty_pages_blks_campaign_pgnav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_blks_campaign_pgnav_item_v_path_idx" ON "_loyalty_pages_blks_campaign_pgnav_item_v" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_blks_campaign_pgnav_item_v_page_idx" ON "_loyalty_pages_blks_campaign_pgnav_item_v" USING btree ("page_id");
  CREATE UNIQUE INDEX "_loyalty_pages_blks_campaign_pgnav_item_v_locales_locale_par" ON "_loyalty_pages_blks_campaign_pgnav_item_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_blks_marketing_pgnav_item_v_order_idx" ON "_loyalty_pages_blks_marketing_pgnav_item_v" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_blks_marketing_pgnav_item_v_parent_id_idx" ON "_loyalty_pages_blks_marketing_pgnav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_blks_marketing_pgnav_item_v_path_idx" ON "_loyalty_pages_blks_marketing_pgnav_item_v" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_blks_marketing_pgnav_item_v_page_idx" ON "_loyalty_pages_blks_marketing_pgnav_item_v" USING btree ("page_id");
  CREATE UNIQUE INDEX "_loyalty_pages_blks_marketing_pgnav_item_v_locales_locale_pa" ON "_loyalty_pages_blks_marketing_pgnav_item_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_page_navigation_bar_order_idx" ON "_loyalty_pages_v_blocks_page_navigation_bar" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_page_navigation_bar_parent_id_idx" ON "_loyalty_pages_v_blocks_page_navigation_bar" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_page_navigation_bar_path_idx" ON "_loyalty_pages_v_blocks_page_navigation_bar" USING btree ("_path");
  CREATE INDEX "_loyalty_pages_v_version_sections_seg_var_order_idx" ON "_loyalty_pages_v_version_sections_seg_var" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_version_sections_seg_var_parent_id_idx" ON "_loyalty_pages_v_version_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_parent_idx" ON "_loyalty_pages_v" USING btree ("parent_id");
  CREATE INDEX "_loyalty_pages_v_version_version_background_image_idx" ON "_loyalty_pages_v" USING btree ("version_background_image_id");
  CREATE INDEX "_loyalty_pages_v_version_version_slug_idx" ON "_loyalty_pages_v" USING btree ("version_slug");
  CREATE INDEX "_loyalty_pages_v_version_version_updated_at_idx" ON "_loyalty_pages_v" USING btree ("version_updated_at");
  CREATE INDEX "_loyalty_pages_v_version_version_created_at_idx" ON "_loyalty_pages_v" USING btree ("version_created_at");
  CREATE INDEX "_loyalty_pages_v_version_version__status_idx" ON "_loyalty_pages_v" USING btree ("version__status");
  CREATE INDEX "_loyalty_pages_v_created_at_idx" ON "_loyalty_pages_v" USING btree ("created_at");
  CREATE INDEX "_loyalty_pages_v_updated_at_idx" ON "_loyalty_pages_v" USING btree ("updated_at");
  CREATE INDEX "_loyalty_pages_v_snapshot_idx" ON "_loyalty_pages_v" USING btree ("snapshot");
  CREATE INDEX "_loyalty_pages_v_published_locale_idx" ON "_loyalty_pages_v" USING btree ("published_locale");
  CREATE INDEX "_loyalty_pages_v_latest_idx" ON "_loyalty_pages_v" USING btree ("latest");
  CREATE INDEX "_loyalty_pages_v_autosave_idx" ON "_loyalty_pages_v" USING btree ("autosave");
  CREATE UNIQUE INDEX "_loyalty_pages_v_locales_locale_parent_id_unique" ON "_loyalty_pages_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_v_rels_order_idx" ON "_loyalty_pages_v_rels" USING btree ("order");
  CREATE INDEX "_loyalty_pages_v_rels_parent_idx" ON "_loyalty_pages_v_rels" USING btree ("parent_id");
  CREATE INDEX "_loyalty_pages_v_rels_path_idx" ON "_loyalty_pages_v_rels" USING btree ("path");
  CREATE INDEX "_loyalty_pages_v_rels_segments_id_idx" ON "_loyalty_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "marketing_pages_blocks_campaign_card_ctas_order_idx" ON "marketing_pages_blocks_campaign_card_ctas" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_campaign_card_ctas_parent_id_idx" ON "marketing_pages_blocks_campaign_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_campaign_card_ctas_locales_locale_par" ON "marketing_pages_blocks_campaign_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_merchandise_tracking_order_idx" ON "marketing_pages_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_merchandise_tracking_parent_id_idx" ON "marketing_pages_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_merchandise_tracking_path_idx" ON "marketing_pages_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_page_tracking_order_idx" ON "marketing_pages_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_page_tracking_parent_id_idx" ON "marketing_pages_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_page_tracking_path_idx" ON "marketing_pages_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_campaign_card_order_idx" ON "marketing_pages_blocks_campaign_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_campaign_card_parent_id_idx" ON "marketing_pages_blocks_campaign_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_campaign_card_path_idx" ON "marketing_pages_blocks_campaign_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_campaign_card_icon_idx" ON "marketing_pages_blocks_campaign_card" USING btree ("icon_id");
  CREATE INDEX "marketing_pages_blocks_campaign_card_image_idx" ON "marketing_pages_blocks_campaign_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_campaign_card_locales_locale_parent_i" ON "marketing_pages_blocks_campaign_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_regular_tag_order_idx" ON "marketing_pages_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_regular_tag_parent_id_idx" ON "marketing_pages_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_regular_tag_path_idx" ON "marketing_pages_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_regular_tag_icon_idx" ON "marketing_pages_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_regular_tag_locales_locale_parent_id_" ON "marketing_pages_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_points_per_night_tag_order_idx" ON "marketing_pages_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_points_per_night_tag_parent_id_idx" ON "marketing_pages_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_points_per_night_tag_path_idx" ON "marketing_pages_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_points_per_night_tag_icon_idx" ON "marketing_pages_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "marketing_pages_blocks_auction_qualifier_tag_order_idx" ON "marketing_pages_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_auction_qualifier_tag_parent_id_idx" ON "marketing_pages_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_auction_qualifier_tag_path_idx" ON "marketing_pages_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_auction_qualifier_tag_icon_idx" ON "marketing_pages_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "marketing_pages_blocks_promotion_card_ctas_order_idx" ON "marketing_pages_blocks_promotion_card_ctas" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_promotion_card_ctas_parent_id_idx" ON "marketing_pages_blocks_promotion_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_promotion_card_ctas_locales_locale_pa" ON "marketing_pages_blocks_promotion_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_promotion_card_order_idx" ON "marketing_pages_blocks_promotion_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_promotion_card_parent_id_idx" ON "marketing_pages_blocks_promotion_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_promotion_card_path_idx" ON "marketing_pages_blocks_promotion_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_promotion_card_image_idx" ON "marketing_pages_blocks_promotion_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_promotion_card_locales_locale_parent_" ON "marketing_pages_blocks_promotion_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_hotel_card_hotel_codes_order_idx" ON "marketing_pages_blocks_hotel_card_hotel_codes" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_hotel_card_hotel_codes_parent_id_idx" ON "marketing_pages_blocks_hotel_card_hotel_codes" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_hotel_card_order_idx" ON "marketing_pages_blocks_hotel_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_hotel_card_parent_id_idx" ON "marketing_pages_blocks_hotel_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_hotel_card_path_idx" ON "marketing_pages_blocks_hotel_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_mini_card_order_idx" ON "marketing_pages_blocks_mini_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_mini_card_parent_id_idx" ON "marketing_pages_blocks_mini_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_mini_card_path_idx" ON "marketing_pages_blocks_mini_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_mini_card_icon_idx" ON "marketing_pages_blocks_mini_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_mini_card_locales_locale_parent_id_un" ON "marketing_pages_blocks_mini_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_vertical_card_order_idx" ON "marketing_pages_blocks_vertical_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_vertical_card_parent_id_idx" ON "marketing_pages_blocks_vertical_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_vertical_card_path_idx" ON "marketing_pages_blocks_vertical_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_vertical_card_image_idx" ON "marketing_pages_blocks_vertical_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_vertical_card_locales_locale_parent_i" ON "marketing_pages_blocks_vertical_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_circular_card_order_idx" ON "marketing_pages_blocks_circular_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_circular_card_parent_id_idx" ON "marketing_pages_blocks_circular_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_circular_card_path_idx" ON "marketing_pages_blocks_circular_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_circular_card_icon_idx" ON "marketing_pages_blocks_circular_card" USING btree ("icon_id");
  CREATE INDEX "marketing_pages_blocks_circular_card_image_idx" ON "marketing_pages_blocks_circular_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_circular_card_locales_locale_parent_i" ON "marketing_pages_blocks_circular_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_cobrand_card_order_idx" ON "marketing_pages_blocks_cobrand_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_cobrand_card_parent_id_idx" ON "marketing_pages_blocks_cobrand_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_cobrand_card_path_idx" ON "marketing_pages_blocks_cobrand_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_cobrand_card_image_idx" ON "marketing_pages_blocks_cobrand_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_cobrand_card_locales_locale_parent_id" ON "marketing_pages_blocks_cobrand_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blocks_option_card_order_idx" ON "marketing_pages_blocks_option_card" USING btree ("_order");
  CREATE INDEX "marketing_pages_blocks_option_card_parent_id_idx" ON "marketing_pages_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blocks_option_card_path_idx" ON "marketing_pages_blocks_option_card" USING btree ("_path");
  CREATE INDEX "marketing_pages_blocks_option_card_icon_idx" ON "marketing_pages_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "marketing_pages_blocks_option_card_locales_locale_parent_id_" ON "marketing_pages_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blks_mkt_section_sub_sec_order_idx" ON "marketing_pages_blks_mkt_section_sub_sec" USING btree ("_order");
  CREATE INDEX "marketing_pages_blks_mkt_section_sub_sec_parent_id_idx" ON "marketing_pages_blks_mkt_section_sub_sec" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "marketing_pages_blks_mkt_section_sub_sec_locales_locale_pare" ON "marketing_pages_blks_mkt_section_sub_sec_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_blks_mkt_section_order_idx" ON "marketing_pages_blks_mkt_section" USING btree ("_order");
  CREATE INDEX "marketing_pages_blks_mkt_section_parent_id_idx" ON "marketing_pages_blks_mkt_section" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_blks_mkt_section_path_idx" ON "marketing_pages_blks_mkt_section" USING btree ("_path");
  CREATE INDEX "marketing_pages_blks_mkt_section_icon_idx" ON "marketing_pages_blks_mkt_section" USING btree ("icon_id");
  CREATE UNIQUE INDEX "marketing_pages_blks_mkt_section_locales_locale_parent_id_un" ON "marketing_pages_blks_mkt_section_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_sections_seg_var_order_idx" ON "marketing_pages_sections_seg_var" USING btree ("_order");
  CREATE INDEX "marketing_pages_sections_seg_var_parent_id_idx" ON "marketing_pages_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_bottom_sheet_items_order_idx" ON "marketing_pages_bottom_sheet_items" USING btree ("_order");
  CREATE INDEX "marketing_pages_bottom_sheet_items_parent_id_idx" ON "marketing_pages_bottom_sheet_items" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_bottom_sheet_items_icon_idx" ON "marketing_pages_bottom_sheet_items" USING btree ("icon_id");
  CREATE UNIQUE INDEX "marketing_pages_bottom_sheet_items_locales_locale_parent_id_" ON "marketing_pages_bottom_sheet_items_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_background_image_idx" ON "marketing_pages" USING btree ("background_image_id");
  CREATE INDEX "marketing_pages_slug_idx" ON "marketing_pages" USING btree ("slug");
  CREATE INDEX "marketing_pages_updated_at_idx" ON "marketing_pages" USING btree ("updated_at");
  CREATE INDEX "marketing_pages_created_at_idx" ON "marketing_pages" USING btree ("created_at");
  CREATE INDEX "marketing_pages__status_idx" ON "marketing_pages" USING btree ("_status");
  CREATE UNIQUE INDEX "marketing_pages_locales_locale_parent_id_unique" ON "marketing_pages_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "marketing_pages_rels_order_idx" ON "marketing_pages_rels" USING btree ("order");
  CREATE INDEX "marketing_pages_rels_parent_idx" ON "marketing_pages_rels" USING btree ("parent_id");
  CREATE INDEX "marketing_pages_rels_path_idx" ON "marketing_pages_rels" USING btree ("path");
  CREATE INDEX "marketing_pages_rels_segments_id_idx" ON "marketing_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_ctas_order_idx" ON "_marketing_pages_v_blocks_campaign_card_ctas" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_ctas_parent_id_idx" ON "_marketing_pages_v_blocks_campaign_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_campaign_card_ctas_locales_locale_" ON "_marketing_pages_v_blocks_campaign_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_merchandise_tracking_order_idx" ON "_marketing_pages_v_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_merchandise_tracking_parent_id_idx" ON "_marketing_pages_v_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_merchandise_tracking_path_idx" ON "_marketing_pages_v_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_page_tracking_order_idx" ON "_marketing_pages_v_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_page_tracking_parent_id_idx" ON "_marketing_pages_v_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_page_tracking_path_idx" ON "_marketing_pages_v_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_order_idx" ON "_marketing_pages_v_blocks_campaign_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_parent_id_idx" ON "_marketing_pages_v_blocks_campaign_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_path_idx" ON "_marketing_pages_v_blocks_campaign_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_icon_idx" ON "_marketing_pages_v_blocks_campaign_card" USING btree ("icon_id");
  CREATE INDEX "_marketing_pages_v_blocks_campaign_card_image_idx" ON "_marketing_pages_v_blocks_campaign_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_campaign_card_locales_locale_paren" ON "_marketing_pages_v_blocks_campaign_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_regular_tag_order_idx" ON "_marketing_pages_v_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_regular_tag_parent_id_idx" ON "_marketing_pages_v_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_regular_tag_path_idx" ON "_marketing_pages_v_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_regular_tag_icon_idx" ON "_marketing_pages_v_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_regular_tag_locales_locale_parent_" ON "_marketing_pages_v_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_points_per_night_tag_order_idx" ON "_marketing_pages_v_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_points_per_night_tag_parent_id_idx" ON "_marketing_pages_v_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_points_per_night_tag_path_idx" ON "_marketing_pages_v_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_points_per_night_tag_icon_idx" ON "_marketing_pages_v_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "_marketing_pages_v_blocks_auction_qualifier_tag_order_idx" ON "_marketing_pages_v_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_auction_qualifier_tag_parent_id_idx" ON "_marketing_pages_v_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_auction_qualifier_tag_path_idx" ON "_marketing_pages_v_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_auction_qualifier_tag_icon_idx" ON "_marketing_pages_v_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_ctas_order_idx" ON "_marketing_pages_v_blocks_promotion_card_ctas" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_ctas_parent_id_idx" ON "_marketing_pages_v_blocks_promotion_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_promotion_card_ctas_locales_locale" ON "_marketing_pages_v_blocks_promotion_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_order_idx" ON "_marketing_pages_v_blocks_promotion_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_parent_id_idx" ON "_marketing_pages_v_blocks_promotion_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_path_idx" ON "_marketing_pages_v_blocks_promotion_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_promotion_card_image_idx" ON "_marketing_pages_v_blocks_promotion_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_promotion_card_locales_locale_pare" ON "_marketing_pages_v_blocks_promotion_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_hotel_card_hotel_codes_order_idx" ON "_marketing_pages_v_blocks_hotel_card_hotel_codes" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_hotel_card_hotel_codes_parent_id_idx" ON "_marketing_pages_v_blocks_hotel_card_hotel_codes" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_hotel_card_order_idx" ON "_marketing_pages_v_blocks_hotel_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_hotel_card_parent_id_idx" ON "_marketing_pages_v_blocks_hotel_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_hotel_card_path_idx" ON "_marketing_pages_v_blocks_hotel_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_mini_card_order_idx" ON "_marketing_pages_v_blocks_mini_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_mini_card_parent_id_idx" ON "_marketing_pages_v_blocks_mini_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_mini_card_path_idx" ON "_marketing_pages_v_blocks_mini_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_mini_card_icon_idx" ON "_marketing_pages_v_blocks_mini_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_mini_card_locales_locale_parent_id" ON "_marketing_pages_v_blocks_mini_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_vertical_card_order_idx" ON "_marketing_pages_v_blocks_vertical_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_vertical_card_parent_id_idx" ON "_marketing_pages_v_blocks_vertical_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_vertical_card_path_idx" ON "_marketing_pages_v_blocks_vertical_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_vertical_card_image_idx" ON "_marketing_pages_v_blocks_vertical_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_vertical_card_locales_locale_paren" ON "_marketing_pages_v_blocks_vertical_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_circular_card_order_idx" ON "_marketing_pages_v_blocks_circular_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_circular_card_parent_id_idx" ON "_marketing_pages_v_blocks_circular_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_circular_card_path_idx" ON "_marketing_pages_v_blocks_circular_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_circular_card_icon_idx" ON "_marketing_pages_v_blocks_circular_card" USING btree ("icon_id");
  CREATE INDEX "_marketing_pages_v_blocks_circular_card_image_idx" ON "_marketing_pages_v_blocks_circular_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_circular_card_locales_locale_paren" ON "_marketing_pages_v_blocks_circular_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_cobrand_card_order_idx" ON "_marketing_pages_v_blocks_cobrand_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_cobrand_card_parent_id_idx" ON "_marketing_pages_v_blocks_cobrand_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_cobrand_card_path_idx" ON "_marketing_pages_v_blocks_cobrand_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_cobrand_card_image_idx" ON "_marketing_pages_v_blocks_cobrand_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_cobrand_card_locales_locale_parent" ON "_marketing_pages_v_blocks_cobrand_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_option_card_order_idx" ON "_marketing_pages_v_blocks_option_card" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_blocks_option_card_parent_id_idx" ON "_marketing_pages_v_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_blocks_option_card_path_idx" ON "_marketing_pages_v_blocks_option_card" USING btree ("_path");
  CREATE INDEX "_marketing_pages_v_blocks_option_card_icon_idx" ON "_marketing_pages_v_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_blocks_option_card_locales_locale_parent_" ON "_marketing_pages_v_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_blks_mkt_section_sub_sec_v_order_idx" ON "_marketing_pages_blks_mkt_section_sub_sec_v" USING btree ("_order");
  CREATE INDEX "_marketing_pages_blks_mkt_section_sub_sec_v_parent_id_idx" ON "_marketing_pages_blks_mkt_section_sub_sec_v" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_marketing_pages_blks_mkt_section_sub_sec_v_locales_locale_p" ON "_marketing_pages_blks_mkt_section_sub_sec_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_blks_mkt_section_v_order_idx" ON "_marketing_pages_blks_mkt_section_v" USING btree ("_order");
  CREATE INDEX "_marketing_pages_blks_mkt_section_v_parent_id_idx" ON "_marketing_pages_blks_mkt_section_v" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_blks_mkt_section_v_path_idx" ON "_marketing_pages_blks_mkt_section_v" USING btree ("_path");
  CREATE INDEX "_marketing_pages_blks_mkt_section_v_icon_idx" ON "_marketing_pages_blks_mkt_section_v" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_marketing_pages_blks_mkt_section_v_locales_locale_parent_id" ON "_marketing_pages_blks_mkt_section_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_version_sections_seg_var_order_idx" ON "_marketing_pages_v_version_sections_seg_var" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_version_sections_seg_var_parent_id_idx" ON "_marketing_pages_v_version_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_version_bottom_sheet_items_order_idx" ON "_marketing_pages_v_version_bottom_sheet_items" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_version_bottom_sheet_items_parent_id_idx" ON "_marketing_pages_v_version_bottom_sheet_items" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_version_bottom_sheet_items_icon_idx" ON "_marketing_pages_v_version_bottom_sheet_items" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_marketing_pages_v_version_bottom_sheet_items_locales_locale" ON "_marketing_pages_v_version_bottom_sheet_items_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_parent_idx" ON "_marketing_pages_v" USING btree ("parent_id");
  CREATE INDEX "_marketing_pages_v_version_version_background_image_idx" ON "_marketing_pages_v" USING btree ("version_background_image_id");
  CREATE INDEX "_marketing_pages_v_version_version_slug_idx" ON "_marketing_pages_v" USING btree ("version_slug");
  CREATE INDEX "_marketing_pages_v_version_version_updated_at_idx" ON "_marketing_pages_v" USING btree ("version_updated_at");
  CREATE INDEX "_marketing_pages_v_version_version_created_at_idx" ON "_marketing_pages_v" USING btree ("version_created_at");
  CREATE INDEX "_marketing_pages_v_version_version__status_idx" ON "_marketing_pages_v" USING btree ("version__status");
  CREATE INDEX "_marketing_pages_v_created_at_idx" ON "_marketing_pages_v" USING btree ("created_at");
  CREATE INDEX "_marketing_pages_v_updated_at_idx" ON "_marketing_pages_v" USING btree ("updated_at");
  CREATE INDEX "_marketing_pages_v_snapshot_idx" ON "_marketing_pages_v" USING btree ("snapshot");
  CREATE INDEX "_marketing_pages_v_published_locale_idx" ON "_marketing_pages_v" USING btree ("published_locale");
  CREATE INDEX "_marketing_pages_v_latest_idx" ON "_marketing_pages_v" USING btree ("latest");
  CREATE INDEX "_marketing_pages_v_autosave_idx" ON "_marketing_pages_v" USING btree ("autosave");
  CREATE UNIQUE INDEX "_marketing_pages_v_locales_locale_parent_id_unique" ON "_marketing_pages_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_marketing_pages_v_rels_order_idx" ON "_marketing_pages_v_rels" USING btree ("order");
  CREATE INDEX "_marketing_pages_v_rels_parent_idx" ON "_marketing_pages_v_rels" USING btree ("parent_id");
  CREATE INDEX "_marketing_pages_v_rels_path_idx" ON "_marketing_pages_v_rels" USING btree ("path");
  CREATE INDEX "_marketing_pages_v_rels_segments_id_idx" ON "_marketing_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "more_choices_pages_blocks_merchandise_tracking_order_idx" ON "more_choices_pages_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "more_choices_pages_blocks_merchandise_tracking_parent_id_idx" ON "more_choices_pages_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "more_choices_pages_blocks_merchandise_tracking_path_idx" ON "more_choices_pages_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "more_choices_pages_blocks_page_tracking_order_idx" ON "more_choices_pages_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "more_choices_pages_blocks_page_tracking_parent_id_idx" ON "more_choices_pages_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "more_choices_pages_blocks_page_tracking_path_idx" ON "more_choices_pages_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "more_choices_pages_blocks_option_card_order_idx" ON "more_choices_pages_blocks_option_card" USING btree ("_order");
  CREATE INDEX "more_choices_pages_blocks_option_card_parent_id_idx" ON "more_choices_pages_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "more_choices_pages_blocks_option_card_path_idx" ON "more_choices_pages_blocks_option_card" USING btree ("_path");
  CREATE INDEX "more_choices_pages_blocks_option_card_icon_idx" ON "more_choices_pages_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "more_choices_pages_blocks_option_card_locales_locale_parent_" ON "more_choices_pages_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "more_choices_pages_background_image_idx" ON "more_choices_pages" USING btree ("background_image_id");
  CREATE INDEX "more_choices_pages_slug_idx" ON "more_choices_pages" USING btree ("slug");
  CREATE INDEX "more_choices_pages_updated_at_idx" ON "more_choices_pages" USING btree ("updated_at");
  CREATE INDEX "more_choices_pages_created_at_idx" ON "more_choices_pages" USING btree ("created_at");
  CREATE INDEX "more_choices_pages__status_idx" ON "more_choices_pages" USING btree ("_status");
  CREATE UNIQUE INDEX "more_choices_pages_locales_locale_parent_id_unique" ON "more_choices_pages_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_more_choices_pages_v_blocks_merchandise_tracking_order_idx" ON "_more_choices_pages_v_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "_more_choices_pages_v_blocks_merchandise_tracking_parent_id_idx" ON "_more_choices_pages_v_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "_more_choices_pages_v_blocks_merchandise_tracking_path_idx" ON "_more_choices_pages_v_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "_more_choices_pages_v_blocks_page_tracking_order_idx" ON "_more_choices_pages_v_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "_more_choices_pages_v_blocks_page_tracking_parent_id_idx" ON "_more_choices_pages_v_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "_more_choices_pages_v_blocks_page_tracking_path_idx" ON "_more_choices_pages_v_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "_more_choices_pages_v_blocks_option_card_order_idx" ON "_more_choices_pages_v_blocks_option_card" USING btree ("_order");
  CREATE INDEX "_more_choices_pages_v_blocks_option_card_parent_id_idx" ON "_more_choices_pages_v_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "_more_choices_pages_v_blocks_option_card_path_idx" ON "_more_choices_pages_v_blocks_option_card" USING btree ("_path");
  CREATE INDEX "_more_choices_pages_v_blocks_option_card_icon_idx" ON "_more_choices_pages_v_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_more_choices_pages_v_blocks_option_card_locales_locale_pare" ON "_more_choices_pages_v_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_more_choices_pages_v_parent_idx" ON "_more_choices_pages_v" USING btree ("parent_id");
  CREATE INDEX "_more_choices_pages_v_version_version_background_image_idx" ON "_more_choices_pages_v" USING btree ("version_background_image_id");
  CREATE INDEX "_more_choices_pages_v_version_version_slug_idx" ON "_more_choices_pages_v" USING btree ("version_slug");
  CREATE INDEX "_more_choices_pages_v_version_version_updated_at_idx" ON "_more_choices_pages_v" USING btree ("version_updated_at");
  CREATE INDEX "_more_choices_pages_v_version_version_created_at_idx" ON "_more_choices_pages_v" USING btree ("version_created_at");
  CREATE INDEX "_more_choices_pages_v_version_version__status_idx" ON "_more_choices_pages_v" USING btree ("version__status");
  CREATE INDEX "_more_choices_pages_v_created_at_idx" ON "_more_choices_pages_v" USING btree ("created_at");
  CREATE INDEX "_more_choices_pages_v_updated_at_idx" ON "_more_choices_pages_v" USING btree ("updated_at");
  CREATE INDEX "_more_choices_pages_v_snapshot_idx" ON "_more_choices_pages_v" USING btree ("snapshot");
  CREATE INDEX "_more_choices_pages_v_published_locale_idx" ON "_more_choices_pages_v" USING btree ("published_locale");
  CREATE INDEX "_more_choices_pages_v_latest_idx" ON "_more_choices_pages_v" USING btree ("latest");
  CREATE INDEX "_more_choices_pages_v_autosave_idx" ON "_more_choices_pages_v" USING btree ("autosave");
  CREATE UNIQUE INDEX "_more_choices_pages_v_locales_locale_parent_id_unique" ON "_more_choices_pages_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_headline_seg_var_order_idx" ON "campaign_pages_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_headline_seg_var_parent_id_idx" ON "campaign_pages_blocks_hero_headline_seg_var" USING btree ("_parent_id");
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
  CREATE INDEX "campaign_pages_updated_at_idx" ON "campaign_pages" USING btree ("updated_at");
  CREATE INDEX "campaign_pages_created_at_idx" ON "campaign_pages" USING btree ("created_at");
  CREATE INDEX "campaign_pages_rels_order_idx" ON "campaign_pages_rels" USING btree ("order");
  CREATE INDEX "campaign_pages_rels_parent_idx" ON "campaign_pages_rels" USING btree ("parent_id");
  CREATE INDEX "campaign_pages_rels_path_idx" ON "campaign_pages_rels" USING btree ("path");
  CREATE INDEX "campaign_pages_rels_segments_id_idx" ON "campaign_pages_rels" USING btree ("segments_id");
  CREATE INDEX "sandbox_pages_blocks_merchandise_tracking_order_idx" ON "sandbox_pages_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_merchandise_tracking_parent_id_idx" ON "sandbox_pages_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_merchandise_tracking_path_idx" ON "sandbox_pages_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_page_tracking_order_idx" ON "sandbox_pages_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_page_tracking_parent_id_idx" ON "sandbox_pages_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_page_tracking_path_idx" ON "sandbox_pages_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_regular_tag_order_idx" ON "sandbox_pages_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_regular_tag_parent_id_idx" ON "sandbox_pages_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_regular_tag_path_idx" ON "sandbox_pages_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_regular_tag_icon_idx" ON "sandbox_pages_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_regular_tag_locales_locale_parent_id_un" ON "sandbox_pages_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_points_per_night_tag_order_idx" ON "sandbox_pages_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_points_per_night_tag_parent_id_idx" ON "sandbox_pages_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_points_per_night_tag_path_idx" ON "sandbox_pages_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_points_per_night_tag_icon_idx" ON "sandbox_pages_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_auction_qualifier_tag_order_idx" ON "sandbox_pages_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_auction_qualifier_tag_parent_id_idx" ON "sandbox_pages_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_auction_qualifier_tag_path_idx" ON "sandbox_pages_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_auction_qualifier_tag_icon_idx" ON "sandbox_pages_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_order_idx" ON "sandbox_pages_blocks_hero_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_parent_id_idx" ON "sandbox_pages_blocks_hero_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_path_idx" ON "sandbox_pages_blocks_hero_banner" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_image_idx" ON "sandbox_pages_blocks_hero_banner" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_hero_banner_locales_locale_parent_id_un" ON "sandbox_pages_blocks_hero_banner_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_ctas_order_idx" ON "sandbox_pages_blocks_campaign_card_ctas" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_ctas_parent_id_idx" ON "sandbox_pages_blocks_campaign_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_campaign_card_ctas_locales_locale_paren" ON "sandbox_pages_blocks_campaign_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_order_idx" ON "sandbox_pages_blocks_campaign_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_parent_id_idx" ON "sandbox_pages_blocks_campaign_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_path_idx" ON "sandbox_pages_blocks_campaign_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_icon_idx" ON "sandbox_pages_blocks_campaign_card" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_campaign_card_image_idx" ON "sandbox_pages_blocks_campaign_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_campaign_card_locales_locale_parent_id_" ON "sandbox_pages_blocks_campaign_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_circular_card_order_idx" ON "sandbox_pages_blocks_circular_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_circular_card_parent_id_idx" ON "sandbox_pages_blocks_circular_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_circular_card_path_idx" ON "sandbox_pages_blocks_circular_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_circular_card_icon_idx" ON "sandbox_pages_blocks_circular_card" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_circular_card_image_idx" ON "sandbox_pages_blocks_circular_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_circular_card_locales_locale_parent_id_" ON "sandbox_pages_blocks_circular_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cobrand_card_order_idx" ON "sandbox_pages_blocks_cobrand_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cobrand_card_parent_id_idx" ON "sandbox_pages_blocks_cobrand_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cobrand_card_path_idx" ON "sandbox_pages_blocks_cobrand_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cobrand_card_image_idx" ON "sandbox_pages_blocks_cobrand_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_cobrand_card_locales_locale_parent_id_u" ON "sandbox_pages_blocks_cobrand_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hotel_card_hotel_codes_order_idx" ON "sandbox_pages_blocks_hotel_card_hotel_codes" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hotel_card_hotel_codes_parent_id_idx" ON "sandbox_pages_blocks_hotel_card_hotel_codes" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hotel_card_order_idx" ON "sandbox_pages_blocks_hotel_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hotel_card_parent_id_idx" ON "sandbox_pages_blocks_hotel_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hotel_card_path_idx" ON "sandbox_pages_blocks_hotel_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_mini_card_order_idx" ON "sandbox_pages_blocks_mini_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_mini_card_parent_id_idx" ON "sandbox_pages_blocks_mini_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_mini_card_path_idx" ON "sandbox_pages_blocks_mini_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_mini_card_icon_idx" ON "sandbox_pages_blocks_mini_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_mini_card_locales_locale_parent_id_uniq" ON "sandbox_pages_blocks_mini_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_option_card_order_idx" ON "sandbox_pages_blocks_option_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_option_card_parent_id_idx" ON "sandbox_pages_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_option_card_path_idx" ON "sandbox_pages_blocks_option_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_option_card_icon_idx" ON "sandbox_pages_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_option_card_locales_locale_parent_id_un" ON "sandbox_pages_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_ctas_order_idx" ON "sandbox_pages_blocks_promotion_card_ctas" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_ctas_parent_id_idx" ON "sandbox_pages_blocks_promotion_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_promotion_card_ctas_locales_locale_pare" ON "sandbox_pages_blocks_promotion_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_order_idx" ON "sandbox_pages_blocks_promotion_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_parent_id_idx" ON "sandbox_pages_blocks_promotion_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_path_idx" ON "sandbox_pages_blocks_promotion_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promotion_card_image_idx" ON "sandbox_pages_blocks_promotion_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_promotion_card_locales_locale_parent_id" ON "sandbox_pages_blocks_promotion_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_vertical_card_order_idx" ON "sandbox_pages_blocks_vertical_card" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_vertical_card_parent_id_idx" ON "sandbox_pages_blocks_vertical_card" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_vertical_card_path_idx" ON "sandbox_pages_blocks_vertical_card" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_vertical_card_image_idx" ON "sandbox_pages_blocks_vertical_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_vertical_card_locales_locale_parent_id_" ON "sandbox_pages_blocks_vertical_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blks_campaign_pgnav_item_order_idx" ON "sandbox_pages_blks_campaign_pgnav_item" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_campaign_pgnav_item_parent_id_idx" ON "sandbox_pages_blks_campaign_pgnav_item" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_campaign_pgnav_item_path_idx" ON "sandbox_pages_blks_campaign_pgnav_item" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_campaign_pgnav_item_page_idx" ON "sandbox_pages_blks_campaign_pgnav_item" USING btree ("page_id");
  CREATE UNIQUE INDEX "sandbox_pages_blks_campaign_pgnav_item_locales_locale_parent" ON "sandbox_pages_blks_campaign_pgnav_item_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blks_marketing_pgnav_item_order_idx" ON "sandbox_pages_blks_marketing_pgnav_item" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_marketing_pgnav_item_parent_id_idx" ON "sandbox_pages_blks_marketing_pgnav_item" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_marketing_pgnav_item_path_idx" ON "sandbox_pages_blks_marketing_pgnav_item" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_marketing_pgnav_item_page_idx" ON "sandbox_pages_blks_marketing_pgnav_item" USING btree ("page_id");
  CREATE UNIQUE INDEX "sandbox_pages_blks_marketing_pgnav_item_locales_locale_paren" ON "sandbox_pages_blks_marketing_pgnav_item_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_page_navigation_bar_order_idx" ON "sandbox_pages_blocks_page_navigation_bar" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_page_navigation_bar_parent_id_idx" ON "sandbox_pages_blocks_page_navigation_bar" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_page_navigation_bar_path_idx" ON "sandbox_pages_blocks_page_navigation_bar" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_mkt_section_sub_sec_order_idx" ON "sandbox_pages_blks_mkt_section_sub_sec" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_mkt_section_sub_sec_parent_id_idx" ON "sandbox_pages_blks_mkt_section_sub_sec" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "sandbox_pages_blks_mkt_section_sub_sec_locales_locale_parent" ON "sandbox_pages_blks_mkt_section_sub_sec_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blks_mkt_section_order_idx" ON "sandbox_pages_blks_mkt_section" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_mkt_section_parent_id_idx" ON "sandbox_pages_blks_mkt_section" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_mkt_section_path_idx" ON "sandbox_pages_blks_mkt_section" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blks_mkt_section_icon_idx" ON "sandbox_pages_blks_mkt_section" USING btree ("icon_id");
  CREATE UNIQUE INDEX "sandbox_pages_blks_mkt_section_locales_locale_parent_id_uniq" ON "sandbox_pages_blks_mkt_section_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_text_order_idx" ON "sandbox_pages_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cta_text_parent_id_idx" ON "sandbox_pages_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_text_path_idx" ON "sandbox_pages_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cta_button_order_idx" ON "sandbox_pages_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cta_button_parent_id_idx" ON "sandbox_pages_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_button_path_idx" ON "sandbox_pages_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_cta_button_icon_idx" ON "sandbox_pages_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "sandbox_pages_blocks_cta_order_idx" ON "sandbox_pages_blocks_cta" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_cta_parent_id_idx" ON "sandbox_pages_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_cta_path_idx" ON "sandbox_pages_blocks_cta" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_footer_order_idx" ON "sandbox_pages_blocks_footer" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_footer_parent_id_idx" ON "sandbox_pages_blocks_footer" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_footer_path_idx" ON "sandbox_pages_blocks_footer" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_seg_var_order_idx" ON "sandbox_pages_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_seg_var_parent_id_idx" ON "sandbox_pages_blocks_hero_headline_seg_var" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_images_order_idx" ON "sandbox_pages_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_images_parent_id_idx" ON "sandbox_pages_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_images_image_idx" ON "sandbox_pages_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blocks_hero_order_idx" ON "sandbox_pages_blocks_hero" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_parent_id_idx" ON "sandbox_pages_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_path_idx" ON "sandbox_pages_blocks_hero" USING btree ("_path");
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
  CREATE INDEX "sandbox_pages_blocks_promo_image_order_idx" ON "sandbox_pages_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_image_parent_id_idx" ON "sandbox_pages_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_image_path_idx" ON "sandbox_pages_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_image_image_idx" ON "sandbox_pages_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "sandbox_pages_blocks_promo_content_order_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_content_parent_id_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_content_path_idx" ON "sandbox_pages_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_order_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_parent_id_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_promo_banner_path_idx" ON "sandbox_pages_blocks_promo_banner" USING btree ("_path");
  CREATE INDEX "sandbox_pages_created_by_idx" ON "sandbox_pages" USING btree ("created_by_id");
  CREATE INDEX "sandbox_pages_slug_idx" ON "sandbox_pages" USING btree ("slug");
  CREATE INDEX "sandbox_pages_updated_at_idx" ON "sandbox_pages" USING btree ("updated_at");
  CREATE INDEX "sandbox_pages_created_at_idx" ON "sandbox_pages" USING btree ("created_at");
  CREATE INDEX "sandbox_pages__status_idx" ON "sandbox_pages" USING btree ("_status");
  CREATE INDEX "sandbox_pages_rels_order_idx" ON "sandbox_pages_rels" USING btree ("order");
  CREATE INDEX "sandbox_pages_rels_parent_idx" ON "sandbox_pages_rels" USING btree ("parent_id");
  CREATE INDEX "sandbox_pages_rels_path_idx" ON "sandbox_pages_rels" USING btree ("path");
  CREATE INDEX "sandbox_pages_rels_segments_id_idx" ON "sandbox_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_sandbox_pages_v_blocks_merchandise_tracking_order_idx" ON "_sandbox_pages_v_blocks_merchandise_tracking" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_merchandise_tracking_parent_id_idx" ON "_sandbox_pages_v_blocks_merchandise_tracking" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_merchandise_tracking_path_idx" ON "_sandbox_pages_v_blocks_merchandise_tracking" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_page_tracking_order_idx" ON "_sandbox_pages_v_blocks_page_tracking" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_page_tracking_parent_id_idx" ON "_sandbox_pages_v_blocks_page_tracking" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_page_tracking_path_idx" ON "_sandbox_pages_v_blocks_page_tracking" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_regular_tag_order_idx" ON "_sandbox_pages_v_blocks_regular_tag" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_regular_tag_parent_id_idx" ON "_sandbox_pages_v_blocks_regular_tag" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_regular_tag_path_idx" ON "_sandbox_pages_v_blocks_regular_tag" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_regular_tag_icon_idx" ON "_sandbox_pages_v_blocks_regular_tag" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_regular_tag_locales_locale_parent_id" ON "_sandbox_pages_v_blocks_regular_tag_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_points_per_night_tag_order_idx" ON "_sandbox_pages_v_blocks_points_per_night_tag" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_points_per_night_tag_parent_id_idx" ON "_sandbox_pages_v_blocks_points_per_night_tag" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_points_per_night_tag_path_idx" ON "_sandbox_pages_v_blocks_points_per_night_tag" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_points_per_night_tag_icon_idx" ON "_sandbox_pages_v_blocks_points_per_night_tag" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_auction_qualifier_tag_order_idx" ON "_sandbox_pages_v_blocks_auction_qualifier_tag" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_auction_qualifier_tag_parent_id_idx" ON "_sandbox_pages_v_blocks_auction_qualifier_tag" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_auction_qualifier_tag_path_idx" ON "_sandbox_pages_v_blocks_auction_qualifier_tag" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_auction_qualifier_tag_icon_idx" ON "_sandbox_pages_v_blocks_auction_qualifier_tag" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_order_idx" ON "_sandbox_pages_v_blocks_hero_banner" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_banner" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_path_idx" ON "_sandbox_pages_v_blocks_hero_banner" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_image_idx" ON "_sandbox_pages_v_blocks_hero_banner" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_hero_banner_locales_locale_parent_id" ON "_sandbox_pages_v_blocks_hero_banner_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_ctas_order_idx" ON "_sandbox_pages_v_blocks_campaign_card_ctas" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_ctas_parent_id_idx" ON "_sandbox_pages_v_blocks_campaign_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_campaign_card_ctas_locales_locale_pa" ON "_sandbox_pages_v_blocks_campaign_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_order_idx" ON "_sandbox_pages_v_blocks_campaign_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_parent_id_idx" ON "_sandbox_pages_v_blocks_campaign_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_path_idx" ON "_sandbox_pages_v_blocks_campaign_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_icon_idx" ON "_sandbox_pages_v_blocks_campaign_card" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_campaign_card_image_idx" ON "_sandbox_pages_v_blocks_campaign_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_campaign_card_locales_locale_parent_" ON "_sandbox_pages_v_blocks_campaign_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_circular_card_order_idx" ON "_sandbox_pages_v_blocks_circular_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_circular_card_parent_id_idx" ON "_sandbox_pages_v_blocks_circular_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_circular_card_path_idx" ON "_sandbox_pages_v_blocks_circular_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_circular_card_icon_idx" ON "_sandbox_pages_v_blocks_circular_card" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_circular_card_image_idx" ON "_sandbox_pages_v_blocks_circular_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_circular_card_locales_locale_parent_" ON "_sandbox_pages_v_blocks_circular_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cobrand_card_order_idx" ON "_sandbox_pages_v_blocks_cobrand_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cobrand_card_parent_id_idx" ON "_sandbox_pages_v_blocks_cobrand_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cobrand_card_path_idx" ON "_sandbox_pages_v_blocks_cobrand_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cobrand_card_image_idx" ON "_sandbox_pages_v_blocks_cobrand_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_cobrand_card_locales_locale_parent_i" ON "_sandbox_pages_v_blocks_cobrand_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hotel_card_hotel_codes_order_idx" ON "_sandbox_pages_v_blocks_hotel_card_hotel_codes" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hotel_card_hotel_codes_parent_id_idx" ON "_sandbox_pages_v_blocks_hotel_card_hotel_codes" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hotel_card_order_idx" ON "_sandbox_pages_v_blocks_hotel_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hotel_card_parent_id_idx" ON "_sandbox_pages_v_blocks_hotel_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hotel_card_path_idx" ON "_sandbox_pages_v_blocks_hotel_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_mini_card_order_idx" ON "_sandbox_pages_v_blocks_mini_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_mini_card_parent_id_idx" ON "_sandbox_pages_v_blocks_mini_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_mini_card_path_idx" ON "_sandbox_pages_v_blocks_mini_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_mini_card_icon_idx" ON "_sandbox_pages_v_blocks_mini_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_mini_card_locales_locale_parent_id_u" ON "_sandbox_pages_v_blocks_mini_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_option_card_order_idx" ON "_sandbox_pages_v_blocks_option_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_option_card_parent_id_idx" ON "_sandbox_pages_v_blocks_option_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_option_card_path_idx" ON "_sandbox_pages_v_blocks_option_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_option_card_icon_idx" ON "_sandbox_pages_v_blocks_option_card" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_option_card_locales_locale_parent_id" ON "_sandbox_pages_v_blocks_option_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_ctas_order_idx" ON "_sandbox_pages_v_blocks_promotion_card_ctas" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_ctas_parent_id_idx" ON "_sandbox_pages_v_blocks_promotion_card_ctas" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_promotion_card_ctas_locales_locale_p" ON "_sandbox_pages_v_blocks_promotion_card_ctas_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_order_idx" ON "_sandbox_pages_v_blocks_promotion_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_parent_id_idx" ON "_sandbox_pages_v_blocks_promotion_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_path_idx" ON "_sandbox_pages_v_blocks_promotion_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promotion_card_image_idx" ON "_sandbox_pages_v_blocks_promotion_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_promotion_card_locales_locale_parent" ON "_sandbox_pages_v_blocks_promotion_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_vertical_card_order_idx" ON "_sandbox_pages_v_blocks_vertical_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_vertical_card_parent_id_idx" ON "_sandbox_pages_v_blocks_vertical_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_vertical_card_path_idx" ON "_sandbox_pages_v_blocks_vertical_card" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_vertical_card_image_idx" ON "_sandbox_pages_v_blocks_vertical_card" USING btree ("image_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_vertical_card_locales_locale_parent_" ON "_sandbox_pages_v_blocks_vertical_card_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_blks_campaign_pgnav_item_v_order_idx" ON "_sandbox_pages_blks_campaign_pgnav_item_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_campaign_pgnav_item_v_parent_id_idx" ON "_sandbox_pages_blks_campaign_pgnav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_campaign_pgnav_item_v_path_idx" ON "_sandbox_pages_blks_campaign_pgnav_item_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_campaign_pgnav_item_v_page_idx" ON "_sandbox_pages_blks_campaign_pgnav_item_v" USING btree ("page_id");
  CREATE UNIQUE INDEX "_sandbox_pages_blks_campaign_pgnav_item_v_locales_locale_par" ON "_sandbox_pages_blks_campaign_pgnav_item_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_blks_marketing_pgnav_item_v_order_idx" ON "_sandbox_pages_blks_marketing_pgnav_item_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_marketing_pgnav_item_v_parent_id_idx" ON "_sandbox_pages_blks_marketing_pgnav_item_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_marketing_pgnav_item_v_path_idx" ON "_sandbox_pages_blks_marketing_pgnav_item_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_marketing_pgnav_item_v_page_idx" ON "_sandbox_pages_blks_marketing_pgnav_item_v" USING btree ("page_id");
  CREATE UNIQUE INDEX "_sandbox_pages_blks_marketing_pgnav_item_v_locales_locale_pa" ON "_sandbox_pages_blks_marketing_pgnav_item_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_page_navigation_bar_order_idx" ON "_sandbox_pages_v_blocks_page_navigation_bar" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_page_navigation_bar_parent_id_idx" ON "_sandbox_pages_v_blocks_page_navigation_bar" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_page_navigation_bar_path_idx" ON "_sandbox_pages_v_blocks_page_navigation_bar" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_sub_sec_v_order_idx" ON "_sandbox_pages_blks_mkt_section_sub_sec_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_sub_sec_v_parent_id_idx" ON "_sandbox_pages_blks_mkt_section_sub_sec_v" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_sandbox_pages_blks_mkt_section_sub_sec_v_locales_locale_par" ON "_sandbox_pages_blks_mkt_section_sub_sec_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_v_order_idx" ON "_sandbox_pages_blks_mkt_section_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_v_parent_id_idx" ON "_sandbox_pages_blks_mkt_section_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_v_path_idx" ON "_sandbox_pages_blks_mkt_section_v" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_blks_mkt_section_v_icon_idx" ON "_sandbox_pages_blks_mkt_section_v" USING btree ("icon_id");
  CREATE UNIQUE INDEX "_sandbox_pages_blks_mkt_section_v_locales_locale_parent_id_u" ON "_sandbox_pages_blks_mkt_section_v_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_text_order_idx" ON "_sandbox_pages_v_blocks_cta_text" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_text_parent_id_idx" ON "_sandbox_pages_v_blocks_cta_text" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_text_path_idx" ON "_sandbox_pages_v_blocks_cta_text" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_button_order_idx" ON "_sandbox_pages_v_blocks_cta_button" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_button_parent_id_idx" ON "_sandbox_pages_v_blocks_cta_button" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_button_path_idx" ON "_sandbox_pages_v_blocks_cta_button" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_button_icon_idx" ON "_sandbox_pages_v_blocks_cta_button" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_order_idx" ON "_sandbox_pages_v_blocks_cta" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_parent_id_idx" ON "_sandbox_pages_v_blocks_cta" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_cta_path_idx" ON "_sandbox_pages_v_blocks_cta" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_order_idx" ON "_sandbox_pages_v_blocks_footer" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_parent_id_idx" ON "_sandbox_pages_v_blocks_footer" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_footer_path_idx" ON "_sandbox_pages_v_blocks_footer" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_seg_var_order_idx" ON "_sandbox_pages_v_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_seg_var_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_headline_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_images_order_idx" ON "_sandbox_pages_v_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_images_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_images_image_idx" ON "_sandbox_pages_v_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_order_idx" ON "_sandbox_pages_v_blocks_hero" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_parent_id_idx" ON "_sandbox_pages_v_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_path_idx" ON "_sandbox_pages_v_blocks_hero" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_order_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_path_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_card_icon_icon_idx" ON "_sandbox_pages_v_blocks_promo_card_icon" USING btree ("icon_id");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_order_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_parent_id_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_benefit_card_path_idx" ON "_sandbox_pages_v_blocks_benefit_card" USING btree ("_path");
  CREATE INDEX "_camp_info_bar_v_order_idx" ON "_camp_info_bar_v" USING btree ("_order");
  CREATE INDEX "_camp_info_bar_v_parent_id_idx" ON "_camp_info_bar_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_info_bar_v_path_idx" ON "_camp_info_bar_v" USING btree ("_path");
  CREATE INDEX "_camp_info_bar_v_logo_idx" ON "_camp_info_bar_v" USING btree ("logo_id");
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
  CREATE INDEX "_sandbox_pages_v_blocks_promo_image_order_idx" ON "_sandbox_pages_v_blocks_promo_image" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_image_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_image" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_image_path_idx" ON "_sandbox_pages_v_blocks_promo_image" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_image_image_idx" ON "_sandbox_pages_v_blocks_promo_image" USING btree ("image_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_order_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_content_path_idx" ON "_sandbox_pages_v_blocks_promo_content" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_order_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_parent_id_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_promo_banner_path_idx" ON "_sandbox_pages_v_blocks_promo_banner" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_parent_idx" ON "_sandbox_pages_v" USING btree ("parent_id");
  CREATE INDEX "_sandbox_pages_v_version_version_created_by_idx" ON "_sandbox_pages_v" USING btree ("version_created_by_id");
  CREATE INDEX "_sandbox_pages_v_version_version_slug_idx" ON "_sandbox_pages_v" USING btree ("version_slug");
  CREATE INDEX "_sandbox_pages_v_version_version_updated_at_idx" ON "_sandbox_pages_v" USING btree ("version_updated_at");
  CREATE INDEX "_sandbox_pages_v_version_version_created_at_idx" ON "_sandbox_pages_v" USING btree ("version_created_at");
  CREATE INDEX "_sandbox_pages_v_version_version__status_idx" ON "_sandbox_pages_v" USING btree ("version__status");
  CREATE INDEX "_sandbox_pages_v_created_at_idx" ON "_sandbox_pages_v" USING btree ("created_at");
  CREATE INDEX "_sandbox_pages_v_updated_at_idx" ON "_sandbox_pages_v" USING btree ("updated_at");
  CREATE INDEX "_sandbox_pages_v_snapshot_idx" ON "_sandbox_pages_v" USING btree ("snapshot");
  CREATE INDEX "_sandbox_pages_v_published_locale_idx" ON "_sandbox_pages_v" USING btree ("published_locale");
  CREATE INDEX "_sandbox_pages_v_latest_idx" ON "_sandbox_pages_v" USING btree ("latest");
  CREATE INDEX "_sandbox_pages_v_autosave_idx" ON "_sandbox_pages_v" USING btree ("autosave");
  CREATE INDEX "_sandbox_pages_v_rels_order_idx" ON "_sandbox_pages_v_rels" USING btree ("order");
  CREATE INDEX "_sandbox_pages_v_rels_parent_idx" ON "_sandbox_pages_v_rels" USING btree ("parent_id");
  CREATE INDEX "_sandbox_pages_v_rels_path_idx" ON "_sandbox_pages_v_rels" USING btree ("path");
  CREATE INDEX "_sandbox_pages_v_rels_segments_id_idx" ON "_sandbox_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "segments_criteria_order_idx" ON "segments_criteria" USING btree ("_order");
  CREATE INDEX "segments_criteria_parent_id_idx" ON "segments_criteria" USING btree ("_parent_id");
  CREATE INDEX "segments_slug_idx" ON "segments" USING btree ("slug");
  CREATE INDEX "segments_updated_at_idx" ON "segments" USING btree ("updated_at");
  CREATE INDEX "segments_created_at_idx" ON "segments" USING btree ("created_at");
  CREATE INDEX "segments_rels_order_idx" ON "segments_rels" USING btree ("order");
  CREATE INDEX "segments_rels_parent_idx" ON "segments_rels" USING btree ("parent_id");
  CREATE INDEX "segments_rels_path_idx" ON "segments_rels" USING btree ("path");
  CREATE INDEX "segments_rels_member_levels_id_idx" ON "segments_rels" USING btree ("member_levels_id");
  CREATE INDEX "segments_rels_member_points_ranges_id_idx" ON "segments_rels" USING btree ("member_points_ranges_id");
  CREATE INDEX "segments_rels_member_nights_next_level_id_idx" ON "segments_rels" USING btree ("member_nights_next_level_id");
  CREATE INDEX "segments_rels_member_days_since_joining_id_idx" ON "segments_rels" USING btree ("member_days_since_joining_id");
  CREATE INDEX "segments_rels_geo_countries_id_idx" ON "segments_rels" USING btree ("geo_countries_id");
  CREATE INDEX "segments_rels_geo_cities_id_idx" ON "segments_rels" USING btree ("geo_cities_id");
  CREATE INDEX "segments_rels_profile_countries_id_idx" ON "segments_rels" USING btree ("profile_countries_id");
  CREATE INDEX "segments_rels_provinces_id_idx" ON "segments_rels" USING btree ("provinces_id");
  CREATE UNIQUE INDEX "member_levels_code_idx" ON "member_levels" USING btree ("code");
  CREATE INDEX "member_levels_updated_at_idx" ON "member_levels" USING btree ("updated_at");
  CREATE INDEX "member_levels_created_at_idx" ON "member_levels" USING btree ("created_at");
  CREATE UNIQUE INDEX "member_levels_locales_locale_parent_id_unique" ON "member_levels_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "member_points_ranges_code_idx" ON "member_points_ranges" USING btree ("code");
  CREATE INDEX "member_points_ranges_updated_at_idx" ON "member_points_ranges" USING btree ("updated_at");
  CREATE INDEX "member_points_ranges_created_at_idx" ON "member_points_ranges" USING btree ("created_at");
  CREATE UNIQUE INDEX "member_points_ranges_locales_locale_parent_id_unique" ON "member_points_ranges_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "member_nights_next_level_code_idx" ON "member_nights_next_level" USING btree ("code");
  CREATE INDEX "member_nights_next_level_updated_at_idx" ON "member_nights_next_level" USING btree ("updated_at");
  CREATE INDEX "member_nights_next_level_created_at_idx" ON "member_nights_next_level" USING btree ("created_at");
  CREATE UNIQUE INDEX "member_nights_next_level_locales_locale_parent_id_unique" ON "member_nights_next_level_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "member_days_since_joining_code_idx" ON "member_days_since_joining" USING btree ("code");
  CREATE INDEX "member_days_since_joining_updated_at_idx" ON "member_days_since_joining" USING btree ("updated_at");
  CREATE INDEX "member_days_since_joining_created_at_idx" ON "member_days_since_joining" USING btree ("created_at");
  CREATE UNIQUE INDEX "member_days_since_joining_locales_locale_parent_id_unique" ON "member_days_since_joining_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "geo_countries_code_idx" ON "geo_countries" USING btree ("code");
  CREATE INDEX "geo_countries_updated_at_idx" ON "geo_countries" USING btree ("updated_at");
  CREATE INDEX "geo_countries_created_at_idx" ON "geo_countries" USING btree ("created_at");
  CREATE UNIQUE INDEX "geo_countries_locales_locale_parent_id_unique" ON "geo_countries_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "geo_cities_code_idx" ON "geo_cities" USING btree ("code");
  CREATE INDEX "geo_cities_updated_at_idx" ON "geo_cities" USING btree ("updated_at");
  CREATE INDEX "geo_cities_created_at_idx" ON "geo_cities" USING btree ("created_at");
  CREATE UNIQUE INDEX "geo_cities_locales_locale_parent_id_unique" ON "geo_cities_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "profile_countries_code_idx" ON "profile_countries" USING btree ("code");
  CREATE INDEX "profile_countries_updated_at_idx" ON "profile_countries" USING btree ("updated_at");
  CREATE INDEX "profile_countries_created_at_idx" ON "profile_countries" USING btree ("created_at");
  CREATE UNIQUE INDEX "profile_countries_locales_locale_parent_id_unique" ON "profile_countries_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "provinces_code_idx" ON "provinces" USING btree ("code");
  CREATE INDEX "provinces_updated_at_idx" ON "provinces" USING btree ("updated_at");
  CREATE INDEX "provinces_created_at_idx" ON "provinces" USING btree ("created_at");
  CREATE UNIQUE INDEX "provinces_locales_locale_parent_id_unique" ON "provinces_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "audit_logs_user_idx" ON "audit_logs" USING btree ("user_id");
  CREATE UNIQUE INDEX "payload_kv_key_idx" ON "payload_kv" USING btree ("key");
  CREATE INDEX "payload_jobs_log_order_idx" ON "payload_jobs_log" USING btree ("_order");
  CREATE INDEX "payload_jobs_log_parent_id_idx" ON "payload_jobs_log" USING btree ("_parent_id");
  CREATE INDEX "payload_jobs_completed_at_idx" ON "payload_jobs" USING btree ("completed_at");
  CREATE INDEX "payload_jobs_total_tried_idx" ON "payload_jobs" USING btree ("total_tried");
  CREATE INDEX "payload_jobs_has_error_idx" ON "payload_jobs" USING btree ("has_error");
  CREATE INDEX "payload_jobs_task_slug_idx" ON "payload_jobs" USING btree ("task_slug");
  CREATE INDEX "payload_jobs_queue_idx" ON "payload_jobs" USING btree ("queue");
  CREATE INDEX "payload_jobs_wait_until_idx" ON "payload_jobs" USING btree ("wait_until");
  CREATE INDEX "payload_jobs_processing_idx" ON "payload_jobs" USING btree ("processing");
  CREATE INDEX "payload_jobs_updated_at_idx" ON "payload_jobs" USING btree ("updated_at");
  CREATE INDEX "payload_jobs_created_at_idx" ON "payload_jobs" USING btree ("created_at");
  CREATE INDEX "payload_locked_documents_global_slug_idx" ON "payload_locked_documents" USING btree ("global_slug");
  CREATE INDEX "payload_locked_documents_updated_at_idx" ON "payload_locked_documents" USING btree ("updated_at");
  CREATE INDEX "payload_locked_documents_created_at_idx" ON "payload_locked_documents" USING btree ("created_at");
  CREATE INDEX "payload_locked_documents_rels_order_idx" ON "payload_locked_documents_rels" USING btree ("order");
  CREATE INDEX "payload_locked_documents_rels_parent_idx" ON "payload_locked_documents_rels" USING btree ("parent_id");
  CREATE INDEX "payload_locked_documents_rels_path_idx" ON "payload_locked_documents_rels" USING btree ("path");
  CREATE INDEX "payload_locked_documents_rels_users_id_idx" ON "payload_locked_documents_rels" USING btree ("users_id");
  CREATE INDEX "payload_locked_documents_rels_media_id_idx" ON "payload_locked_documents_rels" USING btree ("media_id");
  CREATE INDEX "payload_locked_documents_rels_page_layouts_id_idx" ON "payload_locked_documents_rels" USING btree ("page_layouts_id");
  CREATE INDEX "payload_locked_documents_rels_loyalty_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("loyalty_pages_id");
  CREATE INDEX "payload_locked_documents_rels_marketing_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("marketing_pages_id");
  CREATE INDEX "payload_locked_documents_rels_more_choices_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("more_choices_pages_id");
  CREATE INDEX "payload_locked_documents_rels_campaign_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("campaign_pages_id");
  CREATE INDEX "payload_locked_documents_rels_sandbox_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("sandbox_pages_id");
  CREATE INDEX "payload_locked_documents_rels_segments_id_idx" ON "payload_locked_documents_rels" USING btree ("segments_id");
  CREATE INDEX "payload_locked_documents_rels_member_levels_id_idx" ON "payload_locked_documents_rels" USING btree ("member_levels_id");
  CREATE INDEX "payload_locked_documents_rels_member_points_ranges_id_idx" ON "payload_locked_documents_rels" USING btree ("member_points_ranges_id");
  CREATE INDEX "payload_locked_documents_rels_member_nights_next_level_i_idx" ON "payload_locked_documents_rels" USING btree ("member_nights_next_level_id");
  CREATE INDEX "payload_locked_documents_rels_member_days_since_joining__idx" ON "payload_locked_documents_rels" USING btree ("member_days_since_joining_id");
  CREATE INDEX "payload_locked_documents_rels_geo_countries_id_idx" ON "payload_locked_documents_rels" USING btree ("geo_countries_id");
  CREATE INDEX "payload_locked_documents_rels_geo_cities_id_idx" ON "payload_locked_documents_rels" USING btree ("geo_cities_id");
  CREATE INDEX "payload_locked_documents_rels_profile_countries_id_idx" ON "payload_locked_documents_rels" USING btree ("profile_countries_id");
  CREATE INDEX "payload_locked_documents_rels_provinces_id_idx" ON "payload_locked_documents_rels" USING btree ("provinces_id");
  CREATE INDEX "payload_locked_documents_rels_audit_logs_id_idx" ON "payload_locked_documents_rels" USING btree ("audit_logs_id");
  CREATE INDEX "payload_preferences_key_idx" ON "payload_preferences" USING btree ("key");
  CREATE INDEX "payload_preferences_updated_at_idx" ON "payload_preferences" USING btree ("updated_at");
  CREATE INDEX "payload_preferences_created_at_idx" ON "payload_preferences" USING btree ("created_at");
  CREATE INDEX "payload_preferences_rels_order_idx" ON "payload_preferences_rels" USING btree ("order");
  CREATE INDEX "payload_preferences_rels_parent_idx" ON "payload_preferences_rels" USING btree ("parent_id");
  CREATE INDEX "payload_preferences_rels_path_idx" ON "payload_preferences_rels" USING btree ("path");
  CREATE INDEX "payload_preferences_rels_users_id_idx" ON "payload_preferences_rels" USING btree ("users_id");
  CREATE INDEX "payload_migrations_updated_at_idx" ON "payload_migrations" USING btree ("updated_at");
  CREATE INDEX "payload_migrations_created_at_idx" ON "payload_migrations" USING btree ("created_at");`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   DROP TABLE "users_sessions" CASCADE;
  DROP TABLE "users" CASCADE;
  DROP TABLE "media" CASCADE;
  DROP TABLE "media_locales" CASCADE;
  DROP TABLE "page_layouts_blocks_rich_text" CASCADE;
  DROP TABLE "page_layouts_blocks_didi_perk_card_member_levels" CASCADE;
  DROP TABLE "page_layouts_blocks_didi_perk_card" CASCADE;
  DROP TABLE "page_layouts_blocks_didi_perk_card_list" CASCADE;
  DROP TABLE "page_layouts_blocks_didi_call_to_action_button" CASCADE;
  DROP TABLE "page_layouts" CASCADE;
  DROP TABLE "_page_layouts_v_blocks_rich_text" CASCADE;
  DROP TABLE "_page_layouts_v_blocks_didi_perk_card_member_levels" CASCADE;
  DROP TABLE "_page_layouts_v_blocks_didi_perk_card" CASCADE;
  DROP TABLE "_page_layouts_v_blocks_didi_perk_card_list" CASCADE;
  DROP TABLE "_page_layouts_v_blocks_didi_call_to_action_button" CASCADE;
  DROP TABLE "_page_layouts_v" CASCADE;
  DROP TABLE "loyalty_pages_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "loyalty_pages_blocks_page_tracking" CASCADE;
  DROP TABLE "loyalty_pages_blocks_regular_tag" CASCADE;
  DROP TABLE "loyalty_pages_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "loyalty_pages_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "loyalty_pages_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "loyalty_pages_blocks_hero_banner" CASCADE;
  DROP TABLE "loyalty_pages_blocks_hero_banner_locales" CASCADE;
  DROP TABLE "loyalty_pages_blks_campaign_pgnav_item" CASCADE;
  DROP TABLE "loyalty_pages_blks_campaign_pgnav_item_locales" CASCADE;
  DROP TABLE "loyalty_pages_blks_marketing_pgnav_item" CASCADE;
  DROP TABLE "loyalty_pages_blks_marketing_pgnav_item_locales" CASCADE;
  DROP TABLE "loyalty_pages_blocks_page_navigation_bar" CASCADE;
  DROP TABLE "loyalty_pages_sections_seg_var" CASCADE;
  DROP TABLE "loyalty_pages" CASCADE;
  DROP TABLE "loyalty_pages_locales" CASCADE;
  DROP TABLE "loyalty_pages_rels" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_page_tracking" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_regular_tag" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_hero_banner" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_hero_banner_locales" CASCADE;
  DROP TABLE "_loyalty_pages_blks_campaign_pgnav_item_v" CASCADE;
  DROP TABLE "_loyalty_pages_blks_campaign_pgnav_item_v_locales" CASCADE;
  DROP TABLE "_loyalty_pages_blks_marketing_pgnav_item_v" CASCADE;
  DROP TABLE "_loyalty_pages_blks_marketing_pgnav_item_v_locales" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_page_navigation_bar" CASCADE;
  DROP TABLE "_loyalty_pages_v_version_sections_seg_var" CASCADE;
  DROP TABLE "_loyalty_pages_v" CASCADE;
  DROP TABLE "_loyalty_pages_v_locales" CASCADE;
  DROP TABLE "_loyalty_pages_v_rels" CASCADE;
  DROP TABLE "marketing_pages_blocks_campaign_card_ctas" CASCADE;
  DROP TABLE "marketing_pages_blocks_campaign_card_ctas_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "marketing_pages_blocks_page_tracking" CASCADE;
  DROP TABLE "marketing_pages_blocks_campaign_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_campaign_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_regular_tag" CASCADE;
  DROP TABLE "marketing_pages_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "marketing_pages_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "marketing_pages_blocks_promotion_card_ctas" CASCADE;
  DROP TABLE "marketing_pages_blocks_promotion_card_ctas_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_promotion_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_promotion_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_hotel_card_hotel_codes" CASCADE;
  DROP TABLE "marketing_pages_blocks_hotel_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_mini_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_mini_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_vertical_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_vertical_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_circular_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_circular_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_cobrand_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_cobrand_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blocks_option_card" CASCADE;
  DROP TABLE "marketing_pages_blocks_option_card_locales" CASCADE;
  DROP TABLE "marketing_pages_blks_mkt_section_sub_sec" CASCADE;
  DROP TABLE "marketing_pages_blks_mkt_section_sub_sec_locales" CASCADE;
  DROP TABLE "marketing_pages_blks_mkt_section" CASCADE;
  DROP TABLE "marketing_pages_blks_mkt_section_locales" CASCADE;
  DROP TABLE "marketing_pages_sections_seg_var" CASCADE;
  DROP TABLE "marketing_pages_bottom_sheet_items" CASCADE;
  DROP TABLE "marketing_pages_bottom_sheet_items_locales" CASCADE;
  DROP TABLE "marketing_pages" CASCADE;
  DROP TABLE "marketing_pages_locales" CASCADE;
  DROP TABLE "marketing_pages_rels" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_campaign_card_ctas" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_campaign_card_ctas_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_page_tracking" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_campaign_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_campaign_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_regular_tag" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_promotion_card_ctas" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_promotion_card_ctas_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_promotion_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_promotion_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_hotel_card_hotel_codes" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_hotel_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_mini_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_mini_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_vertical_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_vertical_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_circular_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_circular_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_cobrand_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_cobrand_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_option_card" CASCADE;
  DROP TABLE "_marketing_pages_v_blocks_option_card_locales" CASCADE;
  DROP TABLE "_marketing_pages_blks_mkt_section_sub_sec_v" CASCADE;
  DROP TABLE "_marketing_pages_blks_mkt_section_sub_sec_v_locales" CASCADE;
  DROP TABLE "_marketing_pages_blks_mkt_section_v" CASCADE;
  DROP TABLE "_marketing_pages_blks_mkt_section_v_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_version_sections_seg_var" CASCADE;
  DROP TABLE "_marketing_pages_v_version_bottom_sheet_items" CASCADE;
  DROP TABLE "_marketing_pages_v_version_bottom_sheet_items_locales" CASCADE;
  DROP TABLE "_marketing_pages_v" CASCADE;
  DROP TABLE "_marketing_pages_v_locales" CASCADE;
  DROP TABLE "_marketing_pages_v_rels" CASCADE;
  DROP TABLE "more_choices_pages_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "more_choices_pages_blocks_page_tracking" CASCADE;
  DROP TABLE "more_choices_pages_blocks_option_card" CASCADE;
  DROP TABLE "more_choices_pages_blocks_option_card_locales" CASCADE;
  DROP TABLE "more_choices_pages" CASCADE;
  DROP TABLE "more_choices_pages_locales" CASCADE;
  DROP TABLE "_more_choices_pages_v_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "_more_choices_pages_v_blocks_page_tracking" CASCADE;
  DROP TABLE "_more_choices_pages_v_blocks_option_card" CASCADE;
  DROP TABLE "_more_choices_pages_v_blocks_option_card_locales" CASCADE;
  DROP TABLE "_more_choices_pages_v" CASCADE;
  DROP TABLE "_more_choices_pages_v_locales" CASCADE;
  DROP TABLE "campaign_pages_blocks_hero_headline_seg_var" CASCADE;
  DROP TABLE "campaign_pages_blocks_hero_images" CASCADE;
  DROP TABLE "campaign_pages_blocks_hero" CASCADE;
  DROP TABLE "camp_info_bar" CASCADE;
  DROP TABLE "campaign_pages_blocks_navigation_item" CASCADE;
  DROP TABLE "campaign_pages_blocks_cta_text" CASCADE;
  DROP TABLE "campaign_pages_blocks_cta_button" CASCADE;
  DROP TABLE "campaign_pages_blocks_cta" CASCADE;
  DROP TABLE "campaign_pages_blocks_navigation_banner" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_header" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_card_content" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_card_image" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_card" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_card_icon" CASCADE;
  DROP TABLE "campaign_pages_blocks_benefit_card" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_image" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_content" CASCADE;
  DROP TABLE "campaign_pages_blocks_promo_banner" CASCADE;
  DROP TABLE "campaign_pages" CASCADE;
  DROP TABLE "campaign_pages_rels" CASCADE;
  DROP TABLE "sandbox_pages_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "sandbox_pages_blocks_page_tracking" CASCADE;
  DROP TABLE "sandbox_pages_blocks_regular_tag" CASCADE;
  DROP TABLE "sandbox_pages_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "sandbox_pages_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_banner" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_banner_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_campaign_card_ctas" CASCADE;
  DROP TABLE "sandbox_pages_blocks_campaign_card_ctas_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_campaign_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_campaign_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_circular_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_circular_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cobrand_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cobrand_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hotel_card_hotel_codes" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hotel_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_mini_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_mini_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_option_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_option_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promotion_card_ctas" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promotion_card_ctas_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promotion_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promotion_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_vertical_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_vertical_card_locales" CASCADE;
  DROP TABLE "sandbox_pages_blks_campaign_pgnav_item" CASCADE;
  DROP TABLE "sandbox_pages_blks_campaign_pgnav_item_locales" CASCADE;
  DROP TABLE "sandbox_pages_blks_marketing_pgnav_item" CASCADE;
  DROP TABLE "sandbox_pages_blks_marketing_pgnav_item_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_page_navigation_bar" CASCADE;
  DROP TABLE "sandbox_pages_blks_mkt_section_sub_sec" CASCADE;
  DROP TABLE "sandbox_pages_blks_mkt_section_sub_sec_locales" CASCADE;
  DROP TABLE "sandbox_pages_blks_mkt_section" CASCADE;
  DROP TABLE "sandbox_pages_blks_mkt_section_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cta_text" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cta_button" CASCADE;
  DROP TABLE "sandbox_pages_blocks_cta" CASCADE;
  DROP TABLE "sandbox_pages_blocks_footer" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_headline_seg_var" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_images" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_icon" CASCADE;
  DROP TABLE "sandbox_pages_blocks_benefit_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_navigation_item" CASCADE;
  DROP TABLE "sandbox_pages_blocks_navigation_banner" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_header" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_content" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card_image" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_card" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_image" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_content" CASCADE;
  DROP TABLE "sandbox_pages_blocks_promo_banner" CASCADE;
  DROP TABLE "sandbox_pages" CASCADE;
  DROP TABLE "sandbox_pages_rels" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_merchandise_tracking" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_page_tracking" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_regular_tag" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_regular_tag_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_points_per_night_tag" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_auction_qualifier_tag" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_banner_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_campaign_card_ctas" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_campaign_card_ctas_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_campaign_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_campaign_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_circular_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_circular_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cobrand_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cobrand_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hotel_card_hotel_codes" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hotel_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_mini_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_mini_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_option_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_option_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promotion_card_ctas" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promotion_card_ctas_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promotion_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promotion_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_vertical_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_vertical_card_locales" CASCADE;
  DROP TABLE "_sandbox_pages_blks_campaign_pgnav_item_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_campaign_pgnav_item_v_locales" CASCADE;
  DROP TABLE "_sandbox_pages_blks_marketing_pgnav_item_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_marketing_pgnav_item_v_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_page_navigation_bar" CASCADE;
  DROP TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_mkt_section_sub_sec_v_locales" CASCADE;
  DROP TABLE "_sandbox_pages_blks_mkt_section_v" CASCADE;
  DROP TABLE "_sandbox_pages_blks_mkt_section_v_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta_text" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta_button" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_cta" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_footer" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_images" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_icon" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_benefit_card" CASCADE;
  DROP TABLE "_camp_info_bar_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_navigation_item" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_navigation_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_header" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_content" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card_image" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_card" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_image" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_content" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_promo_banner" CASCADE;
  DROP TABLE "_sandbox_pages_v" CASCADE;
  DROP TABLE "_sandbox_pages_v_rels" CASCADE;
  DROP TABLE "segments_criteria" CASCADE;
  DROP TABLE "segments" CASCADE;
  DROP TABLE "segments_rels" CASCADE;
  DROP TABLE "member_levels" CASCADE;
  DROP TABLE "member_levels_locales" CASCADE;
  DROP TABLE "member_points_ranges" CASCADE;
  DROP TABLE "member_points_ranges_locales" CASCADE;
  DROP TABLE "member_nights_next_level" CASCADE;
  DROP TABLE "member_nights_next_level_locales" CASCADE;
  DROP TABLE "member_days_since_joining" CASCADE;
  DROP TABLE "member_days_since_joining_locales" CASCADE;
  DROP TABLE "geo_countries" CASCADE;
  DROP TABLE "geo_countries_locales" CASCADE;
  DROP TABLE "geo_cities" CASCADE;
  DROP TABLE "geo_cities_locales" CASCADE;
  DROP TABLE "profile_countries" CASCADE;
  DROP TABLE "profile_countries_locales" CASCADE;
  DROP TABLE "provinces" CASCADE;
  DROP TABLE "provinces_locales" CASCADE;
  DROP TABLE "audit_logs" CASCADE;
  DROP TABLE "payload_kv" CASCADE;
  DROP TABLE "payload_jobs_log" CASCADE;
  DROP TABLE "payload_jobs" CASCADE;
  DROP TABLE "payload_locked_documents" CASCADE;
  DROP TABLE "payload_locked_documents_rels" CASCADE;
  DROP TABLE "payload_preferences" CASCADE;
  DROP TABLE "payload_preferences_rels" CASCADE;
  DROP TABLE "payload_migrations" CASCADE;
  DROP TABLE "payload_jobs_stats" CASCADE;
  DROP TYPE "public"."_locales";
  DROP TYPE "public"."enum_page_layouts_blocks_didi_perk_card_member_levels";
  DROP TYPE "public"."enum_page_layouts_blocks_didi_perk_card_primary_color";
  DROP TYPE "public"."enum_page_layouts_blocks_didi_perk_card_list_list_type";
  DROP TYPE "public"."enum_page_layouts_status";
  DROP TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_member_levels";
  DROP TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_primary_color";
  DROP TYPE "public"."enum__page_layouts_v_blocks_didi_perk_card_list_list_type";
  DROP TYPE "public"."enum__page_layouts_v_version_status";
  DROP TYPE "public"."enum__page_layouts_v_published_locale";
  DROP TYPE "public"."enum_loyalty_pages_channel";
  DROP TYPE "public"."enum_loyalty_pages_status";
  DROP TYPE "public"."enum__loyalty_pages_v_version_channel";
  DROP TYPE "public"."enum__loyalty_pages_v_version_status";
  DROP TYPE "public"."enum__loyalty_pages_v_published_locale";
  DROP TYPE "public"."enum_marketing_pages_blocks_campaign_card_image_layout";
  DROP TYPE "public"."enum_marketing_pages_blocks_campaign_card_description_layout";
  DROP TYPE "public"."enum_marketing_pages_blocks_mini_card_style";
  DROP TYPE "public"."enum_marketing_pages_blocks_mini_card_target_type";
  DROP TYPE "public"."enum_marketing_pages_channel";
  DROP TYPE "public"."enum_marketing_pages_status";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_image_layout";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_campaign_card_description_layout";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_mini_card_style";
  DROP TYPE "public"."enum__marketing_pages_v_blocks_mini_card_target_type";
  DROP TYPE "public"."enum__marketing_pages_v_version_channel";
  DROP TYPE "public"."enum__marketing_pages_v_version_status";
  DROP TYPE "public"."enum__marketing_pages_v_published_locale";
  DROP TYPE "public"."enum_more_choices_pages_channel";
  DROP TYPE "public"."enum_more_choices_pages_status";
  DROP TYPE "public"."enum__more_choices_pages_v_version_channel";
  DROP TYPE "public"."enum__more_choices_pages_v_version_status";
  DROP TYPE "public"."enum__more_choices_pages_v_published_locale";
  DROP TYPE "public"."enum_campaign_pages_blocks_hero_variant";
  DROP TYPE "public"."camp_info_bar_msg_type";
  DROP TYPE "public"."enum_campaign_pages_blocks_promo_card_variant";
  DROP TYPE "public"."enum_campaign_pages_blocks_promo_content_layout_type";
  DROP TYPE "public"."enum_campaign_pages_status";
  DROP TYPE "public"."enum_sandbox_pages_blocks_campaign_card_image_layout";
  DROP TYPE "public"."enum_sandbox_pages_blocks_campaign_card_description_layout";
  DROP TYPE "public"."enum_sandbox_pages_blocks_mini_card_style";
  DROP TYPE "public"."enum_sandbox_pages_blocks_mini_card_target_type";
  DROP TYPE "public"."enum_sandbox_pages_blocks_hero_variant";
  DROP TYPE "public"."enum_sandbox_pages_blocks_promo_card_variant";
  DROP TYPE "public"."enum_sandbox_pages_blocks_promo_content_layout_type";
  DROP TYPE "public"."enum_sandbox_pages_status";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_image_layout";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_campaign_card_description_layout";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_mini_card_style";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_mini_card_target_type";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_hero_variant";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_promo_card_variant";
  DROP TYPE "public"."enum__sandbox_pages_v_blocks_promo_content_layout_type";
  DROP TYPE "public"."enum__sandbox_pages_v_version_status";
  DROP TYPE "public"."enum__sandbox_pages_v_published_locale";
  DROP TYPE "public"."enum_segments_criteria_dimension";
  DROP TYPE "public"."enum_audit_logs_type";
  DROP TYPE "public"."enum_payload_jobs_log_task_slug";
  DROP TYPE "public"."enum_payload_jobs_log_state";
  DROP TYPE "public"."enum_payload_jobs_task_slug";`)
}
