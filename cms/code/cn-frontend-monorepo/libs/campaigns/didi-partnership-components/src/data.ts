import { MemberTier } from './utils';
import type { Session } from '@marriott/shared-cms-renderer';

export async function fetchMemberTier(session?: Session): Promise<MemberTier> {
  return (session?.user?.tier as MemberTier) || MemberTier.Default;
}

export async function fetchDidiRelationShip(
  session?: Session
): Promise<boolean> {
  return false;
}

export function tierToLabel(tier: MemberTier): string {
  switch (tier) {
    case MemberTier.Bronze:
      return '';
    case MemberTier.Silver:
      return '银卡';
    case MemberTier.Gold:
      return '金卡';
    case MemberTier.Platinum:
      return '白金卡';
    case MemberTier.Titanium:
      return '钛金卡';
    case MemberTier.Ambassador:
      return '大使';
    default:
      return '';
  }
}
