import { describe, expect, it } from 'vitest'

import { AdminAnnouncement } from '@/globals/AdminAnnouncement'

type FieldConfig = Record<string, unknown>

function getField(name: string, fields: readonly unknown[]): FieldConfig {
  const field = fields.find(
    (candidate): candidate is FieldConfig =>
      Boolean(candidate) &&
      typeof candidate === 'object' &&
      (candidate as FieldConfig).name === name,
  )

  expect(field).toBeDefined()
  return field!
}

function expectAnnouncementImageGroup(fieldName: 'header' | 'footer'): void {
  const field = getField(fieldName, AdminAnnouncement.fields)
  expect(field.type).toBe('group')

  const fields = field.fields as unknown[]
  const image = getField('image', fields)
  const imageDark = getField('imageDark', fields)

  expect(image).toMatchObject({
    relationTo: 'media',
    type: 'upload',
  })
  expect(imageDark).toMatchObject({
    relationTo: 'media',
    type: 'upload',
  })
}

describe('AdminAnnouncement global', () => {
  it('models header and footer images as grouped upload fields', () => {
    expectAnnouncementImageGroup('header')
    expectAnnouncementImageGroup('footer')
  })
})
