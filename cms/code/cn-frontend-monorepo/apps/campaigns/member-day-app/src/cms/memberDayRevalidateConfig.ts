import { timingSafeEqual } from 'node:crypto';
import { getMemberDaySlug } from './memberDayStaticConfig';

type MemberDayRevalidatePathParams = {
  preview?: boolean;
};

export const getMemberDayRevalidateSecret = () =>
  process.env.MEMBER_DAY_REVALIDATE_SECRET?.trim() || undefined;

export const isMemberDayRevalidateSecretValid = (
  candidate: string | null | undefined
) => {
  const expectedSecret = getMemberDayRevalidateSecret();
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

export const getMemberDayRevalidatePath = ({
  preview = false,
}: MemberDayRevalidatePathParams = {}) => {
  getMemberDaySlug();

  return preview ? '/preview' : '/';
};
