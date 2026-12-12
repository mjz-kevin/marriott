'use client'

import React from 'react'

import { useI18nLabel } from '../hooks/useI18nLabel'

const i18n = {
  title: { en: 'Status Changed', zh: '状态已变更' },
  message: {
    en: 'The review status of this document has changed. Refresh to see the latest state.',
    zh: '此文档的审核状态已变更，请刷新页面查看最新状态。',
  },
  button: { en: 'Refresh Page', zh: '刷新页面' },
}

/**
 * StalePageBanner — blue informational banner shown when polling detects
 * that the document's workflowStatus has changed externally.
 *
 * Prompts the user to refresh so server-rendered state (fields, sidebar badge,
 * button visibility) re-evaluates.
 */
export const StalePageBanner: React.FC = () => {
  const title = useI18nLabel(i18n.title)
  const message = useI18nLabel(i18n.message)
  const button = useI18nLabel(i18n.button)

  return (
    <div
      style={{
        marginTop: '12px',
        padding: '12px 16px',
        backgroundColor: '#dbeafe',
        border: '1px solid #3b82f6',
        borderRadius: '6px',
      }}
    >
      <div style={{ fontWeight: 600, fontSize: '14px', color: '#1e40af', marginBottom: '6px' }}>
        {title}
      </div>
      <div style={{ fontSize: '13px', color: '#1e3a5f', marginBottom: '10px' }}>{message}</div>
      <button
        type="button"
        onClick={() => window.location.reload()}
        style={{
          width: '100%',
          padding: '8px 14px',
          backgroundColor: '#3b82f6',
          color: '#fff',
          border: 'none',
          borderRadius: '4px',
          cursor: 'pointer',
          fontWeight: 600,
          fontSize: '13px',
        }}
      >
        {button}
      </button>
    </div>
  )
}
