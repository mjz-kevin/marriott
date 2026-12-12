import { queryMemberTier, queryRelationship } from './api-client';

import { MarriottTierCode } from './member';
import { MemberTier } from '../utils';
import { tokenManager } from './token-manager';

export type MemberProfileRefreshTargets = {
  memberTier: boolean;
  relationship: boolean;
};

export type MemberProfileSessionPatch = {
  tier?: MemberTier;
  tierCode?: MarriottTierCode;
  unionLevel?: string;
  memberTierAPIError?: boolean;
  isLinked?: boolean;
  entityId?: string;
  relationshipAPIError?: boolean;
};

export type MemberProfileRefreshResult =
  | {
      status: 'refreshed';
      patch: MemberProfileSessionPatch;
    }
  | {
      status: 'auth-expired';
    };

export const refreshMemberProfile = async (
  sessionId: string,
  memberId: string,
  targets: MemberProfileRefreshTargets
): Promise<MemberProfileRefreshResult> => {
  const accessToken = await tokenManager.getAccessToken(sessionId);
  if (!accessToken) {
    return { status: 'auth-expired' };
  }

  const [memberTier, relationship] = await Promise.all([
    targets.memberTier
      ? queryMemberTier(memberId, accessToken)
      : Promise.resolve(undefined),
    targets.relationship
      ? queryRelationship(memberId, accessToken)
      : Promise.resolve(undefined),
  ]);
  const patch: MemberProfileSessionPatch = {};

  if (targets.memberTier) {
    patch.memberTierAPIError = memberTier === null;
    if (memberTier) {
      patch.tier = memberTier.tier as MemberTier;
      patch.tierCode = memberTier.marriottTierLevelTypeCode as MarriottTierCode;
      patch.unionLevel = memberTier.marriottTierCode;
    }
  }

  if (targets.relationship) {
    patch.relationshipAPIError = relationship === null;
    if (relationship) {
      patch.isLinked = relationship.linkStatus === 'LINKED';
      patch.entityId = relationship.entityId || '';
    }
  }

  return { status: 'refreshed', patch };
};
