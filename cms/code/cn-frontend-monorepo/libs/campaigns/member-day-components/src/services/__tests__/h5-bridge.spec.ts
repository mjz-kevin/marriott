/**
 * @jest-environment jsdom
 */
import { aaTracking, openDeepLink, openWeb } from '../h5-bridge';

describe('openDeepLink', () => {
  afterEach(() => {
    delete window.MarriottJSBridge;
    delete window.webkit;
    jest.restoreAllMocks();
  });

  it('passes a callback when opening deep links through the native bridge', () => {
    const callNative = jest.fn();
    window.MarriottJSBridge = { callNative } as never;

    openDeepLink('marriottcn://mobile?fid=SR&ct=shanghai');

    expect(callNative).toHaveBeenCalledWith(
      'openDeepLink',
      { path: 'marriottcn://mobile?fid=SR&ct=shanghai' },
      expect.any(Function)
    );
  });

  it('does not install a fallback bridge when tracking runs without a native bridge', () => {
    aaTracking({
      eventType: {
        action: 'member_day_view',
        type: 'state',
      },
      pageName: 'Member Day',
    });

    expect(window.MarriottJSBridge).toBeUndefined();
  });

  it('does not install a fallback bridge when opening a deep link without a native bridge', () => {
    openDeepLink('marriottcn://mobile?fid=SR&ct=shanghai');

    expect(window.MarriottJSBridge).toBeUndefined();
  });
});

describe('openWeb', () => {
  afterEach(() => {
    delete window.MarriottJSBridge;
    delete window.webkit;
    jest.restoreAllMocks();
  });

  it('passes a callback when opening web links through the native bridge', () => {
    const callNative = jest.fn();
    window.MarriottJSBridge = { callNative } as never;

    openWeb('https://www.marriott.com.cn');

    expect(callNative).toHaveBeenCalledWith(
      'openWeb',
      { url: 'https://www.marriott.com.cn' },
      expect.any(Function)
    );
  });

  it('opens web links in a new tab when no native bridge is available', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);

    openWeb('https://www.marriott.com.cn');

    expect(open).toHaveBeenCalledWith('https://www.marriott.com.cn', '_blank');
    expect(window.MarriottJSBridge).toBeUndefined();

    open.mockRestore();
  });
});
