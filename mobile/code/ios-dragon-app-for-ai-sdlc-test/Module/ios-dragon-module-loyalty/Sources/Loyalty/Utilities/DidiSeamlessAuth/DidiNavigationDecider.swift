//
//  DidiNavigationDecider.swift
//  Loyalty
//
//  Created by Tao on 2026/9/11.
//  

import Foundation
import CommonUI
import Synchronization
import Common
import SwiftUI

extension View {
    @ViewBuilder
    func disableDidiSeamlessAuthOnWebView(_ disabled: Bool) -> some View {
        transformEnvironment(\.webViewNavigationDecidings) { decidings in
            if disabled {
                decidings.removeAll(where: { $0 is DidiNavigationDecider })
            }
        }
    }
}

@Observable
public final class DidiNavigationDecider: NSObject, MRTWebView.WebPage.NavigationDeciding {
    
    public enum AuthStatus: Equatable {
        case authing
        case succeed
        case failed
    }
    
    let _requestAccessToken = Mutex<@Sendable () async -> String?>({ nil })
    let _basicAuthHeader = Mutex<String>("")
    
    public var requestAccessToken: @Sendable () async -> String? {
        set { _requestAccessToken.withLock { $0 = newValue } }
        get { _requestAccessToken.withLock(\.self) }
    }
    
    public var basicAuthHeader: String {
        set { _basicAuthHeader.withLock { $0 = newValue } }
        get { _basicAuthHeader.withLock(\.self) }
    }
    
    @MainActor var authStatus: AuthStatus? = nil
    
    public override init() { }
    
    @concurrent
    public func intercept(request: URLRequest, in webPage: CommonUI.MRTWebView.WebPage) async -> URLRequest? {
        guard let url = request.url, DidiAuthenticator.isDidiDestinationURL(with: url.absoluteString) else { return nil }
        
        Task { @MainActor in self.authStatus = .authing }
        
        guard let accessToken = await requestAccessToken() else {
            return request
        }
        let authenticator = DidiAuthenticator(
            accessToken: accessToken,
            basicAuth: basicAuthHeader,
            webPageRedirectionUrl: url.absoluteString
        )
        guard let redirectURL = await authenticator.authenticate() else {
            Task { @MainActor in
                self.authStatus = .failed
                DispatchQueue.main.async { self.authStatus = nil }
            }
            return nil
        }
        
        Task { @MainActor in
            self.authStatus = .succeed
            DispatchQueue.main.async { self.authStatus = nil }
        }
        
        return URLRequest(url: redirectURL)
    }
}
