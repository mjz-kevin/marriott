//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/18/24.
//

import Foundation
import UXL
import Apollo

final class MockUXL: UXLProvider {
    func upsells(orderId: String, itemId: String, membersOnly: Bool?, sortOrder: TripsUXLGraph.OrderLineItemUpsellSort?, limit: Int?, offset: Int?, propertyId: String?, force: Bool) async throws -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsOrderItemUpsellConnectionFragment, any Error> {
        fatalError()
    }

    func upsell(orderId: String, itemId: String, membersOnly: Bool?, sortOrder: TripsUXLGraph.OrderLineItemUpsellSort?, limit: Int?, offset: Int?, propertyId: String?, force: Bool) async -> sending AsyncThrowingStream<[UpsellOption], any Error> {
        fatalError()
    }
    
    func findTrip(confirmationNumber: String, firstName: String, lastName: String, startDate: Date) async throws -> sending Trip {
        fatalError()
    }
    
    func crmToken(type: TripsUXLGraph.HotelOpsCrmType, altCustomerId: String, propertyCode: String) async throws -> sending CRMToken {
        fatalError()
    }
    
    func cancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderResponse {
        fatalError()
    }

    func confirmCancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderConfirmation {
        fatalError()
    }
    
    func checkIn(orderId: String, lineItemId: String, confirmationNumber: String, propertyId: String, arrivalTime: LocalTime, arrivalDate: LocalDate, departureTime: LocalTime?, departureDate: LocalDate?, digitalKeyRequested: Bool, housekeepingOption: Stay.HousekeepingInfo.Option, parkingOption: Stay.ParkingInfo.Option?, currencyOption: Stay.CurrencyInfo.Option, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment {
        fatalError()
    }

    func checkOut(orderId: String, lineItemId: String, email: String, phone: String, propertyId: String, arrivalDate: LocalDate, departureTime: LocalTime?, currencyOption: String?, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment {
        fatalError()
    }
    
    func requestServices(inputs: [ServiceRequestInput], orderId: String, propertyId: String?, arrivalDate: LocalDate, departureDate: LocalDate) async throws -> RequestServicesResponse {
        fatalError()
    }
    
    func addOrderToProfile(orderId: String, lineItemId: String, rewardsNumber: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, requestedBy: String?, customerId: String?, givenName: String, surname: String) async throws -> sending TripsUXLGraph.IOSChinaTripsCommerceOrderFragment {
        fatalError()
    }
    
    func createAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws -> CreateAwardRequestSuccess {
        fatalError()
    }
    
    func updateAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        fatalError()
    }
    
    func cancelAwardRequest(orderId: String, lineItemId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        fatalError()
    }

    func trip(
        confirmationNumber: String,
        segments: Set<TripDataSegment>,
        force: Bool,
        stayRequestedBy: String?
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderFragment, Error> {
        fatalError()
    }

    func trips(
        category: TripCategory,
        segments: Set<TripDataSegment>,
        customerId: String,
        limit: Int?,
        offset: Int?,
        force: Bool,
        stayRequestedBy: String?
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderConnectionFragment, Error> {
        fatalError()
    }

    func accountActivity(
        customerId: String,
        sort: String ,
        numberOfMonths: Int32,
        force: Bool
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsLoyaltyInformationFragment, Error> {
        fatalError()
    }

}
