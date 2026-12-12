/* THIS FILE WAS GENERATED AUTOMATICALLY BY PAYLOAD. */
/* DO NOT MODIFY IT BECAUSE IT COULD BE REWRITTEN AT ANY TIME. */
import config from '@payload-config'
import '@payloadcms/next/css'
import { GRAPHQL_PLAYGROUND_GET } from '@payloadcms/next/routes'
import { isDevelopment } from '@/utilities/nodeEnv'
import { getServerSideURL } from '@/utilities/getURL'
import { NextResponse } from 'next/server'

// GRAPHQL_PLAYGROUND_GET returns 404 if in production
const originalGET = GRAPHQL_PLAYGROUND_GET(config)

export const GET = async (request: Request) => {
  if (isDevelopment()) {
    const serverURL = getServerSideURL()
    const graphqlEndpoint = `${serverURL}/api/subgraph`
    const encodedEndpoint = encodeURIComponent(graphqlEndpoint)
    const graphqlPlaygroundURL = `https://studio.apollographql.com/sandbox/explorer?endpoint=${encodedEndpoint}`

    return NextResponse.redirect(graphqlPlaygroundURL)
  }
  return originalGET(request)
}
