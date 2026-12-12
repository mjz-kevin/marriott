import { fireEvent, render, screen } from '@testing-library/react';
import { DownloadCta } from '../src/app/Components/DownloadCta';

describe('DownloadCta', () => {
  const originalSdk = window.OneLinkSDK;

  afterEach(() => {
    window.OneLinkSDK = originalSdk;
    jest.restoreAllMocks();
  });

  it('delegates the click to OneLink launchFromRefId', () => {
    const launchFromRefId = jest.fn();
    window.OneLinkSDK = { launchFromRefId };

    render(<DownloadCta label="Download App" />);
    fireEvent.click(screen.getByTestId('app-download-cta'));

    expect(launchFromRefId).toHaveBeenCalledTimes(1);
    expect(
      screen.getByRole('button', { name: 'Download App' }).getAttribute('type')
    ).toBe('button');
  });

  it('stays on the page when the SDK is missing or throws', () => {
    delete window.OneLinkSDK;
    render(<DownloadCta label="Download App" />);
    expect(() =>
      fireEvent.click(screen.getByTestId('app-download-cta'))
    ).not.toThrow();

    window.OneLinkSDK = {
      launchFromRefId: () => {
        throw new Error('sdk fail');
      },
    };
    expect(() =>
      fireEvent.click(screen.getByTestId('app-download-cta'))
    ).not.toThrow();
    expect(screen.queryByRole('alert')).toBeNull();
  });
});
