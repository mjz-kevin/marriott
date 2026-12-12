/**
 * Block renderer registry for Sandbox Page blocks.
 *
 * To add a new block renderer:
 * 1. Create a file in the appropriate subfolder (common/, campaigns/, etc.)
 * 2. Export `blockType` (string matching the block slug) and `Component` (React.FC<{ block: T }>)
 * 3. Import and spread it into the `renderers` array below
 */

import * as HeroBanner from './common/HeroBanner'

const renderers = [HeroBanner]

// Build a lookup map: blockType slug → React component
export const sandboxPagesBlockRendererMap: Record<string, React.FC<{ block: never }>> = {}

for (const r of renderers) {
  sandboxPagesBlockRendererMap[r.blockType] = r.Component as React.FC<{ block: never }>
}
