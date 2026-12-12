/**
 * @jest-environment jsdom
 */
import { render } from '@testing-library/react';

import { aaTracking } from '../../../../services/h5-bridge';
import { MemberDayRenderer } from '../MemberDayRenderer';

import type { MemberDayViewModel } from '../../model/types';

jest.mock('../../../../services/h5-bridge', () => ({
  aaTracking: jest.fn(),
  installMarriottJSBridge: jest.fn(),
}));

type IntersectionObserverCallback = ConstructorParameters<
  typeof IntersectionObserver
>[0];

describe('MemberDayRenderer tracking', () => {
  let observerCallbacks: IntersectionObserverCallback[];
  let disconnect: jest.Mock;

  beforeEach(() => {
    observerCallbacks = [];
    disconnect = jest.fn();

    window.IntersectionObserver = jest.fn((callback) => {
      observerCallbacks.push(callback);
      return {
        disconnect,
        observe: jest.fn(),
        takeRecords: jest.fn(),
        unobserve: jest.fn(),
      };
    }) as never;
  });

  afterEach(() => {
    jest.clearAllMocks();
    delete (window as Partial<Window>).IntersectionObserver;
  });

  it('arms CMS-enabled impressions for rendered sections and nested blocks', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();
    const page: MemberDayViewModel = {
      assets: {},
      id: 'member-day',
      sections: [
        {
          id: 'promo-1',
          kind: 'promo-banner',
          sections: [
            {
              id: 'promo-header-1',
              kind: 'promo-header',
              title: 'Member Day offers',
              tracking: {
                enabled: true,
                eventName: 'promo_header_view',
                trackingId: 'promo-header-1',
              },
            },
            {
              id: 'promo-content-1',
              kind: 'promo-content',
              layout: 'coupon-grid',
              sections: [
                {
                  amount: '100',
                  id: 'coupon-1',
                  kind: 'coupon-card',
                  label: 'Member coupon',
                  tracking: {
                    enabled: true,
                    eventName: 'coupon_view',
                    trackingId: 'coupon-1',
                  },
                },
              ],
              tracking: {
                enabled: true,
                eventName: 'promo_content_view',
                trackingId: 'promo-content-1',
              },
            },
          ],
          tracking: {
            enabled: true,
            eventName: 'promo_banner_view',
            trackingId: 'promo-1',
          },
        },
      ],
      slug: 'member-day',
      theme: {},
      title: 'Member Day Preview',
    };

    render(<MemberDayRenderer page={page} />);

    observerCallbacks.forEach((callback) =>
      callback(
        [{ isIntersecting: true } as IntersectionObserverEntry],
        {} as IntersectionObserver
      )
    );

    expect(aaTracking).toHaveBeenCalledTimes(4);
    expect(aaTracking).toHaveBeenCalledWith(
      expect.objectContaining({
        eventType: { action: 'promo_banner_view', type: 'state' },
        properties: { trackingId: 'promo-1' },
      })
    );
    expect(aaTracking).toHaveBeenCalledWith(
      expect.objectContaining({
        eventType: { action: 'promo_header_view', type: 'state' },
        properties: { trackingId: 'promo-header-1' },
      })
    );
    expect(aaTracking).toHaveBeenCalledWith(
      expect.objectContaining({
        eventType: { action: 'promo_content_view', type: 'state' },
        properties: { trackingId: 'promo-content-1' },
      })
    );
    expect(aaTracking).toHaveBeenCalledWith(
      expect.objectContaining({
        eventType: { action: 'coupon_view', type: 'state' },
        properties: { trackingId: 'coupon-1' },
      })
    );

    info.mockRestore();
  });
});
