import type { Field } from 'payload'

/**
 * Workflow status values for content page collections.
 * Maintained by publication workflow hooks to denormalize the workflow state
 * onto the content document for efficient access-control queries.
 *
 * - `draft`: New or recalled draft, not submitted for review
 * - `awaitingReview`: Submitted for review, waiting for a reviewer to start
 * - `inReview`: Reviewer has started reviewing the document
 * - `approved`: All review steps completed, ready for publish
 * - `published`: Document has been published (mirrors `_status: published`)
 */
export const WORKFLOW_STATUS_OPTIONS = [
  { label: { en: 'Draft', zh: '草稿' }, value: 'draft' },
  { label: { en: 'Awaiting Review', zh: '待审核' }, value: 'awaitingReview' },
  { label: { en: 'In Review', zh: '审核中' }, value: 'inReview' },
  { label: { en: 'Approved', zh: '审核通过' }, value: 'approved' },
  { label: { en: 'Published', zh: '已发布' }, value: 'published' },
] as const

export type WorkflowStatus = (typeof WORKFLOW_STATUS_OPTIONS)[number]['value']

/**
 * A `workflowStatus` select field tracking the document's position
 * in the publication workflow. Auto-maintained by workflow hooks —
 * not directly editable by users.
 */
export const workflowStatusField: Field = {
  name: 'workflowStatus',
  type: 'select',
  label: { en: 'Workflow Status', zh: '工作流状态' },
  defaultValue: 'draft',
  options: [...WORKFLOW_STATUS_OPTIONS],
  hooks: {
    beforeDuplicate: [() => 'draft'],
  },
  admin: {
    readOnly: true,
    position: 'sidebar',
    description: {
      en: 'Current stage in the publication workflow.',
      zh: '发布流程中的当前阶段',
    },
  },
}
