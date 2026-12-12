import {
  CtaAction,
  DidiLevel,
  DidiRelationship,
  MemberTier,
  ServiceError,
  applyTemplate,
  didiLevelToTierName,
  extractPlainTextFromLexicalPayload,
  extractPlainTextLinesFromLexicalPayload,
  findBlock,
  getUserBenefitLevel,
  isEmpty,
  isRecord,
  parseFooterCta,
  richTextToHtml,
  sortBenefitCardsByTier,
  userTierToDidiLevel,
} from './utils';

describe('findBlock', () => {
  const sections = [
    { blockType: 'hero', title: 'Hero' },
    { blockType: 'footer', title: 'Footer' },
    { blockType: 'promo', title: 'Promo' },
  ];

  it('should find a block by blockType', () => {
    const result = findBlock(sections, 'footer');
    expect(result).toEqual({ blockType: 'footer', title: 'Footer' });
  });

  it('should return undefined when blockType not found', () => {
    const result = findBlock(sections, 'nonexistent');
    expect(result).toBeUndefined();
  });

  it('should return undefined when sections array is undefined', () => {
    const result = findBlock(undefined, 'hero');
    expect(result).toBeUndefined();
  });

  it('should return undefined when sections array is empty', () => {
    const result = findBlock([], 'hero');
    expect(result).toBeUndefined();
  });
});

describe('richTextToHtml', () => {
  it('should convert a simple text node to escaped HTML', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [
              {
                type: 'text',
                text: 'Hello World',
                format: 0,
              },
            ],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    expect(result).toBe('Hello World');
  });

  it('should escape HTML characters in text', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [
              {
                type: 'text',
                text: '<script>alert("xss")</script>',
                format: 0,
              },
            ],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    expect(result).toBe('&lt;script&gt;alert(&quot;xss&quot;)&lt;/script&gt;');
  });

  it('should join multiple paragraphs with newlines', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Line 1', format: 0 }],
          },
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Line 2', format: 0 }],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    expect(result).toBe('Line 1\nLine 2');
  });

  it('should return empty string for falsy input', () => {
    expect(richTextToHtml(null as any)).toBe('');
    expect(richTextToHtml(undefined as any)).toBe('');
    expect(richTextToHtml('' as any)).toBe('');
  });

  it('should return empty string when root is missing', () => {
    expect(richTextToHtml({})).toBe('');
  });

  it('should filter out falsy children', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          null,
          undefined,
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Valid', format: 0 }],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    expect(result).toBe('Valid');
  });

  it('should handle nodes with children property but unknown type', () => {
    const payload = {
      root: {
        type: 'custom-block',
        children: [
          {
            type: 'nested',
            children: [{ type: 'text', text: 'Nested text', format: 0 }],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    // The custom-block has children, so it maps over them.
    // nested has type 'nested' but also has children, so it maps over those too.
    expect(result).toBe('Nested text');
  });

  it('should handle empty paragraph children', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [],
          },
        ],
      },
    };
    const result = richTextToHtml(payload);
    expect(result).toBe('');
  });
});

describe('isRecord', () => {
  it('should return true for plain objects', () => {
    expect(isRecord({})).toBe(true);
    expect(isRecord({ a: 1 })).toBe(true);
  });

  it('should return false for null', () => {
    expect(isRecord(null)).toBe(false);
  });

  it('should return false for primitives', () => {
    expect(isRecord(42)).toBe(false);
    expect(isRecord('string')).toBe(false);
    expect(isRecord(true)).toBe(false);
    expect(isRecord(undefined)).toBe(false);
  });

  it('should return true for arrays (arrays are objects)', () => {
    expect(isRecord([1, 2, 3])).toBe(true);
  });
});

describe('applyTemplate', () => {
  it('should replace tokens with values from fallbacks', () => {
    const result = applyTemplate('Hello {{name}}!', [
      { token: 'name', value: 'World' },
    ]);
    expect(result).toBe('Hello World!');
  });

  it('should replace multiple tokens', () => {
    const result = applyTemplate('{{greeting}} {{name}}!', [
      { token: 'greeting', value: 'Hello' },
      { token: 'name', value: 'Tommy' },
    ]);
    expect(result).toBe('Hello Tommy!');
  });

  it('should use em-dash for missing tokens', () => {
    const result = applyTemplate('Hello {{name}}!', []);
    expect(result).toBe('Hello —!');
  });

  it('should use em-dash for tokens with empty value', () => {
    const result = applyTemplate('Hello {{name}}!', [
      { token: 'name', value: '' },
    ]);
    expect(result).toBe('Hello —!');
  });

  it('should use em-dash for tokens with whitespace-only value', () => {
    const result = applyTemplate('Hello {{name}}!', [
      { token: 'name', value: '   ' },
    ]);
    expect(result).toBe('Hello —!');
  });

  it('should use em-dash for tokens with null value', () => {
    const result = applyTemplate('Hello {{name}}!', [
      { token: 'name', value: null },
    ]);
    expect(result).toBe('Hello —!');
  });

  it('should handle undefined fallbacks', () => {
    const result = applyTemplate('Hello {{name}}!', undefined);
    expect(result).toBe('Hello —!');
  });

  it('should not replace text that does not match token pattern', () => {
    const result = applyTemplate('Hello {name}!', [
      { token: 'name', value: 'World' },
    ]);
    expect(result).toBe('Hello {name}!');
  });
});

describe('didiLevelToTierName', () => {
  it('should map v5 to Silver', () => {
    expect(didiLevelToTierName('5')).toBe(MemberTier.Silver);
  });

  it('should map v6 to Gold', () => {
    expect(didiLevelToTierName('6')).toBe(MemberTier.Gold);
  });

  it('should map v7 to Platinum', () => {
    expect(didiLevelToTierName('7')).toBe(MemberTier.Platinum);
  });

  it('should return empty string for unknown levels', () => {
    expect(didiLevelToTierName('1')).toBe('');
    expect(didiLevelToTierName('unknown')).toBe('');
  });

  it('should accept numeric level', () => {
    expect(didiLevelToTierName(5 as any)).toBe(MemberTier.Silver);
  });
});

describe('userTierToDidiLevel', () => {
  it('should map Silver to v5', () => {
    expect(userTierToDidiLevel(MemberTier.Silver)).toBe(DidiLevel.v5);
  });

  it('should map Gold to v6', () => {
    expect(userTierToDidiLevel(MemberTier.Gold)).toBe(DidiLevel.v6);
  });

  it('should map Platinum to v7', () => {
    expect(userTierToDidiLevel(MemberTier.Platinum)).toBe(DidiLevel.v7);
  });

  it('should map Titanium to v7', () => {
    expect(userTierToDidiLevel(MemberTier.Titanium)).toBe(DidiLevel.v7);
  });

  it('should map Ambassador to v7', () => {
    expect(userTierToDidiLevel(MemberTier.Ambassador)).toBe(DidiLevel.v7);
  });

  it('should return empty string for unmapped tiers', () => {
    expect(userTierToDidiLevel(MemberTier.Bronze)).toBe('');
    expect(userTierToDidiLevel(MemberTier.Default)).toBe('');
  });
});

describe('getUserBenefitLevel', () => {
  it('should return current tier info when userTier matches cardLevel', () => {
    const result = getUserBenefitLevel(MemberTier.Gold, DidiLevel.v6);
    expect(result.isCurrentTier).toBe(true);
    expect(result.cls).toBe(MemberTier.Gold);
    expect(result.cardTierName).toBe('金卡');
  });

  it('should return card tier info when userTier is different from cardLevel', () => {
    const result = getUserBenefitLevel(MemberTier.Silver, DidiLevel.v6);
    expect(result.isCurrentTier).toBe(false);
    expect(result.cls).toBe(MemberTier.Gold);
    expect(result.cardTierName).toBe('金卡');
  });

  it('should use userTier as cls for v7 when it is current', () => {
    const result = getUserBenefitLevel(MemberTier.Titanium, DidiLevel.v7);
    expect(result.isCurrentTier).toBe(true);
    expect(result.cls).toBe(MemberTier.Titanium);
    expect(result.cardTierName).toBe('钛金卡');
  });

  it('should map v7 cardLevel to Platinum tier name when not current', () => {
    const result = getUserBenefitLevel(MemberTier.Silver, DidiLevel.v7);
    expect(result.isCurrentTier).toBe(false);
    expect(result.cls).toBe(MemberTier.Platinum);
    expect(result.cardTierName).toBe('白金卡');
  });
});

describe('extractPlainTextFromLexicalPayload', () => {
  it('should extract plain text from lexical payload', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [
              { type: 'text', text: 'Hello', format: 0 },
              { type: 'text', text: ' World', format: 0 },
            ],
          },
        ],
      },
    };
    const result = extractPlainTextFromLexicalPayload(payload);
    expect(result).toBe('Hello World');
  });

  it('should return empty string for non-object input', () => {
    expect(extractPlainTextFromLexicalPayload(null)).toBe('');
    expect(extractPlainTextFromLexicalPayload(undefined)).toBe('');
    expect(extractPlainTextFromLexicalPayload('')).toBe('');
  });

  it('should return empty string when root is missing', () => {
    expect(extractPlainTextFromLexicalPayload({})).toBe('');
  });
});

describe('extractPlainTextLinesFromLexicalPayload', () => {
  it('should extract lines from root children', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Line 1', format: 0 }],
          },
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Line 2', format: 0 }],
          },
        ],
      },
    };
    const result = extractPlainTextLinesFromLexicalPayload(payload);
    expect(result).toEqual(['Line 1', 'Line 2']);
  });

  it('should return single line when root has no children', () => {
    const payload = {
      root: {
        type: 'paragraph',
        children: [{ type: 'text', text: 'Single line', format: 0 }],
      },
    };
    const result = extractPlainTextLinesFromLexicalPayload(payload);
    expect(result).toEqual(['Single line']);
  });

  it('should return empty array for non-object input', () => {
    expect(extractPlainTextLinesFromLexicalPayload(null)).toEqual([]);
    expect(extractPlainTextLinesFromLexicalPayload(undefined)).toEqual([]);
    expect(extractPlainTextLinesFromLexicalPayload('')).toEqual([]);
  });

  it('should return empty array when root is missing', () => {
    expect(extractPlainTextLinesFromLexicalPayload({})).toEqual([]);
  });

  it('should filter out empty lines', () => {
    const payload = {
      root: {
        type: 'root',
        children: [
          {
            type: 'paragraph',
            children: [{ type: 'text', text: '   ', format: 0 }],
          },
          {
            type: 'paragraph',
            children: [{ type: 'text', text: 'Valid line', format: 0 }],
          },
        ],
      },
    };
    const result = extractPlainTextLinesFromLexicalPayload(payload);
    expect(result).toEqual(['Valid line']);
  });
});

describe('parseFooterCta', () => {
  it('should parse cta-text and cta-button blocks', async () => {
    const ctaSection = {
      layout: [
        {
          blockType: 'cta-text',
          text: {
            root: {
              type: 'root',
              children: [
                {
                  type: 'paragraph',
                  children: [{ type: 'text', text: 'Terms apply', format: 0 }],
                },
              ],
            },
          },
          url: 'https://example.com/terms',
        },
        {
          blockType: 'cta-button',
          label: 'Claim Now',
          url: 'https://example.com/claim',
          condition: DidiRelationship.Unlinked,
        },
      ],
    };

    const result = await parseFooterCta(ctaSection as any);

    expect(result.ctaText).toEqual([
      { text: ['Terms apply'], url: 'https://example.com/terms' },
    ]);
    expect(result.ctaButton).toEqual([
      {
        label: 'Claim Now',
        url: 'https://example.com/claim',
        condition: DidiRelationship.Unlinked,
      },
    ]);
  });

  it('should return empty arrays for undefined ctaSection', async () => {
    const result = await parseFooterCta(undefined);
    expect(result).toEqual({ ctaText: [], ctaButton: [] });
  });

  it('should return empty arrays when layout is not an array', async () => {
    const result = await parseFooterCta({ layout: 'not-an-array' } as any);
    expect(result).toEqual({ ctaText: [], ctaButton: [] });
  });

  it('should skip non-record layout items', async () => {
    const ctaSection = {
      layout: [
        null,
        'string',
        {
          blockType: 'cta-text',
          text: {
            root: {
              type: 'root',
              children: [
                {
                  type: 'paragraph',
                  children: [{ type: 'text', text: 'Valid', format: 0 }],
                },
              ],
            },
          },
        },
      ],
    };

    const result = await parseFooterCta(ctaSection as any);
    expect(result.ctaText).toEqual([{ text: ['Valid'], url: undefined }]);
    expect(result.ctaButton).toEqual([]);
  });

  it('should handle cta-text without url', async () => {
    const ctaSection = {
      layout: [
        {
          blockType: 'cta-text',
          text: {
            root: {
              type: 'root',
              children: [
                {
                  type: 'paragraph',
                  children: [{ type: 'text', text: 'No link', format: 0 }],
                },
              ],
            },
          },
        },
      ],
    };

    const result = await parseFooterCta(ctaSection as any);
    expect(result.ctaText[0].url).toBeUndefined();
  });
});

describe('sortBenefitCardsByTier', () => {
  const createCard = (tier: string) => ({
    blockType: 'benefit-card',
    layout: [{ blockType: 'card-header' as const, tier }],
  });

  it('should sort cards by tier order: platinum, gold, silver', () => {
    const cards = [
      createCard('silver'),
      createCard('platinum'),
      createCard('gold'),
    ];
    const sorted = sortBenefitCardsByTier(cards);
    expect(sorted.map((c) => c.layout![0].tier)).toEqual([
      'platinum',
      'gold',
      'silver',
    ]);
  });

  it('should place unknown tiers at the end', () => {
    const cards = [createCard('bronze'), createCard('platinum')];
    const sorted = sortBenefitCardsByTier(cards);
    expect(sorted.map((c) => c.layout![0].tier)).toEqual([
      'platinum',
      'bronze',
    ]);
  });

  it('should place cards without card-header at the end', () => {
    const cardWithoutHeader = {
      blockType: 'benefit-card',
      layout: [{ blockType: 'other' as const }],
    };
    const cards = [cardWithoutHeader, createCard('gold')];
    const sorted = sortBenefitCardsByTier(cards as any);
    expect(sorted[0].layout![0].tier).toBe('gold');
  });

  it('should not mutate the original array', () => {
    const cards = [createCard('silver'), createCard('gold')];
    const sorted = sortBenefitCardsByTier(cards);
    expect(sorted).not.toBe(cards);
    expect(cards[0].layout![0].tier).toBe('silver');
  });
});

describe('ServiceError', () => {
  it('should create a ServiceError with code and message', () => {
    const err = new ServiceError({
      code: 'ERR_001',
      message: 'Something went wrong',
    });
    expect(err).toBeInstanceOf(Error);
    expect(err).toBeInstanceOf(ServiceError);
    expect(err.message).toBe('Something went wrong');
    expect(err.code).toBe('ERR_001');
  });

  it('should create a ServiceError without code', () => {
    const err = new ServiceError({ message: 'No code error' });
    expect(err.message).toBe('No code error');
    expect(err.code).toBeUndefined();
  });

  it('should serialize to JSON', () => {
    const err = new ServiceError({ code: 'ERR_500', message: 'Server error' });
    expect(err.toJSON()).toEqual({
      code: 'ERR_500',
      message: 'Server error',
    });
  });
});

describe('enums', () => {
  it('MemberTier should have expected values', () => {
    expect(MemberTier.Bronze).toBe('bronze');
    expect(MemberTier.Silver).toBe('silver');
    expect(MemberTier.Gold).toBe('gold');
    expect(MemberTier.Platinum).toBe('platinum');
    expect(MemberTier.Titanium).toBe('titanium');
    expect(MemberTier.Default).toBe('default');
    expect(MemberTier.Ambassador).toBe('ambassador');
  });

  it('DidiLevel should have expected values', () => {
    expect(DidiLevel.v3).toBe('3');
    expect(DidiLevel.v4).toBe('4');
    expect(DidiLevel.v5).toBe('5');
    expect(DidiLevel.v6).toBe('6');
    expect(DidiLevel.v7).toBe('7');
  });

  it('CtaAction should have expected values', () => {
    expect(CtaAction.DiDiBenefitClaim).toBe('didi-benefit-claim');
    expect(CtaAction.DiDiBenefitDeepLink).toBe('marriott-deep-link');
    expect(CtaAction.PopupContent).toBe('popup-content');
  });

  it('DidiRelationship should have expected values', () => {
    expect(DidiRelationship.Unlinked).toBe('unlinked');
    expect(DidiRelationship.Linked).toBe('linked');
  });
});

describe('isEmpty', () => {
  it('should return true for null', () => {
    expect(isEmpty(null)).toBe(true);
  });

  it('should return true for undefined', () => {
    expect(isEmpty(undefined)).toBe(true);
  });

  it('should return true for empty string', () => {
    expect(isEmpty('')).toBe(true);
  });

  it('should return false for non-empty string', () => {
    expect(isEmpty('hello')).toBe(false);
  });

  it('should return true for empty array', () => {
    expect(isEmpty([])).toBe(true);
  });

  it('should return false for non-empty array', () => {
    expect(isEmpty([1, 2, 3])).toBe(false);
  });

  it('should return true for empty object', () => {
    expect(isEmpty({})).toBe(true);
  });

  it('should return false for non-empty object', () => {
    expect(isEmpty({ a: 1 })).toBe(false);
  });
});
