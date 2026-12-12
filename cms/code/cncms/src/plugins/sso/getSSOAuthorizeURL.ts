import { formatAdminURL } from 'payload/shared'

type GetSSOAuthorizeURLArgs = {
  apiRoute: string
  endpointSlug: string
  serverURL: string
  userSlug: string
}

type SSOLoginMetadata = {
  authorizeURL?: unknown
}

export const getSSOAuthorizeURL = async ({
  apiRoute,
  endpointSlug,
  serverURL,
  userSlug,
}: GetSSOAuthorizeURLArgs): Promise<string | null> => {
  const searchParams = new URLSearchParams({ serverURL })
  const response = await fetch(
    formatAdminURL({
      apiRoute,
      path: `/${userSlug}/${endpointSlug}/meta?${searchParams.toString()}`,
      relative: true,
    }),
  )

  if (!response.ok) return null

  const data = (await response.json()) as SSOLoginMetadata
  return typeof data.authorizeURL === 'string' && data.authorizeURL ? data.authorizeURL : null
}
