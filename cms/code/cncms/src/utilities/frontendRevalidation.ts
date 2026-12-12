declare module 'payload' {
  interface CollectionCustom {
    frontendRevalidation?: FrontendRevalidationCollectionConfig
  }
}

export type FrontendRevalidationCollectionConfig = {
  requiresSlug?: boolean
  secretEnv: string
  urlEnv: string
}

type FrontendRevalidationEnv = Record<string, string | undefined>

type RevalidateFrontendArgs = {
  collectionSlug: string
  env?: FrontendRevalidationEnv
  fetchImpl?: typeof fetch
  frontendRevalidation: FrontendRevalidationCollectionConfig
  slug?: string
}

type RevalidateFrontendResult = {
  ok: boolean
  status: number
  url: string
}

type FrontendRevalidationLogger = {
  error: (context: Record<string, unknown>, message: string) => void
  info: (context: Record<string, unknown>, message: string) => void
}

type RevalidateFrontendAfterPublishArgs = RevalidateFrontendArgs & {
  docId: unknown
  logger: FrontendRevalidationLogger
}

const REVALIDATE_TIMEOUT_MS = 5000

function normalizeRequiredText(value: string, label: string): string {
  const normalized = value.trim()
  if (!normalized) {
    throw new Error(`${label} is required`)
  }

  return normalized
}

function buildRevalidateBody(
  frontendRevalidation: FrontendRevalidationCollectionConfig,
  slug: string | undefined,
): Record<string, string> {
  if (frontendRevalidation.requiresSlug) {
    return { slug: normalizeRequiredText(slug ?? '', 'Slug') }
  }

  return {}
}

export async function revalidateFrontend({
  collectionSlug,
  env = process.env,
  fetchImpl = fetch,
  frontendRevalidation,
  slug,
}: RevalidateFrontendArgs): Promise<RevalidateFrontendResult> {
  const url = normalizeRequiredText(
    env[frontendRevalidation.urlEnv] ?? '',
    `${collectionSlug} revalidate URL`,
  )
  const secret = normalizeRequiredText(
    env[frontendRevalidation.secretEnv] ?? '',
    `${collectionSlug} revalidate secret`,
  )

  const response = await fetchImpl(url, {
    body: JSON.stringify(buildRevalidateBody(frontendRevalidation, slug)),
    headers: {
      'content-type': 'application/json',
      'x-revalidate-secret': secret,
    },
    method: 'POST',
    signal: AbortSignal.timeout(REVALIDATE_TIMEOUT_MS),
  })

  return {
    ok: response.ok,
    status: response.status,
    url,
  }
}

export function revalidateFrontendAfterPublish({
  collectionSlug,
  docId,
  env,
  fetchImpl,
  frontendRevalidation,
  logger,
  slug,
}: RevalidateFrontendAfterPublishArgs): void {
  void (async () => {
    try {
      const result = await revalidateFrontend({
        collectionSlug,
        env,
        fetchImpl,
        frontendRevalidation,
        slug,
      })
      const logContext = {
        collection: collectionSlug,
        docId,
        slug,
        status: result.status,
        url: result.url,
      }

      if (result.ok) {
        logger.info(logContext, 'Frontend revalidation succeeded after publish')
      } else {
        logger.error(
          logContext,
          'Frontend revalidation returned an unsuccessful response after publish',
        )
      }
    } catch (err) {
      logger.error(
        { collection: collectionSlug, docId, err, slug },
        'Frontend revalidation failed after publish',
      )
    }
  })()
}
