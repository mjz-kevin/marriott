import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "admin_announcement" ADD COLUMN "header_image_id" integer;
  ALTER TABLE "admin_announcement" ADD COLUMN "header_image_dark_id" integer;
  ALTER TABLE "admin_announcement" ADD COLUMN "footer_image_id" integer;
  ALTER TABLE "admin_announcement" ADD COLUMN "footer_image_dark_id" integer;
  ALTER TABLE "admin_announcement" ADD CONSTRAINT "admin_announcement_header_image_id_media_id_fk" FOREIGN KEY ("header_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "admin_announcement" ADD CONSTRAINT "admin_announcement_header_image_dark_id_media_id_fk" FOREIGN KEY ("header_image_dark_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "admin_announcement" ADD CONSTRAINT "admin_announcement_footer_image_id_media_id_fk" FOREIGN KEY ("footer_image_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "admin_announcement" ADD CONSTRAINT "admin_announcement_footer_image_dark_id_media_id_fk" FOREIGN KEY ("footer_image_dark_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  CREATE INDEX "admin_announcement_header_header_image_idx" ON "admin_announcement" USING btree ("header_image_id");
  CREATE INDEX "admin_announcement_header_header_image_dark_idx" ON "admin_announcement" USING btree ("header_image_dark_id");
  CREATE INDEX "admin_announcement_footer_footer_image_idx" ON "admin_announcement" USING btree ("footer_image_id");
  CREATE INDEX "admin_announcement_footer_footer_image_dark_idx" ON "admin_announcement" USING btree ("footer_image_dark_id");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "admin_announcement" DROP CONSTRAINT "admin_announcement_header_image_id_media_id_fk";
  
  ALTER TABLE "admin_announcement" DROP CONSTRAINT "admin_announcement_header_image_dark_id_media_id_fk";
  
  ALTER TABLE "admin_announcement" DROP CONSTRAINT "admin_announcement_footer_image_id_media_id_fk";
  
  ALTER TABLE "admin_announcement" DROP CONSTRAINT "admin_announcement_footer_image_dark_id_media_id_fk";
  
  DROP INDEX "admin_announcement_header_header_image_idx";
  DROP INDEX "admin_announcement_header_header_image_dark_idx";
  DROP INDEX "admin_announcement_footer_footer_image_idx";
  DROP INDEX "admin_announcement_footer_footer_image_dark_idx";
  ALTER TABLE "admin_announcement" DROP COLUMN "header_image_id";
  ALTER TABLE "admin_announcement" DROP COLUMN "header_image_dark_id";
  ALTER TABLE "admin_announcement" DROP COLUMN "footer_image_id";
  ALTER TABLE "admin_announcement" DROP COLUMN "footer_image_dark_id";
  `)
}
