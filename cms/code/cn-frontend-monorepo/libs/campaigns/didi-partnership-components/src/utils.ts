import { PromoBannerSection } from './molecules/PromoBanner/block-data';
import dayjs from 'dayjs';
import { tierToLabel } from './data';

type LexicalTextNode = {
  type: 'text';
  text: string;
  format: number;
  mode?: string;
  style?: string;
  detail?: number;
  version?: number;
};

type LexicalParagraphNode = {
  type: 'paragraph';
  children: LexicalNode[];
  direction?: string | null;
  format?: string;
  indent?: number;
  version?: number;
  textStyle?: string;
  textFormat?: number;
};

type LexicalRootNode = {
  type: 'root';
  children: LexicalNode[];
  direction?: string | null;
  format?: string;
  indent?: number;
  version?: number;
};

type LexicalNode =
  | LexicalTextNode
  | LexicalParagraphNode
  | LexicalRootNode
  | Record<string, unknown>;

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function formatText(text: string, format: number): string {
  if (format === 1) {
    return escapeHtml(text);
  }
  if (format === 2) {
    return escapeHtml(text);
  }
  if (format === 3) {
    return escapeHtml(text);
  }
  return escapeHtml(text);
}

function nodeToHtml(node: LexicalNode): string {
  if (!node || typeof node !== 'object') return '';

  const n = node as LexicalNode;

  if (n.type === 'text' && 'text' in n) {
    const textNode = n as LexicalTextNode;
    return formatText(textNode.text, textNode.format ?? 0);
  }

  if (n.type === 'paragraph') {
    const paragraph = n as LexicalParagraphNode;
    const childrenHtml = (paragraph.children ?? []).map(nodeToHtml).join('');
    return childrenHtml ? childrenHtml : '';
  }

  if (n.type === 'root') {
    const root = n as LexicalRootNode;
    return (root.children ?? []).map(nodeToHtml).filter(Boolean).join('\n');
  }

  if (
    'children' in n &&
    Array.isArray((n as { children?: unknown[] }).children)
  ) {
    return ((n as { children: LexicalNode[] }).children ?? [])
      .map(nodeToHtml)
      .join('');
  }

  return '';
}

export const findBlock = <T extends { blockType: string }>(
  sections: readonly T[] | undefined,
  blockType: string
) => {
  return sections?.find((s) => s.blockType === blockType);
};

export const richTextToHtml = (richText: Record<string, unknown>): string => {
  if (!richText || typeof richText !== 'object') return '';

  const root = richText.root as LexicalRootNode | undefined;
  if (!root) return '';

  return nodeToHtml(root);
};

export enum MemberTier {
  Bronze = 'bronze',
  Silver = 'silver',
  Gold = 'gold',
  Platinum = 'platinum',
  Titanium = 'titanium',
  Default = 'default',
  Ambassador = 'ambassador',
}

export enum DidiLevel {
  v3 = '3',
  v4 = '4',
  v5 = '5',
  v6 = '6',
  v7 = '7',
}

export function isRecord(v: unknown): v is Record<string, unknown> {
  return v !== null && typeof v === 'object';
}

export function applyTemplate(
  template: string,
  fallbacks: readonly { token?: string; value?: string | null }[] | undefined
): string {
  const fb = fallbacks ?? [];
  return template.replace(/\{\{(\w+)\}\}/g, (_match, token: string) => {
    const row = fb.find((f) => f.token === token);
    const v = row?.value?.trim();
    return v && v.length > 0 ? v : '—';
  });
}

export enum CtaAction {
  DiDiBenefitClaim = 'didi-benefit-claim',
  DiDiBenefitDeepLink = 'marriott-deep-link',
  PopupContent = 'popup-content',
}

const didiLevelMapping = {
  [DidiLevel.v5]: [MemberTier.Silver],
  [DidiLevel.v6]: [MemberTier.Gold],
  [DidiLevel.v7]: [
    MemberTier.Platinum,
    MemberTier.Titanium,
    MemberTier.Ambassador,
  ],
};

export const didiLevelToTierName = (didiLevel: string) => {
  const level = String(didiLevel);
  if (level in didiLevelMapping) {
    return didiLevelMapping[level as keyof typeof didiLevelMapping][0];
  }
  return '';
};

export const userTierToDidiLevel = (userTier: MemberTier) => {
  const res = Object.entries(didiLevelMapping).find(([_level, tiers]) =>
    tiers.includes(userTier)
  );
  return res ? res[0] : '';
};

// userTier: gold
// cardLevel: 6
export const getUserBenefitLevel = (
  userTier: MemberTier,
  cardLevel: string
) => {
  const userLevel = userTierToDidiLevel(userTier);
  const isCurrentTier = userLevel === cardLevel;
  if (cardLevel === DidiLevel.v7 && isCurrentTier) {
    return {
      isCurrentTier,
      cls: userTier,
      cardTierName: tierToLabel(userTier),
    };
  }
  const cardTier = didiLevelToTierName(cardLevel);
  return {
    isCurrentTier,
    cls: cardTier,
    cardTierName: tierToLabel(cardTier as MemberTier),
  };
};

function extractFromNode(node: unknown): string {
  if (!node || typeof node !== 'object') return '';
  const n = node as { type?: string; text?: string; children?: unknown[] };
  if (n.type === 'text' && typeof n.text === 'string') return n.text;
  if (Array.isArray(n.children)) {
    return n.children.map(extractFromNode).join('');
  }
  return '';
}

export function extractPlainTextFromLexicalPayload(payload: unknown): string {
  if (!payload || typeof payload !== 'object') return '';
  const root = (payload as { root?: unknown }).root;
  return extractFromNode(root);
}

export function extractPlainTextLinesFromLexicalPayload(
  payload: unknown
): string[] {
  if (!payload || typeof payload !== 'object') return [];
  const root = (payload as { root?: unknown }).root;
  if (!root || typeof root !== 'object') return [];
  const children = (root as { children?: unknown[] }).children;
  if (!Array.isArray(children)) {
    const single = extractFromNode(root).trim();
    return single ? [single] : [];
  }
  return children
    .map((child) => extractFromNode(child).trim())
    .filter((line) => line.length > 0);
}

export type CtaItem = {
  url: string;
  label: string;
  condition?: string;
};
export type CtaTextItem = {
  text: string[];
  url?: string;
};
export async function parseFooterCta(
  ctaSection: PromoBannerSection | undefined
): Promise<{
  ctaText: CtaTextItem[];
  ctaButton: CtaItem[];
}> {
  const layout = ctaSection?.layout;
  if (!Array.isArray(layout)) return { ctaText: [], ctaButton: [] };

  const footnoteLines: CtaTextItem[] = [];
  const result = [];
  for (const raw of layout) {
    if (!isRecord(raw)) continue;
    const bt = raw.blockType;
    if (bt === 'cta-text' && 'text' in raw) {
      const lines = extractPlainTextLinesFromLexicalPayload(raw.text);
      footnoteLines.push({
        text: lines,
        url: typeof raw.url === 'string' ? raw.url : undefined,
      });
    }
    if (bt === 'cta-button') {
      result.push({
        label: raw.label,
        url: raw.url,
        condition: raw.condition,
      } as CtaItem);
    }
  }

  return {
    ctaText: footnoteLines,
    ctaButton: result,
  };
}

const TIER_ORDER: Record<string, number> = {
  platinum: 0,
  gold: 1,
  silver: 2,
};

type BenefitCardBlock = {
  blockType?: string;
  layout?: Array<{ blockType: 'card-header'; tier?: string }>;
};

export function sortBenefitCardsByTier<T extends BenefitCardBlock>(
  layout: T[]
): T[] {
  return [...layout].sort((a, b) => {
    const tierA = a.layout?.find(
      (item) => item.blockType === 'card-header'
    )?.tier;
    const tierB = b.layout?.find(
      (item) => item.blockType === 'card-header'
    )?.tier;
    const orderA = tierA ? TIER_ORDER[tierA] ?? 999 : 999;
    const orderB = tierB ? TIER_ORDER[tierB] ?? 999 : 999;
    return orderA - orderB;
  });
}

export type ErrorPayload = { code?: string; message: string };
export class ServiceError extends Error {
  code: string | undefined;
  constructor(payload: ErrorPayload) {
    const messageStr = payload.message;
    super(messageStr);
    this.code = payload?.code || undefined;
  }

  toJSON() {
    return {
      code: this.code,
      message: this.message,
    };
  }
}

export enum DidiRelationship {
  Unlinked = 'unlinked',
  Linked = 'linked',
}

export const isEmpty = (
  obj: Record<string, unknown> | null | string | Array<unknown> | undefined
) => {
  if (!obj) return true;
  if (Array.isArray(obj)) return obj.length === 0;
  if (typeof obj === 'object') return Object.keys(obj).length === 0;
  return !obj;
};
type AplusQueue = Array<{ action: string; arguments: unknown[] }>;

export const getAplusQueue = () => {
  const win = window as any;
  if (!win.aplus_queue) {
    win.aplus_queue = [];
  }
  return win.aplus_queue as AplusQueue;
};

export enum CmsComponentHideStatus {
  HideDidiBenefitCtaBtn = 'hideDidiBenefitCtaBtn',
  HideDidiScoreCtaText = 'hideDidiScoreCtaText',
  HideMembershipMappingCtaBtn = 'hideMembershipMappingCtaBtn',
}

export function getHiddenConditions(apiErrors: {
  memberTierAPIError: boolean;
  relationshipAPIError: boolean;
  didiBenefitAPIError?: boolean;
}): CmsComponentHideStatus[] {
  const conditions = new Set<CmsComponentHideStatus>();

  if (apiErrors.memberTierAPIError) {
    conditions.add(CmsComponentHideStatus.HideDidiBenefitCtaBtn);
  }
  if (apiErrors.relationshipAPIError) {
    conditions.add(CmsComponentHideStatus.HideMembershipMappingCtaBtn);
    conditions.add(CmsComponentHideStatus.HideDidiBenefitCtaBtn);
    conditions.add(CmsComponentHideStatus.HideDidiScoreCtaText);
  }
  if (apiErrors.didiBenefitAPIError) {
    conditions.add(CmsComponentHideStatus.HideDidiBenefitCtaBtn);
  }

  return [...conditions];
}

export enum RefreshButtonDisplayCondition {
  DidiBenefit = 'DisplayRefreshBtn_DidiBenefit',
  EarnWithRide = 'DisplayRefreshBtn_EarnWithRide',
  MembershipMapping = 'DisplayRefreshBtn_membershipMapping',
}

export function getRefreshButtonDisplayConditions(apiErrors: {
  memberTierAPIError: boolean;
  relationshipAPIError: boolean;
  didiBenefitAPIError?: boolean;
}): RefreshButtonDisplayCondition[] {
  const conditions = new Set<RefreshButtonDisplayCondition>();

  if (apiErrors.memberTierAPIError) {
    conditions.add(RefreshButtonDisplayCondition.DidiBenefit);
  }
  if (apiErrors.relationshipAPIError) {
    conditions.add(RefreshButtonDisplayCondition.MembershipMapping);
    conditions.add(RefreshButtonDisplayCondition.DidiBenefit);
    conditions.add(RefreshButtonDisplayCondition.EarnWithRide);
  }
  if (apiErrors.didiBenefitAPIError) {
    conditions.add(RefreshButtonDisplayCondition.DidiBenefit);
  }

  return [...conditions];
}

export const getBenefitRemainDay = (
  benefits: { levelExpireTime: number | string } | null
) => {
  if (!benefits) return null;
  const expireTime = benefits?.levelExpireTime || 0;
  const remain = dayjs(expireTime).diff(dayjs(), 'day');
  return remain;
};
