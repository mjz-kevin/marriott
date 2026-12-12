(function() {
    'use strict';

    function dispatchJSBridgeReady(version) {
        setTimeout(function() {
            document.dispatchEvent(new CustomEvent('JSBridgeReady', {
                detail: { version: version }
            }));
        }, 0);
    }

    if(window.MarriottJSBridge) {
        if (typeof JSBridge !== 'undefined') {
            window.JSBridge = JSBridge;
        }
        dispatchJSBridgeReady(window.MarriottJSBridge.version);
        return;
    }

    const callbacks = {};
    let callbackId = 0;

    const MarriottJSBridge = {
        callNative: function(action, params, callback) {
            if (typeof params === 'function') {
                callback = params;
                params = {};
            }

            params = params || {};

            // callbackId is used to label the callback function
            const cbId = callback ? 'cb_' + (++callbackId) : null;
            if (callback && cbId) {
                callbacks[cbId] = callback;
            }
            // the message is used to send to native
            const message = {
                action: action,
                params: params,
                callbackId: cbId
            };

            if (window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.JSBridge) {
                window.webkit.messageHandlers.JSBridge.postMessage(JSON.stringify(message));
            } else if(window.JSBridge) {
                window.JSBridge.postMessage(JSON.stringify(message))
            } else {
                if (callback) {
                    setTimeout(function() {
                        callback({ success: false, error: 'not support web view' });
                    }, 0);
                }
            }
        },

        _receiveFromNative: function(message) {
            // if the message has callbackId and the callback function existed in callbacks dictionary
            // execute the callback function directly
            if (message.callbackId && callbacks[message.callbackId]) {
                const callback = callbacks[message.callbackId];
                if (message.success) {
                    callback(message.data);
                } else {
                    callback({ success: false, error: message.error });
                }
                delete callbacks[message.callbackId];
                return;
            }

            const event = new CustomEvent('NativeMessage', { detail: message });
            document.dispatchEvent(event);
        },

        onMessage: function(handler) {
            document.addEventListener('NativeMessage', function(e) {
                handler(e.detail);
            });
        },

        isInWebView: function() {
            return !!(window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.MarriottJSBridge)
            || window.MarriottJSBridge
        },

        version: '1.0.0'
    };

    window.JSBridge = JSBridge;
    window.MarriottJSBridge = MarriottJSBridge;

    dispatchJSBridgeReady(MarriottJSBridge.version);

})();