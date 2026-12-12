import {
  DidiLevel,
  MemberTier,
  getBenefitRemainDay,
  getUserBenefitLevel,
  sortBenefitCardsByTier,
} from '../../../utils';

import { BenefitCardStatus } from '../../../stores';
import { BenefitCardView } from '../BenefitCard';
import { BenefitsHydrator } from '../../../stores/BenefitsHydrator';
import { BlockBase } from '@marriott/shared-cms-renderer';
import { MemberBenefit } from '../../../services/api.interfaces';
import { PromoBannerSection } from '../block-data';
import { PromoCarousel } from '../PromoCarousel';
import { auth } from '../../../services';
import dayjs from 'dayjs';
import { getBenefitCards } from '../../../actions';
import styles from './PromoContent.module.scss';

const getBenefitStats = (
  cardLevel: string,
  userTier: MemberTier,
  benefits: MemberBenefit | null,
  hasClaimed: boolean
) => {
  if (!benefits) return BenefitCardStatus.None;
  // claimed
  if (hasClaimed) {
    return benefits?.didiMemberLevel === cardLevel
      ? BenefitCardStatus.Claimed
      : BenefitCardStatus.None;
  }

  // only check targetMemberLevel if has not claimed
  const isTargetCard = benefits?.targetMemberLevel === cardLevel;
  const canAccessLevel = [
    MemberTier.Silver,
    MemberTier.Gold,
    MemberTier.Platinum,
    MemberTier.Titanium,
    MemberTier.Ambassador,
  ];
  // eligible
  if (isTargetCard && canAccessLevel.includes(userTier)) {
    return BenefitCardStatus.Eligible;
  }

  // inactive card
  return BenefitCardStatus.None;
};
function getDidiLevelFromCardItem(item: BlockBase) {
  const cardLevel = item.layout?.find(
    (i) => i.blockType === 'card-header'
  )?.level;
  return cardLevel;
}

export const BenefitCardCarousel = async (props: {
  section: PromoBannerSection;
}) => {
  const { section } = props;

  if (section.blockType != 'carousel') {
    return null;
  }
  const session = await auth();
  const data = section.layout ?? [];
  const items = sortBenefitCardsByTier<BlockBase>(data as BlockBase[]);
  const benefits = session?.user?.isLinked ? await getBenefitCards() : null;
  const didiBenefitAPIError = !!(session?.user?.isLinked && !benefits);
  const userTier = session?.user?.tier as MemberTier;
  const validDidiBenefitCardLevels = items.map(getDidiLevelFromCardItem);

  const hasClaimed = function (benefits: MemberBenefit | null) {
    if (!benefits) return false;
    if (
      benefits.levelIsUnion &&
      validDidiBenefitCardLevels.includes(benefits.didiMemberLevel)
    ) {
      const expireTime = benefits?.levelExpireTime || 0;
      const isValid = dayjs(expireTime).isAfter(dayjs());
      if (isValid) {
        return true;
      }
    }
    return false;
  };

  const cards = items.map((item) => {
    const cardLevel = getDidiLevelFromCardItem(item);
    const status = getBenefitStats(
      cardLevel,
      userTier,
      benefits,
      hasClaimed(benefits)
    );
    const remain =
      status === BenefitCardStatus.Claimed
        ? getBenefitRemainDay(benefits)
        : null;
    const { isCurrentTier, cls, cardTierName } = getUserBenefitLevel(
      userTier,
      cardLevel
    );

    return {
      status,
      remain,
      isCurrentTier,
      cls,
      cardTierName,
      block: item,
      cardLevel,
    };
  });
  const isClaimed = cards.some(
    (item) => item.status === BenefitCardStatus.Claimed
  );
  const activeLevel = !session?.user?.isLinked
    ? DidiLevel.v7
    : (isClaimed && benefits?.didiMemberLevel
        ? benefits.didiMemberLevel
        : (benefits?.targetMemberLevel as string)) || DidiLevel.v5;

  return (
    <>
      <BenefitsHydrator didiBenefitAPIError={didiBenefitAPIError} />
      <PromoCarousel
        slideClassName={styles.carouselItem}
        aria-label="Promotional content"
        activeLevel={activeLevel}
        options={{ showDots: true }}
      >
        {cards.map((item, index) => {
          return (
            <BenefitCardView
              key={'benefit-card-' + index}
              cardStatus={item.status}
              remain={item.remain}
              headerClassname={item.cls}
              isCurrentTier={item.isCurrentTier}
              item={item.block}
              cardTierName={item.cardTierName as string}
              cardLevel={item.cardLevel as string}
            />
          );
        })}
      </PromoCarousel>
    </>
  );
};
