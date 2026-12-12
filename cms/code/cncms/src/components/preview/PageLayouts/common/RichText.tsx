import React from 'react'
import { RichText, type JSXConvertersFunction } from '@payloadcms/richtext-lexical/react'
import type { DefaultNodeTypes, SerializedBlockNode } from '@payloadcms/richtext-lexical'
import type { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical'
import type { DidiCallToActionButtonBlock, RichTextBlock } from '@/generated/payload-types'
import { BaseButton } from '@/components/preview/BaseButton'

type NodeTypes = DefaultNodeTypes | SerializedBlockNode<DidiCallToActionButtonBlock>

const richTextConverters: JSXConvertersFunction<NodeTypes> = ({ defaultConverters }) => ({
  ...defaultConverters,
  blocks: {
    didiCallToActionButton: ({ node }) => (
      <BaseButton label={node.fields.label} url={node.fields.url} />
    ),
  },
})

export const blockType = 'richText'

export const Component: React.FC<{ block: RichTextBlock }> = ({ block }) => (
  <RichText converters={richTextConverters} data={block.content as SerializedEditorState} />
)
