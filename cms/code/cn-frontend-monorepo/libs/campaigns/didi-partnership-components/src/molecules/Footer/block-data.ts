import type { BlockBase } from '@marriott/shared-cms-renderer';

export type LexicalPayload = {
  readonly root?: {
    readonly type?: string;
    readonly format?: string;
    readonly indent?: number;
    readonly version?: number;
    readonly children?: readonly {
      readonly type?: string;
      readonly format?: string;
      readonly indent?: number;
      readonly version?: number;
      readonly children?: readonly {
        readonly text?: string;
        readonly type?: string;
        readonly mode?: string;
        readonly style?: string;
        readonly detail?: number;
        readonly format?: number;
        readonly version?: number;
      }[];
      readonly direction?: string | null;
      readonly textStyle?: string;
      readonly textFormat?: number;
    }[];
    readonly direction?: string | null;
  };
};

export type FooterDeclarationItem = {
  readonly id?: string;
  readonly blockType?: string;
  readonly title?: string;
  readonly description?: LexicalPayload;
};

export type FooterCtaItem = {
  readonly id?: string;
  readonly blockType?: string;
  readonly text?: LexicalPayload;
  readonly items?: readonly {
    readonly id?: string;
    readonly label?: string;
    readonly url?: string;
  }[];
};

export type FooterSection = {
  readonly id?: string;
  readonly blockType?: string;
  readonly layout?: readonly unknown[];
};

export type PageFooterBlock = BlockBase & {
  readonly blockName?: string | null;
  readonly layout?: readonly FooterSection[];
};
