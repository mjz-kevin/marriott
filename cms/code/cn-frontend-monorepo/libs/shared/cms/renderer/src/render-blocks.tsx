import type {
  BlockBase,
  CmsPageDocument,
  CmsPageRenderingContext,
} from './types';

import type { BlockRegistry } from './block-registry';
import { defaultBlockRegistry } from './default-block-registry';

type RenderBlocksProps = {
  readonly blocks: BlockBase[];
  readonly registry: BlockRegistry;
  readonly pageContext?: CmsPageRenderingContext;
};

export function RenderBlocks({
  blocks,
  registry,
  pageContext,
}: RenderBlocksProps) {
  return (
    <>
      {blocks.map((block, index) => {
        const Component = registry[block.blockType];

        if (!Component) {
          console.warn('[warning]', `Block type not found: ${block.blockType}`);
          return null;
        }

        return (
          <Component
            key={block.id ?? index}
            block={block}
            index={index}
            pageContext={pageContext}
          />
        );
      })}
    </>
  );
}

export function renderBlocks(
  cmsPage: CmsPageDocument | null | undefined,
  pageContext?: CmsPageRenderingContext
) {
  const blocks = cmsPage?.blocks ?? cmsPage?.layout ?? [];
  return (
    <RenderBlocks
      blocks={blocks}
      registry={defaultBlockRegistry}
      pageContext={pageContext}
    />
  );
}
