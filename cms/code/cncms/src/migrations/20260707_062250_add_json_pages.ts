import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  CREATE TABLE "json_pages" (
  	"id" serial PRIMARY KEY NOT NULL,
  	"slug" varchar NOT NULL,
  	"slug_lock_ind" boolean DEFAULT true,
  	"created_by_id" integer,
  	"updated_at" timestamp(3) with time zone DEFAULT now() NOT NULL,
  	"created_at" timestamp(3) with time zone DEFAULT now() NOT NULL
  );
  
  CREATE TABLE "json_pages_locales" (
  	"title" varchar NOT NULL,
  	"description" varchar,
  	"content" jsonb,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  ALTER TABLE "payload_locked_documents_rels" ADD COLUMN "json_pages_id" integer;
  ALTER TABLE "json_pages" ADD CONSTRAINT "json_pages_created_by_id_users_id_fk" FOREIGN KEY ("created_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "json_pages_locales" ADD CONSTRAINT "json_pages_locales_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."json_pages"("id") ON DELETE cascade ON UPDATE no action;
  CREATE UNIQUE INDEX "json_pages_slug_idx" ON "json_pages" USING btree ("slug");
  CREATE INDEX "json_pages_created_by_idx" ON "json_pages" USING btree ("created_by_id");
  CREATE INDEX "json_pages_updated_at_idx" ON "json_pages" USING btree ("updated_at");
  CREATE INDEX "json_pages_created_at_idx" ON "json_pages" USING btree ("created_at");
  CREATE UNIQUE INDEX "json_pages_locales_locale_parent_id_unique" ON "json_pages_locales" USING btree ("_locale","_parent_id");
  ALTER TABLE "payload_locked_documents_rels" ADD CONSTRAINT "payload_locked_documents_rels_json_pages_fk" FOREIGN KEY ("json_pages_id") REFERENCES "public"."json_pages"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "payload_locked_documents_rels_json_pages_id_idx" ON "payload_locked_documents_rels" USING btree ("json_pages_id");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "json_pages" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "json_pages_locales" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "json_pages" CASCADE;
  DROP TABLE "json_pages_locales" CASCADE;
  ALTER TABLE "payload_locked_documents_rels" DROP CONSTRAINT "payload_locked_documents_rels_json_pages_fk";
  
  DROP INDEX "payload_locked_documents_rels_json_pages_id_idx";
  ALTER TABLE "payload_locked_documents_rels" DROP COLUMN "json_pages_id";
  `)
}
