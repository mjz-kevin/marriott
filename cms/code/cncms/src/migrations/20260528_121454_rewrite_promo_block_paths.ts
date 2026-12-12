import { MigrateUpArgs, MigrateDownArgs, sql } from '@payloadcms/db-postgres'

/**
 * Data-only migration: rewrite `_path` values on every block sub-table after
 * the campaign-block field-name renames.
 *
 * The four affected fields had `name` values with spaces. Payload stores a
 * block-row's parent-field path in the `_path text` column of the block's
 * own sub-table (e.g. `camp_templates_blks_prm_banner._path`). After the
 * code rename, the runtime reads with the new key (`promoBannerSections`)
 * but pre-existing rows still carry the old key (`Promo Banner Sections`)
 * inside their `_path` value, so they go silently invisible.
 *
 * Approach: iterate every public-schema table that has a `_path` column and
 * `REPLACE()` each of the four old segments. PL/pgSQL `DO` keeps the list of
 * affected tables open-ended so any parent collection that uses these block
 * types (CampTemplates, SandboxPages, etc., live or `_v` versioned) is
 * covered without enumeration. Idempotent — the inner UPDATE filters by the
 * old substring so re-running is a no-op.
 */
export async function up({ db }: MigrateUpArgs): Promise<void> {
  await db.execute(sql`
    DO $$
    DECLARE
      rec record;
      pair text[];
      pairs text[][] := ARRAY[
        ARRAY['Promo Banner Sections', 'promoBannerSections'],
        ARRAY['Promo Content Sections', 'promoContentSections'],
        ARRAY['Card Sections', 'cardSections'],
        ARRAY['Tab container sections', 'tabContainerSections']
      ];
    BEGIN
      FOR rec IN
        SELECT table_schema, table_name
          FROM information_schema.columns
         WHERE column_name = '_path'
           AND table_schema = 'public'
      LOOP
        FOREACH pair SLICE 1 IN ARRAY pairs
        LOOP
          EXECUTE format(
            'UPDATE %I.%I SET _path = replace(_path, %L, %L) WHERE _path LIKE %L',
            rec.table_schema, rec.table_name,
            pair[1], pair[2],
            '%' || pair[1] || '%'
          );
        END LOOP;
      END LOOP;
    END
    $$;
  `)
}

export async function down({ db }: MigrateDownArgs): Promise<void> {
  await db.execute(sql`
    DO $$
    DECLARE
      rec record;
      pair text[];
      pairs text[][] := ARRAY[
        ARRAY['promoBannerSections', 'Promo Banner Sections'],
        ARRAY['promoContentSections', 'Promo Content Sections'],
        ARRAY['cardSections', 'Card Sections'],
        ARRAY['tabContainerSections', 'Tab container sections']
      ];
    BEGIN
      FOR rec IN
        SELECT table_schema, table_name
          FROM information_schema.columns
         WHERE column_name = '_path'
           AND table_schema = 'public'
      LOOP
        FOREACH pair SLICE 1 IN ARRAY pairs
        LOOP
          EXECUTE format(
            'UPDATE %I.%I SET _path = replace(_path, %L, %L) WHERE _path LIKE %L',
            rec.table_schema, rec.table_name,
            pair[1], pair[2],
            '%' || pair[1] || '%'
          );
        END LOOP;
      END LOOP;
    END
    $$;
  `)
}
