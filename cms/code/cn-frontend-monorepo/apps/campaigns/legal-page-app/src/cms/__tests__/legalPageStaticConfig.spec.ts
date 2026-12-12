import {
  getLegalPageDraftModeSecret,
  getLegalPagePreviewSecret,
  getLegalPagePublicBasePath,
  getLegalPageStaticParams,
  getLegalPageStaticSlugs,
  isLegalPageDraftModeSecretValid,
} from '../legalPageStaticConfig';
import {
  getLegalPageRevalidatePath,
  getLegalPageRevalidateSecret,
  isLegalPageRevalidateSecretValid,
} from '../legalPageRevalidateConfig';

describe('legalPageStaticConfig', () => {
  const configuredStaticSlugs = [
    'personal-information-collection',
    'product-articles',
    'program-terms-and-conditions',
    'terms',
    'china-mainland-privacy-policy-abstract',
    'china-mainland-privacy-policy',
  ];
  const originalStaticSlugs = process.env.LEGAL_PAGE_STATIC_SLUGS;
  const originalPreviewSecret = process.env.LEGAL_PAGE_PREVIEW_SECRET;
  const originalDraftModeSecret = process.env.LEGAL_PAGE_DRAFT_MODE_SECRET;
  const originalPublicBasePath = process.env.LEGAL_PAGE_PUBLIC_BASE_PATH;
  const originalRevalidateSecret = process.env.LEGAL_PAGE_REVALIDATE_SECRET;

  afterEach(() => {
    if (originalStaticSlugs === undefined) {
      delete process.env.LEGAL_PAGE_STATIC_SLUGS;
    } else {
      process.env.LEGAL_PAGE_STATIC_SLUGS = originalStaticSlugs;
    }

    if (originalPreviewSecret === undefined) {
      delete process.env.LEGAL_PAGE_PREVIEW_SECRET;
    } else {
      process.env.LEGAL_PAGE_PREVIEW_SECRET = originalPreviewSecret;
    }

    if (originalDraftModeSecret === undefined) {
      delete process.env.LEGAL_PAGE_DRAFT_MODE_SECRET;
    } else {
      process.env.LEGAL_PAGE_DRAFT_MODE_SECRET = originalDraftModeSecret;
    }

    if (originalPublicBasePath === undefined) {
      delete process.env.LEGAL_PAGE_PUBLIC_BASE_PATH;
    } else {
      process.env.LEGAL_PAGE_PUBLIC_BASE_PATH = originalPublicBasePath;
    }

    if (originalRevalidateSecret === undefined) {
      delete process.env.LEGAL_PAGE_REVALIDATE_SECRET;
    } else {
      process.env.LEGAL_PAGE_REVALIDATE_SECRET = originalRevalidateSecret;
    }
  });

  it('reads comma-separated static slugs from env config', () => {
    process.env.LEGAL_PAGE_STATIC_SLUGS = configuredStaticSlugs.join(', ');

    expect(getLegalPageStaticSlugs()).toEqual(configuredStaticSlugs);
    expect(getLegalPageStaticParams()).toEqual(
      configuredStaticSlugs.map((slug) => ({ slug }))
    );
  });

  it('reads semicolon-separated static slugs from env config', () => {
    process.env.LEGAL_PAGE_STATIC_SLUGS = configuredStaticSlugs.join(';');

    expect(getLegalPageStaticSlugs()).toEqual(configuredStaticSlugs);
    expect(getLegalPageStaticParams()).toEqual(
      configuredStaticSlugs.map((slug) => ({ slug }))
    );
  });

  it('ignores empty values in the static slug list', () => {
    process.env.LEGAL_PAGE_STATIC_SLUGS = ` ${configuredStaticSlugs[0]}, ,${configuredStaticSlugs[1]}, `;

    expect(getLegalPageStaticSlugs()).toEqual([
      configuredStaticSlugs[0],
      configuredStaticSlugs[1],
    ]);
  });

  it('throws a readable config error when static slugs are missing', () => {
    delete process.env.LEGAL_PAGE_STATIC_SLUGS;

    expect(() => getLegalPageStaticSlugs()).toThrow(
      'LEGAL_PAGE_STATIC_SLUGS is required for static generation'
    );
  });

  it('reads the optional preview secret from env config', () => {
    process.env.LEGAL_PAGE_PREVIEW_SECRET = 'cncms_pk_test';

    expect(getLegalPagePreviewSecret()).toBe('cncms_pk_test');
  });

  it('reads the legal-page draft mode secret from env config', () => {
    process.env.LEGAL_PAGE_DRAFT_MODE_SECRET = 'draft_entry_secret';

    expect(getLegalPageDraftModeSecret()).toBe('draft_entry_secret');
  });

  it('validates the legal-page draft mode secret without accepting blanks', () => {
    process.env.LEGAL_PAGE_DRAFT_MODE_SECRET = 'draft_entry_secret';

    expect(isLegalPageDraftModeSecretValid('draft_entry_secret')).toBe(true);
    expect(isLegalPageDraftModeSecretValid('wrong_secret')).toBe(false);
    expect(isLegalPageDraftModeSecretValid(undefined)).toBe(false);
    expect(isLegalPageDraftModeSecretValid('')).toBe(false);
  });

  it('normalizes the legal-page public base path for browser redirects', () => {
    delete process.env.LEGAL_PAGE_PUBLIC_BASE_PATH;

    expect(getLegalPagePublicBasePath()).toBe('');

    process.env.LEGAL_PAGE_PUBLIC_BASE_PATH = ' legal-pages/ ';

    expect(getLegalPagePublicBasePath()).toBe('/legal-pages');
  });

  it('reads the legal-page revalidate secret from env config', () => {
    process.env.LEGAL_PAGE_REVALIDATE_SECRET = 'revalidate_test_secret';

    expect(getLegalPageRevalidateSecret()).toBe('revalidate_test_secret');
  });

  it('validates the legal-page revalidate secret without accepting blanks', () => {
    process.env.LEGAL_PAGE_REVALIDATE_SECRET = 'revalidate_test_secret';

    expect(isLegalPageRevalidateSecretValid('revalidate_test_secret')).toBe(
      true
    );
    expect(isLegalPageRevalidateSecretValid('wrong_secret')).toBe(false);
    expect(isLegalPageRevalidateSecretValid(undefined)).toBe(false);
    expect(isLegalPageRevalidateSecretValid('')).toBe(false);
  });

  it('builds the public and preview revalidate paths', () => {
    expect(getLegalPageRevalidatePath({ slug: 'terms' })).toBe('/terms');
    expect(getLegalPageRevalidatePath({ preview: true, slug: 'terms' })).toBe(
      '/preview/terms'
    );
  });
});
