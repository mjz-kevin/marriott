//
//  SortOptionSheet.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/20.
//

import SwiftUI
import Common
import CommonUI
import CommonData

extension SearchResults {
    struct SortOptionSheet: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchDeepLinkEnvironment.self) var searchDeepLinkEnvironment: SearchDeepLinkEnvironment
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(\.dismiss) var dismiss
        
        @State var selectedOption: NewSearchCriteria.SortOption?
        
        var sortOptions: [NewSearchCriteria.SortOption] {
            var allOptions = NewSearchCriteria.SortOption.allCases
            if mbopInfoEnvironment.mbopInfo != nil {
                allOptions.removeAll(where:  { $0 == .distance })
            }
            if case .properties = searchDeepLinkEnvironment.deeplinkResource?.searchResultsParameter?.queryType {
                allOptions.removeAll(where:  { $0 == .distance })
            }
            return allOptions
        }
        
        init(initialSortOption: NewSearchCriteria.SortOption) {
            _selectedOption = State(initialValue: initialSortOption)
        }
        
        var body: some View {
            VStack(spacing: 0) {
                VStack(spacing: .space.demiLarge)  {
                    Button(action: dismiss.callAsFunction) {
                        Image.icon(.system(type: .clear), size: .medium, color: .default)
                    }
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    Text(.searchResultsOrder)
                        .textStyle(.titleSmall)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .safeAreaPadding(.vertical, .space.demiXLarge)
                .appMargin()
                .overlay(alignment: .bottom) {
                    Rectangle()
                        .fill(.theme.uiElement.divider)
                        .frame(height: 1)
                        .transition(.opacity)
                }
                
                VStack(spacing: .space.xLarge) {
                    ForEach(sortOptions, id: \.self) { option in
                        RadioButton(tag: option, selection: $selectedOption, label: option.localizedName)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                .safeAreaPadding(.top, .space.demiLarge)
                .safeAreaPadding(.bottom, .space.medium)
                .appMargin()
                
                PrimaryButton(.apply) {
                    if let selectedOption, selectedOption != searchCriteriaEnvironment.searchCriteria.sortOption {
                        searchCriteriaEnvironment.searchCriteria.sortOption = selectedOption
                    }
                    dismiss()
                }
                .safeAreaPadding(.vertical, .space.demiXLarge)
                .appMargin()
            }
            .presentationBackground(.theme.background.content)
        }
    }
}

extension NewSearchCriteria.SortOption {
    var localizedName: LocalizedStringResource {
        switch self {
        case .distance:
                .searchResultsOrderDistance
        case .lowestPrice:
                .searchResultsOrderLowestPrice
        case .highestPrice:
                .searchResultsOrderHighestPrice
        case .city:
                .searchResultsOrderCity
        case .guestRating:
                .searchResultsOrderGuestRating
        }
    }
}

#Preview {
    SearchResults.SortOptionSheet(initialSortOption: .distance)
}
