//
//  File.swift
//  Trips
//
//  Created by Alan Downs on 12/18/24.
//

import SwiftUI
import UXL
import Combine
import CommonData
import Common
import CommonUI

public struct TripsModuleConfiguration {
    var uxlClient: GraphQLProvider
    var authEnvironment: AuthEnvironment
    var delegate: (any TripsModuleDelegate)?
    var propertyStore: PropertyStore
    var salesforceConfiguration: SalesforceConfiguration
    var diningConfiguration: DiningConfiguration
    
    public init(uxlClient: GraphQLProvider, authEnvironment: AuthEnvironment, delegate: (any TripsModuleDelegate)?, propertyStore: PropertyStore) {
        self.uxlClient = uxlClient
        self.authEnvironment = authEnvironment
        self.delegate = delegate
        self.propertyStore = propertyStore
        
        // temporary
        self.salesforceConfiguration = SalesforceConfiguration()
        self.diningConfiguration = DiningConfiguration()
    }
    
    public struct SalesforceConfiguration {
        #if DEBUG
        let baseUrl = "https://marriottintl--dttuat.sandbox.my.salesforce.com/services"
        #else
        let baseUrl = "https://marriottintl.my.salesforce.com/services"
        #endif

        let communityId: String = "0DB370000005U9qGAE"
        let defaultPollingTime = 15.0
        let notificationPollingTime = 60.0
        let messageBatchSize = 100
    }
    
    public struct DiningConfiguration {
        #if DEBUG
        let baseUrl: String = "https://marriott-fb.sandbox.iris.net"
        #else
        let baseUrl: String = "https://marriott-fb.iris.net"
        #endif
    }
}

public class TripsModule {
    let configuration: TripsModuleConfiguration
    let dataStore: DataStore
    let viewFetcher: ViewFetcher
    let environment: TripsEnvironment
    var cancellables: Set<AnyCancellable> = []

    @MainActor
    public init(configuration: TripsModuleConfiguration) {
        self.configuration = configuration
        self.environment = TripsEnvironment()
        dataStore = DataStore(configuration: configuration)
        viewFetcher = ViewFetcher(delegate: configuration.delegate)
        DeeplinkManager.shared.register(self)
        
        Task {
            await configuration.authEnvironment.register(module: dataStore)
        }

        setupExternalActions()
    }
}

// MARK: - Views
public extension TripsModule {
    @MainActor
    func mainView() -> some View {
        ContentView()
            .environment(dataStore)
            .environment(\.viewFetcher, viewFetcher)
            .snackbarContainer()
    }
    
    @MainActor
    func quickAccessView() -> some View {
        TripQuickAccessView()
            .environment(dataStore)
            .tripsNavigationDestinations()
    }

    /// Returns an AwardsScreen view for the trip with the given confirmation number.
    @MainActor
    func awardsView(for confirmationNumber: String, propertyId: String? = nil, isFromBooking: Bool = false) -> some View {
        AwardsContainerView(
            confirmationNumber: confirmationNumber,
            propertyId: propertyId,
            dataStore: dataStore,
            viewFetcher: viewFetcher,
            isFromBooking: isFromBooking
        )
    }
}

// MARK: - Inputs
public extension TripsModule {
    @MainActor
    func showTripDetails(for confirmationNumber: String) async throws {
        let trip = try await dataStore.processNewBookingEvent(confirmationNumber: confirmationNumber)
        dataStore.showTripDetails(trip)
        dataStore.refreshCurrentTripsInBackground()
    }

    /// Immediately pushes trip detail screen for the given confirmation number.
    /// The detail screen fetches its own data — no async wait before navigation.
    @MainActor
    func showTripDetailByConfirmationNumber(_ confirmationNumber: String) {
        dataStore.pushTripDetailByConfirmationNumber(confirmationNumber)
    }

    @MainActor
    func addTrip(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        guestProfile: GuestProfile
    ) async throws {
        let givenName = guestProfile.transliteratedGivenName?.nilIfEmpty() ?? guestProfile.givenName.nilIfEmpty()
        let surname = guestProfile.transliteratedfamilyName?.nilIfEmpty() ?? guestProfile.familyName.nilIfEmpty()

        try await dataStore.send(
            action: .attachTripToProfile(
                tripId: orderId,
                itemId: itemId,
                propertyId: propertyId,
                orderRevisionNumber: orderRevisionNumber,
                reservationRevisionNumber: reservationRevisionNumber,
                requestedBy: requestedBy,
                givenName: givenName,
                surname: surname
            ),
            requestId: "TripsModule - attachTripToProfile \(confirmationNumber)"
        )
    }

    @MainActor
    func attachGuestBookingToProfile(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        guestProfile: GuestProfile
    ) async throws {
        try await waitForAuthenticatedProfileReadiness()
        try await addTrip(
            orderId: orderId,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            propertyId: propertyId,
            orderRevisionNumber: orderRevisionNumber,
            reservationRevisionNumber: reservationRevisionNumber,
            requestedBy: requestedBy,
            guestProfile: guestProfile
        )
    }

    @MainActor
    func refreshModifiedBooking(confirmationNumber: String) async throws {
        try await dataStore.processNewBookingEvent(confirmationNumber: confirmationNumber)
        dataStore.refreshCurrentTripsInBackground()
    }

    @MainActor
    func loggedInUser(_ loyaltyInfo: SharedLoyaltyInfo?) {
        dataStore.setLoyaltyInfo(loyaltyInfo)
    }

    /// Fetch Awards info for a confirmation number
    @MainActor
    func fetchAwards(for confirmationNumber: String, force: Bool = false) async throws -> Awards? {
        let trip = try await dataStore.send(
            action: .fetchTripByConfirmation(
                confirmationNumber: confirmationNumber,
                segments: [.awards, .room],
                force: force
            ),
            requestId: "TripsModule - fetchAwards \(confirmationNumber)"
        )
        return trip.awards
    }
    /// Cancel NUA award request for a confirmation number
    @MainActor
    func cancelAwardRequest(for confirmationNumber: String) async throws {
        let trip = try await dataStore.send(
            action: .fetchTripByConfirmation(
                confirmationNumber: confirmationNumber,
                segments: [.awards, .room]
            ),
            requestId: "TripsModule - cancelAwardRequest fetch \(confirmationNumber)"
        )
        try await dataStore.send(
            action: .cancelAwardRequest(trip),
            requestId: "TripsModule - cancelAwardRequest \(confirmationNumber)"
        )
    }
}

private extension TripsModule {

    @MainActor
    func waitForAuthenticatedProfileReadiness() async throws {
        if dataStore.isAuthenticatedProfileReady {
            return
        }
        try await dataStore.waitForAuthenticatedProfileReadiness(
            timeout: .seconds(3),
            timeoutError: DataStoreError.requiresGuestData(context: nil)
        )
    }
}

// MARK: - AuthAwareObserver
extension TripsModule {
    nonisolated public func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            await dataStore.updateAuthState(state)
        }
    }
}

// MARK: - External Actions/Delegate
enum TripsExternalAction {
    case newReservation
    case addFavorite(property: PropertyData, value: Bool)
    case modifyBooking(confirmationNumber: String, property: PropertyData, type: BookingModificationType)
    case bookAnotherRoom(property: PropertyData)
}

extension TripsModule {
    @MainActor
    func setupExternalActions() {
        dataStore.externalActionPublisher
            .print("External Action Request Received")
            .sink { action in
                switch action {
                case .newReservation:
                    self.configuration.delegate?.requestNewReservation()
                case .addFavorite(let property, let value):
                    self.configuration.delegate?.requestAddFavorite(for: property, value: value)
                case .modifyBooking(let confirmationNumber, let property, let modificationType):
                    self.configuration.delegate?.requestModifyBooking(confirmationNumber: confirmationNumber, property: property, type: modificationType)
                case .bookAnotherRoom(let property):
                    self.configuration.delegate?.requestBookAnotherRoom(for: property)
                }
            }
            .store(in: &cancellables)
    }
}

public extension TripsModule {
    
    @ViewBuilder
    func withNavigationEnvironment<Content: View>(_ content: Content) -> some View {
        content
            .environment(dataStore)
            .environment(\.viewFetcher, viewFetcher)
    }
}

// MARK: - Deeplink Handler
extension TripsModule: DeeplinkModule {
    @MainActor
    public func handleDeeplink(url: URL) -> Bool {
        switch url.fidName?.lowercased() {
        case "sfc":
            let params = url.lowercasedQueryParameters
            guard let confirmationNumber = params["confirmationNumber"] else { return false }

            environment.activeLauncher = .chatService(confirmationNumber)
            return true

        default:
            return false
        }
    }
}
