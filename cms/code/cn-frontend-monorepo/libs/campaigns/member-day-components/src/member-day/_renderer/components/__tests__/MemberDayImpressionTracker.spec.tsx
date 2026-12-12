/**
 * @jest-environment jsdom
 */
import { render, screen } from '@testing-library/react';

import { aaTracking } from '../../../../services/h5-bridge';
import { MemberDayTrackingProvider } from '../MemberDayTrackingProvider';
import { MemberDayImpressionTracker } from '../MemberDayImpressionTracker';

jest.mock('../../../../services/h5-bridge', () => ({
  aaTracking: jest.fn(),
}));

type IntersectionObserverCallback = ConstructorParameters<
  typeof IntersectionObserver
>[0];

describe('MemberDayImpressionTracker', () => {
  let observerCallback: IntersectionObserverCallback;
  let observe: jest.Mock;
  let disconnect: jest.Mock;

  beforeEach(() => {
    observe = jest.fn();
    disconnect = jest.fn();

    window.IntersectionObserver = jest.fn((callback) => {
      observerCallback = callback;
      return {
        disconnect,
        observe,
        takeRecords: jest.fn(),
        unobserve: jest.fn(),
      };
    }) as never;
  });

  afterEach(() => {
    jest.clearAllMocks();
    delete (window as Partial<Window>).IntersectionObserver;
  });

  it('sends an impression when CMS enables tracking for a rendered block', () => {
    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <MemberDayImpressionTracker
          tracking={{
            enabled: true,
            eventName: 'promo_impression',
            scope: 'block',
            trackingId: 'promo-banner-1',
          }}
        >
          <section>Promo banner</section>
        </MemberDayImpressionTracker>
      </MemberDayTrackingProvider>
    );

    const observedElement = screen
      .getByText('Promo banner')
      .closest('[data-member-day-tracked-impression]');

    expect(observe).toHaveBeenCalledWith(observedElement);

    observerCallback(
      [
        {
          isIntersecting: true,
          target: observedElement,
        } as IntersectionObserverEntry,
      ],
      {} as IntersectionObserver
    );

    expect(aaTracking).toHaveBeenCalledWith({
      eventType: {
        action: 'promo_impression',
        type: 'state',
      },
      pageName: 'Member Day Preview',
      properties: {
        scope: 'block',
        trackingId: 'promo-banner-1',
      },
    });
    expect(disconnect).toHaveBeenCalledTimes(1);
  });
});
