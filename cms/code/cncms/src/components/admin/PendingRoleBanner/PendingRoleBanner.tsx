'use client'

import { useAuth } from '@payloadcms/ui'
import React from 'react'

import { useI18nLabel } from '../hooks/useI18nLabel'
import './PendingRoleBanner.scss'

const VIEWER_SLUG = 'viewer'

interface RoleOption {
  id: number
  name: string
  slug: string
}

function isViewerOnly(user: unknown): boolean {
  if (
    !user ||
    typeof user !== 'object' ||
    !('roles' in user) ||
    (user as { isAdmin?: boolean }).isAdmin
  )
    return false
  const { roles } = user as { roles?: unknown[] }
  if (!Array.isArray(roles) || roles.length === 0) return false

  // Check if every role is the Viewer role
  return roles.every((role) => {
    if (typeof role === 'object' && role !== null && 'slug' in role) {
      return (role as RoleOption).slug === VIEWER_SLUG
    }
    return false
  })
}

/**
 * Dashboard banner shown to users whose only assigned role is Viewer.
 * Prompts them to contact an administrator for a proper role assignment.
 */
export const PendingRoleBanner: React.FC = () => {
  const { user } = useAuth()

  const t_title = useI18nLabel({ en: 'Limited Access', zh: '权限受限' })
  const t_message = useI18nLabel({
    en: 'Your account currently has the Viewer role with minimal permissions. To gain access to content management features, please contact your administrator to be assigned an appropriate role.',
    zh: '你的账户当前为访客权限，仅拥有基础访问权限。如需使用内容管理相关功能，请联系管理员为你分配对应权限角色。',
  })

  if (!user || !isViewerOnly(user)) return null

  return (
    <div className="pending-role-banner">
      <svg
        className="pending-role-banner__icon"
        xmlns="http://www.w3.org/2000/svg"
        viewBox="0 0 24 24"
        fill="currentColor"
        width="24"
        height="24"
      >
        <path d="M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z" />
      </svg>
      <div className="pending-role-banner__content">
        <h3 className="pending-role-banner__title">{t_title}</h3>
        <p className="pending-role-banner__message">{t_message}</p>
      </div>
    </div>
  )
}
