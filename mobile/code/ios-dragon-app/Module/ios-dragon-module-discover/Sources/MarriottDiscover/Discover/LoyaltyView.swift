//
//  LoyaltyView.swift
//  MarriottDiscover
//
//  Created by layne on 2026/3/31.
//

import SwiftUI
import CommonUI
import CommonData
import Common
import UXL

struct LoyaltyView: View {
    
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.featureFlags) var featureFlags
    @Environment(\.discoverModule.mainContentCoordinator.loyaltyViewModel) var viewModel
    @Environment(SharedEnvironment.self) var sharedEnvironment
    @Environment(\.trackScrollOffset) var trackScrollOffset
    @Environment(\.tabReselectionPublisher) var tabReselectionPublisher
    
    enum Constants {
        static let heroBannerHeight: CGFloat = 300 + contentContainerTabHeight / 2
        static let contentContainerTabHeight: CGFloat = 52
        static let contentContainerCornerRadius: CGFloat = 32
        
        static let stickyHeaderHeight: CGFloat = 52
        static let stickyHeaderTitleHeight: CGFloat = 32
        static let stickyVisibilityOffset: CGFloat = heroBannerHeight - contentContainerTabHeight
        static let animationDuration: Double = 0.25
        static let recoveryDelay: Double = 0.3
        static let scrollSectionThreshold: CGFloat = 3
        
        static let coordinateSpace: String = "LoyaltyView"
    }
    
    @State private var verticalOffset: Double = 0
    @State private var shouldShowStickyHeader: Bool = false
    
    private var tabBarVisibility: CGFloat {
        shouldShowStickyHeader ? 0 : 1
    }
    
    @State private var currentTabIndex: Int = 0
    @State private var stickySelectedIndex: Int = 0
    @State private var isProgrammaticScrolling: Bool = false

    private var currentTabContent: DiscoverContent? {
        viewModel.currentTabContent(currentTabIndex)
    }
    
    private var currentNativeContent: NativeContent? {
        currentTabContent as? NativeContent
    }

    private var stickyTitles: [String] {
        currentNativeContent?.sections.map(\.title) ?? []
    }
    
    @State private var scrollPosition = ScrollPosition(edge: .top)
    @State private var redeemId: String?
    
    var body: some View {
        GeometryReader { geo in
            loyaltyContent
                .environment(\.loyaltyContentMinHeight, max(0, geo.size.height - Constants.heroBannerHeight))
        }
    }
    
    @ViewBuilder
    private var loyaltyContent: some View {
        ZStack {
            if viewModel.isLoading {
                 LoyaltySkeletonView()
            } else {
                ScrollView {
                    VStack(spacing: 0) {
                        HeroBanner(
                            models: viewModel.heroModels,
                            autoScrollInterval: HeroBanner.Constants.autoScrollInterval,
                            currentTabIndex: $currentTabIndex,
                            tabBarVisibility: tabBarVisibility,
                            tabTitles: viewModel.tabTitles
                        )
                        ContentContainer(
                            model: viewModel.contentContainerModel,
                            currentTabIndex: $currentTabIndex
                        )
                        .environment(\.openBottomSheet, { id in
                            redeemId = id
                        })
                        .bottomSheet(redeemId: $redeemId, model: currentNativeContent?.bottomSheet)
                        .environment(\.trackedPageName, currentTabContent?.pageName ?? "")
                    }
                    .scrollTargetLayout()
                }
                .scrollPosition($scrollPosition, anchor: .top)
                .scrollTargetBehavior(NoSnapBehavior())
                .frame(maxWidth: .infinity, alignment: .top)
                .coordinateSpace(name: Constants.coordinateSpace)
                .onScrollGeometryChange(for: CGFloat.self, of: \.contentOffset.y) { _, newOffsetY in
                    verticalOffset = newOffsetY
                    guard !isProgrammaticScrolling else { return }
                    updateStickyHeaderStatus()
                }
                .onScrollOffsetChange(perform: trackScrollOffset)
                .onPreferenceChange(LoyaltySectionMinYPreferenceKey.self) { minYsByIndex in
                    guard !isProgrammaticScrolling else { return }
                    guard shouldShowStickyHeader, let currentNativeContent else { return }
                    let sectionCount = currentNativeContent.sections.count
                    guard sectionCount > 0 else { return }
                    let newIndex = min(
                        max(
                            0,
                            minYsByIndex
                                .compactMap { (index, minY) in
                                    minY <= Constants.scrollSectionThreshold + Constants.stickyHeaderHeight + .space.large ? index : nil
                                }
                                .max() ?? 0
                        ),
                        sectionCount - 1
                    )
                    if newIndex != stickySelectedIndex {
                        stickySelectedIndex = newIndex
                    }
                }
                .onChange(of: currentTabIndex) { _, _ in
                    isProgrammaticScrolling = false
                    stickySelectedIndex = 0
                    updateStickyHeaderStatus()
                }
                .onScrollPhaseChange { _, newPhase in
                    if isProgrammaticScrolling, !newPhase.isScrolling {
                        isProgrammaticScrolling = false
                    }
                }
                .overlay(alignment: .top) {
                    ContentContainer.StickyHeader(
                        titles: stickyTitles,
                        selectedIndex: $stickySelectedIndex,
                        onTapTitle: { index in
                            isProgrammaticScrolling = true
                            DispatchQueue.main.async {
                                withAnimation {
                                    if index == 0 {
                                        scrollPosition.scrollTo(y: Constants.stickyVisibilityOffset)
                                    } else {
                                        scrollPosition.scrollTo(id: Self.sectionID(index), anchor: .top)
                                    }
                                }
                            }
                        }
                    )
                    .opacity(shouldShowStickyHeader ? 1 : 0)
                }.task(id: discoverModule.loyaltyContentId) {
                    guard let targetId = discoverModule.loyaltyContentId else { return }
                    if !Task.isCancelled {
                        if let targetIndex = viewModel.contentContainerModel.contents.firstIndex { $0.contentId == targetId } {
                            if currentTabIndex != targetIndex {
                                currentTabIndex = targetIndex
                            }
                        }
                        discoverModule.loyaltyContentId = nil
                    }
                }
                .onReceive(tabReselectionPublisher) {
                    scrollToTop()
                }
            }
        }
        .task(id: ObjectIdentifier(viewModel)) {
            await viewModel.fetch(featureFlags.mRTDiscoverLoyaltySubTabCMS, sharedEnvironment.loyaltyInfo)
        }
        .trackViewAnalytics(for: .onAppear) {
            DiscoverAnalytics.Loyalty.screenViewed(pageName: nil)
        }
    }
    
    private func updateStickyHeaderStatus() {
        guard let currentTabContent else { return }
        let shouldShow = currentTabContent.type == .native && verticalOffset >= Constants.stickyVisibilityOffset
        guard shouldShow != shouldShowStickyHeader else { return }
        DispatchQueue.main.async {
            withAnimation(.smooth(duration: Constants.animationDuration)) {
                shouldShowStickyHeader = shouldShow
            }
        }
    }
    
    private func scrollToTop() {
        if discoverModule.discoverTab == .loyalty {
            withAnimation {
                scrollPosition.scrollTo(edge: .top)
            }
        }
    }
    
    static func sectionID(_ index: Int) -> String {
        "loyalty-section-\(index)"
    }
}

extension EnvironmentValues {
    @Entry var loyaltyContentMinHeight: CGFloat = 0
}

struct LoyaltySectionMinYPreferenceKey: PreferenceKey {
    static let defaultValue: [Int: CGFloat] = [:]
    static func reduce(value: inout [Int: CGFloat], nextValue: () -> [Int: CGFloat]) {
        value.merge(nextValue(), uniquingKeysWith: { $1 })
    }
}

struct NoSnapBehavior: ScrollTargetBehavior {
    func updateTarget(_ target: inout ScrollTarget, context: TargetContext) {}
}

#Preview(traits: .discover) {
    LoyaltyView()
        .environment(\.discoverModule.mainContentCoordinator.loyaltyViewModel, LoyaltyViewModel(service: MockCMSService()))
}
