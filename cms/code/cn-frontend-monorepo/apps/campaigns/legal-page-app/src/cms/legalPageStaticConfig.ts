type LegalPageStaticParam = {
  slug: string;
};

const REQUIRED_LEGAL_PAGE_STATIC_SLUGS = 'LEGAL_PAGE_STATIC_SLUGS';
const LEGAL_PAGE_DRAFT_MODE_SECRET = 'LEGAL_PAGE_DRAFT_MODE_SECRET';
const LEGAL_PAGE_PUBLIC_BASE_PATH = 'LEGAL_PAGE_PUBLIC_BASE_PATH';

const normalizePublicBasePath = (basePath: string) => {
  const normalizedPath = basePath.trim().replace(/^\/+|\/+$/g, '');

  return normalizedPath ? `/${normalizedPath}` : '';
};

export const getLegalPageStaticSlugs = () => {
  const slugs = Array.from(
    new Set(
      (process.env[REQUIRED_LEGAL_PAGE_STATIC_SLUGS] ?? '')
        .split(/[;,]/)
        .map((slug) => slug.trim())
        .filter(Boolean)
    )
  );

  if (!slugs.length) {
    throw new Error(
      `${REQUIRED_LEGAL_PAGE_STATIC_SLUGS} is required for static generation`
    );
  }

  return slugs;
};

export const getLegalPageStaticParams = (): LegalPageStaticParam[] =>
  getLegalPageStaticSlugs().map((slug) => ({ slug }));

export const getLegalPagePreviewSecret = () =>
  process.env.LEGAL_PAGE_PREVIEW_SECRET?.trim() || undefined;

export const getLegalPageDraftModeSecret = () =>
  process.env[LEGAL_PAGE_DRAFT_MODE_SECRET]?.trim() || undefined;

export const getLegalPagePublicBasePath = () =>
  normalizePublicBasePath(process.env[LEGAL_PAGE_PUBLIC_BASE_PATH] ?? '');

export const isLegalPageDraftModeSecretValid = (secret?: string | null) => {
  const expectedSecret = getLegalPageDraftModeSecret();
  const incomingSecret = secret?.trim();

  return Boolean(
    expectedSecret && incomingSecret && incomingSecret === expectedSecret
  );
};
