//
//  WebContentView.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/5.
//

import Foundation
import SwiftUI
import CommonUI
import Common

struct WebContent: DiscoverContent {
    
    let type: ContentType = .web
    var title: String
    var url: URL
    let contentId: String?
    let pageName: String?
}

struct WebContentView: View {
    private enum LoadState: Equatable {
        case loading
        case success
        case failure
    }
    
    @Environment(\.loyaltyContentMinHeight) private var contentMinHeight
    @State private var webPage: MRTWebView.WebPage
    @State private var loadState: LoadState = .loading
    
    let url: URL
    let isActive: Bool
    
    init(url: URL, isActive: Bool, tracker: AnalyticsProvider?) {
        self.url = url
        self.isActive = isActive
        _webPage = State(initialValue: MRTWebView.WebPage(tracker: tracker))
    }
    
    var body: some View {
        Group {
            switch loadState {
            case .loading:
                loadingView
                    .frame(minHeight: contentMinHeight)
            case .success:
                MRTWebView(webpage: webPage)
                    .frame(
                        minHeight: contentMinHeight,
                        idealHeight: max(webPage.contentHeight, contentMinHeight)
                    )
                    .fixedSize(horizontal: false, vertical: true)
            case .failure:
                retryView
                    .frame(minHeight: contentMinHeight)
            }
        }
        .oneTimeTask {
            await loadContent()
        }
        .task(id: isActive) {
            guard isActive, loadState == .success else { return }
            await MainActor.run {
                webPage.forceLayout()
            }
        }
        .onChange(of: loadState) { _, newValue in
            guard isActive, newValue == .success else { return }
            webPage.forceLayout()
        }
    }
    
    @ViewBuilder
    private var loadingView: some View {
        SkeletonImage()
            .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
    
    @ViewBuilder
    private var retryView: some View {
        VStack(spacing: .space.demiXLarge) {
            Text(.Discover.retryTips)
                .textStyle(.bodyMedium)
                .font(Font.marriott(name: .swiss721BT_Medium, size: 16))
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
            
            SecondaryButton(.Discover.retryActionTitle, type: .small) {
                Task { await loadContent() }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(.theme.background.base)
    }
    
    private func loadContent() async {
        loadState = .loading
        do {
            for try await event in webPage.load(url) {
                if case .finished = event {
                    loadState = .success
                }
            }
            if loadState == .loading {
                loadState = .success
            }
            if isActive {
                webPage.forceLayout()
            }
        } catch {
            loadState = .failure
        }
    }
}

#Preview {
    WebContentView(
        url: URL(string: "https://www.marriott.com.cn/")!,
        isActive: true,
        tracker: nil
    )
}
