//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/18/24.
//

import Foundation
import SwiftUI
import Combine
import UXL
import CommonData
import CommonUI
import Common
@preconcurrency import Apollo
import ApolloAPI
import MapKit

enum TripsAppStorageKey: String {
    case useLocalCurrency = "useLocalCurrency"
    case preferredCurrency = "preferredCurrency"
}

enum CurrentTripsLoadState: Equatable {
    case notLoaded
    case loading
    case loaded
    case failed
}

// MARK: - TripsDataState

/// The observable state container for the Trips module.
///
/// `TripsDataState` holds the shared collection of trips and related data that drives
/// the module's UI. Actions receive this state during execution, reading and
/// writing data as needed. `DataStore` owns this state and exposes filtered
/// views of it through computed properties.
@MainActor
@Observable
final class TripsDataState {
    
    var tripsById: [TripId: Trip] = [:]
    var transientTripsById: [TripId: Trip] = [:]
    var loyaltyInfo: SharedLoyaltyInfo?
    
    var allTrips: [Trip] {
        tripsById.values.sorted {
            ($0.arrivalDate, $0.confirmationNumber) < ($1.arrivalDate, $1.confirmationNumber)
        }
    }
    
    var currentTrips: [Trip] { allTrips.filter { $0.category == .current } }
    var pastStays: [Trip] = []
    var cancelledTrips: [Trip] { allTrips.filter { $0.category == .cancelled } }
    var currentTripsPagination: PaginationInfo = .initial
    var pastTripsPagination: PaginationInfo = .initial
    var cancelledTripsPagination: PaginationInfo = .initial
    var shouldRefreshCancelledTrips = false
    var currentTripsLoadState: CurrentTripsLoadState = .notLoaded

    func getTrip(withID: TripId) -> Trip? {
        tripsById[withID] ?? transientTripsById[withID]
    }

    func getListTrip(withID tripId: TripId) -> Trip? {
        tripsById[tripId]
    }

    func getTransientTrip(withID tripId: TripId) -> Trip? {
        transientTripsById[tripId]
    }

    func addTrip(_ trip: Trip) {
        tripsById[trip.id] = trip
        transientTripsById.removeValue(forKey: trip.id)
    }

    func addTransientTrip(_ trip: Trip) {
        guard tripsById[trip.id] == nil else { return }
        transientTripsById[trip.id] = trip
    }

    func removeTrip(withID tripId: TripId) {
        tripsById.removeValue(forKey: tripId)
        transientTripsById.removeValue(forKey: tripId)
    }

    func removeAllTrips() {
        tripsById.removeAll()
        transientTripsById.removeAll()
        pastStays.removeAll()
        currentTripsPagination = .initial
        pastTripsPagination = .initial
        cancelledTripsPagination = .initial
        shouldRefreshCancelledTrips = false
        currentTripsLoadState = .notLoaded
    }

    func removeTrips(notIn fetchedTripIds: Set<TripId>, for category: TripCategory) {
        let staleIds = tripsById.filter { (_, trip) in
            trip.category == category && !fetchedTripIds.contains(trip.id)
        }.map(\.key)

        for id in staleIds {
            tripsById.removeValue(forKey: id)
        }
    }

    func removeTrips(for category: TripCategory) {
        let ids = tripsById.filter { (_, trip) in
            trip.category == category
        }.map(\.key)

        for id in ids {
            tripsById.removeValue(forKey: id)
        }

        if category == .past {
            pastStays.removeAll()
        }
    }

    func replaceTrips(
        for category: TripCategory,
        with trips: [Trip],
        preserveRemovedTripsAsTransient: Bool = false
    ) {
        let replacementTripIds = Set(trips.map(\.id))
        let removedTrips = tripsById.values.filter {
            $0.category == category && !replacementTripIds.contains($0.id)
        }

        removeTrips(for: category)

        if preserveRemovedTripsAsTransient {
            for trip in removedTrips {
                addTransientTrip(trip)
            }
        }

        for trip in trips {
            addTrip(trip)
        }
    }

    func pagination(for category: TripCategory) -> PaginationInfo {
        switch category {
        case .current:
            return currentTripsPagination
        case .past:
            return pastTripsPagination
        case .cancelled:
            return cancelledTripsPagination
        }
    }

    func updatePagination(_ pagination: PaginationInfo, for category: TripCategory) {
        switch category {
        case .current:
            currentTripsPagination = pagination
        case .past:
            pastTripsPagination = pagination
        case .cancelled:
            cancelledTripsPagination = pagination
        }
    }

    func resetPagination(for category: TripCategory) {
        switch category {
        case .current:
            currentTripsPagination = .initial
        case .past:
            pastTripsPagination = .initial
        case .cancelled:
            cancelledTripsPagination = .initial
        }
    }

    func markCancelledTripsForRefresh() {
        shouldRefreshCancelledTrips = true
    }

    func clearCancelledTripsRefresh() {
        shouldRefreshCancelledTrips = false
    }

    let diningConfiguration: TripsModuleConfiguration.DiningConfiguration
    let salesforceConfiguration: TripsModuleConfiguration.SalesforceConfiguration

    init(
        diningConfiguration: TripsModuleConfiguration.DiningConfiguration,
        salesforceConfiguration: TripsModuleConfiguration.SalesforceConfiguration,
        tripsById: [TripId: Trip] = [:],
        loyaltyInfo: SharedLoyaltyInfo? = nil
    ) {
        self.diningConfiguration = diningConfiguration
        self.salesforceConfiguration = salesforceConfiguration
        self.tripsById = tripsById
        self.loyaltyInfo = loyaltyInfo
    }
}

// MARK: - DataStore

/// The central coordinator for the Trips module's data layer.
@MainActor
@Observable
final class DataStore {
    let configuration: TripsModuleConfiguration?

    // MARK: - Services
    fileprivate let uxl: UXLService

    // MARK: - State
    private let tripsState: TripsDataState
    fileprivate(set) var authenticationState: AuthState = .unknown

    private var lateCheckoutPropsDictionary: [String: PropertyInfo]? = nil

    // MARK: - Event Subjects
    private let showTripDetailsSubject = PassthroughSubject<Trip, Never>()
    private let pushTripDetailSubject = PassthroughSubject<String, Never>()
    private let externalActionSubject = PassthroughSubject<TripsExternalAction, Never>()
    private let authenticatedProfileReadySubject = PassthroughSubject<Void, Never>()

    // MARK: - Refresh Task
    private var periodicRefreshTask: Task<Void, Never>?
    private var initialCurrentTripsLoadTask: Task<Void, Never>?

    // MARK: - Initialization

    /// Initializes a trips module data store
    /// - Parameter configuration: Module configuration containing UXL client and property store
    init(configuration: TripsModuleConfiguration) {
        self.configuration = configuration
        self.uxl = UXLService(
            uxl: configuration.uxlClient,
            propertyStore: configuration.propertyStore
        )
        self.tripsState = TripsDataState(
            diningConfiguration: configuration.diningConfiguration,
            salesforceConfiguration: configuration.salesforceConfiguration
        )
    }

    /// Initializes a data store with custom providers (used for testing/mocking)
    init(uxlProvider: UXLProvider, propertyStore: PropertyStore?) {
        self.configuration = nil
        self.uxl = UXLService(
            uxl: uxlProvider as! GraphQLProvider,
            propertyStore: propertyStore
        )
        self.tripsState = TripsDataState(
            diningConfiguration: .init(),
            salesforceConfiguration: .init()
        )
    }

}

// MARK: - Computed properties

extension DataStore {

    var showTripDetailsPublisher: AnyPublisher<Trip, Never> { showTripDetailsSubject.eraseToAnyPublisher() }
    var pushTripDetailPublisher: AnyPublisher<String, Never> { pushTripDetailSubject.eraseToAnyPublisher() }
    var externalActionPublisher: AnyPublisher<TripsExternalAction, Never> { externalActionSubject.eraseToAnyPublisher() }

    var loyaltyInfo: SharedLoyaltyInfo? { tripsState.loyaltyInfo }
//    var preferredCurrency: String { tripsState.preferredCurrency }
//    var useLocalCurrency: Bool { tripsState.useLocalCurrency }
    var allTrips: [Trip] { tripsState.allTrips }
    var currentTrips: [Trip] { tripsState.currentTrips }
    var pastTrips: [Trip] { tripsState.pastStays }

    var cancelledTrips: [Trip] { tripsState.cancelledTrips }
    var hasMoreCurrentTrips: Bool { tripsState.currentTripsPagination.hasNextPage }
    var hasMorePastTrips: Bool { tripsState.pastTripsPagination.hasNextPage }
    var hasMoreCancelledTrips: Bool { tripsState.cancelledTripsPagination.hasNextPage }
    var shouldRefreshCancelledTrips: Bool { tripsState.shouldRefreshCancelledTrips }
    var currentTripsLoadState: CurrentTripsLoadState { tripsState.currentTripsLoadState }
    var isAuthenticatedProfileReady: Bool {
        authenticationState.guestData != nil && loyaltyInfo != nil
    }

    func trip(id: TripId) -> Trip? {
        tripsState.getListTrip(withID: id)
    }

    func bundledTimeZoneIdentifier(for propertyId: String) async -> String? {
        await uxl.propertyStore?.bundledTimeZoneIdentifier(for: propertyId)
    }
}

// MARK: - DataStoreAction Dispatch

extension DataStore {

    /// Send a typed action with compile-time return type inference.
    ///
    /// Usage:
    /// ```swift
    /// // Compiler infers return type from action
    /// let trip = try await dataStore.send(.findTrip(...))
    /// ```
    @discardableResult
    func send<Action: DataStoreAction>(action: Action, requestId: String) async throws -> Action.Success {
        try Task.checkCancellation()
        return try await action.execute(on: tripsState, service: uxl, requestId: requestId)
    }
}

// MARK: - Authentication

extension DataStore: AuthAwareObserver {
    nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            await MainActor.run {
                self.updateAuthState(state)
            }
        }
    }
    
    func updateAuthState(_ state: AuthState) {
        let previousState = self.authenticationState
        self.authenticationState = state

        // Update uxl.customerId based on auth state
        if case .loggedIn(let guestData) = state {
            uxl.customerId = guestData.altCustomerId
        } else {
            uxl.customerId = nil
        }

        authenticatedProfileReadySubject.send(())

        switch state {
        case .loggedIn:
            if case .loggedIn = previousState {
                return
            } else {
                startPeriodicRefresh()
                startInitialCurrentTripsLoad()
            }
        case .loggedOut:
            stopPeriodicRefresh()
            stopInitialCurrentTripsLoad()
            tripsState.removeAllTrips()
        case .unknown, .authenticating:
            return
        }
    }

    @discardableResult
    func getAuthenticatedCustomerId(context: DataStoreContext? = nil) throws -> String {
        if case .loggedIn(let guestData) = authenticationState {
            return guestData.altCustomerId
        }
        throw DataStoreError.requiresGuestData(context: context, error: nil)
    }
}

// MARK: - Trips Loading and Refresh

extension DataStore {

    func loadCurrentTripsFirstPageIfNeeded(requestId: String) async throws {
        switch tripsState.currentTripsLoadState {
        case .loading, .loaded:
            return
        case .notLoaded, .failed:
            break
        }

        tripsState.currentTripsLoadState = .loading

        do {
            try await send(
                action: .fetchTrips(category: .current, segments: .currentTripCard),
                requestId: requestId
            )
            tripsState.currentTripsLoadState = .loaded
        } catch is CancellationError {
            tripsState.currentTripsLoadState = .notLoaded
            throw CancellationError()
        } catch {
            tripsState.currentTripsLoadState = .failed
            throw error
        }
    }

    private func startInitialCurrentTripsLoad() {
        initialCurrentTripsLoadTask?.cancel()
        initialCurrentTripsLoadTask = Task { [weak self] in
            guard let self else { return }
            do {
                try await loadCurrentTripsFirstPageIfNeeded(
                    requestId: "DataStore - initial current trips"
                )
            } catch is CancellationError {
                return
            } catch {
                print("Initial current trips load failed with: \(error)")
            }
        }
    }

    private func stopInitialCurrentTripsLoad() {
        initialCurrentTripsLoadTask?.cancel()
        initialCurrentTripsLoadTask = nil
    }

    private static let refreshInterval: Duration = .seconds(1800)

    private func startPeriodicRefresh() {
        periodicRefreshTask?.cancel()

        periodicRefreshTask = Task { [weak self] in
            let timer = AsyncTimerSequence.repeating(
                every: Self.refreshInterval,
                startingAt: Date().nextBoundary(.halfHour)
            )

            for await instant in timer {
                guard let self, !Task.isCancelled else { break }
                print("Periodic trips refresh: \(instant)")
                await self.refreshAllTrips()
            }
        }
    }

    private func stopPeriodicRefresh() {
        periodicRefreshTask?.cancel()
        periodicRefreshTask = nil
    }

    private func refreshCurrentTrips(requestId: String) async {
        await refreshTrips(
            action: FetchTripsAction(category: .current, segments: .currentTripCard, force: true),
            requestId: requestId
        )
    }

    private func refreshAllTrips() async {
        async let currentRefresh: Void = refreshCurrentTrips(
            requestId: "periodic-refresh-current"
        )
        async let pastRefresh: Void = refreshTrips(
            action: FetchPastTripsAction(force: true),
            requestId: "periodic-refresh-past"
        )
        async let cancelledRefresh: Void = refreshTrips(
            action: FetchTripsAction(category: .cancelled, segments: .cancelledTripCard, force: true),
            requestId: "periodic-refresh-cancelled"
        )

        await (currentRefresh, pastRefresh, cancelledRefresh)
    }

    private func refreshTrips<Action: DataStoreAction>(
        action: Action,
        requestId: String
    ) async {
        do {
            try await send(action: action, requestId: requestId)
        } catch is CancellationError {
            return
        } catch {
            print("\(action.description) refresh failed with: \(error)")
        }
    }
}

// MARK: - Utilities

extension DataStore {
    func waitForAuthenticatedProfileReadiness(
        timeout: DispatchQueue.SchedulerTimeType.Stride,
        timeoutError: DataStoreError
    ) async throws {
        if isAuthenticatedProfileReady {
            return
        }

        let publisher = authenticatedProfileReadySubject
            .prepend(())
            .setFailureType(to: DataStoreError.self)
            .timeout(timeout, scheduler: DispatchQueue.main, customError: { timeoutError })

        for try await _ in publisher.values {
            if isAuthenticatedProfileReady {
                return
            }
        }

        throw timeoutError
    }

    func setLoyaltyInfo(_ loyaltyInfo: SharedLoyaltyInfo?) {
        tripsState.loyaltyInfo = loyaltyInfo
        authenticatedProfileReadySubject.send(())
    }
    
    func openMapsFor(trip: Trip) {
    }

    func viewDelegate() -> (any TripsModuleViewDelegate)? {
        configuration?.delegate
    }

    /// Loads property data for a trip if not already loaded
    func loadPropertyDataIfNeeded(for trip: Trip) async {
        guard let propertyId = trip.property.id, trip.property.data == nil else { return }
        let properties = await uxl.properties(for: [propertyId]).discardingError().collect()
        if let data = properties.first {
            trip.property.data = data
        }
    }
}

// MARK: - User Benefits in Trip
extension DataStore {
    var memberTierName: LocalizedStringResource {
        if let loyaltyInfo {
            return loyaltyInfo.tierLevel.localizedName
        } else {
            return LoyaltyTier.member.localizedName
        }
    }
    
    var mobileConfig: MobileConfiguration {
        MobileConfigManager.shared.configuration
    }

    var isEliteUser: Bool {
        guard let loyalty = loyaltyInfo else { return false }
        return loyalty.tierLevel >= .gold
    }
    
    // late check out eligible
    func checkLateCheckOutEligible(for trip: Trip) async -> Bool {
        let excludedList = await getLateCheckoutProps()
        let showLateCheckOut = trip.isEligibleForLateCheckout(
            userIsEligible: isUserEligibleForLateCheckout,
            excludedPropertyIds: excludedList
        )
        return showLateCheckOut
    }
    
    // Complimentary Upgrade eligible
    func checkComplimentaryUpgradeEligible(for trip: Trip) -> Bool {
        return isEliteUser &&
        trip.reservation.isOnlineTravelAgent == false &&
        checkIsExcludedBrands(for: trip) == false &&
        checkIsExcludedProperty(for: trip) == false &&
        checkIsExcludedRewardProperty(for: trip) == false &&
        trip.property.data?.participateRewards == true
    }
    
    func welcomeGiftMessage(
        for trip: Trip,
        appConfig: AppConfiguration = AppContentConfigManager.shared.configuration
    ) -> String? {
        CheckInWelcomeGift.message(
            for: trip,
            rewardsLevel: loyaltyInfo?.rewardsLevel,
            appConfig: appConfig,
            mobileConfig: mobileConfig
        )
    }
    
    private func checkIsExcludedBrands(for trip: Trip) -> Bool {
        mobileConfig.noWelcomeGiftBrands.contains(trip.property.brand.code ?? "")
    }
    
    private func checkIsExcludedProperty(for trip: Trip) -> Bool {
        mobileConfig.noRewardsParticipationProperties.contains(trip.property.id ?? "")
    }
    
    private func checkIsExcludedRewardProperty(for trip: Trip) -> Bool {
        mobileConfig.noEliteGiftUpgradeProperties.contains(trip.property.id ?? "")
    }
}

enum CheckInWelcomeGift {
    /// China app content uses `*_zh` keys in Mobile Content V2.
    private static let welcomeGiftLocale = "zh"

    static func isEligible(
        trip: Trip,
        rewardsLevel: RewardsLevel?,
        mobileConfig: MobileConfiguration
    ) -> Bool {
        guard let rewardsLevel, rewardsLevel.welcomeGiftTierToken != nil else { return false }
        let brandCode = trip.property.brand.code ?? ""
        let propertyId = trip.property.id ?? ""
        return trip.reservation.isOnlineTravelAgent == false &&
        trip.property.data?.participateRewards == true &&
        mobileConfig.noWelcomeGiftBrands.contains(brandCode) == false &&
        mobileConfig.noRewardsParticipationProperties.contains(propertyId) == false &&
        mobileConfig.noEliteGiftUpgradeProperties.contains(propertyId) == false
    }

    static func message(
        for trip: Trip,
        rewardsLevel: RewardsLevel?,
        appConfig: AppConfiguration,
        mobileConfig: MobileConfiguration
    ) -> String? {
        guard isEligible(trip: trip, rewardsLevel: rewardsLevel, mobileConfig: mobileConfig) else { return nil }
        guard let brand = trip.property.brand.code, let rewardsLevel else { return nil }
        return appConfig.welcomeGiftMessage(
            brand: brand,
            rewardsLevel: rewardsLevel,
            isResort: trip.property.data?.isResort ?? false,
            locale: welcomeGiftLocale
        )
    }
}

// MARK: - External Events

extension DataStore {

    func request(externalAction: TripsExternalAction) {
        externalActionSubject.send(externalAction)
    }

    func showTripDetails(confirmationNumber: String, context: DataStoreContext? = nil) async throws {
        guard let trip = tripsState.tripsById.values.first(where: { $0.confirmationNumber == confirmationNumber }) else {
            throw DataStoreError.tripNotFoundForNewBooking(confirmationNumber: confirmationNumber, context: context, error: nil)
        }

        showTripDetailsSubject.send(trip)
    }

    func showTripDetails(_ trip: Trip) {
        showTripDetailsSubject.send(trip)
    }

    func pushTripDetailByConfirmationNumber(_ confirmationNumber: String) {
        pushTripDetailSubject.send(confirmationNumber)
    }
}

// MARK: - Late Checkout Management

extension DataStore {

    struct PropertyInfo: Codable {
        let propertyCode: String
        let pmsType: String

        enum CodingKeys: String, CodingKey {
            case propertyCode = "PropertyCode"
            case pmsType = "PMSType"
        }
    }

    private struct LateCheckoutFile: Codable {
        let LateCheckoutDisabledProperties: [String: PropertyInfo]?
    }

    /// Return the late checkout properties. If we've already loaded them, return
    /// immediately. Otherwise this will fetch (from a local file or remote URL)
    /// and populate the cache before returning.
    func getLateCheckoutProps() async -> [String]? {
        if let cached = lateCheckoutPropsDictionary {
            return Array(cached.keys)
        }

        await loadLateCheckoutProps()
        if let dict = lateCheckoutPropsDictionary {
            return Array(dict.keys)
        }
        return nil
    }

    /// Loads the late checkout properties from `MobileConfigManager`'s
    /// configured URL.
    private func loadLateCheckoutProps() async {
        guard let url = URL(string: MobileConfigManager.shared.configuration.lateCheckOutFileURL) else {
            self.lateCheckoutPropsDictionary = [:]
            return
        }
        do {
            let (fetched, _) = try await URLSession.shared.data(from: url)
            if let wrapper = try? JSONDecoder().decode(LateCheckoutFile.self, from: fetched) {
                if let props = wrapper.LateCheckoutDisabledProperties {
                    self.lateCheckoutPropsDictionary = props
                }
            }
        } catch {
            // On error, do not mark the cache as loaded so callers can retry
            // later. Log the error for diagnostics.
            print("Failed to load/parse lateCheckOut file at \(url): \(error)")
        }
    }

    /// Check if user is eligible for late checkout based on loyalty tier (Gold+)
    var isUserEligibleForLateCheckout: Bool {
        guard let loyalty = loyaltyInfo else { return false }

        switch loyalty.tierLevelType {
        case .GOLD_LIFETIME_MEMBER,
                .GOLD_ACHIEVER_MEMBER,
                .GOLD_REFERRAL_MEMBER:
            return true
        default:
            // Fallback: gold tier OR priority-eligible users also qualify
            return loyalty.tierLevel == .gold || isUserEligibleForPriorityLateCheckout
        }
    }

    /// Check if user is eligible for priority late checkout (Platinum+)
    var isUserEligibleForPriorityLateCheckout: Bool {
        guard let loyalty = loyaltyInfo else { return false }

        switch loyalty.tierLevelType {
        case .AMBASSADOR_ACHIEVER_MEMBER,
                .AMBASSADOR_REFERRAL_MEMBER,
                .TITANIUM_ACHIEVER_MEMBER,
                .TITANIUM_REFERRAL_MEMBER,
                .TITANIUM_LIFETIME_ELITE_MEMBER,
                .PLATINUM_LIFETIME_MEMBER,
                .PLATINUM_ACHIEVER_MEMBER,
                .PLATINUM_REFERRAL_MEMBER:
            return true
        default:
            // Fallback: treat users with a platinum tier as eligible
            return loyalty.tierLevel == .platinum
        }
    }
}

// MARK: - External Actions

extension DataStore {
    @discardableResult
    func processNewBookingEvent(confirmationNumber: String, context: DataStoreContext? = nil) async throws -> Trip {
        do {
            let trip = try await send(
                action: .fetchTripByConfirmation(
                    confirmationNumber: confirmationNumber,
                    segments: .tripDetailByConfirmation,
                    force: true
                ),
                requestId: "processNewBookingEvent - fetchTripByConfirmation \(confirmationNumber)"
            )
            return trip
        } catch is CancellationError {
            throw CancellationError()
        } catch {
            throw DataStoreError.tripNotFoundForNewBooking(
                confirmationNumber: confirmationNumber,
                context: context,
                error: error
            )
        }
    }

    func refreshCurrentTripsInBackground() {
        Task { [weak self] in
            guard let self else { return }
            await refreshCurrentTrips(requestId: "refreshCurrentTripsInBackground")
        }
    }
}

// MARK: - Payment Method

extension DataStore {
    func fetchPaymentMethods() async throws -> [PaymentMethodInfo] {
        guard let delegate = configuration?.delegate else {
            return []
        }
        for try await paymentMethods in delegate.loadPaymentMethods(true) {
            return paymentMethods
        }
        return []
    }
    
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error> {
        return configuration?.delegate?.loadCreditCardTypes() ?? AsyncThrowingStream {
            $0.finish()
        }
    }
    
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error> {
        return configuration?.delegate?.loadCreditCardPurposes() ?? AsyncThrowingStream {
            $0.finish()
        }
    }
    
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        guard let configuration, let delegate = configuration.delegate else { throw NSError() }
        return try await delegate.addPaymentMethod(for: input)
    }
    
    func editPaymentMethod(for paymentMethodId: String, with input: PaymentMethodInput) async throws {
        guard let configuration, let delegate = configuration.delegate else { throw NSError() }
        return try await delegate.editPaymentMethod(for: paymentMethodId, with: input)
    }
    
    func delete(paymentMethodId: String) async throws -> [PaymentMethodInfo] {
        guard let configuration, let delegate = configuration.delegate else { throw NSError() }
        try await delegate.delete(paymentMethodId: paymentMethodId)
        for try await paymentMethods in delegate.loadPaymentMethods(true) {
            return paymentMethods
        }
        return []
    }
}
