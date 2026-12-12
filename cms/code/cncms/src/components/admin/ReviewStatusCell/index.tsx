'use client'

import { Pill } from '@payloadcms/ui'
import type { DefaultCellComponentProps } from 'payload'
import React from 'react'

import { useI18nLabel } from '../hooks/useI18nLabel'

const i18n = {
  initialized: { en: 'Initialized', zh: '初始化完成' },
  awaitingReview: { en: 'Awaiting Review', zh: '待审核' },
  inReview: { en: 'In Review', zh: '审核中' },
  changesRequested: { en: 'Changes Requested', zh: '审核驳回' },
  approved: { en: 'Approved', zh: '审核通过' },
  completed: { en: 'Completed', zh: '已完成' },
}

/**
 * Custom Cell component for the reviews collection `reviewStatus` column.
 *
 * Renders colored pills based on the persisted review lifecycle status.
 */
export const ReviewStatusCell: React.FC<DefaultCellComponentProps> = ({ cellData }) => {
  const t_initialized = useI18nLabel(i18n.initialized)
  const t_awaitingReview = useI18nLabel(i18n.awaitingReview)
  const t_inReview = useI18nLabel(i18n.inReview)
  const t_changesRequested = useI18nLabel(i18n.changesRequested)
  const t_approved = useI18nLabel(i18n.approved)
  const t_completed = useI18nLabel(i18n.completed)

  let label = t_awaitingReview
  let pillStyle: 'error' | 'light' | 'success' | 'warning' | undefined = 'warning'

  if (cellData === 'initialized') {
    label = t_initialized
    pillStyle = 'light'
  } else if (cellData === 'inReview') {
    label = t_inReview
    pillStyle = 'light'
  } else if (cellData === 'changesRequested') {
    label = t_changesRequested
    pillStyle = 'error'
  } else if (cellData === 'approved') {
    label = t_approved
    pillStyle = 'success'
  } else if (cellData === 'completed') {
    label = t_completed
    pillStyle = 'light'
  } else if (!cellData) {
    label = '—'
    pillStyle = 'light'
  }

  return (
    <Pill pillStyle={pillStyle} size="small">
      {label}
    </Pill>
  )
}
