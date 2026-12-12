export type MemberTier =
  | 'bronze'
  | 'silver'
  | 'gold'
  | 'platinum'
  | 'titanium'
  | 'ambassador';

export type Session = {
  user: {
    name?: string | null;
    email?: string | null;
    image?: string | null;
    role?: string;
    tier?: MemberTier;
    isLinked?: boolean;
    id?: string;
    accessToken?: string;
    didiOpenId?: string;
    unionLevel?: string;
    memberTierAPIError?: boolean;
    relationshipAPIError?: boolean;
  };
};

/** Server-resolved session / personalization passed to every CMS block. */
export type CmsPageRenderingContext = {
  readonly locale?: string;
  readonly session: Session;
  readonly accessToken?: string;
};

export type BlockBase = {
  id?: string;
  blockType: string;
  layout?: any[];
};

export type BlockRendererProps<T extends BlockBase> = {
  block: T;
  index: number;
  /** Set by the page-level organism when blocks need member/session data. */
  pageContext?: CmsPageRenderingContext;
};

export type CmsPageDocument = {
  readonly blocks?: BlockBase[];
  /** Payload-style layout array (same shape as blocks). */
  readonly layout?: BlockBase[];
};
