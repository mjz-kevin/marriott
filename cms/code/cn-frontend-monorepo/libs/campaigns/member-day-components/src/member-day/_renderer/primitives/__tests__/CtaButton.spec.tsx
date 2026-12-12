/**
 * @jest-environment jsdom
 */
import { fireEvent, render, screen } from '@testing-library/react';

import { MemberDayTrackingProvider } from '../../components/MemberDayTrackingProvider';
import { CtaButton } from '../CtaButton';
import { aaTracking } from '../../../../services/h5-bridge';

jest.mock('../../../../services/h5-bridge', () => ({
  aaTracking: jest.fn(),
  openDeepLink: jest.fn(),
}));

describe('CtaButton', () => {
  afterEach(() => {
    jest.clearAllMocks();
  });

  it('sends CMS-configured click tracking through the shared member-day link', () => {
    const info = jest.spyOn(console, 'info').mockImplementation();

    render(
      <MemberDayTrackingProvider pageName="Member Day Preview">
        <CtaButton
          cta={{
            id: 'cta-book-now',
            label: 'Book now',
            target: 'https://www.marriott.com.cn',
            tracking: {
              enabled: true,
              eventName: 'book_now_click',
              scope: 'cta',
              trackingId: 'cta-book-now',
            },
          }}
        />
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
});
