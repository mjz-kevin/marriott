/**
 * Unit-style spec for tracking ID helpers and field hooks.
 * Pure logic — no DB.
 */
import { describe, expect, it, vi } from 'vitest'
import type { FieldHookArgs, GroupField, TextField } from 'payload'

vi.mock('nanoid', () => ({
  customAlphabet: () => () => 'abcd1234',
}))

import {
  generateTrackingId,
  normalizeTrackingIdPart,
  trackingFields,
} from '@/fields/TrackingFields'

const getTrackingIdField = (options: Parameters<typeof trackingFields>[0]): TextField => {
  const group = trackingFields(options) as GroupField
  const field = group.fields.find((f): f is TextField => 'name' in f && f.name === 'trackingId')

  if (!field?.hooks?.beforeValidate?.[0]) {
    throw new Error('trackingId beforeValidate hook not found')
  }

  return field
}

const runTrackingIdHook = (
  options: Parameters<typeof trackingFields>[0],
  args: Pick<FieldHookArgs, 'data' | 'value'>,
) => {
  const hook = getTrackingIdField(options).hooks!.beforeValidate![0]
  return hook(args as FieldHookArgs)
}

describe('normalizeTrackingIdPart', () => {
  it('lowercases, trims, and slugifies text', () => {
    expect(normalizeTrackingIdPart('  Summer Sale  ')).toBe('summer-sale')
  })

  it('removes invalid characters and collapses hyphens', () => {
    expect(normalizeTrackingIdPart('Promo---Banner!!')).toBe('promo-banner')
  })
})

describe('generateTrackingId', () => {
  it('builds scope-prefix-suffix when no context is provided', () => {
    expect(generateTrackingId('block', 'promo-banner')).toBe('block-promo-banner-abcd1234')
  })

  it('includes normalized context between prefix and suffix', () => {
    expect(generateTrackingId('page', 'camp-template', 'Summer Sale')).toBe(
      'page-camp-template-summer-sale-abcd1234',
    )
  })
})

describe('trackingFields trackingId hook', () => {
  const baseOptions = {
    scope: 'block',
    idPrefix: 'promo-banner',
    defaultEventName: '',
  } as const

  it('preserves a non-empty author override', () => {
    expect(
      runTrackingIdHook(baseOptions, {
        data: {},
        value: '  custom-tracking-id  ',
      }),
    ).toBe('custom-tracking-id')
  })

  it('auto-generates when value is blank', () => {
    expect(
      runTrackingIdHook(baseOptions, {
        data: {},
        value: '',
      }),
    ).toBe('block-promo-banner-abcd1234')
  })

  it('uses the first available context field', () => {
    expect(
      runTrackingIdHook(
        {
          ...baseOptions,
          scope: 'page',
          idPrefix: 'camp-template',
          idContextFields: ['slug', 'title'],
        },
        {
          data: { slug: 'summer-sale', title: 'Summer Sale Title' },
          value: null,
        },
      ),
    ).toBe('page-camp-template-summer-sale-abcd1234')
  })

  it('falls back to later context fields when earlier ones are missing', () => {
    expect(
      runTrackingIdHook(
        {
          ...baseOptions,
          scope: 'page',
          idPrefix: 'camp-template',
          idContextFields: ['slug', 'title'],
        },
        {
          data: { title: 'Fallback Title' },
          value: undefined,
        },
      ),
    ).toBe('page-camp-template-fallback-title-abcd1234')
  })

  it('clears trackingId on duplicate so validation can regenerate', () => {
    const duplicateHook = getTrackingIdField(baseOptions).hooks!.beforeDuplicate![0]
    expect(duplicateHook({} as FieldHookArgs)).toBe('')
  })
})
