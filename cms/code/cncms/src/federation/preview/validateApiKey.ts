import { GraphQLError } from 'graphql'
import type { Payload } from 'payload'

interface ValidateApiKeyOptions {
  /** The queried collection slug (for audit/tracking) */
  collection: string
  /** The queried document slug (for audit/tracking) */
  slug: string
}

interface ValidatedKey {
  id: number
  name: string
}

/**
 * Validates a preview API key against the `api-keys` collection.
 *
 * Checks that:
 * 1. The key exists and is active.
 * 2. The key has not expired.
 *
 * On success, asynchronously updates `lastUsedAt`/`lastUsedInfo` on the key
 * record and creates an audit log entry.
 *
 * Throws a GraphQL UNAUTHORIZED error if validation fails.
 */
export async function validateApiKey(
  previewSecret: string,
  payload: Payload,
  options: ValidateApiKeyOptions,
): Promise<ValidatedKey> {
  const result = await payload.find({
    collection: 'api-keys',
    where: {
      key: { equals: previewSecret },
      active: { equals: true },
    },
    limit: 1,
    overrideAccess: true,
  })

  const apiKey = result.docs[0]
  if (!apiKey) {
    throw new GraphQLError('Invalid or inactive API key', {
      extensions: { code: 'UNAUTHORIZED' },
    })
  }

  if (apiKey.expiresAt && new Date(apiKey.expiresAt) < new Date()) {
    throw new GraphQLError('API key has expired', {
      extensions: { code: 'UNAUTHORIZED' },
    })
  }

  // Fire-and-forget: update last-used tracking and create audit log entry
  const now = new Date().toISOString()
  void recordKeyUsage(payload, apiKey.id, apiKey.name, now, options)

  return { id: apiKey.id, name: apiKey.name }
}

/**
 * Records API key usage: updates the key record and creates an audit log entry.
 * Runs asynchronously — errors are logged but do not affect the response.
 */
async function recordKeyUsage(
  payload: Payload,
  keyId: number,
  keyName: string,
  timestamp: string,
  options: ValidateApiKeyOptions,
): Promise<void> {
  try {
    // Update last-used info on the key record
    await payload.update({
      collection: 'api-keys',
      id: keyId,
      data: {
        lastUsedAt: timestamp,
        lastUsedInfo: {
          collection: options.collection,
          slug: options.slug,
          timestamp,
        },
      },
      overrideAccess: true,
    })

    // Create audit log entry
    await payload.create({
      collection: 'audit-logs',
      data: {
        operation: 'preview-access',
        onCollection: options.collection,
        documentId: options.slug,
        type: 'audit',
        activeRole: null,
        matchedPermission: null,
        submittedDoc: {
          apiKeyId: keyId,
          apiKeyName: keyName,
          collection: options.collection,
          slug: options.slug,
        },
      },
      overrideAccess: true,
    })
  } catch (error) {
    payload.logger.error(
      { error, keyId, collection: options.collection, slug: options.slug },
      'Failed to record API key usage',
    )
  }
}
