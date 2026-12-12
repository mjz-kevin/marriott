import type { Field } from 'payload'

/**
 * A `lastReviewedBy` relationship field tracking which reviewer last
 * started or took over reviewing. Stored on the review doc (not the content
 * doc). Auto-populated by the start-review endpoint, cleared when the
 * document is recalled or changes are requested.
 */
export const lastReviewedByField: Field = {
  name: 'lastReviewedBy',
  type: 'relationship',
  label: { en: 'Last Reviewed By', zh: '最后审核人' },
  relationTo: 'users',
  admin: { readOnly: true, position: 'sidebar' },
}
