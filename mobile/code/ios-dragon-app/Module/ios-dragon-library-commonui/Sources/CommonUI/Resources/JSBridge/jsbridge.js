/**
 * JSBridge - JavaScript 与 Native iOS 通信桥接
 */

(function(global) {
    'use strict';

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
                        
            if (window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.MarriottJSBridge) {
                window.webkit.messageHandlers.MarriottJSBridge.postMessage(message);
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
            const cbId = message && typeof message.callbackId === 'string' && /^cb_\d+$/.test(message.callbackId)
                    ? message.callbackId
                    : null;
            if (cbId && Object.prototype.hasOwnProperty.call(callbacks, cbId)) {
                const callback = callbacks[cbId];
                if (message.success) {
                    callback(message.data);
                } else {
                    callback({ success: false, error: message.error });
                }
                delete callbacks[cbId];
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
            return !!(window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.MarriottJSBridge);
        },

        version: '1.0.0'
    };

    global.MarriottJSBridge = MarriottJSBridge;

    document.addEventListener('DOMContentLoaded', function() {
        setTimeout(function() {
            if (typeof bridgeOnLoad === 'function') {
                bridgeOnLoad();
            }
        }, 0);
    });

})(window);
