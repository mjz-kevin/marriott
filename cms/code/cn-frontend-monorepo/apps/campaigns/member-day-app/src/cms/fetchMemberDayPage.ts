import { memberDayQuery } from './memberDayQuery';

type MemberDayGraphQLResult = {
  cncms?: {
    /** cncms schema field; local code treats the result as a Member Day page. */
    campaignTemplate?: unknown | null;
  } | null;
};

type MemberDayGraphQLPayload = {
  data?: MemberDayGraphQLResult;
  errors?: Array<{ message?: string }>;
};

export type FetchMemberDayPageParams = {
  readonly cache?: RequestCache;
  readonly previewSecret?: string;
  readonly slug: string;
  readonly subgraphUrl?: string;
};

const REQUIRED_CN_CMS_SUBGRAPH_URL = 'CN_CMS_SUBGRAPH_URL';

export const getMemberDaySubgraphUrl = () => {
  const subgraphUrl = process.env[REQUIRED_CN_CMS_SUBGRAPH_URL];

  if (!subgraphUrl) {
    throw new Error(`${REQUIRED_CN_CMS_SUBGRAPH_URL} is required`);
  }

  return subgraphUrl;
};

export async function fetchMemberDayPage({
  cache = 'force-cache',
  previewSecret,
  slug,
  subgraphUrl = getMemberDaySubgraphUrl(),
}: FetchMemberDayPageParams): Promise<unknown | null> {
  const variables: Record<string, string> = { slug };

  if (previewSecret) {
    variables.previewSecret = previewSecret;
  }

  const response = await fetch(subgraphUrl, {
    method: 'POST',
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      query: memberDayQuery,
      variables,
    }),
    cache,
  });

  if (!response.ok) {
    throw new Error(
      `Member Day GraphQL request failed with status ${response.status}`
    );
  }

  const payload = (await response.json()) as MemberDayGraphQLPayload;

  if (payload.errors?.length) {
    throw new Error(
      payload.errors
        .map((error) => error.message || 'Unknown GraphQL error')
        .join('; ')
    );
  }

  return payload.data?.cncms?.campaignTemplate ?? null;
}
