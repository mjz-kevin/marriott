//
//  MainEnvironment.swift
//  DragonApp
//
//  Created by Bain Kennedy on 8/4/25.
//

import SwiftUI
import Loyalty
import MarriottSearch
import MarriottTrips
import MarriottBooking
import MarriottDiscover
import UXL
import CommonData
import CommonUI
import Common
import MBoxes
import MarriottKeys
import SwiftUI

@MainActor
@Observable
class MainEnvironment {
    let credentialManager: CredentialManagerActor
    let apolloService: ApolloGQLService
    let fetcher: FetcherAsync
    let authServices: AuthEnvironment
    let imageManager: ImageManager
    
    var loyaltyModule: LoyaltyModule?
    var searchModule: SearchModule?
    var deeplinkSearchModule: SearchModule?
    var tripsModule: TripsModule?
    var bookingModule: BookingModule?
    var discoverModule: DiscoverModule?
    
    var currencyExchanger: Currency.Exchanger = .init()
    var exchangeRates: [Common.ExchangeableCurrency] = []
    
    var webURL: URL?

    var searchSearchEditingCoordinator: SearchSearchEditingCoordinator?
    
    var sharedEnvironment: SharedEnvironment?
    var searchCriteriaEnvironment: SearchCriteriaEnvironment
    
    var isLoading: Bool = true
    var selectedTab: BonvoyTabBarItem = .home
    var sharedLoyaltyInfo: SharedLoyaltyInfo? {
        didSet {
            notificaitonNudgeManager.sharedLoyaltyInfo = sharedLoyaltyInfo
        }
    }
    
    var notificaitonNudgeManager: NotificationNudgeManager
    
    private var propertyStore: PropertyStore?
    
    var currencyService: CommonData.CurrencyService
    
    var pendingModifiedConfirmationNum: String?
    
    public init(
        configuration: ApolloGQLServiceConfiguration = .default,
        credentialManager: CredentialManagerActor = CredentialManagerActor.withKeychain,
        imageManager: ImageManager = ImageManager()
    ) {
        self.credentialManager = credentialManager
        self.imageManager = imageManager
        self.apolloService = try! ApolloGQLService(configuration: configuration, credentialManager: credentialManager)
        self.fetcher = apolloService
        
        // TODO Adjust AuthEnvironment to take CredentialManager protocol.
        let authServices = AuthEnvironment(fetcher: fetcher, credentialManager: credentialManager)
        self.authServices = authServices
//        self.searchCriteria = SearchCriteria()
        self.notificaitonNudgeManager = NotificationNudgeManager(authEnvironment: authServices)
        self.currencyService = CurrencyService(fetcher: apolloService)
        self.searchCriteriaEnvironment = SearchCriteriaEnvironment()
        Mbox.configure(with: self)
        
        self.sharedEnvironment?.delegate = self
    }
    
    func showBenefits() {
        selectedTab = .account
        loyaltyModule?.navigateTo(.benefits)
    }
    
    func showPersonalInfo() {
        selectedTab = .account
        loyaltyModule?.navigateTo(.personalInfo)
    }
    
    func showPromotionsAndOffers() {
        selectedTab = .account
        loyaltyModule?.navigateTo(.promotionsAndOffers)
    }
    
    func initializeModules() async {
        // Initialize Loyalty Module
        Font.registerMarriottFonts()
        
        let dataManager = CommonData.PropertyDataManager()
        await dataManager.waitUntilReady()
        refreshExchangeRates()
        
        self.sharedEnvironment = SharedEnvironment(fetcher: fetcher, currencyExchanger: currencyExchanger)
        self.sharedEnvironment?.delegate = self
        
        let propertyStore = PropertyStore(uxl: apolloService, propertyDataManager: dataManager)
        self.propertyStore = propertyStore
        
        let loyaltyModuleConfig = LoyaltyModuleConfiguration(
            fetcher: fetcher,
            authEnvironment: authServices,
            credentialManager: credentialManager,
            propertyStore: propertyStore,
            delegate: self
        )
        self.loyaltyModule = LoyaltyModule(configuration: loyaltyModuleConfig)
        
        let bookingModuleConfig = BookingModuleConfiguration(
            uxlClient: apolloService,
            authEnvironment: authServices,
            currencyExchanger: currencyExchanger,
            propertyStore: propertyStore,
            delegate: self
        )
        
        // Initialize BookingModule with dependency resolver
        self.bookingModule = BookingModule(configuration: bookingModuleConfig)
        
        self.searchModule = SearchModule(fetcher: fetcher, delegate: self, forDeeplink: false)
        self.deeplinkSearchModule = SearchModule(fetcher: fetcher, delegate: self, forDeeplink: true)
        self.searchSearchEditingCoordinator = searchModule?.editingCoordinator()
        if let deeplinkSearchModule {
            DeeplinkManager.shared.register(deeplinkSearchModule)
        }
        if let searchModule {
            DeeplinkManager.shared.register(searchModule)
        }
        
        // Configure Trips Module
        let tripsModuleConfig = TripsModuleConfiguration(
            uxlClient: apolloService,
            authEnvironment: authServices,
            delegate: self,
            propertyStore: propertyStore
        )
        self.tripsModule = TripsModule(configuration: tripsModuleConfig)
        
        let discoverModule = DiscoverModule(
            customerId: authServices.altCustomerId,
            configuration: DiscoverModuleConfiguration(delegate: self)
        )
        self.discoverModule = discoverModule
        
        // Start observing guest data changes
        Task {
            let guestDataStream = await credentialManager.observeGuestData()
            for await guestData in guestDataStream {
                print("Guest data updated: \(guestData?.altCustomerId ?? "nil")")
                self.searchModule?.update(altCustomerId: guestData?.altCustomerId)
                self.deeplinkSearchModule?.update(altCustomerId: guestData?.altCustomerId)
                // add the guest data check here to trigger the sign out automatically.
                if guestData == nil {
                    authServices.triggerSignOut()
                }
            }
        }

        // Mark loading as complete.
        self.isLoading = false
    }
}

extension MainEnvironment: SharedEnvironmentDelegate {
    @MainActor func quickAccessView() -> any View {
        homeScreenComponent1()
    }
    
    @MainActor func newPromotionsView() -> any View {
        homeScreenComponent2()
    }

    func refreshExchangeRates() {
        Task {
            if await currencyService.exchangeRates.isEmpty {
                await currencyService.getExchangeRates()
                exchangeRates = await currencyService.exchangeRates
            }
        }
    }

    func homeScreenComponent1() -> any View {
        Group {
            if let tripsModule {
                tripsModule.quickAccessView()
            }
        }
    }

    func homeScreenComponent2() -> any View {
        Group {
            if let loyaltyModule {
                loyaltyModule.newPromotionsView(onNavigationRequested: {
                    self.selectedTab = .account
                    return true
                })
            }
        }
    }
}

// MARK: Primary Views
extension MainEnvironment {
    func loyaltyMainView() -> some View {
        loyaltyModule?.mainView()
    }
    
    func searchMainView() -> some View {
        searchModule?.mainView()
    }
    
    func tripsMainView() -> some View {
        tripsModule?.mainView()
    }
    
    func discoverTabView() -> some View {
        discoverModule?.mainScreen()
    }
}

// MARK: - Tab Navigation
extension MainEnvironment {
    func navigateToTab(_ tab: BonvoyTabBarItem) {
        selectedTab = tab
    }
    
    func navigateToDiscover() {
        selectedTab = .discover
    }
    
    func navigateToTrips() {
        selectedTab = .trips
    }
    
    func navigateToAccount() {
        selectedTab = .account
    }
}

// MARK: - TripsModuleDelegate

extension MainEnvironment: TripsModuleDelegate {
    @ViewBuilder
    func requestRoomListView(for property: PropertyData, confirmationNumber: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, arrivalDate: String, departureDate: String, roomName: String, roomDesc: String, roomsAndGuests: RoomsAndGuestsData) -> some View {
        if let bookingModule = bookingModule {
            let searchCriteria = searchCriteriaEnvironment.searchCriteria.asLegacySearchCriteria
            
            let originalInfo = SearchCriteria(location: .shanghaiDefault, checkInDate: arrivalDate.parsedDate, checkOutDate: departureDate.parsedDate, roomsAndGuests: roomsAndGuests)
            bookingModule.roomListView(property: property, searchCriteria: searchCriteria)
                .environment(\.locale, Locale(identifier: "zh_CN"))
                .task {
                    searchCriteria.checkInDate = arrivalDate.parsedDate
                    searchCriteria.checkOutDate = departureDate.parsedDate
                    
                    bookingModule.updateOrder(
                        confirmationNumber: confirmationNumber,
                        orderRevisionNumber: orderRevisionNumber,
                        reservationRevisionNumber: reservationRevisionNumber,
                        roomName: roomName,
                        roomDesc: roomDesc,
                        originalTripInfo: originalInfo
                    )
                }
        } else {
            // Fallback if booking module not available
            Text("Booking module not available")
                .foregroundStyle(.theme.text.alternate)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(.theme.background.content)
        }
    }
    
    func requestModifyBooking(confirmationNumber: String, property: CommonData.PropertyData, type: MarriottTrips.BookingModificationType) {
        print("Requesting Modifiy Booking for \(confirmationNumber) and \(property.id), type: \(type)")
    }
    
    // Taking the user to Search Hub.
    func requestNewReservation() {
        selectedTab = .home
    }
    
    nonisolated func requestAddFavorite(for property: PropertyData, value: Bool) {
        print("Requesting add favorite for \(property.id), value: \(value)")
    }
    
    func requestBookAnotherRoom(for property: PropertyData) {
        deeplinkSearchModule?.launchHotelDetails(propertyId: property.id)
    }
    
    @ViewBuilder
    func requestLoyaltyBenefitsView(tier: LoyaltyTier?) -> some View {
        loyaltyModule?.benefitsView(tier: tier)
    }

    @ViewBuilder
    func requestParkingAndTransitView(for property: PropertyData) -> some View {
        searchModule?.parkingAndTransitView(for: property)
    }

    @ViewBuilder
    func requestHotelDetailsView(for property: PropertyData) -> some View {
        searchModule?.hotelDetailView(propertyId: property.id)
    }

    @ViewBuilder
    func requestSpaView(for property: PropertyData) -> some View {
        searchModule?.spaView(for: property)
    }

    @ViewBuilder
    func requestGolfView(for property: PropertyData) -> some View {
        searchModule?.golfView(for: property)
    }

    @ViewBuilder
    func requestFitnessView(for property: PropertyData) -> some View {
        searchModule?.fitnessView(for: property)
    }

    @ViewBuilder
    func requestAttractionsView(for property: PropertyData) -> some View {
        searchModule?.attractionsView(for: property)
    }

    @ViewBuilder
    func requestRoomDetailsView(for roomId: String?, roomDescription: String?, roomName: String?, at property: PropertyData, roomTypeDetails: [RoomTypeDetail]) -> some View {
        if !roomTypeDetails.isEmpty {
            bookingModule?.roomDetailsView(roomDescription: roomDescription, roomName: roomName, property: property, roomTypeDetails: roomTypeDetails)
        } else if let roomId {
            bookingModule?.roomDetailsView(roomId: roomId, roomDescription: roomDescription, roomName: roomName, property: property)
        }
    }

    @ViewBuilder
    func requestDiningCarouselView(for property: PropertyData) -> some View {
        searchModule?.diningCarouselView(for: property)
    }

    @ViewBuilder
    func requestDiningListView(for property: PropertyData) -> some View {
        searchModule?.diningListView(for: property)
    }

    @ViewBuilder
    func requestRestaurantDetailsView(for restaurant: PropertyRestaurant, at property: PropertyData) -> some View {
        searchModule?.restaurantDetailsView(restaurant: restaurant, property: property)
    }

    @ViewBuilder
    func requestAwardsView(for confirmationNumber: String, propertyId: String?) -> some View {
        tripsModule?.awardsView(for: confirmationNumber, propertyId: propertyId, isFromBooking: true)
    }

    // Helper for placeholder views
    @ViewBuilder
    private func placeholderView(title: String) -> some View {
        VStack(spacing: 16) {
            Image(systemName: "exclamationmark.triangle")
                .font(.largeTitle)
                .foregroundStyle(.secondary)

            Text("\(title) Coming Soon")
                .font(.headline)

            Text("This feature is currently under development")
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
        }
        .padding()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color(.systemBackground))
    }
    
    func requestLoyaltyRefresh() async throws {
        try await loyaltyModule?.refreshLoyaltyProfile()
    }
    
}

// MARK: - BookingDependencyResolving
extension MainEnvironment: @preconcurrency BookingModuleDelegate {
    var searchCriteriaEditingDelegate: (any CommonData.SearchCriteriaEditingDelegate)? {
        // Shop Searches are ephemeral, they should not be used as a one time config.
        // This is a consistent misunderstanding of the shop module.
        // So we will change the functionality to work with the system.
        searchSearchEditingCoordinator
    }
    
    @MainActor
    func requestHotelDetail(for property: CommonData.PropertyData, searchCriteria: CommonData.SearchCriteria?) -> any View {
        searchModule?.hotelDetailView(propertyId: property.id)
    }

    @MainActor
    func requestFreeNightAwardListView<Award>(awards: [Award]) -> any View where Award : GuestAwardProtocol {
        loyaltyModule?.sharedFreeNightAwardsView(awards: awards)
    }

    nonisolated func bookingOrderCreated(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        arrivalDate: Date,
        departureDate: Date,
        propertyData: PropertyData?,
        orderRevisionNumber: Int
    ) {
        
    }
    
    nonisolated func bookingOrderModified(confirmationId: String) {
        Task { @MainActor in
            self.pendingModifiedConfirmationNum = confirmationId
        }
    }

    @MainActor
    func bookingCompleted(guestProfile: Common.GuestProfile, nav: BonvoyNavigationControl) {
        if let confirmationNum = pendingModifiedConfirmationNum {
            pendingModifiedConfirmationNum = nil
            
            nav.popToRoot()
            Task {
                try? await tripsModule?.refreshModifiedBooking(confirmationNumber: confirmationNum)
            }
        }
        // refresh the profile whatever the pendingModifiedConfirmationNum is nil or not
        Task {
            try? await loyaltyModule?.refreshLoyaltyProfile()
        }
    }

    @MainActor
    func attachGuestBookingToTrips(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        guestProfile: Common.GuestProfile
    ) async throws {
        guard let tripsModule else { return }

        try await tripsModule.attachGuestBookingToProfile(
            orderId: orderId,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            propertyId: propertyId,
            orderRevisionNumber: orderRevisionNumber,
            reservationRevisionNumber: reservationRevisionNumber,
            requestedBy: requestedBy,
            guestProfile: guestProfile
        )
        selectedTab = .trips
    }

    func privacyConsentFeatures() -> [PrivacyConsentFeature] {
        loyaltyModule?.currentGuestFeatures()?.compactMap {
            PrivacyConsentFeature(feature: .init(code: $0.code), value: $0.value)
        } ?? []
    }
    
    func loadPaymentMethods(_ forceLoad: Bool = false) -> any AsyncSequence<[PaymentMethodInfo], any Error> {
        return loyaltyModule?.loadPaymentMethods(forceLoad) ?? AsyncThrowingStream() {
            $0.finish()
        }
    }
    
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error> {
        let typeSequence = try? loyaltyModule?.loadCreditCardTypes()
        
        return typeSequence ?? AsyncThrowingStream { continuation in
            continuation.finish()
        }
    }
    
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error> {
        let typeSequence = try? loyaltyModule?.loadCreditCardPurposes()
        
        return typeSequence ?? AsyncThrowingStream { continuation in
            continuation.finish()
        }
    }
    
    public func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        guard let loyaltyModule else {
            throw NSError(domain: "App Setup", code: 1, userInfo: [NSLocalizedDescriptionKey : "Illegal Applicaiton State"])
        }
        return try await loyaltyModule.addPaymentMethod(for: input)
    }
    
    func editPaymentMethod(for paymentMethodId: String, with input: Common.PaymentMethodInput) async throws {
        guard let loyaltyModule else {
            throw NSError(domain: "App Setup", code: 1, userInfo: [NSLocalizedDescriptionKey : "Illegal Applicaiton State"])
        }
        return try await loyaltyModule.editPaymentMethod(for: paymentMethodId, with: input)
    }
    
    func delete(paymentMethodId: String) async throws {
        guard let loyaltyModule else {
            throw NSError(domain: "App Setup", code: 1, userInfo: [NSLocalizedDescriptionKey : "Illegal Applicaiton State"])
        }
        try await loyaltyModule.delete(paymentMethodId: paymentMethodId)
    }
    
    func updatePaymentMethod(confirmationNumber: String, paymentMethodId: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        try await bookingModule?.updatePaymentMethod(confirmationNumber: confirmationNumber, paymentMethodId: paymentMethodId, propertyId: propertyId, orderRevisionNumber: orderRevisionNumber, reservationRevisionNumber: reservationRevisionNumber)
    }
    
    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws {
        try await loyaltyModule?.guestUpdateCoreConsentsAgreement(agreed, country: country)
    }
    
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String] = [:], prequalFilter: String) async throws -> CobrandModel? {
        guard let searchModule else { return nil }
        let offerIdentifier = UUID().uuidString
        return try await searchModule.fetchCobrand(
            mboxName: mboxName,
            offerIdentifier: offerIdentifier,
            altCustomerId: authServices.altCustomerId,
            prequalFilter: prequalFilter,
            mboxParameters: mboxParameters
        )
    }

    func fetchAwards(for confirmationNumber: String, force: Bool) async throws -> Awards? {
        return try await tripsModule?.fetchAwards(for: confirmationNumber, force: force)
    }

    func cancelAwardRequest(for confirmationNumber: String) async throws {
        try await tripsModule?.cancelAwardRequest(for: confirmationNumber)
    }
    
    func dismissDeeplinkViewIfPresented() -> Bool {
        deeplinkSearchModule?.dismissDeeplinkViewIfPresented() ?? false
    }
    
    @MainActor func navigateToTripDetail(confirmationNumber: String) {
        withAnimation {
            selectedTab = .trips
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.75) {
            self.tripsModule?.showTripDetailByConfirmationNumber(confirmationNumber)
        }
    }

    func onRoomListVisited(_ propertyId: String) {
        searchModule?.recordViewedProperty(propertyId)
    }
}

// MARK: - LoyaltyModuleDelegate
extension MainEnvironment: @MainActor LoyaltyModuleDelegate {
    func personalInfoUpdated() {
        notificaitonNudgeManager.onPersonalInfoUpdated()
    }
    
    @MainActor
    func requestHotelDetail(with propertyCode: String) -> any View {
        searchModule?.hotelDetailView(propertyId: propertyCode)
    }
    
    nonisolated func showWishlistSelection(for propertyId: String) {
        
    }
    
    nonisolated func loyaltyModuleDidUpdateGuestInfo(_ loyaltyInfo: SharedLoyaltyInfo) {
        Task { @MainActor in
            if self.sharedLoyaltyInfo == nil {
                QTTrackingProvider.shared.profileSignIn(
                    loyaltyInfo.altCustomerId,
                    attributes: [
                        TrackingAttributesKey.qtUserId: loyaltyInfo.altCustomerId,
                        TrackingAttributesKey.memberLevel: loyaltyInfo.tierLevel.memberLevel
                    ]
                )
            }
            
            self.sharedLoyaltyInfo = loyaltyInfo
            print("Received loyalty info update in DragonApp:")
            print("  Member: \(loyaltyInfo.memberNumber)")
            print("  Points: \(loyaltyInfo.currentPointsBalance)")
            print("  Tier: \(loyaltyInfo.tierLevel)")
            print("  Nights: \(loyaltyInfo.currentYearNights ?? 0)")
            print("  FNA: \(loyaltyInfo.freeNightAwardsCount)")

            self.bookingModule?.loggedInUser(sharedLoyaltyInfo)
            self.tripsModule?.loggedInUser(sharedLoyaltyInfo)
            self.sharedEnvironment?.loyaltyInfo = sharedLoyaltyInfo
        }
    }
    
    nonisolated func loyaltyModuleDidSignOut() {
        Task { @MainActor in
            if self.sharedLoyaltyInfo != nil {
                QTTrackingProvider.shared.profileSignOff()
            }
            
            self.sharedLoyaltyInfo = nil
            print("Loyalty module signed out in DragonApp")

            self.bookingModule?.loggedInUser(nil)
            self.tripsModule?.loggedInUser(nil)
            self.sharedEnvironment?.loyaltyInfo = nil
        }
    }
    
    nonisolated func requestTripsExperience() {
        Task { @MainActor in
            print("Loyalty module requested navigation to Trips")
            // Navigate to the trips tab
            navigateToTrips()
        }
    }
    
    nonisolated func switchToShopSuggestionScreen(useAwards: Bool) {
        Task { @MainActor in
            self.selectedTab = .home

            searchModule?.showSuggestionScreen(useAwards)
        }
    }

    @MainActor
    func loadRecentPropertyIds() -> [String] {
        searchModule?.recentViewedPropertyIds() ?? []
    }
    
    func appVersion() -> String {
        let info = Bundle.main.infoDictionary
        if let appVersion: String = info?["CFBundleShortVersionString"] as? String,
           let appVersionCode: String = info?["CFBundleVersion"] as? String {
            return "\(appVersion).\(appVersionCode)"
        }
        return ""
    }
    
    func appBasicCredentail() -> BasicCredential {
        ApolloGQLServiceConfiguration.default.basicCredential
    }
    
    func refreshGuestCredential() async {
        await apolloService.refreshGuestCredential()
    }
}

// MARK: - DiscoverModuleDelegate
extension MainEnvironment: @MainActor DiscoverModuleDelegate {
    func propertyWishlistManager() -> any PropertyWishlistManager {
        self
    }
}

extension MainEnvironment: @preconcurrency PropertyWishlistManager {
    func launchWishlistExperience(propertyId: String, completion: ((String?) -> Void)?) {}
    
    @ViewBuilder
    func propertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View {
        if let loyaltyModule: LoyaltyModule = loyaltyModule {
            // Show the wishlist selection view
            WishlistSelectionView(
                propertyId: propertyId,
                completion: completion
            )
            .environment(loyaltyModule.wishlistEnvironment)
            .environment(authServices)
        } else {
            Text("Loading...")
        }
    }
    
    func isPropertyInWishlist(propertyId: String) async -> Bool {
        await self.loyaltyModule?.wishlistEnvironment.isPropertyInWishlists(propertyId) ?? false
    }
    
    func arePropertiesInWishlist(propertyIds: [String]) async -> [Bool] {
        await self.loyaltyModule?.wishlistEnvironment.arePropertiesInWishlists(propertyIds)
            ?? Array(repeating: false, count: propertyIds.count)
    }
}

extension MainEnvironment: @preconcurrency MboxDelegate {
    var defaultParameter: [Mbox.Parameter: String] {
        
        [Mbox.Parameter: String]().also {
            // TODO: add country and city after get geolocation
//            $0[.country] =
//            $0[.city] =
            $0[.memberLevel] = sharedLoyaltyInfo?.tierLevel.memberLevel
            $0[.memberPointsBalance] = sharedLoyaltyInfo.map { String($0.currentPointsBalance) }
            $0[.memberNightsNextLevel] = sharedLoyaltyInfo?.nightsToNextTier.map { String($0) }
            $0[.memberRegisteredPromo] = sharedLoyaltyInfo?.promoCodeWithStatus?.nilIfBlank()
            $0[.memberLifetimeStays] = sharedLoyaltyInfo?.lifetimeNights.map { String($0) }
            $0[.daysSinceJoining] = sharedLoyaltyInfo?.daysSinceJoining
            $0[.memberCity] = sharedLoyaltyInfo?.contactInfo?.address.city
            $0[.memberCountry] = sharedLoyaltyInfo?.contactInfo?.address.countryCode
            $0[.appLocale] = Locale.currentAppLocale.identifier
        }
    }
}

extension MainEnvironment {
    
    var forceTabSelectCollection: [String: BonvoyTabBarItem] {
        [
            "pr": .account,
            "prdt": .account,
            "prrg": .account,
            "aa": .account,
            "hp": .home,
            "ya": .account,
            "bop": .home,
            "discover": .discover
        ]
    }
    
    func handleDeeplink(url: URL) {
        extractParamsForTracking(from: url)
        
        if let name = url.fidName?.lowercased(), let tab = forceTabSelectCollection[name] {
            selectedTab = tab
        }

        let modules = DeeplinkManager.shared.deeplinkModules
        for module in modules {
            let _ = module.handleDeeplink(url: url)
        }
    }
    
    func extractParamsForTracking(from url: URL) {
        
    }
}

extension MainEnvironment: @MainActor SearchModuleDelegate {
    func groupBookingRoomListView(
        propertyId: String,
        context: GroupBookingContext
    ) -> any View {
        GroupBookingRoomListContainerView(
            propertyId: propertyId,
            context: context,
            mainEnvironment: self
        )
    }

    func sharedFreeNightAwardsView() -> any View {
        if let loyaltyModule {
            return loyaltyModule.sharedFreeNightAwardsView()
        }
        return EmptyView()
    }

    func rateListingScreen(for property: CommonData.PropertyData?, searchCriteria: CommonData.SearchCriteria) -> any View {
        if let bookingModule = bookingModule {
            return bookingModule.roomListView(property: property, searchCriteria: searchCriteria)
                .task {
                    bookingModule.clearOrder()
                }
        } else {
            return Text("Booking module not available")
                .foregroundStyle(.theme.text.alternate)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(.theme.background.content)
        }
    }

    struct GroupBookingRoomListContainerView: View {
        let propertyId: String
        let context: GroupBookingContext
        let mainEnvironment: MainEnvironment

        @State private var legacySearchCriteria: SearchCriteria?
        @State private var property: PropertyData?
        /// Group RLM keeps its own search state (dates seeded from event availability),
        /// isolated from the global search criteria so it is not overwritten by today/tomorrow.
        @State private var groupSearchCriteriaEnvironment = SearchCriteriaEnvironment()

        init(
            propertyId: String,
            context: GroupBookingContext,
            mainEnvironment: MainEnvironment
        ) {
            self.propertyId = propertyId
            self.context = context
            self.mainEnvironment = mainEnvironment
            mainEnvironment.bookingModule?.configureRoomList(propertyId: propertyId)
        }

        var body: some View {
            if let legacySearchCriteria, let bookingModule = mainEnvironment.bookingModule {
                AnyView(
                    bookingModule.groupBookingRoomList(
                        propertyId: propertyId,
                        context: context,
                        property: property,
                        searchCriteria: legacySearchCriteria
                    )
                )
                .environment(groupSearchCriteriaEnvironment)
                .taskOnChange(of: groupSearchCriteriaEnvironment.searchCriteria) { _, newValue in
                    legacySearchCriteria.sync(from: newValue)
                }
                .oneTimeTask {
                    if let propertyStore = mainEnvironment.propertyStore {
                        property = try? await propertyStore.property(for: propertyId)
                    }
                }
            } else {
                Color.clear
                    .oneTimeTask {
                        var newCriteria = groupSearchCriteriaEnvironment.searchCriteria
                        context.applyInitialDates(to: &newCriteria)
                        groupSearchCriteriaEnvironment.searchCriteria = newCriteria
                        legacySearchCriteria = newCriteria.asLegacySearchCriteria
                    }
            }
        }
    }

    struct PropertyRoomListContainerView: View {
        @AppStorage("shouldIncludeTaxesAndFees") var shouldIncludeTaxesAndFees: Bool = true
        
        /// Legacy -> New: keep NewSearchCriteria in sync
        @MainActor
        private func syncLegacySnapshotToNew(_ snapshot: SearchCriteria.LegacyCriteriaSnapshot) {
            guard let updated = searchCriteriaEnvironment.searchCriteria.synced(withLegacySnapshot: snapshot) else { return }
            searchCriteriaEnvironment.searchCriteria = updated
        }
        
        let propertyId: String
        let mainEnviornment: MainEnvironment
        
        @State var property: PropertyData?
        @State private var legacySearchCriteria: SearchCriteria?
        
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        
        init(
            propertyId: String,
            mainEnviornment: MainEnvironment
        ) {
            self.propertyId = propertyId
            self.mainEnviornment = mainEnviornment
            mainEnviornment.bookingModule?.configureRoomList(propertyId: propertyId)
        }
        
        var body: some View {
            if let legacySearchCriteria {
                AnyView(mainEnviornment.rateListingScreen(for: property, searchCriteria: legacySearchCriteria))
                    .taskOnChange(of: searchCriteriaEnvironment.searchCriteria, initial: true) { _, newValue in
                        legacySearchCriteria.sync(from: newValue)
                    }
                    .onChange(of: legacySearchCriteria.legacyCriteriaSnapshot) { _, newValue in
                        syncLegacySnapshotToNew(newValue)
                    }
                    .onChange(of: shouldIncludeTaxesAndFees) { _, newValue in
                        searchCriteriaEnvironment.searchCriteria.includeTaxAndFees = newValue
                    }
                    .oneTimeTask {
                        shouldIncludeTaxesAndFees = searchCriteriaEnvironment.searchCriteria.includeTaxAndFees
                        if let propertyStore = mainEnviornment.propertyStore {
                            property = try? await propertyStore.property(for: propertyId)
                        }
                    }
            } else {
                Color.clear
                    .oneTimeTask {
                        legacySearchCriteria = searchCriteriaEnvironment.searchCriteria.asLegacySearchCriteria
                }
            }
        }
    }
    
    @ViewBuilder
    func roomListView(for propertyId: String) -> any View {
        PropertyRoomListContainerView(propertyId: propertyId, mainEnviornment: self)
    }
    
    @ViewBuilder
    func sharedDidiSeamlessView(for url: URL) -> any View {
        loyaltyModule?.sharedDidiSeamlessView(for: url)
    }
}
