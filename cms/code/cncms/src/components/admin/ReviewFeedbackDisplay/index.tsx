'use client'

import { ChevronIcon, Pill, useFormInitializing } from '@payloadcms/ui'
import React, { useState } from 'react'

import { useI18nLabel } from '../hooks/useI18nLabel'
import { useReviewStatusPoll } from '../hooks/useReviewStatusPoll'
import { useIsPageStale } from '../hooks/useIsPageStale'
import { useWorkflowStatusPoll } from '../hooks/useWorkflowStatusPoll'

import './index.scss'

const i18n = {
  header: { en: 'Reviewer Feedback', zh: '审核反馈' },
  showFeedback: { en: 'Show Feedback', zh: '显示反馈' },
  hideFeedback: { en: 'Hide Feedback', zh: '隐藏反馈' },
  noFeedback: { en: 'No feedback provided', zh: '暂无反馈' },
}

const baseClass = 'review-feedback-display'

/**
 * ReviewFeedbackDisplay — read-only sidebar widget showing reviewer feedback.
 *
 * Visible when the related review doc's status is `changesRequested`.
 * Note: the content doc's `workflowStatus` is reset to `draft` when changes
 * are requested, so we check the review doc's status directly.
 */
export const ReviewFeedbackDisplay: React.FC = () => {
  const formInitializing = useFormInitializing()
  const [isCollapsed, setCollapsed] = useState(false)

  const headerLabel = useI18nLabel(i18n.header)
  const showLabel = useI18nLabel(i18n.showFeedback)
  const hideLabel = useI18nLabel(i18n.hideFeedback)
  const noFeedbackLabel = useI18nLabel(i18n.noFeedback)

  const { reviewStatus, feedback } = useReviewStatusPoll()
  const { workflowStatus } = useWorkflowStatusPoll()
  const isStale = useIsPageStale(workflowStatus)

  // Suppress on stale page (banner is shown by SubmitForReviewButton)
  // Only visible when the review doc has status changesRequested
  if (formInitializing || isStale || reviewStatus !== 'changesRequested') return null

  return (
    <div className={baseClass}>
      <div className={`${baseClass}__header`}>
        <span className={`${baseClass}__title`}>{headerLabel}</span>
      </div>
      <div className={`${baseClass}__content`}>
        {feedback.length === 0 ? (
          <p className={`${baseClass}__empty`}>{noFeedbackLabel}</p>
        ) : (
          <>
            <Pill
              className={[
                `${baseClass}__toggle`,
                `${baseClass}__toggle--${isCollapsed ? 'closed' : 'open'}`,
              ]
                .filter(Boolean)
                .join(' ')}
              onClick={() => setCollapsed(!isCollapsed)}
            >
              {isCollapsed ? showLabel : hideLabel}
              <ChevronIcon />
            </Pill>
            <div
              className={`${baseClass}__list`}
              style={{ display: isCollapsed ? 'none' : 'block' }}
            >
              <ol>
                {feedback.map(({ topic }, index) => (
                  <li key={index}>{topic}</li>
                ))}
              </ol>
            </div>
          </>
        )}
      </div>
    </div>
  )
}
