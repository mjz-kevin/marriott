//
//  WKWebKit+SafeRequest.swift
//  CommonUI
//

import WebKit

extension WKFrameInfo {
    /// WebKit can return nil for `request` at runtime despite the non-optional Swift API.
    public var safeRequest: URLRequest? {
        perform(#selector(getter: WKFrameInfo.request))?
            .takeUnretainedValue() as? URLRequest
    }
}

extension WKNavigationAction {
    /// WebKit can return nil for `request` at runtime despite the non-optional Swift API.
    public var safeRequest: URLRequest? {
        perform(#selector(getter: WKNavigationAction.request))?
            .takeUnretainedValue() as? URLRequest
    }
}
