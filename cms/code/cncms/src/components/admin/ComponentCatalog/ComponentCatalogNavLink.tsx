import Link from 'next/link'
import { NavGroup } from '@payloadcms/ui'
import type { PayloadRequest, ServerProps } from 'payload'

import { hasPermission, PERMISSION_KEYS } from '@/access/rbac'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

export default async function ComponentCatalogNavLink({ payload, user, i18n }: ServerProps) {
  if (!user) return null

  const req = { payload, user } as PayloadRequest
  const canAccess = await hasPermission(req, PERMISSION_KEYS['component-catalog'].read)
  if (!canAccess) return null

  const adminRoute = payload.config.routes.admin
  const lang = i18n?.language ?? 'zh'

  return (
    <NavGroup label={resolveI18nLabel({ en: 'Component Management', zh: '组件管理' }, lang)}>
      <Link className="nav__link" href={`${adminRoute}/component-catalog`}>
        <span className="nav__link-label">
          {resolveI18nLabel({ en: 'Component Catalog', zh: '组件列表' }, lang)}
        </span>
      </Link>
    </NavGroup>
  )
}
