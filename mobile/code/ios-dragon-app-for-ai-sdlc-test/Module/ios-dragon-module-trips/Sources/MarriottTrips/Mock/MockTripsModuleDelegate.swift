//
//  MockTripsModuleDelegate.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/28/25.
//

import SwiftUI
import Common
import CommonUI
import CommonData
import MBoxes

@MainActor
public class MockTripsModuleDelegate: TripsModuleDelegate {

    public var wishlistStorage: [String: Bool] = [:]
    
    public init() { }
    
    // MARK: - TripsModuleOperationsDelegate

    public func requestNewReservation() {
        print("Request new reservation")
    }

    public func requestAddFavorite(for property: PropertyData, value: Bool) {
        print("Request add favorite for property \(property.id), value: \(value)")
    }

    public func requestBookAnotherRoom(for property: PropertyData) {
        print("Request book another room for property \(property.id)")
    }

    public func requestModifyBooking(confirmationNumber: String, property: PropertyData, type: BookingModificationType) {
        print("Request modify booking \(confirmationNumber), type: \(type)")
    }
    
    public func loadPaymentMethods(_ forceLoad: Bool) -> any AsyncSequence<[CommonUI.PaymentMethodInfo], any Error> {
        print("Load payment methods with false: \(forceLoad)")
        return AsyncThrowingStream() {
            $0.finish()
        }
    }
    
    public func loadCreditCardTypes() -> any AsyncSequence<[CommonUI.PickerData], any Error> {
        print("Load credit card types")
        return AsyncThrowingStream() {
            $0.finish()
        }
    }
    
    public func loadCreditCardPurposes() -> any AsyncSequence<[CommonUI.PickerData], any Error> {
        print("Load credit card purposes")
        return AsyncThrowingStream() {
            $0.finish()
        }
    }
    
    public func addPaymentMethod(for input: Common.PaymentMethodInput) async throws -> String {
        print("Add payment method for \(input)")
        return ""
    }
    
    public func editPaymentMethod(for paymentMethodId: String, with input: Common.PaymentMethodInput) async throws {
        print("Edit payment method for \(paymentMethodId)")
    }
    
    public func delete(paymentMethodId: String) async throws {
        print("delete payment method for \(paymentMethodId)")
    }
    
    public func updatePaymentMethod(confirmationNumber: String, paymentMethodId: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        print("Update payment method for \(confirmationNumber)")
    }
    
    public func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter : String], prequalFilter: String) async throws -> CobrandModel? {
        nil
    }
    
    public func requestLoyaltyRefresh() async throws {
        print("refresh loyalty profile")
    }

    // MARK: - TripsModuleViewDelegate

    public func requestLoyaltyBenefitsView(tier: LoyaltyTier?) -> some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(spacing: .space.small) {
                Text("Platinum Elite Benefits".uppercased())
                    .textStyle(.overline)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Image(icon: .system(type: .star_outline))
                    .constrain(width: 24, height: 24)
                    .accessibilityIdentifier("listItemTrailingIcon")
            }
            VStack(alignment: .leading, spacing: .space.medium) {
                Text("Eligible for Complimentary Upgrade")
                    .textStyle(.subtitleLarge)
                Text(
                    "Based on room availability at check-in, we'll do our best to upgrade your room."
                )
                .textStyle(.bodySmall)
            }
            VStack(alignment: .leading, spacing: .space.medium) {
                Text("Request Late Checkout")
                    .textStyle(.subtitleLarge)
                Text(
                    "As a Platinum Elite member, your benefits include priority late checkout. We'll do our best to accommodate your request upon your arrival."
                )
                .textStyle(.bodySmall)
            }
            VStack(alignment: .leading, spacing: .space.medium) {
                Text("Arrival Gift")
                    .textStyle(.subtitleLarge)
                Text(
                    "Enjoy a welcome gift of 1,000 points. If you prefer the food and beverage item, let us know when you arrive."
                )
                .textStyle(.bodySmall)
            }
        }
        .foregroundStyle(.theme.text.defaultInverse)
        .fullWidthCardStyle(with: .theme.loyaltyGradient.platinum)
    }

    public func requestOffersView() -> some View {
        Text("Offers View")
    }

    public func requestParkingAndTransitView(for property: PropertyData) -> some View {
        Text("Parking and Transit View")
    }

    public func requestPlanYourStayView(for property: PropertyData) -> some View {
        Text("Plan Your Stay View")
    }

    public func requestHotelDetailsView(for property: PropertyData) -> some View {
        Text("Hotel Details View")
    }

    public func requestSpaView(for property: PropertyData) -> some View {
        Text("Hotel Spa View")
    }

    public func requestGolfView(for property: PropertyData) -> some View {
        Text("Hotel Golf View")
    }

    public func requestFitnessView(for property: PropertyData) -> some View {
        Text("Hotel Fitness View")
    }

    public func requestAttractionsView(for property: PropertyData) -> some View {
        Text("Hotel Attractions View")
    }

    public func requestRoomDetailsView(for roomId: String?, roomDescription: String?, roomName: String?, at property: PropertyData, roomTypeDetails: [RoomTypeDetail]) -> some View {
        Text("Room Details View")
    }
    
    public func requestRoomListView(for property: PropertyData, confirmationNumber: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, arrivalDate: String, departureDate: String, roomName: String, roomDesc: String, roomsAndGuests: RoomsAndGuestsData) -> some View {
        List {
            Section("Property") {
                LabeledContent("id", value: property.id)
                LabeledContent("name", value: property.name)
                LabeledContent("brandCode", value: property.brandCode)
                LabeledContent("brandName", value: property.brandName)
            }
            Section("Reservation") {
                LabeledContent("confirmationNumber", value: confirmationNumber)
                LabeledContent("orderRevisionNumber", value: orderRevisionNumber, format: .number)
                LabeledContent("reservationRevisionNumber", value: reservationRevisionNumber, format: .number)
                LabeledContent("arrivalDate", value: arrivalDate)
                LabeledContent("departureDate", value: departureDate)
            }
        }
        .navigationTitle("Room List")
    }
    
    public func requestDiningCarouselView(for property: PropertyData) -> some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: .space.large) {
                ForEach(0..<4) { _ in
                    VStack(
                        alignment: .leading,
                        spacing: .spaceRole.cardMarginDefault
                    ) {
                        RoundedRectangle(cornerRadius: 14)
                            .fill(.theme.solidOverlay.modal)
                            .frame(width: 147, height: 221)

                        Text("inHotelDining")
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                    }
                }
            }
        }
        .accessibilityIdentifier("diningCarouselView")
    }
    
    public func requestDiningListView(for property: PropertyData) -> some View {
        Text("Dining List View")
    }

    public func requestRestaurantDetailsView(for restaurant: PropertyRestaurant, at property: PropertyData) -> some View {
        Text("Restaurant Details View")
    }

    public func requestAwardsView(for confirmationNumber: String, propertyId: String?) -> some View {
        EmptyView()
    }
}

// MARK: - ViewFetcher Extension

extension ViewFetcher {
    static var mockFetcher: ViewFetcher {
        ViewFetcher(delegate: MockTripsModuleDelegate())
    }
}
