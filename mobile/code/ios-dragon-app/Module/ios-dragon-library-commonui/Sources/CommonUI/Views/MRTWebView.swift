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

public struct MRTWebView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.visibleWebViewToolbarItems) var visibleWebViewToolbarItems
    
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
                        Button(
                            action: {
                                dismiss()
                            },
                            label: {
                                Image(systemName: "xmark")
                                    .foregroundStyle(.theme.icon.default)
                            }
                        )
                    }
                }
                
                if visibleWebViewToolbarItems.contains(.title) {
                    ToolbarItemGroup(placement: .title) {
                        VStack(spacing: .space.small) {
                            var title: String {
                                if webPage.title.isEmpty {
                                    return webPage.url?.host() ?? ""
                                } else {
                                    return webPage.title
                                }
                            }
                            
                            Text(title)
                            if 0.01 < webPage.estimatedProgress, webPage.estimatedProgress <= 0.99 {
                                ProgressView(value: webPage.estimatedProgress)
                                    .progressViewStyle(.linear)
                                    .frame(width: 100)
                            }
                        }
                    }
                }
                
                
                if visibleWebViewToolbarItems.contains(.topBarTrailing) {
                    ToolbarItemGroup(placement: .topBarTrailing) {
                        Button(
                            action: {
                                webPage.reload()
                            },
                            label: {
                                Image(systemName: "arrow.clockwise")
                            }
                        )
                    }
                }
                
                if visibleWebViewToolbarItems.contains(.bottomBar) {
                    ToolbarItemGroup(placement: .bottomBar) {
                        Group {
                            Button(
                                action: {
                                    guard let last = webPage.backForwardList.backList.last else { return }
                                    webPage.load(last)
                                },
                                label: {
                                    Image(systemName: "chevron.left")
                                }
                            )
                            .disabled(webPage.backForwardList.backList.isEmpty)
                            Spacer()
                        }
                    }
                }
            }
            .toolbarBackground(.regularMaterial, for: .navigationBar)
            .toolbarRole(.browser)
            .onAppear {
                webPage.jsBridgeHandler?.onOpenWeb = { url in
                    openWebURL = url
                }
            }
            .sheet(item: $openWebURL) { url in
                WrappedWebView(url: url)
            }
    }
}

extension View {
    @ViewBuilder
    public func webViewToolbarVisibility(_ visibility: MRTWebView.ToolbarVisibility, for bars: MRTWebView.ToolbarPlacement...) -> some View {
        switch visibility {
        case .automic:
            self
        case .hidden:
            self.environment(\.visibleWebViewToolbarItems, MRTWebView.ToolbarPlacement.all.subtracting(Set(bars)))
        }
    }
}

extension MRTWebView {
    public enum ToolbarVisibility {
        case automic
        case hidden
    }
    
    public struct ToolbarPlacement: Equatable, Hashable, Sendable {
        let rawValue: Int
        
        init(rawValue: Int) {
            self.rawValue = rawValue
        }
        
        public static let title = ToolbarPlacement(rawValue: 1)
        public static let navigation = ToolbarPlacement(rawValue: 1 << 1)
        public static let topBarTrailing = ToolbarPlacement(rawValue: 1 << 2)
        public static let bottomBar = ToolbarPlacement(rawValue: 1 << 3)
        
        public static let all: Set<MRTWebView.ToolbarPlacement> = Set([
            .title, .navigation, .topBarTrailing, .bottomBar
        ])
    }
}

extension EnvironmentValues {
    @Entry var visibleWebViewToolbarItems = Set(MRTWebView.ToolbarPlacement.all)
}

extension MRTWebView {
    fileprivate struct WebRepresentable: UIViewRepresentable {
        typealias Coordinator = WebPage
        
        let webPage: WebPage
        
        func makeUIView(context: Context) -> WKWebView {
            webPage.forceLayout()
            return webPage.webView
        }
        
        func updateUIView(_ uiView: WKWebView, context: Context) {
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
        
        public protocol NavigationDeciding {
            @MainActor
            mutating func decidePolicy(
                for action: WebPage.NavigationAction,
                preferences: inout WebPage.NavigationPreferences
            ) async -> WKNavigationActionPolicy
        }
        
        @ObservationIgnored var navigations: [WKNavigation: AsyncThrowingStream<NavigationEvent, any Error>.Continuation] = [:]
        @ObservationIgnored var navigationDecider: any WebPage.NavigationDeciding
        @ObservationIgnored let webView: WKWebView = WKWebView()
        
        public internal(set) var url: URL? = nil
        public internal(set) var title: String = ""
        public internal(set) var estimatedProgress: Double = 0
        public internal(set) var contentHeight: CGFloat = 0
        public internal(set) var backForwardList: BackForwardList = BackForwardList()
        public internal(set) var jsBridgeHandler: JSBridgeHandler?
        
        public init(navigationDecider: some WebPage.NavigationDeciding, tracker: AnalyticsProvider?) {
            self.navigationDecider = navigationDecider
            super.init()
            
            webView.navigationDelegate = self
            webView.uiDelegate = self
#if DEBUG
            webView.isInspectable = true
#endif
            observe()
            setupBridge(tracker)
        }
        
        public convenience init(tracker: AnalyticsProvider?) {
            self.init(navigationDecider: DefaultNavigationDeciding(), tracker: tracker)
        }
        
        @discardableResult
        final public func load(_ url: URL?) -> some AsyncSequence<WebPage.NavigationEvent, any Error> {
            guard let url else {
                return AsyncThrowingStream<NavigationEvent, any Error> { continuation in
                    continuation.finish(throwing: NavigationError.invalidURL)
                }
            }
            
            let request = URLRequest(url: url)
            guard let navigation = webView.load(request) else {
                return AsyncThrowingStream<NavigationEvent, any Error> { continuation in
                    continuation.finish(throwing: NavigationError.webContentProcessTerminated)
                }
            }
            
            return AsyncThrowingStream<NavigationEvent, any Error> { [weak self] continuation in
                self?.navigations[navigation] = continuation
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
        }
        
        func observe() {
            webView.addObserver(self, forKeyPath: KVOKey.estimatedProgress, options: [.initial, .new], context: nil)
            webView.addObserver(self, forKeyPath: KVOKey.title, options: [.initial, .new], context: nil)
            webView.addObserver(self, forKeyPath: KVOKey.url, options: [.initial, .new], context: nil)
            webView.scrollView.addObserver(self, forKeyPath: KVOKey.contentSize, options: [.initial, .new], context: nil)
        }
        
        func setupBridge(_ tracker: AnalyticsProvider?) {
            jsBridgeHandler = .init(webView: webView, tracker: tracker)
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
        
        deinit {
            removeObservation()
        }
    }
}

extension MRTWebView.WebPage {
    struct DefaultNavigationDeciding: NavigationDeciding {
        func decidePolicy(for action: MRTWebView.WebPage.NavigationAction, preferences: inout MRTWebView.WebPage.NavigationPreferences) async -> WKNavigationActionPolicy {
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
        return await navigationDecider.decidePolicy(for: action, preferences: &preferences)
    }
    
    public func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        navigations[navigation]?.yield(.startedProvisionalNavigation)
        
        self.backForwardList = BackForwardList(wkBackForwardList: webView.backForwardList)
    }
    
    public func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: any Error) {
        navigations[navigation]?.finish(throwing: NavigationError.failedProvisionalNavigation(error))
        navigations[navigation] = nil
    }

    public func webView(_ webView: WKWebView, didReceiveServerRedirectForProvisionalNavigation navigation: WKNavigation!) {
        navigations[navigation]?.yield(.receivedServerRedirect)
    }

    public func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) {
        navigations[navigation]?.yield(.committed)
    }

    public func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        self.contentHeight = webView.scrollView.contentSize.height
        navigations[navigation]?.yield(.finished)
        navigations[navigation]?.finish()
        navigations[navigation] = nil
    }
    
    public func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: any Error) {
        navigations[navigation]?.finish(throwing: error)
        navigations[navigation] = nil
    }
}

extension MRTWebView.WebPage: WKUIDelegate {
    public func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration, for navigationAction: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        if let url = navigationAction.safeRequest?.url {
            webView.load(URLRequest(url: url))
        }
        return nil
    }
}
