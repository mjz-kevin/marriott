import type { Field, FieldHook } from 'payload'

/**
 * Field-level beforeChange hook that sets the field to the current user
 * only when the document transitions to published status.
 */
const setLastPublishedBy: FieldHook = ({ req, data, originalDoc, operation, value }) => {
  if (operation !== 'update') return value

  const wasPublished = originalDoc?._status === 'published'
  const isPublishing = data?._status === 'published' && !wasPublished

  if (isPublishing && req.user) {
    return req.user.id
  }
  return value
}

/**
 * A `lastPublishedBy` relationship field that records who last published the document.
 * Only populated on publish transitions (draft/approved → published).
 */
export const lastPublishedByField: Field = {
  name: 'lastPublishedBy',
  type: 'relationship',
  label: { en: 'Last Published By', zh: '最后发布人' },
  relationTo: 'users',
  hooks: {
    beforeChange: [setLastPublishedBy],
    beforeDuplicate: [() => null],
  },
  admin: { readOnly: true, position: 'sidebar' },
}
