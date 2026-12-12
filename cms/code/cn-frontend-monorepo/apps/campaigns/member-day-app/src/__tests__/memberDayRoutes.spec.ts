import { existsSync, readFileSync } from 'node:fs';

describe('member-day routes', () => {
  it('uses the Next standalone server output for ISR support', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain("output: 'standalone'");
    expect(source).not.toContain("output: 'export'");
    expect(source).not.toContain('basePath:');
  });

  it('supports configuring the public asset prefix without changing page URLs', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain('NEXT_PUBLIC_ASSET_PREFIX');
    expect(source).toContain('assetPrefix');
    expect(source).toContain('normalizeAssetPrefix');
    expect(source).not.toContain("source: '/:slug/_next/:path*'");
    expect(source).not.toContain("source: '/preview/:slug/_next/:path*'");
  });

  it('rewrites the member-day mounted public paths to internal Next routes', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain('MEMBER_DAY_PUBLIC_BASE_PATH');
    expect(source).toContain('buildPublicBasePathRewrites');
    expect(source).toContain('buildPublicPageCacheHeaders');
    expect(source).toContain('PUBLIC_PAGE_CACHE_CONTROL');
    expect(source).toContain('s-maxage=0, must-revalidate');
    expect(source).toContain("source: '/'");
    expect(source).toContain('source: memberDayPublicBasePath');
    expect(source).toContain("destination: '/'");
    expect(source).toContain('source: `${memberDayPublicBasePath}/preview`');
    expect(source).toContain("destination: '/preview'");
    expect(source).toContain('source: `${memberDayPublicBasePath}/api/:path*`');
    expect(source).toContain("destination: '/api/:path*'");
    expect(source).toContain(
      'source: `${memberDayPublicBasePath}/_next/:path*`'
    );
    expect(source).toContain("destination: '/_next/:path*'");
  });

  it('defaults deployed member-day assets to the member-day mount path', () => {
    const envExample = readFileSync('.env.example', 'utf8');
    const dockerfile = readFileSync('../../../Dockerfile.member-day', 'utf8');

    expect(envExample).toContain('NEXT_PUBLIC_ASSET_PREFIX=/member-day');
    expect(dockerfile).toContain('ARG NEXT_PUBLIC_ASSET_PREFIX=/member-day');
    expect(dockerfile).toContain('ARG MEMBER_DAY_PUBLIC_BASE_PATH=/member-day');
  });

  it('documents deployment env keys without committing secret values', () => {
    const envExample = readFileSync('.env.example', 'utf8');

    [
      'NEXT_PUBLIC_SERVER_URL=',
      'NEXT_PUBLIC_ASSET_PREFIX=/member-day',
      'NEXT_PUBLIC_CMS_SERVER_URL=',
      'MEDIA_ASSETS_BASE_URL=',
      'CN_CMS_SUBGRAPH_URL=',
      'MEMBER_DAY_STATIC_SLUGS=',
      'MEMBER_DAY_PUBLIC_BASE_PATH=/member-day',
      'MEMBER_DAY_PREVIEW_SECRET=',
      'MEMBER_DAY_DRAFT_MODE_SECRET=',
      'MEMBER_DAY_REVALIDATE_SECRET=',
    ].forEach((envKey) => {
      expect(envExample).toContain(envKey);
    });

    expect(envExample).not.toContain('cncms_pk_');
    expect(envExample).not.toContain('revalidate_test_secret');
  });

  it('configures the member-day public base path in deployment env files', () => {
    [
      '../../../env/dev/mi-lz-ack-shared-dev-r-cnsh/cnexp-cncms-dev/member-day-app.yaml',
      '../../../env/test/mi-lz-ack-shared-dev-r-cnsh/cnexp-cncms-test/member-day-app.yaml',
      '../../../env/stg/mi-lz-ack-shared-perf-r-cnsh/cnexp-cncms-stg/member-day-app.yaml',
      '../../../env/stg/mi-lz-ack-shared-perf-r-cnsz/cnexp-cncms-stg/member-day-app.yaml',
      '../../../env/perf/mi-lz-ack-shared-perf-r-cnsh/cnexp-cncms-perf/member-day-app.yaml',
      '../../../env/perf/mi-lz-ack-shared-perf-r-cnsz/cnexp-cncms-perf/member-day-app.yaml',
      '../../../env/prod/mi-lz-ack-shared-prod-r-cnsh/cnexp-cncms-prod/member-day-app.yaml',
      '../../../env/prod/mi-lz-ack-shared-prod-r-cnsz/cnexp-cncms-prod/member-day-app.yaml',
    ].forEach((envFile) => {
      const source = readFileSync(envFile, 'utf8');

      expect(source).toContain('MEMBER_DAY_STATIC_SLUGS');
      expect(source).toContain('value: member-day1');
      expect(source).toContain('MEMBER_DAY_PUBLIC_BASE_PATH');
      expect(source).toContain('value: /member-day');
    });
  });

  it('keeps member-day route files on slugless page URLs', () => {
    expect(existsSync('src/app/page.tsx')).toBe(true);
    expect(existsSync('src/app/preview/page.tsx')).toBe(true);
    expect(existsSync('src/app/api/draft/member-day/route.ts')).toBe(true);
    expect(existsSync('src/app/api/revalidate/member-day/route.ts')).toBe(true);
    expect(existsSync('src/app/(member-day)/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/(member-day)/preview/[slug]/page.tsx')).toBe(
      false
    );
    expect(existsSync('src/app/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/preview/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/campaign-pages/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/preview/campaign-pages/[slug]/page.tsx')).toBe(
      false
    );
  });

  it('pre-renders the public member-day route statically with the configured slug', () => {
    const source = readFileSync('src/app/page.tsx', 'utf8');

    expect(source).toContain("export const dynamic = 'force-static';");
    expect(source).toContain('export const revalidate = 31536000;');
    expect(source).not.toContain('generateStaticParams');
    expect(source).toContain('getMemberDaySlug');
    expect(source).toContain('fetchMemberDayPage');
    expect(source).toContain('MemberDayPage');
  });

  it('renders the preview member-day route dynamically through draft mode with the configured slug', () => {
    const source = readFileSync('src/app/preview/page.tsx', 'utf8');

    expect(source).toContain("export const dynamic = 'force-dynamic';");
    expect(source).toContain("from 'next/headers'");
    expect(source).toContain('draftMode');
    expect(source).toContain('getMemberDayPreviewSecret');
    expect(source).toContain('getMemberDaySlug');
    expect(source).toContain('fetchMemberDayPage');
    expect(source).toContain("cache: 'no-store'");
    expect(source).toContain('MemberDayPage');
    expect(source).not.toContain('generateStaticParams');
    expect(source).not.toContain('getMemberDayPreviewStaticParams');
    expect(source).not.toContain("export const dynamic = 'force-static';");
    expect(source).not.toContain('export const dynamicParams = false;');
  });

  it('exposes a protected member-day draft mode entry route', () => {
    const source = readFileSync(
      'src/app/api/draft/member-day/route.ts',
      'utf8'
    );

    expect(source).toContain("from 'next/headers'");
    expect(source).toContain("from 'next/navigation'");
    expect(source).toContain('draftMode');
    expect(source).toContain('redirect');
    expect(source).toContain('getMemberDayDraftModeSecret');
    expect(source).toContain('getMemberDayPublicBasePath');
    expect(source).toContain('getMemberDayPreviewSecret');
    expect(source).toContain('getMemberDaySlug');
    expect(source).toContain('fetchMemberDayPage');
    expect(source).toContain("cache: 'no-store'");
    expect(source).toContain('`${getMemberDayPublicBasePath()}/preview`');
    expect(source).not.toContain("searchParams.get('slug')");
  });

  it('exposes an authenticated member-day revalidation route', () => {
    const source = readFileSync(
      'src/app/api/revalidate/member-day/route.ts',
      'utf8'
    );

    expect(source).toContain("from 'next/cache'");
    expect(source).toContain('revalidatePath');
    expect(source).toContain('isMemberDayRevalidateSecretValid');
    expect(source).toContain('getMemberDayRevalidatePath({ preview })');
    expect(source).not.toContain('payload.slug');
    expect(source).not.toContain("searchParams.get('slug')");
    expect(source).toContain('export async function GET');
    expect(source).toContain('export async function POST');
  });
});
