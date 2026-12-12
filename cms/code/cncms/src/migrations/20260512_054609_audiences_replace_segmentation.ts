import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."enum_audience_parameters_type" AS ENUM('text', 'number', 'boolean', 'enum');
  CREATE TABLE "loyalty_pages_sections_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_version_sections_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "marketing_pages_sections_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_version_sections_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_hero_headline_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_headline_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_headline_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" varchar,
  	"_uuid" varchar
  );
  
  CREATE TABLE "audiences" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"name" varchar NOT NULL,
  	"description" varchar,
  	"active_ind" boolean DEFAULT true,
  	"rules" jsonb NOT NULL,
  	"slug" varchar,
  	"slug_lock_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "audience_parameters_options" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar
  );
  
  CREATE TABLE "audience_parameters_options_locales" (
  	"label" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "audience_parameters" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"key" varchar NOT NULL,
  	"type" "enum_audience_parameters_type" DEFAULT 'text' NOT NULL,
  	"active_ind" boolean DEFAULT true,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "audience_parameters_locales" (
  	"label" varchar NOT NULL,
  	"description" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  ALTER TABLE "loyalty_pages_sections_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_loyalty_pages_v_version_sections_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "marketing_pages_sections_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_marketing_pages_v_version_sections_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_hero_headline_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_hero_headline_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "segments_criteria" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "segments" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "segments_rels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_levels" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_levels_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_points_ranges" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_points_ranges_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_nights_next_level" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_nights_next_level_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_days_since_joining" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "member_days_since_joining_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "geo_countries" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "geo_countries_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "geo_cities" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "geo_cities_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "profile_countries" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "profile_countries_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "provinces" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "provinces_locales" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "loyalty_pages_sections_seg_var" CASCADE;
  DROP TABLE "_loyalty_pages_v_version_sections_seg_var" CASCADE;
  DROP TABLE "marketing_pages_sections_seg_var" CASCADE;
  DROP TABLE "_marketing_pages_v_version_sections_seg_var" CASCADE;
  DROP TABLE "campaign_pages_blocks_hero_headline_seg_var" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_headline_seg_var" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" CASCADE;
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
  ALTER TABLE "loyalty_pages_rels" DROP CONSTRAINT IF EXISTS "loyalty_pages_rels_segments_fk";
  
  ALTER TABLE "_loyalty_pages_v_rels" DROP CONSTRAINT IF EXISTS "_loyalty_pages_v_rels_segments_fk";
  
  ALTER TABLE "marketing_pages_rels" DROP CONSTRAINT IF EXISTS "marketing_pages_rels_segments_fk";
  
  ALTER TABLE "_marketing_pages_v_rels" DROP CONSTRAINT IF EXISTS "_marketing_pages_v_rels_segments_fk";
  
  ALTER TABLE "campaign_pages_rels" DROP CONSTRAINT IF EXISTS "campaign_pages_rels_segments_fk";
  
  ALTER TABLE "sandbox_pages_rels" DROP CONSTRAINT IF EXISTS "sandbox_pages_rels_segments_fk";
  
  ALTER TABLE "_sandbox_pages_v_rels" DROP CONSTRAINT IF EXISTS "_sandbox_pages_v_rels_segments_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_segments_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_member_levels_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_member_points_ranges_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_member_nights_next_level_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_member_days_since_joining_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_geo_countries_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_geo_cities_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_profile_countries_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_provinces_fk";
  
  DROP INDEX IF EXISTS "loyalty_pages_rels_segments_id_idx";
  DROP INDEX IF EXISTS "_loyalty_pages_v_rels_segments_id_idx";
  DROP INDEX IF EXISTS "marketing_pages_rels_segments_id_idx";
  DROP INDEX IF EXISTS "_marketing_pages_v_rels_segments_id_idx";
  DROP INDEX IF EXISTS "campaign_pages_rels_segments_id_idx";
  DROP INDEX IF EXISTS "sandbox_pages_rels_segments_id_idx";
  DROP INDEX IF EXISTS "_sandbox_pages_v_rels_segments_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_segments_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_member_levels_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_member_points_ranges_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_member_nights_next_level_i_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_member_days_since_joining__idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_geo_countries_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_geo_cities_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_profile_countries_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_provinces_id_idx";
  ALTER TABLE "loyalty_pages_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "_loyalty_pages_v_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "marketing_pages_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "_marketing_pages_v_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "campaign_pages_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "sandbox_pages_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "_sandbox_pages_v_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "audiences_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "audience_parameters_id" integer;
  ALTER TABLE "loyalty_pages_sections_aud_var" ADD CONSTRAINT "loyalty_pages_sections_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_version_sections_aud_var" ADD CONSTRAINT "_loyalty_pages_v_version_sections_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_sections_aud_var" ADD CONSTRAINT "marketing_pages_sections_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_sections_aud_var" ADD CONSTRAINT "_marketing_pages_v_version_sections_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" ADD CONSTRAINT "campaign_pages_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_headline_aud_var" ADD CONSTRAINT "sandbox_pages_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_headline_aud_var" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_headline_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "audience_parameters_options" ADD CONSTRAINT "audience_parameters_options_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."audience_parameters"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "audience_parameters_options_locales" ADD CONSTRAINT "audience_parameters_options_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."audience_parameters_options"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "audience_parameters_locales" ADD CONSTRAINT "audience_parameters_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."audience_parameters"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "loyalty_pages_sections_aud_var_order_idx" ON "loyalty_pages_sections_aud_var" USING btree ("_order");
  CREATE INDEX "loyalty_pages_sections_aud_var_parent_id_idx" ON "loyalty_pages_sections_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_version_sections_aud_var_order_idx" ON "_loyalty_pages_v_version_sections_aud_var" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_version_sections_aud_var_parent_id_idx" ON "_loyalty_pages_v_version_sections_aud_var" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_sections_aud_var_order_idx" ON "marketing_pages_sections_aud_var" USING btree ("_order");
  CREATE INDEX "marketing_pages_sections_aud_var_parent_id_idx" ON "marketing_pages_sections_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_version_sections_aud_var_order_idx" ON "_marketing_pages_v_version_sections_aud_var" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_version_sections_aud_var_parent_id_idx" ON "_marketing_pages_v_version_sections_aud_var" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_headline_aud_var_order_idx" ON "campaign_pages_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_headline_aud_var_parent_id_idx" ON "campaign_pages_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_aud_var_order_idx" ON "sandbox_pages_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_aud_var_parent_id_idx" ON "sandbox_pages_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_aud_var_order_idx" ON "_sandbox_pages_v_blocks_hero_headline_aud_var" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_aud_var_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_headline_aud_var" USING btree ("_parent_id");
  CREATE INDEX "audiences_slug_idx" ON "audiences" USING btree ("slug");
  CREATE INDEX "audiences_updated_at_idx" ON "audiences" USING btree ("updated_at");
  CREATE INDEX "audiences_created_at_idx" ON "audiences" USING btree ("created_at");
  CREATE INDEX "audience_parameters_options_order_idx" ON "audience_parameters_options" USING btree ("_order");
  CREATE INDEX "audience_parameters_options_parent_id_idx" ON "audience_parameters_options" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "audience_parameters_options_locales_locale_parent_id_unique" ON "audience_parameters_options_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "audience_parameters_key_idx" ON "audience_parameters" USING btree ("key");
  CREATE INDEX "audience_parameters_updated_at_idx" ON "audience_parameters" USING btree ("updated_at");
  CREATE INDEX "audience_parameters_created_at_idx" ON "audience_parameters" USING btree ("created_at");
  CREATE UNIQUE INDEX "audience_parameters_locales_locale_parent_id_unique" ON "audience_parameters_locales" USING btree ("_locale","_parent_id");
  ALTER TABLE "loyalty_pages_rels" ADD CONSTRAINT "loyalty_pages_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_rels" ADD CONSTRAINT "_loyalty_pages_v_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_rels" ADD CONSTRAINT "marketing_pages_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_rels" ADD CONSTRAINT "_marketing_pages_v_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_rels" ADD CONSTRAINT "sandbox_pages_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_rels" ADD CONSTRAINT "_sandbox_pages_v_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_audiences_fk" FOREIGN KEY ("audiences_id") REFERENCES "public"."audiences"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_audience_parameters_fk" FOREIGN KEY ("audience_parameters_id") REFERENCES "public"."audience_parameters"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "loyalty_pages_rels_audiences_id_idx" ON "loyalty_pages_rels" USING btree ("audiences_id");
  CREATE INDEX "_loyalty_pages_v_rels_audiences_id_idx" ON "_loyalty_pages_v_rels" USING btree ("audiences_id");
  CREATE INDEX "marketing_pages_rels_audiences_id_idx" ON "marketing_pages_rels" USING btree ("audiences_id");
  CREATE INDEX "_marketing_pages_v_rels_audiences_id_idx" ON "_marketing_pages_v_rels" USING btree ("audiences_id");
  CREATE INDEX "campaign_pages_rels_audiences_id_idx" ON "campaign_pages_rels" USING btree ("audiences_id");
  CREATE INDEX "sandbox_pages_rels_audiences_id_idx" ON "sandbox_pages_rels" USING btree ("audiences_id");
  CREATE INDEX "_sandbox_pages_v_rels_audiences_id_idx" ON "_sandbox_pages_v_rels" USING btree ("audiences_id");
  CREATE INDEX "payload_locked_documents_rels_audiences_id_idx" ON "payload_locked_documents_rels" USING btree ("audiences_id");
  CREATE INDEX "payload_locked_documents_rels_audience_parameters_id_idx" ON "payload_locked_documents_rels" USING btree ("audience_parameters_id");
  ALTER TABLE "loyalty_pages_rels" DROP COLUMN "segments_id";
  ALTER TABLE "_loyalty_pages_v_rels" DROP COLUMN "segments_id";
  ALTER TABLE "marketing_pages_rels" DROP COLUMN "segments_id";
  ALTER TABLE "_marketing_pages_v_rels" DROP COLUMN "segments_id";
  ALTER TABLE "campaign_pages_rels" DROP COLUMN "segments_id";
  ALTER TABLE "sandbox_pages_rels" DROP COLUMN "segments_id";
  ALTER TABLE "_sandbox_pages_v_rels" DROP COLUMN "segments_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "segments_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "member_levels_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "member_points_ranges_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "member_nights_next_level_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "member_days_since_joining_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "geo_countries_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "geo_cities_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "profile_countries_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "provinces_id";
  DROP TYPE IF EXISTS "public"."enum_segments_criteria_dimension";`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."enum_segments_criteria_dimension" AS ENUM('memberLevel', 'memberPointsRange', 'memberNightsNextLevel', 'memberDaysSinceJoining', 'geoCountry', 'geoCity', 'profileCountry', 'province');
  CREATE TABLE "loyalty_pages_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_version_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "marketing_pages_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "_marketing_pages_v_version_sections_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "campaign_pages_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"value" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"value" varchar,
  	"_uuid" varchar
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
  
  ALTER TABLE "loyalty_pages_sections_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_loyalty_pages_v_version_sections_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "marketing_pages_sections_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_marketing_pages_v_version_sections_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "campaign_pages_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_headline_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "audiences" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "audience_parameters_options" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "audience_parameters_options_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "audience_parameters" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "audience_parameters_locales" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "loyalty_pages_sections_aud_var" CASCADE;
  DROP TABLE "_loyalty_pages_v_version_sections_aud_var" CASCADE;
  DROP TABLE "marketing_pages_sections_aud_var" CASCADE;
  DROP TABLE "_marketing_pages_v_version_sections_aud_var" CASCADE;
  DROP TABLE "campaign_pages_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_headline_aud_var" CASCADE;
  DROP TABLE "audiences" CASCADE;
  DROP TABLE "audience_parameters_options" CASCADE;
  DROP TABLE "audience_parameters_options_locales" CASCADE;
  DROP TABLE "audience_parameters" CASCADE;
  DROP TABLE "audience_parameters_locales" CASCADE;
  ALTER TABLE "loyalty_pages_rels" DROP CONSTRAINT IF EXISTS "loyalty_pages_rels_audiences_fk";
  
  ALTER TABLE "_loyalty_pages_v_rels" DROP CONSTRAINT IF EXISTS "_loyalty_pages_v_rels_audiences_fk";
  
  ALTER TABLE "marketing_pages_rels" DROP CONSTRAINT IF EXISTS "marketing_pages_rels_audiences_fk";
  
  ALTER TABLE "_marketing_pages_v_rels" DROP CONSTRAINT IF EXISTS "_marketing_pages_v_rels_audiences_fk";
  
  ALTER TABLE "campaign_pages_rels" DROP CONSTRAINT IF EXISTS "campaign_pages_rels_audiences_fk";
  
  ALTER TABLE "sandbox_pages_rels" DROP CONSTRAINT IF EXISTS "sandbox_pages_rels_audiences_fk";
  
  ALTER TABLE "_sandbox_pages_v_rels" DROP CONSTRAINT IF EXISTS "_sandbox_pages_v_rels_audiences_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_audiences_fk";
  
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT IF EXISTS "payload_locked_documents_rels_audience_parameters_fk";
  
  DROP INDEX IF EXISTS "loyalty_pages_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "_loyalty_pages_v_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "marketing_pages_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "_marketing_pages_v_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "campaign_pages_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "sandbox_pages_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "_sandbox_pages_v_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_audiences_id_idx";
  DROP INDEX IF EXISTS "payload_locked_documents_rels_audience_parameters_id_idx";
  ALTER TABLE "loyalty_pages_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "_loyalty_pages_v_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "marketing_pages_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "_marketing_pages_v_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "campaign_pages_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "sandbox_pages_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "_sandbox_pages_v_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "segments_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "member_levels_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "member_points_ranges_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "member_nights_next_level_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "member_days_since_joining_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "geo_countries_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "geo_cities_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "profile_countries_id" integer;
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "provinces_id" integer;
  ALTER TABLE "loyalty_pages_sections_seg_var" ADD CONSTRAINT "loyalty_pages_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_version_sections_seg_var" ADD CONSTRAINT "_loyalty_pages_v_version_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_sections_seg_var" ADD CONSTRAINT "marketing_pages_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."marketing_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_version_sections_seg_var" ADD CONSTRAINT "_marketing_pages_v_version_sections_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_marketing_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_blocks_hero_headline_seg_var" ADD CONSTRAINT "campaign_pages_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."campaign_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_headline_seg_var" ADD CONSTRAINT "sandbox_pages_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_headline_seg_var" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_headline_seg_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero"("id") ON DELETE cascade ON UPDATE no action;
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
  CREATE INDEX "loyalty_pages_sections_seg_var_order_idx" ON "loyalty_pages_sections_seg_var" USING btree ("_order");
  CREATE INDEX "loyalty_pages_sections_seg_var_parent_id_idx" ON "loyalty_pages_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_loyalty_pages_v_version_sections_seg_var_order_idx" ON "_loyalty_pages_v_version_sections_seg_var" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_version_sections_seg_var_parent_id_idx" ON "_loyalty_pages_v_version_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "marketing_pages_sections_seg_var_order_idx" ON "marketing_pages_sections_seg_var" USING btree ("_order");
  CREATE INDEX "marketing_pages_sections_seg_var_parent_id_idx" ON "marketing_pages_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_marketing_pages_v_version_sections_seg_var_order_idx" ON "_marketing_pages_v_version_sections_seg_var" USING btree ("_order");
  CREATE INDEX "_marketing_pages_v_version_sections_seg_var_parent_id_idx" ON "_marketing_pages_v_version_sections_seg_var" USING btree ("_parent_id");
  CREATE INDEX "campaign_pages_blocks_hero_headline_seg_var_order_idx" ON "campaign_pages_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "campaign_pages_blocks_hero_headline_seg_var_parent_id_idx" ON "campaign_pages_blocks_hero_headline_seg_var" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_seg_var_order_idx" ON "sandbox_pages_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_headline_seg_var_parent_id_idx" ON "sandbox_pages_blocks_hero_headline_seg_var" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_seg_var_order_idx" ON "_sandbox_pages_v_blocks_hero_headline_seg_var" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_headline_seg_var_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_headline_seg_var" USING btree ("_parent_id");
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
  ALTER TABLE "loyalty_pages_rels" ADD CONSTRAINT "loyalty_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_rels" ADD CONSTRAINT "_loyalty_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "marketing_pages_rels" ADD CONSTRAINT "marketing_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v_rels" ADD CONSTRAINT "_marketing_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "campaign_pages_rels" ADD CONSTRAINT "campaign_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_rels" ADD CONSTRAINT "sandbox_pages_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_rels" ADD CONSTRAINT "_sandbox_pages_v_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_segments_fk" FOREIGN KEY ("segments_id") REFERENCES "public"."segments"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_levels_fk" FOREIGN KEY ("member_levels_id") REFERENCES "public"."member_levels"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_points_ranges_fk" FOREIGN KEY ("member_points_ranges_id") REFERENCES "public"."member_points_ranges"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_nights_next_level_fk" FOREIGN KEY ("member_nights_next_level_id") REFERENCES "public"."member_nights_next_level"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_member_days_since_joining_fk" FOREIGN KEY ("member_days_since_joining_id") REFERENCES "public"."member_days_since_joining"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_geo_countries_fk" FOREIGN KEY ("geo_countries_id") REFERENCES "public"."geo_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_geo_cities_fk" FOREIGN KEY ("geo_cities_id") REFERENCES "public"."geo_cities"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_profile_countries_fk" FOREIGN KEY ("profile_countries_id") REFERENCES "public"."profile_countries"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_provinces_fk" FOREIGN KEY ("provinces_id") REFERENCES "public"."provinces"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "loyalty_pages_rels_segments_id_idx" ON "loyalty_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_loyalty_pages_v_rels_segments_id_idx" ON "_loyalty_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "marketing_pages_rels_segments_id_idx" ON "marketing_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_marketing_pages_v_rels_segments_id_idx" ON "_marketing_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "campaign_pages_rels_segments_id_idx" ON "campaign_pages_rels" USING btree ("segments_id");
  CREATE INDEX "sandbox_pages_rels_segments_id_idx" ON "sandbox_pages_rels" USING btree ("segments_id");
  CREATE INDEX "_sandbox_pages_v_rels_segments_id_idx" ON "_sandbox_pages_v_rels" USING btree ("segments_id");
  CREATE INDEX "payload_locked_documents_rels_segments_id_idx" ON "payload_locked_documents_rels" USING btree ("segments_id");
  CREATE INDEX "payload_locked_documents_rels_member_levels_id_idx" ON "payload_locked_documents_rels" USING btree ("member_levels_id");
  CREATE INDEX "payload_locked_documents_rels_member_points_ranges_id_idx" ON "payload_locked_documents_rels" USING btree ("member_points_ranges_id");
  CREATE INDEX "payload_locked_documents_rels_member_nights_next_level_i_idx" ON "payload_locked_documents_rels" USING btree ("member_nights_next_level_id");
  CREATE INDEX "payload_locked_documents_rels_member_days_since_joining__idx" ON "payload_locked_documents_rels" USING btree ("member_days_since_joining_id");
  CREATE INDEX "payload_locked_documents_rels_geo_countries_id_idx" ON "payload_locked_documents_rels" USING btree ("geo_countries_id");
  CREATE INDEX "payload_locked_documents_rels_geo_cities_id_idx" ON "payload_locked_documents_rels" USING btree ("geo_cities_id");
  CREATE INDEX "payload_locked_documents_rels_profile_countries_id_idx" ON "payload_locked_documents_rels" USING btree ("profile_countries_id");
  CREATE INDEX "payload_locked_documents_rels_provinces_id_idx" ON "payload_locked_documents_rels" USING btree ("provinces_id");
  ALTER TABLE "loyalty_pages_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "_loyalty_pages_v_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "marketing_pages_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "_marketing_pages_v_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "campaign_pages_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "sandbox_pages_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "_sandbox_pages_v_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "audiences_id";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "audience_parameters_id";
  DROP TYPE "public"."enum_audience_parameters_type";`)
}
