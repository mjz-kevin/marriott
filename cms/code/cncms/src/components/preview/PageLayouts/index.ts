/**
 * Block renderer registry for PageLayout sections.
 *
 * To add a new block renderer:
 * 1. Create a file in the appropriate subfolder (common/, campaigns/, etc.)
 * 2. Export `blockType` (string matching the block slug) and `Component` (React.FC<{ block: T }>)
 * 3. Import and spread it into the `renderers` array below
 */

import * as RichText from './common/RichText'
import * as DidiCallToActionButton from './campaigns/DidiCallToActionButton'
import * as DidiPerkCard from './campaigns/DidiPerkCard'
import * as DidiPerkCardList from './campaigns/DidiPerkCardList'

const renderers = [RichText, DidiCallToActionButton, DidiPerkCard, DidiPerkCardList]

// Build a lookup map: blockType slug → React component
export const blockRendererMap: Record<string, React.FC<{ block: never }>> = {}

for (const r of renderers) {
  blockRendererMap[r.blockType] = r.Component as React.FC<{ block: never }>
}
