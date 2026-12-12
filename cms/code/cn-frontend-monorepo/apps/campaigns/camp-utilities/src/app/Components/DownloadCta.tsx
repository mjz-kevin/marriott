'use client';

import { callOneLink } from './callOneLink';
import styles from './DownloadCta.module.scss';

type OneLinkOptions = Record<string, unknown>;

declare global {
  interface Window {
    OneLinkSDK?: {
      launchFromRefId?: (
        options?: OneLinkOptions
      ) => Promise<unknown> | unknown;
    };
  }
}

type DownloadCtaProps = {
  readonly label: string;
};

export function DownloadCta({ label }: DownloadCtaProps) {
  const onClick = () => {
    callOneLink(() => window.OneLinkSDK?.launchFromRefId?.());
  };

  return (
    <button
      type="button"
      className={styles.cta}
      data-testid="app-download-cta"
      onClick={onClick}
    >
      {label}
    </button>
  );
}
