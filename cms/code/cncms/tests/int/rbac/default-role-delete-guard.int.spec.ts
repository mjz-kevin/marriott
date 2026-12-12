/**
 * Integration test for the rbac-roles `beforeDelete` guard.
 *
 * Deleting a default role must throw a Payload `APIError` with a public 4xx
 * status so the admin UI surfaces the message, never a bare Error that renders
 * as a generic "Something went wrong" toast.
 */
import { describe, it, expect, beforeAll } from 'vitest'
import type { Payload } from 'payload'
import getCMS from '@/utilities/getCMS'

let payload: Payload

beforeAll(async () => {
  payload = await getCMS()
})

describe('rbac-roles default-role delete guard', () => {
  it('rejects deleting a default role with a public APIError', async () => {
    expect.assertions(3)
    const { docs } = await payload.find({
      collection: 'rbac-roles',
      where: { isDefault: { equals: true } },
      limit: 1,
    })
    const role = docs[0]
    expect(role).toBeDefined()
    try {
      await payload.delete({ collection: 'rbac-roles', id: role!.id })
    } catch (err) {
      expect((err as { status?: number }).status).toBe(403)
      expect((err as { message?: string }).message).toContain('Default roles cannot be deleted.')
    }
  })
})
