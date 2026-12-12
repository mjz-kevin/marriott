//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 1/7/25.
//

import Foundation
import SwiftUI
import Common
import CommonUI
import CommonData
import MBoxes

public protocol TripsModuleDelegate: TripsModuleOperationsDelegate, TripsModuleViewDelegate {}

@MainActor
public protocol TripsModuleOperationsDelegate {
    func requestNewReservation()
    func requestAddFavorite(for property: PropertyData, value: Bool)
    func requestBookAnotherRoom(for property: PropertyData)
    func requestModifyBooking(confirmationNumber: String, property: PropertyData, type: BookingModificationType)
    
    // Payment Method
    func loadPaymentMethods(_ forceLoad: Bool) -> any AsyncSequence<[PaymentMethodInfo], any Error>
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error>
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error>
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String
    func editPaymentMethod(for paymentMethodId: String, with input: Common.PaymentMethodInput) async throws
    func delete(paymentMethodId: String) async throws
    func updatePaymentMethod(confirmationNumber: String, paymentMethodId: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws
    @MainActor
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String], prequalFilter: String) async throws -> CobrandModel?
    func requestLoyaltyRefresh() async throws
}

public enum BookingModificationType {
    case dates // goes to date selection
    case room // dates locked, goes to room selection
    case roomUpgrade(productId: String) // dates and room locked, goes to payment
}

@MainActor
public protocol TripsModuleViewDelegate {
    associatedtype LoyaltyBenefitsView: View
    func requestLoyaltyBenefitsView(tier: LoyaltyTier?) -> LoyaltyBenefitsView

    associatedtype ParkingTransitView: View
    func requestParkingAndTransitView(for property: PropertyData) -> ParkingTransitView
    
    associatedtype HotelDetailsView: View
    func requestHotelDetailsView(for property: PropertyData) -> HotelDetailsView
    
    associatedtype SpaView: View
    func requestSpaView(for property: PropertyData) -> SpaView
    
    associatedtype FitnessView: View
    func requestFitnessView(for property: PropertyData) -> FitnessView
    
    associatedtype AttractionsView: View
    func requestAttractionsView(for property: PropertyData) -> AttractionsView
    
    associatedtype GolfView: View
    func requestGolfView(for property: PropertyData) -> GolfView
    
    associatedtype RoomDetailsView: View
    func requestRoomDetailsView(for roomId: String?, roomDescription: String?, roomName: String?, at property: PropertyData, roomTypeDetails: [RoomTypeDetail]) -> RoomDetailsView

    associatedtype RoomListView: View
    func requestRoomListView(for property: PropertyData, confirmationNumber: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, arrivalDate: String, departureDate: String, roomName: String, roomDesc: String, roomsAndGuests: RoomsAndGuestsData) -> RoomListView
    
    associatedtype DiningCarouselView: View
    func requestDiningCarouselView(for property: PropertyData) -> DiningCarouselView
    
    associatedtype DiningListView: View
    func requestDiningListView(for property: PropertyData) -> DiningListView

    associatedtype RestaurantDetailsView: View
    func requestRestaurantDetailsView(for restaurant: PropertyRestaurant, at property: PropertyData) -> RestaurantDetailsView

    associatedtype AwardsView: View
    func requestAwardsView(for confirmationNumber: String, propertyId: String?) -> AwardsView
}
