import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  // Clean up stale scheduled-publish jobs (task was removed from the codebase)
  await db.execute(sql`
  DELETE FROM "payload_jobs" WHERE "task_slug" = 'schedulePublish';
  DELETE FROM "payload_jobs_log" WHERE "task_slug" = 'schedulePublish';
  `)

  // Clean up 'en' locale data — locale was removed, only 'zh' remains.
  // Deletes from all _locales tables and clears published_locale references.
  await db.execute(sql`
  DELETE FROM "sandbox_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_hero_banner_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_campaign_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_circular_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_cobrand_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_mini_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_promotion_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_vertical_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blks_campaign_pgnav_item_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blks_marketing_pgnav_item_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blks_mkt_section_sub_sec_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blks_mkt_section_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blks_bnft_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "sandbox_pages_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_hero_banner_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_campaign_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_circular_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_cobrand_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_mini_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_promotion_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_vertical_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_blks_campaign_pgnav_item_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_blks_marketing_pgnav_item_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_blks_mkt_section_sub_sec_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_blks_mkt_section_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_blks_bnft_card_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_sandbox_pages_v_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_blocks_hero_banner_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_blks_campaign_pgnav_item_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_blks_marketing_pgnav_item_locales" WHERE "_locale" = 'en';
  DELETE FROM "loyalty_pages_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_v_blocks_hero_banner_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_blks_campaign_pgnav_item_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_blks_marketing_pgnav_item_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_loyalty_pages_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_campaign_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_promotion_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_mini_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_vertical_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_circular_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_cobrand_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blks_mkt_section_sub_sec_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_blks_mkt_section_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_bottom_sheet_items_locales" WHERE "_locale" = 'en';
  DELETE FROM "marketing_pages_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_campaign_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_promotion_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_mini_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_vertical_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_circular_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_cobrand_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_blks_mkt_section_sub_sec_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_blks_mkt_section_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_version_bottom_sheet_items_locales" WHERE "_locale" = 'en';
  DELETE FROM "_marketing_pages_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "camp_templates_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en';
  DELETE FROM "camp_templates_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "camp_templates_blks_bnft_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_camp_templates_v_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en';
  DELETE FROM "_camp_templates_v_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en';
  DELETE FROM "_camp_templates_blks_bnft_card_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "more_choices_pages_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "more_choices_pages_locales" WHERE "_locale" = 'en';
  DELETE FROM "_more_choices_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en';
  DELETE FROM "_more_choices_pages_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "legal_pages_locales" WHERE "_locale" = 'en';
  DELETE FROM "_legal_pages_v_locales" WHERE "_locale" = 'en';
  DELETE FROM "audience_parameters_options_locales" WHERE "_locale" = 'en';
  DELETE FROM "audience_parameters_locales" WHERE "_locale" = 'en';
  DELETE FROM "media_locales" WHERE "_locale" = 'en';
  UPDATE "_sandbox_pages_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_loyalty_pages_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_marketing_pages_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_camp_templates_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_more_choices_pages_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_legal_pages_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  UPDATE "_page_layouts_v" SET "published_locale" = NULL WHERE "published_locale" = 'en';
  `)

  // Deduplicate slugs so UNIQUE index creation succeeds.
  // Appends '-<id>' to duplicates, keeping the lowest-id row's slug intact.
  await db.execute(sql`
  UPDATE "sandbox_pages" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "sandbox_pages" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "sandbox_pages" s2 WHERE s2."slug" = "sandbox_pages"."slug" AND s2."id" < "sandbox_pages"."id");
  UPDATE "loyalty_pages" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "loyalty_pages" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "loyalty_pages" s2 WHERE s2."slug" = "loyalty_pages"."slug" AND s2."id" < "loyalty_pages"."id");
  UPDATE "marketing_pages" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "marketing_pages" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "marketing_pages" s2 WHERE s2."slug" = "marketing_pages"."slug" AND s2."id" < "marketing_pages"."id");
  UPDATE "camp_templates" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "camp_templates" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "camp_templates" s2 WHERE s2."slug" = "camp_templates"."slug" AND s2."id" < "camp_templates"."id");
  UPDATE "more_choices_pages" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "more_choices_pages" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "more_choices_pages" s2 WHERE s2."slug" = "more_choices_pages"."slug" AND s2."id" < "more_choices_pages"."id");
  UPDATE "legal_pages" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "legal_pages" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "legal_pages" s2 WHERE s2."slug" = "legal_pages"."slug" AND s2."id" < "legal_pages"."id");
  UPDATE "audiences" SET "slug" = "slug" || '-' || "id"
    WHERE "id" NOT IN (SELECT MIN("id") FROM "audiences" GROUP BY "slug")
    AND EXISTS (SELECT 1 FROM "audiences" s2 WHERE s2."slug" = "audiences"."slug" AND s2."id" < "audiences"."id");
  `)

  await db.execute(sql`
  ALTER TABLE "public"."loyalty_pages" DROP COLUMN IF EXISTS "channel";
  ALTER TABLE "public"."_loyalty_pages_v" DROP COLUMN IF EXISTS "version_channel";
  ALTER TABLE "public"."marketing_pages" DROP COLUMN IF EXISTS "channel";
  ALTER TABLE "public"."_marketing_pages_v" DROP COLUMN IF EXISTS "version_channel";
  ALTER TABLE "public"."more_choices_pages" DROP COLUMN IF EXISTS "channel";
  ALTER TABLE "public"."_more_choices_pages_v" DROP COLUMN IF EXISTS "version_channel";
  ALTER TABLE "public"."legal_pages" DROP COLUMN IF EXISTS "channel";
  ALTER TABLE "public"."_legal_pages_v" DROP COLUMN IF EXISTS "version_channel";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_hero_banner_title_aud_var_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_hero_banner_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_hero_banner_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_campaign_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_campaign_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_campaign_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_circular_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_circular_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_cobrand_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_cobrand_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_mini_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_mini_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_promotion_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_promotion_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_promotion_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_vertical_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_vertical_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blks_campaign_pgnav_item_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blks_campaign_pgnav_item_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blks_marketing_pgnav_item_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blks_marketing_pgnav_item_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blks_mkt_section_sub_sec_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blks_mkt_section_sub_sec_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blks_mkt_section_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blks_mkt_section_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_cta_group_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blks_bnft_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blks_bnft_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."sandbox_pages_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."sandbox_pages_blocks_camp_info_bar_cta_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_hero_banner_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_hero_banner_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_campaign_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_campaign_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_campaign_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_circular_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_circular_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_cobrand_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_cobrand_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_mini_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_mini_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_promotion_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_promotion_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_promotion_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_vertical_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_vertical_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_blks_campaign_pgnav_item_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_blks_campaign_pgnav_item_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_blks_marketing_pgnav_item_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_blks_marketing_pgnav_item_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_blks_mkt_section_sub_sec_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_blks_mkt_section_sub_sec_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_blks_mkt_section_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_blks_mkt_section_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_cta_group_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_blks_bnft_card_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_blks_bnft_card_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_sandbox_pages_v_blocks_camp_info_bar_cta_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_blocks_hero_banner_title_aud_var_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_blocks_hero_banner_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_blocks_hero_banner_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_blks_campaign_pgnav_item_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_blks_campaign_pgnav_item_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_blks_marketing_pgnav_item_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_blks_marketing_pgnav_item_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."loyalty_pages_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."loyalty_pages_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_v_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_v_blocks_hero_banner_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_v_blocks_hero_banner_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_blks_campaign_pgnav_item_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_blks_campaign_pgnav_item_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_blks_marketing_pgnav_item_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_blks_marketing_pgnav_item_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_loyalty_pages_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_campaign_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_campaign_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_campaign_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_promotion_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_promotion_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_promotion_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_mini_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_mini_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_vertical_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_vertical_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_circular_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_circular_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_cobrand_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_cobrand_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blks_mkt_section_sub_sec_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blks_mkt_section_sub_sec_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_blks_mkt_section_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_blks_mkt_section_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_bottom_sheet_items_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_bottom_sheet_items_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."marketing_pages_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."marketing_pages_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_campaign_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_campaign_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_campaign_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_campaign_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_regular_tag_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_regular_tag_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_promotion_card_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_promotion_card_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_promotion_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_promotion_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_mini_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_mini_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_vertical_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_vertical_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_circular_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_circular_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_cobrand_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_cobrand_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_blks_mkt_section_sub_sec_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_blks_mkt_section_sub_sec_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_blks_mkt_section_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_blks_mkt_section_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_version_bottom_sheet_items_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_version_bottom_sheet_items_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_marketing_pages_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."camp_templates_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."camp_templates_blocks_camp_info_bar_cta_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."camp_templates_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."camp_templates_blocks_cta_group_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."camp_templates_blks_bnft_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."camp_templates_blks_bnft_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_camp_templates_v_blocks_camp_info_bar_cta_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_camp_templates_v_blocks_camp_info_bar_cta_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_camp_templates_v_blocks_cta_group_ctas_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_camp_templates_v_blocks_cta_group_ctas_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_camp_templates_blks_bnft_card_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_camp_templates_blks_bnft_card_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."more_choices_pages_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."more_choices_pages_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."more_choices_pages_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."more_choices_pages_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_more_choices_pages_v_blocks_option_card_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_more_choices_pages_v_blocks_option_card_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_more_choices_pages_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_more_choices_pages_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."legal_pages_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."legal_pages_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_legal_pages_v_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."_legal_pages_v_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."audience_parameters_options_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."audience_parameters_options_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."audience_parameters_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."audience_parameters_locales"."_locale" still use it', cnt; END IF; END $$;
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."media_locales" WHERE "_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public._locales: % rows in "public"."media_locales"."_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."_locales" RENAME TO "__emc__locales";
  CREATE TYPE "public"."_locales" AS ENUM('zh');
  ALTER TABLE "public"."sandbox_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_hero_banner_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_hero_banner_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_campaign_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_campaign_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_circular_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_circular_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_cobrand_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_cobrand_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_mini_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_mini_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_promotion_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_promotion_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_vertical_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_vertical_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blks_campaign_pgnav_item_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blks_campaign_pgnav_item_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blks_marketing_pgnav_item_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blks_marketing_pgnav_item_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blks_mkt_section_sub_sec_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blks_mkt_section_sub_sec_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blks_mkt_section_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blks_mkt_section_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blks_bnft_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blks_bnft_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."sandbox_pages_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."sandbox_pages_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_hero_banner_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_hero_banner_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_campaign_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_campaign_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_circular_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_circular_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_cobrand_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_cobrand_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_mini_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_mini_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_promotion_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_promotion_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_vertical_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_vertical_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_blks_campaign_pgnav_item_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_blks_campaign_pgnav_item_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_blks_marketing_pgnav_item_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_blks_marketing_pgnav_item_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_blks_mkt_section_sub_sec_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_blks_mkt_section_sub_sec_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_blks_mkt_section_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_blks_mkt_section_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_blks_bnft_card_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_blks_bnft_card_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_sandbox_pages_v_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_blocks_hero_banner_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_blocks_hero_banner_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_blks_campaign_pgnav_item_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_blks_campaign_pgnav_item_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_blks_marketing_pgnav_item_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_blks_marketing_pgnav_item_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."loyalty_pages_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."loyalty_pages_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_v_blocks_hero_banner_title_aud_var_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_v_blocks_hero_banner_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_v_blocks_hero_banner_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_blks_campaign_pgnav_item_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_blks_campaign_pgnav_item_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_blks_marketing_pgnav_item_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_blks_marketing_pgnav_item_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_loyalty_pages_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_campaign_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_campaign_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_promotion_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_promotion_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_mini_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_mini_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_vertical_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_vertical_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_circular_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_circular_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_cobrand_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_cobrand_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blks_mkt_section_sub_sec_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blks_mkt_section_sub_sec_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_blks_mkt_section_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_blks_mkt_section_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_bottom_sheet_items_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_bottom_sheet_items_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."marketing_pages_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."marketing_pages_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_campaign_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_campaign_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_campaign_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_regular_tag_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_promotion_card_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_promotion_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_promotion_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_mini_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_mini_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_vertical_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_vertical_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_circular_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_circular_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_cobrand_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_cobrand_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_blks_mkt_section_sub_sec_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_blks_mkt_section_sub_sec_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_blks_mkt_section_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_blks_mkt_section_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_version_bottom_sheet_items_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_version_bottom_sheet_items_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_marketing_pages_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."camp_templates_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."camp_templates_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."camp_templates_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."camp_templates_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."camp_templates_blks_bnft_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."camp_templates_blks_bnft_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_camp_templates_v_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_camp_templates_v_blocks_camp_info_bar_cta_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_camp_templates_v_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_camp_templates_v_blocks_cta_group_ctas_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_camp_templates_blks_bnft_card_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_camp_templates_blks_bnft_card_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."more_choices_pages_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."more_choices_pages_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."more_choices_pages_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."more_choices_pages_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_more_choices_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_more_choices_pages_v_blocks_option_card_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_more_choices_pages_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_more_choices_pages_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."legal_pages_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."legal_pages_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."_legal_pages_v_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."_legal_pages_v_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."audience_parameters_options_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."audience_parameters_options_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."audience_parameters_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."audience_parameters_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  ALTER TABLE "public"."media_locales" ALTER COLUMN "_locale" DROP DEFAULT;
  ALTER TABLE "public"."media_locales" ALTER COLUMN "_locale" TYPE "public"."_locales" USING "_locale"::text::"public"."_locales";
  DROP TYPE "public"."__emc__locales";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_sandbox_pages_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__sandbox_pages_v_published_locale: % rows in "public"."_sandbox_pages_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__sandbox_pages_v_published_locale" RENAME TO "__emc_enum__sandbox_pages_v_published_locale";
  CREATE TYPE "public"."enum__sandbox_pages_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_sandbox_pages_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_sandbox_pages_v" ALTER COLUMN "published_locale" TYPE "public"."enum__sandbox_pages_v_published_locale" USING "published_locale"::text::"public"."enum__sandbox_pages_v_published_locale";
  DROP TYPE "public"."__emc_enum__sandbox_pages_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_loyalty_pages_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__loyalty_pages_v_published_locale: % rows in "public"."_loyalty_pages_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__loyalty_pages_v_published_locale" RENAME TO "__emc_enum__loyalty_pages_v_published_locale";
  CREATE TYPE "public"."enum__loyalty_pages_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_loyalty_pages_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_loyalty_pages_v" ALTER COLUMN "published_locale" TYPE "public"."enum__loyalty_pages_v_published_locale" USING "published_locale"::text::"public"."enum__loyalty_pages_v_published_locale";
  DROP TYPE "public"."__emc_enum__loyalty_pages_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_marketing_pages_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__marketing_pages_v_published_locale: % rows in "public"."_marketing_pages_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__marketing_pages_v_published_locale" RENAME TO "__emc_enum__marketing_pages_v_published_locale";
  CREATE TYPE "public"."enum__marketing_pages_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_marketing_pages_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_marketing_pages_v" ALTER COLUMN "published_locale" TYPE "public"."enum__marketing_pages_v_published_locale" USING "published_locale"::text::"public"."enum__marketing_pages_v_published_locale";
  DROP TYPE "public"."__emc_enum__marketing_pages_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_camp_templates_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__camp_templates_v_published_locale: % rows in "public"."_camp_templates_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__camp_templates_v_published_locale" RENAME TO "__emc_enum__camp_templates_v_published_locale";
  CREATE TYPE "public"."enum__camp_templates_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_camp_templates_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_camp_templates_v" ALTER COLUMN "published_locale" TYPE "public"."enum__camp_templates_v_published_locale" USING "published_locale"::text::"public"."enum__camp_templates_v_published_locale";
  DROP TYPE "public"."__emc_enum__camp_templates_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_more_choices_pages_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__more_choices_pages_v_published_locale: % rows in "public"."_more_choices_pages_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__more_choices_pages_v_published_locale" RENAME TO "__emc_enum__more_choices_pages_v_published_locale";
  CREATE TYPE "public"."enum__more_choices_pages_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_more_choices_pages_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_more_choices_pages_v" ALTER COLUMN "published_locale" TYPE "public"."enum__more_choices_pages_v_published_locale" USING "published_locale"::text::"public"."enum__more_choices_pages_v_published_locale";
  DROP TYPE "public"."__emc_enum__more_choices_pages_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_legal_pages_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__legal_pages_v_published_locale: % rows in "public"."_legal_pages_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__legal_pages_v_published_locale" RENAME TO "__emc_enum__legal_pages_v_published_locale";
  CREATE TYPE "public"."enum__legal_pages_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_legal_pages_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_legal_pages_v" ALTER COLUMN "published_locale" TYPE "public"."enum__legal_pages_v_published_locale" USING "published_locale"::text::"public"."enum__legal_pages_v_published_locale";
  DROP TYPE "public"."__emc_enum__legal_pages_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."_page_layouts_v" WHERE "published_locale" = 'en'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''en'' from public.enum__page_layouts_v_published_locale: % rows in "public"."_page_layouts_v"."published_locale" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum__page_layouts_v_published_locale" RENAME TO "__emc_enum__page_layouts_v_published_locale";
  CREATE TYPE "public"."enum__page_layouts_v_published_locale" AS ENUM('zh');
  ALTER TABLE "public"."_page_layouts_v" ALTER COLUMN "published_locale" DROP DEFAULT;
  ALTER TABLE "public"."_page_layouts_v" ALTER COLUMN "published_locale" TYPE "public"."enum__page_layouts_v_published_locale" USING "published_locale"::text::"public"."enum__page_layouts_v_published_locale";
  DROP TYPE "public"."__emc_enum__page_layouts_v_published_locale";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."payload_jobs_log" WHERE "task_slug" = 'schedulePublish'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''schedulePublish'' from public.enum_payload_jobs_log_task_slug: % rows in "public"."payload_jobs_log"."task_slug" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum_payload_jobs_log_task_slug" RENAME TO "__emc_enum_payload_jobs_log_task_slug";
  CREATE TYPE "public"."enum_payload_jobs_log_task_slug" AS ENUM('inline', 'cleanupExpiredSandboxPages', 'cleanup-payload-auditor-log');
  ALTER TABLE "public"."payload_jobs_log" ALTER COLUMN "task_slug" DROP DEFAULT;
  ALTER TABLE "public"."payload_jobs_log" ALTER COLUMN "task_slug" TYPE "public"."enum_payload_jobs_log_task_slug" USING "task_slug"::text::"public"."enum_payload_jobs_log_task_slug";
  DROP TYPE "public"."__emc_enum_payload_jobs_log_task_slug";
  DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM "public"."payload_jobs" WHERE "task_slug" = 'schedulePublish'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''schedulePublish'' from public.enum_payload_jobs_task_slug: % rows in "public"."payload_jobs"."task_slug" still use it', cnt; END IF; END $$;
  ALTER TYPE "public"."enum_payload_jobs_task_slug" RENAME TO "__emc_enum_payload_jobs_task_slug";
  CREATE TYPE "public"."enum_payload_jobs_task_slug" AS ENUM('inline', 'cleanupExpiredSandboxPages', 'cleanup-payload-auditor-log');
  ALTER TABLE "public"."payload_jobs" ALTER COLUMN "task_slug" DROP DEFAULT;
  ALTER TABLE "public"."payload_jobs" ALTER COLUMN "task_slug" TYPE "public"."enum_payload_jobs_task_slug" USING "task_slug"::text::"public"."enum_payload_jobs_task_slug";
  DROP TYPE "public"."__emc_enum_payload_jobs_task_slug";
  DROP TYPE IF EXISTS "public"."enum__legal_pages_v_version_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum__loyalty_pages_v_version_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum__marketing_pages_v_version_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum__more_choices_pages_v_version_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum_legal_pages_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum_loyalty_pages_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum_marketing_pages_channel" CASCADE;
  DROP TYPE IF EXISTS "public"."enum_more_choices_pages_channel" CASCADE;
  CREATE TYPE "public"."enum_reviews_review_status" AS ENUM('awaitingReview', 'inReview', 'changesRequested', 'approved');
  DROP INDEX "sandbox_pages_slug_idx";
  DROP INDEX "loyalty_pages_slug_idx";
  DROP INDEX "marketing_pages_slug_idx";
  DROP INDEX "camp_templates_slug_idx";
  DROP INDEX "more_choices_pages_slug_idx";
  DROP INDEX "legal_pages_slug_idx";
  DROP INDEX "audiences_slug_idx";
  ALTER TABLE "audiences" ALTER COLUMN "slug" SET NOT NULL;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview'::"public"."enum_reviews_review_status";
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE "public"."enum_reviews_review_status" USING "review_status"::"public"."enum_reviews_review_status";
  CREATE UNIQUE INDEX "sandbox_pages_slug_idx" ON "sandbox_pages" USING btree ("slug");
  CREATE UNIQUE INDEX "loyalty_pages_slug_idx" ON "loyalty_pages" USING btree ("slug");
  CREATE UNIQUE INDEX "marketing_pages_slug_idx" ON "marketing_pages" USING btree ("slug");
  CREATE UNIQUE INDEX "camp_templates_slug_idx" ON "camp_templates" USING btree ("slug");
  CREATE UNIQUE INDEX "more_choices_pages_slug_idx" ON "more_choices_pages" USING btree ("slug");
  CREATE UNIQUE INDEX "legal_pages_slug_idx" ON "legal_pages" USING btree ("slug");
  CREATE UNIQUE INDEX "audiences_slug_idx" ON "audiences" USING btree ("slug");
  `)

  // Data migration: remove delete:editable-draft permission from Editor role
  await db.execute(sql`
  DELETE FROM "rbac_roles_rels"
  WHERE "path" = 'permissions'
    AND "parent_id" = (SELECT "id" FROM "rbac_roles" WHERE "name" = 'Editor' LIMIT 1)
    AND "rbac_permissions_id" = (SELECT "id" FROM "rbac_permissions" WHERE "key" = 'delete:editable-draft' LIMIT 1);
  `)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
  DROP INDEX "sandbox_pages_slug_idx";
  DROP INDEX "loyalty_pages_slug_idx";
  DROP INDEX "marketing_pages_slug_idx";
  DROP INDEX "camp_templates_slug_idx";
  DROP INDEX "more_choices_pages_slug_idx";
  DROP INDEX "legal_pages_slug_idx";
  DROP INDEX "audiences_slug_idx";
  ALTER TABLE "audiences" ALTER COLUMN "slug" DROP NOT NULL;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DATA TYPE varchar;
  ALTER TABLE "reviews" ALTER COLUMN "review_status" SET DEFAULT 'awaitingReview';
  CREATE INDEX "sandbox_pages_slug_idx" ON "sandbox_pages" USING btree ("slug");
  CREATE INDEX "loyalty_pages_slug_idx" ON "loyalty_pages" USING btree ("slug");
  CREATE INDEX "marketing_pages_slug_idx" ON "marketing_pages" USING btree ("slug");
  CREATE INDEX "camp_templates_slug_idx" ON "camp_templates" USING btree ("slug");
  CREATE INDEX "more_choices_pages_slug_idx" ON "more_choices_pages" USING btree ("slug");
  CREATE INDEX "legal_pages_slug_idx" ON "legal_pages" USING btree ("slug");
  CREATE INDEX "audiences_slug_idx" ON "audiences" USING btree ("slug");
  DROP TYPE "public"."enum_reviews_review_status";
  ALTER TYPE "public"."enum_payload_jobs_task_slug" ADD VALUE IF NOT EXISTS 'schedulePublish';
  ALTER TYPE "public"."enum_payload_jobs_log_task_slug" ADD VALUE IF NOT EXISTS 'schedulePublish';
  ALTER TYPE "public"."enum__page_layouts_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__legal_pages_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__more_choices_pages_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__camp_templates_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__marketing_pages_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__loyalty_pages_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."enum__sandbox_pages_v_published_locale" ADD VALUE IF NOT EXISTS 'en';
  ALTER TYPE "public"."_locales" ADD VALUE IF NOT EXISTS 'en';
  -- column "version_channel" of "public"."_legal_pages_v" was dropped by up(); data is not recoverable.
  -- column "channel" of "public"."legal_pages" was dropped by up(); data is not recoverable.
  -- column "version_channel" of "public"."_more_choices_pages_v" was dropped by up(); data is not recoverable.
  -- column "channel" of "public"."more_choices_pages" was dropped by up(); data is not recoverable.
  -- column "version_channel" of "public"."_marketing_pages_v" was dropped by up(); data is not recoverable.
  -- column "channel" of "public"."marketing_pages" was dropped by up(); data is not recoverable.
  -- column "version_channel" of "public"."_loyalty_pages_v" was dropped by up(); data is not recoverable.
  -- column "channel" of "public"."loyalty_pages" was dropped by up(); data is not recoverable.
  `)

  // Data migration: restore delete:editable-draft permission on Editor role
  await db.execute(sql`
  INSERT INTO "rbac_roles_rels" ("order", "parent_id", "path", "rbac_permissions_id")
  SELECT COALESCE((
    SELECT MAX("order") FROM "rbac_roles_rels"
    WHERE "parent_id" = (SELECT "id" FROM "rbac_roles" WHERE "name" = 'Editor' LIMIT 1)
      AND "path" = 'permissions'
  ), 0) + 1,
  (SELECT "id" FROM "rbac_roles" WHERE "name" = 'Editor' LIMIT 1),
  'permissions',
  (SELECT "id" FROM "rbac_permissions" WHERE "key" = 'delete:editable-draft' LIMIT 1)
  ON CONFLICT DO NOTHING;
  `)
}
