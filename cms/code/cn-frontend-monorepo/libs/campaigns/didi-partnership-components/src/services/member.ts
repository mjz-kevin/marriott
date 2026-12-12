import { MemberTier } from '../utils';

export enum MarriottTierCode {
  MRD = 'MRD',
  MGD = 'MGD',
  SAC = 'SAC',
  SAR = 'SAR',
  SLR = 'SLR',

  GAC = 'GAC',
  GAR = 'GAR',
  GLR = 'GLR',

  PAC = 'PAC',
  PAR = 'PAR',
  PLR = 'PLR',

  PPC = 'PPC',
  PPR = 'PPR',
  PL7 = 'PL7',

  PFS = 'PFS',
  PFR = 'PFR',
}

export const marriottLevelCodeMapping = {
  [MemberTier.Bronze]: ['MRD', 'MGD'],
  [MemberTier.Silver]: ['SAC', 'SAR', 'SLR'],
  [MemberTier.Gold]: ['GAC', 'GAR', 'GLR'],
  [MemberTier.Platinum]: ['PAC', 'PAR', 'PLR'],
  [MemberTier.Titanium]: ['PPC', 'PPR', 'PL7'],
  [MemberTier.Ambassador]: ['PFS', 'PFR'],
};

export const tierCodeNames = {
  [MarriottTierCode.MRD]: '会员',
  [MarriottTierCode.MGD]: '会员',
  // silver
  [MarriottTierCode.SAC]: '尊贵银卡会员',
  [MarriottTierCode.SAR]: '尊贵银卡会员',
  [MarriottTierCode.SLR]: '尊贵银卡终生会员',
  // gold
  [MarriottTierCode.GAC]: '尊贵金卡会员',
  [MarriottTierCode.GAR]: '尊贵金卡会员',
  [MarriottTierCode.GLR]: '尊贵金卡终生会员',
  // platinum
  [MarriottTierCode.PAC]: '尊贵白金卡会员',
  [MarriottTierCode.PAR]: '尊贵白金卡会员',
  [MarriottTierCode.PLR]: '尊贵白金卡终生会员',
  // titanium
  [MarriottTierCode.PPC]: '尊贵钛金卡会员',
  [MarriottTierCode.PPR]: '尊贵钛金卡会员',
  [MarriottTierCode.PL7]: '尊贵钛金卡终生会员',
  // ambassador
  [MarriottTierCode.PFS]: '尊贵大使会员',
  [MarriottTierCode.PFR]: '尊贵大使会员',
};

export const tierCodeToName = (levelTypeCode: MarriottTierCode) => {
  return tierCodeNames[levelTypeCode] || '';
};
