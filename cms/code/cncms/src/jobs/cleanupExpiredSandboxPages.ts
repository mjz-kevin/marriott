import type { TaskHandler } from 'payload'

/**
 * Deletes sandbox page documents whose `expiresAt` timestamp has passed.
 * Designed to run on a cron schedule (e.g., hourly).
 */
export const cleanupExpiredSandboxPages: TaskHandler<{ input: object; output: object }> = async ({
  req,
}) => {
  const now = new Date().toISOString()

  const expired = await req.payload.find({
    collection: 'sandbox-pages',
    where: {
      expiresAt: { less_than_equal: now },
    },
    limit: 100,
    pagination: false,
    depth: 0,
  })

  if (expired.docs.length === 0) {
    return { output: {} }
  }

  req.payload.logger.info(`Cleaning up ${expired.docs.length} expired Sandbox Page(s)`)

  for (const doc of expired.docs) {
    await req.payload.delete({
      collection: 'sandbox-pages',
      id: doc.id,
      req,
    })
  }

  return { output: {} }
}
