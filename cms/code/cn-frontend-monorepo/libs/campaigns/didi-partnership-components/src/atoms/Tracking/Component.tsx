'use client';

import { Button, ButtonProps } from '../Button/Component';
import { HTMLAttributes, useEffect } from 'react';
import { MarriottTierCode, tierCodeToName } from '../../services/member';

import { TRACKING_PAGE_NAME } from '../../constants';
import { TrackingEvent } from '../../types';
import { getAplusQueue } from '../../utils';
import { useSession } from '../Provider/Component';

type AplusData = {
  action: string;
  payload: any[];
};
export const appendAplusData = (data: AplusData[]) => {
  const aplusQueue = getAplusQueue();
  data.map(({ action, payload }) => {
    aplusQueue.push({
      action,
      arguments: [...payload],
    });
  });
};

export const AppendTrackingData = (props: { data: AplusData[] }) => {
  const { data } = props;
  useEffect(() => {
    appendAplusData(data);
  }, []);
  return <></>;
};

export const AppendUser = () => {
  const { data: session } = useSession();
  useEffect(() => {
    if (!session?.user) return;
    const { user } = session;
    const tierName = tierCodeToName(user.tierCode as MarriottTierCode);
    appendAplusData([
      {
        action: 'aplus.setMetaInfo',
        payload: ['_user_id', user.id],
      },
      {
        action: 'aplus.record',
        payload: [
          '$$_user_profile',
          'OTHER',
          {
            member_level: tierName,
          },
        ],
      },
      {
        action: 'aplus.appendMetaInfo',
        payload: [
          'globalproperty',
          { binding_status: user.isLinked ? '是' : '否' },
        ],
      },
    ]);
  }, [session]);
  return <></>;
};

export const pushTrackingBlock = (
  data: TrackingEvent & { label?: string; popupName?: string }
) => {
  if (!data.trackClick || !data.enabled) return;
  const payload = { ...data.additionMetaData };
  if (data.popupName) {
    payload.popup_name = data.popupName;
  }
  if (data.label) {
    payload.button_name = data.label as string;
  }
  appendAplusData([
    {
      action: 'aplus.record',
      payload: [
        data.eventName,
        'CLK',
        {
          ...payload,
          button_name: data.label,
        },
      ],
    },
  ]);
};

export const TrackingElem = (
  props: {
    tracking?: TrackingEvent;
    label: string;
  } & HTMLAttributes<HTMLSpanElement>
) => {
  const { tracking, ...rest } = props;
  const onTracking = (e: React.MouseEvent<HTMLSpanElement>) => {
    props.onClick?.(e);
    if (!tracking?.trackClick || !tracking?.enabled) {
      return;
    }
    pushTrackingBlock({ ...tracking, label: props.label });
  };
  return (
    <span {...rest} onClick={onTracking}>
      {props.label}
    </span>
  );
};

export const TrackingButton = (
  props: {
    tracking?: TrackingEvent;
    label?: string;
    popupName?: string;
  } & ButtonProps
) => {
  const { tracking, label, popupName, ...rest } = props;
  const onTracking = (e: any) => {
    props.onClick?.(e);
    if (!tracking?.trackClick || !tracking?.enabled) {
      return;
    }
    pushTrackingBlock({ ...tracking, label: props.label, popupName });
  };
  return (
    <Button {...rest} onClick={onTracking}>
      {props.children || props.label}
    </Button>
  );
};

export const TrackingPage = (props: { tracking: TrackingEvent }) => {
  const { tracking } = props;
  useEffect(() => {
    if (!tracking?.enabled) return;
    appendAplusData([
      {
        action: 'aplus.sendPV',
        payload: [
          { is_auto: false },
          {
            ...tracking.additionMetaData,
            page_name: TRACKING_PAGE_NAME,
          },
        ],
      },
    ]);
  }, [tracking]);

  return <></>;
};
