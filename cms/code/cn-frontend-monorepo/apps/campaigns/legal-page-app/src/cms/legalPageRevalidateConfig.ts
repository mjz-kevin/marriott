import { timingSafeEqual } from 'node:crypto';

type LegalPageRevalidatePathParams = {
  preview?: boolean;
  slug: string;
};

export const getLegalPageRevalidateSecret = () =>
  process.env.LEGAL_PAGE_REVALIDATE_SECRET?.trim() || undefined;

export const isLegalPageRevalidateSecretValid = (
  candidate: string | null | undefined
) => {
  const expectedSecret = getLegalPageRevalidateSecret();
  const candidateSecret = candidate?.trim();

  if (!expectedSecret || !candidateSecret) {
    return false;
  }

  const expectedBuffer = Buffer.from(expectedSecret);
  const candidateBuffer = Buffer.from(candidateSecret);

  if (expectedBuffer.length !== candidateBuffer.length) {
    return false;
  }

  return timingSafeEqual(expectedBuffer, candidateBuffer);
};

export const getLegalPageRevalidatePath = ({
  preview = false,
  slug,
}: LegalPageRevalidatePathParams) => {
  const normalizedSlug = slug.trim().replace(/^\/+|\/+$/g, '');

  if (!normalizedSlug) {
    throw new Error('Legal Page revalidate slug is required');
  }

  return preview ? `/preview/${normalizedSlug}` : `/${normalizedSlug}`;
};
