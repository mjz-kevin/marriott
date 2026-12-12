import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."enum_page_layouts_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__page_layouts_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum_loyalty_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__loyalty_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum_marketing_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__marketing_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum_more_choices_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__more_choices_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum_campaign_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_hero_variant" AS ENUM('default', 'centered', 'with-countdown');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_promo_card_variant" AS ENUM('vertical', 'horizontal');
  CREATE TYPE "public"."enum__campaign_pages_v_blocks_promo_content_layout_type" AS ENUM('carousel', 'grid');
  CREATE TYPE "public"."enum__campaign_pages_v_version_status" AS ENUM('draft', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  CREATE TYPE "public"."enum__campaign_pages_v_published_locale" AS ENUM('zh', 'en');
  CREATE TYPE "public"."enum_rbac_permissions_action" AS ENUM('create', 'read', 'update', 'delete', 'submit', 'recall', 'approve', 'publish', 'unpublish');
  CREATE TYPE "public"."enum_reviews_status" AS ENUM('awaitingRequest', 'awaitingReview', 'changesRequested', 'approved');
  CREATE TYPE "public"."enum_workflows_steps_step" AS ENUM('contentReview', 'readyToPublish');
  CREATE TABLE "users_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"rbac_roles_id" integer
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
  
  CREATE TABLE "rbac_permissions" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"key" varchar NOT NULL,
  	"collection" varchar NOT NULL,
  	"action" "enum_rbac_permissions_action" NOT NULL,
  	"scope" varchar,
  	"description" varchar,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "rbac_roles" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"name" varchar NOT NULL,
  	"slug" varchar NOT NULL,
  	"slug_lock_ind" boolean DEFAULT true,
  	"is_default" boolean DEFAULT false,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "rbac_roles_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"rbac_permissions_id" integer
  );
  
  CREATE TABLE "reviews_feedback" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"topic" varchar NOT NULL
  );
  
  CREATE TABLE "reviews" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"status" "enum_reviews_status" DEFAULT 'awaitingReview',
  	"type" varchar NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "reviews_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"page_layouts_id" integer,
  	"marketing_pages_id" integer,
  	"loyalty_pages_id" integer,
  	"more_choices_pages_id" integer,
  	"campaign_pages_id" integer,
  	"users_id" integer
  );
  
  CREATE TABLE "workflows_steps" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"step" "enum_workflows_steps_step" NOT NULL,
  	"entered_on" timestamp(3) with time zone NOT NULL,
  	"complete" boolean
  );
  
  CREATE TABLE "workflows" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "workflows_rels" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"order" integer,
  	"parent_id" integer NOT NULL,
  	"path" varchar NOT NULL,
  	"page_layouts_id" integer,
  	"marketing_pages_id" integer,
  	"loyalty_pages_id" integer,
  	"more_choices_pages_id" integer,
  	"campaign_pages_id" integer
  );
  
  ALTER TABLE "_camp_info_bar_v" DROP CONSTRAINT "_camp_info_bar_v_parent_id_fk";
  
  ALTER TABLE "campaign_pages" ADD COLUMN "_status" "enum_campaign_pages_status" DEFAULT 'draft';
  ALTER TABLE "campaign_pages" ALTER COLUMN "status" SET DATA TYPE text;
  ALTER TABLE "campaign_pages" ALTER COLUMN "status" SET DEFAULT 'draft'::text;
  ALTER TABLE "campaign_pages" ALTER COLUMN "_status" SET DATA TYPE text;
  ALTER TABLE "campaign_pages" ALTER COLUMN "_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_campaign_pages_status";
  CREATE TYPE "public"."enum_campaign_pages_status" AS ENUM('draft', 'published');
  ALTER TABLE "campaign_pages" ALTER COLUMN "status" SET DEFAULT 'draft'::"public"."enum_campaign_pages_status";
  ALTER TABLE "campaign_pages" ALTER COLUMN "status" SET DATA TYPE "public"."enum_campaign_pages_status" USING "status"::"public"."enum_campaign_pages_status";
  ALTER TABLE "campaign_pages" ALTER COLUMN "_status" SET DEFAULT 'draft'::"public"."enum_campaign_pages_status";
  ALTER TABLE "campaign_pages" ALTER COLUMN "_status" SET DATA TYPE "public"."enum_campaign_pages_status" USING "_status"::"public"."enum_campaign_pages_status";
  ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" ALTER COLUMN "value" DROP NOT NULL;
  ALTER TABLE "campaign_pages_blocks_hero" ALTER COLUMN "variant" DROP NOT NULL;
  ALTER TABLE "campaign_pages_blocks_hero" ALTER COLUMN "headline" DROP NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_header" ALTER COLUMN "title" DROP NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_card_content" ALTER COLUMN "title" DROP NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_image" ALTER COLUMN "image_id" DROP NOT NULL;
  ALTER TABLE "campaign_pages" ALTER COLUMN "title" DROP NOT NULL;
  ALTER TABLE "users" ADD COLUMN "is_admin" boolean DEFAULT false;
  ALTER TABLE "page_layouts" ADD COLUMN "created_by_id" integer;
  ALTER TABLE "page_layouts" ADD COLUMN "submitted_by_id" integer;
  ALTER TABLE "page_layouts" ADD COLUMN "workflow_status" "enum_page_layouts_workflow_status" DEFAULT 'draft';
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_created_by_id" integer;
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_submitted_by_id" integer;
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_workflow_status" "enum__page_layouts_v_version_workflow_status" DEFAULT 'draft';
  ALTER TABLE "loyalty_pages" ADD COLUMN "created_by_id" integer;
  ALTER TABLE "loyalty_pages" ADD COLUMN "submitted_by_id" integer;
  ALTER TABLE "loyalty_pages" ADD COLUMN "workflow_status" "enum_loyalty_pages_workflow_status" DEFAULT 'draft';
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_created_by_id" integer;
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_submitted_by_id" integer;
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_workflow_status" "enum__loyalty_pages_v_version_workflow_status" DEFAULT 'draft';
  ALTER TABLE "marketing_pages" ADD COLUMN "created_by_id" integer;
  ALTER TABLE "marketing_pages" ADD COLUMN "submitted_by_id" integer;
  ALTER TABLE "marketing_pages" ADD COLUMN "workflow_status" "enum_marketing_pages_workflow_status" DEFAULT 'draft';
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_created_by_id" integer;
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_submitted_by_id" integer;
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_workflow_status" "enum__marketing_pages_v_version_workflow_status" DEFAULT 'draft';
  ALTER TABLE "more_choices_pages" ADD COLUMN "created_by_id" integer;
  ALTER TABLE "more_choices_pages" ADD COLUMN "submitted_by_id" integer;
  ALTER TABLE "more_choices_pages" ADD COLUMN "workflow_status" "enum_more_choices_pages_workflow_status" DEFAULT 'draft';
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_created_by_id" integer;
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_submitted_by_id" integer;
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_workflow_status" "enum__more_choices_pages_v_version_workflow_status" DEFAULT 'draft';
  ALTER TABLE "campaign_pages" ADD COLUMN "created_by_id" integer;
  ALTER TABLE "campaign_pages" ADD COLUMN "submitted_by_id" integer;
  ALTER TABLE "campaign_pages" ADD COLUMN "workflow_status" "enum_campaign_pages_workflow_status" DEFAULT 'draft';
  ALTER TABLE "audit_logs" ADD COLUMN "active_role" varchar;
  ALTER TABLE "audit_logs" ADD COLUMN "matched_permission" varchar;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "rbac_permissions_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "rbac_roles_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "reviews_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "workflows_id" integer;
  ALTER TABLE "users_rels" ADD CONSTRAINT "users_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "users_rels" ADD CONSTRAINT "users_rels_rbac_roles_fk" FOREIGN KEY ("rbac_roles_id") REFERENCES "public"."rbac_roles"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_images" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_images_image_id_media_id_fk" FOREIGN KEY ("image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero_images" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_images_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_campaign_pages_v_blocks_hero" ADD CONSTRAINT "_campaign_pages_v_blocks_hero_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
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
  ALTER TABLE "rbac_roles_rels" ADD CONSTRAINT "rbac_roles_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."rbac_roles"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "rbac_roles_rels" ADD CONSTRAINT "rbac_roles_rels_rbac_permissions_fk" FOREIGN KEY ("rbac_permissions_id") REFERENCES "public"."rbac_permissions"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_feedback" ADD CONSTRAINT "reviews_feedback_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."reviews"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."reviews"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_page_layouts_fk" FOREIGN KEY ("page_layouts_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_marketing_pages_fk" FOREIGN KEY ("marketing_pages_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_loyalty_pages_fk" FOREIGN KEY ("loyalty_pages_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_more_choices_pages_fk" FOREIGN KEY ("more_choices_pages_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "reviews_rels" ADD CONSTRAINT "reviews_rels_users_fk" FOREIGN KEY ("users_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_steps" ADD CONSTRAINT "workflows_steps_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."workflows"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_parent_fk" FOREIGN KEY ("parent_id") REFERENCES "public"."workflows"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_page_layouts_fk" FOREIGN KEY ("page_layouts_id") REFERENCES "public"."page_layouts"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_marketing_pages_fk" FOREIGN KEY ("marketing_pages_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_loyalty_pages_fk" FOREIGN KEY ("loyalty_pages_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_more_choices_pages_fk" FOREIGN KEY ("more_choices_pages_id") REFERENCES "public"."more_choices_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "workflows_rels" ADD CONSTRAINT "workflows_rels_campaign_pages_fk" FOREIGN KEY ("campaign_pages_id") REFERENCES "public"."campaign_pages"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "users_rels_order_idx" ON "users_rels" USING btree ("order");
  CREATE INDEX "users_rels_parent_idx" ON "users_rels" USING btree ("parent_id");
  CREATE INDEX "users_rels_path_idx" ON "users_rels" USING btree ("path");
  CREATE INDEX "users_rels_rbac_roles_id_idx" ON "users_rels" USING btree ("rbac_roles_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_headline_aud_var_order_idx" ON "_campaign_pages_v_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_headline_aud_var_parent_id_idx" ON "_campaign_pages_v_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_order_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_parent_id_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_images_image_idx" ON "_campaign_pages_v_blocks_hero_images" USING btree ("image_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_order_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_order");
  CREATE INDEX "_campaign_pages_v_blocks_hero_parent_id_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_parent_id");
  CREATE INDEX "_campaign_pages_v_blocks_hero_path_idx" ON "_campaign_pages_v_blocks_hero" USING btree ("_path");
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
  CREATE UNIQUE INDEX "rbac_permissions_key_idx" ON "rbac_permissions" USING btree ("key");
  CREATE INDEX "rbac_permissions_collection_idx" ON "rbac_permissions" USING btree ("collection");
  CREATE INDEX "rbac_permissions_updated_at_idx" ON "rbac_permissions" USING btree ("updated_at");
  CREATE INDEX "rbac_permissions_created_at_idx" ON "rbac_permissions" USING btree ("created_at");
  CREATE UNIQUE INDEX "rbac_roles_name_idx" ON "rbac_roles" USING btree ("name");
  CREATE UNIQUE INDEX "rbac_roles_slug_idx" ON "rbac_roles" USING btree ("slug");
  CREATE INDEX "rbac_roles_updated_at_idx" ON "rbac_roles" USING btree ("updated_at");
  CREATE INDEX "rbac_roles_created_at_idx" ON "rbac_roles" USING btree ("created_at");
  CREATE INDEX "rbac_roles_rels_order_idx" ON "rbac_roles_rels" USING btree ("order");
  CREATE INDEX "rbac_roles_rels_parent_idx" ON "rbac_roles_rels" USING btree ("parent_id");
  CREATE INDEX "rbac_roles_rels_path_idx" ON "rbac_roles_rels" USING btree ("path");
  CREATE INDEX "rbac_roles_rels_rbac_permissions_id_idx" ON "rbac_roles_rels" USING btree ("rbac_permissions_id");
  CREATE INDEX "reviews_feedback_order_idx" ON "reviews_feedback" USING btree ("_order");
  CREATE INDEX "reviews_feedback_parent_id_idx" ON "reviews_feedback" USING btree ("_parent_id");
  CREATE INDEX "reviews_updated_at_idx" ON "reviews" USING btree ("updated_at");
  CREATE INDEX "reviews_created_at_idx" ON "reviews" USING btree ("created_at");
  CREATE INDEX "reviews_rels_order_idx" ON "reviews_rels" USING btree ("order");
  CREATE INDEX "reviews_rels_parent_idx" ON "reviews_rels" USING btree ("parent_id");
  CREATE INDEX "reviews_rels_path_idx" ON "reviews_rels" USING btree ("path");
  CREATE INDEX "reviews_rels_page_layouts_id_idx" ON "reviews_rels" USING btree ("page_layouts_id");
  CREATE INDEX "reviews_rels_marketing_pages_id_idx" ON "reviews_rels" USING btree ("marketing_pages_id");
  CREATE INDEX "reviews_rels_loyalty_pages_id_idx" ON "reviews_rels" USING btree ("loyalty_pages_id");
  CREATE INDEX "reviews_rels_more_choices_pages_id_idx" ON "reviews_rels" USING btree ("more_choices_pages_id");
  CREATE INDEX "reviews_rels_campaign_pages_id_idx" ON "reviews_rels" USING btree ("campaign_pages_id");
  CREATE INDEX "reviews_rels_users_id_idx" ON "reviews_rels" USING btree ("users_id");
  CREATE INDEX "workflows_steps_order_idx" ON "workflows_steps" USING btree ("_order");
  CREATE INDEX "workflows_steps_parent_id_idx" ON "workflows_steps" USING btree ("_parent_id");
  CREATE INDEX "workflows_updated_at_idx" ON "workflows" USING btree ("updated_at");
  CREATE INDEX "workflows_created_at_idx" ON "workflows" USING btree ("created_at");
  CREATE INDEX "workflows_rels_order_idx" ON "workflows_rels" USING btree ("order");
  CREATE INDEX "workflows_rels_parent_idx" ON "workflows_rels" USING btree ("parent_id");
  CREATE INDEX "workflows_rels_path_idx" ON "workflows_rels" USING btree ("path");
  CREATE INDEX "workflows_rels_page_layouts_id_idx" ON "workflows_rels" USING btree ("page_layouts_id");
  CREATE INDEX "workflows_rels_marketing_pages_id_idx" ON "workflows_rels" USING btree ("marketing_pages_id");
  CREATE INDEX "workflows_rels_loyalty_pages_id_idx" ON "workflows_rels" USING btree ("loyalty_pages_id");
  CREATE INDEX "workflows_rels_more_choices_pages_id_idx" ON "workflows_rels" USING btree ("more_choices_pages_id");
  CREATE INDEX "workflows_rels_campaign_pages_id_idx" ON "workflows_rels" USING btree ("campaign_pages_id");
  ALTER TABLE "page_layouts" ADD CONSTRAINT "page_layouts_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "page_layouts" ADD CONSTRAINT "page_layouts_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_page_layouts_v" ADD CONSTRAINT "_page_layouts_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_page_layouts_v" ADD CONSTRAINT "_page_layouts_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages" ADD CONSTRAINT "loyalty_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages" ADD CONSTRAINT "loyalty_pages_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages" ADD CONSTRAINT "marketing_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages" ADD CONSTRAINT "marketing_pages_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages" ADD CONSTRAINT "more_choices_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages" ADD CONSTRAINT "more_choices_pages_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_version_created_by_id_users_id_fk" FOREIGN KEY ("version_created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_version_submitted_by_id_users_id_fk" FOREIGN KEY ("version_submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages" ADD CONSTRAINT "campaign_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "campaign_pages" ADD CONSTRAINT "campaign_pages_submitted_by_id_users_id_fk" FOREIGN KEY ("submitted_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_campaign_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_rbac_permissions_fk" FOREIGN KEY ("rbac_permissions_id") REFERENCES "public"."rbac_permissions"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_rbac_roles_fk" FOREIGN KEY ("rbac_roles_id") REFERENCES "public"."rbac_roles"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_reviews_fk" FOREIGN KEY ("reviews_id") REFERENCES "public"."reviews"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_workflows_fk" FOREIGN KEY ("workflows_id") REFERENCES "public"."workflows"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "page_layouts_created_by_idx" ON "page_layouts" USING btree ("created_by_id");
  CREATE INDEX "page_layouts_submitted_by_idx" ON "page_layouts" USING btree ("submitted_by_id");
  CREATE INDEX "_page_layouts_v_version_version_created_by_idx" ON "_page_layouts_v" USING btree ("version_created_by_id");
  CREATE INDEX "_page_layouts_v_version_version_submitted_by_idx" ON "_page_layouts_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "loyalty_pages_created_by_idx" ON "loyalty_pages" USING btree ("created_by_id");
  CREATE INDEX "loyalty_pages_submitted_by_idx" ON "loyalty_pages" USING btree ("submitted_by_id");
  CREATE INDEX "_loyalty_pages_v_version_version_created_by_idx" ON "_loyalty_pages_v" USING btree ("version_created_by_id");
  CREATE INDEX "_loyalty_pages_v_version_version_submitted_by_idx" ON "_loyalty_pages_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "marketing_pages_created_by_idx" ON "marketing_pages" USING btree ("created_by_id");
  CREATE INDEX "marketing_pages_submitted_by_idx" ON "marketing_pages" USING btree ("submitted_by_id");
  CREATE INDEX "_marketing_pages_v_version_version_created_by_idx" ON "_marketing_pages_v" USING btree ("version_created_by_id");
  CREATE INDEX "_marketing_pages_v_version_version_submitted_by_idx" ON "_marketing_pages_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "more_choices_pages_created_by_idx" ON "more_choices_pages" USING btree ("created_by_id");
  CREATE INDEX "more_choices_pages_submitted_by_idx" ON "more_choices_pages" USING btree ("submitted_by_id");
  CREATE INDEX "_more_choices_pages_v_version_version_created_by_idx" ON "_more_choices_pages_v" USING btree ("version_created_by_id");
  CREATE INDEX "_more_choices_pages_v_version_version_submitted_by_idx" ON "_more_choices_pages_v" USING btree ("version_submitted_by_id");
  CREATE INDEX "campaign_pages_created_by_idx" ON "campaign_pages" USING btree ("created_by_id");
  CREATE INDEX "campaign_pages_submitted_by_idx" ON "campaign_pages" USING btree ("submitted_by_id");
  CREATE INDEX "campaign_pages__status_idx" ON "campaign_pages" USING btree ("_status");
  CREATE INDEX "payload_locked_documents_rels_rbac_permissions_id_idx" ON "payload_locked_documents_rels" USING btree ("rbac_permissions_id");
  CREATE INDEX "payload_locked_documents_rels_rbac_roles_id_idx" ON "payload_locked_documents_rels" USING btree ("rbac_roles_id");
  CREATE INDEX "payload_locked_documents_rels_reviews_id_idx" ON "payload_locked_documents_rels" USING btree ("reviews_id");
  CREATE INDEX "payload_locked_documents_rels_workflows_id_idx" ON "payload_locked_documents_rels" USING btree ("workflows_id");`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   ALTER TYPE "public"."enum_campaign_pages_status" ADD VALUE 'archived';
  ALTER TABLE "users_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_hero_images" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_hero" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_item" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_cta_text" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_cta_button" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_cta" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_navigation_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_header" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_card_icon" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_benefit_card" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_image" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_content" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_blocks_promo_banner" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_campaign_pages_v_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "rbac_permissions" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "rbac_roles" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "rbac_roles_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "reviews_feedback" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "reviews" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "reviews_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "workflows_steps" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "workflows" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "workflows_rels" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "users_rels" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_hero_images" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_hero" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_navigation_item" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_cta_text" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_cta_button" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_cta" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_navigation_banner" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_header" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_card_content" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_card_image" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_card" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_card_icon" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_benefit_card" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_image" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_content" CASCADE;
  DROP TABLE "_campaign_pages_v_blocks_promo_banner" CASCADE;
  DROP TABLE "_campaign_pages_v" CASCADE;
  DROP TABLE "_campaign_pages_v_rels" CASCADE;
  DROP TABLE "rbac_permissions" CASCADE;
  DROP TABLE "rbac_roles" CASCADE;
  DROP TABLE "rbac_roles_rels" CASCADE;
  DROP TABLE "reviews_feedback" CASCADE;
  DROP TABLE "reviews" CASCADE;
  DROP TABLE "reviews_rels" CASCADE;
  DROP TABLE "workflows_steps" CASCADE;
  DROP TABLE "workflows" CASCADE;
  DROP TABLE "workflows_rels" CASCADE;
  ALTER TABLE "page_layouts" DROP CONSTRAINT "page_layouts_created_by_id_users_id_fk";
  
  ALTER TABLE "page_layouts" DROP CONSTRAINT "page_layouts_submitted_by_id_users_id_fk";
  
  ALTER TABLE "_page_layouts_v" DROP CONSTRAINT "_page_layouts_v_version_created_by_id_users_id_fk";
  
  ALTER TABLE "_page_layouts_v" DROP CONSTRAINT "_page_layouts_v_version_submitted_by_id_users_id_fk";
  
  ALTER TABLE "loyalty_pages" DROP CONSTRAINT "loyalty_pages_created_by_id_users_id_fk";
  
  ALTER TABLE "loyalty_pages" DROP CONSTRAINT "loyalty_pages_submitted_by_id_users_id_fk";
  
  ALTER TABLE "_loyalty_pages_v" DROP CONSTRAINT "_loyalty_pages_v_version_created_by_id_users_id_fk";
  
  ALTER TABLE "_loyalty_pages_v" DROP CONSTRAINT "_loyalty_pages_v_version_submitted_by_id_users_id_fk";
  
  ALTER TABLE "marketing_pages" DROP CONSTRAINT "marketing_pages_created_by_id_users_id_fk";
  
  ALTER TABLE "marketing_pages" DROP CONSTRAINT "marketing_pages_submitted_by_id_users_id_fk";
  
  ALTER TABLE "_marketing_pages_v" DROP CONSTRAINT "_marketing_pages_v_version_created_by_id_users_id_fk";
  
  ALTER TABLE "_marketing_pages_v" DROP CONSTRAINT "_marketing_pages_v_version_submitted_by_id_users_id_fk";
  
  ALTER TABLE "more_choices_pages" DROP CONSTRAINT "more_choices_pages_created_by_id_users_id_fk";
  
  ALTER TABLE "more_choices_pages" DROP CONSTRAINT "more_choices_pages_submitted_by_id_users_id_fk";
  
  ALTER TABLE "_more_choices_pages_v" DROP CONSTRAINT "_more_choices_pages_v_version_created_by_id_users_id_fk";
  
  ALTER TABLE "_more_choices_pages_v" DROP CONSTRAINT "_more_choices_pages_v_version_submitted_by_id_users_id_fk";
  
  ALTER TABLE "campaign_pages" DROP CONSTRAINT "campaign_pages_created_by_id_users_id_fk";
  
  ALTER TABLE "campaign_pages" DROP CONSTRAINT "campaign_pages_submitted_by_id_users_id_fk";
  
  ALTER TABLE "_camp_info_bar_v" DROP CONSTRAINT "_camp_info_bar_v_parent_id_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_rbac_permissions_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_rbac_roles_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_reviews_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_workflows_fk";
  
  DROP INDEX "page_layouts_created_by_idx";
  DROP INDEX "page_layouts_submitted_by_idx";
  DROP INDEX "_page_layouts_v_version_version_created_by_idx";
  DROP INDEX "_page_layouts_v_version_version_submitted_by_idx";
  DROP INDEX "loyalty_pages_created_by_idx";
  DROP INDEX "loyalty_pages_submitted_by_idx";
  DROP INDEX "_loyalty_pages_v_version_version_created_by_idx";
  DROP INDEX "_loyalty_pages_v_version_version_submitted_by_idx";
  DROP INDEX "marketing_pages_created_by_idx";
  DROP INDEX "marketing_pages_submitted_by_idx";
  DROP INDEX "_marketing_pages_v_version_version_created_by_idx";
  DROP INDEX "_marketing_pages_v_version_version_submitted_by_idx";
  DROP INDEX "more_choices_pages_created_by_idx";
  DROP INDEX "more_choices_pages_submitted_by_idx";
  DROP INDEX "_more_choices_pages_v_version_version_created_by_idx";
  DROP INDEX "_more_choices_pages_v_version_version_submitted_by_idx";
  DROP INDEX "campaign_pages_created_by_idx";
  DROP INDEX "campaign_pages_submitted_by_idx";
  DROP INDEX "campaign_pages__status_idx";
  DROP INDEX "payload_locked_documents_rels_rbac_permissions_id_idx";
  DROP INDEX "payload_locked_documents_rels_rbac_roles_id_idx";
  DROP INDEX "payload_locked_documents_rels_reviews_id_idx";
  DROP INDEX "payload_locked_documents_rels_workflows_id_idx";
  ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" ALTER COLUMN "value" SET NOT NULL;
  ALTER TABLE "campaign_pages_blocks_hero" ALTER COLUMN "variant" SET NOT NULL;
  ALTER TABLE "campaign_pages_blocks_hero" ALTER COLUMN "headline" SET NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_header" ALTER COLUMN "title" SET NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_card_content" ALTER COLUMN "title" SET NOT NULL;
  ALTER TABLE "campaign_pages_blocks_promo_image" ALTER COLUMN "image_id" SET NOT NULL;
  ALTER TABLE "campaign_pages" ALTER COLUMN "title" SET NOT NULL;
  ALTER TABLE "_camp_info_bar_v" ADD CONSTRAINT "_camp_info_bar_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "users" DROP COLUMN "is_admin";
  ALTER TABLE "page_layouts" DROP COLUMN "created_by_id";
  ALTER TABLE "page_layouts" DROP COLUMN "submitted_by_id";
  ALTER TABLE "page_layouts" DROP COLUMN "workflow_status";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_created_by_id";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_submitted_by_id";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_workflow_status";
  ALTER TABLE "loyalty_pages" DROP COLUMN "created_by_id";
  ALTER TABLE "loyalty_pages" DROP COLUMN "submitted_by_id";
  ALTER TABLE "loyalty_pages" DROP COLUMN "workflow_status";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_created_by_id";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_submitted_by_id";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_workflow_status";
  ALTER TABLE "marketing_pages" DROP COLUMN "created_by_id";
  ALTER TABLE "marketing_pages" DROP COLUMN "submitted_by_id";
  ALTER TABLE "marketing_pages" DROP COLUMN "workflow_status";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_created_by_id";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_submitted_by_id";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_workflow_status";
  ALTER TABLE "more_choices_pages" DROP COLUMN "created_by_id";
  ALTER TABLE "more_choices_pages" DROP COLUMN "submitted_by_id";
  ALTER TABLE "more_choices_pages" DROP COLUMN "workflow_status";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_created_by_id";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_submitted_by_id";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_workflow_status";
  ALTER TABLE "campaign_pages" DROP COLUMN "created_by_id";
  ALTER TABLE "campaign_pages" DROP COLUMN "submitted_by_id";
  ALTER TABLE "campaign_pages" DROP COLUMN "workflow_status";
  ALTER TABLE "campaign_pages" DROP COLUMN "_status";
  ALTER TABLE "audit_logs" DROP COLUMN "active_role";
  ALTER TABLE "audit_logs" DROP COLUMN "matched_permission";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "rbac_permissions_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "rbac_roles_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "reviews_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "workflows_id";
  DROP TYPE "public"."enum_page_layouts_workflow_status";
  DROP TYPE "public"."enum__page_layouts_v_version_workflow_status";
  DROP TYPE "public"."enum_loyalty_pages_workflow_status";
  DROP TYPE "public"."enum__loyalty_pages_v_version_workflow_status";
  DROP TYPE "public"."enum_marketing_pages_workflow_status";
  DROP TYPE "public"."enum__marketing_pages_v_version_workflow_status";
  DROP TYPE "public"."enum_more_choices_pages_workflow_status";
  DROP TYPE "public"."enum__more_choices_pages_v_version_workflow_status";
  DROP TYPE "public"."enum_campaign_pages_workflow_status";
  DROP TYPE "public"."enum__campaign_pages_v_blocks_hero_variant";
  DROP TYPE "public"."enum__campaign_pages_v_blocks_promo_card_variant";
  DROP TYPE "public"."enum__campaign_pages_v_blocks_promo_content_layout_type";
  DROP TYPE "public"."enum__campaign_pages_v_version_status";
  DROP TYPE "public"."enum__campaign_pages_v_version_workflow_status";
  DROP TYPE "public"."enum__campaign_pages_v_published_locale";
  DROP TYPE "public"."enum_rbac_permissions_action";
  DROP TYPE "public"."enum_reviews_status";
  DROP TYPE "public"."enum_workflows_steps_step";`)
}
