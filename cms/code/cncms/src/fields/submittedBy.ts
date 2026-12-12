import type { Field } from 'payload'

/**
 * A `submittedBy` relationship field tracking who submitted content for review.
 * Auto-populated by the publication workflow's `beforeRequestReview` hook,
 * cleared when changes are requested. Used by Gate 2 self-action guards.
 */
export const submittedByField: Field = {
  name: 'submittedBy',
  type: 'relationship',
  label: { en: 'Submitted By', zh: '提交人' },
  relationTo: 'users',
  hooks: {
    beforeDuplicate: [() => null],
  },
  admin: { readOnly: true, position: 'sidebar' },
}
