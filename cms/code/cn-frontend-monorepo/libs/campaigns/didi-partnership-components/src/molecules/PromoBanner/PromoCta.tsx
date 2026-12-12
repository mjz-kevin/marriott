'use client';

import {
  BenefitCardStatus,
  BenefitStoreState,
  useBenefitStore,
} from '../../stores';
import {
  CmsComponentHideStatus,
  CtaAction,
  DidiRelationship,
  MemberTier,
  getHiddenConditions,
  userTierToDidiLevel,
} from '../../utils';
import { ErrorResponse, claimBenefitAction } from '../../actions';
import {
  TrackingButton,
  pushTrackingBlock,
} from '../../atoms/Tracking/Component';
import { useActionState, useState } from 'react';

import { ApiErrorCodes } from '../../services/api-errors';
import { AuthUser } from '../../services';
import { ClaimBenefitResponse } from '../../services/api.interfaces';
import { Drawer } from '../../atoms/Drawer';
import { ErrorIcon } from '../../atoms/Icons/Error';
import { ErrorTrackingModal } from '../TrackingModal/Component';
import ForwardedArrow from '../../atoms/ForwardedArrow';
import { LinkageDrawer } from '../LinkageDrawer/Component';
import { PopupContent } from '../PopupContent/Component';
import { PopupContentBlock } from '../PopupContent/block-data';
import { Spinner } from '../../atoms/Icons/Spinning';
import { Toast } from '../../atoms/Toast';
import { TrackingEvent } from '../../types';
import clsx from 'clsx';
import { getBenefitRemainDay } from '../../utils';
import { openDeepLink } from '../../services/h5-bridge';
import qs from 'query-string';
import styles from './PromoFooter.module.scss';
import { useSession } from '../../atoms/Provider/Component';

export type CtaItemProps = {
  label: string;
  url: string;
  condition?: string;
  hideCondition?: string;
  content?: PopupContentBlock;
  tracking?: TrackingEvent;
};

export type CtaTextItem = {
  text: string[];
  url?: string;
  condition?: string;
  hideCondition?: string;
  content?: PopupContentBlock | null;
  tracking?: TrackingEvent;
};

export const DeepLinkButton = (props: {
  label: string;
  appLink: string;
  cnWebLink?: string | undefined;
  tracking?: TrackingEvent;
}) => {
  const { label, appLink, cnWebLink, tracking } = props;
  const onCtaClick = () => {
    if (appLink) {
      openDeepLink(appLink || '', cnWebLink);
    }
  };
  return (
    <TrackingButton
      className={styles.ddLinkBtn}
      onClick={onCtaClick}
      tracking={tracking}
      label={label}
    >
      <span className={styles.linkLabel}>{label}</span>
    </TrackingButton>
  );
};
export const ClaimButton = (props: {
  label: string;
  tracking?: TrackingEvent;
}) => {
  const { label, tracking } = props;
  const store = useBenefitStore<BenefitStoreState>((state) => state);
  const [modalOpen, setModalOpen] = useState(false);
  const [showToast, setShowToast] = useState(false);
  const [actionState, formAction, loading] = useActionState(
    async (prevState: Partial<BenefitStoreState>) => {
      try {
        const res = await claimBenefitAction();
        if ((res as ErrorResponse).error) {
          setModalOpen(true);
          return { ...prevState, error: (res as ErrorResponse).error };
        }
        const remain = getBenefitRemainDay(res as { levelExpireTime: string });
        store.setClaimedCardInfo({
          cardLevel: (res as ClaimBenefitResponse).memberLevel as string,
          status: BenefitCardStatus.Claimed,
          remainDays: remain,
        });

        setShowToast(true);
        return { ...prevState, status: BenefitCardStatus.Claimed };
      } catch {
        // silently return on network errors (e.g., net::ERR_ABORTED)
        // to avoid hitting the error boundary
        setModalOpen(true);
        return { ...prevState, error: { message: ApiErrorCodes.default } };
      }
    },
    {
      status: store.claimedCardInfo?.status as BenefitCardStatus,
      error: null,
    }
  );
  const { data: session } = useSession();
  const user = session?.user as AuthUser;
  const didiLevel = userTierToDidiLevel(user?.tier as MemberTier);
  const isInactive =
    !didiLevel || // regular member
    store.claimedCardInfo?.status === BenefitCardStatus.Claimed; // claimed
  const onModalClose = () => {
    setModalOpen(false);
  };
  return (
    <>
      <form action={formAction}>
        <TrackingButton
          className={clsx(styles.ddLinkBtn, {
            [styles.ddLinkInactiveBtn]: isInactive,
          })}
          disabled={loading}
          tracking={tracking}
          label={label}
        >
          {loading ? (
            <span className={styles.spinnerContainer}>
              领取中
              <Spinner />
            </span>
          ) : (
            <span className={styles.linkLabel}>{label}</span>
          )}
        </TrackingButton>
      </form>
      <Toast
        isOpen={showToast}
        message="领取成功"
        duration={3000}
        onClose={() => setShowToast(false)}
      />
      <ErrorTrackingModal
        error={actionState.error || null}
        isOpen={modalOpen}
        onClose={onModalClose}
        contentClassName={styles.modalContent}
      >
        <div className={styles.errContent}>
          <ErrorIcon width={40} height={40} />
          <p className={styles.errMsg}>
            {actionState.error?.message}
            {actionState.error?.code && (
              <span>[{actionState.error?.code}]</span>
            )}
          </p>
          <span />
        </div>
      </ErrorTrackingModal>
    </>
  );
};

export const RenderItemItem = ({ item }: { item: CtaTextItem }) => {
  if (!item) {
    return null;
  }
  const [drawerOpen, setDrawerOpen] = useState(false);

  const { data: session } = useSession();
  const didiBenefitAPIError = useBenefitStore((s) => s.didiBenefitAPIError);
  const user = session?.user as any;
  const condition = user?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  if (item.condition && item.condition !== condition) {
    return null;
  }
  const memberTierAPIError = session?.user?.memberTierAPIError ?? false;
  const relationshipAPIError = session?.user?.relationshipAPIError ?? false;
  const hiddenConditions = getHiddenConditions({
    memberTierAPIError,
    relationshipAPIError,
    didiBenefitAPIError,
  });

  const shouldHidden =
    !!item.hideCondition &&
    hiddenConditions.includes(item.hideCondition as CmsComponentHideStatus);
  if (shouldHidden) {
    return null;
  }
  const onAction = () => {
    if (!item.url) return;
    const urlParams = qs.parse(item.url || '');
    const { action } = urlParams;
    if (!action) return;
    if (item.tracking) {
      pushTrackingBlock({ ...item.tracking, label: item.text.join(' ') });
    }
    if (action === CtaAction.DiDiBenefitDeepLink && urlParams.appLink) {
      openDeepLink(urlParams.appLink as string, urlParams.cnWebLink as string);
    } else if (action === CtaAction.PopupContent) {
      if (!item.content) {
        return;
      }
      onOpen();
    }
  };
  const onOpen = () => {
    setDrawerOpen(true);
  };
  const onClose = () => {
    setDrawerOpen(false);
  };
  return (
    <>
      <div onClick={onAction} style={{ cursor: 'pointer' }}>
        {item.text.map((line) => (
          <div key={line} className={styles.ctaText}>
            <span>{line}</span>
            <span>
              <ForwardedArrow fill="black" />
            </span>
          </div>
        ))}
      </div>
      <Drawer isOpen={drawerOpen} onClose={onClose}>
        <PopupContent
          section={item.content as PopupContentBlock}
          onClose={onClose}
        />
      </Drawer>
    </>
  );
};

export const PromoCta = (item: CtaItemProps) => {
  const queryParams = new URLSearchParams(item.url);
  const { data: session } = useSession();
  const didiBenefitAPIError = useBenefitStore((s) => s.didiBenefitAPIError);
  if (!item.label) return null;
  const condition = (session?.user as any)?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  const shouldNotRender = item.condition && item.condition !== condition;
  if (shouldNotRender) {
    return null;
  }
  const memberTierAPIError = session?.user?.memberTierAPIError ?? false;
  const relationshipAPIError = session?.user?.relationshipAPIError ?? false;
  const hiddenConditions = getHiddenConditions({
    memberTierAPIError,
    relationshipAPIError,
    didiBenefitAPIError,
  });

  const shouldHidden =
    !!item.hideCondition &&
    hiddenConditions.includes(item.hideCondition as CmsComponentHideStatus);
  if (shouldHidden) {
    return null;
  }
  if (queryParams.get('action') === CtaAction.DiDiBenefitClaim) {
    return <ClaimButton label={item.label} tracking={item.tracking} />;
  }
  if (queryParams.get('action') === CtaAction.DiDiBenefitDeepLink) {
    return (
      <DeepLinkButton
        label={item.label}
        appLink={queryParams.get('appLink') as string}
        cnWebLink={queryParams.get('cnWebLink') as string}
        tracking={item.tracking}
      />
    );
  }
  if (!item.content) {
    return null;
  }
  return (
    <LinkageDrawer
      section={item.content as PopupContentBlock}
      tracking={item.tracking}
      label={
        <TrackingButton tracking={item.tracking} label={item.label}>
          {item.label}
        </TrackingButton>
      }
    ></LinkageDrawer>
  );
};
