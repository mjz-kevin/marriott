'use client'

import { useAuth, useConfig, usePreferences } from '@payloadcms/ui'
import { useEffect, useState } from 'react'

const PREFERENCE_KEY = 'active-role'

type MatchMode = 'exact' | 'startsWith'

/**
 * Checks whether the current user's active role has a specific permission key.
 *
 * Returns `null` while loading or when `permissionKey` is null,
 * `true` if the user has the permission (or is admin), `false` otherwise.
 *
 * @param permissionKey - The permission key to check (e.g. `page-layouts:publish`).
 *   Pass `null` to defer the check (hook returns `null`).
 * @param matchMode - `'exact'` (default) for exact key match,
 *   `'startsWith'` for prefix match (e.g. `collection:publish` matches
 *   `collection:publish:not-submitter-and-workflow-approved`).
 */
export function useRbacPermission(
  permissionKey: string | null,
  matchMode: MatchMode = 'exact',
): boolean | null {
  const { user } = useAuth()
  const { getPreference } = usePreferences()
  const {
    config: {
      routes: { api },
    },
  } = useConfig()
  const [hasPermission, setHasPermission] = useState<boolean | null>(null)

  useEffect(() => {
    if (!permissionKey || !user) {
      // eslint-disable-next-line react-hooks/set-state-in-effect -- loading-state reset inside an async data-fetch effect
      setHasPermission(null)
      return
    }

    if ((user as { isAdmin?: boolean }).isAdmin) {
      setHasPermission(true)
      return
    }

    let cancelled = false

    const check = async () => {
      try {
        const preferredRoleId = await getPreference<number>(PREFERENCE_KEY)

        const userRoles = (user as { roles?: Array<{ id: number } | number> }).roles
        const firstRoleId =
          (userRoles?.[0] as { id: number } | undefined)?.id ??
          (userRoles?.[0] as number | undefined)

        const activeRoleId =
          (typeof preferredRoleId === 'number' ? preferredRoleId : null) ?? firstRoleId

        if (!activeRoleId || cancelled) {
          setHasPermission(false)
          return
        }

        const roleRes = await fetch(`${api}/rbac-roles/${activeRoleId}?depth=1`, {
          credentials: 'include',
        })
        if (!roleRes.ok || cancelled) return

        const role = await roleRes.json()
        const has =
          Array.isArray(role.permissions) &&
          role.permissions.some((p: { key?: string } | number) => {
            if (typeof p !== 'object' || p === null || typeof p.key !== 'string') return false
            return matchMode === 'startsWith'
              ? p.key.startsWith(permissionKey)
              : p.key === permissionKey
          })

        if (!cancelled) setHasPermission(has)
      } catch {
        if (!cancelled) setHasPermission(false)
      }
    }

    void check()
    return () => {
      cancelled = true
    }
  }, [user, permissionKey, matchMode, api, getPreference])

  return hasPermission
}
