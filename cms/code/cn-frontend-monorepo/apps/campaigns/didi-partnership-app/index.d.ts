/* eslint-disable @typescript-eslint/no-explicit-any */
declare module '*.svg' {
  const content: any;
  export const ReactComponent: any;
  export default content;
}

declare global {
  interface Window {
    initTracking(apiKey: string): void;
    aplus_queue?: Array<Record<string, unknown>>;
    TRACKING_APP_KEY?: string;
    TRACKING_TRACK_DOMAIN?: string;
  }
}
