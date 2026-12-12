import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_thumbnail_filename" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_horizontal_filename" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_wide_vertical_filename" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_horizontal_filename" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_classic_vertical_filename" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_square_url" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_square_width" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_square_height" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_square_mime_type" varchar;
  ALTER TABLE "media" ADD COLUMN "sizes_square_filesize" numeric;
  ALTER TABLE "media" ADD COLUMN "sizes_square_filename" varchar;
  CREATE INDEX "media_sizes_thumbnail_sizes_thumbnail_filename_idx" ON "media" USING btree ("sizes_thumbnail_filename");
  CREATE INDEX "media_sizes_wide_horizontal_sizes_wide_horizontal_filena_idx" ON "media" USING btree ("sizes_wide_horizontal_filename");
  CREATE INDEX "media_sizes_wide_vertical_sizes_wide_vertical_filename_idx" ON "media" USING btree ("sizes_wide_vertical_filename");
  CREATE INDEX "media_sizes_classic_horizontal_sizes_classic_horizontal__idx" ON "media" USING btree ("sizes_classic_horizontal_filename");
  CREATE INDEX "media_sizes_classic_vertical_sizes_classic_vertical_file_idx" ON "media" USING btree ("sizes_classic_vertical_filename");
  CREATE INDEX "media_sizes_square_sizes_square_filename_idx" ON "media" USING btree ("sizes_square_filename");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  DROP INDEX "media_sizes_thumbnail_sizes_thumbnail_filename_idx";
  DROP INDEX "media_sizes_wide_horizontal_sizes_wide_horizontal_filena_idx";
  DROP INDEX "media_sizes_wide_vertical_sizes_wide_vertical_filename_idx";
  DROP INDEX "media_sizes_classic_horizontal_sizes_classic_horizontal__idx";
  DROP INDEX "media_sizes_classic_vertical_sizes_classic_vertical_file_idx";
  DROP INDEX "media_sizes_square_sizes_square_filename_idx";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_url";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_width";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_height";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_thumbnail_filename";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_url";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_width";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_height";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_horizontal_filename";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_url";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_width";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_height";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_wide_vertical_filename";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_url";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_width";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_height";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_horizontal_filename";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_url";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_width";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_height";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_classic_vertical_filename";
  ALTER TABLE "media" DROP COLUMN "sizes_square_url";
  ALTER TABLE "media" DROP COLUMN "sizes_square_width";
  ALTER TABLE "media" DROP COLUMN "sizes_square_height";
  ALTER TABLE "media" DROP COLUMN "sizes_square_mime_type";
  ALTER TABLE "media" DROP COLUMN "sizes_square_filesize";
  ALTER TABLE "media" DROP COLUMN "sizes_square_filename";
  `)
}
