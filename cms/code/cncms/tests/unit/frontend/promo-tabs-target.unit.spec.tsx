import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'

import { PromoTabs } from '@/components/frontend/CampaignPages/renderer/blocks/PromoBanner/PromoTabs'
import type { CampaignPromoTabsBlock } from '@/components/frontend/CampaignPages/renderer/model/types'

const block: CampaignPromoTabsBlock = {
  id: 'promo-tabs',
  kind: 'promo-tabs',
  title: 'Destination deals',
  cards: [],
  tabs: [
    {
      id: 'book',
      label: 'Book now',
      target: 'https://example.com/campaign-form',
      cards: [],
    },
    {
      id: 'details',
      label: 'Details',
      cards: [],
    },
  ],
}

describe('frontend promo tabs', () => {
  it('renders a targeted tab as a link and keeps untargeted tabs as buttons', () => {
    render(<PromoTabs block={block} />)

    const targetedTab = screen.getByRole('tab', { name: 'Book now' })
    expect(targetedTab.tagName).toBe('A')
    expect(targetedTab.getAttribute('href')).toBe('https://example.com/campaign-form')

    const normalTab = screen.getByRole('tab', { name: 'Details' })
    expect(normalTab.tagName).toBe('BUTTON')
  })
})
