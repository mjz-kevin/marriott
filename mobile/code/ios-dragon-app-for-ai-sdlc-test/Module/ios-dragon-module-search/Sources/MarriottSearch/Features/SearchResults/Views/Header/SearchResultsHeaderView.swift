//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/16.
//

import SwiftUI
import Common
import CommonUI
import CommonData

extension SearchResults {
    struct HeaderView: View {
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(ViewModel.self) var viewModel
        @Environment(\.dismiss) var dismiss
        @Environment(\.analytics) var tracker
        @Environment(\.searchTrackingSource) var trackingSource
        @Environment(\.featureFlags) var featureFlags
        @Environment(\.mobileConfig) var mobileConfig
        
        @State var isPresentFilter = false
        @State var isPresentSortOption = false
        
        var isUsePointsBinding: Binding<Bool> {
            Binding(
                get: { searchCriteriaEnvironment.searchCriteria.isUsePoints },
                set: { isUsePoints in
                    searchCriteriaEnvironment.searchCriteria.isUsePoints = isUsePoints
                    if isUsePoints {
                        tracker.track(event: SearchAnalytics.ListAndMap.usePointsCTA(source: trackingSource))
                    }
                }
            )
        }
        
        var searchCriteria: NewSearchCriteria {
            searchCriteriaEnvironment.searchCriteria
        }
        
        var body: some View {
            VStack(spacing: .space.medium) {
                if isQuickFiltersEnabled {
                    quickFiltersHeader
                } else {
                    normalHeader
                        .safeAreaPadding(.horizontal, .space.xLarge)
                }
            }
            .safeAreaPadding(.vertical, .space.large)
            .background(.theme.background.card)
            .overlay(alignment: .bottom) {
                Rectangle()
                    .fill(.theme.uiElement.divider)
                    .frame(height: 1)
                    .transition(.opacity)
            }
            .syncViewHeight(Bindable(viewModel).viewHeights.header)
        }
        
        @ViewBuilder
        var quickFiltersHeader: some View {
            HStack(spacing: .space.medium) {
                backButton
                
                Button {
                    viewModel.isToggleCriteriaSheet.toggle()
                } label: {
                    VStack(spacing: .space.small) {
                        criteriaLabel
                        quickFilterDateRoomGuest
                    }
                    .foregroundStyle(.theme.text.default)
                    .safeAreaPadding(.horizontal, .space.large)
                    .frame(height: 56)
                    .background {
                        RoundedRectangle(cornerRadius: .borderRadius.large)
                            .fill(.theme.background.card)
                            .strokeBorder(.theme.border.default, lineWidth: 1)
                    }
                    .lineLimit(1)
                    .contentShape(.rect)
                }
                
                QuickFilterChip(isSelected: hasSelectedFilters) {
                    isPresentFilter.toggle()
                    tracker.track(event: SearchAnalytics.ListAndMap.filterCTA(source: trackingSource))
                }
                .sheet(isPresented: $isPresentFilter) {
                    FilterSheet(filterOption: viewModel.filterOption, searchCriteria: searchCriteria)
                }
            }
            .safeAreaPadding(.leading, .space.demiXLarge)
            .safeAreaPadding(.trailing, .space.large)
            .foregroundStyle(.theme.text.default)
            .frame(height: 56)
            
            // Display quick filters
            HStack(spacing: .space.medium) {
                // Use points
                Toggle(.quickAccessFilterUsePoints, isOn: isUsePointsBinding)
                    .toggleStyle(ChipToggleStyle())
                
                // Sort
                FilterChipButton(
                    title: searchCriteria.sortOption == .distance ? .searchResultsOrder : searchCriteria.sortOption.localizedName,
                    isSelected: searchCriteria.sortOption != .distance
                ) {
                    isPresentSortOption.toggle()
                    tracker.track(event: SearchAnalytics.ListAndMap.sortCTA(source: trackingSource))
                }
                .sheetAdaptable(isPresented: $isPresentSortOption) {
                    SortOptionSheet(initialSortOption: searchCriteria.sortOption)
                }
                
                if case .success = viewModel.dataState {
                    ZStack(alignment: .leading) {
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: .space.medium) {
                                // Quick filters
                                ForEach(quickFilters, id: \.self) { filter in
                                    if case .facet(let facetFilter) = filter {
                                        var boolBinding = Binding<Bool> {
                                            viewModel.filterOption.selectedFacetIds.contains(facetFilter.id)
                                        } set: { newValue in
                                            if newValue {
                                                viewModel.filterOption.selectedFacetIds.insert(facetFilter.id)
                                                if let event = trackingEvent(for: filter) {
                                                    tracker.track(event: event)
                                                }
                                            } else {
                                                viewModel.filterOption.selectedFacetIds.remove(facetFilter.id)
                                            }
                                        }
                                        Toggle(facetFilter.localized, isOn: boolBinding)
                                            .toggleStyle(ChipToggleStyle())
                                    } else if case .newHotel = filter {
                                        var boolBinding = Binding<Bool> {
                                            viewModel.filterOption.selectedNewProperty
                                        } set: { newValue in
                                            viewModel.filterOption.selectedNewProperty = newValue
                                            if newValue, let event = trackingEvent(for: filter) {
                                                tracker.track(event: event)
                                            }
                                        }
                                        Toggle(.propertyFacetNewHotel, isOn: boolBinding)
                                            .toggleStyle(ChipToggleStyle())
                                    }
                                }
                            }
                            .padding(.leading, .space.medium)
                        }
                        .scrollBounceBehavior(.basedOnSize, axes: .horizontal)
                        
                        if !quickFilters.isEmpty {
                            // Separator
                            LinearGradient(
                                colors: [Color.black.opacity(0.06), .clear],
                                startPoint: .leading,
                                endPoint: .trailing
                            )
                            .frame(width: 4, height: 32)
                        }
                    }
                } else {
                    Spacer()
                }
            }
            .safeAreaPadding(.horizontal, .space.large)
            .disabled(!viewModel.dataState.isSuccess)
        }
        
        @ViewBuilder
        var normalHeader: some View {
            HStack(spacing: .space.medium) {
                backButton
                
                Button {
                    viewModel.isToggleCriteriaSheet.toggle()
                } label: {
                    VStack(alignment: .leading, spacing: .space.small) {
                        criteriaLabel
                        
                        dateRoomGuest
                    }
                    .lineLimit(1)
                    .contentShape(.rect)
                    Image.icon(.system(type: .edit), size: .medium, color: .alternate)
                }
            }
            .foregroundStyle(.theme.text.default)
            .safeAreaPadding(.horizontal, .space.large)
            .frame(height: 56)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.large)
                    .fill(.theme.background.card)
                    .strokeBorder(.theme.border.default, lineWidth: 1)
            }
            
            HStack(spacing: .space.medium) {
                FilterChipButton(title: .searchResultsFilter, filterCount: 0) {
                    isPresentFilter.toggle()
                    tracker.track(event: SearchAnalytics.ListAndMap.filterCTA(source: trackingSource))
                }
                .sheet(isPresented: $isPresentFilter) {
                    FilterSheet(filterOption: viewModel.filterOption, searchCriteria: searchCriteria)
                }
                
                FilterChipButton(
                    title: searchCriteria.sortOption == .distance ? .searchResultsOrder : searchCriteria.sortOption.localizedName,
                    isSelected: searchCriteria.sortOption != .distance
                ) {
                    isPresentSortOption.toggle()
                    tracker.track(event: SearchAnalytics.ListAndMap.sortCTA(source: trackingSource))
                }
                .sheetAdaptable(isPresented: $isPresentSortOption) {
                    SortOptionSheet(initialSortOption: searchCriteria.sortOption)
                }
                
                Spacer()
                
                Toggle(.searchhubRatesUsePoints, isOn: isUsePointsBinding)
                    .toggleStyle(ChipToggleStyle())
            }
            .disabled(!viewModel.dataState.isSuccess)
        }
        
        var backButton: some View {
            Button {
                dismiss()
                tracker.track(event: SearchAnalytics.ListAndMap.backCTA(source: trackingSource))
            } label: {
                Image.icon(.system(type: .arrow_back), size: .medium)
            }
        }
        
        var criteriaLabel: some View {
            Text(searchCriteriaEnvironment.displayedLabel ?? searchCriteria.label)
                .textStyle(.bodySmall)
        }
        
        var dateRoomGuest: some View {
            HStack(spacing: 0) {
                HStack(spacing: .space.small) {
                    Text(searchCriteria.dates.checkIn, format: .dateTime.month().day())
                    Image.icon(.system(type: .arrow_forward), size: .extraSmall)
                    Text(searchCriteria.dates.checkOut, format: .dateTime.month().day())
                }
                Text(verbatim: " · " + searchCriteria.roomsAndGuests.formatted())
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.alternate)
        }
        
        var quickFilterDateRoomGuest: some View {
            HStack(spacing: .space.small) {
                Text(searchCriteria.dates.checkIn, format: .dateTime.month().day())
                Image.icon(.system(type: .arrow_forward), size: .extraSmall)
                Text(searchCriteria.dates.checkOut, format: .dateTime.month().day())
                Text("·")
                Text(searchCriteria.roomsAndGuests.formatted())
            }
            .frame(maxWidth: .infinity, alignment: .center)
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.alternate)
        }
    }
}

// MARK: - Quick access filter

extension SearchResults.HeaderView {
    var isQuickFiltersEnabled: Bool {
        featureFlags.mRTSearchQuickAccessFilter
    }
    
    enum QuickFilter: Hashable {
        case facet(Property.Facet)
        case newHotel
    }
    
    var quickFilters: [QuickFilter] {
        guard let filters = mobileConfig.quickFiltersByCity.first(where: { $0.aliases.contains(searchCriteria.label) }) else {
            return []
        }
        
        return filters.amenities.compactMap { amenity in
            if let facet = Property.Facet(rawValue: amenity) {
                return .facet(facet)
            } else if amenity == "new" {
                return .newHotel
            } else {
                return nil
            }
        }
    }
    
    var hasSelectedFilters: Bool {
        !viewModel.filterOption.selectedFacetIds.isEmpty || viewModel.filterOption.selectedNewProperty
    }
    
    func trackingEvent(for filter: QuickFilter) -> SearchAnalytics.ListAndMap? {
        guard let index = quickFilters.firstIndex(of: filter) else {
            return nil
        }
        switch index {
        case 0: return .firstQuickFilterCTA(source: trackingSource)
        case 1: return .secondQuickFilterCTA(source: trackingSource)
        case 2: return .thirdQuickFilterCTA(source: trackingSource)
        case 3: return .fourthQuickFilterCTA(source: trackingSource)
        default: return nil
        }
    }
}

extension SearchResults.HeaderView {
    struct ChipToggleStyle: ToggleStyle {
        func makeBody(configuration: Configuration) -> some View {
            Button {
                configuration.isOn.toggle()
            } label: {
                HStack(spacing: .space.small) {
                    configuration.label
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                }
                .frame(height: 32)
                .padding(.leading, .space.demiLarge)
                .padding(.trailing, .space.demiLarge)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.medium)
                        .fill(configuration.isOn ? .theme.background.actionTertiary : .theme.background.card)
                        .strokeBorder(configuration.isOn ? .theme.border.action : .theme.border.default, lineWidth: 1)
                }
            }
        }
    }
    
    struct FilterChipButton: View {
        let title: LocalizedStringResource
        let filterCount: Int
        var isSelected: Bool
        let action: () -> Void
        
        init(title: LocalizedStringResource, filterCount: Int = 0, isSelected: Bool = false, action: @escaping () -> Void) {
            self.title = title
            self.filterCount = filterCount
            self.isSelected = isSelected
            self.action = action
        }
        
        var body: some View {
            Button(action: action) {
                HStack(spacing: .space.small) {
                    if filterCount > 0 {
                        Text(filterCount, format: .number)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.defaultReverse)
                            .padding(.horizontal, 7)
                            .frame(height: 22)
                            .frame(minWidth: 22)
                            .background {
                                RoundedRectangle(cornerRadius: 11)
                                    .foregroundStyle(.theme.text.default)
                            }
                    }
                    
                    Text(title)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                    
                    Image.icon(.system(type: .arrow_down), size: .small, color: .default)
                }
                .frame(height: 32)
                .padding(.horizontal, .space.demiLarge)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.medium)
                        .fill(isEnabled ? .theme.background.actionTertiary : .theme.background.card)
                        .strokeBorder(isEnabled ? .theme.border.action : .theme.border.default, lineWidth: 1)
                }
            }
        }
        
        var isEnabled: Bool {
            isSelected ?? (filterCount > 0)
        }
    }
    
    struct QuickFilterChip: View {
        var isSelected: Bool
        let action: () -> Void
        
        init(isSelected: Bool = false, action: @escaping () -> Void) {
            self.isSelected = isSelected
            self.action = action
        }
        
        var body: some View {
            Button(action: action) {
                Image.icon(.system(type: .filter), size: .custom(size: CGSize(width: 20, height: 20)), color: .default)
                .frame(width: 36, height: 36)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.medium)
                        .fill(isSelected ? .theme.background.actionTertiary : .theme.background.card)
                        .strokeBorder(isSelected ? .theme.border.action : .theme.background.clear, lineWidth: 1)
                }
            }
        }
    }
}
