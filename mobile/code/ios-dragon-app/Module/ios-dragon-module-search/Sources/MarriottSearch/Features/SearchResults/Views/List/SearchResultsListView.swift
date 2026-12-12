//
//  SearchResultsListView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import SwiftData
import CommonUI
import CommonData

extension SearchResults {
    struct ListView: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(ViewModel.self) var viewModel
        
        @State var showFreeNightAwardsModal: Bool = false
        
        var body: some View {
            VStack(spacing: 0) {
                headerView
                loyaltyInfoView
                mainView
                // Cover the map
                Rectangle()
                    .fill(.theme.background.base)
                    .frame(maxWidth: .infinity)
                    .frame(height: 1000)
                    .frame(height: 0, alignment: .top)
            }
            .background {
                RoundedCornerRectangle(radius: 16, corners: [.topLeft, .topRight])
                    .fill(.theme.background.content)
                    .shadow(color: .gray.opacity(0.2), radius: 4, x: 0, y: -2)
            }
            .sheetAdaptable(isPresented: $showFreeNightAwardsModal) {
                if let delegate = searchEnvironment.searchDelegate {
                    AnyView(delegate.sharedFreeNightAwardsView())
                        .presentationCornerRadius(30)
                } else {
                    EmptyView()
                }
            }
        }
        
        @ViewBuilder
        var headerView: some View {
            @Bindable var viewModel = viewModel
            VStack(spacing: 0) {
                sheetIndicator
                resultCountView
                HorizontalDivider()
            }
            .frame(height: 64)
            .syncViewHeight($viewModel.viewHeights.listHeader)
        }
        
        @ViewBuilder
        var mainView: some View {
            LazyVStack(spacing: .space.large) {
                switch viewModel.dataState {
                case .success:
                    if let displayItems = viewModel.displayItems {
                        if displayItems.isEmpty {
                            emptyResultsView
                        } else {
                            ForEach(displayItems) { item in
                                ListCard(item: item)
                            }
                        }
                    }
                case .failed:
                    errorView
                default:
                    skeletonsView
                }
            }
            .background(.theme.background.base)
        }
        
        var sheetIndicator: some View {
            Capsule()
                .fill(.theme.icon.alternate)
                .frame(width: 42, height: 4)
                .frame(height: 24)
                .frame(maxWidth: .infinity)
        }
        
        @ViewBuilder
        var resultCountView: some View {
            Group {
                switch viewModel.dataState {
                case .success:
                    if let displayItems = viewModel.displayItems {
                        Text(.searchResultsCount(count: displayItems.count))
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                case .loading:
                    RoundedRectangle(cornerRadius: 4)
                        .fill(.theme.background.card)
                        .frame(width: 80, height: 14)
                        .shimmer(type: .text)
                default:
                    Spacer()
                }
            }
            .frame(height: 24)
            .frame(maxWidth: .infinity)
            .frame(height: 40)
            .appMargin()
        }
        
        @ViewBuilder
        var loyaltyInfoView: some View {
            if searchCriteriaEnvironment.searchCriteria.isUsePoints,
               let loyaltyInfo = sharedEnvironment.loyaltyInfo {
                VStack(spacing: .space.large) {
                    HStack(spacing: .space.large) {
                        Image.icon(.system(type: .star_filled), size: .small, color: .basic)
                        Text(.searchResultsYouHavePoints(count: loyaltyInfo.currentPointsBalance))
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    
                    let isShowFreeNight = loyaltyInfo.freeNightAwardsCount > 0
                    if isShowFreeNight {
                        HStack(spacing: .space.large) {
                            Image.icon(.loyalty(type: .free_night_award), size: .small, color: .basic)
                            Button {
                                showFreeNightAwardsModal.toggle()
                            } label: {
                                Text(.searchResultsYouHaveFreeNight(count: loyaltyInfo.freeNightAwardsCount))
                                    .frame(maxWidth: .infinity, alignment: .leading)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.alternate)
                .padding(.space.large)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                        .strokeBorder(.theme.border.default, lineWidth: 1)
                }
                .padding(.space.large)
                .background(.theme.background.content)
            }
        }
        
        var emptyResultsView: some View {
            VStack(spacing: .space.medium) {
                Text(.searchResultsNoResultsTitle)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                Text(.searchResultsNoResultsBody)
                    .textStyle(.bodySmall)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.theme.text.alternate)
                    .frame(width: 212) // Design decision?
            }
            .padding(.vertical, .space.xxxLarge)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        
        var errorView: some View {
            VStack(spacing: .space.demiXLarge) {
                Text(.searchResultsSearchFailed)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                
                SecondaryButton(.searchResultsSearchAgain, type: .medium) {
                    viewModel.dataState = .reload
                }
                .fixedSize()
            }
            .padding(.vertical, .space.xxxLarge)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        
        @ViewBuilder
        var skeletonsView: some View {
            @Bindable var viewModel = viewModel
            SkeletonCard()
            SkeletonCard()
                .syncViewHeight($viewModel.viewHeights.listCard)
        }
    }
}

extension SearchResults.ListView {
    struct RoundedCornerRectangle: Shape {
        var radius: CGFloat = .infinity
        var corners: UIRectCorner = .allCorners
        
        func path(in rect: CGRect) -> Path {
            let path = UIBezierPath(
                roundedRect: rect,
                byRoundingCorners: corners,
                cornerRadii: CGSize(width: radius, height: radius)
            )
            return Path(path.cgPath)
        }
    }
}
