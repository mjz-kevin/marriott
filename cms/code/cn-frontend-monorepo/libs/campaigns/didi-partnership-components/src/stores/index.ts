import { create } from 'zustand';

export interface ClaimedCardInfo {
  cardLevel: string;
  status: BenefitCardStatus;
  remainDays?: number | null;
}

export enum BenefitCardStatus {
  None = 'none',
  Claimed = 'claimed',
  Eligible = 'eligible',
  Ineligible = 'ineligible',
}
export type BenefitStoreState = {
  claimed: boolean;
  eligible: boolean;
  didiBenefitAPIError: boolean;
  error: { message: string; code?: string } | null;
  isExpanded: boolean;
  claimedCardInfo?: ClaimedCardInfo;
  setDidiBenefitAPIError: (err: boolean) => void;
  setClaimed: (claimed: boolean) => void;
  setEligible: (eligible: boolean) => void;
  setExpanded: (isExpanded: boolean) => void;
  setClaimedCardInfo: (payload: Partial<ClaimedCardInfo>) => void;
};

export const useBenefitStore = create<BenefitStoreState>((set) => ({
  claimed: false,
  eligible: false,
  didiBenefitAPIError: false,
  error: null,
  isExpanded: false,
  setDidiBenefitAPIError: (didiBenefitAPIError: boolean) =>
    set({ didiBenefitAPIError }),
  setClaimed: (claimed: boolean) => set({ claimed }),
  setEligible: (eligible: boolean) => set({ eligible }),
  setExpanded: (isExpanded: boolean) => set({ isExpanded }),
  setClaimedCardInfo: (payload: Partial<ClaimedCardInfo>) =>
    set((state) => {
      return {
        claimedCardInfo: {
          ...state.claimedCardInfo,
          ...payload,
        } as ClaimedCardInfo,
      };
    }),
}));

type SectionError = { message: string; code?: string };
export type PromoProgressBannerStoreState = {
  error: SectionError | null;
  setError: (error: SectionError | null) => void;
};

export const usePromoProgressBannerStore =
  create<PromoProgressBannerStoreState>((set) => ({
    error: null,
    setError: (error: SectionError | null) => set({ error }),
  }));
