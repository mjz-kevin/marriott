import { ComponentType } from 'react';
import { BlockBase, BlockRendererProps } from './types';

export type BlockComponent<T extends BlockBase = BlockBase> = ComponentType<
  BlockRendererProps<T>
>;

export type BlockRegistry = Record<string, BlockComponent>;

export const resolveBlockComponent = (
  registry: BlockRegistry,
  blockType: string
): BlockComponent | undefined => {
  return registry[blockType];
};
