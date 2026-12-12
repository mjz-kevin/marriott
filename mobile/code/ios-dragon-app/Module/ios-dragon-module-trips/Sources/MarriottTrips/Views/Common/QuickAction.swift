//
//  QuickAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import CommonUI

enum QuickAction: Identifiable, Sendable, Comparable, CaseIterable {
    var id: Self { self }
    
    case tripDetails
    case mobileKey
    case checkIn
    case checkOut
    case modifyReservation
    case requestUpgrade
    case addToCalendar
    case reserveAnUberRide
    case addToWishlist
    case orderFood
    case unlockDoor
    case requestMobileKey
    case callUs
    case getDirections
    case share
    case requestServices
    case message
    case hotelBill
    case rebook

    var title: LocalizedStringResource {
        switch self {
        case .tripDetails: Localizable.tripCardTripDetail
        case .mobileKey: Localizable.tripCardMobileKey
        case .checkIn: Localizable.tripCardCheckIn
        case .checkOut: Localizable.tripCardCheckOut
        case .modifyReservation: Localizable.tripCardModifyReservation
        case .requestUpgrade: Localizable.tripCardRequestUpgrade
        case .addToCalendar: Localizable.tripCardAddToCalendar
        case .reserveAnUberRide: Localizable.tripCardReserveUber
        case .addToWishlist: Localizable.tripCardAddToWishlist
        case .orderFood: Localizable.tripCardOrderFood
        case .unlockDoor: Localizable.tripCardUnlockDoor
        case .requestMobileKey: Localizable.tripCardRequestMobileKey
        case .callUs: Localizable.tripCardCallUs
        case .getDirections: Localizable.tripCardGetDirections
        case .share: Localizable.tripCardShare
        case .requestServices: Localizable.tripCardRequestServices
        case .message: Localizable.tripCardMessage
        case .hotelBill: Localizable.hotelBill
        case .rebook: Localizable.rebook
        }
    }

    var icon: Icon {
        switch self {
        case .tripDetails: .system(type: .list_view)
        case .mobileKey: .hospitality(type: .keyless_entry)
        case .checkIn: .hospitality(type: .checkin)
        case .checkOut: .hospitality(type: .checkout)
        case .modifyReservation: .system(type: .edit)
        case .requestUpgrade: .hospitality(type: .upgrade_requested)
        case .addToCalendar: .system(type: .add_to_calendar)
        case .reserveAnUberRide: .hospitality(type: .valet)
        case .addToWishlist: .system(type: .heart_outline)
        case .orderFood: .hospitality(type: .dining)
        case .unlockDoor: .hospitality(type: .keyless_entry)
        case .requestMobileKey: .hospitality(type: .keyless_entry)
        case .callUs: .system(type: .phone)
        case .getDirections: .hospitality(type: .directions)
        case .share: .system(type: .share_ios)
        case .requestServices: .hospitality(type: .service_request)
        case .message: .hospitality(type: .chat)
        case .hotelBill: .hospitality(type: .overview)
        case .rebook: .system(type: .nav___book)
        }
    }
}

// MARK: - Localizable

extension QuickAction {
    struct Localizable {
        static var tripCardTripDetail: LocalizedStringResource {
            return .init(
                "quick_action_trip_detail",
                defaultValue: "Trip Details",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Trip Details"
            )
        }
        
        static var tripCardMobileKey: LocalizedStringResource {
            return .init(
                "quick_action_mobile_key",
                defaultValue: "Mobile Key",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Mobile Key"
            )
        }
        
        static var tripCardCheckIn: LocalizedStringResource {
            return .init(
                "quick_action_check_in",
                defaultValue: "Check In",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Check In"
            )
        }
        
        static var tripCardCheckOut: LocalizedStringResource {
            return .init(
                "quick_action_check_out",
                defaultValue: "Check Out",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Check Out"
            )
        }
        
        static var tripCardModifyReservation: LocalizedStringResource {
            return .init(
                "quick_action_modify_reservation",
                defaultValue: "Modify Reservation",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Modify Reservation"
            )
        }
        
        static var tripCardRequestUpgrade: LocalizedStringResource {
            return .init(
                "quick_action_request_upgrade",
                defaultValue: "Request Upgrade",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Request Upgrade"
            )
        }
        
        static var tripCardCallUs: LocalizedStringResource {
            return .init(
                "quick_action_call_us",
                defaultValue: "Call",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Call Us"
            )
        }
        
        static var tripCardGetDirections: LocalizedStringResource {
            return .init(
                "quick_action_get_directions",
                defaultValue: "Get Directions",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Get Directions"
            )
        }
        
        static var tripCardShare: LocalizedStringResource {
            return .init(
                "quick_action_share",
                defaultValue: "Share",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Share"
            )
        }
        
        static var tripCardRequestServices: LocalizedStringResource {
            return .init(
                "quick_action_request_services",
                defaultValue: "Request Services",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Request Services"
            )
        }
        
        static var tripCardMessage: LocalizedStringResource {
            return .init(
                "quick_action_message",
                defaultValue: "Message",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Message"
            )
        }
        
        static var tripCardAddToCalendar: LocalizedStringResource {
            return .init(
                "quick_action_add_to_calendar",
                defaultValue: "Add to Calendar",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Add to Calendar"
            )
        }
        
        static var tripCardReserveUber: LocalizedStringResource {
            return .init(
                "quick_action_reserve_uber",
                defaultValue: "Reserve an Uber ride",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Reserve an Uber ride"
            )
        }
        
        static var tripCardAddToWishlist: LocalizedStringResource {
            return .init(
                "quick_action_add_wishlist",
                defaultValue: "Add to Wishlist",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Add to Wishlist"
            )
        }
        
        static var tripCardOrderFood: LocalizedStringResource {
            return .init(
                "quick_action_order_food",
                defaultValue: "Order Food",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Order Food"
            )
        }
        
        static var tripCardUnlockDoor: LocalizedStringResource {
            return .init(
                "quick_action_unlock_door",
                defaultValue: "Unlock Door",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Unlock Door"
            )
        }
        
        static var tripCardRequestMobileKey: LocalizedStringResource {
            return .init(
                "quick_action_request_mobile_key",
                defaultValue: "Request Mobile Key",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Request Mobile Key"
            )
        }

        static var hotelBill: LocalizedStringResource {
            return .init(
                "quick_action_hotel_bill",
                defaultValue: "Hotel Bill",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Hotel Bill"
            )
        }

        static var rebook: LocalizedStringResource {
            return .init(
                "quick_action_rebook",
                defaultValue: "Rebook",
                table: "QuickAction",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Rebook"
            )
        }
    }
}

#Preview {
    List {
        ForEach(QuickAction.allCases) { action in
            HStack {
                Image(icon: action.icon)
                    .frame(width: 30)
                    .foregroundStyle(.tint)
                VStack(alignment: .leading) {
                    Text(action.title)
                        .font(.headline)
                    Text("Case: \(String(describing: action))")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                Spacer()
            }
            .padding(.vertical, 4)
        }
    }
    .navigationTitle("Quick Actions")
    .previewLocale("en-US", showControl: true)
}
