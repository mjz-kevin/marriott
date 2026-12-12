import type { BlockBase } from '@marriott/shared-cms-renderer';
import type { CampaignInfoBarAudience } from '../../organisms/CampaignInfoBar/block-data';

/** Nested `blockType: navigation-item` entries from CMS */
export type NavigationItemBlock = {
  readonly id?: string;
  readonly blockType?: string;
  readonly blockName?: string | null;
  readonly label?: string | null;
  /** Lexical rich text (`description.root.children` paragraphs) */
  readonly description?: unknown;
  readonly url?: string | null;
  readonly icon?: unknown;
};

/** CMS payload for `blockType: navigation-banner` */
export type NavigationBannerBlock = BlockBase & {
  readonly blockName?: string | null;
  /** Lexical rich text (`title.root.children` paragraphs) */
  readonly title?: unknown;
  readonly navigationLinks?: readonly NavigationItemBlock[];
  readonly audience?: CampaignInfoBarAudience;
  readonly layout?: readonly NavigationItemBlock[];
};
