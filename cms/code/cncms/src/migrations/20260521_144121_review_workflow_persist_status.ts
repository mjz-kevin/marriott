import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   ALTER TYPE "public"."enum_page_layouts_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__page_layouts_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum_legal_pages_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__legal_pages_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum_loyalty_pages_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__loyalty_pages_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum_marketing_pages_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__marketing_pages_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum_more_choices_pages_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__more_choices_pages_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum_campaign_pages_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TYPE "public"."enum__campaign_pages_v_version_workflow_status" ADD VALUE 'awaitingReview' BEFORE 'inReview';
  ALTER TABLE "users_sessions" ALTER COLUMN "expires_at" DROP NOT NULL;
  ALTER TABLE "reviews" ADD COLUMN "last_reviewed_by_id" integer;
  ALTER TABLE "reviews" ADD COLUMN "review_status" varchar DEFAULT 'awaitingReview';
  ALTER TABLE "reviews" ADD CONSTRAINT "reviews_last_reviewed_by_id_users_id_fk" FOREIGN KEY ("last_reviewed_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  CREATE INDEX "reviews_last_reviewed_by_idx" ON "reviews" USING btree ("last_reviewed_by_id");`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   ALTER TABLE "reviews" DROP CONSTRAINT "reviews_last_reviewed_by_id_users_id_fk";
  
  ALTER TABLE "page_layouts" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "page_layouts" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_page_layouts_workflow_status";
  CREATE TYPE "public"."enum_page_layouts_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "page_layouts" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_page_layouts_workflow_status";
  ALTER TABLE "page_layouts" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_page_layouts_workflow_status" USING "workflow_status"::"public"."enum_page_layouts_workflow_status";
  ALTER TABLE "_page_layouts_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_page_layouts_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__page_layouts_v_version_workflow_status";
  CREATE TYPE "public"."enum__page_layouts_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_page_layouts_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__page_layouts_v_version_workflow_status";
  ALTER TABLE "_page_layouts_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__page_layouts_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__page_layouts_v_version_workflow_status";
  ALTER TABLE "legal_pages" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "legal_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_legal_pages_workflow_status";
  CREATE TYPE "public"."enum_legal_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "legal_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_legal_pages_workflow_status";
  ALTER TABLE "legal_pages" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_legal_pages_workflow_status" USING "workflow_status"::"public"."enum_legal_pages_workflow_status";
  ALTER TABLE "_legal_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_legal_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__legal_pages_v_version_workflow_status";
  CREATE TYPE "public"."enum__legal_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_legal_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__legal_pages_v_version_workflow_status";
  ALTER TABLE "_legal_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__legal_pages_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__legal_pages_v_version_workflow_status";
  ALTER TABLE "loyalty_pages" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "loyalty_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_loyalty_pages_workflow_status";
  CREATE TYPE "public"."enum_loyalty_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "loyalty_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_loyalty_pages_workflow_status";
  ALTER TABLE "loyalty_pages" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_loyalty_pages_workflow_status" USING "workflow_status"::"public"."enum_loyalty_pages_workflow_status";
  ALTER TABLE "_loyalty_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_loyalty_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__loyalty_pages_v_version_workflow_status";
  CREATE TYPE "public"."enum__loyalty_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_loyalty_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__loyalty_pages_v_version_workflow_status";
  ALTER TABLE "_loyalty_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__loyalty_pages_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__loyalty_pages_v_version_workflow_status";
  ALTER TABLE "marketing_pages" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "marketing_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_marketing_pages_workflow_status";
  CREATE TYPE "public"."enum_marketing_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "marketing_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_marketing_pages_workflow_status";
  ALTER TABLE "marketing_pages" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_marketing_pages_workflow_status" USING "workflow_status"::"public"."enum_marketing_pages_workflow_status";
  ALTER TABLE "_marketing_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_marketing_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__marketing_pages_v_version_workflow_status";
  CREATE TYPE "public"."enum__marketing_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_marketing_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__marketing_pages_v_version_workflow_status";
  ALTER TABLE "_marketing_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__marketing_pages_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__marketing_pages_v_version_workflow_status";
  ALTER TABLE "more_choices_pages" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "more_choices_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_more_choices_pages_workflow_status";
  CREATE TYPE "public"."enum_more_choices_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "more_choices_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_more_choices_pages_workflow_status";
  ALTER TABLE "more_choices_pages" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_more_choices_pages_workflow_status" USING "workflow_status"::"public"."enum_more_choices_pages_workflow_status";
  ALTER TABLE "_more_choices_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_more_choices_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__more_choices_pages_v_version_workflow_status";
  CREATE TYPE "public"."enum__more_choices_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_more_choices_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__more_choices_pages_v_version_workflow_status";
  ALTER TABLE "_more_choices_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__more_choices_pages_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__more_choices_pages_v_version_workflow_status";
  ALTER TABLE "campaign_pages" ALTER COLUMN "workflow_status" SET DATA TYPE text;
  ALTER TABLE "campaign_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum_campaign_pages_workflow_status";
  CREATE TYPE "public"."enum_campaign_pages_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "campaign_pages" ALTER COLUMN "workflow_status" SET DEFAULT 'draft'::"public"."enum_campaign_pages_workflow_status";
  ALTER TABLE "campaign_pages" ALTER COLUMN "workflow_status" SET DATA TYPE "public"."enum_campaign_pages_workflow_status" USING "workflow_status"::"public"."enum_campaign_pages_workflow_status";
  ALTER TABLE "_campaign_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE text;
  ALTER TABLE "_campaign_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::text;
  DROP TYPE "public"."enum__campaign_pages_v_version_workflow_status";
  CREATE TYPE "public"."enum__campaign_pages_v_version_workflow_status" AS ENUM('draft', 'inReview', 'approved', 'published');
  ALTER TABLE "_campaign_pages_v" ALTER COLUMN "version_workflow_status" SET DEFAULT 'draft'::"public"."enum__campaign_pages_v_version_workflow_status";
  ALTER TABLE "_campaign_pages_v" ALTER COLUMN "version_workflow_status" SET DATA TYPE "public"."enum__campaign_pages_v_version_workflow_status" USING "version_workflow_status"::"public"."enum__campaign_pages_v_version_workflow_status";
  DROP INDEX "reviews_last_reviewed_by_idx";
  ALTER TABLE "users_sessions" ALTER COLUMN "expires_at" SET NOT NULL;
  ALTER TABLE "reviews" DROP COLUMN "last_reviewed_by_id";
  ALTER TABLE "reviews" DROP COLUMN "review_status";`)
}
