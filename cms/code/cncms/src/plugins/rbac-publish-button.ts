/**
 * RBAC Workflow UI Override Plugin
 *
 * Runs AFTER publicationWorkflowsPlugin to:
 * 1. Override PublishButton with RBAC-aware version on content collections
 * 2. Inject RecallButton as a sidebar UI field on content collections
 * 3. Append the recall and start-review endpoints to the reviews collection
 * 4. Override the plugin's ReviewStepActions with our gated ReviewActions component
 * 5. Add lastReviewedBy field to reviews collection
 * 6. Enable lockDocuments on reviews collection
 * 7. Add virtual reviewStatus field with custom Cell to reviews collection
 * 8. Override the plugin's ReviewStepIndicator with validation-aware version
 */

import type { ArrayField, Config, FieldAccess, Plugin } from 'payload'

import type { Review, User } from '@/generated/payload-types'
import { CONTENT_PAGE_COLLECTIONS } from '@/access/rbac/permission-keys'
import { injectPublishOnlyFieldLock } from '@/access/rbac/publish-only-field-lock'
import { lastReviewedByField } from '@/fields/lastReviewedBy'
import { recallHandler } from '@/workflows/endpoints/recall'
import { startReviewHandler } from '@/workflows/endpoints/start-review'
import { unpublishHandler } from '@/workflows/endpoints/unpublish'

const RBAC_PUBLISH_BUTTON_PATH = '@/components/admin/PublishButton#RbacPublishButton'
const RBAC_UNPUBLISH_BUTTON_PATH = '@/components/admin/UnpublishButton#RbacUnpublishButton'
const RECALL_BUTTON_PATH = '@/components/admin/RecallButton#RecallButton'
const REVIEW_ACTIONS_PATH = '@/components/admin/ReviewActions#ReviewActions'
const REVIEW_STATUS_CELL_PATH = '@/components/admin/ReviewStatusCell#ReviewStatusCell'
const SUBMIT_FOR_REVIEW_BUTTON_PATH =
  '@/components/admin/SubmitForReviewButton#SubmitForReviewButton'
const REVIEW_FEEDBACK_DISPLAY_PATH =
  '@/components/admin/ReviewFeedbackDisplay#ReviewFeedbackDisplay'

const contentPageSlugs = new Set<string>(CONTENT_PAGE_COLLECTIONS)

export const rbacPublishButtonPlugin: Plugin = (incomingConfig: Config): Config => {
  const collections = (incomingConfig.collections ?? []).map((collection) => {
    // Append recall and start-review endpoints to the reviews collection,
    // override actions with ReviewActions, add lastReviewedBy + reviewStatus fields,
    // and enable document locking
    if (collection.slug === 'reviews') {
      // Replace the plugin's 'actions' UI field component with our gated ReviewActions
      // and replace the plugin's status Cell with our ReviewStatusCell
      // and add field-level access to feedback (only editable when inReview)
      const fields = collection.fields.map((field) => {
        if ('name' in field && (field as { name?: string }).name === 'actions') {
          return {
            name: 'actions',
            type: 'ui' as const,
            admin: {
              components: {
                Field: { path: REVIEW_ACTIONS_PATH },
              },
              position: 'sidebar' as const,
            },
          }
        }
        if ('name' in field && (field as { name?: string }).name === 'status') {
          return {
            name: 'status',
            type: 'select' as const,
            defaultValue: 'awaitingReview',
            options: ['awaitingRequest', 'awaitingReview', 'changesRequested', 'approved'],
            admin: {
              components: {
                Cell: { path: REVIEW_STATUS_CELL_PATH },
              },
              hidden: true,
              position: 'sidebar' as const,
            },
          }
        }
        if ('name' in field && (field as { name?: string }).name === 'type') {
          return {
            name: 'type',
            type: 'text' as const,
            admin: {
              position: 'sidebar' as const,
              readOnly: true,
              hidden: true,
            },
            required: true,
          }
        }
        if ('name' in field && (field as { name?: string }).name === 'relatedDoc') {
          return {
            ...field,
            label: { en: 'Related Document', zh: '关联页面' },
          }
        }
        if ('name' in field && (field as { name?: string }).name === 'requestedBy') {
          return {
            ...field,
            label: { en: 'Requested By', zh: '提交人' },
          }
        }
        if ('name' in field && (field as { name?: string }).name === 'feedback') {
          const feedbackAccess: FieldAccess = ({ req, doc }) => {
            if ((req.user as unknown as { isAdmin?: boolean } | null)?.isAdmin) return true
            if (doc?.reviewStatus !== 'inReview') return false
            // Only the assigned reviewer can edit feedback
            const lastReviewedBy = doc?.lastReviewedBy as Review['lastReviewedBy']
            const reviewerId =
              typeof lastReviewedBy === 'object' && lastReviewedBy !== null
                ? lastReviewedBy.id
                : lastReviewedBy
            return reviewerId != null && reviewerId === (req.user as User | null)?.id
          }
          const feedbackField = field as ArrayField
          return {
            ...feedbackField,
            label: { en: 'Feedback', zh: '审核反馈' },
            labels: {
              singular: { en: 'Feedback Point', zh: '反馈意见' },
              plural: { en: 'Feedback Points', zh: '反馈意见列表' },
            },
            fields: feedbackField.fields.map((f) => {
              if ('name' in f && f.name === 'topic') {
                return { ...f, label: { en: 'Topic', zh: '主题' } }
              }
              return f
            }),
            access: { update: feedbackAccess },
          }
        }
        return field
      })

      // Replace 'status' with 'reviewStatus' and remove 'type' from defaultColumns
      const existingColumns = collection.admin?.defaultColumns ?? [
        'type',
        'relatedDoc',
        'requestedBy',
        'createdAt',
        'status',
      ]
      const defaultColumns = existingColumns
        .filter((col) => col !== 'type')
        .map((col) => (col === 'status' ? 'reviewStatus' : col))

      return {
        ...collection,
        admin: {
          ...collection.admin,
          defaultColumns,
        },
        custom: {
          ...((collection.custom as Record<string, unknown> | undefined) ?? {}),
          listFilterAllowlist: ['relatedDoc', 'requestedBy', 'lastReviewedBy', 'reviewStatus'],
        },
        fields: [
          ...fields,
          lastReviewedByField,
          {
            // Persisted review lifecycle status — updated by workflow hooks/endpoints.
            // Custom Cell renders colored pills on the list view.
            name: 'reviewStatus',
            type: 'select' as const,
            label: { en: 'Review Status', zh: '审核状态' },
            defaultValue: 'initialized',
            options: [
              { label: { en: 'Initialized', zh: '已初始化' }, value: 'initialized' },
              { label: { en: 'Awaiting Review', zh: '待审核' }, value: 'awaitingReview' },
              { label: { en: 'In Review', zh: '审核中' }, value: 'inReview' },
              { label: { en: 'Changes Requested', zh: '审核驳回' }, value: 'changesRequested' },
              { label: { en: 'Approved', zh: '审核通过' }, value: 'approved' },
              { label: { en: 'Completed', zh: '已办结' }, value: 'completed' },
            ],
            admin: {
              hidden: true,
              readOnly: true,
              components: {
                Cell: { path: REVIEW_STATUS_CELL_PATH },
              },
            },
          },
        ],
        endpoints: [
          ...(Array.isArray(collection.endpoints) ? collection.endpoints : []),
          {
            handler: recallHandler,
            method: 'post' as const,
            path: '/recall',
          },
          {
            handler: startReviewHandler,
            method: 'post' as const,
            path: '/start-review',
          },
        ],
      }
    }

    if (!contentPageSlugs.has(collection.slug)) return collection

    // Hide the plugin's entire PublicationStatus UI (header + radio steps +
    // indicator). Our own sidebar widgets handle submit-for-review and feedback.
    const fields = collection.fields.map((field) => {
      if ('name' in field && (field as { name?: string }).name === 'publicationWorkflow') {
        return {
          ...field,
          admin: {
            ...(field as { admin?: object }).admin,
            hidden: true,
          },
        } as typeof field
      }
      return field
    })

    // Inject field-level access that locks content fields for publish-only users
    const lockedFields = injectPublishOnlyFieldLock(fields)

    return {
      ...collection,
      fields: [
        ...lockedFields,
        {
          name: 'submitForReviewAction',
          type: 'ui' as const,
          label: { en: 'Submit for Review', zh: '提交审核' },
          admin: {
            components: {
              Field: { path: SUBMIT_FOR_REVIEW_BUTTON_PATH },
            },
            position: 'sidebar' as const,
          },
        },
        {
          name: 'reviewFeedback',
          type: 'ui' as const,
          label: { en: 'Review Feedback', zh: '审核反馈' },
          admin: {
            components: {
              Field: { path: REVIEW_FEEDBACK_DISPLAY_PATH },
            },
            position: 'sidebar' as const,
          },
        },
        {
          name: 'recallAction',
          type: 'ui' as const,
          label: { en: 'Recall Action', zh: '撤回' },
          admin: {
            components: {
              Field: {
                path: RECALL_BUTTON_PATH,
              },
            },
            position: 'sidebar' as const,
          },
        },
      ],
      endpoints: [
        ...(Array.isArray(collection.endpoints) ? collection.endpoints : []),
        {
          handler: unpublishHandler,
          method: 'post' as const,
          path: '/unpublish',
        },
      ],
      admin: {
        ...collection.admin,
        components: {
          ...collection.admin?.components,
          edit: {
            ...collection.admin?.components?.edit,
            PublishButton: {
              path: RBAC_PUBLISH_BUTTON_PATH,
            },
            UnpublishButton: {
              path: RBAC_UNPUBLISH_BUTTON_PATH,
            },
          },
        },
      },
    }
  })

  return {
    ...incomingConfig,
    collections,
  }
}
