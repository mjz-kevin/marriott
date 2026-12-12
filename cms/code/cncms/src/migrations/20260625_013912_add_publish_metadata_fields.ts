import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "loyalty_pages" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "loyalty_pages" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "loyalty_pages" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_loyalty_pages_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "marketing_pages" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "marketing_pages" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "marketing_pages" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_marketing_pages_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "camp_templates" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "camp_templates" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "camp_templates" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_camp_templates_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_camp_templates_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_camp_templates_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "more_choices_pages" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "more_choices_pages" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "more_choices_pages" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_more_choices_pages_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "legal_pages" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "legal_pages" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "legal_pages" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_legal_pages_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_legal_pages_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_legal_pages_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "page_layouts" ADD COLUMN "last_updated_by_id" integer;
  ALTER TABLE "page_layouts" ADD COLUMN "last_published_by_id" integer;
  ALTER TABLE "page_layouts" ADD COLUMN "last_published_at" timestamp(3) with time zone;
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_last_updated_by_id" integer;
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_last_published_by_id" integer;
  ALTER TABLE "_page_layouts_v" ADD COLUMN "version_last_published_at" timestamp(3) with time zone;
  ALTER TABLE "loyalty_pages" ADD CONSTRAINT "loyalty_pages_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "loyalty_pages" ADD CONSTRAINT "loyalty_pages_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_loyalty_pages_v" ADD CONSTRAINT "_loyalty_pages_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages" ADD CONSTRAINT "marketing_pages_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "marketing_pages" ADD CONSTRAINT "marketing_pages_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_marketing_pages_v" ADD CONSTRAINT "_marketing_pages_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates" ADD CONSTRAINT "camp_templates_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "camp_templates" ADD CONSTRAINT "camp_templates_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_camp_templates_v" ADD CONSTRAINT "_camp_templates_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages" ADD CONSTRAINT "more_choices_pages_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "more_choices_pages" ADD CONSTRAINT "more_choices_pages_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_more_choices_pages_v" ADD CONSTRAINT "_more_choices_pages_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "legal_pages" ADD CONSTRAINT "legal_pages_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "legal_pages" ADD CONSTRAINT "legal_pages_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_legal_pages_v" ADD CONSTRAINT "_legal_pages_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_legal_pages_v" ADD CONSTRAINT "_legal_pages_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "page_layouts" ADD CONSTRAINT "page_layouts_last_updated_by_id_users_id_fk" FOREIGN KEY ("last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "page_layouts" ADD CONSTRAINT "page_layouts_last_published_by_id_users_id_fk" FOREIGN KEY ("last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_page_layouts_v" ADD CONSTRAINT "_page_layouts_v_version_last_updated_by_id_users_id_fk" FOREIGN KEY ("version_last_updated_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  ALTER TABLE "_page_layouts_v" ADD CONSTRAINT "_page_layouts_v_version_last_published_by_id_users_id_fk" FOREIGN KEY ("version_last_published_by_id") REFERENCES "public"."users"("id") ON DELETE set null ON UPDATE no action;
  CREATE INDEX "loyalty_pages_last_updated_by_idx" ON "loyalty_pages" USING btree ("last_updated_by_id");
  CREATE INDEX "loyalty_pages_last_published_by_idx" ON "loyalty_pages" USING btree ("last_published_by_id");
  CREATE INDEX "_loyalty_pages_v_version_version_last_updated_by_idx" ON "_loyalty_pages_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_loyalty_pages_v_version_version_last_published_by_idx" ON "_loyalty_pages_v" USING btree ("version_last_published_by_id");
  CREATE INDEX "marketing_pages_last_updated_by_idx" ON "marketing_pages" USING btree ("last_updated_by_id");
  CREATE INDEX "marketing_pages_last_published_by_idx" ON "marketing_pages" USING btree ("last_published_by_id");
  CREATE INDEX "_marketing_pages_v_version_version_last_updated_by_idx" ON "_marketing_pages_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_marketing_pages_v_version_version_last_published_by_idx" ON "_marketing_pages_v" USING btree ("version_last_published_by_id");
  CREATE INDEX "camp_templates_last_updated_by_idx" ON "camp_templates" USING btree ("last_updated_by_id");
  CREATE INDEX "camp_templates_last_published_by_idx" ON "camp_templates" USING btree ("last_published_by_id");
  CREATE INDEX "_camp_templates_v_version_version_last_updated_by_idx" ON "_camp_templates_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_camp_templates_v_version_version_last_published_by_idx" ON "_camp_templates_v" USING btree ("version_last_published_by_id");
  CREATE INDEX "more_choices_pages_last_updated_by_idx" ON "more_choices_pages" USING btree ("last_updated_by_id");
  CREATE INDEX "more_choices_pages_last_published_by_idx" ON "more_choices_pages" USING btree ("last_published_by_id");
  CREATE INDEX "_more_choices_pages_v_version_version_last_updated_by_idx" ON "_more_choices_pages_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_more_choices_pages_v_version_version_last_published_by_idx" ON "_more_choices_pages_v" USING btree ("version_last_published_by_id");
  CREATE INDEX "legal_pages_last_updated_by_idx" ON "legal_pages" USING btree ("last_updated_by_id");
  CREATE INDEX "legal_pages_last_published_by_idx" ON "legal_pages" USING btree ("last_published_by_id");
  CREATE INDEX "_legal_pages_v_version_version_last_updated_by_idx" ON "_legal_pages_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_legal_pages_v_version_version_last_published_by_idx" ON "_legal_pages_v" USING btree ("version_last_published_by_id");
  CREATE INDEX "page_layouts_last_updated_by_idx" ON "page_layouts" USING btree ("last_updated_by_id");
  CREATE INDEX "page_layouts_last_published_by_idx" ON "page_layouts" USING btree ("last_published_by_id");
  CREATE INDEX "_page_layouts_v_version_version_last_updated_by_idx" ON "_page_layouts_v" USING btree ("version_last_updated_by_id");
  CREATE INDEX "_page_layouts_v_version_version_last_published_by_idx" ON "_page_layouts_v" USING btree ("version_last_published_by_id");
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  ALTER TABLE "loyalty_pages" DROP CONSTRAINT "loyalty_pages_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "loyalty_pages" DROP CONSTRAINT "loyalty_pages_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_loyalty_pages_v" DROP CONSTRAINT "_loyalty_pages_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_loyalty_pages_v" DROP CONSTRAINT "_loyalty_pages_v_version_last_published_by_id_users_id_fk";
  
  ALTER TABLE "marketing_pages" DROP CONSTRAINT "marketing_pages_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "marketing_pages" DROP CONSTRAINT "marketing_pages_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_marketing_pages_v" DROP CONSTRAINT "_marketing_pages_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_marketing_pages_v" DROP CONSTRAINT "_marketing_pages_v_version_last_published_by_id_users_id_fk";
  
  ALTER TABLE "camp_templates" DROP CONSTRAINT "camp_templates_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "camp_templates" DROP CONSTRAINT "camp_templates_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_camp_templates_v" DROP CONSTRAINT "_camp_templates_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_camp_templates_v" DROP CONSTRAINT "_camp_templates_v_version_last_published_by_id_users_id_fk";
  
  ALTER TABLE "more_choices_pages" DROP CONSTRAINT "more_choices_pages_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "more_choices_pages" DROP CONSTRAINT "more_choices_pages_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_more_choices_pages_v" DROP CONSTRAINT "_more_choices_pages_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_more_choices_pages_v" DROP CONSTRAINT "_more_choices_pages_v_version_last_published_by_id_users_id_fk";
  
  ALTER TABLE "legal_pages" DROP CONSTRAINT "legal_pages_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "legal_pages" DROP CONSTRAINT "legal_pages_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_legal_pages_v" DROP CONSTRAINT "_legal_pages_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_legal_pages_v" DROP CONSTRAINT "_legal_pages_v_version_last_published_by_id_users_id_fk";
  
  ALTER TABLE "page_layouts" DROP CONSTRAINT "page_layouts_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "page_layouts" DROP CONSTRAINT "page_layouts_last_published_by_id_users_id_fk";
  
  ALTER TABLE "_page_layouts_v" DROP CONSTRAINT "_page_layouts_v_version_last_updated_by_id_users_id_fk";
  
  ALTER TABLE "_page_layouts_v" DROP CONSTRAINT "_page_layouts_v_version_last_published_by_id_users_id_fk";
  
  DROP INDEX "loyalty_pages_last_updated_by_idx";
  DROP INDEX "loyalty_pages_last_published_by_idx";
  DROP INDEX "_loyalty_pages_v_version_version_last_updated_by_idx";
  DROP INDEX "_loyalty_pages_v_version_version_last_published_by_idx";
  DROP INDEX "marketing_pages_last_updated_by_idx";
  DROP INDEX "marketing_pages_last_published_by_idx";
  DROP INDEX "_marketing_pages_v_version_version_last_updated_by_idx";
  DROP INDEX "_marketing_pages_v_version_version_last_published_by_idx";
  DROP INDEX "camp_templates_last_updated_by_idx";
  DROP INDEX "camp_templates_last_published_by_idx";
  DROP INDEX "_camp_templates_v_version_version_last_updated_by_idx";
  DROP INDEX "_camp_templates_v_version_version_last_published_by_idx";
  DROP INDEX "more_choices_pages_last_updated_by_idx";
  DROP INDEX "more_choices_pages_last_published_by_idx";
  DROP INDEX "_more_choices_pages_v_version_version_last_updated_by_idx";
  DROP INDEX "_more_choices_pages_v_version_version_last_published_by_idx";
  DROP INDEX "legal_pages_last_updated_by_idx";
  DROP INDEX "legal_pages_last_published_by_idx";
  DROP INDEX "_legal_pages_v_version_version_last_updated_by_idx";
  DROP INDEX "_legal_pages_v_version_version_last_published_by_idx";
  DROP INDEX "page_layouts_last_updated_by_idx";
  DROP INDEX "page_layouts_last_published_by_idx";
  DROP INDEX "_page_layouts_v_version_version_last_updated_by_idx";
  DROP INDEX "_page_layouts_v_version_version_last_published_by_idx";
  ALTER TABLE "loyalty_pages" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "loyalty_pages" DROP COLUMN "last_published_by_id";
  ALTER TABLE "loyalty_pages" DROP COLUMN "last_published_at";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_loyalty_pages_v" DROP COLUMN "version_last_published_at";
  ALTER TABLE "marketing_pages" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "marketing_pages" DROP COLUMN "last_published_by_id";
  ALTER TABLE "marketing_pages" DROP COLUMN "last_published_at";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_marketing_pages_v" DROP COLUMN "version_last_published_at";
  ALTER TABLE "camp_templates" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "camp_templates" DROP COLUMN "last_published_by_id";
  ALTER TABLE "camp_templates" DROP COLUMN "last_published_at";
  ALTER TABLE "_camp_templates_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_camp_templates_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_camp_templates_v" DROP COLUMN "version_last_published_at";
  ALTER TABLE "more_choices_pages" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "more_choices_pages" DROP COLUMN "last_published_by_id";
  ALTER TABLE "more_choices_pages" DROP COLUMN "last_published_at";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_more_choices_pages_v" DROP COLUMN "version_last_published_at";
  ALTER TABLE "legal_pages" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "legal_pages" DROP COLUMN "last_published_by_id";
  ALTER TABLE "legal_pages" DROP COLUMN "last_published_at";
  ALTER TABLE "_legal_pages_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_legal_pages_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_legal_pages_v" DROP COLUMN "version_last_published_at";
  ALTER TABLE "page_layouts" DROP COLUMN "last_updated_by_id";
  ALTER TABLE "page_layouts" DROP COLUMN "last_published_by_id";
  ALTER TABLE "page_layouts" DROP COLUMN "last_published_at";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_last_updated_by_id";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_last_published_by_id";
  ALTER TABLE "_page_layouts_v" DROP COLUMN "version_last_published_at";
  `)
}
