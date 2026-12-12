import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
   CREATE TABLE "loyalty_pages_blocks_hero_banner_title_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "loyalty_pages_blocks_hero_banner_title_aud_var_locales" (
  	"value" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" (
  	"value" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_banner_title_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" varchar NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL
  );
  
  CREATE TABLE "sandbox_pages_blocks_hero_banner_title_aud_var_locales" (
  	"value" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" varchar NOT NULL
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_uuid" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" (
  	"value" varchar,
  	"id" serial PRIMARY KEY NOT NULL,
  	"_locale" "_locales" NOT NULL,
  	"_parent_id" integer NOT NULL
  );
  
  DROP INDEX "users_name_idx";
  ALTER TABLE "users" ADD COLUMN "eid" varchar;
  ALTER TABLE "users" ADD COLUMN "first_name" varchar;
  ALTER TABLE "users" ADD COLUMN "last_name" varchar;
  ALTER TABLE "loyalty_pages_blocks_hero_banner_title_aud_var" ADD CONSTRAINT "loyalty_pages_blocks_hero_banner_title_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "loyalty_pages_blocks_hero_banner_title_aud_var_locales" ADD CONSTRAINT "loyalty_pages_blocks_hero_banner_title_aud_var_locales_pa_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."loyalty_pages_blocks_hero_banner_title_aud_var"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var" ADD CONSTRAINT "_loyalty_pages_v_blocks_hero_banner_title_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" ADD CONSTRAINT "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_loyalty_pages_v_blocks_hero_banner_title_aud_var"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_banner_title_aud_var" ADD CONSTRAINT "sandbox_pages_blocks_hero_banner_title_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_hero_banner_title_aud_var_locales" ADD CONSTRAINT "sandbox_pages_blocks_hero_banner_title_aud_var_locales_pa_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages_blocks_hero_banner_title_aud_var"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_banner_title_aud_var_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero_banner"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" ADD CONSTRAINT "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v_blocks_hero_banner_title_aud_var"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "loyalty_pages_blocks_hero_banner_title_aud_var_order_idx" ON "loyalty_pages_blocks_hero_banner_title_aud_var" USING btree ("_order");
  CREATE INDEX "loyalty_pages_blocks_hero_banner_title_aud_var_parent_id_idx" ON "loyalty_pages_blocks_hero_banner_title_aud_var" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "loyalty_pages_blocks_hero_banner_title_aud_var_locales_local" ON "loyalty_pages_blocks_hero_banner_title_aud_var_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_title_aud_var_order_idx" ON "_loyalty_pages_v_blocks_hero_banner_title_aud_var" USING btree ("_order");
  CREATE INDEX "_loyalty_pages_v_blocks_hero_banner_title_aud_var_parent_id_idx" ON "_loyalty_pages_v_blocks_hero_banner_title_aud_var" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales_lo" ON "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_title_aud_var_order_idx" ON "sandbox_pages_blocks_hero_banner_title_aud_var" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_hero_banner_title_aud_var_parent_id_idx" ON "sandbox_pages_blocks_hero_banner_title_aud_var" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "sandbox_pages_blocks_hero_banner_title_aud_var_locales_local" ON "sandbox_pages_blocks_hero_banner_title_aud_var_locales" USING btree ("_locale","_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_title_aud_var_order_idx" ON "_sandbox_pages_v_blocks_hero_banner_title_aud_var" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_hero_banner_title_aud_var_parent_id_idx" ON "_sandbox_pages_v_blocks_hero_banner_title_aud_var" USING btree ("_parent_id");
  CREATE UNIQUE INDEX "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales_lo" ON "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" USING btree ("_locale","_parent_id");
  CREATE UNIQUE INDEX "users_eid_idx" ON "users" USING btree ("eid");
  ALTER TABLE "users" DROP COLUMN "name";`)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
   ALTER TABLE "loyalty_pages_blocks_hero_banner_title_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "loyalty_pages_blocks_hero_banner_title_aud_var_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_hero_banner_title_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "sandbox_pages_blocks_hero_banner_title_aud_var_locales" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var" DISABLE ROW LEVEL SECURITY;
  ALTER TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" DISABLE ROW LEVEL SECURITY;
  DROP TABLE "loyalty_pages_blocks_hero_banner_title_aud_var" CASCADE;
  DROP TABLE "loyalty_pages_blocks_hero_banner_title_aud_var_locales" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var" CASCADE;
  DROP TABLE "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_banner_title_aud_var" CASCADE;
  DROP TABLE "sandbox_pages_blocks_hero_banner_title_aud_var_locales" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" CASCADE;
  DROP INDEX "users_eid_idx";
  ALTER TABLE "users" ADD COLUMN "name" varchar;
  CREATE INDEX "users_name_idx" ON "users" USING btree ("name");
  ALTER TABLE "users" DROP COLUMN "eid";
  ALTER TABLE "users" DROP COLUMN "first_name";
  ALTER TABLE "users" DROP COLUMN "last_name";`)
}
