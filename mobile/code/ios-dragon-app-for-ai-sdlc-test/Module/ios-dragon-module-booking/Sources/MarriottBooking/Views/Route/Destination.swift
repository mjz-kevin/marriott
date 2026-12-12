//
//  Destination.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/30.
//

import CommonData
import Foundation
import SwiftUI
import CommonUI
import Common

enum Destination: Hashable, Identifiable {
    case rateList(type: String, searchCriteria: SearchCriteria)
    case reviewReseveration(rate: Rate, searchCriteria: SearchCriteria)
    case reseverationConfimation(searchCriteria: SearchCriteria)
    case hotelDetail(propertyData: PropertyData)
    case addPaymentMethod(propertyId: String, payment: PaymentMethodInfo?)
    case selectPaymentMethod
    case editGuestInformation(guestProfile: GuestProfile, commerceCart: CommerceCart)
    case roomPreferences(searchCriteria: SearchCriteria)
    case roomSubPreferences(
        category: RoomPreferenceCategory,
        availablePreferences: [RoomPreference],
        selectedPreference: RoomPreference?,
        disabledPreference: RoomPreference?,
        onSelect: (RoomPreference?) -> Void
    )
    case roomSubPreferencesDynamic(
        category: RoomPreferenceCategory,
        availablePreferences: [DynamicRoomAddOn],
        selectedPreference: DynamicRoomAddOn?,
        disabledPreference: DynamicRoomAddOn?,
        onSelect: (DynamicRoomAddOn?) -> Void
    )
    case awards(confirmationNumber: String, propertyId: String?)
    case redeemFNA

    var id: String {
        switch self {
        case .rateList(let type, _):
            return "rate/" + type
        case .reviewReseveration(let rate, _):
            return "reviewReseveration/" + rate.id
        case .reseverationConfimation:
            return "reseverationConfimation"
        case .hotelDetail:
            return "hotelDetail"
        case .addPaymentMethod(let propertyId, _):
            return "addPaymentMethod/" + propertyId
        case .selectPaymentMethod:
            return "selectPaymentMethod"
        case .editGuestInformation:
            return "editGuestInformation"
        case .roomPreferences:
            return "roomPreferences"
        case .roomSubPreferences(let category, _, _, _, _):
            return "roomSubPreferences/\(category.rawValue)"
        case .roomSubPreferencesDynamic(let category, _, _, _, _):
            return "roomSubPreferencesDynamic/\(category.rawValue)"
        case .awards(let confirmationNumber, _):
            return "awards/" + confirmationNumber
        case .redeemFNA:
            return "redeemFNA"
        }
    }
    
    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
    
    static func == (lhs: Destination, rhs: Destination) -> Bool {
        lhs.hashValue == rhs.hashValue
    }
}
