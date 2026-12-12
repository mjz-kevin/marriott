export const DeepLinks = {
  accountActivity: 'marriottcn://mobile?fid=AA', // Account Activity
  homepage: 'marriottcn://mobile?fid=HP', // Homepage
};

function callbackOpenDeeplink(result: Record<string, any>) {
  console.log('open deeplink callback results: %j', result, 'info');
}
export const openDeepLink = (deeplinkPath: string, cnWebLink?: string) => {
  if (!(window as any).MarriottJSBridge) {
    if (cnWebLink?.startsWith('http')) {
      window.open(cnWebLink, '_blank');
    }
    return;
  }
  (window as any).MarriottJSBridge?.callNative(
    'openDeepLink',
    { path: deeplinkPath },
    callbackOpenDeeplink
  );
};
