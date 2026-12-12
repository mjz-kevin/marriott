import type { CollectionBeforeChangeHook, Field } from 'payload'

/**
 * A `createdBy` relationship field that auto-populates on document creation.
 * Used by Gate 1 `:own` scope constraints to filter documents by author.
 */
export const createdByField: Field = {
  name: 'createdBy',
  type: 'relationship',
  label: { en: 'Created By', zh: '创建人' },
  relationTo: 'users',
  hooks: {
    beforeDuplicate: [() => null],
  },
  admin: { readOnly: true, position: 'sidebar' },
}

/**
 * Hook that auto-sets `createdBy` to the current user on create.
 * Add to `hooks.beforeChange` on collections using the `createdBy` field.
 */
export const setCreatedBy: CollectionBeforeChangeHook = ({ data, req, operation }) => {
  if (operation === 'create' && req.user) {
    return { ...data, createdBy: req.user.id }
  }
  return data
}
