'use client'

import { useDocumentInfo } from '@payloadcms/ui'
import { CustomPublishButton } from '@payloadcms/plugin-publication-workflows/client'
import React from 'react'

import { useRbacPermission } from '../hooks/useRbacPermission'

/**
 * RBAC-aware PublishButton that wraps the plugin's CustomPublishButton.
 *
 * Hides the publish button entirely when the user's active role lacks the
 * `{collection}:publish` permission key. Admin users always see the button.
 */
export const RbacPublishButton: React.FC = () => {
  const { collectionSlug } = useDocumentInfo()

  const canPublish = useRbacPermission(
    collectionSlug ? `${collectionSlug}:publish` : null,
    'startsWith',
  )

  // While loading or user lacks permission — hide the button
  if (!canPublish) return null

  // Delegate to plugin's CustomPublishButton (handles workflow-complete logic)
  return <CustomPublishButton />
}
