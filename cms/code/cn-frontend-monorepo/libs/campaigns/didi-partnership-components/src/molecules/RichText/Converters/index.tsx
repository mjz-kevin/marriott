import {
  DefaultNodeTypes,
  SerializedBlockNode,
} from '@payloadcms/richtext-lexical';

import { ContentWithMedia } from '../Blocks/ContentWithMedia';
import type { ContentWithMedia as ContentWithMediaProps } from '../payload-types';
import { JSXConvertersFunction } from '@payloadcms/richtext-lexical/react';
import { UploadJSXConverter } from './Image';

type NodeTypes = DefaultNodeTypes | SerializedBlockNode<ContentWithMediaProps>;

export const jsxConverter: JSXConvertersFunction<NodeTypes> = ({
  defaultConverters,
}) => {
  return {
    ...defaultConverters,
    upload: UploadJSXConverter.upload,
    blocks: {
      contentWithMedia: ({ node }) => <ContentWithMedia {...node.fields} />,
    },
  };
};
