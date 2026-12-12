//
//  BrandsView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/28.
//  

import SwiftUI
import CommonUI
import Common
import MBoxes

struct BrandsView: View {
    @Environment(\.scenePhase) var scenePhase
    @Environment(\.openURL) var openURL
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.discoverModule.mainContentCoordinator.brandsViewModel) var viewModel
    @Environment(\.analytics) var tracker
    @Environment(\.trackScrollOffset) var trackScrollOffset
    @Environment(\.tabReselectionPublisher) var tabReselectionPublisher
    @State private var scrollPosition = ScrollPosition(edge: .top)
    
    var body: some View {
        ZStack {
            if viewModel.isLoading {
                BrandsSkeletonView()
            } else {
                ScrollViewReader { proxy in
                    ScrollView(.vertical) {
                        if !viewModel.campaigns.isEmpty {
                            campaignsView()
                            Spacer(minLength: .space.xLarge)
                        }
                        exploreBrandsView()
                    }
                    .scrollPosition($scrollPosition, anchor: .top)
                    .onScrollOffsetChange(perform: trackScrollOffset)
                    .task(id: discoverModule.brandsScrollAnchor) {
                        if !Task.isCancelled, let anchor = discoverModule.brandsScrollAnchor?.viewID {
                            try? await Task.sleep(for: .seconds(0.25))
                            await scrollToId(proxy, id: anchor)
                            discoverModule.brandsScrollAnchor = nil
                        }
                    }
                    .onReceive(tabReselectionPublisher) {
                        scrollToTop()
                    }
                }
            }
        }
        .task {
            await viewModel.fetch()
        }.trackViewAnalytics(for: .onAppear) {
            DiscoverAnalytics.Brands.screenViewed
        }
    }
    
    @ViewBuilder
    func campaignsView() -> some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            Text(.Discover.brandCampign)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
            
            ScrollView(.horizontal) {
                LazyHStack(spacing: .space.large) {
                    ForEach(Array(viewModel.campaigns.enumerated()), id: \.offset) { (offset, campaign) in
                        DiscoverStandardLayeredCard(
                            title: campaign.headline?.localizedStringResource,
                            bodyText: campaign.body?.localizedStringResource,
                            backgroundImageURL: campaign.image
                        )
                        .frame(width: 311, height: 156)
                        .onTapGesture {
                            if let destination = campaign.destination {
                                openURL(destination)
                            }
                            
                            tracker.track(event: DiscoverAnalytics.Brands.merchandising(lane: Mbox.Name.CNAPP_Discover_Brand_iOS.rawValue,
                                                                                        tracking: campaign.tracking,
                                                                                        position: offset + 1,
                                                                                        type: .click))
                        }.trackViewAnalytics(for: .onAppear) {
                            DiscoverAnalytics.Brands.merchandising(lane: Mbox.Name.CNAPP_Discover_Brand_iOS.rawValue,
                                                                   tracking: campaign.tracking,
                                                                   position: offset + 1,
                                                                   type: .load)
                        }
                    }
                }
                .scrollTargetLayout()
            }
            .scrollTargetBehavior(.viewAligned)
            .scrollIndicators(.never)
            .scrollClipDisabled()
        }
        .safeAreaPadding(.top, .space.large)
    }
    
    @ViewBuilder
    func exploreBrandsView() -> some View {
        LazyVStack(spacing: .space.large) {
            exploreBrandsHeaderView()
                .padding(.bottom, with: .spaceLarge)
            ForEach(Array(viewModel.brandsSections.enumerated()), id: \.offset) { (index, section) in
                brandsSectionView(section)
                    .id(section.tier)
            }
        }
    }
    
    @ViewBuilder
    func brandsSectionView(_ brandsSection: BrandsViewModel.BrandsSection) -> some View {
        LocationAuthReaderView { proxy in
            BrandsCarouselView(brands: brandsSection.brands)
                .id(brandsSection.tier)
                .ignoresSafeArea(edges: .horizontal)
                .safeAreaInset(edge: .top) {
                    LabeledContent(
                        content: {
                            TertiaryButton(
                                .Discover.seachNearHotel(String(localized: brandsSection.tier.localizedName)),
                                type: .rightIcon(icon: .system(type: .arrow_forward)),
                                action: {
                                    Task {
                                        _ = try await proxy.requestPermission()
                                        URL(string: "marriottcn://mobile?fid=sr&mb=\(brandsSection.brandCodes.joined(separator: ","))")
                                            .map { openURL($0) }
                                    }
                                    tracker.track(event: DiscoverAnalytics.Brands.seachNearByBrandTier(brandTier: brandsSection.tier))
                                }
                            )
                        }, label: {
                            Text(brandsSection.tier.localizedName)
                                .textStyle(.subtitleSmall)
                        }
                    )
                    .foregroundStyle(.theme.text.default)
                    .padding(.horizontal, .space.large)
                }
        }
    }
    
    func exploreBrandsHeaderView() -> some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(.Discover.moreAboutOurBrands)
                .textStyle(.overline)
            Text(.Discover.brandsBriefIntro)
                .textStyle(.bodyMedium)
        }
        .foregroundStyle(.theme.text.default)
        .padding(.vertical, with: .spaceLarge)
        .padding(.horizontal, .space.large)
        .background {
            ThemeStyle.theme.background.card
                .containerRelativeFrame(.horizontal)
        }
    }
    
    func scrollToId(_ proxy: ScrollViewProxy, id: (any Hashable & Sendable)) async {
        await withCheckedContinuation { continuation in
            withAnimation(.smooth, completionCriteria: .removed) {
                proxy.scrollTo(id, anchor: .top)
            } completion: {
                continuation.resume()
            }
        }
        try? await Task.sleep(for: .seconds(0.5))
    }
    
    private func scrollToTop() {
        if discoverModule.discoverTab == .brands {
            withAnimation {
                scrollPosition.scrollTo(edge: .top)
            }
        }
    }
}
