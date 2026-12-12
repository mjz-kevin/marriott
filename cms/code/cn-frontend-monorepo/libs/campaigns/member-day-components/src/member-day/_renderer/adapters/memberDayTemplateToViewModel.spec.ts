import { memberDayTemplateToViewModel } from './memberDayTemplateToViewModel';

describe('memberDayTemplateToViewModel', () => {
  it('maps cncms template sections into the member-day view model', () => {
    const page = memberDayTemplateToViewModel({
      id: 42,
      slug: 'member-day-preview',
      title: 'Member Day Preview',
      backgroundColor: '#fb9476',
      tracking: {
        enabled: true,
        eventName: 'member_day_view',
        scope: 'page',
        trackClick: false,
        trackImpression: true,
        trackingId: 'page-member-day',
      },
      pageSections: [
        {
          id: 'hero-1',
          blockType: 'hero',
          headline: 'Member Day',
          subHeadline: 'Preview Member Day',
          images: [
            {
              image: {
                alt: 'Hero',
                url: 'https://assets.example.test/hero.png',
              },
            },
          ],
        },
        {
          id: 'nav-1',
          blockType: 'navigation-banner',
          navItems: [
            {
              id: 'nav-item-1',
              anchorId: 'offers',
              tracking: {
                enabled: true,
                eventName: 'nav_click',
                scope: 'block',
                trackClick: true,
                trackingId: 'nav-offers',
              },
              navItemElements: [
                {
                  blockType: 'nav-itm-ttls',
                  titles: [
                    { blockType: 'nav-itm-main-ttl', mainTitle: 'Offers' },
                  ],
                },
              ],
            },
          ],
        },
        {
          id: 'promo-1',
          blockType: 'promo-banner',
          tracking: {
            enabled: true,
            eventName: 'promo_impression',
            scope: 'block',
            trackImpression: true,
            trackingId: 'promo-banner-1',
          },
          promoBannerSections: [
            {
              id: 'promo-header-1',
              blockType: 'promo-header',
              titleBlocks: [
                {
                  blockType: 'prm-hdr-ttl',
                  titleGroup: { title: 'Member Day offers' },
                },
              ],
            },
            {
              id: 'promo-content-1',
              blockType: 'promo-content',
              promoContentSections: [
                {
                  id: 'promo-image-1',
                  blockType: 'promo-image',
                  image: {
                    alt: 'Offer',
                    url: 'https://assets.example.test/offer.png',
                  },
                },
                {
                  id: 'coupon-1',
                  blockType: 'coupon-card',
                  couponCardContent: [
                    {
                      blockType: 'cpn-crd-amt',
                      amount: '100',
                      currency: 'CNY',
                      description: 'Spend 500',
                    },
                    {
                      blockType: 'cpn-crd-lbl',
                      label: 'Member coupon',
                    },
                  ],
                },
              ],
              ctaGroup: [
                {
                  blockType: 'cta-group',
                  ctas: [
                    {
                      id: 'cta-1',
                      text: 'Book now',
                      target: 'https://www.marriott.com.cn',
                      tracking: {
                        enabled: true,
                        eventName: 'book_now_click',
                        scope: 'cta',
                        trackClick: true,
                        trackingId: 'cta-book-now',
                        additionalMetadata: {
                          placement: 'promo-content',
                        },
                      },
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    });

    expect(page).toMatchObject({
      id: '42',
      slug: 'member-day-preview',
      title: 'Member Day Preview',
      theme: {
        pageBackgroundColor: '#fb9476',
        sectionBackgroundColor: '#fb9476',
      },
      tracking: {
        enabled: true,
        eventName: 'member_day_view',
        scope: 'page',
        trackClick: false,
        trackImpression: true,
        trackingId: 'page-member-day',
      },
      sections: [
        {
          id: 'hero-1',
          kind: 'hero',
          headline: 'Member Day',
          subtitle: 'Preview Member Day',
          backgroundImage: {
            alt: 'Hero',
            src: 'https://assets.example.test/hero.png',
          },
        },
        {
          id: 'nav-1',
          kind: 'navigation-banner',
          items: [
            {
              id: 'nav-item-1',
              label: 'Offers',
              target: '#offers',
              tracking: {
                enabled: true,
                eventName: 'nav_click',
                scope: 'block',
                trackClick: true,
                trackingId: 'nav-offers',
              },
            },
          ],
        },
        {
          id: 'promo-1',
          kind: 'promo-banner',
          tracking: {
            enabled: true,
            eventName: 'promo_impression',
            scope: 'block',
            trackImpression: true,
            trackingId: 'promo-banner-1',
          },
          sections: [
            {
              id: 'promo-header-1',
              kind: 'promo-header',
              title: 'Member Day offers',
            },
            {
              id: 'promo-content-1',
              kind: 'promo-content',
              layout: 'feature',
              ctas: [
                {
                  id: 'cta-1',
                  label: 'Book now',
                  target: 'https://www.marriott.com.cn',
                  tracking: {
                    enabled: true,
                    eventName: 'book_now_click',
                    scope: 'cta',
                    trackClick: true,
                    trackingId: 'cta-book-now',
                    additionalMetadata: {
                      placement: 'promo-content',
                    },
                  },
                },
              ],
              sections: [
                {
                  id: 'promo-image-1',
                  kind: 'promo-image',
                  image: {
                    alt: 'Offer',
                    src: 'https://assets.example.test/offer.png',
                  },
                },
                {
                  id: 'coupon-1',
                  kind: 'coupon-card',
                  amount: '100',
                  currencySymbol: '¥',
                  label: 'Member coupon',
                  threshold: 'Spend 500',
                },
              ],
            },
          ],
        },
      ],
    });
  });

  it('falls back to promo banner title anchors for nav items without CMS anchors', () => {
    const page = memberDayTemplateToViewModel({
      pageSections: [
        {
          id: 'nav-1',
          blockType: 'navigation-banner',
          navItems: [
            {
              id: 'nav-item-1',
              anchorId: null,
              navItemElements: [
                {
                  blockType: 'nav-itm-ttls',
                  titles: [
                    { blockType: 'nav-itm-main-ttl', mainTitle: 'Offers' },
                  ],
                },
              ],
            },
          ],
        },
        {
          id: 'promo-1',
          blockType: 'promo-banner',
          promoBannerSections: [
            {
              blockType: 'promo-header',
              titleBlocks: [
                {
                  blockType: 'prm-hdr-ttl',
                  titleGroup: { title: 'Offers' },
                },
              ],
            },
          ],
        },
      ],
    });

    expect(page.sections[0]).toMatchObject({
      kind: 'navigation-banner',
      items: [{ target: '#Offers' }],
    });
    expect(page.sections[1]).toMatchObject({
      anchorId: 'Offers',
      kind: 'promo-banner',
    });
  });

  it('maps CMS tracking metadata for promo tab entries', () => {
    const page = memberDayTemplateToViewModel({
      pageSections: [
        {
          id: 'promo-1',
          blockType: 'promo-banner',
          promoBannerSections: [
            {
              id: 'promo-content-1',
              blockType: 'promo-content',
              promoContentSections: [
                {
                  id: 'promo-tabs-1',
                  blockType: 'promo-tabs',
                  tabs: [
                    {
                      id: 'tab-1',
                      label: 'Stay',
                      target: 'https://example.com/member-day/stay',
                      tracking: {
                        enabled: true,
                        eventName: 'promo_tab_click',
                        scope: 'block',
                        trackingId: 'promo-tab-stay',
                      },
                      tabContainerSections: [
                        {
                          blockType: 'tab-cnt-ttls',
                          title: 'Stay offers',
                        },
                      ],
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    });

    expect(page.sections[0]).toMatchObject({
      kind: 'promo-banner',
      sections: [
        {
          kind: 'promo-content',
          sections: [
            {
              kind: 'promo-tabs',
              tabs: [
                {
                  id: 'tab-1',
                  label: 'Stay',
                  target: 'https://example.com/member-day/stay',
                  tracking: {
                    enabled: true,
                    eventName: 'promo_tab_click',
                    scope: 'block',
                    trackingId: 'promo-tab-stay',
                  },
                },
              ],
            },
          ],
        },
      ],
    });
  });

  it('emits diagnostics for unsupported top-level sections', () => {
    const page = memberDayTemplateToViewModel({
      pageSections: [
        { id: 'unknown-1', blockType: 'unknown-member-day-block' },
      ],
    });

    expect(page.sections).toEqual([
      {
        id: 'unknown-1',
        kind: 'unsupported',
        sourceBlockType: 'unknown-member-day-block',
      },
    ]);
    expect(page.diagnostics).toEqual([
      {
        code: 'unsupported-section',
        message: 'Unsupported Member Day block: unknown-member-day-block',
        path: ['pageSections', 0],
      },
    ]);
  });
});
