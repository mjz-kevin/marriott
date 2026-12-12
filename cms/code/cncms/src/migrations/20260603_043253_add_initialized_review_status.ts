import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  // Cannot use ALTER TYPE ADD VALUE + reference it in the same transaction.
  // Use drop-and-recreate pattern instead.
  // Must drop default first — it references the enum type and blocks DROP TYPE.
  await db.execute(sql`
  ALTER TABLE "reviews" ALTER COLUMN "review_status" DROP DEFAULT;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE text;
  DROP TYPE "public"."enum_reviews_review_status";
  CREATE TYPE "public"."enum_reviews_review_status" AS ENUM('initialized', 'awaitingReview', 'inReview', 'changesRequested', 'approved', 'completed');
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'initialized'::"public"."enum_reviews_review_status";
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE "public"."enum_reviews_review_status" USING "review_status"::"public"."enum_reviews_review_status";
  `)

  // Backfill: pre-staged reviews (plugin status = awaitingRequest) that have not
  // yet been submitted for review should use the new 'initialized' status.
  await db.execute(sql`
  UPDATE "reviews"
  SET "review_status" = 'initialized'
  WHERE "status" = 'awaitingRequest'
    AND "review_status" = 'awaitingReview';
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  // Convert 'initialized' rows back to 'awaitingReview' before dropping the enum value
  await db.execute(sql`
  UPDATE "reviews"
  SET "review_status" = 'awaitingReview'
  WHERE "review_status" = 'initialized';
  `)

  await db.execute(sql`
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE text;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview'::text;
  DROP TYPE "public"."enum_reviews_review_status";
  CREATE TYPE "public"."enum_reviews_review_status" AS ENUM('awaitingReview', 'inReview', 'changesRequested', 'approved', 'completed');
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview'::"public"."enum_reviews_review_status";
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE "public"."enum_reviews_review_status" USING "review_status"::"public"."enum_reviews_review_status";
  `)
}
