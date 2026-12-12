import React from 'react'
import type { DidiPerkCardBlock, DidiPerkCardListBlock } from '@/generated/payload-types'
import { Component as DidiPerkCard } from './DidiPerkCard'

export const blockType = 'didiPerkCardList'

export const Component: React.FC<{ block: DidiPerkCardListBlock }> = ({ block }) => {
  const items = (block.items as DidiPerkCardBlock[]) ?? []
  const isCarousel = block.listType === 'carousel'

  if (items.length === 0) {
    return <p style={{ color: '#999', textAlign: 'center' }}>No cards added yet.</p>
  }

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: isCarousel ? 'row' : 'column',
        gap: 16,
        overflowX: isCarousel ? 'auto' : undefined,
        padding: '8px 0',
      }}
    >
      {items.map((card, index) => (
        <DidiPerkCard key={card.id ?? index} block={card} />
      ))}
    </div>
  )
}
