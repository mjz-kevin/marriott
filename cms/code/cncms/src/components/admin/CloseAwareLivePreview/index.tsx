'use client'

import { LivePreviewWindow, useLivePreviewContext } from '@payloadcms/ui'
import type { EditViewProps } from 'payload'
import React, { useEffect } from 'react'

import {
  LIVE_PREVIEW_CLOSE_MESSAGE_TYPE,
  type LivePreviewCloseMessage,
} from '@/utilities/livePreviewCloseMessage'

function isLivePreviewCloseMessage(data: unknown): data is LivePreviewCloseMessage {
  return (
    typeof data === 'object' &&
    data !== null &&
    'type' in data &&
    data.type === LIVE_PREVIEW_CLOSE_MESSAGE_TYPE
  )
}

function getPreviewOrigin(url: unknown): string | null {
  if (typeof url !== 'string' || url.length === 0) return null

  try {
    return new URL(url, window.location.origin).origin
  } catch {
    return null
  }
}

export const CloseAwareLivePreview: React.FC<EditViewProps> = (props) => {
  const { setIsLivePreviewing, url } = useLivePreviewContext()

  useEffect(() => {
    const handleMessage = (event: MessageEvent) => {
      const previewOrigin = getPreviewOrigin(url)

      if (!previewOrigin || event.origin !== previewOrigin) return
      if (!isLivePreviewCloseMessage(event.data)) return

      setIsLivePreviewing(false)
    }

    window.addEventListener('message', handleMessage)

    return () => {
      window.removeEventListener('message', handleMessage)
    }
  }, [setIsLivePreviewing, url])

  return <LivePreviewWindow {...props} />
}
