export type TrackingEvent = {
  enabled: boolean;
  scope: string;
  eventName: string;
  trackImpression?: boolean;
  trackClick?: boolean;
  trackingId: string;
  additionMetaData: Record<string, string>;
  popupName?: string;
  moduleName?: string;
};
