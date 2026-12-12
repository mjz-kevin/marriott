import { renderLexicalHTML } from '@/utilities/richText/renderLexicalHTML'

export const renderLegalContentHTML = (content: unknown): string | null => {
  return renderLexicalHTML(content)
}
