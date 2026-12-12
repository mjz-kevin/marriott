//
//  MockBookingModuleDelegate.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/8/13.
//

import CommonData
import SwiftUI
import CommonUI
import Common
import MBoxes

class MockBookingModuleDelegate: @preconcurrency BookingModuleDelegate {
    func dismissDeeplinkViewIfPresented() -> Bool {
        print(#function)
        return true

    }
    
    func delete(paymentMethodId: String) async throws {
        print("Payment method with id: \(paymentMethodId) deleted")
    }
    
    func editPaymentMethod(for paymentMethodId: String, with input: Common.PaymentMethodInput) async throws {
        print("Payment method with id: \(paymentMethodId) updated")
    }
    
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        print("Payment method added")
        return "1"
    }
    
    var searchCriteriaEditingDelegate: SearchCriteriaEditingDelegate? = nil
    
    func requestHotelDetail(for property: CommonData.PropertyData, searchCriteria: CommonData.SearchCriteria? = nil) -> any View {
        EmptyView()
    }

    func requestFreeNightAwardListView<Award>(awards: [Award]) -> any View where Award : GuestAwardProtocol {
        EmptyView()
    }

    @MainActor
    func sharedFreeNightAwardsView() -> any View {
        EmptyView()
    }

    func requestPlanYourStay(for property: PropertyData) -> (any View)? {
        nil
    }
    
    func bookingOrderCreated(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        arrivalDate: Date,
        departureDate: Date,
        propertyData: PropertyData?,
        orderRevisionNumber: Int
    ) {
        print("booking order created for: \(confirmationNumber)")
    }

    func bookingCompleted(guestProfile: GuestProfile, nav: BonvoyNavigationControl) {
        print("booking completed")
    }

    func attachGuestBookingToTrips(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        guestProfile: GuestProfile
    ) async throws {
        print("attach guest booking to trips for: \(confirmationNumber)")
    }
    
    func bookingOrderModified(confirmationId: String) {
        print("booking modified")
    }

    @ViewBuilder
    func requestAwardsView(for confirmationNumber: String, propertyId: String?) -> some View {
        EmptyView()
    }

    func privacyConsentFeatures() -> [PrivacyConsentFeature] {
        [.init(feature: .init(code: nil), value: nil),
         .init(feature: .init(code: "core-required-consent"), value: "Y"),
         .init(feature: .init(code: "core-required-consent-country"), value: "CN")]
    }
    
    func loadPaymentMethods(_ forceLoad: Bool) -> any AsyncSequence<[PaymentMethodInfo], any Error> {
        return AsyncThrowingStream {
            $0.yield([])
            $0.finish()
        }
    }
    
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error> {
        return AsyncThrowingStream {
            $0.yield([
                PickerData(key: "", label: "")
            ])
            $0.finish()
        }
    }
    
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error> {
        return AsyncThrowingStream {
            $0.yield([
                PickerData(key: "B", label: "Business"),
                PickerData(key: "P", label: "Personal"),
                PickerData(key: "O", label: "Other")
            ])
            $0.finish()
        }
    }
    
    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws {
        print("core consents agreement is updated to \(agreed) in \(country)")
    }
    
    func cobrand(_ mboxName: MBoxes.Mbox.Name, mboxParameters: [MBoxes.Mbox.Parameter : String], prequalFilter: String) async throws -> CommonData.CobrandModel? {
        return nil
    }

    func fetchAwards(for confirmationNumber: String, force: Bool) async throws -> Awards? {
        return nil
    }

    func cancelAwardRequest(for confirmationNumber: String) async throws {
        print("cancel award request for: \(confirmationNumber)")
    }
    
    func navigateToTripDetail(confirmationNumber: String) {
        
    }

    func navigateToTrips() {
        
    }
    
    func onRoomListVisited(_ propertyId: String) {
        
    }
}
