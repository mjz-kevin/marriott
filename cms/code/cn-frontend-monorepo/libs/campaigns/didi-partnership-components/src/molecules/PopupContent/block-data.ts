import type { BlockBase } from '@marriott/shared-cms-renderer';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';

/** CMS payload for `blockType: pop-content` (FAQ, Terms, etc.). */
export type PopupContentBlock = BlockBase & {
  readonly title?: string;
  readonly backgroundImage?: unknown;
  readonly blockName?: string | null;
  /** Lexical rich text payload */
  layout: (SerializedEditorState | BlockBase)[];
};
