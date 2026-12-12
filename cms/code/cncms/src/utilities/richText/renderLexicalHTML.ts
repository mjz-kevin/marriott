import type { DefaultNodeTypes, SerializedUploadNode } from '@payloadcms/richtext-lexical'
import {
  convertLexicalToHTML,
  type HTMLConverter,
  type HTMLConvertersFunction,
} from '@payloadcms/richtext-lexical/html'
import type { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical'
import { hasText } from '@payloadcms/richtext-lexical/shared'

import type { Media } from '@/generated/payload-types'

type UploadHTMLConverterArgs = Parameters<Exclude<HTMLConverter<SerializedUploadNode>, string>>[0]

const escapeHTML = (value: unknown): string =>
  String(value ?? '').replace(/[&<>"']/g, (char) => {
    switch (char) {
      case '&':
        return '&amp;'
      case '<':
        return '&lt;'
      case '>':
        return '&gt;'
      case '"':
        return '&quot;'
      case "'":
        return '&#39;'
      default:
        return char
    }
  })

const renderDefaultUpload = (
  converter: HTMLConverter<SerializedUploadNode> | undefined,
  args: UploadHTMLConverterArgs,
): string => {
  if (!converter) return ''
  return typeof converter === 'function' ? converter(args) : converter
}

const isMediaUpload = (value: unknown): value is Media => {
  if (!value || typeof value !== 'object') return false

  const media = value as Partial<Media>
  return typeof media.mimeType === 'string'
}

const richTextConverters: HTMLConvertersFunction<DefaultNodeTypes> = ({ defaultConverters }) => ({
  ...defaultConverters,
  upload: (args) => {
    const upload = args.node.value

    if (isMediaUpload(upload) && upload.mimeType?.startsWith('video/')) {
      const url = escapeHTML(upload.url)
      if (!url) return ''

      const label = escapeHTML(args.node.fields?.alt || upload.alt || upload.filename || 'Video')
      const styleTag = args.providedStyleTag || ''

      return `<video${styleTag} aria-label="${label}" controls playsInline preload="metadata" src="${url}"></video>`
    }

    return renderDefaultUpload(defaultConverters.upload, args as UploadHTMLConverterArgs)
  },
})

export const isSerializedEditorState = (value: unknown): value is SerializedEditorState => {
  if (!value || typeof value !== 'object') return false

  const root = (value as { root?: { children?: unknown } }).root
  return Boolean(root && Array.isArray(root.children))
}

export const hasRichTextContent = (value: unknown): value is SerializedEditorState =>
  isSerializedEditorState(value) && hasText(value)

export const renderLexicalHTML = (value: unknown): string | null => {
  if (!hasRichTextContent(value)) return null

  return convertLexicalToHTML({
    converters: richTextConverters,
    data: value,
    disableContainer: true,
  })
}
