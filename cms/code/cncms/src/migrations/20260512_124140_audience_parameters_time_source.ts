import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   CREATE TYPE "public"."enum_audience_parameters_source" AS ENUM('wire', 'server');
  CREATE TYPE "public"."enum_audience_parameters_server_provider" AS ENUM('currentDateTime');
  ALTER TYPE "public"."enum_audience_parameters_type" ADD VALUE 'dateTime';
  ALTER TABLE "audience_parameters" ADD COLUMN "source" "enum_audience_parameters_source" DEFAULT 'wire' NOT NULL;
  ALTER TABLE "audience_parameters" ADD COLUMN "server_provider" "enum_audience_parameters_server_provider";`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   ALTER TABLE "audience_parameters" ALTER COLUMN "type" SET DATA TYPE text;
  ALTER TABLE "audience_parameters" ALTER COLUMN "type" SET DEFAULT 'text'::text;
  DROP TYPE "public"."enum_audience_parameters_type";
  CREATE TYPE "public"."enum_audience_parameters_type" AS ENUM('text', 'number', 'boolean', 'enum');
  ALTER TABLE "audience_parameters" ALTER COLUMN "type" SET DEFAULT 'text'::"public"."enum_audience_parameters_type";
  ALTER TABLE "audience_parameters" ALTER COLUMN "type" SET DATA TYPE "public"."enum_audience_parameters_type" USING "type"::"public"."enum_audience_parameters_type";
  ALTER TABLE "audience_parameters" DROP COLUMN "source";
  ALTER TABLE "audience_parameters" DROP COLUMN "server_provider";
  DROP TYPE "public"."enum_audience_parameters_source";
  DROP TYPE "public"."enum_audience_parameters_server_provider";`)
}
