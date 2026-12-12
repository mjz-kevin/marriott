import type { Field, FieldHook } from 'payload'

/**
 * Field-level beforeChange hook that sets the field to the current timestamp
 * only when the document transitions to published status.
 */
const setLastPublishedAt: FieldHook = ({ data, originalDoc, operation, value }) => {
  if (operation !== 'update') return value

  const wasPublished = originalDoc?._status === 'published'
  const isPublishing = data?._status === 'published' && !wasPublished

  if (isPublishing) {
    return new Date().toISOString()
  }
  return value
}

/**
 * A `lastPublishedAt` date field that records when the document was last published.
 * Only populated on publish transitions (draft/approved → published).
 */
export const lastPublishedAtField: Field = {
  name: 'lastPublishedAt',
  type: 'date',
  label: { en: 'Last Published At', zh: '最后发布时间' },
  hooks: {
    beforeChange: [setLastPublishedAt],
    beforeDuplicate: [() => null],
  },
  admin: {
    readOnly: true,
    position: 'sidebar',
    date: { displayFormat: 'yyyy-MM-dd HH:mm' },
  },
}
