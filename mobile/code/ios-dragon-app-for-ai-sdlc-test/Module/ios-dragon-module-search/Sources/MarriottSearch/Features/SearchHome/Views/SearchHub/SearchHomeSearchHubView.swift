//
//  SearchHomeSearchHubView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import CommonData
import CommonUI
import Common
import CoreLocation

extension SearchHome {
    struct SearchHubView: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchDeepLinkEnvironment.self) var searchDeepLinkEnvironment: SearchDeepLinkEnvironment
        @Environment(\.colorScheme) var colorScheme
        @Environment(\.loyaltyTier) var loyaltyTier
        @Environment(\.navControl) var navControl
        @Environment(\.analytics) var tracker: AnalyticsProvider
        
        @State var isExpanded = false
        @State var isPresntSpecialRate = false
        @State var isRoomsAndGuestsSheetPresented: Bool = false
        @State var shouldShowCalendar = false
        @State var isSuggestionSheetPresented: Bool = false
        
        @State var tempSearchCriteriaEnvironment: SearchCriteriaEnvironment = SearchCriteriaEnvironment(searchCriteria: .shanghai)
        var searchCriteria: NewSearchCriteria {
            tempSearchCriteriaEnvironment.searchCriteria
        }
        
        @State var screenId = UUID()
        
        private var signedIn: Bool {
            sharedEnvironment.loyaltyInfo != nil
        }
        
        var body: some View {
            VStack(spacing: 0) {
                signOutHeaderRow
                VStack(spacing: 0) {
                    signInHeaderRow
                    if isExpanded {
                        expandedView
                    } else {
                        collapsedView
                    }
                    footerRow
                }
                .foregroundStyle(textColor)
                .background(background)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.xSmall))
                .shadow(type: .shadow02)
                .if(!signedIn) {
                    $0.border(
                        .theme.border.cardTransparent,
                        borderStyle: .borderStyleSolid,
                        borderWidth: .borderWidthThin,
                        borderRadius: .borderRadiusXSmall
                    )
                }
            }
            .if(signedIn){
                $0.border(
                    .theme.border.cardTransparent,
                    borderStyle: .borderStyleSolid,
                    borderWidth: .borderWidthThin,
                    borderRadius: .borderRadiusXSmall
                )
            }
            .onChange(of: searchEnvironment.specialRateOptionsStore.selectedOptions, initial: false) { _, newValue in
                tempSearchCriteriaEnvironment.searchCriteria.rateCategories = newValue.map(\.category)
            }
            .onChange(of: searchEnvironment.selectLocation, initial: false) { _, newValue in
                guard let newValue else { return }
                
                tempSearchCriteriaEnvironment.searchCriteria =  newValue.updateSearchCriteria(tempSearchCriteriaEnvironment.searchCriteria)
                
                presentSuggestion()
                searchEnvironment.selectLocation = nil
            }
            .taskOnChange(of: searchDeepLinkEnvironment.deeplinkResource) { _, newValue in
                await handleDeeplink(newValue)
            }
            .taskOnChange(of: searchEnvironment.recentSeachStore.seaches.first, initial: true) { _, newValue in
                resetSearchCriteria(search: newValue, authorizationStatus: CoreLocationService.default.authorizationStatus)
            }
            .taskOnChange(of: CoreLocationService.default.authorizationStatus, initial: true) { _, newValue in
                resetSearchCriteria(search: searchEnvironment.recentSeachStore.seaches.first, authorizationStatus: newValue)
            }
            .sheet(isPresented: $shouldShowCalendar) {
                CalendarDayRatePicker(calendarService: searchEnvironment.calendarService,
                                      rateService: searchEnvironment.rateService)
                    .snackbarContainer()
                    .environment(tempSearchCriteriaEnvironment)
            }
            .onDisappear {
                screenId = UUID()
            }
            .trackViewAnalytics(for: .onAppear) {
                SearchAnalytics.SearchHub.screenViewed(loggedIn: signedIn)
            }
        }
        
        var iconColor: ThemeStyleToken.Icon {
            if loyaltyTier?.isPremiumTier == true {
                .defaultInverse
            } else {
                .alternate
            }
        }
        
        var textColor: ThemeStyle {
            if loyaltyTier?.isPremiumTier == true {
                .theme.text.defaultInverse
            } else {
                .theme.text.default
            }
        }
        
        /// Selected special-rate / use-points color: light coral on Ti/Amb, attention elsewhere.
        var selectedRatesTextColor: ThemeStyle {
            if loyaltyTier?.isPremiumTier == true {
                .theme.icon.decorative
            } else {
                .theme.text.attention
            }
        }
        
        var datesFormat: Date.FormatStyle {
            isExpanded
                ? .dateTime.month().day().weekday()
                : .dateTime.month().day()
        }
        
        @ViewBuilder
        var signInHeaderRow: some View {
            if let loyaltyInfo = sharedEnvironment.loyaltyInfo {
                LoyaltyHeader(loyaltyInfo: loyaltyInfo)
            }
        }
        
        @ViewBuilder
        var signOutHeaderRow: some View {
            if !signedIn {
                GuestHeader()
                    .padding(.horizontal, .space.large)
            }
        }
        
        @ViewBuilder
        var collapsedView: some View {
            HStack(spacing: .space.large) {
                locationRow
                verticalDivider
                datesRow
            }
            .searchHubContentPadding()
            .frame(height: SearchHubLayout.inputRowHeight)
            .frame(maxWidth: .infinity)
        }
        
        @ViewBuilder
        var expandedView: some View {
            VStack(spacing: 0) {
                locationRow
                divider
                datesRow
                divider
                roomsAndGuestsRow
                divider
                ratesRow
            }
            .searchHubContentPadding()
        }
        
        @ViewBuilder
        var divider: some View {
            if loyaltyTier?.isPremiumTier == true {
                Color.white.opacity(0.2)
                    .frame(height: 1)
                    .frame(maxWidth: .infinity)
            } else {
                HorizontalDivider()
            }
        }
        
        @ViewBuilder
        var verticalDivider: some View {
            Group {
                if loyaltyTier?.isPremiumTier == true {
                    Color.white.opacity(0.2)
                        .frame(width: 1)
                } else {
                    VerticalDivider()
                }
            }
            .frame(height: SearchHubLayout.verticalDividerHeight)
        }
        
        var locationRow: some View {
            Button {
                searchEnvironment.selectLocation = .init()
                let event = SearchAnalytics.SearchHub.locationCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil)
                tracker.track(event: event)
            } label: {
                HStack(spacing: .space.medium) {
                    if isExpanded {
                        Image.icon(.hospitality(type: .location), size: .small, color: iconColor)
                    }
                    Text(verbatim: tempSearchCriteriaEnvironment.displayedLabel ?? tempSearchCriteriaEnvironment.searchCriteria.label)
                        .textStyle(.subtitleSmall)
                        .lineLimit(1)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    if isExpanded {
                        LocationAuthReaderView { proxy in
                            Button {
                                Task {
                                    let status = try await proxy.requestPermission()
                                    guard status.isLocationAuthorized else { return }
                                    tempSearchCriteriaEnvironment.searchCriteria.label = LocalizedStringResource.locationNearBy.toString()
                                    tempSearchCriteriaEnvironment.searchCriteria.searchFactor = .nearby()
                                }
                                let event = SearchAnalytics.SearchHub.nearbyCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil,
                                                                                locationAccessEnabled: CoreLocationService.default.authorizationStatus.isLocationAuthorized)
                                tracker.track(event: event)
                            } label: {
                                Image.icon(.china(type: .locate), size: .small, color: .decorative)
                            }
                        }
                    }
                }
                .searchHubRowLabelLayout()
            }
            .searchHubInputRowLayout(isExpanded: isExpanded)
        }
        
        @ViewBuilder
        var datesRow: some View {
            Button {
                shouldShowCalendar = true
                let event = SearchAnalytics.SearchHub.datesCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil)
                tracker.track(event: event)
            } label: {
                HStack(spacing: .space.medium) {
                    if isExpanded {
                        Image.icon(.hospitality(type: .calendar), size: .small, color: iconColor)
                    }
                    Text(searchCriteria.dates.checkIn.formatted(datesFormat))
                        .textStyle(.bodySmall)
                        .fixedSize()
                    Image.icon(.system(type: .arrow_forward), size: .small, color: iconColor)
                    Text(searchCriteria.dates.checkOut.formatted(datesFormat))
                        .textStyle(.bodySmall)
                        .fixedSize()
                    if isExpanded, searchCriteria.dates.isFlexible {
                        Text(.searchCriteriaFlexibleDates)
                            .textStyle(.bodySmall)
                            .fixedSize()
                    }
                    Spacer()
                }
                .searchHubRowLabelLayout()
            }
            .searchHubInputRowLayout(isExpanded: isExpanded)
        }
        
        var roomsAndGuestsRow: some View {
            Button {
                isRoomsAndGuestsSheetPresented = true
                let event = SearchAnalytics.SearchHub.roomsGuestsPetsCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil)
                tracker.track(event: event)
            } label: {
                HStack(spacing: .space.medium) {
                    Image.icon(.system(type: .sign_in), size: .small, color: iconColor)
                    Text(verbatim: searchCriteria.roomsAndGuests.formatted())
                        .textStyle(.bodySmall)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .searchHubRowLabelLayout()
            }
            .searchHubInputRowLayout(isExpanded: true)
            .sheetAdaptable(isPresented: $isRoomsAndGuestsSheetPresented) {
                RoomGuestSelectionView(
                    roomsAndGuests: searchCriteria.roomsAndGuests,
                    onApply: { result in
                        tempSearchCriteriaEnvironment.searchCriteria.roomsAndGuests = result
                        isRoomsAndGuestsSheetPresented = false
                    },
                    onDismiss: { _ in
                        isRoomsAndGuestsSheetPresented = false
                    }
                )
                .environment(tempSearchCriteriaEnvironment)
            }
        }
        
        var ratesRow: some View {
            HStack(spacing: .space.medium) {
                Button {
                    isPresntSpecialRate.toggle()
                    let event = SearchAnalytics.SearchHub.specialPriceCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil)
                    tracker.track(event: event)
                } label: {
                    HStack(spacing: .space.small) {
                        Text(.searchhubRatesSpecialRate)
                            .textStyle(.buttonSmall)
                        Image.icon(.system(type: searchCriteria.hasSpecialRates ? .check : .plus), size: .small)
                    }
                    .foregroundStyle(searchCriteria.hasSpecialRates ? AnyShapeStyle(selectedRatesTextColor) : AnyShapeStyle(textColor))
                    .frame(maxWidth: .infinity)
                }
                .textStyle(.buttonSmall)
                .sheetAdaptable(isPresented: $isPresntSpecialRate) {
                    SpecialRate.SheetView(
                        selectedCategories: searchCriteria.rateCategories,
                        onApply: { result in
                            tempSearchCriteriaEnvironment.searchCriteria.rateCategories = result
                            isPresntSpecialRate = false
                        }
                    )
                }
                
                verticalDivider
                
                Button {
                    tempSearchCriteriaEnvironment.searchCriteria.isUsePoints.toggle()
                } label: {
                    HStack(spacing: .space.small) {
                        if let loyaltyInfo = sharedEnvironment.loyaltyInfo,
                           loyaltyInfo.freeNightAwardsCount > 0 {
                            Text(.searchhubRatesUsePointsAndRewards)
                        } else {
                            Text(.searchhubRatesUsePoints)
                        }
                        if searchCriteria.isUsePoints {
                            Image.icon(.system(type: .check), size: .small)
                        }
                    }
                    .foregroundStyle(searchCriteria.isUsePoints ? AnyShapeStyle(selectedRatesTextColor) : AnyShapeStyle(textColor))
                    .frame(maxWidth: .infinity)
                }
                .textStyle(.buttonSmall)
                .trackFirstInteractionAnalytics(for: .onTap,
                                                event: SearchAnalytics.SearchHub.usePointsCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil))
                .id(screenId)
            }
            .searchHubInputRowLayout(isExpanded: true)
        }
        
        @ViewBuilder
        var footerRow: some View {
            var isSepcialRateSelected: Bool {
                searchCriteria.hasSpecialRates || searchCriteria.isUsePoints
            }
            HStack(spacing: .space.large) {
                Button {
                    withAnimation {
                        isExpanded.toggle()
                    }
                    let event = isExpanded ? SearchAnalytics.SearchHub.expandCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil) : SearchAnalytics.SearchHub.collapseCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil)
                    tracker.track(event: event)
                } label: {
                    var iconColor: ThemeStyleToken.Icon {
                        switch loyaltyTier {
                        case .member:
                                .basic
                        case .silver:
                                .silver
                        case .gold:
                                .gold
                        case .platinum:
                                .platinum
                        case .titanium:
                                .defaultInverse
                        case .ambassador:
                                .defaultInverse
                        default:
                                .default
                        }
                    }
                    Image.icon(.system(type: .arrow_up), size: .medium, color: isSepcialRateSelected ? .decorative : iconColor)
                        .frame(width: 40, height: 40)
                        .rotationEffect(.degrees(isExpanded ? 0 : 180))
                        .background {
                            if isSepcialRateSelected {
                                var color: AnyShapeStyle {
                                    if loyaltyTier?.isPremiumTier == true {
                                        AnyShapeStyle(.white.opacity(0.1))
                                    } else {
                                        colorScheme == .dark ? AnyShapeStyle(.white.opacity(0.1)) : AnyShapeStyle(.theme.background.base)
                                    }
                                }
                                Circle()
                                    .fill(color)
                            }
                        }
                        .transition(.opacity)
                        .animation(.easeInOut, value: isSepcialRateSelected)
                }
                PrimaryButton(
                    searchCriteria.isUsePoints ? .searchhubFindHotelsWithPoints : .searchhubFindHotels,
                    type: .mediumFlex,
                    isTier: true,
                    action: {
                        search()
                        let event = SearchAnalytics.SearchHub.findHotelsCTA(loggedIn: sharedEnvironment.loyaltyInfo != nil,
                                                                            bookWithPoints: searchCriteria.isUsePoints)
                        tracker.track(event: event)
                    }
                )
                .id(searchCriteria.isUsePoints ? "searchWithPointsButton" : "searchButton")
            }
            .safeAreaPadding(.top, .space.medium)
            .safeAreaPadding([.horizontal, .bottom], .space.large)
        }
        
        @ViewBuilder
        var background: some View {
            let shape = RoundedRectangle(cornerRadius: .borderRadius.xSmall)
            switch sharedEnvironment.loyaltyInfo?.tierLevel {
            case .titanium:
                shape
                    .fill(
                        LinearGradient(
                            colors: [
                                Color(red: 0.16, green: 0.08, blue: 0.11),
                                Color(red: 0.26, green: 0.12, blue: 0.18)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .strokeBorder(.theme.border.cardTransparent, lineWidth: 1)
                    .overlay(alignment: .bottom) {
                        Image("SearchHub/backgroundPattern", bundle: .module)
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                    }
            case .ambassador:
                shape
                    .fill(
                        LinearGradient(
                            colors: [
                                Color(red: 0.11, green: 0.12, blue: 0.13),
                                Color(red: 0.24, green: 0.23, blue: 0.25)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .strokeBorder(.theme.border.cardTransparent, lineWidth: 1)
                    .overlay(alignment: .bottom) {
                        Image("SearchHub/backgroundPattern", bundle: .module)
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                    }
            default:
                shape
                    .fill(.theme.background.content)
                    .strokeBorder(.theme.border.cardTransparent, lineWidth: 1)
            }
        }
        
        func resetSearchCriteria(search: RecentSearchStore.Search?, authorizationStatus: CLAuthorizationStatus) {
            var newSearchCriteria: NewSearchCriteria = {
                if let search {
                    return NewSearchCriteria(search: search)
                } else if authorizationStatus.isLocationAuthorized {
                    var searchCriteria = NewSearchCriteria.shanghai
                    searchCriteria.label = LocalizedStringResource.locationNearBy.toString()
                    searchCriteria.searchFactor = .nearby()
                    return searchCriteria
                } else {
                    return NewSearchCriteria.shanghai
                }
            }()
            newSearchCriteria.rateCategories = searchEnvironment.specialRateOptionsStore.selectedOptions.map(\.category)
            newSearchCriteria.dates.fixDatesToTodayIfNeeded()
            
            tempSearchCriteriaEnvironment.searchCriteria = newSearchCriteria
        }
        
        func presentSuggestion() {
            searchEnvironment.sheet = .location(
                searchCriteriaEnvironment: tempSearchCriteriaEnvironment
            ) {
                let criteria = tempSearchCriteriaEnvironment.searchCriteria
                if criteria.isRecentlySearch(in: searchEnvironment.recentSeachStore)
                    || (criteria.isNearbySearch && criteria.preferedDisplayMode == .map) {
                    search()
                }
            }
        }
        
        func search() {
            defer {
                if tempSearchCriteriaEnvironment.searchCriteria.isNearbySearch {
                    resetSearchCriteria(
                        search: searchEnvironment.recentSeachStore.seaches.first,
                        authorizationStatus: CoreLocationService.default.authorizationStatus
                    )
                }
            }
            
            searchCriteriaEnvironment.searchCriteria = tempSearchCriteriaEnvironment.searchCriteria
            
            navControl.push(SearchDestination.searchResult)
            Task {
                try await sharedEnvironment.newCurrencyExchanger.fetchRates()
            }
        }
    }
}

private enum SearchHubLayout {
    static let inputRowHeight: CGFloat = 52
    static let verticalDividerHeight: CGFloat = 24
}

private extension View {
    func searchHubContentPadding() -> some View {
        padding(.horizontal, .space.large)
    }

    @ViewBuilder
    func searchHubInputRowLayout(isExpanded: Bool) -> some View {
        if isExpanded {
            frame(height: SearchHubLayout.inputRowHeight, alignment: .center)
        } else {
            self
        }
    }

    func searchHubRowLabelLayout() -> some View {
        frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }
}

private extension SearchHome.SearchHubView {
    
    func handleDeeplink(_ deeplinkResource: DeeplinkResource?) async {
        guard let deeplinkResource else { return }
        if sharedEnvironment.loyaltyInfo != nil {
            guard let searchHubParameter = deeplinkResource.searchHubParameter else {
                return
            }
            navControl.popToRoot()
            isExpanded = true
            
            if let rooms = searchHubParameter.rooms {
                tempSearchCriteriaEnvironment.searchCriteria.roomsAndGuests.roomsCount = rooms
                
            }
            
            if let guests = searchHubParameter.guests {
                tempSearchCriteriaEnvironment.searchCriteria.roomsAndGuests.adultsCount = guests
            }
            
            if let specialRate = searchHubParameter.specialRate {
                tempSearchCriteriaEnvironment.searchCriteria.rateCategories = [.cluster(value: specialRate)]
            }
            
            if let dates = searchHubParameter.dates {
                tempSearchCriteriaEnvironment.searchCriteria.dates = .init(checkIn: dates.checkIn, checkOut: dates.checkOut)
            }
            
            switch searchHubParameter.queryType {
            case .country(let code):
                let place = try? await searchEnvironment.suggestionService.suggestions(for: code)
                safeLet(place?.placeLocation?.country, place?.placeLocation?.countryName) {
                    tempSearchCriteriaEnvironment.searchCriteria.searchFactor = .location(country: $0)
                    tempSearchCriteriaEnvironment.searchCriteria.label = $1
                }
            case .city(let code):
                let place = try? await searchEnvironment.suggestionService.suggestions(for: code)
                safeLet(place?.placeLocation?.coordinate, place?.distance) {
                    tempSearchCriteriaEnvironment.searchCriteria.searchFactor = .coordinate(center: $0, distance: $1)
                    if let cityName = place?.placeLocation?.city {
                        tempSearchCriteriaEnvironment.searchCriteria.label = cityName
                    } else if let address = place?.placeLocation?.address {
                        tempSearchCriteriaEnvironment.searchCriteria.label = address
                    }
                }
            case .properties(let array):
                guard let code = array.first else { return }
                if let propertyName = try? await sharedEnvironment.propertyStore.propertyOnMainContext(for: code).name {
                    tempSearchCriteriaEnvironment.searchCriteria.label = propertyName
                    tempSearchCriteriaEnvironment.searchCriteria.searchFactor = .properties(codes: [code])
                }
            case .brands, .none:
                return
            }
        }
        
        searchDeepLinkEnvironment.deeplinkResource = nil
    }
}

#Preview {
    SearchHome.SearchHubView()
}
