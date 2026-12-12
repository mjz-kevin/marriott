import { describe, expect, it } from 'vitest'

import { PromoTabs } from '@/blocks/campaign/PromoTabs/config'

type FieldLike = {
  admin?: unknown
  defaultValue?: unknown
  fields?: FieldLike[]
  label?: unknown
  name?: unknown
  type?: unknown
  validate?: (value: unknown, options?: unknown) => unknown
}

const findField = (fields: FieldLike[] | undefined, name: string): FieldLike => {
  const field = fields?.find((candidate) => candidate.name === name)

  expect(field).toBeDefined()
  return field!
}

describe('PromoTabs block config', () => {
  it('adds CTA-style analytics tracking to each tab row', () => {
    const tabsField = findField(PromoTabs.fields as FieldLike[], 'tabs')
    expect(tabsField.type).toBe('array')

    const trackingField = findField(tabsField.fields, 'tracking')
    expect(trackingField.type).toBe('group')

    expect(findField(trackingField.fields, 'enabled').defaultValue).toBe(true)
    expect(findField(trackingField.fields, 'scope').defaultValue).toBe('block')
    expect(findField(trackingField.fields, 'eventName').defaultValue).toBe('')
    expect(findField(trackingField.fields, 'trackingId').type).toBe('text')
    expect(findField(trackingField.fields, 'additionalMetadata').type).toBe('json')
  })

  it('adds an optional target URL to each tab row', () => {
    const tabsField = findField(PromoTabs.fields as FieldLike[], 'tabs')
    const targetField = findField(tabsField.fields, 'target')

    expect(targetField.type).toBe('text')
    expect(targetField.label).toEqual({ en: 'URL', zh: '链接地址' })
    const opts = { req: {} } as unknown
    expect(targetField.validate?.('https://example.com/campaign-form', opts)).toBe(true)
    expect(targetField.validate?.('not-a-url', opts)).toBe('Please enter a valid URL')
  })
})
