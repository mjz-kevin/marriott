/**
 * Scope Constraints — maps permission scope qualifiers to Payload query constraints.
 *
 * Each scope returns a Where query that filters documents. When multiple scoped
 * keys match for the same action, their constraints are OR'd together.
 */

import type { PayloadRequest, Where } from 'payload'

import type { PermissionScope } from '../types'

type ScopeConstraintFn = (req: PayloadRequest) => Where

/** Map of scope qualifiers to their runtime query constraint factories */
export const SCOPE_CONSTRAINTS: Record<PermissionScope, ScopeConstraintFn> = {
  own: (req) => ({
    createdBy: { equals: req.user?.id },
  }),

  'own-editable-draft': (req) => ({
    and: [
      { createdBy: { equals: req.user?.id } } as Where,
      { _status: { equals: 'draft' } } as Where,
      { workflowStatus: { not_in: ['awaitingReview', 'inReview', 'approved'] } } as Where,
    ],
  }),

  'editable-draft': () => ({
    and: [
      { _status: { equals: 'draft' } } as Where,
      { workflowStatus: { not_in: ['awaitingReview', 'inReview', 'approved'] } } as Where,
    ],
  }),

  'own-record': (req) => ({
    id: { equals: req.user?.id },
  }),

  'workflow-in-review': () => ({
    workflowStatus: { in: ['awaitingReview', 'inReview'] },
  }),

  'workflow-approved': () => ({
    workflowStatus: { equals: 'approved' },
  }),

  published: () => ({
    and: [
      { _status: { equals: 'published' } } as Where,
      { workflowStatus: { not_in: ['awaitingReview', 'inReview', 'approved'] } } as Where,
    ],
  }),

  'not-submitter-and-workflow-in-review': (req) => ({
    and: [
      { workflowStatus: { equals: 'inReview' } } as Where,
      { submittedBy: { not_equals: req.user?.id } } as Where,
    ],
  }),

  'not-submitter-and-workflow-approved': (req) => ({
    and: [
      { workflowStatus: { equals: 'approved' } } as Where,
      { submittedBy: { not_equals: req.user?.id } } as Where,
    ],
  }),
}
