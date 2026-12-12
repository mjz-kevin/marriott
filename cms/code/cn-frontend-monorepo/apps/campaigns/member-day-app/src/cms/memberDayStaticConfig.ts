const REQUIRED_MEMBER_DAY_STATIC_SLUGS = 'MEMBER_DAY_STATIC_SLUGS';
const MEMBER_DAY_DRAFT_MODE_SECRET = 'MEMBER_DAY_DRAFT_MODE_SECRET';
const MEMBER_DAY_PUBLIC_BASE_PATH = 'MEMBER_DAY_PUBLIC_BASE_PATH';

const normalizePublicBasePath = (basePath: string) => {
  const normalizedPath = basePath.trim().replace(/^\/+|\/+$/g, '');

  return normalizedPath ? `/${normalizedPath}` : '';
};

export const getMemberDaySlug = () => {
  const slugs = Array.from(
    new Set(
      (process.env[REQUIRED_MEMBER_DAY_STATIC_SLUGS] ?? '')
        .split(',')
        .map((slug) => slug.trim())
        .filter(Boolean)
    )
  );

  if (!slugs.length) {
    throw new Error(
      `${REQUIRED_MEMBER_DAY_STATIC_SLUGS} is required for static generation`
    );
  }

  if (slugs.length > 1) {
    throw new Error(
      `${REQUIRED_MEMBER_DAY_STATIC_SLUGS} must contain exactly one slug`
    );
  }

  return slugs[0];
};

export const getMemberDayPreviewSecret = () =>
  process.env.MEMBER_DAY_PREVIEW_SECRET?.trim() || undefined;

export const getMemberDayDraftModeSecret = () =>
  process.env[MEMBER_DAY_DRAFT_MODE_SECRET]?.trim() || undefined;

export const getMemberDayPublicBasePath = () =>
  normalizePublicBasePath(process.env[MEMBER_DAY_PUBLIC_BASE_PATH] ?? '');

export const isMemberDayDraftModeSecretValid = (secret?: string | null) => {
  const expectedSecret = getMemberDayDraftModeSecret();
  const incomingSecret = secret?.trim();

  return Boolean(
    expectedSecret && incomingSecret && incomingSecret === expectedSecret
  );
};
