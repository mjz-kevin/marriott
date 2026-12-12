import Link from 'next/link'
import React from 'react'
import { ExternalLink } from 'lucide-react'
import { ClosePreviewButton } from './ClosePreviewButton'
import { PreviewAudiencePicker } from './PreviewAudiencePicker'
import { loadPreviewAudienceOptions } from '@/utilities/loadPreviewAudienceOptions'
import { resolveI18nLabel, type I18nLabel } from '@/utilities/resolveI18nLabel'

type PreviewExternalLink = {
  href: string
  label: I18nLabel
}

/**
 * Banner shown at the top of every draft-mode preview route. Pass the
 * already-fetched preview doc so the audience picker only lists audiences
 * actually referenced on the page; omit `doc` for non-audience-aware previews
 * (e.g. page-layouts, sandbox-pages) and the picker is hidden.
 */
export const PreviewModeBanner: React.FC<{
  doc?: unknown
  externalLinks?: PreviewExternalLink[]
  locale?: string
}> = async ({ doc, externalLinks = [], locale }) => {
  const audiences = doc !== undefined ? await loadPreviewAudienceOptions(doc) : []

  return (
    <div className="flex items-center justify-center gap-3 bg-black px-4 py-2 text-sm text-white">
      {audiences.length > 0 ? <PreviewAudiencePicker audiences={audiences} /> : null}
      {externalLinks.map((link) => (
        <Link
          className="inline-flex items-center gap-1 text-sm underline-offset-4 hover:underline"
          href={link.href}
          key={link.href}
          rel="noopener noreferrer"
          target="_blank"
        >
          {resolveI18nLabel(link.label, locale)}
          <ExternalLink aria-hidden="true" size={14} strokeWidth={2} />
        </Link>
      ))}
      <ClosePreviewButton
        className="text-sm underline-offset-4 hover:underline"
        label={resolveI18nLabel({ en: 'Exit Preview', zh: '退出预览' }, locale)}
      />
    </div>
  )
}
