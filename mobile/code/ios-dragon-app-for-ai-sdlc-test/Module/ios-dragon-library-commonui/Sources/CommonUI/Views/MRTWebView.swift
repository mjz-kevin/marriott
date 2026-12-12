//
//  MarriottWebView.swift
//  CommonUI
//
//  Created by Tao on 2026/3/16.
//  

import SwiftUI
import WebKit
import Observation
import AuthenticationServices
import Common
import Synchronization

extension EnvironmentValues {
    @Entry public var webViewNavigationDecidings: [any MRTWebView.WebPage.NavigationDeciding] = []
}

extension View {
    public func webViewNavigationDeciding<T: MRTWebView.WebPage.NavigationDeciding>(_ deciding: T) -> some View {
        transformEnvironment(\.webViewNavigationDecidings) { decidings in
            decidings.append(deciding)
        }
    }
}

public struct MRTWebView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.visibleWebViewToolbarItems) var visibleWebViewToolbarItems
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.loyaltyTier) var loyaltyTier
    
    let webPage: WebPage
    @State private var openWebURL: URL?
    
    public init(webpage: WebPage) {
        self.webPage = webpage
    }
    
    public var body: some View {
        WebRepresentable(webPage: webPage)
            .frame(idealHeight: webPage.contentHeight)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                if visibleWebViewToolbarItems.contains(.navigation) {
                    ToolbarItemGroup(placement: .navigation) {
                        toolbarIconButton(
                            systemName: "xmark",
                            accessibilityLabel: .webviewClose,
                            action: { dismiss() }
                        )
                    }
                }
                
                if visibleWebViewToolbarItems.contains(.title) {
                    ToolbarItemGroup(placement: .title) {
                        VStack(spacing: .space.small) {
                            Text(displayTitle).lineLimit(1)
                            if 0.01 < webPage.estimatedProgress, webPage.estimatedProgress <= 0.99 {
                                ProgressView(value: webPage.estimatedProgress)
                                    .progressViewStyle(.linear)
                                    .tint(loyaltyTier?.highlightColor() ?? toolbarIconColor)
                                    .frame(width: 100)
                            }
                        }
                    }
                }
                
                if visibleWebViewToolbarItems.contains(.bottomBar) {
                    ToolbarItemGroup(placement: .bottomBar) {
                        HStack(spacing: 18) {
                            toolbarIconButton(
                                systemName: "chevron.left",
                                enabled: !webPage.backForwardList.backList.isEmpty,
                                accessibilityLabel: .webviewBack,
                                action: {
                                    guard let last = webPage.backForwardList.backList.last else { return }
                                    webPage.load(last)
                                }
                            )
                            
                            toolbarIconButton(
                                systemName: "chevron.right",
                                enabled: !webPage.backForwardList.forwardList.isEmpty,
                                accessibilityLabel: .webviewForward,
                                action: {
                                    guard let next = webPage.backForwardList.forwardList.first else { return }
                                    webPage.load(next)
                                }
                            )
                        }
                        
                        Spacer()
                        
                        toolbarIconButton(
                            systemName: "arrow.clockwise",
                            accessibilityLabel: .webviewRefresh,
                            action: { webPage.reload() }
                        )
                    }
                }
            }
            .toolbarBackground(.regularMaterial, for: .navigationBar)
            .toolbarRole(.browser)
            .tint(toolbarIconColor)
            .overlay {
                if webPage.hasLoadError {
                    Rectangle()
                        .fill(.theme.background.content)
                        .overlay(alignment: .bottom) {
                            retryBanner
                        }
                }
            }
            .onAppear {
                webPage.jsBridgeHandler?.onOpenWeb = { url in
                    openWebURL = url
                }
            }
            .sheet(item: $openWebURL) { url in
                WrappedWebView(url: url)
            }
    }
    
    private var displayTitle: String {
        let title = webPage.title.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !title.isEmpty else { return "" }
        if let url = webPage.url {
            if title == url.absoluteString || title == url.host() {
                return ""
            }
        }
        return title
    }
    
    private var toolbarIconColor: Color {
        colorTheme.iconColor.iconDefault.colorValue
    }
    
    private var toolbarIconDisabledColor: Color {
        colorTheme.iconColor.iconDisabled.colorValue
    }
    
    @ViewBuilder
    private func toolbarIconButton(
        systemName: String,
        enabled: Bool = true,
        accessibilityLabel: LocalizedStringResource,
        action: @escaping () -> Void
    ) -> some View {
        let color = enabled ? toolbarIconColor : toolbarIconDisabledColor
        Button(action: action) {
            Image(systemName: systemName)
                .foregroundStyle(color)
        }
        .tint(color)
        .disabled(!enabled)
        .accessibilityLabel(Text(accessibilityLabel))
    }
    
    @ViewBuilder
    private var retryBanner: some View {
        MessageSnackbar(
            item: .init(
                message: String(localized: .webviewLoadFailed),
                icon: nil,
                duration: .interactive,
                actions: [
                    .button(title: String(localized: .webviewRetry)) {
                        webPage.retryFailedLoad()
                    }
                ]
            )
        )
        .padding(.bottom, .space.small)
        .accessibilityIdentifier("webViewRetryBanner")
    }
}

extension View {
    @ViewBuilder
    public func webViewToolbarVisibility(_ visibility: MRTWebView.ToolbarVisibility, for bars: MRTWebView.ToolbarPlacement...) -> some View {
        switch visibility {
        case .automic:
            self
        case .hidden:
            self.environment(
                \.visibleWebViewToolbarItems,
                 MRTWebView.ToolbarPlacement.all.subtracting(
                    MRTWebView.ToolbarPlacement(
                        rawValue: bars.map(\.rawValue).reduce(0, +)
                    )
                 )
            )
        }
    }
}

extension MRTWebView {
    public enum ToolbarVisibility {
        case automic
        case hidden
    }
    
    public struct ToolbarPlacement: Equatable, Hashable, Sendable, OptionSet {
        public let rawValue: Int
        
        public init(rawValue: Int) {
            self.rawValue = rawValue
        }
        
        public static let title = ToolbarPlacement(rawValue: 1)
        public static let navigation = ToolbarPlacement(rawValue: 1 << 1)
        public static let topBarTrailing = ToolbarPlacement(rawValue: 1 << 2)
        public static let bottomBar = ToolbarPlacement(rawValue: 1 << 3)
        
        public static let all: MRTWebView.ToolbarPlacement = ToolbarPlacement(rawValue: 0b1111)
    }
}

extension EnvironmentValues {
    @Entry var visibleWebViewToolbarItems = MRTWebView.ToolbarPlacement.all
}

extension MRTWebView {
    fileprivate struct WebRepresentable: UIViewRepresentable {
        typealias Coordinator = WebPage
        
        let webPage: WebPage
        
        func makeUIView(context: Context) -> WKWebView {
            webPage.forceLayout()
            
            (webPage.navigationDecider as? WebPage.DefaultNavigationDecider)?
                .updateDeciders(context.environment.webViewNavigationDecidings)
            webPage.registerOpeningDeepLink(context.environment.openURL)
            
            return webPage.webView
        }
        
        func updateUIView(_ uiView: WKWebView, context: Context) {
            (webPage.navigationDecider as? WebPage.DefaultNavigationDecider)?
                .updateDeciders(context.environment.webViewNavigationDecidings)
            if webPage.contentHeight == 0 {
                webPage.forceLayout()
            }
        }
        
        func makeCoordinator() -> MRTWebView.WebPage {
            webPage
        }
    }
    
    @MainActor
    @Observable
    public final class WebPage: NSObject {
        public enum NavigationError : Error {
            case failedProvisionalNavigation(any Error)
            case pageClosed
            case webContentProcessTerminated
            case invalidURL
        }
        
        public struct FrameInfo: Sendable {
            public let isMainFrame: Bool
            /// `nil` when WebKit does not provide a frame request at runtime.
            public let request: URLRequest?
            public let securityOrigin: WKSecurityOrigin
            
            init(isMainFrame: Bool, request: URLRequest, securityOrigin: WKSecurityOrigin) {
                self.isMainFrame = isMainFrame
                self.request = request
                self.securityOrigin = securityOrigin
            }
            
            init(wkFrameInfo: WKFrameInfo) {
                self.isMainFrame = wkFrameInfo.isMainFrame
                self.request = wkFrameInfo.safeRequest
                self.securityOrigin = wkFrameInfo.securityOrigin
            }
        }
        
        public struct BackForwardList : Equatable, Sendable {
            public struct Item : Equatable, Identifiable, Sendable {
                public var id: Int { wkItem.hash }
                public var title: String? { wkItem.title }
                public var url: URL { wkItem.url }
                public var initialURL: URL { wkItem.initialURL }
                
                let wkItem: WKBackForwardListItem
            }
            
            public internal(set) var backList: [Item] = []
            public internal(set) var currentItem: Item? = nil
            public internal(set) var forwardList: [Item] = []
            
            init() { }
            
            init(wkBackForwardList: WKBackForwardList) {
                backList = wkBackForwardList.backList.map(Item.init(wkItem:))
                currentItem = wkBackForwardList.currentItem.map(Item.init(wkItem:))
                forwardList = wkBackForwardList.forwardList.map(Item.init(wkItem:))
            }
        }
        
        /// Port to WKNavigationAction
        public struct NavigationAction: Sendable {
            public let source: FrameInfo
            public let target: FrameInfo?
            public let type: WKNavigationType
            public let request: URLRequest
        }
        
        public enum NavigationEvent: Hashable, Sendable {
            case startedProvisionalNavigation
            case receivedServerRedirect
            case committed
            case finished
        }
        
        /// Port to WKWebpagePreferences
        public struct NavigationPreferences: Sendable {
            
        }
        
        public enum NavigationActionPolicy {
            case cancel
            case allow
            case download
        }
        
        public protocol NavigationDeciding: Hashable, Identifiable, Sendable {
            func intercept(request: URLRequest, in webPage: MRTWebView.WebPage) async -> URLRequest?
            
            mutating func decidePolicy(for action: WebPage.NavigationAction, preferences: inout WebPage.NavigationPreferences) async -> WKNavigationActionPolicy?
        }
        
        @ObservationIgnored var navigations: [WKNavigation: AsyncThrowingStream<NavigationEvent, any Error>.Continuation] = [:]
        @ObservationIgnored var navigationDecider: any WebPage.NavigationDeciding
        @ObservationIgnored let webView: WKWebView = WKWebView()
        @ObservationIgnored private var lastRequestedURL: URL?
        
        public internal(set) var url: URL? = nil
        public internal(set) var title: String = ""
        public internal(set) var estimatedProgress: Double = 0
        public internal(set) var contentHeight: CGFloat = 0
        public internal(set) var backForwardList: BackForwardList = BackForwardList()
        public internal(set) var jsBridgeHandler: JSBridgeHandler?
        public internal(set) var hasLoadError: Bool = false
        
        public init(tracker: AnalyticsProvider?) {
            self.navigationDecider = DefaultNavigationDecider()
            super.init()
            
            webView.navigationDelegate = self
            webView.uiDelegate = self
#if DEBUG
            webView.isInspectable = true
#endif
            observe()
            setupBridge(tracker)
        }
        
        @discardableResult
        final public func load(_ url: URL?) -> AsyncThrowingStream<WebPage.NavigationEvent, any Error> {
            guard let url else {
                return AsyncThrowingStream<NavigationEvent, any Error> { continuation in
                    continuation.finish(throwing: NavigationError.invalidURL)
                }
            }
            return load(request: URLRequest(url: url))
        }
        
        @discardableResult
        final public func load(request: URLRequest) -> AsyncThrowingStream<WebPage.NavigationEvent, any Error> {
            lastRequestedURL = request.url
            return AsyncThrowingStream<NavigationEvent, any Error> { [weak self, webView, navigationDecider] continuation in
                guard let strongSelf = self else {
                    continuation.finish()
                    return
                }
                
                Task {
                    if let request = await navigationDecider.intercept(request: request, in: strongSelf) {
                        guard let navigation = webView.load(request) else {
                            continuation.finish(throwing: NavigationError.webContentProcessTerminated)
                            return
                        }
                        self?.navigations[navigation] = continuation
                    } else {
                        continuation.finish()
                    }
                }
            }
        }
        
        public func load(_ item: BackForwardList.Item) -> some AsyncSequence<WebPage.NavigationEvent, any Error> {
            guard let navigation = webView.go(to: item.wkItem) else {
                return AsyncThrowingStream<NavigationEvent, any Error> { continuation in
                    continuation.finish(throwing: NavigationError.invalidURL)
                }
            }
            return AsyncThrowingStream<NavigationEvent, any Error> { [weak self] continuation in
                self?.navigations[navigation] = continuation
            }
        }
        
        @discardableResult
        public func reload(fromOrigin: Bool = false) -> some AsyncSequence<WebPage.NavigationEvent, any Error> {
            let navigation = fromOrigin ? webView.reloadFromOrigin() : webView.reload()
            
            guard let navigation else {
                return AsyncThrowingStream<NavigationEvent, any Error> { continuation in
                    continuation.finish(throwing: NavigationError.webContentProcessTerminated)
                }
            }
            return AsyncThrowingStream<NavigationEvent, any Error> { [weak self] continuation in
                self?.navigations[navigation] = continuation
            }
        }
        
        public func retryFailedLoad() {
            hasLoadError = false
            if let currentURL = webView.url ?? lastRequestedURL ?? url {
                load(currentURL)
            } else {
                reload()
            }
        }
        
        public func markLoadFailed() {
            hasLoadError = true
        }
        
        func recordLoadFailure(_ error: any Error) {
            guard Self.shouldPresentLoadError(error) else { return }
            hasLoadError = true
        }
        
        static func shouldPresentLoadError(_ error: any Error) -> Bool {
            let nsError = error as NSError
            if nsError.domain == NSURLErrorDomain && nsError.code == NSURLErrorCancelled {
                return false
            }
            if nsError.domain == NSURLErrorDomain && nsError.code == NSURLErrorUnsupportedURL {
                return false
            }
            if nsError.domain == "WebKitErrorDomain" && (nsError.code == 101 || nsError.code == 102) {
                return false
            }
            return true
        }
        
        static func shouldOpenExternally(_ url: URL) -> Bool {
            guard let scheme = url.scheme?.lowercased() else { return false }
            switch scheme {
            case "http", "https", "about", "blob", "data", "javascript", "file":
                return false
            default:
                return true
            }
        }
        
        func cleanup() {
            for continuation in navigations.values {
                continuation.finish(throwing: NavigationError.pageClosed)
            }
            
            navigations = [:]
            
            url = nil
            title = ""
            estimatedProgress = 0
            contentHeight = 0
            backForwardList = BackForwardList()
            hasLoadError = false
            lastRequestedURL = nil
        }
        
        func observe() {
            webView.addObserver(self, forKeyPath: KVOKey.estimatedProgress, options: [.initial, .new], context: nil)
            webView.addObserver(self, forKeyPath: KVOKey.title, options: [.initial, .new], context: nil)
            webView.addObserver(self, forKeyPath: KVOKey.url, options: [.initial, .new], context: nil)
            webView.scrollView.addObserver(self, forKeyPath: KVOKey.contentSize, options: [.initial, .new], context: nil)
        }
        
        func setupBridge(_ tracker: AnalyticsProvider?) {
            guard jsBridgeHandler == nil else { return }
            
            jsBridgeHandler = .init(webView: webView, tracker: tracker)
        }
        
        func registerOpeningDeepLink(_ openURLAction: OpenURLAction) {
            jsBridgeHandler?.registerHandler("openDeepLink") { params, _ in
                if let linkPath: String = params["path"] as? String,
                   let url = URL(string: linkPath), UIApplication.shared.canOpenURL(url) {
                    openURLAction(url)
                }
            }
        }
        
        nonisolated func removeObservation() {
            webView.removeObserver(self, forKeyPath: KVOKey.estimatedProgress)
            webView.removeObserver(self, forKeyPath: KVOKey.title)
            webView.removeObserver(self, forKeyPath: KVOKey.url)
            webView.scrollView.removeObserver(self, forKeyPath: KVOKey.contentSize)
        }
        
        @objc public override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
            nonisolated(unsafe) let newValue: Any? = change?[NSKeyValueChangeKey.newKey]
            Task { @MainActor in
                switch keyPath {
                case KVOKey.estimatedProgress:
                    self.estimatedProgress = (newValue as? Double) ?? 0
                case KVOKey.title:
                    self.title = (newValue as? String) ?? ""
                case KVOKey.url:
                    self.url = (newValue as? URL)
                case KVOKey.contentSize:
                    if let size = newValue as? CGSize {
                        self.contentHeight = size.height
                    } else if let sizeValue = newValue as? NSValue {
                        self.contentHeight = sizeValue.cgSizeValue.height
                    }
                default: break
                }
            }
        }
        
        @MainActor
        public func forceLayout() {
            webView.setNeedsLayout()
            webView.layoutIfNeeded()
            webView.scrollView.layoutIfNeeded()
            updateContentHeight()
        }
        
        @MainActor
        func updateContentHeight() {
            let height = webView.scrollView.contentSize.height
            if height > 0 {
                contentHeight = height
            }
        }

        /// Scrolls to a URL `#fragment` after SPA hydration, compensating for sticky site headers.
        @MainActor
        public func scrollToFragment(
            _ fragment: String,
            stickyHeaderOffset: CGFloat = 120,
            completion: ((Bool) -> Void)? = nil
        ) {
            let fragmentLiteral = Self.javaScriptString(fragment)
            let offset = Int(stickyHeaderOffset)
            let script = """
            (function() {
                var id = \(fragmentLiteral);
                var el = document.getElementById(id);
                if (!el) {
                    el = document.querySelector('a[id="' + id + '"]');
                }
                if (!el) { return false; }
                var top = el.getBoundingClientRect().top + window.pageYOffset - \(offset);
                window.scrollTo({ top: Math.max(0, top), left: 0, behavior: 'auto' });
                return true;
            })();
            """
            webView.evaluateJavaScript(script) { result, _ in
                let success = result as? Bool == true
                completion?(success)
            }
        }

        /// Retries fragment scrolling to handle deferred layout on AEM/Next.js pages.
        @MainActor
        public func scheduleScrollToFragment(_ fragment: String, stickyHeaderOffset: CGFloat = 120) {
            scrollToFragment(fragment, stickyHeaderOffset: stickyHeaderOffset)
        }

        private static func javaScriptString(_ value: String) -> String {
            guard let data = try? JSONEncoder().encode(value),
                  let encoded = String(data: data, encoding: .utf8) else {
                return "\"\""
            }
            return encoded
        }
                
        deinit {
            removeObservation()
        }
    }
}

extension MRTWebView.WebPage.NavigationDeciding {
    public func decidePolicy(for action: CommonUI.MRTWebView.WebPage.NavigationAction, preferences: inout CommonUI.MRTWebView.WebPage.NavigationPreferences) async -> WKNavigationActionPolicy? {
        return .allow
    }
}

extension MRTWebView.WebPage {
    final class DefaultNavigationDecider: NSObject, NavigationDeciding, Sendable {
        let deciders = Mutex<[any NavigationDeciding]>([])
        
        override init() {
            
        }
        
        func updateDeciders(_ deciders: [any NavigationDeciding]) {
            self.deciders.withLock { $0 = deciders }
        }
        
        func intercept(request: URLRequest, in webPage: MRTWebView.WebPage) async -> URLRequest? {
            let drs = self.deciders.withLock(\.self)
            for deciding in drs {
                if let req = await deciding.intercept(request: request, in: webPage) {
                    return req
                }
                if await webPage.hasLoadError {
                    return nil
                }
            }
            return request
        }
        
        func decidePolicy(for action: CommonUI.MRTWebView.WebPage.NavigationAction, preferences: inout CommonUI.MRTWebView.WebPage.NavigationPreferences) async -> WKNavigationActionPolicy? {
            let drs = self.deciders.withLock(\.self)
            for dr in drs {
                if let policy = await dr.decidePolicy(for: action, preferences: &preferences) {
                    return policy
                }
            }
            return .allow
        }
    }
}

extension MRTWebView.WebPage {
    enum KVOKey {
        static let estimatedProgress = "estimatedProgress"
        static let title = "title"
        static let url = "URL"
        static let contentSize = "contentSize"
    }
}

extension MRTWebView.WebPage: WKNavigationDelegate {
    public func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction) async -> WKNavigationActionPolicy {
        if let url = navigationAction.safeRequest?.url, Self.shouldOpenExternally(url) {
            UIApplication.shared.open(url, options: [:], completionHandler: nil)
            return .cancel
        }
        var preferences = NavigationPreferences() /// webView.configuration.defaultWebpagePreferences
        guard let navigationRequest = navigationAction.safeRequest else {
            return .allow
        }
        let action = NavigationAction(
            source: FrameInfo(wkFrameInfo: navigationAction.sourceFrame),
            target: navigationAction.targetFrame.map(FrameInfo.init(wkFrameInfo:)),
            type: navigationAction.navigationType,
            request: navigationRequest
        )
        return await navigationDecider.decidePolicy(for: action, preferences: &preferences) ?? .allow
    }
    
    public func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        hasLoadError = false
        navigations[navigation]?.yield(.startedProvisionalNavigation)
        
        self.backForwardList = BackForwardList(wkBackForwardList: webView.backForwardList)
    }
    
    public func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: any Error) {
        recordLoadFailure(error)
        navigations[navigation]?.finish(throwing: NavigationError.failedProvisionalNavigation(error))
        navigations[navigation] = nil
    }

    public func webView(_ webView: WKWebView, didReceiveServerRedirectForProvisionalNavigation navigation: WKNavigation!) {
        navigations[navigation]?.yield(.receivedServerRedirect)
    }

    public func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) {
        navigations[navigation]?.yield(.committed)
        backForwardList = BackForwardList(wkBackForwardList: webView.backForwardList)
    }

    public func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        self.contentHeight = webView.scrollView.contentSize.height
        navigations[navigation]?.yield(.finished)
        navigations[navigation]?.finish()
        navigations[navigation] = nil
    }
    
    public func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: any Error) {
        recordLoadFailure(error)
        navigations[navigation]?.finish(throwing: error)
        navigations[navigation] = nil
    }
}

extension MRTWebView.WebPage: WKUIDelegate {
    public func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration, for navigationAction: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        if let url = navigationAction.safeRequest?.url {
            if Self.shouldOpenExternally(url) {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
            } else {
                webView.load(URLRequest(url: url))
            }
        }
        return nil
    }
}
