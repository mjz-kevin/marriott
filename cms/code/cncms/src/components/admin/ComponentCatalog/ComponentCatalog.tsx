'use client'

import React, { useMemo, useState } from 'react'
import { useRouter } from 'next/navigation'
import { toast, useTranslation } from '@payloadcms/ui'
import { useI18nLabel } from '../hooks/useI18nLabel'
import type { I18nLabel } from '@/utilities/resolveI18nLabel'

export interface ComponentInfo {
  slug: string
  label: I18nLabel
  imageURL?: string
  imageAltText?: string
}

export interface ComponentCategoryData {
  label: I18nLabel
  blocks: ComponentInfo[]
}

function formatSlug(slug: string): string {
  return slug.replace(/([A-Z])/g, ' $1').replace(/^./, (s) => s.toUpperCase())
}

function labelSearchText(label: I18nLabel): string {
  if (typeof label === 'string') return label

  return Object.values(label)
    .filter((value): value is string => typeof value === 'string')
    .join(' ')
}

const i18n = {
  failedToCreate: { en: 'Failed to create sandbox page', zh: '创建试用页面失败' },
  creatingPage: { en: 'Creating temporary page...', zh: '正在创建试用页面…' },
  tryInSandbox: { en: 'Try it in Sandbox Page', zh: '在试用页面中预览' },
  all: { en: 'All', zh: '全部' },
  searchPlaceholder: { en: 'Search components...', zh: '搜索组件…' },
  componentCount: { en: 'component(s)', zh: '个组件' },
  noMatch: { en: 'No components match your search.', zh: '未找到匹配的组件。' },
}

function ComponentCard({ block }: { block: ComponentInfo }) {
  const router = useRouter()
  const [loading, setLoading] = useState(false)
  const { i18n: i18nConfig } = useTranslation()
  const t_failedToCreate = useI18nLabel(i18n.failedToCreate)
  const t_creatingPage = useI18nLabel(i18n.creatingPage)
  const t_tryInSandbox = useI18nLabel(i18n.tryInSandbox)
  const blockLabel = useI18nLabel(block.label)

  const handleTry = async () => {
    if (loading) return
    setLoading(true)
    try {
      const res = await fetch('/api/sandbox-pages/try', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ blockSlug: block.slug, locale: i18nConfig?.language }),
      })
      if (!res.ok) {
        const err = await res.json().catch(() => ({}))
        throw new Error(err.error || `${t_failedToCreate} (${res.status})`)
      }
      const { id } = await res.json()
      router.push(`/admin/collections/sandbox-pages/${id}`)
    } catch (err) {
      toast.error(err instanceof Error ? err.message : t_failedToCreate)
      setLoading(false)
    }
  }

  return (
    <div
      role="button"
      tabIndex={0}
      onClick={handleTry}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') handleTry()
      }}
      style={{
        border: '1px solid var(--theme-elevation-150)',
        borderRadius: '8px',
        overflow: 'hidden',
        background: 'var(--theme-elevation-50)',
        cursor: loading ? 'wait' : 'pointer',
        position: 'relative',
        transition: 'box-shadow 0.15s ease, transform 0.15s ease',
        opacity: loading ? 0.6 : 1,
      }}
      className="component-card"
    >
      {block.imageURL && (
        <div
          style={{
            width: '100%',
            aspectRatio: '16 / 10',
            overflow: 'hidden',
            borderBottom: '1px solid var(--theme-elevation-150)',
            background: 'var(--theme-elevation-100)',
          }}
        >
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src={block.imageURL}
            alt={block.imageAltText || block.slug}
            loading="lazy"
            decoding="async"
            style={{ width: '100%', height: '100%', objectFit: 'cover' }}
          />
        </div>
      )}
      <div style={{ padding: '0.75rem 1rem' }}>
        <strong>{blockLabel || formatSlug(block.slug)}</strong>
        <div
          style={{
            fontSize: '0.8rem',
            color: 'var(--theme-elevation-400)',
            marginTop: '0.25rem',
            fontFamily: 'monospace',
          }}
        >
          {block.slug}
        </div>
      </div>
      {/* Hover overlay */}
      <div className="component-card__overlay">{loading ? t_creatingPage : t_tryInSandbox}</div>
      <style>{`
        .component-card:hover {
          box-shadow: 0 4px 12px rgba(0,0,0,0.12);
          transform: translateY(-2px);
        }
        .component-card__overlay {
          position: absolute;
          inset: 0;
          display: flex;
          align-items: center;
          justify-content: center;
          background: rgba(0,0,0,0.55);
          color: #fff;
          font-weight: 600;
          font-size: 0.9rem;
          opacity: 0;
          transition: opacity 0.15s ease;
          pointer-events: none;
          border-radius: 8px;
        }
        .component-card:hover .component-card__overlay {
          opacity: 1;
        }
      `}</style>
    </div>
  )
}

const ALL_INDEX = -1

function CategoryTab({
  label,
  active,
  onClick,
}: {
  label: I18nLabel
  active: boolean
  onClick: () => void
}) {
  const text = useI18nLabel(label)
  return (
    <button
      type="button"
      onClick={onClick}
      style={{
        padding: '0.375rem 0.75rem',
        border: '1px solid var(--theme-elevation-200)',
        borderRadius: '4px',
        background: active ? 'var(--theme-elevation-1000)' : 'var(--theme-elevation-0)',
        color: active ? 'var(--theme-elevation-0)' : 'var(--theme-elevation-800)',
        fontSize: '0.8rem',
        cursor: 'pointer',
        transition: 'all 0.15s ease',
      }}
    >
      {text}
    </button>
  )
}

function CategorySection({ label, blocks }: { label: I18nLabel; blocks: ComponentInfo[] }) {
  const text = useI18nLabel(label)
  return (
    <section>
      <h3
        style={{
          marginBottom: '1rem',
          paddingBottom: '0.5rem',
          borderBottom: '1px solid var(--theme-elevation-150)',
        }}
      >
        {text}
      </h3>
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))',
          gap: '1rem',
        }}
      >
        {blocks.map((block) => (
          <ComponentCard key={block.slug} block={block} />
        ))}
      </div>
    </section>
  )
}

export function ComponentCatalog({ categories }: { categories: ComponentCategoryData[] }) {
  const [search, setSearch] = useState('')
  const [activeIndex, setActiveIndex] = useState(ALL_INDEX)

  const t_searchPlaceholder = useI18nLabel(i18n.searchPlaceholder)
  const t_componentCount = useI18nLabel(i18n.componentCount)
  const t_noMatch = useI18nLabel(i18n.noMatch)

  const filtered = useMemo(() => {
    const query = search.toLowerCase().trim()
    return categories
      .map((cat, index) => ({ index, label: cat.label, blocks: cat.blocks }))
      .filter((cat) => activeIndex === ALL_INDEX || cat.index === activeIndex)
      .map((cat) => ({
        ...cat,
        blocks: cat.blocks.filter((b) => {
          if (!query) return true
          return (
            b.slug.toLowerCase().includes(query) ||
            labelSearchText(b.label).toLowerCase().includes(query) ||
            formatSlug(b.slug).toLowerCase().includes(query)
          )
        }),
      }))
      .filter((cat) => cat.blocks.length > 0)
  }, [categories, search, activeIndex])

  const totalCount = filtered.reduce((sum, cat) => sum + cat.blocks.length, 0)

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      {/* Filter bar */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: '0.75rem',
          alignItems: 'center',
          padding: '1rem',
          border: '1px solid var(--theme-elevation-150)',
          borderRadius: '8px',
          background: 'var(--theme-elevation-50)',
        }}
      >
        <input
          type="text"
          placeholder={t_searchPlaceholder}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{
            padding: '0.5rem 0.75rem',
            border: '1px solid var(--theme-elevation-200)',
            borderRadius: '4px',
            background: 'var(--theme-elevation-0)',
            color: 'var(--theme-elevation-1000)',
            fontSize: '0.875rem',
            minWidth: '200px',
            flex: '0 1 300px',
          }}
        />
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.375rem' }}>
          <CategoryTab
            label={i18n.all}
            active={activeIndex === ALL_INDEX}
            onClick={() => setActiveIndex(ALL_INDEX)}
          />
          {categories.map((cat, index) => (
            <CategoryTab
              key={index}
              label={cat.label}
              active={activeIndex === index}
              onClick={() => setActiveIndex(index)}
            />
          ))}
        </div>
        <span
          style={{
            marginLeft: 'auto',
            fontSize: '0.8rem',
            color: 'var(--theme-elevation-400)',
          }}
        >
          {totalCount} {t_componentCount}
        </span>
      </div>

      {/* Component grid */}
      {filtered.length === 0 ? (
        <p style={{ color: 'var(--theme-elevation-400)', textAlign: 'center', padding: '2rem 0' }}>
          {t_noMatch}
        </p>
      ) : (
        filtered.map((category) => (
          <CategorySection key={category.index} label={category.label} blocks={category.blocks} />
        ))
      )}
    </div>
  )
}
