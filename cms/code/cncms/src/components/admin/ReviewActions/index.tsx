'use client'

import {
  Banner,
  Button,
  useAuth,
  useConfig,
  useDocumentInfo,
  useForm,
  useFormFields,
  useFormInitializing,
} from '@payloadcms/ui'
import React, { useCallback, useEffect, useRef, useState } from 'react'

import { LoadingOverlay } from '../LoadingOverlay'
import { useI18nLabel } from '../hooks/useI18nLabel'
import { useRbacPermission } from '../hooks/useRbacPermission'

const i18n = {
  // Buttons
  startReview: { en: 'Start Review', zh: '开始审核' },
  startingReview: { en: 'Starting…', zh: '开始中…' },
  takeOverReview: { en: 'Take Over Review', zh: '接管审核' },
  takingOver: { en: 'Taking over…', zh: '接管中…' },
  approve: { en: 'Approve', zh: '审核通过' },
  requestChanges: { en: 'Request Changes', zh: '审核驳回' },
  reviewActions: { en: 'Review Actions', zh: '审核操作' },

  // Overlay messages
  overlayStarting: { en: 'Starting review…', zh: '正在开始审核…' },
  overlayTakingOver: { en: 'Taking over review…', zh: '正在接管审核…' },
  overlayApproving: { en: 'Approving…', zh: '正在通过…' },
  overlayRequestingChanges: { en: 'Requesting changes…', zh: '正在驳回…' },

  // Banners
  changesRequested: { en: 'Changes requested', zh: '已驳回' },
  reviewCompleted: { en: 'Review Completed', zh: '已完成' },
  approved: { en: 'Approved', zh: '已通过' },
  selfReviewGuard: { en: 'You cannot review your own submission.', zh: '不能审核自己的提交。' },
  reviewInProgressBy: { en: 'Review in progress by', zh: '正在由以下人员审核：' },

  // Help text
  startReviewHelp: {
    en: 'Click to begin reviewing. The editor will no longer be able to recall this submission.',
    zh: '点击开始审核后，提交人将无法撤销此次审核。',
  },

  // Confirm dialog
  takeOverConfirm: {
    en: 'This review is currently being handled by {name}. Do you want to take over?',
    zh: '此审核目前由 {name} 处理。是否要接管？',
  },

  // Error messages
  feedbackRequired: {
    en: 'Please add at least one feedback point before requesting changes.',
    zh: '发起驳回要求前，至少需要填写 1 条反馈意见。',
  },
  unknownError: { en: 'An unknown error occurred.', zh: '发生未知错误。' },
  networkErrorStart: {
    en: 'Network error — could not start review.',
    zh: '网络错误 - 无法开始审核。',
  },
  networkErrorTakeOver: {
    en: 'Network error — could not take over review.',
    zh: '网络错误 - 无法接管审核。',
  },
}

/**
 * ReviewActions — replaces the plugin's ReviewStepActions component.
 *
 * Gates the approve/request-changes actions behind a "Start Review" step:
 * - When reviewStatus is `awaitingReview`: shows "Start Review" button only
 * - When reviewStatus is `inReview`:
 *   - If lastReviewedBy is another user → shows "Take Over" button
 *   - If lastReviewedBy is current user (or after taking over) → shows approve/request-changes
 * - When review is already approved/changesRequested: shows status banner
 *
 * Reads `reviewStatus` directly from the review doc's form fields — no
 * cross-collection reads needed, eliminating permission issues.
 */
export const ReviewActions: React.FC = () => {
  const { user } = useAuth()
  const { id } = useDocumentInfo()
  const {
    config: { routes },
  } = useConfig()
  const { submit } = useForm()
  const formInitializing = useFormInitializing()

  // i18n labels
  const t_startReview = useI18nLabel(i18n.startReview)
  const t_startingReview = useI18nLabel(i18n.startingReview)
  const t_takeOverReview = useI18nLabel(i18n.takeOverReview)
  const t_takingOver = useI18nLabel(i18n.takingOver)
  const t_approve = useI18nLabel(i18n.approve)
  const t_requestChanges = useI18nLabel(i18n.requestChanges)
  const t_reviewActions = useI18nLabel(i18n.reviewActions)
  const t_overlayStarting = useI18nLabel(i18n.overlayStarting)
  const t_overlayTakingOver = useI18nLabel(i18n.overlayTakingOver)
  const t_overlayApproving = useI18nLabel(i18n.overlayApproving)
  const t_overlayRequestingChanges = useI18nLabel(i18n.overlayRequestingChanges)
  const t_changesRequested = useI18nLabel(i18n.changesRequested)
  const t_reviewCompleted = useI18nLabel(i18n.reviewCompleted)
  const t_approved = useI18nLabel(i18n.approved)
  const t_selfReviewGuard = useI18nLabel(i18n.selfReviewGuard)
  const t_reviewInProgressBy = useI18nLabel(i18n.reviewInProgressBy)
  const t_startReviewHelp = useI18nLabel(i18n.startReviewHelp)
  const t_takeOverConfirm = useI18nLabel(i18n.takeOverConfirm)
  const t_feedbackRequired = useI18nLabel(i18n.feedbackRequired)
  const t_unknownError = useI18nLabel(i18n.unknownError)
  const t_networkErrorStart = useI18nLabel(i18n.networkErrorStart)
  const t_networkErrorTakeOver = useI18nLabel(i18n.networkErrorTakeOver)

  const status = useFormFields(([fields]) => fields?.status?.value) as string | undefined
  const type = useFormFields(([fields]) => fields?.type?.value)
  const relatedDoc = useFormFields(([fields]) => fields?.relatedDoc?.value) as
    | { value?: number | { id: number }; relationTo?: string }
    | undefined
  const reviewStatus = useFormFields(([fields]) => fields?.reviewStatus?.value) as
    | string
    | undefined
  const feedbackHasContent = useFormFields(([fields]) => {
    if (!fields) return false
    return Object.keys(fields).some((key) => {
      if (!/^feedback\.\d+\.topic$/.test(key)) return false
      const val = fields[key]?.value
      return typeof val === 'string' && val.trim().length > 0
    })
  }) as boolean

  const [lastReviewedByUser, setLastReviewedByUser] = useState<{
    id: number
    name?: string
  } | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [activeAction, setActiveAction] = useState<'approve' | 'requestChanges' | null>(null)
  const mountedRef = useRef(true)

  // Hide the validation error once the reviewer adds feedback — derived, not stored
  const visibleError = feedbackHasContent ? null : error

  // Derive related doc info
  const relatedDocId =
    typeof relatedDoc?.value === 'number' ? relatedDoc.value : relatedDoc?.value?.id
  const relatedCollection = relatedDoc?.relationTo

  // Check if user has approve permission for the related collection
  const isAdmin = (user as { isAdmin?: boolean })?.isAdmin === true

  const hasApprovePermission = useRbacPermission(
    relatedCollection ? `${relatedCollection}:approve:` : null,
    'startsWith',
  )

  // Fetch lastReviewedBy info from the review doc (need populated user data for name)
  useEffect(() => {
    mountedRef.current = true
    if (!id) return

    const fetchReviewDoc = async () => {
      try {
        const res = await fetch(`${routes.api}/reviews/${id}?depth=1&draft=true`, {
          credentials: 'include',
        })
        if (res.ok && mountedRef.current) {
          const doc = await res.json()
          const reviewer = doc.lastReviewedBy
          if (reviewer && typeof reviewer === 'object' && reviewer.id) {
            const name =
              [reviewer.firstName, reviewer.lastName].filter(Boolean).join(' ') ||
              reviewer.email ||
              `User #${reviewer.id}`
            setLastReviewedByUser({ id: reviewer.id, name })
          } else if (typeof reviewer === 'number') {
            setLastReviewedByUser({ id: reviewer, name: `User #${reviewer}` })
          } else {
            setLastReviewedByUser(null)
          }
        }
      } catch {
        /* ignore */
      }
    }

    void fetchReviewDoc()
    return () => {
      mountedRef.current = false
    }
  }, [id, routes.api, reviewStatus])

  // Self-review guard — requestedBy is a polymorphic relationship ({ value, relationTo })
  const requestedBy = useFormFields(([fields]) => fields?.requestedBy?.value) as
    | { value?: number | { id: number }; relationTo?: string }
    | undefined
  const requestedById =
    typeof requestedBy?.value === 'number' ? requestedBy.value : requestedBy?.value?.id
  const isSelfSubmission =
    !isAdmin && !!requestedById && requestedById === (user as { id?: number })?.id

  const currentUserId = (user as { id?: number })?.id
  const isCurrentReviewer = !lastReviewedByUser || lastReviewedByUser.id === currentUserId

  const handleStartReview = useCallback(async () => {
    if (!relatedDocId || !relatedCollection || loading) return

    setLoading(true)
    setError(null)
    try {
      const res = await fetch(`${routes.api}/reviews/start-review`, {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          relatedCollection,
          relatedDocID: relatedDocId,
          reviewDocID: id,
        }),
      })

      if (res.ok) {
        // Reload to pick up new updatedAt — prevents "Document modified" warning
        // when the reviewer subsequently saves (e.g., adding a comment).
        // Keep loading=true so the overlay stays visible until the page unloads.
        window.location.reload()
        return
      } else {
        const data = await res.json().catch(() => null)
        setError(data?.error ?? t_networkErrorStart)
      }
    } catch {
      setError(t_networkErrorStart)
    }

    // Only reached on error — hide overlay so user can retry
    setLoading(false)
    // TODO(react-hooks): 'currentUserId' is an unnecessary dep — remove after confirming
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [relatedDocId, relatedCollection, loading, routes.api, id, currentUserId, t_networkErrorStart])

  const handleTakeOver = useCallback(async () => {
    if (!relatedDocId || !relatedCollection || loading) return

    const confirmed = window.confirm(
      t_takeOverConfirm.replace('{name}', lastReviewedByUser?.name ?? 'another reviewer'),
    )
    if (!confirmed) return

    setLoading(true)
    setError(null)
    try {
      const res = await fetch(`${routes.api}/reviews/start-review`, {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          relatedCollection,
          relatedDocID: relatedDocId,
          reviewDocID: id,
          takeOver: true,
        }),
      })

      if (res.ok) {
        // Keep loading=true so the overlay stays visible until the page unloads.
        window.location.reload()
        return
      } else {
        const data = await res.json().catch(() => null)
        setError(data?.error ?? t_networkErrorTakeOver)
      }
    } catch {
      setError(t_networkErrorTakeOver)
    }

    // Only reached on error — hide overlay so user can retry
    setLoading(false)
    // TODO(react-hooks): 'currentUserId' is an unnecessary dep — remove after confirming
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    relatedDocId,
    relatedCollection,
    loading,
    routes.api,
    id,
    currentUserId,
    lastReviewedByUser?.name,
    t_takeOverConfirm,
    t_networkErrorTakeOver,
  ])

  const approve = useCallback(async () => {
    setError(null)
    setLoading(true)
    setActiveAction('approve')

    // Save feedback first while reviewStatus is still 'inReview' (field access passes).
    // Must happen BEFORE the approve endpoint, which transitions reviewStatus to 'approved'
    // and would block feedback writes via field-level access.
    await submit()

    const response = await fetch(`${routes.api}/reviews/approve`, {
      body: JSON.stringify({
        relatedDoc,
        reviewDocID: id,
        stepLabel: type,
      }),
      headers: { 'content-type': 'application/json' },
      method: 'post',
      credentials: 'include',
    })

    if (response.ok) {
      // Keep loading=true so the overlay stays visible until the page unloads.
      window.location.reload()
      return
    } else {
      const data = await response.json().catch(() => null)
      setError(data?.error || t_unknownError)
    }

    setLoading(false)
    setActiveAction(null)
  }, [id, relatedDoc, routes.api, submit, type, t_unknownError])

  const requestChanges = useCallback(async () => {
    if (!feedbackHasContent) {
      setError(t_feedbackRequired)
      return
    }

    setError(null)
    setLoading(true)
    setActiveAction('requestChanges')

    // Save feedback first while reviewStatus is still 'inReview' (field access passes).
    // Must happen BEFORE the request-changes endpoint, which transitions reviewStatus
    // and would block feedback writes via field-level access.
    await submit()

    const response = await fetch(`${routes.api}/reviews/request-changes`, {
      body: JSON.stringify({
        relatedDoc,
        reviewDocID: id,
        stepLabel: type,
      }),
      headers: { 'content-type': 'application/json' },
      method: 'post',
      credentials: 'include',
    })

    if (response.ok) {
      window.location.reload()
      return
    } else {
      const data = await response.json().catch(() => null)
      setError(data?.error || t_unknownError)
    }

    setLoading(false)
    setActiveAction(null)
  }, [
    feedbackHasContent,
    id,
    relatedDoc,
    routes.api,
    submit,
    type,
    t_feedbackRequired,
    t_unknownError,
  ])

  // Don't render while form is initializing
  if (formInitializing) return null

  // Show final status banners
  if (status === 'changesRequested') {
    return <Banner>{t_changesRequested}</Banner>
  }

  if (reviewStatus === 'completed') {
    return <Banner type="success">{t_reviewCompleted}</Banner>
  }

  if (status === 'approved') {
    return <Banner type="success">{t_approved}</Banner>
  }

  // Self-submission guard
  if (isSelfSubmission) {
    return <Banner type="error">{t_selfReviewGuard}</Banner>
  }

  // Hide review actions for users without approve permission (e.g., editors)
  if (hasApprovePermission === false) {
    return null
  }

  // Still loading permission check
  if (hasApprovePermission === null) {
    return null
  }

  // Use reviewStatus from the review doc's own persisted field
  const effectiveReviewStatus = reviewStatus ?? ''

  // Awaiting review → show Start Review button
  if (effectiveReviewStatus === 'awaitingReview') {
    return (
      <>
        {loading && <LoadingOverlay message={t_overlayStarting} />}
        <div style={{ marginTop: '12px' }}>
          {visibleError && (
            <div style={{ marginBottom: '8px' }}>
              <Banner type="error">{visibleError}</Banner>
            </div>
          )}
          <Button onClick={handleStartReview} disabled={loading}>
            {loading ? t_startingReview : t_startReview}
          </Button>
          <div style={{ marginTop: '8px' }}>
            <Banner>{t_startReviewHelp}</Banner>
          </div>
        </div>
      </>
    )
  }

  // In review → show approve/request-changes OR take-over
  if (effectiveReviewStatus === 'inReview') {
    // Another reviewer has started — show take-over option
    if (!isCurrentReviewer && !isAdmin) {
      return (
        <>
          {loading && <LoadingOverlay message={t_overlayTakingOver} />}
          <div style={{ marginTop: '12px' }}>
            <Banner>
              {t_reviewInProgressBy} {lastReviewedByUser?.name ?? 'another reviewer'}
            </Banner>
            <div style={{ marginTop: '8px' }}>
              <Button buttonStyle="secondary" onClick={handleTakeOver} disabled={loading}>
                {loading ? t_takingOver : t_takeOverReview}
              </Button>
            </div>
          </div>
        </>
      )
    }

    // Current reviewer (or admin) — show action buttons
    return (
      <>
        {loading && (
          <LoadingOverlay
            message={
              activeAction === 'requestChanges' ? t_overlayRequestingChanges : t_overlayApproving
            }
          />
        )}
        <div>
          <h4 style={{ marginBottom: '8px' }}>{t_reviewActions}</h4>
          {visibleError && (
            <div style={{ marginBottom: '8px' }}>
              <Banner type="error">{visibleError}</Banner>
            </div>
          )}
          <div style={{ display: 'flex', gap: '8px' }}>
            <Button onClick={approve} disabled={loading}>
              {t_approve}
            </Button>
            <Button buttonStyle="secondary" onClick={requestChanges} disabled={loading}>
              {t_requestChanges}
            </Button>
          </div>
        </div>
      </>
    )
  }

  // Content doc in other states (draft, approved, published) — nothing to show
  return null
}
