/**
 * @jest-environment jsdom
 */
import { fireEvent, render, screen } from '@testing-library/react';

import { MemberDayTrackingProvider } from '../../components/MemberDayTrackingProvider';
import { MemberDayLink } from '../MemberDayLink';
import {
  aaTracking,
  openDeepLink,
  openWeb,
} from '../../../../services/h5-bridge';

jest.mock('../../../../services/h5-bridge', () => ({
  ...jest.requireActual('../../../../services/h5-bridge'),
  aaTracking: jest.fn(),
  openDeepLink: jest.fn(),
  openWeb: jest.fn(),
}));

describe('MemberDayLink', () => {
  afterEach(() => {
    jest.clearAllMocks();
  });

  it('sends configured click tracking through aaTracking', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <MemberDayLink
          href="https://www.marriott.com.cn"
          tracking={{
            enabled: true,
            eventName: 'book_now_click',
            scope: 'cta',
            trackClick: true,
            trackingId: 'cta-book-now',
            additionalMetadata: {
              placement: 'promo-content',
            },
          }}
        >
          Book now
        </MemberDayLink>
      </MemberDayTrackingProvider>
    );

    fireEvent.click(screen.getByRole('link', { name: 'Book now' }));

    expect(aaTracking).toHaveBeenCalledWith({
      eventType: {
        action: 'book_now_click',
        type: 'action',
      },
      pageName: 'Member Day Preview',
      properties: {
        placement: 'promo-content',
        scope: 'cta',
        trackingId: 'cta-book-now',
      },
    });

    info.mockRestore();
  });

  it('sends click tracking when CMS only enables tracking', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <MemberDayLink
          href="https://www.marriott.com.cn"
          tracking={{
            enabled: true,
            eventName: 'book_now_click',
            scope: 'cta',
            trackingId: 'cta-book-now',
          }}
        >
          Book now
        </MemberDayLink>
      </MemberDayTrackingProvider>
    );

    fireEvent.click(screen.getByRole('link', { name: 'Book now' }));

    expect(aaTracking).toHaveBeenCalledWith({
      eventType: {
        action: 'book_now_click',
        type: 'action',
      },
      pageName: 'Member Day Preview',
      properties: {
        scope: 'cta',
        trackingId: 'cta-book-now',
      },
    });

    info.mockRestore();
  });

  it('scrolls to in-page hash targets on click', () => {
    document.body.innerHTML = '<section id="Offers">Offers</section>';
    const element = document.getElementById('Offers')!;
    const scrollTo = jest.fn();
    const scrollRoot = { scrollTop: 100, scrollTo };
    Object.defineProperty(document, 'scrollingElement', {
      configurable: true,
      value: scrollRoot,
    });
    element.getBoundingClientRect = jest.fn(() => ({ top: 200 } as DOMRect));
    jest.spyOn(window, 'requestAnimationFrame').mockImplementation((cb) => {
      cb(0);
      return 0;
    });

    render(<MemberDayLink href="#Offers">Offers</MemberDayLink>);

    fireEvent.click(screen.getByRole('link', { name: 'Offers' }));

    expect(scrollTo).toHaveBeenCalledWith({ top: 300, behavior: 'smooth' });
  });

  it('logs click tracking payloads', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <MemberDayLink
          href="#Offers"
          tracking={{
            enabled: true,
            eventName: 'nav_click',
            scope: 'block',
            trackClick: true,
            trackingId: 'nav-offers',
          }}
        >
          Offers
        </MemberDayLink>
      </MemberDayTrackingProvider>
    );

    fireEvent.click(screen.getByRole('link', { name: 'Offers' }));

    expect(info).toHaveBeenCalledWith(
      '[member-day aaTracking]',
      expect.objectContaining({
        kind: 'click',
        payload: expect.objectContaining({
          eventType: { action: 'nav_click', type: 'action' },
        }),
      })
    );

    info.mockRestore();
  });

  it('opens http and https targets through openWeb', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();

    render(
      <MemberDayLink href="https://www.marriott.com.cn">Book now</MemberDayLink>
    );

    fireEvent.click(screen.getByRole('link', { name: 'Book now' }));

    expect(openWeb).toHaveBeenCalledWith('https://www.marriott.com.cn');
    expect(openDeepLink).not.toHaveBeenCalled();

    info.mockRestore();
  });

  it('opens weixin scheme targets through the JSBridge', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();
    const target =
      'weixin://dl/business/?appid=wxfcb6a5f71585480d&path=loyalty/pages/themedcampaign/index';

    render(<MemberDayLink href={target}>Open WeChat</MemberDayLink>);

    fireEvent.click(screen.getByRole('link', { name: 'Open WeChat' }));

    expect(openDeepLink).toHaveBeenCalledWith(target);

    info.mockRestore();
  });
});
