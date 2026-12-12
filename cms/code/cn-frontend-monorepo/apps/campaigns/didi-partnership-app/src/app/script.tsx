import Script from 'next/script';

export const QuickTrackingScript = (props: {
  appKey: string;
  trackDomain: string;
}) => {
  const { appKey, trackDomain } = props;

  return (
    <>
      <Script id="tracking-config" strategy="beforeInteractive">
        {`
          window.TRACKING_APP_KEY = ${JSON.stringify(appKey)};
          window.TRACKING_TRACK_DOMAIN = ${JSON.stringify(trackDomain)};
        `}
      </Script>
      <Script
        id="tracking-init"
        src="/didi/scripts/tracking.js"
        strategy="afterInteractive"
      />
      <Script
        id="beacon-aplus"
        src="https://o.alicdn.com/QTSDK/quicktracking-sdk/qt_web.cjs.js"
        strategy="afterInteractive"
      />
    </>
  );
};
