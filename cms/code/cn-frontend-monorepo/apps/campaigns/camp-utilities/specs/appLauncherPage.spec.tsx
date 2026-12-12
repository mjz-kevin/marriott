import { render, screen } from '@testing-library/react';
import type { ReactElement } from 'react';
import AppLauncherPage, {
  generateMetadata,
  ONELINK_SDK_SRC,
} from '../src/app/app-launcher/[campaign]/page';
import { fetchAppDownloadPage } from '../src/cms/fetchAppDownloadPage';

jest.mock('next/script', () => ({
  __esModule: true,
  default: ({ src, strategy }: { src?: string; strategy?: string }) => (
    <script data-testid="onelink-sdk" src={src} data-strategy={strategy} />
  ),
}));

const notFound = jest.fn(() => {
  throw new Error('NEXT_NOT_FOUND');
});

jest.mock('next/navigation', () => ({
  notFound: () => notFound(),
}));

jest.mock('../src/cms/fetchAppDownloadPage', () => {
  const actual = jest.requireActual('../src/cms/fetchAppDownloadPage');
  return {
    ...actual,
    fetchAppDownloadPage: jest.fn(),
  };
});

const mockedFetch = fetchAppDownloadPage as jest.MockedFunction<
  typeof fetchAppDownloadPage
>;

const page = {
  slug: 'spring',
  pageTitle: 'Spring Download',
  locale: 'zh-CN',
  campaignImage: { url: 'https://cdn.example.test/campaign.png' },
  panelBackgroundImage: { url: 'https://cdn.example.test/panel.png' },
  benefitCopy: 'Download to book',
  primaryCtaLabel: 'Download App',
};

describe('AppLauncherPage', () => {
  beforeEach(() => {
    notFound.mockClear();
    mockedFetch.mockReset();
  });

  it('renders CMS content and loads OneLink afterInteractive', async () => {
    mockedFetch.mockResolvedValue(page);

    const ui = (await AppLauncherPage({
      params: Promise.resolve({ campaign: 'spring' }),
    })) as ReactElement;
    render(ui);

    expect(mockedFetch).toHaveBeenCalledWith({ slug: 'spring' });
    expect(screen.getByTestId('app-launcher-page')).toBeTruthy();
    const sdk = screen.getByTestId('onelink-sdk');
    expect(sdk.getAttribute('src')).toBe(ONELINK_SDK_SRC);
    expect(sdk.getAttribute('data-strategy')).toBe('afterInteractive');
    expect(
      screen.queryByRole('link', { name: /https:\/\/store\.example\.test/ })
    ).toBeNull();
  });

  it('exposes the CMS page title as metadata', async () => {
    mockedFetch.mockResolvedValue(page);

    await expect(
      generateMetadata({ params: Promise.resolve({ campaign: 'spring' }) })
    ).resolves.toEqual({ title: 'Spring Download' });
  });

  it('returns 404 for an unknown slug, blank slug, or malformed campaign', async () => {
    mockedFetch.mockResolvedValue(null);
    await expect(
      AppLauncherPage({ params: Promise.resolve({ campaign: 'missing' }) })
    ).rejects.toThrow('NEXT_NOT_FOUND');
    expect(notFound).toHaveBeenCalled();

    notFound.mockClear();
    await expect(
      AppLauncherPage({ params: Promise.resolve({ campaign: '   ' }) })
    ).rejects.toThrow('NEXT_NOT_FOUND');
    expect(mockedFetch).toHaveBeenCalledTimes(1);

    notFound.mockClear();
    await expect(
      generateMetadata({ params: Promise.resolve({ campaign: '%' }) })
    ).rejects.toThrow('NEXT_NOT_FOUND');
  });
});
