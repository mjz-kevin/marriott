'use client'

import {
  toast,
  useAuth,
  useConfig,
  useDocumentInfo,
  useForm,
  useFormInitializing,
  useLocale,
  useServerFunctions,
  useTranslation,
} from '@payloadcms/ui'
import React, { useCallback, useMemo, useState } from 'react'

import { LoadingOverlay } from '../LoadingOverlay'
import { StalePageBanner } from '../StalePageBanner'
import { useWorkflowStatusPoll } from '../hooks/useWorkflowStatusPoll'
import { useI18nLabel } from '../hooks/useI18nLabel'
import { useRbacPermission } from '../hooks/useRbacPermission'
import { useReviewStatusPoll } from '../hooks/useReviewStatusPoll'
import { useIsPageStale } from '../hooks/useIsPageStale'

const i18n = {
  submitForReview: { en: 'Submit for Review', zh: '提交审核' },
  resubmitForReview: { en: 'Resubmit for Review', zh: '重新提交审核' },
  submitting: { en: 'Submitting…', zh: '提交中…' },
  overlayMessage: { en: 'Submitting for review…', zh: '正在提交审核…' },
}

/**
 * SubmitForReviewButton — sidebar button that submits the current document
 * for review.
 *
 * Visible when `workflowStatus` is `draft` or `changesRequested`.
 * Runs server-side form validation via `getFormState` before calling the
 * request-review endpoint. This ensures ALL field-level `validate` functions
 * (including custom validators defined in field configs) are executed —
 * client-side `validateForm()` cannot run them because Payload strips
 * `validate` as a server-only property.
 *
 * Polls the document API to detect status transitions and auto-reloads the
 * page when the document moves to `awaitingReview` from another state
 * (e.g., after a recall returns it to draft).
 */
export const SubmitForReviewButton: React.FC = () => {
  const { user } = useAuth()
  const { collectionSlug, docPermissions, getDocPreferences, id } = useDocumentInfo()
  const {
    config: {
      routes: { api },
    },
  } = useConfig()
  const { dispatchFields, getData, setSubmitted } = useForm()
  const { getFormState } = useServerFunctions()
  const { t } = useTranslation()
  const locale = useLocale()
  const formInitializing = useFormInitializing()

  const [submitting, setSubmitting] = useState(false)

  const submitLabel = useI18nLabel(i18n.submitForReview)
  const resubmitLabel = useI18nLabel(i18n.resubmitForReview)
  const submittingLabel = useI18nLabel(i18n.submitting)
  const overlayMessage = useI18nLabel(i18n.overlayMessage)

  // Reload on any *→awaitingReview transition (from submit success or external)
  const onTransition = useMemo(
    () => (prev: string, next: string) =>
      !!prev && prev !== 'awaitingReview' && next === 'awaitingReview',
    [],
  )
  const { workflowStatus } = useWorkflowStatusPoll({ onTransition })

  // Detect stale page (was read-only, now transitioned to draft externally)
  const isStale = useIsPageStale(workflowStatus)

  // Poll review doc status to determine if this is a resubmission
  const { reviewStatus } = useReviewStatusPoll()

  // RBAC: editors with workflow-in-review permission can submit
  const canSubmit = workflowStatus === 'draft' || workflowStatus === 'changesRequested'
  const hasPermission = useRbacPermission(
    canSubmit && collectionSlug ? `${collectionSlug}:read:workflow-in-review` : null,
  )

  const handleSubmit = useCallback(async () => {
    if (!collectionSlug || !id || submitting) return

    setSubmitting(true)
    try {
      // Run server-side validation via getFormState. This executes all
      // field-level `validate` functions from the field configs on the server,
      // which client-side `validateForm()` cannot do (Payload strips `validate`
      // as a server-only property before sending field schemas to the client).
      const docPreferences = await getDocPreferences()
      const result = await getFormState({
        id,
        collectionSlug,
        data: getData(),
        docPermissions,
        docPreferences,
        locale: locale?.code,
        operation: 'update',
        schemaPath: collectionSlug,
        skipValidation: false,
      })

      if (result.state) {
        const hasInvalidFields = Object.values(result.state).some((field) => field.valid === false)

        if (hasInvalidFields) {
          // Merge server validation state into the form so inline field errors
          // are visible, matching the UX of the Publish button.
          dispatchFields({ type: 'REPLACE_STATE', state: result.state })
          setSubmitted(true)
          toast.error(t('error:correctInvalidFields'))
          setSubmitting(false)
          return
        }
      }

      // Validation passed — submit for review
      const res = await fetch(`${api}/reviews/request-review`, {
        body: JSON.stringify({
          relatedCollection: collectionSlug,
          relatedDocID: id,
        }),
        headers: { 'content-type': 'application/json' },
        method: 'POST',
        credentials: 'include',
      })

      const json = await res.json()

      if (!res.ok) {
        toast.error(json?.error || json?.message || t('error:unknown'))
        setSubmitting(false)
        return
      }

      // Keep loading overlay until page reloads
      window.location.reload()
    } catch {
      setSubmitting(false)
    }
  }, [
    collectionSlug,
    id,
    api,
    dispatchFields,
    getData,
    getDocPreferences,
    getFormState,
    docPermissions,
    locale,
    setSubmitted,
    t,
    submitting,
  ])

  const isAdmin = (user as { isAdmin?: boolean })?.isAdmin === true

  // Hide while form is initializing
  if (formInitializing) return null

  // Show stale banner when the page status changed externally
  if (isStale) return <StalePageBanner />

  // Hide if status doesn't allow submission or no permission
  if (!canSubmit || (!isAdmin && !hasPermission)) return null

  const buttonLabel =
    reviewStatus === 'changesRequested'
      ? submitting
        ? submittingLabel
        : resubmitLabel
      : submitting
        ? submittingLabel
        : submitLabel

  return (
    <>
      {submitting && <LoadingOverlay message={overlayMessage} />}
      <div style={{ marginTop: '12px' }}>
        <button
          type="button"
          onClick={handleSubmit}
          disabled={submitting}
          style={{
            width: '100%',
            padding: '10px 16px',
            backgroundColor: '#3b82f6',
            color: '#fff',
            border: 'none',
            borderRadius: '4px',
            cursor: submitting ? 'not-allowed' : 'pointer',
            fontWeight: 600,
            fontSize: '14px',
            opacity: submitting ? 0.6 : 1,
          }}
        >
          {buttonLabel}
        </button>
      </div>
    </>
  )
}
