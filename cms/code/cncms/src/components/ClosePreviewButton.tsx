'use client'

import type { CSSProperties } from 'react'

import { LIVE_PREVIEW_CLOSE_MESSAGE_TYPE } from '@/utilities/livePreviewCloseMessage'

const buttonStyle: CSSProperties = {
  background: 'none',
  border: 0,
  color: 'inherit',
  cursor: 'pointer',
  font: 'inherit',
  padding: 0,
}

type Props = {
  className?: string
  label: string
}

export function ClosePreviewButton({ className, label }: Props) {
  const handleClick = () => {
    const message = { type: LIVE_PREVIEW_CLOSE_MESSAGE_TYPE }

    if (window.parent && window.parent !== window) {
      window.parent.postMessage(message, window.location.origin)
      return
    }

    if (window.opener && !window.opener.closed) {
      window.opener.postMessage(message, window.location.origin)
      window.close()
      return
    }

    window.close()
  }

  return (
    <button className={className} onClick={handleClick} style={buttonStyle} type="button">
      {label}
    </button>
  )
}
