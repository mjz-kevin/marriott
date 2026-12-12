export type MarriottBridgeParams = Record<string, unknown>;

export type MarriottBridgeCallback = (
  result: unknown | { success: false; error: string }
) => void;

export type MarriottNativeMessage = {
  action?: string;
  callback?: string;
  callbackId?: string | null;
  data?: unknown;
  error?: string;
  params?: MarriottBridgeParams;
  success?: boolean;
};

type MarriottTrackingValue = string | number | boolean;

export type MarriottTrackingPayload = {
  eventType: {
    action?: string;
    type: 'action' | 'state';
  };
  pageName: string;
  properties?: Record<string, MarriottTrackingValue>;
};

export type MarriottJSBridge = {
  callNative: (
    action: string,
    params?: MarriottBridgeParams | MarriottBridgeCallback,
    callback?: MarriottBridgeCallback
  ) => void;
  _receiveFromNative: (message: MarriottNativeMessage) => void;
  onMessage: (handler: (message: MarriottNativeMessage) => void) => () => void;
};

type MarriottMessageHandler = {
  postMessage: (message: {
    action: string;
    callbackId: string | null;
    params: MarriottBridgeParams;
  }) => void;
};

declare global {
  interface Window {
    MarriottJSBridge?: MarriottJSBridge;
    webkit?: {
      messageHandlers?: {
        MarriottJSBridge?: MarriottMessageHandler;
      };
    };
  }
}

const nativeMessageEventName = 'NativeMessage';
const unsupportedWebViewResult = {
  success: false as const,
  error: 'not support web view',
};

let callbackId = 0;
let installedBridge: MarriottJSBridge | null = null;
let installedBridgeCallNative: MarriottJSBridge['callNative'] | null = null;
let installedBridgeUsesInjectedCallNative = false;
const callbacks: Record<string, MarriottBridgeCallback> = {};

const hasNativeMessageHandler = () =>
  typeof window !== 'undefined' &&
  typeof window.webkit?.messageHandlers?.MarriottJSBridge?.postMessage ===
    'function';

const hasNativeBridge = () => {
  if (typeof window === 'undefined') return false;

  const currentBridge = window.MarriottJSBridge;
  const currentCallNative = currentBridge?.callNative;

  return (
    hasNativeMessageHandler() ||
    (typeof currentCallNative === 'function' &&
      (currentBridge !== installedBridge ||
        installedBridgeUsesInjectedCallNative ||
        currentCallNative !== installedBridgeCallNative))
  );
};

const createBridge = (): MarriottJSBridge => ({
  callNative(action, paramsOrCallback = {}, callback) {
    let params = paramsOrCallback;
    let resolvedCallback = callback;

    if (typeof paramsOrCallback === 'function') {
      resolvedCallback = paramsOrCallback;
      params = {};
    }

    const normalizedParams = (params ?? {}) as MarriottBridgeParams;
    const cbId = resolvedCallback ? `cb_${++callbackId}` : null;

    if (resolvedCallback && cbId) {
      callbacks[cbId] = resolvedCallback;
    }

    const message = {
      action,
      params: normalizedParams,
      callbackId: cbId,
    };

    const postMessage =
      window.webkit?.messageHandlers?.MarriottJSBridge?.postMessage;

    if (typeof postMessage === 'function') {
      postMessage(message);
      return;
    }

    if (resolvedCallback) {
      window.setTimeout(() => {
        resolvedCallback?.(unsupportedWebViewResult);
      }, 0);
    }
  },

  _receiveFromNative(message) {
    const cbId = message.callbackId;

    if (cbId && callbacks[cbId]) {
      const callback = callbacks[cbId];
      delete callbacks[cbId];

      if (message.success) {
        callback(message.data);
      } else {
        callback({
          success: false,
          error: message.error ?? 'Native call failed',
        });
      }

      return;
    }

    document.dispatchEvent(
      new CustomEvent<MarriottNativeMessage>(nativeMessageEventName, {
        detail: message,
      })
    );
  },

  onMessage(handler) {
    const listener = (event: Event) => {
      handler((event as CustomEvent<MarriottNativeMessage>).detail);
    };

    document.addEventListener(nativeMessageEventName, listener);
    return () => document.removeEventListener(nativeMessageEventName, listener);
  },
});

const isCompleteBridge = (
  bridge: Partial<MarriottJSBridge> | undefined
): bridge is MarriottJSBridge =>
  typeof bridge?.callNative === 'function' &&
  typeof bridge._receiveFromNative === 'function' &&
  typeof bridge.onMessage === 'function';

export const installMarriottJSBridge = (): MarriottJSBridge | null => {
  if (typeof window === 'undefined') return null;

  const existingBridge = window.MarriottJSBridge as
    | Partial<MarriottJSBridge>
    | undefined;

  if (isCompleteBridge(existingBridge)) {
    return existingBridge;
  }

  if (
    !hasNativeMessageHandler() &&
    typeof existingBridge?.callNative !== 'function'
  ) {
    return null;
  }

  const bridge = createBridge();
  const hasInjectedCallNative =
    typeof existingBridge?.callNative === 'function';

  window.MarriottJSBridge = {
    ...bridge,
    ...existingBridge,
    callNative: existingBridge?.callNative ?? bridge.callNative,
    _receiveFromNative:
      existingBridge?._receiveFromNative ?? bridge._receiveFromNative,
    onMessage: existingBridge?.onMessage ?? bridge.onMessage,
  };

  installedBridge = window.MarriottJSBridge;
  installedBridgeCallNative = window.MarriottJSBridge.callNative;
  installedBridgeUsesInjectedCallNative = hasInjectedCallNative;
  return window.MarriottJSBridge;
};

export const isWebLink = (target?: string | null): target is string =>
  typeof target === 'string' &&
  (target.startsWith('http://') || target.startsWith('https://'));

export const openDeepLink = (deeplinkPath: string, cnWebLink?: string) => {
  const bridge = installMarriottJSBridge();

  if (!hasNativeBridge()) {
    if (cnWebLink?.startsWith('http')) {
      window.open(cnWebLink, '_blank');
    }
    return;
  }

  bridge?.callNative('openDeepLink', { path: deeplinkPath }, () => undefined);
};

export const openWeb = (url: string) => {
  const bridge = installMarriottJSBridge();

  if (!hasNativeBridge()) {
    window.open(url, '_blank');
    return;
  }

  bridge?.callNative('openWeb', { url }, () => undefined);
};

export const aaTracking = (tracking: MarriottTrackingPayload) => {
  installMarriottJSBridge()?.callNative('aaTracking', tracking);
};
