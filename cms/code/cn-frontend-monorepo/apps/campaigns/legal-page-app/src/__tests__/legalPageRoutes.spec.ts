import { existsSync, readFileSync } from 'node:fs';

describe('legal-page routes', () => {
  const legalPageStaticSlugs =
    'personal-information-collection;product-articles;program-terms-and-conditions;terms;china-mainland-privacy-policy-abstract;china-mainland-privacy-policy';

  it('uses the Next standalone server output for ISR support', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain("output: 'standalone'");
    expect(source).not.toContain("output: 'export'");
    expect(source).not.toContain('basePath:');
  });

  it('supports configuring the public asset prefix without changing internal page URLs', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain('NEXT_PUBLIC_ASSET_PREFIX');
    expect(source).toContain('assetPrefix');
    expect(source).toContain('normalizeAssetPrefix');
    expect(source).toContain("source: '/:slug/_next/:path*'");
    expect(source).toContain("source: '/preview/:slug/_next/:path*'");
  });

  it('rewrites the legal-page mounted public paths to internal Next routes', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain('LEGAL_PAGE_PUBLIC_BASE_PATH');
    expect(source).toContain('buildPublicBasePathRewrites');
    expect(source).toContain('buildPublicPageCacheHeaders');
    expect(source).toContain('PUBLIC_PAGE_CACHE_CONTROL');
    expect(source).toContain('s-maxage=0, must-revalidate');
    expect(source).toContain("source: '/'");
    expect(source).toContain(
      'source: `${legalPagePublicBasePath}/:slug((?!api|_next|preview|favicon\\\\.ico)[^/]+)`'
    );
    expect(source).toContain('source: `${legalPagePublicBasePath}/:slug`');
    expect(source).toContain("destination: '/:slug'");
    expect(source).toContain(
      'source: `${legalPagePublicBasePath}/preview/:slug`'
    );
    expect(source).toContain("destination: '/preview/:slug'");
    expect(source).toContain('source: `${legalPagePublicBasePath}/api/:path*`');
    expect(source).toContain("destination: '/api/:path*'");
    expect(source).toContain(
      'source: `${legalPagePublicBasePath}/_next/:path*`'
    );
    expect(source).toContain("destination: '/_next/:path*'");
  });

  it('defaults deployed legal-page assets to the legal-page mount path', () => {
    const envExample = readFileSync('.env.example', 'utf8');
    const dockerfile = readFileSync('../../../Dockerfile.legal-page', 'utf8');

    expect(envExample).toContain('NEXT_PUBLIC_ASSET_PREFIX=/legal-pages');
    expect(dockerfile).toContain('ARG NEXT_PUBLIC_ASSET_PREFIX=/legal-pages');
    expect(dockerfile).toContain(
      'ARG LEGAL_PAGE_PUBLIC_BASE_PATH=/legal-pages'
    );
  });

  it('documents deployment env keys without committing secret values', () => {
    const envExample = readFileSync('.env.example', 'utf8');

    [
      'NEXT_PUBLIC_SERVER_URL=',
      'NEXT_PUBLIC_ASSET_PREFIX=/legal-pages',
      'NEXT_PUBLIC_CMS_SERVER_URL=',
      'MEDIA_ASSETS_BASE_URL=',
      'CN_CMS_SUBGRAPH_URL=',
      'LEGAL_PAGE_STATIC_SLUGS=',
      'LEGAL_PAGE_PUBLIC_BASE_PATH=/legal-pages',
      'LEGAL_PAGE_PREVIEW_SECRET=',
      'LEGAL_PAGE_DRAFT_MODE_SECRET=',
      'LEGAL_PAGE_REVALIDATE_SECRET=',
    ].forEach((envKey) => {
      expect(envExample).toContain(envKey);
    });

    expect(envExample).not.toContain('cncms_pk_');
    expect(envExample).not.toContain('revalidate_test_secret');
  });

  it('configures the legal-page env values in deployment env files', () => {
    [
      '../../../env/dev/mi-lz-ack-shared-dev-r-cnsh/cnexp-cncms-dev/legal-page-app.yaml',
      '../../../env/test/mi-lz-ack-shared-dev-r-cnsh/cnexp-cncms-test/legal-page-app.yaml',
      '../../../env/stg/mi-lz-ack-shared-perf-r-cnsh/cnexp-cncms-stg/legal-page-app.yaml',
      '../../../env/stg/mi-lz-ack-shared-perf-r-cnsz/cnexp-cncms-stg/legal-page-app.yaml',
      '../../../env/perf/mi-lz-ack-shared-perf-r-cnsh/cnexp-cncms-perf/legal-page-app.yaml',
      '../../../env/perf/mi-lz-ack-shared-perf-r-cnsz/cnexp-cncms-perf/legal-page-app.yaml',
      '../../../env/prod/mi-lz-ack-shared-prod-r-cnsh/cnexp-cncms-prod/legal-page-app.yaml',
      '../../../env/prod/mi-lz-ack-shared-prod-r-cnsz/cnexp-cncms-prod/legal-page-app.yaml',
    ].forEach((envFile) => {
      const source = readFileSync(envFile, 'utf8');

      expect(source).toContain('LEGAL_PAGE_PUBLIC_BASE_PATH');
      expect(source).toContain('value: /legal-pages');
      expect(source).toContain('LEGAL_PAGE_STATIC_SLUGS');
      expect(source).toContain(`value: ${legalPageStaticSlugs}`);
    });
  });

  it('keeps legal-page route files grouped by feature name', () => {
    expect(existsSync('src/app/(legal-page)/[slug]/page.tsx')).toBe(true);
    expect(existsSync('src/app/(legal-page)/preview/[slug]/page.tsx')).toBe(
      true
    );
    expect(existsSync('src/app/api/draft/legal-page/route.ts')).toBe(true);
    expect(existsSync('src/app/api/revalidate/legal-page/route.ts')).toBe(true);
    expect(existsSync('src/app/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/preview/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/legal-pages/[slug]/page.tsx')).toBe(false);
    expect(existsSync('src/app/preview/legal-pages/[slug]/page.tsx')).toBe(
      false
    );
  });

  it('pre-renders the public legal-page slug route with ISR regeneration enabled', () => {
    const source = readFileSync('src/app/(legal-page)/[slug]/page.tsx', 'utf8');

    expect(source).toContain("export const dynamic = 'force-static';");
    expect(source).toContain('export const dynamicParams = true;');
    expect(source).toContain('export const revalidate = 31536000;');
    expect(source).toContain('generateStaticParams');
    expect(source).toContain('getLegalPageStaticParams');
    expect(source).toContain('fetchLegalPage');
    expect(source).toContain('LegalPage');
  });

  it('renders the preview legal-page slug route dynamically through draft mode', () => {
    const source = readFileSync(
      'src/app/(legal-page)/preview/[slug]/page.tsx',
      'utf8'
    );

    expect(source).toContain("export const dynamic = 'force-dynamic';");
    expect(source).toContain("from 'next/headers'");
    expect(source).toContain('draftMode');
    expect(source).toContain('getLegalPagePreviewSecret');
    expect(source).toContain('fetchLegalPage');
    expect(source).toContain("cache: 'no-store'");
    expect(source).toContain('LegalPage');
    expect(source).not.toContain('generateStaticParams');
    expect(source).not.toContain("export const dynamic = 'force-static';");
    expect(source).not.toContain('export const dynamicParams = false;');
  });

  it('exposes a protected legal-page draft mode entry route', () => {
    const source = readFileSync(
      'src/app/api/draft/legal-page/route.ts',
      'utf8'
    );

    expect(source).toContain("from 'next/headers'");
    expect(source).toContain("from 'next/navigation'");
    expect(source).toContain('draftMode');
    expect(source).toContain('redirect');
    expect(source).toContain('getLegalPageDraftModeSecret');
    expect(source).toContain('getLegalPagePublicBasePath');
    expect(source).toContain('getLegalPagePreviewSecret');
    expect(source).toContain('fetchLegalPage');
    expect(source).toContain("cache: 'no-store'");
    expect(source).toContain(
      '`${getLegalPagePublicBasePath()}/preview/${encodeURIComponent(slug)}`'
    );
  });

  it('exposes an authenticated legal-page revalidation route', () => {
    const source = readFileSync(
      'src/app/api/revalidate/legal-page/route.ts',
      'utf8'
    );

    expect(source).toContain("from 'next/cache'");
    expect(source).toContain('revalidatePath');
    expect(source).toContain('isLegalPageRevalidateSecretValid');
    expect(source).toContain('export async function GET');
    expect(source).toContain('export async function POST');
  });
});
