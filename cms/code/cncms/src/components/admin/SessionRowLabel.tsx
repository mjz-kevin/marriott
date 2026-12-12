'use client'

import React from 'react'
import { useRowLabel } from '@payloadcms/ui'
import { useI18nLabel } from './hooks/useI18nLabel'

type RowData = {
  createdAt?: string | null
}

export const SessionRowLabel: React.FC = () => {
  const { data, rowNumber } = useRowLabel<RowData>()
  const t_session = useI18nLabel({ en: 'Session', zh: '会话' })

  const label = data?.createdAt
    ? `${t_session} ${new Date(data.createdAt).toLocaleString('zh-CN')}`
    : `${t_session} ${String((rowNumber ?? 0) + 1).padStart(2, '0')}`

  return <span>{label}</span>
}
