//
//  DiscoverScreen.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/11.
//  

import SwiftUI
import Common
import CommonUI
import SafariServices
import UXL

@MainActor
struct DiscoverScreen: View {
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.analytics) var tracker
    @State var webURL: URL?
    
    @State private var tabScrolled: [DiscoverTab: Bool] = [:]
    @State private var resetTabIconTask: Task<Void, Never>?
    private var showAlternateIcon: Bool {
        tabScrolled[discoverModule.discoverTab] ?? false
    }
    
    private var showsSignedOutSnackbar: Bool {
        if case .signedOut = authEnvironment.guestDataState {
            true
        } else {
            false
        }
    }
    
    var body: some View {
        @Bindable var bindableDiscoverModule = discoverModule
        
        TabView(selection: $bindableDiscoverModule.discoverTab) {
            Group {
                InspirationView()
                    .tag(DiscoverTab.inspiration)
                    .safeAreaPadding(.horizontal, .space.large)

                LoyaltyView()
                    .tag(DiscoverTab.loyalty)
                    .frame(maxWidth: .infinity)

                BrandsView()
                    .tag(DiscoverTab.brands)
                    .safeAreaPadding(.horizontal, .space.large)
            }
            .scrollIndicators(.never)
        }
        .tabViewStyle(.page(indexDisplayMode: .never))
        .background {
            Rectangle()
                .foregroundStyle(.theme.background.base)
                .ignoresSafeArea(edges: [.horizontal])
        }
        .background(.theme.background.header)
        .safeAreaInset(edge: .top, alignment: .leading, spacing: 0) {
            tabsSelectionView($bindableDiscoverModule.discoverTab)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(.theme.background.header)
                .safeAreaPadding(.horizontal, .space.xLarge)
        }
        .animation(.bouncy(duration: 0.25), value: discoverModule.discoverTab)
        .environment(\.openURL, OpenURLAction { url in
            switch url.scheme {
            case "https", "http":
                webURL = url
                return .handled
            default: return .systemAction
            }
        })
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
        .overlay(alignment: .bottom) {
            if showsSignedOutSnackbar {
                signedOutSnackbar
                    .padding(.bottom, .space.large)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .environment(\.trackScrollOffset) { offset in
            let scrolled = offset > 1
            let tab = discoverModule.discoverTab
            
            if scrolled {
                if resetTabIconTask != nil {
                    resetTabIconTask?.cancel()
                    resetTabIconTask = nil
                }
                
                if tabScrolled[tab] != true {
                    tabScrolled[tab] = true
                }
            } else {
                if tabScrolled[tab] == true, resetTabIconTask == nil {
                    resetTabIconTask = Task { @MainActor in
                        defer { resetTabIconTask = nil }
                        try? await Task.sleep(for: .seconds(0.3))
                        guard !Task.isCancelled else { return }
                        tabScrolled[tab] = false
                    }
                }
            }
        }
        .bonvoyTabAlternateIcon(enabled: showAlternateIcon)
    }
    
    @ViewBuilder
    func tabsSelectionView(_ selection: Binding<DiscoverTab>) -> some View {
        MarriottPickerView(selection: selection) {
            SegmentView(
                type: .styled(icon: Image("icon_tab_inspiration", bundle: .module),
                              text: .Discover.inspirationTab)
            )
            .disabled(selection.wrappedValue != .inspiration)
            .tag(DiscoverTab.inspiration)

            SegmentView(
                type: .styled(icon: Image("icon_tab_loyalty", bundle: .module),
                              text: .Discover.loyaltyTab)
            )
            .disabled(selection.wrappedValue != .loyalty)
            .tag(DiscoverTab.loyalty)
            
            SegmentView(
                type: .styled(icon: Image("icon_tab_brands", bundle: .module),
                              text: .Discover.brandsTab)
            )
            .disabled(selection.wrappedValue != .brands)
            .tag(DiscoverTab.brands)
        }
        .textStyle(.subtitleMedium)
        .marriottPickerStyle(.segmented())
    }
    
    var signedOutSnackbar: some View {
        MessageSnackbar(
            item: .init(
                message: LocalizedStringResource.Discover.signedOutSnackbarMessage.toString(),
                icon: .system(type: .account),
                duration: .interactive,
                actions: [
                    .button(title: LocalizedStringResource.Discover.signedOutSnackbarLoginCTA.toString(), action: {
                        tracker.track(event: DiscoverAnalytics.SignedOutToast.loginCTA)
                        authEnvironment.launchSignIn()
                    }),
                    .button(title: LocalizedStringResource.Discover.signedOutSnackbarJoinCTA.toString(), action: {
                        tracker.track(event: DiscoverAnalytics.SignedOutToast.joinCTA)
                        authEnvironment.launchEnrollment()
                    })
                ],
                layout: .promotion
            )
        )
    }
}

public enum DiscoverTab: String, Hashable {
    case inspiration = "ins"
    case loyalty = "loy"
    case brands = "br"
}

extension EnvironmentValues {
    @Entry var trackScrollOffset: (CGFloat) -> Void = { _ in }
}

#Preview(traits: .discover) {
    DiscoverScreen()
}
