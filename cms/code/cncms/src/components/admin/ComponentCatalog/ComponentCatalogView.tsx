import type { AdminViewServerProps } from 'payload'

import { DefaultTemplate } from '@payloadcms/next/templates'
import { Gutter } from '@payloadcms/ui'
import { redirect } from 'next/navigation'

import { hasPermission, PERMISSION_KEYS } from '@/access/rbac'
import { blockCategories } from '@/blocks'
import { handleAdminAuthRedirect } from '@/utilities/handleAdminAuthRedirect'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'
import type { ComponentCategoryData, ComponentInfo } from './ComponentCatalog'
import { ComponentCatalog } from './ComponentCatalog'

const getClientBlockLabel = (label: unknown, fallback: string): ComponentInfo['label'] =>
  typeof label === 'string' || (label && typeof label === 'object' && !Array.isArray(label))
    ? (label as ComponentInfo['label'])
    : fallback

export async function ComponentCatalogView(props: AdminViewServerProps) {
  const { initPageResult, searchParams, viewActions } = props
  const { req } = initPageResult

  if (!req.user) {
    handleAdminAuthRedirect({
      config: req.payload.config,
      route: '/component-catalog',
      searchParams: (searchParams ?? {}) as Record<string, string | string[]>,
      user: req.user,
    })
  }

  const canAccess = await hasPermission(req, PERMISSION_KEYS['component-catalog'].read)
  if (!canAccess) {
    redirect(`${req.payload.config.routes.admin}`)
  }

  const lang = req.i18n?.language ?? 'zh'
  /** Serialize raw Block configs into plain data safe for client props. */
  const clientCategories: ComponentCategoryData[] = blockCategories.map((cat) => ({
    label: cat.label,
    blocks: cat.blocks.map((b) => {
      const thumb = b.admin?.images?.thumbnail
      const imageURL = typeof thumb === 'string' ? thumb : thumb?.url
      const imageAltText = typeof thumb === 'object' ? thumb?.alt : undefined
      return {
        slug: b.slug,
        label: getClientBlockLabel(b.labels?.singular, b.slug.replace(/-/g, ' ')),
        imageURL,
        imageAltText,
      }
    }),
  }))

  return (
    <DefaultTemplate
      i18n={initPageResult.req.i18n}
      locale={initPageResult.locale}
      params={props.params}
      payload={initPageResult.req.payload}
      permissions={initPageResult.permissions}
      searchParams={props.searchParams}
      user={initPageResult.req.user!}
      viewActions={viewActions}
      visibleEntities={initPageResult.visibleEntities}
    >
      <Gutter>
        <h1>{resolveI18nLabel({ en: 'Component Catalog', zh: '组件列表页' }, lang)}</h1>
        <p
          style={{
            marginTop: '0.5rem',
            marginBottom: '1.5rem',
            color: 'var(--theme-elevation-500)',
          }}
        >
          {resolveI18nLabel(
            {
              en: 'Available components for Page Layout sections. Click any card to try it in Sandbox Pages.',
              zh: '页面区块可用的组件库，点击组件卡片，即可在组件试用页面预览试用。',
            },
            lang,
          )}
        </p>
        <ComponentCatalog categories={clientCategories} />
      </Gutter>
    </DefaultTemplate>
  )
}
