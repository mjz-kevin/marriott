'use client'

import { useAuth, usePreferences } from '@payloadcms/ui'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

import { LoadingOverlay } from '../LoadingOverlay'
import { useI18nLabel } from '../hooks/useI18nLabel'

import './RoleSwitcher.scss'

interface RoleOption {
  id: number
  name: string
  slug: string
}

const PREFERENCE_KEY = 'active-role'

const i18n = {
  overlayMessage: { en: 'Switching role…', zh: '正在切换角色…' },
  activeRole: { en: 'Active Role', zh: '当前角色' },
}

function hasPopulatedRoles(user: unknown): user is { roles: RoleOption[] } {
  if (!user || typeof user !== 'object' || !('roles' in user)) return false
  const { roles } = user as { roles?: unknown[] }
  if (!Array.isArray(roles) || roles.length === 0) return false
  return typeof roles[0] === 'object' && roles[0] !== null && 'name' in roles[0]
}

export const RoleSwitcher: React.FC = () => {
  const { fetchFullUser, user } = useAuth()
  const { getPreference, setPreference } = usePreferences()
  const [activeRoleId, setActiveRoleId] = useState<number | null>(null)
  const [loading, setLoading] = useState(false)
  const fetchAttempted = useRef(false)

  const overlayMessage = useI18nLabel(i18n.overlayMessage)
  const activeRoleLabel = useI18nLabel(i18n.activeRole)

  // If user exists but roles aren't populated, trigger a full user fetch
  useEffect(() => {
    if (fetchAttempted.current) return
    if (!user) return
    if (hasPopulatedRoles(user)) return

    fetchAttempted.current = true
    void fetchFullUser()
  }, [user, fetchFullUser])

  // Derive roles from the user object — no state/effect needed
  const roles = useMemo<RoleOption[]>(
    () =>
      hasPopulatedRoles(user)
        ? user.roles.filter(
            (r): r is RoleOption => typeof r === 'object' && r !== null && 'name' in r,
          )
        : [],
    [user],
  )

  // Fetch active role preference once roles are available
  useEffect(() => {
    if (roles.length === 0) return

    let cancelled = false

    const fetchActiveRole = async () => {
      try {
        const value = await getPreference<number>(PREFERENCE_KEY)
        if (!cancelled && typeof value === 'number') {
          setActiveRoleId(value)
          return
        }
      } catch {
        // Preference not set — will use first role
      }

      if (!cancelled) {
        setActiveRoleId(roles[0].id)
      }
    }

    fetchActiveRole()

    return () => {
      cancelled = true
    }
  }, [roles, getPreference])

  const handleRoleChange = useCallback(
    async (e: React.ChangeEvent<HTMLSelectElement>) => {
      const newRoleId = parseInt(e.target.value, 10)
      if (isNaN(newRoleId)) return

      setLoading(true)
      setActiveRoleId(newRoleId)

      try {
        await setPreference(PREFERENCE_KEY, newRoleId)
        window.location.reload()
      } catch {
        setLoading(false)
      }
    },
    [setPreference],
  )

  // Don't render until roles are resolved
  if (!user) return null
  if ((user as { isAdmin?: boolean }).isAdmin) return null
  if (roles.length === 0) return null

  const activeRole = roles.find((r) => r.id === activeRoleId) ?? roles[0]

  return (
    <>
      {loading && <LoadingOverlay message={overlayMessage} />}
      <div className="role-switcher">
        <label className="role-switcher__label" htmlFor="role-switcher-select">
          {activeRoleLabel}
        </label>
        <select
          className="role-switcher__select"
          disabled={loading || roles.length <= 1}
          id="role-switcher-select"
          onChange={handleRoleChange}
          value={activeRole?.id ?? ''}
        >
          {roles.map((role) => (
            <option key={role.id} value={role.id}>
              {role.name}
            </option>
          ))}
        </select>
      </div>
    </>
  )
}
