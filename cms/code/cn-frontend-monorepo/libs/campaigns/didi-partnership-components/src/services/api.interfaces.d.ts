export type ExchangeTokenResponse = {
  accessToken: string;
  refreshToken: string;
  idToken: string;
  expiresIn: number;
};
export type MemberPromotionData = {
  maxGoal: number;
  goalBalance: number;
  offer: string;
  endDate: string;
  promoId: string;
  promoName: string;
  promoStatus: string;
};
export type MemberPromotion = {
  data?: MemberPromotionData | null;
  error?: { message: string; code?: string };
};

export type MemberTierResponse = {
  marriottTierCode: string;
  marriottTierLevelTypeCode: string;
};

export type MemberTierInfo = MemberTierResponse & {
  tier: string;
};

export type MemberBenefit = {
  didiMemberLevel: string;
  levelExpireTime: string;
  canReceive: boolean;
  targetMemberLevel: string;
  vChallengeExpireTime: string;
  didiMemberLevelName: string;
  targetMemberLevelName: string;
  levelIsUnion: boolean; // 是否领取礼遇卡
};

export type ClaimBenefitResponse = {
  success: boolean;
  errno: string;
  errmsg: string;
  didiOpenId: string;
  memberLevel: string;
  levelExpireTime: string;
};

export type RelationshipResponse = {
  linkStatus: string;
  entityId: string; // didi open id
};

export type ClaimFailedResponse = {
  success: boolean;
  errno: string;
  errmsg: string;
  didiOpenId: string;
};
