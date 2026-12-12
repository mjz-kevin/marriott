import { render, screen } from '@testing-library/react';
import { AppLauncherContent } from '../src/app/Components/AppLauncherContent';
import type { AppDownloadPage } from '../src/cms/fetchAppDownloadPage';

const page: AppDownloadPage = {
  slug: 'spring',
  pageTitle: 'Spring Download',
  locale: 'zh-CN',
  campaignImage: {
    url: 'https://cdn.example.test/campaign.png',
    alt: 'Campaign art',
  },
  panelBackgroundImage: {
    url: 'https://cdn.example.test/panel.png',
    alt: 'Panel art',
  },
  benefitCopy: 'Download to book',
  primaryCtaLabel: 'Download App',
  supportingCopy: 'Free to install',
  ctaDestination: 'https://store.example.test/app',
};

describe('AppLauncherContent', () => {
  it('renders CMS title, image, panel copy, and the primary CTA', () => {
    render(<AppLauncherContent page={page} />);

    expect(screen.getByRole('heading', { level: 1 }).textContent).toBe(
      'Spring Download'
    );
    const image = screen.getByTestId('campaign-image');
    expect(image.getAttribute('src')).toBe(
      'https://cdn.example.test/campaign.png'
    );
    expect(image.getAttribute('alt')).toBe('Campaign art');
    expect(screen.getByText('Download to book')).toBeTruthy();
    expect(screen.getByText('Free to install')).toBeTruthy();
    expect(screen.getByTestId('app-download-cta').textContent).toBe(
      'Download App'
    );
    expect(
      screen.getByTestId('download-panel').getAttribute('aria-label')
    ).toBe('Panel art');
    expect(
      screen.getByTestId('download-panel').getAttribute('style')
    ).toContain('https://cdn.example.test/panel.png');
  });

  it('omits optional supporting copy and extra chrome', () => {
    const { queryByText, queryAllByRole } = render(
      <AppLauncherContent
        page={{
          ...page,
          supportingCopy: undefined,
          campaignImage: { url: page.campaignImage.url },
          panelBackgroundImage: { url: page.panelBackgroundImage.url },
        }}
      />
    );

    expect(queryByText('Free to install')).toBeNull();
    expect(screen.getByTestId('campaign-image').getAttribute('alt')).toBe(
      'Spring Download'
    );
    expect(
      screen.getByTestId('download-panel').getAttribute('aria-label')
    ).toBe(null);
    expect(queryAllByRole('button')).toHaveLength(1);
    expect(queryByText(/back|close|返回|关闭/i)).toBeNull();
    expect(queryByText(/English|中文|EN\/ZH/i)).toBeNull();
    expect(screen.queryByRole('link')).toBeNull();
  });
});
