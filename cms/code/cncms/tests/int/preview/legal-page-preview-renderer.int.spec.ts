import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

import React from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it } from 'vitest'

import { LegalPagePreviewRenderer } from '@/components/LegalPagePreviewRenderer'
import type { LegalPage, Media } from '@/generated/payload-types'

const renderLegalPagePreview = (backgroundImage: LegalPage['backgroundImage']) =>
  renderToStaticMarkup(
    React.createElement(LegalPagePreviewRenderer, {
      title: 'Privacy Policy',
      slug: 'privacy-policy',
      backgroundImage,
    }),
  )

const renderLegalPagePreviewContent = (content: LegalPage['content']) =>
  renderToStaticMarkup(
    React.createElement(LegalPagePreviewRenderer, {
      title: 'Privacy Policy',
      slug: 'privacy-policy',
      content,
    }),
  )

const media = (overrides: Partial<Media>): Media => ({
  id: 1,
  createdAt: '2026-01-01T00:00:00.000Z',
  updatedAt: '2026-01-01T00:00:00.000Z',
  ...overrides,
})

const previewCoreCss = () =>
  readFileSync(resolve('src/components/preview/core/preview-core.module.css'), 'utf8')

const uploadContent = (upload: Media): LegalPage['content'] => ({
  root: {
    type: 'root',
    children: [
      {
        id: 'upload-node-1',
        type: 'upload',
        relationTo: 'media',
        value: upload,
        fields: {},
        format: '',
        version: 1,
      },
    ],
    direction: 'ltr',
    format: '',
    indent: 0,
    version: 1,
  },
})

describe('LegalPagePreviewRenderer', () => {
  it('renders video media with a video element', () => {
    const html = renderLegalPagePreview(
      media({
        url: '/media/privacy-policy.mp4',
        mimeType: 'video/mp4',
      }),
    )

    expect(html).toContain('<video')
    expect(html).toContain('src="/media/privacy-policy.mp4"')
    expect(html).not.toContain('<img')
  })

  it('continues to render image media with an image element', () => {
    const html = renderLegalPagePreview(
      media({
        url: '/media/privacy-policy.jpg',
        mimeType: 'image/jpeg',
      }),
    )

    expect(html).toContain('<img')
    expect(html).toContain('src="/media/privacy-policy.jpg"')
    expect(html).not.toContain('<video')
  })

  it('renders video uploads in rich text with a video element', () => {
    const html = renderLegalPagePreviewContent(
      uploadContent(
        media({
          filename: 'privacy-policy.mp4',
          url: '/media/privacy-policy.mp4',
          mimeType: 'video/mp4',
        }),
      ),
    )

    expect(html).toContain('<video')
    expect(html).toContain('<video aria-label="privacy-policy.mp4" controls')
    expect(html).toContain('src="/media/privacy-policy.mp4"')
    expect(html).not.toContain(`<video${String(undefined)}`)
    expect(html).not.toContain('>privacy-policy.mp4</a>')
  })

  it('restores ordered-list markers for preview rich text', () => {
    expect(previewCoreCss()).toMatch(
      /\.previewRichText\s+:where\(ol\)\s*\{[^}]*list-style:\s*decimal/s,
    )
  })
})
