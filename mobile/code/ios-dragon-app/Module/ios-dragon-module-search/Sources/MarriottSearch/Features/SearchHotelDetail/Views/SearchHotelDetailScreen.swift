//
//  SearchHotelDetailScreen.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/16.
//  

import SwiftUI
import Common
import SwiftData
import CommonData
import CommonUI
import UXL

extension SearchHotelDetail {
    struct Screen: View {
        @Environment(\.dismiss) var dismiss
        @Environment(\.navControl) var navControl
        @Environment(\.authEnvironment) var authEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        
        @State private var brandTier: BrandTier? = nil
        @State private var showWishlistModal: Bool = false
        @State private var isInWishlist: Bool = false
        @State private var isRestaurantsShowing: Bool = false
        @State private var appLinkName: AppLinkName = .whatToExpectUrl
        
        @State private var viewTypes: [ViewType] = []
        @State private var notification: String?
        @State private var hotelAmenities: [HotelAmenity.AmenityItemGroup] = []
        @State private var discoverSections: [DiscoverSection] = []
        @State private var offers: [OffersSearchOffer] = []
        @State private var hotelGallery: [HotelGalleryImages] = []
        @State private var houseKeepingContent: String? = nil
        @State private var isRequestingRate: Bool = false
        
        @Query var properties: [Property]
        var property: Property? { properties.first }
        
        let propertyId: String
        
        init(propertyId: String) {
            self.propertyId = propertyId
            self._properties = Query(FetchDescriptor<Property>(
                predicate: #Predicate<Property> { property in
                    property.id.localizedStandardContains(propertyId)
                }
            ))
        }
        
        var body: some View {
            ZStack {
                if let property {
                    content(property)
                } else {
                    ProgressView()
                        .progressViewStyle(.circular)
                }
            }
            .oneTimeTask {
                if searchEnvironment.selectedItem == nil {
                    searchCriteriaEnvironment.searchCriteria = .shanghai
                }
                try? await fetchBasicInfo(propertyId: propertyId)
            }
            .onClose {
                searchEnvironment.selectedItem = nil
            }
            .trackViewAnalytics(for: .onAppear) {
                SearchAnalytics.HotelDetails.screenViewed
            }
        }
        
        @ViewBuilder
        func content(_ property: Property) -> some View {
            StickyMenuContainer(
                floatingContent: {
                    floatingNavBar
                },
                stickyContent: {
                    stickyNavBar(property: property)
                }
            ) {
                LazyVStack(alignment: .leading, spacing: .space.demiXLarge) {
                    ForEach(Array(viewTypes.enumerated()), id: \.offset) { (_, viewType) in
                        resolve(type: viewType, property: property)
                    }
                }
                .safeAreaPadding(.horizontal, .spaceRole.appMargin)
            }
            .wishlistFavorite(
                showWishlistModal: $showWishlistModal,
                isInWishlist: $isInWishlist,
                propertyId: propertyId
            )
            .safeAreaInset(edge: .bottom, spacing: 0) {
                footer
            }
            .hotelBrand(from: property.brand?.id)
            .toolbarVisibility(.hidden, for: .navigationBar)
            .hideBonvoyTabBar()
            .onAppear {
                searchEnvironment.recentViewedStore.addProperty(id: property.id)
            }
            .taskOnChange(of: property.messages, initial: true) { _, newValue in
                let alerts = newValue?.filter { message in
                    message.categoryTypes.contains { $0.code == "alerts" }
                }
                .compactMap {
                    if $0.text.isEmpty { return nil }
                    else { return $0.text }
                }
                .joined(separator: "\n\n")
                
                if alerts?.isEmpty == false {
                    notification = alerts
                }
            }
            .taskOnChange(of: property.restaurants, initial: true) { oldValue, newValue in
                let containsOnPropertyRestaurants = newValue?.contains { $0.onProperty } ?? false
                isRestaurantsShowing = containsOnPropertyRestaurants && !property.isRitzCarlton
            }
            .taskOnChange(of: property.media, initial: true) { _, newValue in
                guard let media = newValue else {
                    self.hotelGallery = []
                    return
                }
                
                let hotelGallery = ([(Property.Media.Category.preferred, media.primary)] + media.gallery.map { ($0.key, $0.value) })
                    .lazy
                    .sorted(by: { $0.0.sortPriority < $1.0.sortPriority })
                    .map { (categary, images) in
                        HotelGalleryImages(
                            category: categary,
                            title: categary.displayName,
                            images: images.compactMap(Property.MediaImage.init(origin:))
                        )
                    }
                await MainActor.run {
                    self.hotelGallery = hotelGallery
                }
            }
            .oneTimeTask {
                try? await updateProperty(property)
            }
        }
        
        var floatingNavBar: some View {
            HStack {
                SquareButton(icon: .system(type: .arrow_back)) {
                    dismiss()
                }
    
                Spacer()
                
                SquareButton(icon: favoriteIcon) {
                    showWishlistModal = true
                }.trackInteractionAnalytics(for: .onTap) {
                    SearchAnalytics.HotelDetails.addToWishlistCTA
                }
            }
            .safeAreaPadding(.horizontal, .spaceRole.appMargin)
        }
        
        @ViewBuilder
        func stickyNavBar(property: Property) -> some View {
            AppBar(
                title: property.name ?? "",
                leading: .back(action: dismiss.callAsFunction),
                actions: [
                    .icon(
                        isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline),
                        action: {
                            showWishlistModal = true
                        }
                    )
                ],
                isShowDivider: true
            )
        }
        
        @ViewBuilder
        fileprivate func resolve(type: ViewType, property: Property) -> some View {
            switch type {
            case .divider:
                HorizontalDivider()
            case .hero:
                let imageURLs = hotelGallery.flatMap(\.images).map(\.url)
                if let brandTier, brandTier == .luxury {
                    HeroView(
                        brandCode: property.brand?.id ?? "",
                        propertyId: property.id,
                        imageURLs: imageURLs
                    ) {
                        BasicInfoView(brandTier: brandTier, property: property)
                            .foregroundStyle(.theme.text.defaultInverse)
                    }
                    .containerRelativeFrame(.vertical)
                    .stickyTrigger(threshold: 0.2)
                    .onTapGesture {
                        navControl.push(SearchDestination.hotelImageGalleryScreen(property: property, selectedCategory: nil))
                    }
                } else {
                    HeroView(
                        brandCode: property.brand?.id ?? "",
                        propertyId: property.id,
                        imageURLs: imageURLs
                    )
                    .aspectRatio(375.0 / 432.0, contentMode: .fill)
                    .stickyTrigger(threshold: 0.3)
                    .onTapGesture {
                        navControl.push(SearchDestination.hotelImageGalleryScreen(property: property, selectedCategory: nil))
                    }
                }
            case .basicInfo:
                BasicInfoView(brandTier: brandTier, property: property)
                    .foregroundStyle(.theme.text.default)
            case .descriptions:
                DescriptionView(property.descriptions ?? [])
            case .contact:
                ContactView(property: property)
            case .gallery:
                if !hotelGallery.isEmpty {
                    ImageGalleryView(
                        models: {
                            hotelGallery.compactMap { gallery in
                                guard let url = gallery.images.first?.url else {
                                    return nil
                                }
                                return SearchHotelDetail.ImageGalleryView.Model(
                                    category: gallery.category,
                                    title: gallery.title,
                                    imageURL: url
                                )
                            }
                        }(),
                        onCategoryClicked: { c in
                            navControl.push(SearchDestination.hotelImageGalleryScreen(property: property, selectedCategory: c))
                        },
                        onCheckoutAllClicked: {
                            navControl.push(SearchDestination.hotelImageGalleryScreen(property: property, selectedCategory: nil))
                        }
                    )
                }
            case .notifications:
                if let notification {
                    NotificationView(message: notification)
                    HorizontalDivider()
                }
            case .dineAndDrink:
                //HotelDineAndDrinkSection(property: property)
                if isRestaurantsShowing {
                    DiningCarouselView(propertyRestaurants: property.restaurants ?? [])
                    HorizontalDivider()
                }
            case .planYourStay:
                PlanYourStayView(propertyId: property.id, appLinkName: appLinkName)
            case .discover:
                if !discoverSections.isEmpty {
                    DiscoverSectionView(discoverSections: discoverSections)
                }
            case .offers:
                if !offers.isEmpty {
                    OfferCarouselView(property: property, offers: offers)
                    HorizontalDivider()
                }
            }
        }
        
        var targetRateStatus: Rate.Status {
            if let targetRate = searchEnvironment.selectedItem?.lowestRates.targetRate(isUsePoints: searchCriteriaEnvironment.searchCriteria.isUsePoints),
               let property,
               let openingDate = property.openingDate?.parsedDate,
               let isBookable = property.isBookable {
                // Ignore status code, shadow same logic as global iOS
                if searchCriteriaEnvironment.searchCriteria.dates.checkIn.compare(openingDate) == .orderedAscending {
                    return .openingSoon
                } else if !isBookable {
                    return .callToBook
                } else {
                    return targetRate.status
                }
            }
            return .soldOut
        }
        
        @ViewBuilder
        var footer: some View {
            VStack(spacing: .space.large) {
                if isRequestingRate {
                    loadingButton
                } else {
                    if searchEnvironment.selectedItem == nil {
                        checkAvailabilityButton
                    } else {
                        switch targetRateStatus {
                        case .availableForSale, .success:
                            HStack(spacing: .space.small) {
                                rateInfoView
                                if searchCriteriaEnvironment.searchCriteria.dates.isFlexible {
                                    checkDatesButton
                                } else {
                                    checkRoomsButton
                                }
                            }
                        case .soldOut:
                            soldOutText
                            checkDatesButton
                        case .closedDueToMaxOcc, .maxOccupancy:
                            maxOccupancyText
                            editGuestsButton
                        case .callToBook:
                            callToBookButton
                        case .openingSoon:
                            openingSoonText
                            checkDatesButton
                        case .unavailable, .notAvailable, .notBookable, .larFailed:
                            checkRoomsButton
                        }
                    }
                }
            }
            .animation(.smooth, value: searchEnvironment.selectedItem)
            .appMargin()
            .padding(.vertical, .space.large)
            .background(.theme.background.content)
            .overlay(alignment: .top) {
                HorizontalDivider()
            }
        }
        
        @ViewBuilder
        var rateInfoView: some View {
            if let lowestRates = searchEnvironment.selectedItem?.lowestRates {
                VStack(alignment: .leading, spacing: .space.medium) {
                    if searchCriteriaEnvironment.searchCriteria.isUsePoints, let lowestPoints = lowestRates.lowestPoints {
                        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                            Text(lowestPoints.amount, format: .number)
                                .textStyle(.priceActive)
                                .foregroundStyle(.theme.text.default)
                            Text(.searchResultsStartFromPointsPerStay)
                                .textStyle(.priceCurrencyActive)
                                .foregroundStyle(.theme.text.default)
                        }
                    } else {
                        var monetary: Rate.Cash.MonetaryAmount? {
                            if searchCriteriaEnvironment.searchCriteria.includeTaxAndFees {
                                lowestRates.lowestCash?.total
                            } else {
                                lowestRates.lowestCash?.net
                            }
                        }
                        if let monetary {
                            HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                                HStack(spacing: 0) {
                                    Text(ExchangeableCurrency(code: monetary.currency).symbol)
                                    Text(monetary.amount.roundedIntValue, format: .number)
                                }
                                .textStyle(.priceActive)
                                .foregroundStyle(.theme.text.default)
                                
                                Text(.searchResultsStartFromCashPerNight(currency: monetary.currency))
                                    .textStyle(.priceCurrencyActive)
                                    .foregroundStyle(.theme.text.default)
                            }
                            if searchCriteriaEnvironment.searchCriteria.includeTaxAndFees {
                                Text(.searchResultsCardIncludeTaxAndFees)
                                    .textStyle(.buttonSmall)
                                    .foregroundStyle(.theme.text.alternate)
                            }
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        
        @ViewBuilder
        var openingSoonText: some View {
            if let openingDate = property?.openingDate?.parsedDate {
                Text(.searchResultsOpeningSoon(openingDate: openingDate.formatted(.dateTime.year().month())))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
        
        @ViewBuilder
        var maxOccupancyText: some View {
            if let maxNumberInRooms = property?.maxNumberInRooms {
                Text(.searchResultsMaxGuestCount(count: maxNumberInRooms))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
        
        var soldOutText: some View {
            Text(.searchResultsSoldOut)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
        }
        
        var callToBookButton: some View {
            PrimaryButton(.searchResultsCallToBook) {
                if let phone = property?.contact?.phoneNumber {
                    if let url = URL(string: "tel://\(phone)") {
                        UIApplication.shared.open(url)
                    }
                }
            }
        }
        
        var checkDatesButton: some View {
            PrimaryButton(.searchResultsCheckDates) {
                searchEnvironment.sheet = .calendar(propertyId: propertyId) { checkInDate, checkOutDate, _ in
                    searchCriteriaEnvironment.searchCriteria.dates.checkIn = checkInDate
                    searchCriteriaEnvironment.searchCriteria.dates.checkOut = checkOutDate
                    navControl.push(SearchDestination.roomList(propertyId: propertyId))
                    return nil
                }
            }
        }
        
        var editGuestsButton: some View {
            PrimaryButton(.searchResultsEditGuests) {
                searchEnvironment.sheet = .roomsAndGuests(
                    roomsAndGuests: searchCriteriaEnvironment.searchCriteria.roomsAndGuests,
                    onApply: { result in
                        searchCriteriaEnvironment.searchCriteria.roomsAndGuests = result
                        searchEnvironment.sheet = nil
                        refreshRate()
                    },
                    onDismiss: { _ in
                        searchEnvironment.sheet = nil
                    }
                )
            }
        }
        
        var loadingButton: some View {
            PrimaryButton("", isLoading: true, action: {})
                .disabled(true)
        }
        
        var checkAvailabilityButton: some View {
            PrimaryButton(.searchResultsCheckAvailability) {
                searchEnvironment.sheet = .calendar(propertyId: propertyId) { checkInDate, checkOutDate, _ in
                    searchCriteriaEnvironment.searchCriteria.dates.checkIn = checkInDate
                    searchCriteriaEnvironment.searchCriteria.dates.checkOut = checkOutDate
                    navControl.push(SearchDestination.roomList(propertyId: propertyId))
                    return nil
                }
            }
        }
        
        var checkRoomsButton: some View {
            PrimaryButton(.searchResultsCheckRooms) {
                if let groupContext = searchEnvironment.selectedItem?.groupBookingContext {
                    navControl.push(
                        SearchDestination.groupBookingRoomList(
                            propertyId: propertyId,
                            context: groupContext
                        )
                    )
                } else {
                    navControl.push(SearchDestination.roomList(propertyId: propertyId))
                }
            }
        }
        
        func refreshRate() {
            if let currentSelectedItem = searchEnvironment.selectedItem {
                searchEnvironment.selectedItem = nil
                isRequestingRate = true
                var currentSearchCriteria = searchCriteriaEnvironment.searchCriteria
                // Convert to property ID search, locally
                currentSearchCriteria.searchFactor = .properties(codes: [currentSelectedItem.propertyId])
                Task {
                    let searchResults = try await searchEnvironment.rateService.getLowestRates(for: authEnvironment.altCustomerId, searchCriteria: currentSearchCriteria)
                    
                    let calculatedRates = searchResults.map { searchLowestRate in
                        SearchLowestRate(
                            propertyId: searchLowestRate.propertyId,
                            rates: searchLowestRate.rates.map { rate in
                                if case let .points(points) = rate.mode {
                                    var newAmount = points.amount * currentSearchCriteria.roomsAndGuests.roomsCount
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
                    
                    let currency = currentSearchCriteria.currency ?? "CNY"
                    
                    var currencyConvertedRates: [SearchLowestRate] = []
                    for rate in calculatedRates {
                        let convertedRate = await SearchLowestRate(
                            propertyId: rate.propertyId,
                            rates: rate.rates.converted(to: currency, with: sharedEnvironment.newCurrencyExchanger),
                            distance: rate.distance
                        )
                        currencyConvertedRates.append(convertedRate)
                    }
                    
                    if let lowestRates = currencyConvertedRates.first?.rates {
                        // Set back to env
                        searchEnvironment.selectedItem = SearchResults.Item(
                            propertyId: currentSelectedItem.propertyId,
                            propertyPersistentId: currentSelectedItem.propertyPersistentId,
                            lowestRates: lowestRates,
                            distance: currentSelectedItem.distance,
                            bookingEndDate: currentSelectedItem.bookingEndDate
                        )
                        isRequestingRate = false
                    }
                }
            }
        }
        
        private func populateRegularAmenities(property: Property) {
            var sections: [DiscoverSection] = []
            
            /// Amenities
            if !hotelAmenities.isEmpty {
                sections.append(
                    DiscoverSection(
                        type: .amenities,
                        icon: .hospitality(type: .amenities),
                        title: .HotelDetail.discoverAmenities,
                        action: { navControl in
                            navControl.navigateToAmenitiesList(property: property)
                        }
                    )
                )
            }
            
            ///  Dining
            if (!(property.restaurants ?? []).isEmpty && property.isRitzCarlton) {
                sections.append(
                    DiscoverSection(
                        type: .dining,
                        icon: .hospitality(type: .dining),
                        title: .HotelDetail.discoverDineAndDrink,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToDiningList(restaurants: property.restaurants ?? [])
                        }
                    )
                )
            }

            /// Fitness
            let isFinessAvailable = !(property.fitness ?? []).isEmpty
            let isSwimmingAvailable = (property.swimming ?? []).contains(where: { $0.onProperty ?? false })
            if (isFinessAvailable || isSwimmingAvailable) {
                sections.append(
                    DiscoverSection(
                        type: .fitness,
                        icon: .hospitality(type: .fitness_center),
                        title: .HotelDetail.discoverFitness,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToFitness(property: property)
                        }
                    )
                )
            }

            // Spa
            if (!(property.spa ?? []).isEmpty) {
                sections.append(
                    DiscoverSection(
                        type: .spa,
                        icon: .hospitality(type: .spa),
                        title: .HotelDetail.discoverSpa,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToSpa(property: property)
                        }
                    )
                )
            }

            if let houseKeepingContent {
                sections.append(
                    DiscoverSection(
                        type: .housekeeping,
                        icon: .hospitality(type: .maid_service),
                        title: .HotelDetail.housekeepingTitle,
                        action: { navControl in
                            navControl.navigateToHousekeeping(content: houseKeepingContent)
                        }
                    )
                )
            }

            // Attractions
            if ((property.attractions ?? []).contains(where: { $0.name.nilIfEmpty() != nil })) {
                sections.append(
                    DiscoverSection(
                        type: .attractions,
                        icon: .hospitality(type: .iconic_landmark),
                        title: .HotelDetail.discoverAttractions,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToAttractions(property: property)
                        }
                    )
                )
            }
            
            // Parking
            if (!(property.transportation ?? []).isEmpty) {
                sections.append(
                    DiscoverSection(
                        type: .parking,
                        icon: .hospitality(type: .transportation),
                        title: .HotelDetail.discoverParkingTransportation,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToTransportation(property: property)
                        }
                    )
                )
            }
 
            /// Accessibility
            func validAttribute(_ attribute: Property.Attribute) -> Bool {
                attribute.category == "Accessibility" && (
                    (attribute.groupName?.nilIfEmpty() != nil) ||
                    (attribute.name?.nilIfEmpty() != nil) ||
                    (attribute.typeDescription?.nilIfEmpty() != nil)
                )
            }
            if ((property.attributes ?? []).contains(where: validAttribute(_:))) {
                sections.append(
                    DiscoverSection(
                        type: .accessibility,
                        icon: .hospitality(type: .accessibility),
                        title: .HotelDetail.discoverAccessibility,
                        action: { navControl in
                            // TODO:
                            navControl.navigateToAccessibility(property: property)
                        }
                    )
                )
            }
            self.discoverSections = sections
        }
    }
}

extension SearchHotelDetail.Screen {
    func fetchBasicInfo(propertyId: String) async throws {
        try await sharedEnvironment.propertyStore.fetchBasicInfo(for: propertyId)
    }
    
    func updateProperty(_ property: Property) async throws {
        let tier = (property.brand?.id).flatMap(Brand.init(rawValue:))?.tier
        if let tier {
            brandTier = tier
        }
        viewTypes = (tier == .luxury) ? ViewType.luxuryViewsOrder : ViewType.standardViewsOrder
        appLinkName = property.isInRitzCarltonSeries ? .ritzWhatToExpectUrl : .whatToExpectUrl
        
        Task {
            try await sharedEnvironment.propertyStore.updateAdditionalInformation(
                for: property.id,
                categories: Property.AdditionalInformationCategory.allCases
            )
            
            HotelAmenity.processHousekeeping(from: property)
            try await sharedEnvironment.propertyStore.updateRestaurants(
                for: property.id,
                limit: 50,
                offset: 0
            )
            try await sharedEnvironment.propertyStore.updateAttributes(for: property.id)
            hotelAmenities = HotelAmenity.processPropertyAttributes(from: property)
            populateRegularAmenities(property: property)
        }
        Task {
            self.offers = try await searchEnvironment.offerService.propertyOffers(propertyCode: propertyId)
        }
    }
}

fileprivate extension SearchHotelDetail.Screen {
    var favoriteIcon: Icon {
        isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline)
    }
    
    enum ViewType: String, Identifiable {
        case divider
        
        case hero
        case basicInfo
        case descriptions
        case contact
        case gallery
        case notifications
        case offers
        case dineAndDrink
        case planYourStay
        case discover
        
        var id: String { rawValue }
        
        @MainActor
        static func order(for property: Property) -> [Self] {
            switch (property.brand?.id).flatMap(Brand.init(rawValue:))?.tier {
            case .luxury:
                ViewType.luxuryViewsOrder
            default:
                ViewType.standardViewsOrder
            }
        }
        
        static var standardViewsOrder: [Self] {
            [
                .hero,
                .basicInfo,
                .contact,
                .descriptions,
                .divider,
                .gallery,
                .notifications,
                .offers,
                .dineAndDrink,
                .planYourStay,
                .divider,
                .discover
            ]
        }
        
        static var luxuryViewsOrder: [Self] {
            [
                .hero,
                .descriptions,
                .contact,
                .gallery,
                .notifications,
                .offers,
                .dineAndDrink,
                .planYourStay,
                .divider,
                .discover
            ]
        }
    }
}

extension SearchHotelDetail.Screen {
    struct DiscoverSection: Identifiable {
        enum SectionType: String, CaseIterable {
            case overview
            case amenities
            case dining
            case fitness
            case spa
            case housekeeping
            case attractions
            case parking
            case accessibility
            case activities
            
            case kids
            case golf
            case tennis
            case beach
            case casino
            case events
            case map
        }
        
        let type: SectionType
        let icon: Icon
        let title: LocalizedStringResource
        let action: (BonvoyNavigationControl) -> Void
        var id: SectionType { type }
    }
}
