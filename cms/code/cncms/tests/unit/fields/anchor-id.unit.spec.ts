import { describe, expect, it } from 'vitest'

import { NavigationItem } from '@/blocks/campaign/NavigationItem/config'
import { Disclaimer } from '@/blocks/common/Disclaimer/config'

type AnchorIdValidator = (value: string | null | undefined) => unknown

type FieldWithValidator = {
  name?: unknown
  validate?: AnchorIdValidator
}

const getAnchorIdValidator = (fields: unknown[]): AnchorIdValidator => {
  const field = fields.find((candidate): candidate is FieldWithValidator => {
    if (!candidate || typeof candidate !== 'object') return false

    const maybeField = candidate as FieldWithValidator
    return maybeField.name === 'anchorId' && typeof maybeField.validate === 'function'
  })

  expect(field).toBeDefined()
  return field!.validate!
}

describe('anchor ID validation', () => {
  const navigationItemAnchorId = getAnchorIdValidator(NavigationItem.fields)
  const disclaimerAnchorId = getAnchorIdValidator(Disclaimer.fields)

  it('allows Chinese anchor IDs on campaign navigation items', () => {
    expect(navigationItemAnchorId('会员权益')).toBe(true)
    expect(navigationItemAnchorId('会员权益-2')).toBe(true)
  })

  it('allows Chinese anchor IDs on campaign disclaimer targets', () => {
    expect(disclaimerAnchorId('活动细则')).toBe(true)
    expect(disclaimerAnchorId('活动细则-2026')).toBe(true)
  })

  it('still rejects whitespace in anchor IDs', () => {
    expect(navigationItemAnchorId('会员 权益')).not.toBe(true)
    expect(disclaimerAnchorId('活动 细则')).not.toBe(true)
  })
})
