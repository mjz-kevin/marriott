'use client'

import { useAuth, useConfig, useDocumentInfo, useFormInitializing } from '@payloadcms/ui'
import React, { useCallback, useMemo, useState } from 'react'

import { LoadingOverlay } from '../LoadingOverlay'
import { useWorkflowStatusPoll } from '../hooks/useWorkflowStatusPoll'
import { useI18nLabel } from '../hooks/useI18nLabel'
import { useRbacPermission } from '../hooks/useRbacPermission'
import { useIsPageStale } from '../hooks/useIsPageStale'

const i18n = {
  confirmMessage: {
    en: 'Are you sure you want to recall this submission? It will return to draft status.',
    zh: '确定要撤回此提交吗？文档将恢复为草稿状态。',
  },
  overlayMessage: { en: 'Recalling submission…', zh: '正在撤销审核…' },
  buttonLabel: { en: 'Recall Submission', zh: '撤销审核' },
  buttonLoading: { en: 'Recalling…', zh: '撤销中…' },
  networkError: {
    en: 'Network error — could not recall submission.',
    zh: '网络错误 - 无法撤销审核。',
  },
}

/**
 * RecallButton — shows a "Recall Submission" button when:
 * 1. Document workflowStatus is 'awaitingReview'
 * 2. Current user is the submitter OR admin
 *
 * Polls the document API for workflowStatus to detect cross-tab/cross-user
 * status transitions (e.g., reviewer starts review → button hides).
 * Auto-reloads the page on draft→awaitingReview transition so that
 * server-side access control re-evaluates and fields become read-only.
 *
 * Uses useFormInitializing to defer rendering until the Payload form has
 * fully hydrated, preventing the button from flashing before the edit
 * page is ready.
 */
export const RecallButton: React.FC = () => {
  const { user } = useAuth()
  const { collectionSlug, id } = useDocumentInfo()
  const {
    config: { routes },
  } = useConfig()
  const formInitializing = useFormInitializing()

  const confirmMessage = useI18nLabel(i18n.confirmMessage)
  const overlayMessage = useI18nLabel(i18n.overlayMessage)
  const buttonLabel = useI18nLabel(i18n.buttonLabel)
  const buttonLoading = useI18nLabel(i18n.buttonLoading)
  const networkError = useI18nLabel(i18n.networkError)

  const [loading, setLoading] = useState(false)

  // Reload on draft→awaitingReview so access control re-evaluates
  const onTransition = useMemo(
    () => (prev: string, next: string) => prev === 'draft' && next === 'awaitingReview',
    [],
  )
  const { workflowStatus, submittedById } = useWorkflowStatusPoll({ onTransition })

  // Detect stale page (was read-only, now transitioned to draft externally)
  const isStale = useIsPageStale(workflowStatus)

  const isAdmin = (user as { isAdmin?: boolean })?.isAdmin === true
  const isSubmitter = !!submittedById && submittedById === (user as { id?: number })?.id
  const isAwaitingReview = workflowStatus === 'awaitingReview'

  // Check RBAC permission (only when conditions are met)
  const hasPermission = useRbacPermission(
    isAwaitingReview && (isAdmin || isSubmitter) && collectionSlug
      ? `${collectionSlug}:recall`
      : null,
  )

  const handleRecall = useCallback(async () => {
    if (!collectionSlug || !id || loading) return

    const confirmed = window.confirm(confirmMessage)
    if (!confirmed) return

    setLoading(true)
    try {
      const res = await fetch(`${routes.api}/reviews/recall`, {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          relatedCollection: collectionSlug,
          relatedDocID: id,
        }),
      })

      if (res.ok) {
        // Keep loading=true so the overlay stays visible until the page unloads.
        window.location.reload()
        return
      } else {
        const data = await res.json().catch(() => null)
        const message = data?.message ?? data?.error ?? `Recall failed (${res.status})`
        alert(message)
      }
    } catch (err) {
      alert(networkError)
      console.error(err)
    }

    // Only reached on error — hide overlay so user can retry
    setLoading(false)
  }, [collectionSlug, id, loading, routes.api, confirmMessage, networkError])

  // Hide while the form is still initializing, page is stale, not awaiting review,
  // not the submitter/admin, or no permission
  if (
    formInitializing ||
    isStale ||
    !isAwaitingReview ||
    (!isAdmin && !isSubmitter) ||
    !hasPermission
  )
    return null

  return (
    <>
      {loading && <LoadingOverlay message={overlayMessage} />}
      <div style={{ marginTop: '12px' }}>
        <button
          type="button"
          onClick={handleRecall}
          disabled={loading}
          style={{
            width: '100%',
            padding: '10px 16px',
            backgroundColor: '#f59e0b',
            color: '#fff',
            border: 'none',
            borderRadius: '4px',
            cursor: loading ? 'not-allowed' : 'pointer',
            fontWeight: 600,
            fontSize: '14px',
            opacity: loading ? 0.6 : 1,
          }}
        >
          {loading ? buttonLoading : buttonLabel}
        </button>
      </div>
    </>
  )
}
