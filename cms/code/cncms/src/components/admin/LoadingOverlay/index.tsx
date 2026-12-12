'use client'

import React from 'react'

import './LoadingOverlay.scss'

interface LoadingOverlayProps {
  message?: string
}

/**
 * Full-page loading overlay that blocks interaction with stale content.
 * Used during page transitions (role switch, submit for review, start review).
 */
export const LoadingOverlay: React.FC<LoadingOverlayProps> = ({ message = '加载中…' }) => {
  return (
    <div className="loading-overlay">
      <div className="loading-overlay__spinner" />
      <span className="loading-overlay__text">{message}</span>
    </div>
  )
}
