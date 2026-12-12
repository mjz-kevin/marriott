'use client'

import React, { createContext, useContext, useMemo, useState } from 'react'

type PreviewInteractionState = {
  getValue: <T>(key: string, fallback: T) => T
  setValue: <T>(key: string, value: T) => void
}

const PreviewInteractionContext = createContext<PreviewInteractionState | null>(null)

/**
 * Client-side state boundary for interactive preview-only controls.
 *
 * Future block previews can use this for local UI state such as selected tabs, carousel indexes,
 * expanded panels, or active navigation items. Values are intentionally ephemeral and never write
 * back to Payload, so the preview can feel interactive without mutating CMS data.
 */
export const PreviewInteractionProvider: React.FC<{ children: React.ReactNode }> = ({
  children,
}) => {
  const [values, setValues] = useState<Record<string, unknown>>({})

  const api = useMemo<PreviewInteractionState>(
    () => ({
      getValue: (key, fallback) => (key in values ? (values[key] as typeof fallback) : fallback),
      setValue: (key, value) => {
        setValues((current) => ({ ...current, [key]: value }))
      },
    }),
    [values],
  )

  return (
    <PreviewInteractionContext.Provider value={api}>{children}</PreviewInteractionContext.Provider>
  )
}

/**
 * Reads and writes ephemeral preview UI state.
 *
 * The no-op fallback lets deeply nested preview components call the hook safely in catalog,
 * sandbox, or test-style renders that do not mount `PreviewInteractionProvider`.
 */
export const usePreviewInteraction = (): PreviewInteractionState => {
  const context = useContext(PreviewInteractionContext)
  if (!context) {
    return {
      getValue: (_key, fallback) => fallback,
      setValue: () => undefined,
    }
  }
  return context
}
