import { appDownloadQuery } from './appDownloadQuery';

export type AppDownloadMedia = {
  readonly url: string;
  readonly alt?: string;
};

export type AppDownloadPage = {
  readonly slug: string;
  readonly pageTitle: string;
  readonly locale: string;
  readonly campaignImage: AppDownloadMedia;
  readonly panelBackgroundImage: AppDownloadMedia;
  readonly benefitCopy: string;
  readonly primaryCtaLabel: string;
  readonly supportingCopy?: string;
  readonly ctaDestination?: string;
};

type RawMedia = {
  url?: string | null;
  alt?: string | null;
};

type RawDocument = {
  pageTitle?: string | null;
  locale?: string | null;
  campaignImage?: RawMedia | null;
  panelBackgroundImage?: RawMedia | null;
  benefitCopy?: string | null;
  primaryCtaLabel?: string | null;
  supportingCopy?: string | null;
  ctaDestination?: string | null;
};

type AppDownloadGraphQLPayload = {
  data?: {
    cncms?: {
      appDownloadPage?: RawDocument | null;
    } | null;
  };
  errors?: Array<{ message?: string }>;
};

export type FetchAppDownloadPageParams = {
  readonly cache?: RequestCache;
  readonly slug: string;
  readonly subgraphUrl?: string;
};

const REQUIRED_CN_CMS_SUBGRAPH_URL = 'CN_CMS_SUBGRAPH_URL';
const DEFAULT_LOCALE = 'zh-CN';

export const getAppDownloadSubgraphUrl = () => {
  const subgraphUrl = process.env[REQUIRED_CN_CMS_SUBGRAPH_URL];

  if (!subgraphUrl) {
    throw new Error(`${REQUIRED_CN_CMS_SUBGRAPH_URL} is required`);
  }

  return subgraphUrl;
};

export const decodeCampaignSlug = (raw: string): string => {
  try {
    return decodeURIComponent(raw).trim();
  } catch {
    return '';
  }
};

const trimToUndefined = (value?: string | null): string | undefined => {
  const trimmed = value?.trim();
  return trimmed ? trimmed : undefined;
};

const mapMedia = (media?: RawMedia | null): AppDownloadMedia | null => {
  const url = trimToUndefined(media?.url);

  if (!url) {
    return null;
  }

  const alt = trimToUndefined(media?.alt);
  return alt ? { url, alt } : { url };
};

export const mapAppDownloadPage = (
  slug: string,
  raw: RawDocument | null | undefined
): AppDownloadPage | null => {
  if (!raw) {
    return null;
  }

  const pageTitle = trimToUndefined(raw.pageTitle);
  const campaignImage = mapMedia(raw.campaignImage);
  const panelBackgroundImage = mapMedia(raw.panelBackgroundImage);
  const benefitCopy = trimToUndefined(raw.benefitCopy);
  const primaryCtaLabel = trimToUndefined(raw.primaryCtaLabel);

  if (
    !pageTitle ||
    !campaignImage ||
    !panelBackgroundImage ||
    !benefitCopy ||
    !primaryCtaLabel
  ) {
    return null;
  }

  const supportingCopy = trimToUndefined(raw.supportingCopy);
  const ctaDestination = trimToUndefined(raw.ctaDestination);

  return {
    slug,
    pageTitle,
    locale: trimToUndefined(raw.locale) ?? DEFAULT_LOCALE,
    campaignImage,
    panelBackgroundImage,
    benefitCopy,
    primaryCtaLabel,
    ...(supportingCopy ? { supportingCopy } : {}),
    ...(ctaDestination ? { ctaDestination } : {}),
  };
};

export async function fetchAppDownloadPage({
  cache = 'force-cache',
  slug,
  subgraphUrl,
}: FetchAppDownloadPageParams): Promise<AppDownloadPage | null> {
  const trimmedSlug = slug.trim();

  if (!trimmedSlug) {
    return null;
  }

  try {
    const endpoint = subgraphUrl ?? getAppDownloadSubgraphUrl();
    const response = await fetch(endpoint, {
      method: 'POST',
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        query: appDownloadQuery,
        variables: { slug: trimmedSlug },
      }),
      cache,
    });

    if (!response.ok) {
      return null;
    }

    const payload = (await response.json()) as AppDownloadGraphQLPayload;

    if (payload.errors?.length) {
      return null;
    }

    return mapAppDownloadPage(
      trimmedSlug,
      payload.data?.cncms?.appDownloadPage
    );
  } catch {
    return null;
  }
}
