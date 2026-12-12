//
//  BookingModuleDelegate.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/8/13.
//

import CommonData
import SwiftUI
import CommonUI
import Common
import MBoxes

public protocol BookingModuleDelegate {
    func bookingOrderCreated(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        arrivalDate: Date,
        departureDate: Date,
        propertyData: PropertyData?,
        orderRevisionNumber: Int
    )

    func bookingOrderModified(confirmationId: String)
    @MainActor
    func bookingCompleted(guestProfile: Common.GuestProfile, nav: BonvoyNavigationControl)

    @MainActor
    func attachGuestBookingToTrips(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        guestProfile: GuestProfile
    ) async throws

    /// Navigate to NUA (Night Upgrade Award) request page in Trips module
    associatedtype AwardsView: View
    @MainActor
    func requestAwardsView(for confirmationNumber: String, propertyId: String?) -> AwardsView

//    associatedtype HotelDetailContent: View
//    func requestHotelDetail(for property: PropertyData, searchCriteria: SearchCriteria?) -> HotelDetailContent
    func requestHotelDetail(for property: PropertyData, searchCriteria: SearchCriteria?) -> any View
    
    func sharedFreeNightAwardsView() -> any View
    
    func requestFreeNightAwardListView<Award: GuestAwardProtocol>(awards: [Award]) -> any View

    @MainActor
    func privacyConsentFeatures() -> [PrivacyConsentFeature]
    
    /// Provides the search criteria editing delegate for cross-module editing
    var searchCriteriaEditingDelegate: SearchCriteriaEditingDelegate? { get }
    
    func loadPaymentMethods(_ forceLoad: Bool) -> any AsyncSequence<[PaymentMethodInfo], any Error>
    
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error>
    
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error>
    
    @MainActor
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String
    
    @MainActor
    func editPaymentMethod(for paymentMethodId: String, with input: PaymentMethodInput) async throws
    
    @MainActor
    func delete(paymentMethodId: String) async throws
    
    @MainActor
    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws
    
    @MainActor
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String], prequalFilter: String) async throws -> CobrandModel?

    /// Fetch Awards info for a confirmation number from Trips module
    @MainActor
    func fetchAwards(for confirmationNumber: String, force: Bool) async throws -> Awards?

    /// Cancel NUA award request
    @MainActor
    func cancelAwardRequest(for confirmationNumber: String) async throws
    
    @MainActor func navigateToTripDetail(confirmationNumber: String)
    @MainActor func navigateToTrips()
    
    func onRoomListVisited(_ propertyId: String)
    
    func dismissDeeplinkViewIfPresented() -> Bool
}
