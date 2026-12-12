import React from 'react'
import type { DidiCallToActionButtonBlock } from '@/generated/payload-types'
import { BaseButton } from '@/components/preview/BaseButton'

export const blockType = 'didiCallToActionButton'

export const Component: React.FC<{ block: DidiCallToActionButtonBlock }> = ({ block }) => (
  <BaseButton label={block.label} url={block.url} />
)
