//
//  SearchModule.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import Observation
import UXL
import Common
import CommonData
import CommonUI
import MBoxes

public struct SearchModule {
    let fetcher: FetcherAsync
    let environment: SearchEnvironment
    let deepLinkEnvironment: SearchDeepLinkEnvironment
    public var delegate: SearchModuleDelegate?
    let deeplinkModule: Bool
    
    public init(fetcher: FetcherAsync, delegate: SearchModuleDelegate?, forDeeplink: Bool) {
        self.fetcher = fetcher
        self.environment = SearchEnvironment(fetcher: fetcher)
        self.delegate = delegate
        self.deepLinkEnvironment = .init()
        self.deeplinkModule = forDeeplink
        self.environment.searchDelegate = delegate
    }
    
    @MainActor
    public func mainView() -> some View {
        withNavigationStack(
            withSheets(
                withNavigationDestination(
                    SearchHome.Screen()
                )
            )
        )
    }
    
    @MainActor
    public func hotelDetailView(propertyId: String) -> some View {
        withNavigationDestination(
            SearchHotelDetail.Screen(propertyId: propertyId)
        )
    }

    @MainActor
    public func parkingAndTransitView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .parkingAndTransit)
        )
    }

    @MainActor
    public func spaView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .spa)
        )
    }

    @MainActor
    public func fitnessView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .fitness)
        )
    }

    @MainActor
    public func attractionsView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .attractions)
        )
    }

    @MainActor
    public func golfView(for _: PropertyData) -> some View {
        Text(verbatim: "Golf information coming soon")
            .textStyle(.bodyMedium)
            .foregroundStyle(.theme.text.alternate)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(.theme.background.content)
    }

    @MainActor
    public func diningCarouselView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .diningCarousel)
        )
    }

    @MainActor
    public func diningListView(for property: PropertyData) -> some View {
        withNavigationDestination(
            SearchPropertyContentView(propertyId: property.id, kind: .diningList)
        )
    }

    @MainActor
    public func restaurantDetailsView(restaurant: PropertyRestaurant, property _: PropertyData) -> some View {
        withNavigationDestination(
            SearchHotelDetail.DiningDetailScreen(restaurant: Property.Restaurant(restaurant))
        )
    }

    @MainActor
    public func launchHotelDetails(propertyId: String) {
        deepLinkEnvironment.deeplinkResource = .init(.hotelDetail(propertyId: propertyId, specialRate: nil))
    }

    public func update(altCustomerId: String?) {
        environment.resetStores(altCustomerId: altCustomerId)
    }
    
    public func recentViewedPropertyIds() -> [String] {
        environment.recentViewedStore.properties.map(\.id)
    }
    
    public func recordViewedProperty(_ propertyId: String) {
        environment.recentViewedStore.addProperty(id: propertyId)
    }
    
    @MainActor
    public func showSuggestionScreen(_ isUsePoints: Bool) {
        environment.selectLocation = SearchEnvironment.SelectLocationAction { criteria in
            var new = criteria
            new.isUsePoints = isUsePoints
            return new
        }
    }
    
    @MainActor
    public func dismissDeeplinkViewIfPresented() -> Bool {
        guard deepLinkEnvironment.deeplinkResource != nil else {
            return false
        }
        deepLinkEnvironment.deeplinkResource = nil
        return true
    }
}

extension View {
    public func environment(with module: SearchModule) -> some View {
        environment(module.environment)
            .environment(module.deepLinkEnvironment)
    }
}

public protocol SearchModuleDelegate {
    func roomListView(for propertyId: String) -> any View
    func sharedFreeNightAwardsView() -> any View
    func refreshExchangeRates()
    func sharedDidiSeamlessView(for url: URL) -> any View
    func promotionDetailView(promotionId: String, shouldAutoRegister: Bool) -> any View
}

extension SearchModule {
    @ViewBuilder
    @MainActor
    public func withNavigationDestination<Content: View>(_ content: Content) -> some View {
        content
            .environment(deepLinkEnvironment)
            .navigationDestination(for: SearchDestination.self) { destination in
                switch destination {
                case .searchResult:
                    SearchResults.Screen()
                case let .hotelDetail(propertyId):
                    SearchHotelDetail.Screen(propertyId: propertyId)
                case let .hotelImageGalleryScreen(property: property, selectedCategory: selectedCategory):
                    HotelGallery.Screen(property: property, initialCategory: selectedCategory)
                case let .locationDetail(property: property):
                    SearchHotelDetail.LocationScreen(property: property)
                case let .offerDetails(offerId: offerId, property: property):
                    SearchOffer.Screen(offerId: offerId, property: property)
                case let .diningList(restaurants: restaurants):
                    SearchHotelDetail.DiningListScreen(restaurants: restaurants)
                case let .diningDetail(restaurant: restaurant):
                    SearchHotelDetail.DiningDetailScreen(restaurant: restaurant)
                case let .amenitiesList(property: property):
                    let groups = HotelAmenity.processPropertyAttributes(from: property)
                    HotelAmenity.Screen(
                        title: .HotelDetail.amenitiesTitle,
                        initalItemGroups: groups) { group in
                            HotelAmenity.AmenityGroupContentView(group: group)
                        }
                case let .attractionsScreen(property: property):
                    let groups = HotelAmenity.processPropertyAttractions(from: property)
                    HotelAmenity.Screen(
                        title: .HotelDetail.attractionsTitle,
                        initalItemGroups: groups) { group in
                            HotelAmenity.AttractionContentView(group: group)
                        }
                case let .transportationScreen(property: property):
                    let groups = HotelAmenity.processPropertyTransportation(from: property)
                    HotelAmenity.Screen(
                        title: .HotelDetail.parkingTransitTitle,
                        initalItemGroups: groups) { group in
                            HotelAmenity.TransportationContentView(group: group)
                        }
                case let .accessibilityScreen(property: property):
                    let groups = HotelAmenity.processPropertyAccessibilities(property: property)
                    HotelAmenity.Screen(
                        title: .HotelDetail.accessibilityTitle,
                        initalItemGroups: groups,
                        groupContent: { group in
                            HotelAmenity.AmenityGroupContentView(group: group)
                        },
                        footerContent: {
                            if let phone = property.contact?.phoneNumber {
                                Text(
                                    .HotelAmenity.accessibilityNote(
                                        PhoneNumberFormatter.formatForDisplay(
                                            phone,
                                            countryCode: property.contact?.address?.country?.code
                                        )
                                    )
                                )
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(.theme.text.alternate)
                                    .padding(.top, .space.large)
                                    .padding(.bottom, .space.xLarge)
                            }
                        }
                    )
                case let .fitnessScreen(property: property):
                    HotelAmenity.FitnessScreen(property: property)
                case let .housekeepingScreen(content: content):
                    HotelAmenity.HousekeepingScreen(content: content)
                case let .spaScreen(property: property):
                    HotelAmenity.SpaScreen(property: property)
                case let .roomList(propertyId):
                    if let delegate {
                        AnyView(delegate.roomListView(for: propertyId))
                    }
                case let .promotionDetail(promotionId, shouldAutoRegister):
                    if let delegate {
                        AnyView(delegate.promotionDetailView(
                            promotionId: promotionId,
                            shouldAutoRegister: shouldAutoRegister
                        ))
                    }
                }
            }
    }
    
    func withSheets<Content: View>(_ content: Content) -> some View {
        content
            .modifier(SearchSheetModifier())
    }
    
    func withNavigationStack<Content: View>(_ content: Content) -> some View {
        content.modifier(SearchWithNavigationStackModifier())
            .environment(deepLinkEnvironment)
    }
}

private struct SearchWithNavigationStackModifier: ViewModifier {
    
    @State var navigationControl: BonvoyNavigationControl = .init()
    @State var mbopInfoEnvironment: MbopInfoEnvironment = .init()
    
    func body(content: Content) -> some View {
        BonvoyNavigationStack(navigationControl: $navigationControl) {
            content
        }
        .environment(\.mbopInfoEnvironment, mbopInfoEnvironment)
    }
}

private struct SearchPropertyContentView: View {
    enum Kind {
        case parkingAndTransit
        case spa
        case fitness
        case attractions
        case diningCarousel
        case diningList
    }

    @Environment(SharedEnvironment.self) private var sharedEnvironment

    @State private var property: Property?
    @State private var didFail = false

    let propertyId: String
    let kind: Kind

    var body: some View {
        Group {
            if let property {
                content(for: property)
            } else if didFail {
                EmptyView()
            } else {
                ProgressView()
                    .progressViewStyle(.circular)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(.theme.background.content)
            }
        }
        .oneTimeTask {
            await loadProperty()
        }
    }

    @ViewBuilder
    private func content(for property: Property) -> some View {
        switch kind {
        case .parkingAndTransit:
            let groups = HotelAmenity.processPropertyTransportation(from: property)
            HotelAmenity.Screen(
                title: .HotelDetail.parkingTransitTitle,
                initalItemGroups: groups
            ) { group in
                HotelAmenity.TransportationContentView(group: group)
            }
        case .spa:
            HotelAmenity.SpaScreen(property: property)
        case .fitness:
            HotelAmenity.FitnessScreen(property: property)
        case .attractions:
            let groups = HotelAmenity.processPropertyAttractions(from: property)
            HotelAmenity.Screen(
                title: .HotelDetail.attractionsTitle,
                initalItemGroups: groups
            ) { group in
                HotelAmenity.AttractionContentView(group: group)
            }
        case .diningCarousel:
            SearchHotelDetail.DiningCarouselView(propertyRestaurants: property.restaurants ?? [])
        case .diningList:
            SearchHotelDetail.DiningListScreen(restaurants: property.restaurants ?? [])
        }
    }

    private func loadProperty() async {
        do {
            try await sharedEnvironment.propertyStore.fetchBasicInfo(for: propertyId)
            try await updatePropertyDetails()
            property = try await sharedEnvironment.propertyStore.propertyOnMainContext(for: propertyId)
        } catch {
            didFail = true
        }
    }

    private func updatePropertyDetails() async throws {
        switch kind {
        case .parkingAndTransit:
            try await sharedEnvironment.propertyStore.updateAdditionalInformation(
                for: propertyId,
                categories: [.transportation, .airport]
            )
        case .spa:
            try await sharedEnvironment.propertyStore.updateAdditionalInformation(
                for: propertyId,
                categories: [.spa]
            )
        case .fitness:
            try await sharedEnvironment.propertyStore.updateAdditionalInformation(
                for: propertyId,
                categories: [.fitness]
            )
        case .attractions:
            try await sharedEnvironment.propertyStore.updateAdditionalInformation(
                for: propertyId,
                categories: [.attraction]
            )
        case .diningCarousel, .diningList:
            try await sharedEnvironment.propertyStore.updateRestaurants(
                for: propertyId,
                limit: 50,
                offset: 0
            )
        }
    }
}

private extension Property.Restaurant {
    init(_ restaurant: PropertyRestaurant) {
        self.init(
            id: restaurant.id,
            name: restaurant.name,
            productId: restaurant.productId,
            desc: restaurant.description,
            sittingServedSummary: restaurant.sittingServedSummary,
            distance: restaurant.distance,
            servesBreakfast: restaurant.servesBreakfast,
            servesLunch: restaurant.servesLunch,
            servesDinner: restaurant.servesDinner,
            attireDescription: restaurant.attireDescription,
            cuisineDescription: restaurant.cuisineDescription,
            onProperty: restaurant.onProperty,
            featured: restaurant.featured,
            reservationRequired: restaurant.reservationRequired,
            url: restaurant.url,
            reservationUrl: restaurant.reservationUrl,
            operatingHours: .init(restaurant.operatingHours),
            contactInformation: restaurant.contactInformation.map(Property.Contact.init),
            images: restaurant.images.map(Property.Restaurant.Image.init)
        )
    }
}

private extension Property.Restaurant.OperatingHours {
    init(_ operatingHours: PropertyRestaurant.OperatingHours) {
        self.init(
            sunday: operatingHours.sunday.map(Property.Restaurant.OperatingHours.Segment.init),
            monday: operatingHours.monday.map(Property.Restaurant.OperatingHours.Segment.init),
            tuesday: operatingHours.tuesday.map(Property.Restaurant.OperatingHours.Segment.init),
            wednesday: operatingHours.wednesday.map(Property.Restaurant.OperatingHours.Segment.init),
            thursday: operatingHours.thursday.map(Property.Restaurant.OperatingHours.Segment.init),
            friday: operatingHours.friday.map(Property.Restaurant.OperatingHours.Segment.init),
            saturday: operatingHours.saturday.map(Property.Restaurant.OperatingHours.Segment.init)
        )
    }
}

private extension Property.Restaurant.OperatingHours.Segment {
    init(_ segment: PropertyRestaurant.OperatingHourSegment) {
        self.init(open: segment.open, close: segment.close)
    }
}

private extension Property.Contact {
    init(_ contact: AdditionalInformation.Contact) {
        self.init(
            address: .init(
                country: Property.Lookup(code: contact.countryCode, desc: contact.country),
                stateProvince: Property.Lookup(code: nil, desc: contact.stateProvince),
                city: contact.city,
                line1: contact.address,
                postalCode: contact.postalCode
            ),
            numbers: contact.phones.map {
                Property.Contact.Number(code: "", phoneNumber: $0, desc: nil)
            }
        )
    }
}

private extension Property.Restaurant.Image {
    init(_ image: PropertyRestaurant.RestaurantImage) {
        self.init(
            title: image.title,
            alternateDescription: image.alternateDescription,
            caption: image.caption,
            marketingCaption: image.marketingCaption,
            isPrimary: image.isPrimary,
            url: image.url
        )
    }
}

extension SearchModule {
    public func fetchCobrand(
        mboxName: Mbox.Name,
        offerIdentifier: String,
        altCustomerId: String?,
        prequalFilter: String,
        mboxParameters: [Mbox.Parameter: String] = [:]
    ) async throws -> CobrandModel? {
        try await environment.cobrandService.fetchCobrand(
            placement: mboxName,
            offerIdentifier: offerIdentifier,
            altCustomerId: altCustomerId,
            prequalFilter: prequalFilter,
            mboxParameters: mboxParameters
        )
    }
}
