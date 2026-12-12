//
//  SearchResultsScreen.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import Common
import CommonData
import CommonUI
import SwiftData
import SwiftUI

extension SearchResults {
    struct Screen: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchDeepLinkEnvironment.self) var searchDeepLinkEnvironment: SearchDeepLinkEnvironment
        @Environment(\.authEnvironment) var authEnvironment
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(\.analytics) var tracker
        
        @State var propertyIds: [String] = []
        @State var viewModel = ViewModel()
        
        @State var macau: CitySuggestion?
        
        @State var offsetValue: OffsetViewModifier.OffsetValue = .init()
        @State var isShowSwitchToMapButton: Bool = false
        
        @State var scrollPosition: ScrollPosition = .init()
        
        @State var scrollStartOffsetY: CGFloat?
        private static let scrollOffsetListToMapThreshold: CGFloat = DesignToken.Spacing.large
        var trackingSource: String {
            offsetValue.y > Self.scrollOffsetListToMapThreshold ? "Booking Path|Search Results List" : "Booking Path|Search Results Map"
        }
        
        var body: some View {
            GeometryReader { geomerty in
                let size = geomerty.size
                let safeAreaInsets = geomerty.safeAreaInsets
                
                ScrollView {
                    VStack(spacing: 0) {
                        MapView()
                            .frame(width: size.width, height: max(size.height - viewModel.viewHeights.listHeader, 0))
                            .safeAreaPadding(
                                EdgeInsets(
                                    top: safeAreaInsets.top,
                                    leading: safeAreaInsets.leading,
                                    bottom: safeAreaInsets.bottom + viewModel.viewHeights.listHeader,
                                    trailing: safeAreaInsets.trailing
                                )
                            )
                            .modifier(OffsetViewModifier(value: offsetValue))
                        
                        ListView()
                            .offset(y: -viewModel.viewHeights.listHeader - safeAreaInsets.bottom)
                        
                        Spacer(minLength: -viewModel.viewHeights.listHeader)
                    }
                }
                .scrollPosition($scrollPosition, anchor: .top)
                .onScrollOffsetChange {
                    offsetValue.y = $0
                    isShowSwitchToMapButton = offsetValue.y > 434
                    if viewModel.scrollPosition != .positionedByUser {
                        viewModel.scrollPosition = .positionedByUser
                    }
                }
                .onScrollPhaseChange { oldPhase, newPhase in
                    // scroll just started
                    if !oldPhase.isScrolling, newPhase.isScrolling {
                        scrollStartOffsetY = offsetValue.y
                        return
                    }
                    
                    // scroll just ended
                    if oldPhase.isScrolling, !newPhase.isScrolling {
                        let startY = scrollStartOffsetY ?? offsetValue.y
                        let startedOnTop = startY > Self.scrollOffsetListToMapThreshold
                        let endedBelow = offsetValue.y <= Self.scrollOffsetListToMapThreshold
                        
                        if startedOnTop && endedBelow {
                            tracker.track(event: SearchAnalytics.ListAndMap.mapViewCardsViewed)
                        }
                    }
                }
                .ignoresSafeArea()
                .safeAreaInset(edge: .top, spacing: 0) {
                    HeaderView()
                        .environment(\.searchTrackingSource, trackingSource)
                }
                .overlay(alignment: .bottom) {
                    switchToMapButton
                }
                .overlay {
                    if viewModel.isToggleCriteriaSheet {
                        CriteriaSheet(searchCriteria: searchCriteriaEnvironment.searchCriteria)
                            .environment(\.searchTrackingSource, trackingSource)
                    }
                }
                .toolbarVisibility(.hidden, for: .navigationBar)
                .hideBonvoyTabBar()
                .environment(viewModel)
                .onClose {
                    searchEnvironment.selectedItem = nil
                }
                .oneTimeTask {
                    if let parameter = searchDeepLinkEnvironment.deeplinkResource?.searchResultsParameter {
                        handleDeeplink(with: parameter)
                    }
                    
                    do {
                        let citySuggestions = try UXLSuggestionService(fetcher: sharedEnvironment.fetcher).suggestedCities()
                        self.macau = citySuggestions.first { $0.name == "澳门" }
                    } catch {
                        
                    }
                }
                .taskOnChange(of: searchCriteriaEnvironment.searchCriteria, initial: searchDeepLinkEnvironment.deeplinkResource?.searchResultsParameter == nil) { _, newValue in
                    if viewModel.dataState != .initial || searchDeepLinkEnvironment.deeplinkResource == nil {
                        viewModel.syncPetsFacet(with: newValue)
                        await fetchRates()
                        if !newValue.isNearbySearch,
                           !newValue.isMapAreaSearch,
                            searchCriteriaEnvironment.kind == .organic {
                            try? await searchEnvironment.recentSeachStore.add(newValue)
                        }
                    }
                }
                .taskOnChange(of: viewModel.dataState, initial: true) { _, newValue in
                    switch newValue {
                    case .initial, .loading:
                        viewModel.scrollPosition = .loading
                        viewModel.displayItems = nil
                    case .success:
                        if searchCriteriaEnvironment.searchCriteria.preferedDisplayMode == .map {
                            viewModel.scrollPosition = .map
                        } else {
                            viewModel.scrollPosition = .loading
                        }
                    case .failed:
                        viewModel.scrollPosition = .error
                        viewModel.displayItems = nil
                    case .reload:
                        await fetchRates()
                    }
                }
                .taskOnChange(of: viewModel.filterOption) { oldValue, newValue in
                    if case .success(let items) = viewModel.dataState {
                        setDisplayItems(items)
                        
                        // Changing the selected facets or selecting a new property will automatically scroll the view back to the top property and switch to the half-map, half-list layout
                        if oldValue.selectedFacetIds != newValue.selectedFacetIds || oldValue.selectedNewProperty != newValue.selectedNewProperty {
                            withAnimation {
                                viewModel.scrollPosition = .loading
                            }
                        }
                    }
                }
                .taskOnChange(of: viewModel.scrollPosition, initial: true) {
                    _,
                        newValue in
                    withAnimation {
                        switch newValue {
                        case .positionedByUser:
                            break
                        case .map:
                            scrollPosition.scrollTo(y: 0)
                        case .list:
                            scrollPosition.scrollTo(
                                y: size.height
                                    - viewModel.viewHeights.header
                            )
                        case .loading:
                            // Closed to 1.5 card height, fix height to avoid UI shake
                            scrollPosition.scrollTo(y: 434)
                        case .error:
                            scrollPosition.scrollTo(edge: .bottom)
                        }
                    }
                }
                .trackViewAnalytics(for: .onAppear) {
                    SearchAnalytics.ListAndMap.screenViewed
                }
            }
        }
        
        @ViewBuilder
        var switchToMapButton: some View {
            let isShow = isShowSwitchToMapButton && viewModel.displayItems?.isEmpty != true
            ZStack {
                if isShow {
                    PrimaryButton(.searchResultsSwitchToMap, type: .medium, icon: .hospitality(type: .map), inverse: true) {
                        viewModel.scrollPosition = .map
                        tracker.track(event: SearchAnalytics.ListAndMap.switchToMapCTA)
                    }
                    .shadow(type: .shadow01)
                    .padding(.bottom, .space.demiXLarge)
                }
            }
            .animation(.easeInOut, value: isShow)
        }
    }
}

private extension SearchResults.Screen {
    func handleDeeplink(with parameter: DeeplinkResource.SearchResultsParameter) {
        viewModel.dataState = .loading
        Task {
            var searchCriteria = NewSearchCriteria.default
            let searchWithCountry: (String) async -> Void = { countryCode in
                searchCriteria.label = countryCode
                let place = try? await searchEnvironment.suggestionService.suggestions(for: countryCode)
                if let country = place?.placeLocation?.country {
                    /// China specific requirement
                    if country == "MO", let macau {
                        searchCriteria.searchFactor = .coordinate(center: macau.center, distance: NewSearchCriteria.SearchFactor.defaultDistance)
                        searchCriteria.sortOption = .distance
                    } else {
                        searchCriteria.searchFactor = .location(country: country)
                        searchCriteria.sortOption = .city
                    }
                    if let countryName = place?.placeLocation?.countryName {
                        searchCriteria.label = countryName
                    }
                }
            }
            defer {
                searchCriteriaEnvironment.searchCriteria = searchCriteria
            }
            
            if let specialRate = parameter.specialRate.map ({
                Rate.Category.cluster(value: $0)
            }) {
                if mbopInfoEnvironment.isMBOPFlow {
                    searchCriteria.rateCategories = [.standard, specialRate]
                } else {
                    searchCriteria.rateCategories = [specialRate]
                }
            }
            if let rooms = parameter.rooms.flatMap(Int.init) {
                searchCriteria.roomsAndGuests.roomsCount = rooms
            }
            if let guests = parameter.guests.flatMap(Int.init) {
                searchCriteria.roomsAndGuests.adultsCount = guests
            }
            if let dates = parameter.dates {
                searchCriteria.dates.checkIn = dates.0
                searchCriteria.dates.checkOut = dates.1
            }
            if let flexdates = parameter.flexdates {
                searchCriteria.dates.isFlexible = flexdates
            }
            
            parameter.newProperty.map {
                viewModel.filterOption.selectedNewProperty = $0
            }
            
            switch parameter.queryType {
            case let .city(code):
                searchCriteria.label = code
                let place = try? await searchEnvironment.suggestionService.suggestions(for: code)
                safeLet(place?.placeLocation?.coordinate, place?.distance) {
                    /// China specific requirement
                    if place?.placeLocation?.country == "MO",
                       let macau {
                        searchCriteria.searchFactor = .coordinate(center: macau.center, distance: $1)
                    } else {
                        searchCriteria.searchFactor = .coordinate(center: $0, distance: $1)
                    }
                    if let cityName = place?.placeLocation?.city {
                        searchCriteria.label = cityName
                    } else if let address = place?.placeLocation?.address {
                        searchCriteria.label = address
                    }
                    searchCriteria.sortOption = .distance
                }
            case let .country(code):
                await searchWithCountry(code)
            case let .properties(codes):
                searchCriteria.searchFactor = .properties(codes: codes)
                searchCriteria.sortOption = .lowestPrice
            case let .brands(country, city, codes):
                searchCriteria.selectedBrandIds = Set(codes)
                if let city {
                    searchCriteria.label = city
                    let place = try? await searchEnvironment.suggestionService.suggestions(for: city)
                    safeLet(place?.placeLocation?.coordinate, place?.distance) {
                        searchCriteria.searchFactor = .coordinate(center: $0, distance: $1)
                        if let cityName = place?.placeLocation?.city {
                            searchCriteria.label = cityName
                        } else if let address = place?.placeLocation?.address {
                            searchCriteria.label = address
                        }
                        searchCriteria.sortOption = .distance
                    }
                } else if let countryCode = country {
                    await searchWithCountry(countryCode)
                } else {
                    if CoreLocationService.default.authorizationStatus.isLocationAuthorized {
                        searchCriteria.searchFactor = .nearby()
                        searchCriteria.label = LocalizedStringResource.SearchResultsScreen.nearby.toString()
                        searchCriteria.sortOption = .distance
                    } else {
                        searchCriteria.searchFactor = .coordinate(center: .shanghaiCenter)
                        searchCriteria.label = LocalizedStringResource.SearchResultsScreen.shanghai.toString()
                        searchCriteria.sortOption = .distance
                    }
                }
            case .none:
                if CoreLocationService.default.authorizationStatus.isLocationAuthorized {
                    searchCriteria.searchFactor = .nearby()
                    searchCriteria.label = LocalizedStringResource.SearchResultsScreen.nearby.toString()
                    searchCriteria.sortOption = .distance
                } else {
                    searchCriteria.searchFactor = .coordinate(center: .shanghaiCenter)
                    searchCriteria.label = LocalizedStringResource.SearchResultsScreen.shanghai.toString()
                    searchCriteria.sortOption = .distance
                }
            }
            
            // Category Search
            parameter.facets.map {
                viewModel.filterOption.selectedFacetIds = Set($0)
                searchCriteria.sortOption = .guestRating
            }
        }
    }
    
    func tearDownAfterSearch() async throws {
        switch searchDeepLinkEnvironment.deeplinkResource?.searchResultsParameter?.queryType {
        case .properties:
            if propertyIds.count == 1,
               let id = propertyIds.first,
               let label = try await sharedEnvironment.propertyStore.propertyOnMainContext(for: id).name
            {
                searchCriteriaEnvironment.displayedLabel = label
            }
        default: break
        }
    }
    
    func fetchRates() async {
        do {
            propertyIds = []
            viewModel.dataState = .loading
            
            let lowestRates = try await searchEnvironment.rateService.getLowestRates(
                for: authEnvironment.altCustomerId,
                searchCriteria: searchCriteriaEnvironment.searchCriteria,
            )
            
            viewModel.filterOption.resetSelectedRanges()
            
            propertyIds = lowestRates.map(\.propertyId)
            map(rates: lowestRates)
            
            try await tearDownAfterSearch()
        } catch {
            viewModel.dataState = .failed(error)
        }
    }
    
    func map(rates: [SearchLowestRate]) {
        Task {
            do {
                let calculatedRates = rates.map { searchLowestRate in
                    SearchLowestRate(
                        propertyId: searchLowestRate.propertyId,
                        rates: searchLowestRate.rates.map { rate in
                            if case let .points(points) = rate.mode {
                                var newAmount = points.amount * searchCriteriaEnvironment.searchCriteria.roomsAndGuests.roomsCount
                                return Rate(
                                    category: rate.category,
                                    mode: .points(.init(amount: newAmount)),
                                    status: rate.status
                                )
                            } else {
                                return rate
                            }
                        },
                        distance: searchLowestRate.distance
                    )
                }
                
                let currency = searchCriteriaEnvironment.searchCriteria.currency ?? "CNY"
                
                var currencyConvertedRates: [SearchLowestRate] = []
                for rate in calculatedRates {
                    let convertedRate = await SearchLowestRate(
                        propertyId: rate.propertyId,
                        rates: rate.rates.converted(to: currency, with: sharedEnvironment.newCurrencyExchanger),
                        distance: rate.distance
                    )
                    currencyConvertedRates.append(convertedRate)
                }
                
                let items = try currencyConvertedRates.enumerated().map {
                    let persistentIdentifier = try sharedEnvironment.propertyStore.persistentIdentifier(for: $0.element.propertyId)
                    return SearchResults.Item(
                        propertyId: $0.element.propertyId,
                        propertyPersistentId: persistentIdentifier,
                        lowestRates: $0.element.rates,
                        distance: $0.element.distance
                    )
                }
                
                // If new properties not exist in DB, fetch the basic info firstly,
                // as brand info is required for map pin functionality
                if let newPropertyIds = try? sharedEnvironment.propertyStore.propertiesOnMainContext(for: items.map(\.propertyPersistentId)).filter { $0.brand == nil }.map(\.id), !newPropertyIds.isEmpty {
                    debugPrint("New properties detected: " + newPropertyIds.formatted(.list(type: .and)))
                    let _ = try? await sharedEnvironment.propertyStore.fetchBasicInfo(for: Set(newPropertyIds.uniqued()))
                }
                
                setDisplayItems(items)
                viewModel.dataState = .success(items)
                
                if let selectedItem = searchEnvironment.selectedItem,
                   let item = items.first { $0.propertyId == selectedItem.propertyId } {
                       searchEnvironment.selectedItem = selectedItem
                   }
            } catch {
                viewModel.dataState = .failed(error)
            }
        }
    }
    
    func setDisplayItems(_ items: [SearchResults.Item]) {
        do {
            let properties = try sharedEnvironment.propertyStore.propertiesOnMainContext(for: items.map(\.propertyPersistentId))
            viewModel.setDisplayItems(items, searchCriteria: searchCriteriaEnvironment.searchCriteria, properties: properties)
        } catch {
            debugPrint("error shouldn't happen")
        }
    }
}

extension [Rate] {
    func converted(to targetCurrency: String, with currencyExchanger: CurrencyExchanger) async -> Self {
        var rates: Self = []
        for rate in self {
            switch rate.mode {
            case let .cash(cash):
                let cash = await cash.converted(to: targetCurrency, with: currencyExchanger)
                rates.append(
                    Rate(
                        category: rate.category,
                        mode: .cash(cash),
                        status: rate.status
                    )
                )
            default:
                rates.append(rate)
            }
        }
        return rates
    }
}

extension Rate.Cash {
    func converted(to targetCurrency: String, with currencyExchanger: CurrencyExchanger) async -> Self {
        await .init(
            net: net.converted(to: targetCurrency, with: currencyExchanger),
            total: total.converted(to: targetCurrency, with: currencyExchanger)
        )
    }
}

extension Rate.Cash.MonetaryAmount {
    func converted(to targetCurrency: String, with currencyExchanger: CurrencyExchanger) async -> Self {
        do {
            let convertedAmount = try await currencyExchanger.exchange(from: amount, currency: currency, to: targetCurrency)
            return .init(amount: convertedAmount, currency: targetCurrency)
        } catch {
            return self
        }
    }
}

struct OffsetViewModifier: ViewModifier {
    @Observable
    class OffsetValue {
        var y: CGFloat = 0
    }

    let value: OffsetValue
    
    func body(content: Content) -> some View {
        content
            .offset(y: value.y)
    }
}
