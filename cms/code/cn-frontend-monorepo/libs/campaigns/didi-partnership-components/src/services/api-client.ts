'use server';

import {
  ApiErrorCodes,
  getApiErrorMessages,
  handleDidiBindApiError,
} from './api-errors';
import {
  ClaimBenefitResponse,
  ExchangeTokenResponse,
  MemberBenefit,
  MemberPromotion,
  MemberPromotionData,
  MemberTierInfo,
  RelationshipResponse,
} from './api.interfaces';
import { MemberTier, ServiceError, isEmpty } from '../utils';
import { getTransactionId, logger } from './logger';

import { auth } from './auth';
import { marriottLevelCodeMapping } from './member';
import { tokenManager } from './token-manager';

const apiBaseUrl = process.env.API_BASE_URL || 'http://localhost:8080';
const partnerApiUrl = '/api/partner';
const authBaseUrl = '/api/auth';
const defaultApiTimeoutSeconds = 12;

const getApiTimeoutSeconds = () => {
  const timeoutSeconds = Number(process.env.API_TIMEOUT_SECONDS);
  return Number.isFinite(timeoutSeconds) && timeoutSeconds > 0
    ? timeoutSeconds
    : defaultApiTimeoutSeconds;
};

export const request = async (
  api: string,
  options?: RequestInit,
  transId?: string
) => {
  const url = `${apiBaseUrl}${api}`;
  const txId = transId || (await getTransactionId());
  logger.info(
    { txId, url, method: options?.method || 'GET' },
    'API request started'
  );

  let res: Response;
  const fetchOptions: RequestInit = {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'X-Correlation-Id': txId,
      ...options?.headers,
    },
  };
  try {
    res = await fetch(url, fetchOptions);
  } catch (err: any) {
    logger.error({ txId, url, err: err.message }, 'API request network error');
    throw err;
  }
  if (!res.ok) {
    const responseText = await res.text();
    logger.error(
      { txId, url, status: res.status, responseText },
      `API request failed: ${res.status} ${res.statusText}`
    );

    let body: any;
    try {
      body = JSON.parse(responseText);
    } catch {
      // response body is not valid JSON — i.e. 401 Unauthorized HTML page from gateway
      const code = `8${res.status}`;
      throw new ServiceError({ code, message: responseText });
    }

    if (body?.error) {
      throw new ServiceError(body.error);
    }
    const errPayload = {
      code: `${res.status}`,
      message: `HTTP ${res.status}: ${res.statusText}`,
    };
    throw new ServiceError(errPayload);
  }

  logger.info({ txId, url, status: res.status }, 'API request completed');
  const body = await res.json();
  return body;
};

export const getBasicAuthToken = async () => {
  const basicAuthToken = [
    process.env.DIDI_CHANNEL_CLIENT_ID,
    process.env.DIDI_CHANNEL_CLIENT_SECRET,
  ].join(':');
  return Buffer.from(basicAuthToken).toString('base64');
};

export const exchangeToken = async (payload: {
  code: string;
  state: string;
  clientId: string;
}): Promise<ExchangeTokenResponse | null> => {
  const txId = await getTransactionId();
  try {
    const url = `${authBaseUrl}/v1/seamless-auth/token`;
    const basicAuthToken = await getBasicAuthToken();
    const response = await request(url, {
      method: 'POST',
      headers: {
        Authorization: `Basic ${basicAuthToken}`,
      },
      signal: AbortSignal.timeout(getApiTimeoutSeconds() * 1000),
      body: JSON.stringify({
        authorizationCode: payload.code,
        state: payload.state,
        clientId: payload.clientId,
      }),
    });
    if (!response) {
      logger.warn({ txId }, 'exchangeToken returned empty response');
      return null;
    }
    return response;
  } catch (err: any) {
    logger.error({ txId, err: err.message }, 'exchangeToken failed');
    return null;
  }
};

const marriottTierLevelTypeCodeToName = (levelTypeCode: string) => {
  const item = Object.keys(marriottLevelCodeMapping).find((key) =>
    marriottLevelCodeMapping[
      key as keyof typeof marriottLevelCodeMapping
    ].includes(levelTypeCode)
  );
  return item || MemberTier.Default;
};

const promoCodeMapping = {
  DDV8: '白金卡',
  DDV7: '白金卡',
  DDV6: '金卡',
  DDV5: '银卡',
};
export const queryMemberPromotions = async (
  memberId: string,
  accessToken: string
): Promise<MemberPromotion> => {
  const txId = await getTransactionId();
  try {
    const url = `${partnerApiUrl}/v1/members/${memberId}/promotions`;
    const response = await request(
      url,
      {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
      },
      txId
    );
    if (response && Array.isArray(response)) {
      const data = response as MemberPromotionData[];
      const progress = isEmpty(data) ? null : data[0];
      if (!progress) {
        return { data: null };
      }
      return {
        data: {
          ...progress,
          promoName:
            promoCodeMapping[progress.promoId as keyof typeof promoCodeMapping],
        },
      };
    }
    return { data: null };
  } catch (err: any) {
    logger.error(
      { txId, memberId, err: err.message },
      'queryMemberPromotions failed'
    );
    if (err instanceof ServiceError) {
      return { error: err.toJSON() };
    }
    return { error: { message: err.message } };
  }
};

export const queryMemberTier = async (
  memberId: string,
  accessToken: string
): Promise<MemberTierInfo | null> => {
  const txId = await getTransactionId();
  try {
    if (!accessToken) {
      logger.warn({ txId, memberId }, 'queryMemberTier: missing accessToken');
      return null;
    }
    const url = `${partnerApiUrl}/v1/members/${memberId}`;
    const response = await request(
      url,
      {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
        signal: AbortSignal.timeout(getApiTimeoutSeconds() * 1000),
      },
      txId
    );

    return {
      marriottTierCode: response.marriottTierCode,
      marriottTierLevelTypeCode: response.marriottTierLevelTypeCode,
      tier: marriottTierLevelTypeCodeToName(response.marriottTierLevelTypeCode),
    };
  } catch (err: any) {
    logger.error(
      { txId, memberId, err: err.message },
      'queryMemberTier failed'
    );
    return null;
  }
};

export const queryDiDiBenefits = async (): Promise<MemberBenefit | null> => {
  const txId = await getTransactionId();
  try {
    const session = await auth();
    if (!session?.user) {
      logger.warn({ txId }, 'queryDiDiBenefits: missing session');
      return null;
    }

    const accessToken = await tokenManager.getAccessToken(
      session.user.sessionId as string
    );
    const memberId = session.user.id;
    const didiOpenId = session.user.entityId;
    const unionLevel = session.user.unionLevel;
    let url = `${partnerApiUrl}/v1/members/${memberId}/benefits?partner=DD&didiOpenId=${didiOpenId}`;
    if (!isEmpty(unionLevel)) {
      url += `&unionLevel=${unionLevel}`;
    }
    const response = await request(
      url,
      {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
      },
      txId
    );
    return {
      ...response,
    };
  } catch (err: any) {
    logger.error({ txId, err: err.message }, 'queryDiDiBenefits failed');
    return null;
  }
};

export const claimDiDiBenefits = async (payload: {
  didiOpenId: string;
  unionLevel: string;
  memberId: string;
  accessToken: string;
}): Promise<ClaimBenefitResponse | null> => {
  const txId = await getTransactionId();
  try {
    const { didiOpenId, unionLevel, memberId, accessToken } = payload;
    const url = `${partnerApiUrl}/v1/members/${memberId}/benefits?partner=DD`;
    const response = await request(
      url,
      {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
        body: JSON.stringify({
          didiOpenId,
          unionLevel,
        }),
      },
      txId
    ).catch((err) => {
      handleDidiBindApiError(err);
      throw err;
    });
    if (response && !response.success) {
      const message = getApiErrorMessages(response.errno);
      throw new ServiceError({ code: response.errno, message });
    }
    return response;
  } catch (err: any) {
    logger.error(
      { txId, memberId: payload.memberId, err: err.message, code: err.code },
      'claimDiDiBenefits failed'
    );
    if (err instanceof ServiceError) {
      throw err;
    }
    throw new Error(ApiErrorCodes.default);
  }
};

export const queryRelationship = async (
  memberId: string,
  accessToken: string
): Promise<RelationshipResponse | null> => {
  const txId = await getTransactionId();
  try {
    if (!memberId || !accessToken) {
      logger.warn(
        { txId, memberId },
        'queryRelationship: missing memberId or accessToken'
      );
      return null;
    }
    const url = `${partnerApiUrl}/v1/members/${memberId}/relationships`;
    const response = await request(
      url,
      {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
        signal: AbortSignal.timeout(getApiTimeoutSeconds() * 1000),
      },
      txId
    );
    return response as RelationshipResponse;
  } catch (err: any) {
    logger.error(
      { txId, memberId, err: err.message },
      'queryRelationship failed'
    );
    return null;
  }
};
