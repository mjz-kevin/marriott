import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TYPE "public"."enum_reviews_review_status" ADD VALUE 'completed';
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE text;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview'::text;
  DROP TYPE "public"."enum_reviews_review_status";
  CREATE TYPE "public"."enum_reviews_review_status" AS ENUM('awaitingReview', 'inReview', 'changesRequested', 'approved');
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview'::"public"."enum_reviews_review_status";
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE "public"."enum_reviews_review_status" USING "review_status"::"public"."enum_reviews_review_status";
  `)
}
