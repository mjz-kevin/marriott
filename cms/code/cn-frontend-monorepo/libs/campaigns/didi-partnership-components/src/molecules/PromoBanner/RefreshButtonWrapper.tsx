'use client';

import {
  RefreshButtonDisplayCondition,
  getRefreshButtonDisplayConditions,
} from '../../utils';

import { RefreshButton } from '../../atoms/RefreshButton';
import { refreshMemberProfileAction } from '../../actions';
import styles from './Component.module.scss';
import { useBenefitStore } from '../../stores';
import { useSession } from '../../atoms/Provider/Component';

interface RefreshButtonWrapperProps {
  /**
   * Optional external condition to force-show the refresh button
   * (e.g. `refreshBtnCondition` from the CMS block payload).
   */
  condition?: string;
  className?: string;
}

export function RefreshButtonWrapper({
  condition,
  className,
}: RefreshButtonWrapperProps) {
  const { data: session } = useSession();
  const memberTierAPIError = session?.user?.memberTierAPIError ?? false;
  const relationshipAPIError = session?.user?.relationshipAPIError ?? false;
  const didiBenefitAPIError = useBenefitStore((s) => s.didiBenefitAPIError);
  const displayConditions = getRefreshButtonDisplayConditions({
    memberTierAPIError,
    relationshipAPIError,
    didiBenefitAPIError,
  });
  if (displayConditions.includes(condition as RefreshButtonDisplayCondition)) {
    const onRefresh =
      memberTierAPIError || relationshipAPIError
        ? async () => {
            await refreshMemberProfileAction();
          }
        : undefined;
    return (
      <footer className={styles.footer}>
        <RefreshButton className={className} onClick={onRefresh} />
      </footer>
    );
  }

  return <></>;
}
