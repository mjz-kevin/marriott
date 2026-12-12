//
//  SwiftUIView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/8/1.
//

import Foundation
import CoreLocation
import Observation
import CommonData
import CommonUI
import Common

@MainActor
@Observable
class BookingState {
    var currentProperty: PropertyData?
    var currentRoom: Room?
    var currentRate: Rate?
    var currentRoomListOfferScope: RoomListOfferScope = .allRooms
    
    var payment: PaymentMethodInfo?
    var guestProfile: GuestProfile = .default
    /// Temporary guest profile for editing during booking flow.
    /// This is used to store temporary modifications (e.g., temporary phone number) without affecting the base guestProfile.
    /// When reset, tempGuestProfile is cleared, ensuring next booking uses base guestProfile.
    var tempGuestProfile: GuestProfile?
    var consent: CustomerConsent = .init()
    var isOnlineTravelAgent: Bool = false
    var redeemedFNAs: [FreeNightAwardDetail] = []

    var modifyReservationParams: ModifyReservationParams? = nil
    
    // Room List can be created and presented multiple times in one booking flow.
    // Use this var to check if we need to reset state and dataStore.
    // otherwise that will cause call reset early then display a page without data.
    @ObservationIgnored var bookingFlowStartDepth: Int?

    @ObservationIgnored weak var paymentAcceptanceDataSource: BookingStatePaymentAcceptanceDataSource?

    var last4DigitCardNumber: String? {
        if let payment: PaymentMethodInfo, payment.cardNumber.count >= 4 {
            return String(payment.cardNumber.suffix(4))
        }
        return payment?.cardNumber
    }
    
    var effectiveGuestProfile: GuestProfile {
        tempGuestProfile ?? guestProfile
    }
  
    var isCurrentPaymentAccepted: Bool {
        isPaymentMethodAccepted(payment)
    }

    func isPaymentMethodAccepted(_ method: PaymentMethodInfo?) -> Bool {
        let acceptedCards = paymentAcceptanceDataSource?.cartAcceptedCreditCards ?? []
        guard !acceptedCards.isEmpty else { return true }
        guard let selectedCode = method?.cardType.rawValue else {
            return false
        }
        return acceptedCards.contains(where: { $0.code == selectedCode })
    }

    func reset(clearTempGuestProfile: Bool = false) {
        currentProperty = nil
        currentRoom = nil
        currentRate = nil
        currentRoomListOfferScope = .allRooms
        consent = .init()
        modifyReservationParams = nil
        bookingFlowStartDepth = nil
        
        if clearTempGuestProfile {        
            tempGuestProfile = nil
        }
        redeemedFNAs = []
    }
    
    func initializeTempGuestProfileIfNeeded() {
        if tempGuestProfile == nil {
            tempGuestProfile = guestProfile.copy()
        }
    }
}

extension BookingState {
    struct CustomerConsent {
        var coreConsentsAccepted: Bool = false
        
        var termsAccepted: Bool { coreConsentsAccepted }
    }
    
    struct ModifyReservationParams {
        var confirmationNumber: String
        var orderRevisionNumber: Int
        var reservationRevisionNumber: Int
        var roomName: String
        var roomDesc: String
        var originalTripInfo: SearchCriteria
    }
}

@MainActor
protocol BookingStatePaymentAcceptanceDataSource: AnyObject {
    var cartAcceptedCreditCards: [CreditCard] { get }
}
