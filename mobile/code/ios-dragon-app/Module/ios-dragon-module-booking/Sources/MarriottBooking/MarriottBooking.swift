import SwiftUI
import UXL
import Combine
import CommonData
import Common

public class BookingModuleConfiguration {
    var uxlClient: GraphQLProvider
    var authEnvironment: AuthEnvironment
    var propertyStore: PropertyStore
    var delegate: BookingModuleDelegate
    var currencyExchanger: Currency.Exchanger
    
    public init(
        uxlClient: GraphQLProvider,
        authEnvironment: AuthEnvironment,
        currencyExchanger: Currency.Exchanger,
        propertyStore: PropertyStore,
        delegate: BookingModuleDelegate
    ) {
        self.uxlClient = uxlClient
        self.authEnvironment = authEnvironment
        self.currencyExchanger = currencyExchanger
        self.propertyStore = propertyStore
        self.delegate = delegate
    }
}

@MainActor
public class BookingModule {
    var configuration: BookingModuleConfiguration
    
    @State var dataStore: DataStore
    @State var state = BookingState()
    
    public init(configuration: BookingModuleConfiguration) {
        self.configuration = configuration
        dataStore = DataStore(configuration: configuration)
        state.paymentAcceptanceDataSource = dataStore
    }
    
    public func refresh(currencies: [Common.ExchangeableCurrency]) {
        configuration.currencyExchanger = .init(currencies: currencies)
    }
}

public protocol ShopData {}

// MARK: - Views
public extension BookingModule {
    @MainActor
    func configureRoomList(propertyId: String) {
        dataStore.propertyId = propertyId
    }

    @MainActor
    func groupBookingRoomList(
        propertyId: String,
        context: GroupBookingContext,
        property: PropertyData?,
        searchCriteria: CommonData.SearchCriteria
    ) -> some View {
        if let property {
            state.currentProperty = property
            dataStore.propertyId = property.id
        } else {
            dataStore.propertyId = propertyId
        }

        return roomListView(property: property, searchCriteria: searchCriteria)
            .environment(\.groupBookingEnvironment, context)
    }

    @MainActor
    func roomListView(property: PropertyData?, searchCriteria: CommonData.SearchCriteria) -> some View {
        if let property {
            state.currentProperty = property
            dataStore.propertyId = property.id
        }

        return RoomListRootView(searchCriteria: searchCriteria)
            .navigationDestination(for: Destination.self) { destination in
                Group {
                    switch destination {
                    case .rateList(_, let rateListSearchCriteria):
                        RateListView(searchCriteria: rateListSearchCriteria)
                    case .reviewReseveration(_, let reviewSearchCriteria):
                        ReviewReservationView(searchCriteria: reviewSearchCriteria)
                    case .reseverationConfimation(let confirmationSearchCriteria):
                        ReserverationConfirmationView(searchCriteria: confirmationSearchCriteria)
                    case .hotelDetail(let propertyData):
                        AnyView(self.configuration.delegate.requestHotelDetail(for: propertyData, searchCriteria: nil))
                    case .addPaymentMethod(let propertyId, let paymentMethod):
                        PaymentMethodEditScreen(
                            propertyId: propertyId,
                            paymentMethod: paymentMethod
                        )
                    case .selectPaymentMethod:
                        PaymentMethodListScreen()
                    case .editGuestInformation(let guestProfile, let commerceCart):
                        EditGuestInformationView(guestProfile: guestProfile)
                    case .roomPreferences(let searchCriteria):
                        RoomPreferencesView(searchCriteria: searchCriteria)
                    case .roomSubPreferences(let category, let availablePreferences, let selectedPreference, let disabledPreference, let onSelect):
                        RoomSubPreferencesView(
                            category: category,
                            availablePreferences: availablePreferences,
                            selectedPreference: selectedPreference,
                            disabledPreference: disabledPreference,
                            onSelect: onSelect
                        )
                    case .roomSubPreferencesDynamic(let category, let availablePreferences, let selectedPreference, let disabledPreference, let onSelect):
                        RoomSubPreferencesView(
                            category: category,
                            availablePreferences: availablePreferences,
                            selectedPreference: selectedPreference,
                            disabledPreference: disabledPreference,
                            onSelect: onSelect
                        )
                    case .awards(let confirmationNumber, let propertyId):
                        AnyView(self.configuration.delegate.requestAwardsView(for: confirmationNumber, propertyId: propertyId))
                    case .redeemFNA:
                        RedeemFNAView()
                    }
                }
                .environment(self.state)
                .environment(self.dataStore)
                .hotelBrand(from: property?.brandCode)
            }
            .environment(self.state)
            .environment(self.dataStore)
            .snackbarContainer()
    }

    @MainActor
    func roomDetailsView(roomId: String, roomDescription: String?, roomName: String?, property: PropertyData) -> some View {
        state.currentProperty = property

        let room = Room(
            id: roomId,
            type: "",
            description: roomDescription,
            name: roomName,
            rates: []
        )

        return RoomDetailView(room: room)
            .environment(state)
            .environment(dataStore)
    }

    @MainActor
    func roomDetailsView(roomDescription: String?, roomName: String?, property: PropertyData, roomTypeDetails: [RoomTypeDetail]) -> some View {
        state.currentProperty = property

        let details = roomTypeDetails.map {
            RoomDetailModel(title: $0.title, descriptions: $0.descriptions)
        }

        let room = Room(
            id: "",
            type: "",
            description: roomDescription,
            name: roomName,
            rates: [],
            details: details
        )

        return RoomDetailView(room: room, skipFetch: true)
            .environment(state)
            .environment(dataStore)
    }
}

public extension BookingModule {
    @MainActor
    func loggedInUser(_ loyaltyInfo: SharedLoyaltyInfo?) {
        // Update the environment with the loyalty info
        dataStore.loyaltyInfo = loyaltyInfo

        if let loyaltyInfo {
            state.guestProfile = .init(memberNo: loyaltyInfo.memberNumber,
                                       familyName: loyaltyInfo.localSurname ?? loyaltyInfo.surname,
                                       givenName: loyaltyInfo.localGivenName ?? loyaltyInfo.givenName,
                                       transliteratedfamilyName: loyaltyInfo.surname,
                                       transliteratedGivenName: loyaltyInfo.givenName,
                                       phoneNumber: loyaltyInfo.contactInfo?.phoneNo ?? "",
                                       email: loyaltyInfo.contactInfo?.email ?? "",
                                       alternateEmail: loyaltyInfo.contactInfo?.alternativeEmail,
                                       state: loyaltyInfo.contactInfo?.address.province,
                                       city: loyaltyInfo.contactInfo?.address.city,
                                       address1: loyaltyInfo.contactInfo?.address.line1,
                                       address2: loyaltyInfo.contactInfo?.address.line2,
                                       postalCode: loyaltyInfo.contactInfo?.address.postalCode,
                                       currentPointsBalance: loyaltyInfo.currentPointsBalance
            )
            state.tempGuestProfile = nil
        } else {
            state.guestProfile = .default
            state.tempGuestProfile = nil
        }
        state.payment = nil
    }
}

public extension BookingModule {
    func updateOrder(confirmationNumber: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, roomName: String, roomDesc: String, originalTripInfo: SearchCriteria) {
        state.modifyReservationParams = .init(confirmationNumber: confirmationNumber, orderRevisionNumber: orderRevisionNumber, reservationRevisionNumber: reservationRevisionNumber, roomName: roomName, roomDesc: roomDesc, originalTripInfo: originalTripInfo)
    }
    
    func clearOrder() {
        state.modifyReservationParams = nil
    }
    
    func updatePaymentMethod(confirmationNumber: String, paymentMethodId: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        try await dataStore.updatePaymentMethod(for: confirmationNumber, paymentId: paymentMethodId, propertyId: propertyId, orderRevisionNumber: orderRevisionNumber, reservationRevisionNumber: reservationRevisionNumber)
    }
}
