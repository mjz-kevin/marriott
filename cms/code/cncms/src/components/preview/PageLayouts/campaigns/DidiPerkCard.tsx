import React from 'react'
import type { DidiPerkCardBlock } from '@/generated/payload-types'
import { renderPreviewText } from '@/components/preview/core/PreviewText'

const colorGradients: Record<string, { from: string; to: string }> = {
  purple: { from: '#6B5CE7', to: '#4A3ABA' },
  gold: { from: '#C4A265', to: '#A68542' },
  dark: { from: '#2D2D3D', to: '#1A1A2E' },
  blue: { from: '#3B82F6', to: '#2563EB' },
  teal: { from: '#14B8A6', to: '#0D9488' },
}

const memberLevelLabels: Record<string, string> = {
  member: '会员',
  silver: '银卡会员',
  gold: '金卡会员',
  platinum: '白金卡会员',
  titanium: '钛金卡会员',
  ambassador: '大使卡会员',
}

export const blockType = 'didiPerkCard'

export const Component: React.FC<{ block: DidiPerkCardBlock }> = ({ block }) => {
  const { cardName, memberLevels, validDays, primaryColor } = block
  const gradient = colorGradients[primaryColor] ?? colorGradients.purple
  const levels = memberLevels as string[]
  const firstLevel = levels?.[0]
  const levelLabel = firstLevel ? (memberLevelLabels[firstLevel] ?? firstLevel) : ''

  return (
    <div
      style={{
        width: 280,
        borderRadius: 12,
        overflow: 'hidden',
        flexShrink: 0,
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
      }}
    >
      <div
        style={{
          background: `linear-gradient(135deg, ${gradient.from}, ${gradient.to})`,
          padding: '14px 16px',
          color: '#fff',
        }}
      >
        <div style={{ fontSize: 12, fontWeight: 600, marginBottom: 4 }}>
          {renderPreviewText(`当前等级  万豪${levelLabel}`)}
        </div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <span style={{ fontSize: 18 }}>{renderPreviewText(cardName)}</span>
          <span
            style={{
              fontSize: 12,
              padding: '0 12px',
              border: '1px solid rgba(255,255,255,0.6)',
              borderRadius: 16,
            }}
          >
            可领取
          </span>
        </div>
      </div>
      <div style={{ padding: '12px 16px', background: '#fff', color: '#666', fontSize: 13 }}>
        使用有效期 <span style={{ fontSize: 18 }}>{renderPreviewText(validDays)}</span> 天
      </div>
    </div>
  )
}
