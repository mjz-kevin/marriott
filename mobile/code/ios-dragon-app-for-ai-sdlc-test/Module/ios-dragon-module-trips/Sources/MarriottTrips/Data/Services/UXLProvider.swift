//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/19/24.
//

import Foundation
import Combine
import UXL
@preconcurrency import Apollo

enum TripsUXLError: Error {
    case needsImplementation

    // queries
    case tripsRequestFailed
    case tripDetailsRequestFailed
    case tripNUAStatusRequestFailed
    case findReservationRequestFailed
    case crmTokenRequestFailed
    case deviceRegistrationTokenRequestFailed

    // mutations
    case addOrderToProfileOperationFailed
    case cancelAwardOrderOperationFailed
    case cancelOrderOperationFailed
    case cancelOrderLineItemOperationFailed
    case confirmCancelOrderOperationFailed
    case confirmCancelOrderLineItemOperationFailed
    case createDigitalCheckInOperationFailed
    case createDigitalCheckoutOperationFailed
    case createStayServiceRequestOperationFailed
    case createAwardOrderOperationFailed
    case updateAwardOrderOperationFailed
}

enum UXLServiceError: Error {
    case responseError(code: String?, message: String?)
    case missingData
    case unknown
}

protocol UXLProvider: UXLQueries, UXLMutations, Sendable {}

protocol UXLQueries: Sendable {
    // MARK: - Query Methods

    // Trips
    func trip(confirmationNumber: String, segments: Set<TripDataSegment>, force: Bool, stayRequestedBy: String?) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderFragment, Error>
    func trips(category: TripCategory, segments: Set<TripDataSegment>, customerId: String, limit: Int?, offset: Int?, force: Bool, stayRequestedBy: String?) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderConnectionFragment, Error>
    func findTrip(confirmationNumber: String, firstName: String, lastName: String, startDate: Date) async throws -> sending Trip

    // Crm Token
    func crmToken(type: TripsUXLGraph.HotelOpsCrmType, altCustomerId: String, propertyCode: String) async throws -> sending CRMToken
    
    // Upsells
    func upsells(orderId: String, itemId: String, membersOnly: Bool?, sortOrder: TripsUXLGraph.OrderLineItemUpsellSort?, limit: Int?, offset: Int?, propertyId: String?, force: Bool) async throws -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsOrderItemUpsellConnectionFragment, Error>

    func accountActivity(
        customerId: String,
        sort: String ,
        numberOfMonths: Int32,
        force: Bool
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsLoyaltyInformationFragment, Error>
}

protocol UXLMutations: Sendable {
    // MARK: - Mutation Methods

    // Order cancellation
    func cancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderResponse
    func confirmCancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderConfirmation

    // Check-in/Check-out
    func checkIn(orderId: String, lineItemId: String, confirmationNumber: String, propertyId: String, arrivalTime: LocalTime, arrivalDate: LocalDate, departureTime: LocalTime?, departureDate: LocalDate?, digitalKeyRequested: Bool, housekeepingOption: Stay.HousekeepingInfo.Option, parkingOption: Stay.ParkingInfo.Option?, currencyOption: Stay.CurrencyInfo.Option, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment
    func checkOut(orderId: String, lineItemId: String, email: String, phone: String, propertyId: String, arrivalDate: LocalDate, departureTime: LocalTime?, currencyOption: String?, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment

    // Service requests
    func requestServices(inputs: [ServiceRequestInput], orderId: String, propertyId: String?, arrivalDate: LocalDate, departureDate: LocalDate) async throws -> RequestServicesResponse

    // Profile management
    func addOrderToProfile(orderId: String, lineItemId: String, rewardsNumber: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, requestedBy: String?, customerId: String?, givenName: String, surname: String) async throws -> sending TripsUXLGraph.IOSChinaTripsCommerceOrderFragment

    // Award management
    func createAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws -> CreateAwardRequestSuccess
    func updateAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws
    func cancelAwardRequest(orderId: String, lineItemId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws
    
    
}

