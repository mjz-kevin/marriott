// @vitest-environment jsdom

import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

import { cleanup, render, screen, waitFor } from '@testing-library/react'
import React from 'react'
import { afterEach, describe, expect, it, vi } from 'vitest'

import LegalPage from '@/app/(frontend)/legal-pages/[slug]/page'
import type { LegalPage as LegalPageType, Media } from '@/generated/payload-types'

vi.mock('next/navigation', () => ({
  useParams: () => ({ slug: 'privacy-policy' }),
}))

const media = (overrides: Partial<Media>): Media => ({
  id: 1,
  createdAt: '2026-01-01T00:00:00.000Z',
  updatedAt: '2026-01-01T00:00:00.000Z',
  ...overrides,
})

const uploadContent = (upload: Media): LegalPageType['content'] => ({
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

const mockLegalPageResponse = (content: LegalPageType['content']) => {
  const response = new Response(
    JSON.stringify({
      data: {
        cncms: {
          legalPage: {
            id: 1,
            slug: 'privacy-policy',
            content,
          },
        },
      },
    }),
    {
      headers: { 'Content-Type': 'application/json' },
      status: 200,
    },
  )

  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(response))
}

const legalPageCss = () =>
  readFileSync(resolve('src/app/(frontend)/legal-pages/[slug]/legal-page.module.css'), 'utf8')

describe('LegalPage frontend', () => {
  afterEach(() => {
    cleanup()
    vi.unstubAllGlobals()
  })

  it('renders video uploads in rich text with a video element', async () => {
    mockLegalPageResponse(
      uploadContent(
        media({
          filename: 'privacy-policy.mp4',
          url: '/media/privacy-policy.mp4',
          mimeType: 'video/mp4',
        }),
      ),
    )

    const { container } = render(React.createElement(LegalPage))

    await waitFor(() => {
      expect(screen.queryByText('Loading...')).toBeNull()
    })

    expect(container.querySelector('video[src="/media/privacy-policy.mp4"]')).not.toBeNull()
    expect(container.querySelector('a[href="/media/privacy-policy.mp4"]')).toBeNull()
    expect(screen.queryByText('privacy-policy.mp4')).toBeNull()
  })

  it('restores ordered-list markers for legal page rich text', () => {
    expect(legalPageCss()).toMatch(/\.richText\s+:where\(ol\)\s*\{[^}]*list-style:\s*decimal/s)
  })
})
