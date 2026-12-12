import type { ComponentType } from 'react';
import type { BlockRegistry } from './block-registry';
import type { BlockBase, BlockRendererProps } from './types';
import CtaBlock from './blocks/common/Cta/Component';
import RichTextBlock from './blocks/common/RichText/Component';

/** CMS block implementations may omit `pageContext`; the wrapper always injects it when present. */
function wrapBlock<T extends BlockBase>(
  // eslint-disable-next-line @typescript-eslint/no-explicit-any -- registry maps heterogeneous block components
  Comp: ComponentType<any>
): ComponentType<BlockRendererProps<T>> {
  return function BlockRenderer({ block, pageContext }: BlockRendererProps<T>) {
    return (
      <Comp {...(block as Record<string, unknown>)} pageContext={pageContext} />
    );
  };
}

/** Maps CMS `blockType` values to block components. Extend as new blocks are added. */
export const defaultBlockRegistry: BlockRegistry = {
  cta: wrapBlock(CtaBlock),
  richText: wrapBlock(RichTextBlock),
};
