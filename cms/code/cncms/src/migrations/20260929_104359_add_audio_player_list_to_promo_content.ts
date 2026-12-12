import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  CREATE TABLE "sandbox_pages_blocks_audio_player" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"audio_id" integer,
  	"duration" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "sandbox_pages_blks_audio_player_list" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_v_blocks_audio_player" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"audio_id" integer,
  	"duration" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_sandbox_pages_blks_audio_player_list_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blocks_audio_player" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"audio_id" integer,
  	"duration" numeric,
  	"block_name" varchar
  );
  
  CREATE TABLE "camp_templates_blks_audio_player_list" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" varchar PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_v_blocks_audio_player" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"subtitle" varchar,
  	"audio_id" integer,
  	"duration" numeric,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  CREATE TABLE "_camp_templates_blks_audio_player_list_v" (
  	"_order" integer NOT NULL,
  	"_parent_id" integer NOT NULL,
  	"_path" text NOT NULL,
  	"id" serial PRIMARY KEY NOT NULL,
  	"title" varchar,
  	"description" varchar,
  	"_uuid" varchar,
  	"block_name" varchar
  );
  
  ALTER TABLE "sandbox_pages_blocks_audio_player" ADD CONSTRAINT "sandbox_pages_blocks_audio_player_audio_id_media_id_fk" FOREIGN KEY ("audio_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blocks_audio_player" ADD CONSTRAINT "sandbox_pages_blocks_audio_player_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "sandbox_pages_blks_audio_player_list" ADD CONSTRAINT "sandbox_pages_blks_audio_player_list_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."sandbox_pages"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_audio_player" ADD CONSTRAINT "_sandbox_pages_v_blocks_audio_player_audio_id_media_id_fk" FOREIGN KEY ("audio_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_v_blocks_audio_player" ADD CONSTRAINT "_sandbox_pages_v_blocks_audio_player_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_sandbox_pages_blks_audio_player_list_v" ADD CONSTRAINT "_sandbox_pages_blks_audio_player_list_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_sandbox_pages_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_audio_player" ADD CONSTRAINT "camp_templates_blocks_audio_player_audio_id_media_id_fk" FOREIGN KEY ("audio_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates_blocks_audio_player" ADD CONSTRAINT "camp_templates_blocks_audio_player_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "camp_templates_blks_audio_player_list" ADD CONSTRAINT "camp_templates_blks_audio_player_list_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."camp_templates"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_audio_player" ADD CONSTRAINT "_camp_templates_v_blocks_audio_player_audio_id_media_id_fk" FOREIGN KEY ("audio_id") REFERENCES "public"."media"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v_blocks_audio_player" ADD CONSTRAINT "_camp_templates_v_blocks_audio_player_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  ALTER TABLE "_camp_templates_blks_audio_player_list_v" ADD CONSTRAINT "_camp_templates_blks_audio_player_list_v_parent_id_fk" FOREIGN KEY ("_parent_id") REFERENCES "public"."_camp_templates_v"("id") ON DELETE cascade ON UPDATE no action;
  CREATE INDEX "sandbox_pages_blocks_audio_player_order_idx" ON "sandbox_pages_blocks_audio_player" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blocks_audio_player_parent_id_idx" ON "sandbox_pages_blocks_audio_player" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blocks_audio_player_path_idx" ON "sandbox_pages_blocks_audio_player" USING btree ("_path");
  CREATE INDEX "sandbox_pages_blocks_audio_player_audio_idx" ON "sandbox_pages_blocks_audio_player" USING btree ("audio_id");
  CREATE INDEX "sandbox_pages_blks_audio_player_list_order_idx" ON "sandbox_pages_blks_audio_player_list" USING btree ("_order");
  CREATE INDEX "sandbox_pages_blks_audio_player_list_parent_id_idx" ON "sandbox_pages_blks_audio_player_list" USING btree ("_parent_id");
  CREATE INDEX "sandbox_pages_blks_audio_player_list_path_idx" ON "sandbox_pages_blks_audio_player_list" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_audio_player_order_idx" ON "_sandbox_pages_v_blocks_audio_player" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_v_blocks_audio_player_parent_id_idx" ON "_sandbox_pages_v_blocks_audio_player" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_v_blocks_audio_player_path_idx" ON "_sandbox_pages_v_blocks_audio_player" USING btree ("_path");
  CREATE INDEX "_sandbox_pages_v_blocks_audio_player_audio_idx" ON "_sandbox_pages_v_blocks_audio_player" USING btree ("audio_id");
  CREATE INDEX "_sandbox_pages_blks_audio_player_list_v_order_idx" ON "_sandbox_pages_blks_audio_player_list_v" USING btree ("_order");
  CREATE INDEX "_sandbox_pages_blks_audio_player_list_v_parent_id_idx" ON "_sandbox_pages_blks_audio_player_list_v" USING btree ("_parent_id");
  CREATE INDEX "_sandbox_pages_blks_audio_player_list_v_path_idx" ON "_sandbox_pages_blks_audio_player_list_v" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_audio_player_order_idx" ON "camp_templates_blocks_audio_player" USING btree ("_order");
  CREATE INDEX "camp_templates_blocks_audio_player_parent_id_idx" ON "camp_templates_blocks_audio_player" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blocks_audio_player_path_idx" ON "camp_templates_blocks_audio_player" USING btree ("_path");
  CREATE INDEX "camp_templates_blocks_audio_player_audio_idx" ON "camp_templates_blocks_audio_player" USING btree ("audio_id");
  CREATE INDEX "camp_templates_blks_audio_player_list_order_idx" ON "camp_templates_blks_audio_player_list" USING btree ("_order");
  CREATE INDEX "camp_templates_blks_audio_player_list_parent_id_idx" ON "camp_templates_blks_audio_player_list" USING btree ("_parent_id");
  CREATE INDEX "camp_templates_blks_audio_player_list_path_idx" ON "camp_templates_blks_audio_player_list" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_audio_player_order_idx" ON "_camp_templates_v_blocks_audio_player" USING btree ("_order");
  CREATE INDEX "_camp_templates_v_blocks_audio_player_parent_id_idx" ON "_camp_templates_v_blocks_audio_player" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_v_blocks_audio_player_path_idx" ON "_camp_templates_v_blocks_audio_player" USING btree ("_path");
  CREATE INDEX "_camp_templates_v_blocks_audio_player_audio_idx" ON "_camp_templates_v_blocks_audio_player" USING btree ("audio_id");
  CREATE INDEX "_camp_templates_blks_audio_player_list_v_order_idx" ON "_camp_templates_blks_audio_player_list_v" USING btree ("_order");
  CREATE INDEX "_camp_templates_blks_audio_player_list_v_parent_id_idx" ON "_camp_templates_blks_audio_player_list_v" USING btree ("_parent_id");
  CREATE INDEX "_camp_templates_blks_audio_player_list_v_path_idx" ON "_camp_templates_blks_audio_player_list_v" USING btree ("_path");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  DROP TABLE "sandbox_pages_blocks_audio_player" CASCADE;
  DROP TABLE "sandbox_pages_blks_audio_player_list" CASCADE;
  DROP TABLE "_sandbox_pages_v_blocks_audio_player" CASCADE;
  DROP TABLE "_sandbox_pages_blks_audio_player_list_v" CASCADE;
  DROP TABLE "camp_templates_blocks_audio_player" CASCADE;
  DROP TABLE "camp_templates_blks_audio_player_list" CASCADE;
  DROP TABLE "_camp_templates_v_blocks_audio_player" CASCADE;
  DROP TABLE "_camp_templates_blks_audio_player_list_v" CASCADE;
  `)
}
