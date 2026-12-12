'use server';

import { extractPlainTextLinesFromLexicalPayload, isRecord } from '../utils';
import { getTransactionId, logger } from './logger';

import type { PopupContentBlock } from '../molecules/PopupContent/block-data';
import type { PromoBannerSection } from '../molecules/PromoBanner/block-data';
import type { TrackingEvent } from '../types';
import { cmsPageMock } from './cms-mock';

// IMPORTANT! This file is a mock document for debugging purpose and will
// be updated constantly once CMS content has changed.
const cmsSubgraphUrl =
  process.env.NEXT_PUBLIC_CMS_SERVER_URL || 'https://dxp-dev.marriott.com.cn';
const cmsJsonPageSlug =
  process.env.NEXT_PUBLIC_CMS_JSON_PAGE_SLUG || 'didi-campaign-d187w9';
const cmsCacheTtl = process.env.NEXT_PUBLIC_CMS_CACHE_TTL
  ? Number(process.env.NEXT_PUBLIC_CMS_CACHE_TTL)
  : 180;

export const getCmsPageMock = async (): Promise<typeof cmsPageMock> => {
  return cmsPageMock;
};

export type JsonPageResponse = {
  id: string;
  title?: string | null;
  description?: unknown;
  slug: string;
  slugLockInd?: boolean | null;
  content?: unknown;
};

type JsonPageGraphqlResponse = {
  data?: {
    cncms?: {
      jsonPage?: JsonPageResponse | null;
    } | null;
  } | null;
  errors?: { message?: string }[];
};

const jsonPageQuery = `query JsonPage($slug: String!) {
  cncms {
    jsonPage(slug: $slug) {
      id title description slug slugLockInd
      content
    }
  }
}`;

export const getJsonPageBySlug = async (
  slug: string
): Promise<JsonPageResponse | null> => {
  const txId = await getTransactionId();
  logger.info({ txId }, `Fetching json page for slug: ${slug}`);
  const response = await fetch(`${cmsSubgraphUrl}/api/subgraph`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      query: jsonPageQuery,
      variables: { slug },
    }),
    next: { revalidate: cmsCacheTtl },
  });

  if (!response.ok) {
    logger.error(
      `Failed to fetch json page: ${response.status} ${response.statusText}`
    );
    return null;
  }

  const payload = (await response.json()) as JsonPageGraphqlResponse;
  if (payload.errors?.length) {
    logger.error(
      `Failed to fetch json page: ${payload.errors
        .map((error) => error.message)
        .filter(Boolean)
        .join('; ')}`
    );
    return null;
  }

  return payload.data?.cncms?.jsonPage ?? null;
};

export const getCmsPageData = async (): Promise<typeof cmsPageMock> => {
  try {
    const response = await getJsonPageBySlug(cmsJsonPageSlug);
    if (!response?.content) {
      logger.info(
        `No CMS page data found for slug: ${cmsJsonPageSlug}. Returning mock data.`
      );
      return getCmsPageMock();
    }
    return response.content as typeof cmsPageMock;
  } catch (error) {
    logger.error(
      `Error fetching CMS page data for slug: ${cmsJsonPageSlug}. Returning mock data. Error: ${error}`
    );
    return getCmsPageMock();
  }
};

export const getContentById = async (id: string) => {
  if (!id) {
    return;
  }
  const data = await getCmsPageData();
  return data.layout.find((item) => item.id === id) as
    | PopupContentBlock
    | undefined;
};

export const getModalBlock = async () => {
  const data = await getCmsPageData();
  return data.layout.find((item) => item.blockType === 'global-modal') as
    | PopupContentBlock
    | undefined;
};
export type CtaButtonItem = {
  url: string;
  label: string;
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
  content?: PopupContentBlock;
  tracking?: TrackingEvent;
};
export async function parseFooterCta(
  ctaSection: PromoBannerSection | undefined
): Promise<{
  ctaText: CtaTextItem[];
  ctaButton: CtaButtonItem[];
}> {
  const layout = ctaSection?.layout;
  if (!Array.isArray(layout)) return { ctaText: [], ctaButton: [] };

  const footnoteLines: CtaTextItem[] = [];
  const result = [];
  for (const raw of layout) {
    if (!isRecord(raw)) continue;
    const bt = raw.blockType;
    const urlParams = new URLSearchParams((raw.url as string) || '');
    const id = urlParams.get('id');
    const content = id ? await getContentById(id) : null;
    if (bt === 'cta-text' && 'text' in raw) {
      const lines = extractPlainTextLinesFromLexicalPayload(raw.text);
      footnoteLines.push({
        text: lines,
        url: typeof raw.url === 'string' ? raw.url : undefined,
        content,
        condition: raw.condition as string,
        hideCondition: raw.hideCondition as string,
        tracking: raw.tracking as TrackingEvent,
      } as CtaTextItem);
    }
    if (bt === 'cta-button') {
      result.push({
        label: raw.label,
        url: raw.url,
        condition: raw.condition,
        hideCondition: raw.hideCondition as string,
        content,
        tracking: raw.tracking,
      } as CtaButtonItem);
    }
  }

  return {
    ctaText: footnoteLines,
    ctaButton: result,
  };
}
