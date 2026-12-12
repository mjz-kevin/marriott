'use server';

import { auth, tokenManager, unstable_update } from '../services';
import {
  claimDiDiBenefits,
  queryDiDiBenefits,
  queryMemberPromotions,
} from '../services/api-client';

import { ApiErrorCodes } from '../services/api-errors';
import { ClaimBenefitResponse } from '../services/api.interfaces';

const AUTH_ERROR_MSG = '认证已过期，请完全退出活动专题页后重新进入，再继续操作';

export type ErrorResponse = { error: { message: string; code?: string } };
export type ClaimResponse = ClaimBenefitResponse | ErrorResponse;

export const refreshMemberProfileAction = async () => {
  const session = await auth();
  const user = session?.user;
  if (!user?.sessionId || !user.id) {
    return { error: { message: AUTH_ERROR_MSG } };
  }

  if (!user.memberTierAPIError && !user.relationshipAPIError) {
    return { success: true };
  }

  await unstable_update({});
  return { success: true };
};

export const claimBenefitAction = async (): Promise<ClaimResponse> => {
  try {
    const session = await auth();
    const user = session?.user;
    if (!user) {
      throw new Error(AUTH_ERROR_MSG);
    }
    const accessToken = await tokenManager.getAccessToken(
      user.sessionId as string
    );
    if (!accessToken) {
      throw new Error(AUTH_ERROR_MSG);
    }
    const unionLevel = user.unionLevel as string;
    const response = await claimDiDiBenefits({
      memberId: user.id as string,
      didiOpenId: user.entityId as string,
      unionLevel,
      accessToken,
    });
    if (!response) {
      throw new Error(ApiErrorCodes.default);
    }
    return { ...response };
  } catch (error: any) {
    return { error: { message: error.message, code: error.code } };
  }
};

export const getMemberPromotions = async () => {
  const session = await auth();
  const user = session?.user;
  if (!user) {
    return { error: { message: AUTH_ERROR_MSG }, data: null };
  }
  const accessToken = await tokenManager.getAccessToken(
    user.sessionId as string
  );
  if (!accessToken) {
    return { error: { message: AUTH_ERROR_MSG }, data: null };
  }
  const res = await queryMemberPromotions(
    user.id as string,
    accessToken as string
  );
  return res;
};

export const getBenefitCards = async () => {
  return queryDiDiBenefits();
};
