'use client'

import { useEffect, useMemo, useState } from 'react'
import { useParams } from 'next/navigation'

import { renderLegalContentHTML } from '@/components/legalRichTextHTML'
import styles from './legal-page.module.css'

type LegalPageGraphQLResult = {
  cncms?: {
    legalPage?: {
      id: number
      content?: unknown
      slug?: string | null
    } | null
  } | null
}

type FetchState =
  | {
      content: unknown
      status: 'loaded'
    }
  | {
      message: string
      status: 'error'
    }
  | {
      status: 'loading'
    }
  | {
      status: 'notFound'
    }

const legalPageQuery = /* GraphQL */ `
  query LegalPage($slug: String!) {
    cncms {
      legalPage(slug: $slug) {
        id
        slug
        content
      }
    }
  }
`

const readSlugParam = (value: string | string[] | undefined): string | null => {
  if (Array.isArray(value)) return value[0] ? decodeURIComponent(value[0]) : null
  return value ? decodeURIComponent(value) : null
}

export default function LegalPage() {
  const params = useParams<{ slug?: string | string[] }>()
  const slug = readSlugParam(params.slug)
  const [state, setState] = useState<FetchState>({ status: 'loading' })

  useEffect(() => {
    if (!slug) {
      // eslint-disable-next-line react-hooks/set-state-in-effect -- guard branch of a data-fetch effect
      setState({ message: 'Missing legal page slug.', status: 'error' })
      return
    }

    const controller = new AbortController()

    const fetchLegalPage = async () => {
      setState({ status: 'loading' })

      try {
        const response = await fetch('/api/subgraph', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            query: legalPageQuery,
            variables: { slug },
          }),
          signal: controller.signal,
        })

        if (!response.ok) {
          throw new Error(`Legal page GraphQL request failed with status ${response.status}`)
        }

        const payload = (await response.json()) as {
          data?: LegalPageGraphQLResult
          errors?: Array<{ message?: string }>
        }

        if (payload.errors?.length) {
          throw new Error(
            payload.errors.map((error) => error.message || 'Unknown GraphQL error').join('; '),
          )
        }

        const page = payload.data?.cncms?.legalPage

        if (!page) {
          setState({ status: 'notFound' })
          return
        }

        setState({ content: page.content, status: 'loaded' })
      } catch (error) {
        if (controller.signal.aborted) return

        setState({
          message: error instanceof Error ? error.message : 'Legal page request failed.',
          status: 'error',
        })
      }
    }

    void fetchLegalPage()

    return () => controller.abort()
  }, [slug])

  const contentHTML = useMemo(
    () => (state.status === 'loaded' ? renderLegalContentHTML(state.content) : null),
    [state],
  )

  if (state.status === 'loading') {
    return <main className={styles.page}>Loading...</main>
  }

  if (state.status === 'error') {
    return <main className={styles.page}>{state.message}</main>
  }

  if (state.status === 'notFound') {
    return <main className={styles.page}>Legal page not found.</main>
  }

  return (
    <main className={styles.page}>
      {contentHTML ? (
        <div className={styles.richText} dangerouslySetInnerHTML={{ __html: contentHTML }} />
      ) : (
        <p>No legal content configured.</p>
      )}
    </main>
  )
}
