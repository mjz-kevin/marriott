'use client'

import type { UnpublishButtonClientProps } from 'payload'

import {
  ConfirmationModal,
  PopupList,
  toast,
  useConfig,
  useDocumentInfo,
  useForm,
  useModal,
  useTranslation,
} from '@payloadcms/ui'
import React, { useCallback } from 'react'

import { useRbacPermission } from '../hooks/useRbacPermission'

/**
 * RBAC-aware UnpublishButton that calls a custom `/unpublish` endpoint
 * with backend permission enforcement.
 *
 * Only renders when the user's active role has the `{collection}:unpublish`
 * permission key. Admin users always see the button.
 *
 * Uses `PopupList.Button` + `ConfirmationModal` to match Payload's built-in
 * unpublish UX (dropdown menu item with confirmation dialog).
 */
export const RbacUnpublishButton: React.FC<{ label?: string } & UnpublishButtonClientProps> = ({
  label: labelProp,
} = {}) => {
  const {
    id,
    collectionSlug,
    hasPublishedDoc,
    isTrashed,
    setHasPublishedDoc,
    setMostRecentVersionIsAutosaved,
    setUnpublishedVersionCount,
    incrementVersionCount,
  } = useDocumentInfo()
  const { toggleModal } = useModal()
  const { reset: resetForm } = useForm()
  const { t } = useTranslation()
  const {
    config: {
      routes: { api },
      serverURL,
    },
  } = useConfig()

  const canUnpublish = useRbacPermission(collectionSlug ? `${collectionSlug}:unpublish` : null)
  const unPublishModalSlug = `confirm-rbac-un-publish-${id}`

  const handleUnpublish = useCallback(() => {
    void (async () => {
      try {
        const url = serverURL
          ? `${serverURL}${api}/${collectionSlug}/unpublish`
          : `${api}/${collectionSlug}/unpublish`

        const res = await fetch(url, {
          method: 'POST',
          credentials: 'include',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ id }),
        })

        if (res.status === 200) {
          const data = await res.json()
          void resetForm({ ...data, _status: 'draft' })
          toast.success(t('version:unpublishedSuccessfully'))
          incrementVersionCount()
          setUnpublishedVersionCount(1)
          setMostRecentVersionIsAutosaved(false)
          setHasPublishedDoc(false)
        } else {
          const json = await res.json().catch(() => null)
          const message =
            json?.error ?? json?.errors?.[0]?.message ?? t('error:unPublishingDocument')
          toast.error(message)
        }
      } catch {
        toast.error(t('error:unPublishingDocument'))
      }
    })()
  }, [
    id,
    collectionSlug,
    api,
    serverURL,
    resetForm,
    incrementVersionCount,
    setHasPublishedDoc,
    setMostRecentVersionIsAutosaved,
    setUnpublishedVersionCount,
    t,
  ])

  // Drafts must be enabled, doc must be published, not trashed, and user must have permission
  if (!hasPublishedDoc || isTrashed || !canUnpublish) {
    return null
  }

  return (
    <React.Fragment>
      <PopupList.Button id="action-unpublish" onClick={() => toggleModal(unPublishModalSlug)}>
        {labelProp || t('version:unpublish')}
      </PopupList.Button>
      <ConfirmationModal
        body={t('version:aboutToUnpublish')}
        confirmingLabel={t('version:unpublishing')}
        heading={t('version:confirmUnpublish')}
        modalSlug={unPublishModalSlug}
        onConfirm={handleUnpublish}
      />
    </React.Fragment>
  )
}
