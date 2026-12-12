//
//  InspirationaView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/11.
//

import SwiftUI
import Common
import CommonUI
import CommonData
import MBoxes

struct InspirationView: View {
    @Environment(\.openURL) var openURL
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.discoverModule.mainContentCoordinator.inspirationViewModel) var viewModel
    @Environment(\.trackScrollOffset) var trackScrollOffset
    @Environment(\.tabReselectionPublisher) var tabReselectionPublisher
    @State var isDailyPosterPresented: Bool = false
    @State private var didiURL: URL?
    @State private var scrollPosition = ScrollPosition(edge: .top)
    
    var body: some View {
        Group {
            if viewModel.isLoading {
                skeletonView()
            } else {
                scrollView()
                    .onAppear {
                        viewModel.appeared = true
                    }
                    .onDisappear {
                        viewModel.resetNewLabels()
                    }
            }
        }.trackViewAnalytics(for: .onAppear) {
            DiscoverAnalytics.Inspiration.screenViewed
        }
        .sheet(item: $didiURL) { url in
            if let delegate = discoverModule.configuration.delegate {
                BonvoyNavigationStack {
                    AnyView(delegate.sharedDidiSeamlessView(for: url))
                }
                .snackbarContainer()
            }
        }
    }
    
    @ViewBuilder
    func skeletonView() -> some View {
        InspirationSkeletonView()
            .fixedSize(horizontal: false, vertical: true)
            .frame(maxHeight: 100, alignment: .top)
            .frame(maxHeight: .infinity, alignment: .top)
    }
    
    @ViewBuilder
    func scrollView() -> some View {
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(spacing: .space.large) {
                    dailyPosterHeaderView(viewModel.dailyPoster)
                        .onTapGesture {
                            presentDailyPoster(viewModel.dailyPoster)
                        }
                    
                    cardsListView()
                }
            }
            .onScrollOffsetChange(perform: trackScrollOffset)
            .onScrollPhaseChange { oldPhase, newPhase, context in
                guard oldPhase == .interacting, newPhase == .decelerating else { return }
                let shouldPresentDailyPoster = 80 < context.geometry.contentInsets.top - context.geometry.contentOffset.y
                if shouldPresentDailyPoster {
                    presentDailyPoster(viewModel.dailyPoster)
                }
            }
            .task(id: discoverModule.inspirationScrollAnchor) {
                if !Task.isCancelled, let anchor = discoverModule.inspirationScrollAnchor?.viewID {
                    try? await Task.sleep(for: .seconds(0.25))
                    await scrollToId(proxy, id: anchor)
                    discoverModule.inspirationScrollAnchor = nil
                }
            }
            .scrollPosition($scrollPosition, anchor: .top)
            .onReceive(tabReselectionPublisher) {
                scrollToTop()
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .fullScreenCoverWithAuth(isPresented: $isDailyPosterPresented, environment: authEnvironment) {
            DailyPosterScreen()
                .presentationTransition(
                    .move(edge: .top).combined(with: .offset(y: -70))
                )
        }
    }
    
    @ViewBuilder
    func dailyPosterHeaderView(_ model: DiscoverDailyPosterModel) -> some View {
        DailyPosterHeaderView(
            title: viewModel.dailyPosterTitle,
            icon: viewModel.dailyPosterIcon,
            imageURL: model.image.map({ $0.appending(queryItems: [URLQueryItem(name: "imwidth", value: "800")]) })
        )
    }
    
    @ViewBuilder
    func cardsListView() -> some View {
        if !viewModel.topTravelInsSection.isEmpty {
            WaterfallLayout(columnCount: 2, horizontalSpacing: .space.large, verticalSpacing: .space.large) {
                ForEach(Array(viewModel.topTravelInsSection.enumerated()), id: \.offset) { (offset, model) in
                    cardView(model).trackInteractionAnalytics(for: .onTap, {
                        DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_TravelIns_iOS.rawValue,
                                                                    tracking: model.content.tracking,
                                                                    position: offset + 1, type: .click)
                    }).trackViewAnalytics(for: .onAppear) {
                            DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_TravelIns_iOS.rawValue,
                                                                        tracking: model.content.tracking,
                                                                        position: offset + 1, type: .load)
                    }
                }
            }
            .environment(\.standardLayeredCardTitleStyle, .subtitleSmall)
        }
        
        if !viewModel.destinations.isEmpty {
            DestinationSectionView(Array(viewModel.destinations.enumerated()), id: \.offset) { (_, destination) in
                switch destination {
                case .gridFour(let item):
                    Destination4CardsView(items: item.content) { content in
                        if let destination = content.destination {
                            openURL(destination)
                            viewModel.resetNewLabels()
                        }
                    }
                    .destinationSectionTitle(item.title?.localizedStringResource)
                case .topWide(let item):
                    Destination3CardsView(items: item.content) { content in
                        if let destination = content.destination {
                            openURL(destination)
                            viewModel.resetNewLabels()
                        }
                    }
                    .destinationSectionTitle(item.title?.localizedStringResource)
                case .rightStack(let item):
                    Destination2CardsView(
                        item: item,
                        onTagTapped: { item in
                            if let destination = item.destination {
                                openURL(destination)
                                viewModel.resetNewLabels()
                            }
                        },
                        onCardTapped: { content in
                            if let destination = content.destination {
                                openURL(destination)
                                viewModel.resetNewLabels()
                            }
                        }
                    )
                    .destinationSectionTitle(item.title?.localizedStringResource)
                }
            }
            .environment(\.standardLayeredCardTitleStyle, .subtitleLarge)
            .id(Position.destination)
        }
        
        if !viewModel.bottomTravelInsSection.isEmpty {
            WaterfallLayout(columnCount: 2, horizontalSpacing: 16, verticalSpacing: 16) {
                ForEach(Array(viewModel.bottomTravelInsSection.enumerated()), id: \.offset) { ( offset, model) in
                    cardView(model).trackInteractionAnalytics(for: .onTap, {
                        DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_TravelIns_iOS.rawValue,
                                                                    tracking: model.content.tracking,
                                                                    position: offset + 1 + viewModel.topTravelInsSection.count, type: .click)
                    }).trackViewAnalytics(for: .onAppear) {
                            DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_TravelIns_iOS.rawValue,
                                                                        tracking: model.content.tracking,
                                                                        position: offset + 1 + viewModel.topTravelInsSection.count, type: .load)
                    }
                }
            }
            .environment(\.standardLayeredCardTitleStyle, .subtitleSmall)
            .safeAreaPadding(.bottom, .space.large)
        }
    }
    
    @ViewBuilder
    func cardView(_ model: InspirationViewModel.TravelInsItemModel) -> some View {
         Group {
            switch model.content {
            case .layered(let item):
                DiscoverStandardLayeredCard(
                    tag: item.tag?.localizedStringResource,
                    overline: item.subTitle?.localizedStringResource,
                    title: item.title?.localizedStringResource,
                    backgroundImageURL: item.image,
                )
                .aspectRatio(163.0 / 241, contentMode: .fit)
            case .vertical(let item):
                DiscoverBlurLargeCardView(
                    tag: item.tag?.localizedStringResource,
                    imageURL: item.image.map { url in
                        // TODO: Temp solution for image loading performance
                        return url.appending(queryItems: [URLQueryItem(name: "imwidth", value: "500")])
                    },
                    title: item.title?.localizedStringResource ?? "",
                    bodyText: model.viewNumberString?.localizedStringResource
                )
                .aspectRatio(163.0 / 241, contentMode: .fit)
            case .square(let item):
                DiscoverStandardLayeredCard(
                    overline: item.subTitle?.localizedStringResource,
                    title: item.title?.localizedStringResource,
                    backgroundImageURL: item.image,
                )
                .aspectRatio(1, contentMode: .fit)
            }
        }
        .badge {
            if model.isNew {
                cardBadgeView()
            }
        }
        .onTapGesture {
            if let destination = model.content.destination {
                openTravelInsDestination(destination)
            }
        }
    }
    
    @ViewBuilder
    func cardBadgeView() -> some View {
        (Text("\(Image("symbol_sparkles", bundle: .module)) ") + Text(LocalizedStringResource.Discover.newLabel))
            .textStyle(.labelExtraSmall)
            .foregroundStyle(.theme.text.success)
    }
    
    private func openTravelInsDestination(_ destination: URL) {
        if DidiAuthenticator.isDidiDestinationURL(with: destination.absoluteString) {
            didiURL = destination
        } else {
            openURL(destination)
        }
        viewModel.resetNewLabels()
    }
    
    func presentDailyPoster(_ dailyPoster: DiscoverDailyPosterModel) {
        withTransaction(Transaction(animation: nil)) {
            isDailyPosterPresented = true
        }
        Task.detached {
            try? await Task.sleep(for: .seconds(0.5))
            await viewModel.resetNewLabels()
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

        /// make sure the animation 100% completed
        try? await Task.sleep(for: .seconds(0.5))
    }
    
    private func scrollToTop() {
        if discoverModule.discoverTab == .inspiration {
            withAnimation {
                scrollPosition.scrollTo(edge: .top)
            }
        }
    }
}

extension InspirationView {
    enum Position: String {
        case destination = "destination"
    }
}



#Preview(traits: .discover) {
    InspirationView()
        .environment(DiscoverModule(
            customerId: nil,
            configuration: DiscoverModuleConfiguration()
        ))
        .safeAreaPadding(.horizontal, 16)
}
