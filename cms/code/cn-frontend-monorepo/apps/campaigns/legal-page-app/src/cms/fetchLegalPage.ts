import { legalPageQuery } from './legalPageQuery';

export type LegalPageMedia = {
  readonly alt?: string | null;
  readonly filename?: string | null;
  readonly id?: number | string | null;
  readonly mimeType?: string | null;
  readonly url?: string | null;
};

export type LegalPageDocument = {
  readonly backgroundImage?: LegalPageMedia | null;
  readonly content?: unknown;
  readonly description?: string | null;
  readonly id?: number | string | null;
  readonly slug?: string | null;
  readonly title?: string | null;
};

type LegalPageGraphQLResult = {
  cncms?: {
    legalPage?: LegalPageDocument | null;
  } | null;
};

type LegalPageGraphQLPayload = {
  data?: LegalPageGraphQLResult;
  errors?: Array<{ message?: string }>;
};

export type FetchLegalPageParams = {
  readonly cache?: RequestCache;
  readonly previewSecret?: string;
  readonly slug: string;
  readonly subgraphUrl?: string;
};

const REQUIRED_CN_CMS_SUBGRAPH_URL = 'CN_CMS_SUBGRAPH_URL';

export const getLegalPageSubgraphUrl = () => {
  const subgraphUrl = process.env[REQUIRED_CN_CMS_SUBGRAPH_URL];

  if (!subgraphUrl) {
    throw new Error(`${REQUIRED_CN_CMS_SUBGRAPH_URL} is required`);
  }

  return subgraphUrl;
};

export async function fetchLegalPage({
  cache = 'force-cache',
  previewSecret,
  slug,
  subgraphUrl = getLegalPageSubgraphUrl(),
}: FetchLegalPageParams): Promise<LegalPageDocument | null> {
  const variables: Record<string, string> = { slug };

  if (previewSecret) {
    variables.previewSecret = previewSecret;
  }

  const response = await fetch(subgraphUrl, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      query: legalPageQuery,
      variables,
    }),
    cache,
  });

  if (!response.ok) {
    throw new Error(
      `Legal Page GraphQL request failed with status ${response.status}`
    );
  }

  const payload = (await response.json()) as LegalPageGraphQLPayload;

  if (payload.errors?.length) {
    throw new Error(
      payload.errors
        .map((error) => error.message || 'Unknown GraphQL error')
        .join('; ')
    );
  }

  return payload.data?.cncms?.legalPage ?? null;
}
