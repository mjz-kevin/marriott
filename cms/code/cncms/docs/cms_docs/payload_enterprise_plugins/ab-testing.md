# AB Testing Plugin (v3.0.0-beta.115)

This plugin provides a way to configure A/B testing variants for collections in Payload.

Files you will need to create:

- Collection for your pages
- Collection for your page variants
- Next.js page for your page
- Next.js page for your page variants
- Middleware to rewrite the path based on the variant

Below is an example of how you might set up your collections, pages, and middleware.

## Plugin Configuration

```ts
// /payload.config.ts
// It is a good idea to store the collection slug in a variable and re-use it
import { abTesting } from '@payloadcms/plugin-ab-testing/plugin'
import { payloadGlobalConfig } from '@payloadcms/plugin-ab-testing/adapters/PayloadGlobal'
// import { vercelEdgeConfig } from '@payloadcms/plugin-ab-testing/adapters/VercelEdge'
import { pageVariantsSlug } from './collections/PageVariants'

// An example function to generate a path, must return a string that starts with a '/'
const generateDocURL = ({ doc }: { doc?: { slug?: string } }) => `/${doc?.slug || ''}`

// Add the plugin to your payload config
export default buildConfig({
  // ...
  plugins: [
    abTesting({
      collections: {
        // The collection slug that you want to add variants to, 'pages' in this case
        pages: {
          generatePath: generateDocURL,
          // The data you want to store on a variant config (available in middleware)
          // These are example fields, you can wire up any data to save
          generateVariantData: ({
            doc,
            variantDoc,
          }: {
            doc: Page
            variantDoc: PageVariant
          }) => ({
            bucket: variantDoc.bucketID,
            rewritePath: `${generateDocURL({ doc })}/variants/${variantDoc.bucketID}`,
          }),
          // Your variant collection slug
          variantCollectionSlug: pageVariantsSlug,
        },
      },
      // storage: vercelEdgeConfig({
      //   configID: process.env.EDGE_CONFIG_ID,
      //   configURL: process.env.EDGE_CONFIG,
      //   vercelRestAPIAccessToken: process.env.VERCEL_REST_API_ACCESS_TOKEN,
      //   teamID: process.env.VERCEL_TEAM_ID, // optional
      //   manifestKey: 'ab-testing', // optional, defaults to 'ab-testing'
      // }),
      storage: payloadGlobalConfig({}),
    }),
  ],
})
```

## Collection Setup

You are in control, so you need to set up the collection and the variant collection.

### Main Collection Config Example

```ts
// /collections/Pages.ts
// Page collection example
import type { CollectionConfig, Field } from 'payload'

export const sharedFields: Field[] = [
  {
    name: 'title',
    type: 'text',
  },
]

export const Pages: CollectionConfig = {
  slug: 'pages',
  access: {
    read: () => true,
  },
  admin: {
    useAsTitle: 'title',
  },
  fields: [
    {
      name: 'slug',
      type: 'text',
      index: true,
      unique: true,
    },
    ...sharedFields,
  ],
}
```

### Variant Collection Config Example

```ts
// /collections/PageVariants.ts
// Page variants collection example
import type { CollectionConfig } from 'payload'
import { sharedFields } from '../Pages'

export const pageVariantsSlug = 'page-variants'

export const PageVariants: CollectionConfig = {
  slug: pageVariantsSlug,
  access: {
    read: () => true,
  },
  admin: {
    useAsTitle: 'title',
  },
  fields: [
    ...sharedFields,
    // Any custom fields specific to your variant
    {
      name: 'bucketID',
      type: 'select',
      index: true,
      options: ['a', 'b'],
      required: true,
    },
  ],
}
```

## Next.js Page Setup

You will need to create a page for your main collection and a page for your variant collection. Below are examples of how you might set up your pages.

### Next.js Non-Variant Page Setup

```tsx
// /app/[slug]/page.tsx
import type { Page } from '@/payload-types'
import configPromise from '@payload-config'
import { draftMode, headers } from 'next/headers'
import { notFound } from 'next/navigation'
import { getPayload } from 'payload'
import React from 'react'

export async function generateStaticParams() {
  const payload = await getPayload({ config: configPromise })
  const pages = await payload.find({
    collection: 'pages',
    draft: false,
    limit: 1000,
    overrideAccess: false,
  })

  return pages.docs?.map(({ slug }) => ({ slug }))
}

export const PageTemplate = ({ page }: { page: Page }) => {
  return (
    <div>
      {/* render your page here */}
    </div>
  )
}

export default async function Page({ params: { slug } }: { params: { slug: string } }) {
  const page = await queryPageBySlug({ slug })
  if (!page) notFound()

  return <PageTemplate page={page} />
}

const queryPageBySlug = async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = draftMode()

  const payload = await getPayload({ config: configPromise })
  const user = draft ? await payload.auth({ headers: headers() }) : undefined

  const result = await payload.find({
    collection: 'pages',
    draft,
    limit: 1,
    overrideAccess: false,
    user,
    where: {
      slug: {
        equals: slug,
      },
    },
  })

  return result.docs?.[0] || null
}
```

### Next.js Variant Page Setup

```tsx
// /app/[slug]/variants/[bucketID]/page.tsx
import type { Page, PageVariant } from '@/payload-types'
import { pageVariantsSlug } from '@/collections/PageVariants'
import configPromise from '@payload-config'
import { draftMode, headers } from 'next/headers'
import { redirect } from 'next/navigation'
import { getPayload } from 'payload'
import React from 'react'
import { PageTemplate } from '../page'

export async function generateStaticParams() {
  const payload = await getPayload({ config: configPromise })
  const pageVariants = await payload.find({
    collection: pageVariantsSlug,
    draft: false,
    limit: 1000,
    overrideAccess: false,
  })

  return pageVariants.docs?.map(({ bucketID }) => ({ bucketID }))
}

export default async function Page({
  params: { slug, bucketID },
}: {
  params: { slug: string; bucketID: string }
}) {
  const page = await queryPageVariantByBucket({ bucketID })
  if (!page) redirect(slug)

  return <PageTemplate page={page as Page} />
}

const queryPageVariantByBucket = async ({ bucketID }: { bucketID: string }) => {
  const { isEnabled: draft } = draftMode()

  const payload = await getPayload({ config: configPromise })
  const user = draft ? await payload.auth({ headers: headers() }) : undefined

  const result = await payload.find({
    collection: pageVariantsSlug,
    draft,
    limit: 1,
    overrideAccess: false,
    user,
    where: {
      bucketID: {
        equals: bucketID,
      },
    },
  })

  return result.docs?.[0] || null
}
```

## Middleware Setup

```ts
// /middleware.ts
import type { NextRequest } from 'next/server'
import { payloadGlobalConfig } from '@payloadcms/plugin-ab-testing/adapters/PayloadGlobal'
// import { vercelEdgeConfig } from './plugin/adapters/VercelEdge'
import { NextResponse } from 'next/server'
import type { ConfigVariantData } from './types'

const BASE_COOKIE_NAME = 'payload-ab-bucket'

export async function middleware(request: NextRequest) {
  const urlProperties = new URL(request.url)

  // if (!process.env.EDGE_CONFIG) return NextResponse.next()

  // const adapter = vercelEdgeConfig<ConfigVariantData>({
  //   configID: process.env.EDGE_CONFIG_ID,
  //   configURL: process.env.EDGE_CONFIG,
  //   vercelRestAPIAccessToken: process.env.VERCEL_REST_API_ACCESS_TOKEN,
  // })

  const adapter = payloadGlobalConfig<ConfigVariantData>({ serverURL: urlProperties.origin })

  // If the path is '/', we want to use '/home' as the path name since that is the slug
  // we are using in our collection for the "/" root page
  const pathNameToUse = urlProperties.pathname === '/' ? '/home' : urlProperties.pathname
  const pathVariants = await adapter.read({
    path: pathNameToUse,
  })

  const PATH_COOKIE_NAME = `${BASE_COOKIE_NAME}_${encodeURIComponent(pathNameToUse)}`

  if (pathVariants && pathVariants.length > 0) {
    const bucketFromCookie = request.cookies.get(PATH_COOKIE_NAME)?.value
    let bucketToMatch = bucketFromCookie

    if (!bucketToMatch) {
      // You could implement A/B route weighting here
      const randomIndex = Math.floor(Math.random() * (pathVariants.length + 1)) // +1 for the original
      bucketToMatch =
        randomIndex === pathVariants.length ? 'original' : pathVariants[randomIndex].bucket
    }

    if (bucketToMatch === 'original') {
      // don't rewrite path
      const res = NextResponse.next()
      if (!bucketFromCookie) res.cookies.set(PATH_COOKIE_NAME, bucketToMatch)
      return res
    } else {
      const matchingVariant = pathVariants.find(
        (variant) => variant.bucket === bucketToMatch,
      )

      if (matchingVariant) {
        const rewriteRes = NextResponse.rewrite(
          new URL(matchingVariant.rewritePath, request.url),
        )
        if (!bucketFromCookie && bucketToMatch)
          rewriteRes.cookies.set(PATH_COOKIE_NAME, bucketToMatch)
        return rewriteRes
      }
    }
  }

  return NextResponse.next()
}

export const config = {
  matcher: [
    /*
     * Match all request paths except for the ones starting with:
     * - api (API routes)
     * - _next/static (static files)
     * - _next/image (image optimization files)
     * - favicon.ico (favicon file)
     * - public folder
     */
    '/((?!api|_next/static|_next/image|favicon.ico|public).*)',
  ],
}
```

## Adapters

Currently, the plugin supports two storage adapters. You will use the adapter in your Payload config and in your middleware.

> **TIP:** It is a good idea to write the adapter one time and import it when you need to use it. This way you do not need to duplicate the configuration or remember to update it in multiple places if you make changes to its configuration.

### Payload Global

```ts
import { payloadGlobalConfig } from '@payloadcms/plugin-ab-testing'

const adapter = payloadGlobalConfig<ConfigVariantData>({
  globalSlug, // optional, defaults to '_abManifest'
  serverURL, // optional
  apiRoute, // optional, defaults to '/api'
})
```

### Vercel Edge

You must install `@vercel/edge-config` to use the Vercel Edge adapter.

```bash
pnpm i @vercel/edge-config
```

You will likely want to set the following environment variables in your Vercel project:

- `EDGE_CONFIG_ID`
- `EDGE_CONFIG`
- `VERCEL_REST_API_ACCESS_TOKEN`
- `VERCEL_TEAM_ID` (optional)

To learn more about Vercel's Edge Config and how to set it up, check out the [Vercel Edge Config documentation](https://vercel.com/docs/edge-config).

> **NOTE:** When configuring your Edge Config you will need to add a top-level key of `ab-testing` to your JSON file. This is configurable and you can adjust it by passing `manifestKey`.

```ts
import { vercelEdgeConfig } from '@payloadcms/plugin-ab-testing'

const adapter = vercelEdgeConfig<ConfigVariantData>({
  configID: process.env.EDGE_CONFIG_ID,
  configURL: process.env.EDGE_CONFIG,
  vercelRestAPIAccessToken: process.env.VERCEL_REST_API_ACCESS_TOKEN,
  teamID: process.env.VERCEL_TEAM_ID, // optional
  manifestKey: 'ab-testing', // optional, defaults to 'ab-testing'
})
```

#### Where to get values for the ENV variables

- **`EDGE_CONFIG`**: Follow the steps when connecting a project to an Edge Config. You will run `vercel env pull .env.development.local`, and the env file this creates will have the `EDGE_CONFIG` variable set. It will automatically apply it to your Vercel deployed project after connecting a project to an Edge Config.
- **`EDGE_CONFIG_ID`**: This is the ID of your Edge Config. You can find this in the Vercel dashboard when you are editing your Edge Config.
- **`VERCEL_TEAM_ID`**: See the Vercel Docs on how to find your [team ID](https://vercel.com/docs/accounts/team-id).
- **`VERCEL_REST_API_ACCESS_TOKEN`**: You can follow the Vercel Docs on how to create a token: [Vercel API Tokens](https://vercel.com/docs/rest-api#authentication).

## Other Plugin Config Options

- **`debug`** — boolean, default `false`. If set to `true`, the global manifest will be available in the admin panel.
- **`enabled`** — boolean, default `true`. If set to `false`, the plugin code will not run.
