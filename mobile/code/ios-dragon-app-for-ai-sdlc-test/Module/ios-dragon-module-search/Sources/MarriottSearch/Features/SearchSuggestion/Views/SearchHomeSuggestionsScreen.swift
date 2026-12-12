//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/24.
//  

import Foundation
import SwiftUI
import Common
import CommonUI
import CommonData
import Synchronization
@preconcurrency import CoreLocation
@preconcurrency import Combine

extension SearchSuggestion {
    struct Screen: View {
        @Environment(\.dismiss) var dismiss
        @Environment(\.colorTheme) var colorTheme
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(\.analytics) var tracker
        @Environment(\.mobileConfig) var mobileConfig
        
        @State var locationProxy: LocationAuthProxy = LocationAuthProxy()

        let sessionId = UUID()
        
        @State private var citySuggestions: [CitySuggestion] = []
        @State private var topCities: [CitySuggestion] = []
        @State private var quickMenuCities: [CitySuggestion] = []
        
        @State private var showScrollShadow: Bool = false
        @State private var suggestionText: String = ""
        @State private var suggestions: [any PlaceSuggestion] = []
        @State private var selectedCitySuggestion: CitySuggestion?
        @State private var selectedRecentSearch: NewSearchCriteria?
        @State private var isKeyboardShowing: Bool = false
        var suggestionService: SuggestionService {
            UXLSuggestionService(fetcher: sharedEnvironment.fetcher)
        }
        var macau: CitySuggestion? {
            citySuggestions.first { $0.name == "澳门" }
        }
        
        let recentSeachStore: RecentSearchStore
        let onSelected: () -> Void
        
        init(recentSearchStore: RecentSearchStore, onSelected: @escaping () -> Void = { }) {
            self.recentSeachStore = recentSearchStore
            self.onSelected = onSelected
        }
        
        public var body: some View {
            ScrollView {
                LazyVStack(alignment: .leading, spacing: .space.xLarge) {
                    suggestionList
                    
                    // Show location not enabled message if location is not authorized
                    if !CoreLocationService.default.isLocationAuthorized && suggestions.count == 0 {
                        LocationAuthAlertView {
                            Task {
                                _ = try await CoreLocationService.default.requestPermissionWithOpeningSettings()
                            }
                        }
                    }
                    
                    RecentSearchesView(
                        recentSearches: recentSeachStore.seaches,
                        selection: $selectedRecentSearch
                    )
 
                    if !citySuggestions.isEmpty {
                        CityQuickSelectionView(
                            selection: $selectedCitySuggestion,
                            topCities: topCities,
                            quickMenuCities: quickMenuCities,
                        )
                        CityListView(cities: citySuggestions) { selectedCitySuggestion = $0 }
                    }
                }
                .safeAreaPadding(.horizontal)
                .background(.theme.background.content)
            }
//            .trackViewAnalytics(for: .onAppear, {
//                ShopAnalytics.LocationSearchModal.screenViewed(source: presentationSource)
//            })
//            .onScrollGeometryChange(for: CGFloat.self, of: { geometry in
//                geometry.contentOffset.y
//            }, action: { _, newValue in
//                self.showScrollShadow = newValue > -185
//            })
            .safeAreaInset(edge: .top, spacing: 0) {
                PlaceSuggestionInput(
                    text: $suggestionText,
                    searchByCurrentLocation: {
                        Task {
                            if await updateLocationAuth() {
                                searchWithSearchCriteria(
                                    LocalizedStringResource.locationNearBy.toString(),
                                    searchFactor: .nearby(),
                                    mode: .list
                                )
                            }
                        }
                        tracker.track(event: SearchAnalytics.SearchSuggestion.nearbyCTA)
                    }
                )
                .padding(.vertical, .space.large)
                .background(.theme.background.content)
                .shadow(type: showScrollShadow ? .shadow02 : .none)
                .animation(.easeIn, value: showScrollShadow)
                .background(.theme.background.content)
                .safeAreaPadding(.horizontal)
                .foregroundStyle(.theme.text.default)
            }
            .safeAreaInset(edge: .top, spacing: 0) {
                sheetHeader
                    .padding(.top, 2)
                    .background(.theme.background.content)
            }
            .taskOnChange(of: selectedCitySuggestion) { @concurrent (_, newValue) in
                guard let suggestion = newValue else { return }
                await updateSearchFromSuggestion(suggestion)
            }
            .onChange(of: selectedRecentSearch) { _, newValue in
                guard let newValue else { return }
                finishSelection(preparedRecentSearchCriteria(from: newValue))
            }
            .oneTimeTask {
                do {
                    self.citySuggestions = try suggestionService.suggestedCities()
                    self.topCities = citySuggestions.filter(\.isTopCity)
                    self.quickMenuCities = citySuggestions.filter(\.isQuickCity)
                } catch {
                    
                }
            }
            .task(id: suggestionText) {
                if suggestionText.isEmpty {
                    suggestions.removeAll()
                } else {
                    try? await updateSuggestions(suggestionText)
                }
            }
            .animation(.default, value: suggestions.count)
            .background(.theme.background.content)
            .locationAuthManagement($locationProxy)
        }
        
        var sheetHeader: some View {
            SheetHeaderView(leftItem: {
                Button {
                    Task {
                        if await updateLocationAuth() {
                            searchWithSearchCriteria(LocalizedStringResource.locationNearBy.toString(), searchFactor: .nearby(), mode: .map)
                        }
                    }
                    tracker.track(event: SearchAnalytics.SearchSuggestion.mapCTA)
                } label: {
                    HStack(spacing: 0) {
                        Image(icon: .hospitality(type: .map))
                            .resizable()
                            .frame(width: 16, height: 16)
                        Text(.SearchSuggestion.searchSuggestionMapButton) // 地图
                            .textStyle(.buttonSmall)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                .tint(.primary)
            }, rightItem: {
                DismissButton()
            }, titleItem: {
                Text(.SearchSuggestion.searchSuggestionNavbarTitle) // 目的地
                    .textStyle(.subtitleMedium)
            })
        }

        @ViewBuilder
        var suggestionList: some View {
            if suggestions.count > 0 {
                VStack(alignment: .leading, spacing: .space.medium) {
                    ForEach(suggestions, id: \.placeId) { suggestion in
                        Button {
                            Task {
                                await choosePlace(suggestion: suggestion)
                            }
                        } label: {
                            PlaceSuggestionView(suggestion: suggestion, highlight: suggestionText)
                                .contentShape(Rectangle())
                                .background(.theme.background.content)
                        }
                        
                    }
                }
                .transition(.move(edge: .top))
                .background(.theme.background.content)
            }
        }
        
        func updateSearchFromSuggestion(_ suggestion: CitySuggestion) async {
            let label = suggestion.name
            let desc = suggestion.desc
            searchWithSearchCriteria(
                label,
                searchFactor: .coordinate(center: suggestion.center, distance: suggestion.distance ?? NewSearchCriteria.SearchFactor.defaultDistance),
                mode: .list
            )
        }
        
        @concurrent func updateSuggestions(_ lookupText: String) async throws {
            try? await Task.sleep(for: .milliseconds(300))
            guard !Task.isCancelled else { return }
            
            // filter out sensitive keywords
            if await lookupText.containsFilteredKeyword(from: mobileConfig.sensitiveDestinationWordList) {
                // hide all previous suggestions
                self.suggestions = []
                return
            }
            
            let suggestionSequence = await suggestionService.suggestions(for: lookupText, sessionId: nil)
            
            do {
                for try await newSuggestions in suggestionSequence {
                    if !newSuggestions.isEmpty {
                        guard !Task.isCancelled else { return }
                        await MainActor.run {
                            self.suggestions = newSuggestions
                        }
                    }
                }
            } catch {
                print("Error suggesting... \(error.localizedDescription)")
            }
        }
         
        func choosePlace(suggestion: PlaceSuggestion) async {
            let suggestionDetail = await suggestionService.suggestionDetail(with: suggestion.placeId, sessionId: nil)
            
             do {
                 let mappedSuggestionLabel = mobileConfig.citySuggestionMappings.mappedText(
                     description: suggestion.description,
                     primaryDescription: suggestion.primaryDescription,
                     secondaryDescription: suggestion.secondaryDescription,
                     forQuery: suggestionText
                 )
                 let publisher = PassthroughSubject<(String, NewSearchCriteria.SearchFactor), Never>()
                 Task.detached {
                     for try await place in suggestionDetail {
                         let label = mappedSuggestionLabel
                         ?? place.description
                         ?? "The Place Selected"
                         
                         if var coordinate = place.placeLocation?.coordinate {
                             var distance = place.distance ?? NewSearchCriteria.SearchFactor.defaultDistance
                             
                             // China specific requirment
                             let customSearchDistanceProviences: [String: Double] = [
                                "新疆维吾尔自治区": 550000,
                                "Xinjiang": 550000
                             ]
                             if let placeLocation = place.placeLocation,
                                placeLocation.country == "CN",
                                placeLocation.city == nil,
                                let state = placeLocation.state,
                                let customSearchDistance = customSearchDistanceProviences[state] {
                                 distance = customSearchDistance
                             }
                             
                             if place.placeLocation?.country == "MO",
                                let macau = await macau {
                                 coordinate = macau.center
                             }
                             
                             publisher.send(
                                (label, NewSearchCriteria.SearchFactor.coordinate(center: coordinate, distance: distance))
                             )
                             publisher.send(completion: .finished)
                             break
                         } else if let country = place.placeLocation?.country {
                             publisher.send((label, NewSearchCriteria.SearchFactor.location(country: country, state: place.placeLocation?.state)))
                             publisher.send(completion: .finished)
                             break
                         }
                     }
                 }
                 
                 var it = publisher.values.makeAsyncIterator()
                 guard let (label, searchFactor) = await it.next() else {
                     return
                 }
                 
                 await MainActor.run {
                     searchWithSearchCriteria(label, searchFactor: searchFactor, mode: .list)
                 }
             } catch {
                 print("Error retrieving location... \(error.localizedDescription)")
             }
        }
        
        func preparedRecentSearchCriteria(from criteria: NewSearchCriteria) -> NewSearchCriteria {
            var searchCriteria = criteria
            searchCriteria.dates.fixDatesToTodayIfNeeded()
            searchCriteria.rateCategories = searchCriteriaEnvironment.searchCriteria.rateCategories
            searchCriteria.preferedDisplayMode = .list
            return searchCriteria
        }
        
        func updateLocationAuth() async -> Bool {
            guard (try? await locationProxy.requestPermission().isLocationAuthorized) == true else {
                return false
            }
            return true
        }
        
        func finishSelection(_ criteria: NewSearchCriteria) {
            searchCriteriaEnvironment.searchCriteria = criteria
            dismiss()
            onSelected()
        }
        
        func searchWithSearchCriteria(
            _ label: String,
            searchFactor: NewSearchCriteria.SearchFactor,
            mode: NewSearchCriteria.PreferedDisplayMode
        ) {
            var current = searchCriteriaEnvironment.searchCriteria
            current.id = UUID()
            current.label = label
            current.searchFactor = searchFactor
            current.preferedDisplayMode = mode
            
            if case .location = searchFactor {
                current.sortOption = .city
            } else {
                current.sortOption = .distance
            }
            
            finishSelection(current)
        }
    }

    struct DismissButton: View {
        @Environment(\.dismiss) var dismiss
        
        var body: some View {
            Button { dismiss() } label: {
                Image.icon(.system(type: .clear), size: .medium, color: .default)
            }
        }
    }
}
