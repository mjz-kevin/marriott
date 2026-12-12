/**
 * @jest-environment jsdom
 */
import { fireEvent, render, screen, waitFor } from '@testing-library/react';

import { aaTracking, openDeepLink } from '../../../../../services/h5-bridge';
import { MemberDayTrackingProvider } from '../../../components/MemberDayTrackingProvider';
import { PromoTabs } from '../PromoTabs';

import type { MemberDayPromoTabsBlock } from '../../../model/types';

jest.mock('../../../../../services/h5-bridge', () => ({
  aaTracking: jest.fn(),
  openDeepLink: jest.fn(),
}));

describe('PromoTabs tracking', () => {
  afterEach(() => {
    jest.clearAllMocks();
  });

  it('sends page-view tracking on tab activation and click tracking from tab content', async () => {
    const info = jest.spyOn(console, 'info').mockImplementation();
    const block: MemberDayPromoTabsBlock = {
      cards: [],
      id: 'promo-tabs',
      kind: 'promo-tabs',
      tabs: [
        { id: 'stay', label: 'Stay' },
        {
          id: 'dine',
          label: 'Dine',
          tracking: {
            enabled: true,
            eventName: 'promo_tab_interaction',
            scope: 'block',
            trackingId: 'promo-tab-dine',
          },
          cards: [
            {
              id: 'dine-card',
              kind: 'promo-card',
              title: 'Dine offers',
            },
          ],
        },
      ],
    };

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <PromoTabs block={block} />
      </MemberDayTrackingProvider>
    );

    fireEvent.click(screen.getByRole('tab', { name: 'Dine' }));

    await waitFor(() => expect(aaTracking).toHaveBeenCalledTimes(1));
    expect(aaTracking).toHaveBeenNthCalledWith(1, {
      eventType: {
        action: 'promo_tab_interaction',
        type: 'state',
      },
      pageName: 'Member Day Preview',
      properties: {
        scope: 'block',
        trackingId: 'promo-tab-dine',
      },
    });

    fireEvent.click(screen.getByText('Dine offers'));

    expect(aaTracking).toHaveBeenCalledTimes(2);
    expect(aaTracking).toHaveBeenNthCalledWith(2, {
      eventType: {
        action: 'promo_tab_interaction',
        type: 'action',
      },
      pageName: 'Member Day Preview',
      properties: {
        scope: 'block',
        trackingId: 'promo-tab-dine',
      },
    });

    info.mockRestore();
  });

  it('opens the active tab target from linked card content', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();
    const block = {
      cards: [],
      id: 'promo-tabs',
      kind: 'promo-tabs',
      tabs: [
        {
          id: 'dine',
          label: 'Dine',
          target:
            '?action=marriott-deep-link&appLink=marriottcn%3A%2F%2Fmobile%3Ffid%3DHP&cnWebLink=https%3A%2F%2Fwww.marriott.com.cn%2Fdefault.mi',
          tracking: {
            enabled: true,
            eventName: 'promo_tab_interaction',
            scope: 'block',
            trackingId: 'promo-tab-dine',
          },
          cards: [
            {
              id: 'dine-card',
              image: {
                alt: 'Dining table',
                src: 'https://assets.example.test/dine.png',
              },
              kind: 'promo-card',
              title: 'Dine offers',
              description: 'Special tasting menu',
            },
          ],
        },
      ],
    } as MemberDayPromoTabsBlock;

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <PromoTabs block={block} />
      </MemberDayTrackingProvider>
    );

    const cardLink = screen.getByRole('link', { name: /Dine offers/ });
    expect(screen.getByText('Special tasting menu').closest('a')).toBe(
      cardLink
    );

    fireEvent.click(screen.getByText('Special tasting menu'));

    expect(openDeepLink).toHaveBeenCalledWith(
      'marriottcn://mobile?fid=HP',
      'https://www.marriott.com.cn/default.mi'
    );
    expect(aaTracking).toHaveBeenCalledWith({
      eventType: {
        action: 'promo_tab_interaction',
        type: 'action',
      },
      pageName: 'Member Day Preview',
      properties: {
        scope: 'block',
        trackingId: 'promo-tab-dine',
      },
    });

    info.mockRestore();
  });
});
