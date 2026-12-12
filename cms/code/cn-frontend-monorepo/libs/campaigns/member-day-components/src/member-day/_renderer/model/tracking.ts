import { aaTracking } from '../../../services/h5-bridge';

import type { MarriottTrackingPayload } from '../../../services/h5-bridge';
import type { MemberDayTracking } from './types';

type TrackingEventKind = 'click' | 'impression';

const isPrimitiveTrackingValue = (
  value: unknown
): value is string | number | boolean =>
  ['boolean', 'number', 'string'].includes(typeof value);

const trackingProperties = (
  tracking: MemberDayTracking
): MarriottTrackingPayload['properties'] => {
  const metadata = tracking.additionalMetadata ?? {};
  const properties: MarriottTrackingPayload['properties'] = {};

  for (const [key, value] of Object.entries(metadata)) {
    if (isPrimitiveTrackingValue(value)) {
      properties[key] = value;
    }
  }

  if (tracking.scope) properties.scope = tracking.scope;
  if (tracking.trackingId) properties.trackingId = tracking.trackingId;

  return Object.keys(properties).length ? properties : undefined;
};

const debugTracking = (
  kind: TrackingEventKind,
  pageName: string,
  tracking: MemberDayTracking | null | undefined,
  payload: MarriottTrackingPayload | null
) => {
  if (typeof window === 'undefined') return;

  console.info('[member-day aaTracking]', {
    kind,
    pageName,
    payload,
    tracking,
  });
};

export const createMemberDayTrackingPayload = (
  tracking: MemberDayTracking | null | undefined,
  kind: TrackingEventKind,
  pageName: string
): MarriottTrackingPayload | null => {
  if (!tracking || tracking.enabled !== true) return null;

  return {
    eventType: {
      action: tracking.eventName ?? undefined,
      type: kind === 'click' ? 'action' : 'state',
    },
    pageName,
    properties: trackingProperties(tracking),
  };
};

export const trackMemberDayClick = (
  tracking: MemberDayTracking | null | undefined,
  pageName: string
) => {
  const payload = createMemberDayTrackingPayload(tracking, 'click', pageName);
  debugTracking('click', pageName, tracking, payload);
  if (payload) aaTracking(payload);
};

export const trackMemberDayImpression = (
  tracking: MemberDayTracking | null | undefined,
  pageName: string
) => {
  const payload = createMemberDayTrackingPayload(
    tracking,
    'impression',
    pageName
  );
  debugTracking('impression', pageName, tracking, payload);
  if (payload) aaTracking(payload);
};
