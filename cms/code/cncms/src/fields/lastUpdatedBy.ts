import type { Field, FieldHook } from 'payload'

/**
 * Field-level beforeChange hook that sets the field to the current user on every update.
 * Skips workflow-internal updates (review transitions) to avoid overwriting
 * the actual human editor with the system context.
 */
const setLastUpdatedBy: FieldHook = ({ req, operation, context }) => {
  if (context.workflowInternalUpdate) return undefined
  if (operation === 'update' && req.user) {
    return req.user.id
  }
  return undefined
}

/**
 * A `lastUpdatedBy` relationship field that auto-populates on every document update.
 * Tracks who most recently edited the document (excluding workflow-internal transitions).
 */
export const lastUpdatedByField: Field = {
  name: 'lastUpdatedBy',
  type: 'relationship',
  label: { en: 'Last Updated By', zh: '最后更新人' },
  relationTo: 'users',
  hooks: {
    beforeChange: [setLastUpdatedBy],
    beforeDuplicate: [() => null],
  },
  admin: { readOnly: true, position: 'sidebar' },
}
