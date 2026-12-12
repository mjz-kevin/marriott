//
//  RecentSearchesView.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 6/9/25.
//

import SwiftUI
import CommonUI
import SwiftData
import CommonData
import Common

extension SearchSuggestion {
    struct RecentSearchesView: View {
        @Environment(SearchEnvironment.self) private var searchEnvironment
        @Environment(\.dismiss) var dismiss
        @Environment(\.analytics) var tracker
        
        let recentSearches: [RecentSearchStore.Search]
        @Binding var selection: NewSearchCriteria?
        
        @State private var editing: Bool = false
        var body: some View {
            if recentSearches.count > 0 {
                VStack(alignment: .leading) {
                    recentSearchesHeader
                    
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(alignment: .top) {
                            ForEach(recentSearches, id: \.searchCriteriaId) { search in
                                Button {
                                    if !editing {
                                        selection = NewSearchCriteria(search: search)
                                        dismiss()
                                    }
                                    tracker.track(event: SearchAnalytics.SearchSuggestion.recentSearchSelected)
                                } label: {
                                    RecentSearchView(
                                        recentSearch: NewSearchCriteria(search: search),
                                        editing: editing,
                                        onDelete: removeRecentSearch(_:)
                                    )
                                }
                            }
                        }
                        .scrollTargetLayout()
                    }
                }
                .animation(.default, value: editing)
                .animation(.spring, value: recentSearches.count)
                .background(.theme.background.content)
            }
        }
        
        @ViewBuilder
        var recentSearchesHeader: some View {
            HStack {
                Text("最近搜索") // Recent Searches
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                Spacer()
                editingButton
            }
        }
        
        @ViewBuilder
        var editingButton: some View {
            if !editing {
                Button {
                    editing = true
                } label: {
                    Image.icon(.system(type: .delete), size: .medium, color: .alternate)
                }
    //            .trackInteractionAnalytics(for: .onTap) {
    //                ShopAnalytics.LocationSearchModal.deleteCTASelected(source: presentationSource)
    //            }
            } else { // In edit mode
                HStack(alignment: .top) {
                    // Delete all button
                    Button {
                        removeAll()
                    } label: {
                        Text("全部删除")
                    }
    //                .trackInteractionAnalytics(for: .onTap) {
    //                    ShopAnalytics.LocationSearchModal.clearAllRecentSearchsCTA(source: presentationSource)
    //                }
                    
                    // Done Button
                    Button {
                        editing = false
                    } label: {
                        Text("完成")
                    }
                }
                .buttonStyle(.recentSearchButtonEdit)
            }
        }
        
        func removeRecentSearch(_ search: NewSearchCriteria) {
            Task.detached {
                try? await searchEnvironment.recentSeachStore.remove(search.id)
            }
        }
        
        func removeAll() {
            Task.detached {
                try? await searchEnvironment.recentSeachStore.removeAll()
            }
        }
    }

    struct RecentSearchButtonEditModifier: ButtonStyle {
        func makeBody(configuration: Configuration) -> some View {
            configuration.label
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.alternate)
                .padding(.horizontal, .space.medium)
                .padding(.vertical, .space.small)
                .background(.theme.background.actionTertiary)
                .cornerRadius(.borderRadius.xSmall)
                .opacity(configuration.isPressed ? 0.4 : 1)
        }
    }

    /// Individual component
    struct RecentSearchView: View {
    //    @Environment(\.searchSheetPresentationSource) var presentationSource
        
        var recentSearch: NewSearchCriteria
        var editing: Bool = true
        var onDelete: ((NewSearchCriteria) -> Void)? = nil
        
        private var title: String { recentSearch.label }
        private var checkInDate: Date { recentSearch.dates.checkIn }
        private var checkOutDate: Date { recentSearch.dates.checkOut }
        private var numberOfRooms: Int { recentSearch.roomsAndGuests.roomsCount }
        private var numberOfGuests: Int { recentSearch.roomsAndGuests.totalGuestsCount }
        private var travelWithPets: Bool { recentSearch.roomsAndGuests.hasPets }
        private var isFlexible: Bool { recentSearch.dates.isFlexible }
        private var isCheckedInDateExpired: Bool { checkInDate < Date.now.startOfDay }
        
        private var viewMaxWidth: CGFloat {
            let screenWidth: CGFloat = UIScreen.main.bounds.width
            let marginPadding: CGFloat = 2 * .spaceRole.appMargin
            let additionalPadding: CGFloat = 64.0
            
            return screenWidth - (marginPadding + additionalPadding)
        }
        
        var body: some View {
            HStack(alignment: .center, spacing: .space.small) {
                VStack(alignment: .leading, spacing: .space.small) {
                    searchTitle
                        .frame(maxWidth: viewMaxWidth, alignment: .leading)
                    if !isCheckedInDateExpired {
                        searchDateRange
                    }
                    searchParameters
                    if isCheckedInDateExpired {                    
                        Spacer()
                    }
                }
                .frame(minWidth: 120, alignment: .leading)
                
                if editing {
                    Button {
                        withAnimation { onDelete?(recentSearch) }
                    } label: {
                        Image.icon(.system(type: .clear), size: .small, color: .action)
                    }
    //                .tapAreaPadding(20.0)
    //                .trackInteractionAnalytics(for: .onTap) {
    //                    ShopAnalytics.LocationSearchModal.deleteRecentSearchSelected(source: presentationSource)
    //                }
                }
            }
            .padding(.space.demiLarge)
            .background(.theme.background.actionTertiary)
            .cornerRadius(.borderRadius.medium)
            .animation(.default, value: editing)
        }
        
        @ViewBuilder
        var searchTitle: some View {
            Text(title)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .lineLimit(1)
        }
        
        @ViewBuilder
        var searchDateRange: some View {
            HStack(alignment: .center, spacing: .space.small) {
                Text(checkInDate, format: formatStyle)
                Image.icon(.system(type: .arrow_forward), size: .extraSmall, color: .alternate)
                Text(checkOutDate, format: formatStyle)
                if isFlexible {
                    Text(.searchRecentFlexible)
                }
            }
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.alternate)
        }
        
        var formatStyle: Date.FormatStyle {
            Date.FormatStyle()
                .month(.narrow)
                .day(.twoDigits)
                .locale(Locale(identifier: "zh_CN"))
        }
        
        @ViewBuilder
        var searchParameters: some View {
            HStack(alignment: .center, spacing: .space.small) {
                Image.icon(.hospitality(type: .room_ready), size: .extraSmall, color: .alternate)
                Text(numberOfRooms, format: .number)
                
                Image.icon(.hospitality(type: .join_now), size: .extraSmall, color: .alternate)
                Text(numberOfGuests, format: .number)
                
                if travelWithPets {
                    Image.icon(.china(type: .pets), size: .extraSmall, color: .alternate)
                }
            }
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.alternate)
        }
    }
}

extension ButtonStyle where Self == SearchSuggestion.RecentSearchButtonEditModifier {
    static var recentSearchButtonEdit: SearchSuggestion.RecentSearchButtonEditModifier { SearchSuggestion.RecentSearchButtonEditModifier() }
}
