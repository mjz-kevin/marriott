import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

/**
 * A non-interactive button for previewing CMS content in the page layout preview.
 * Renders the button label as visible text and shows the target URL on hover (via title).
 * Not clickable — the preview is for verifying content correctness, not navigation.
 * Actual rendering and interaction is handled by the consuming app (e.g., mobile).
 */
export const BaseButton: React.FC<{ label: string; url: string }> = ({ label, url }) => (
  <div style={{ textAlign: 'center', margin: '1rem 0' }}>
    <button
      type="button"
      title={url}
      className="px-4 py-1.5 bg-primary text-primary-foreground rounded-md text-sm font-medium cursor-default"
      style={{ maxWidth: '100%', overflowWrap: 'anywhere', wordBreak: 'break-word' }}
    >
      {renderPreviewText(label)}
    </button>
  </div>
)
