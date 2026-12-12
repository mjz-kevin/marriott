/**
 * Integration tests for the audience-parameters `validateOptions` hook.
 *
 * Regression for MLC-154: invalid input must throw a Payload `ValidationError`
 * attached to the offending field (so the admin UI renders an inline message),
 * never a bare Error that surfaces as a generic "Something went wrong" toast.
 */
/* cspell:ignore audparam */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload } from 'payload'
import getCMS from '@/utilities/getCMS'

// lowerCamelCase namespace so seeded keys pass the `key` validation while
// remaining matchable by a `like` cleanup filter.
const SLUG_NS = 'audparamTest'

let payload: Payload

const cleanup = async () => {
  await payload.delete({
    collection: 'audience-parameters',
    where: { key: { like: SLUG_NS } },
  })
}

const fieldErrorsOf = (err: unknown): FieldError[] => {
  const data = (err as { data?: { errors?: FieldError[] } })?.data
  return Array.isArray(data?.errors) ? data!.errors! : []
}

type FieldError = { path?: string; message?: string }

beforeAll(async () => {
  payload = await getCMS()
  await cleanup()
})

afterAll(async () => {
  await cleanup()
})

describe('audience-parameters validateOptions hook', () => {
  it('rejects an enum parameter with no options, error attached to `options`', async () => {
    expect.assertions(3)
    try {
      await payload.create({
        collection: 'audience-parameters',
        data: { key: `${SLUG_NS}NoOptions`, label: 'No options', type: 'enum', source: 'wire' },
      })
    } catch (err) {
      expect((err as { name?: string }).name).toBe('ValidationError')
      const errors = fieldErrorsOf(err)
      expect(errors.some((e) => e.path === 'options')).toBe(true)
      expect(errors.every((e) => typeof e.message === 'string' && e.message.length > 0)).toBe(true)
    }
  })

  it('rejects a non-lowerCamelCase key, error attached to `key`', async () => {
    expect.assertions(2)
    try {
      await payload.create({
        collection: 'audience-parameters',
        data: { key: 'Bad Key 154', label: 'Bad key', type: 'text', source: 'wire' },
      })
    } catch (err) {
      expect((err as { name?: string }).name).toBe('ValidationError')
      expect(fieldErrorsOf(err).some((e) => e.path === 'key')).toBe(true)
    }
  })

  it('rejects a server-sourced parameter with no provider, error attached to `serverProvider`', async () => {
    expect.assertions(2)
    try {
      await payload.create({
        collection: 'audience-parameters',
        data: {
          key: `${SLUG_NS}ServerNoProvider`,
          label: 'Server',
          type: 'text',
          source: 'server',
        },
      })
    } catch (err) {
      expect((err as { name?: string }).name).toBe('ValidationError')
      expect(fieldErrorsOf(err).some((e) => e.path === 'serverProvider')).toBe(true)
    }
  })

  it('accepts a valid enum parameter with options', async () => {
    const doc = await payload.create({
      collection: 'audience-parameters',
      data: {
        key: `${SLUG_NS}Valid`,
        label: 'Valid',
        type: 'enum',
        source: 'wire',
        options: [{ value: 'a', label: 'A' }],
      },
    })
    expect(doc.id).toBeDefined()
  })
})
