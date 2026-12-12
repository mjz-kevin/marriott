//
//  NotificationEvent.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation
import CommonUI

// MARK: - NotificationEvent

enum NotificationEvent: Sendable {
    // Late Checkout
    case lateCheckOutRequested(checkoutTime: LocalTime)
    case lateCheckOutGranted(checkoutTime: LocalTime, checkoutDate: LocalDate)
    case lateCheckOutNotRequested(standardCheckoutTime: LocalTime)
    case checkedOutSuccess
    
    // Suite Night Award
    case snaEligible
    case snaNotEligible
    case snaUpgradePending
    case snaUpgradeApproved
    case snaUpgradeDenied
    
    // Mobile Key
    case mobileKeyPreArrival
    case mobileKeyRequested
    case mobileKeyRequestedMobileCheckIn
    case mobileKeyRequestedPhysicalCheckIn
    case mobileKeyPhysicalCheckInRequired
    case mobileKeyReady
    case mobileKeyReadyWithKeySharing
    case mobileKeyReadyWithoutKeySharing
    
    var id: String {
        switch self {
        case .lateCheckOutRequested: return "lateCheckOutRequested"
        case .lateCheckOutGranted: return "lateCheckOutGranted"
        case .lateCheckOutNotRequested: return "lateCheckOutNotRequested"
        case .checkedOutSuccess: return "checkedOutSuccess"
        case .snaEligible: return "snaEligible"
        case .snaNotEligible: return "snaNotEligible"
        case .snaUpgradePending: return "snaUpgradePending"
        case .snaUpgradeApproved: return "snaUpgradeApproved"
        case .snaUpgradeDenied: return "snaUpgradeDenied"
        case .mobileKeyPreArrival: return "mobileKeyPreArrival"
        case .mobileKeyRequested: return "mobileKeyRequested"
        case .mobileKeyRequestedMobileCheckIn: return "mobileKeyRequestedMobileCheckIn"
        case .mobileKeyRequestedPhysicalCheckIn: return "mobileKeyRequestedPhysicalCheckIn"
        case .mobileKeyPhysicalCheckInRequired: return "mobileKeyPhysicalCheckInRequired"
        case .mobileKeyReady: return "mobileKeyReady"
        case .mobileKeyReadyWithKeySharing: return "mobileKeyReadyWithKeySharing"
        case .mobileKeyReadyWithoutKeySharing: return "mobileKeyReadyWithoutKeySharing"
        }
    }
    
    // MARK: - Icon
    
    var icon: Icon {
        switch self {
        case .lateCheckOutRequested(_), .lateCheckOutGranted(_, _), .lateCheckOutNotRequested(_):
            return .hospitality(type: .checkout)
        case .checkedOutSuccess:
            return .hospitality(type: .checkout)
        case .snaEligible, .snaNotEligible, .snaUpgradePending, .snaUpgradeApproved, .snaUpgradeDenied:
            return .loyalty(type: .suite_night_awards)
        case .mobileKeyPreArrival, .mobileKeyRequested, .mobileKeyRequestedMobileCheckIn,
             .mobileKeyRequestedPhysicalCheckIn, .mobileKeyPhysicalCheckInRequired,
             .mobileKeyReady, .mobileKeyReadyWithKeySharing,
             .mobileKeyReadyWithoutKeySharing:
            return .hospitality(type: .keyless_entry)
        }
    }
    
    // MARK: - Localization

//    var title: LocalizedStringResource {
//        switch self {
//        case .lateCheckOutRequested:
//            return .init(
//                "notification_late_checkout_requested_title",
//                defaultValue: "Late Checkout Requested",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Late Check Out Requested Title"
//            )
//        case .lateCheckOutGranted:
//            return .init(
//                "notification_late_checkout_granted_title",
//                defaultValue: "Late Checkout Confirmed",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Late Check Out Granted Title"
//            )
//        case .lateCheckOutNotRequested(let standardCheckoutTime):
//            return .init(
//                "notification_late_checkout_not_requested_title",
//                defaultValue: "Check Out Time is at \(standardCheckoutTime.formatted(.hourMinute))",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for Elite Late Checkout Not Requested"
//            )
//        case .checkedOutSuccess:
//            return .init(
//                "notification_checked_out_success_title",
//                defaultValue: "Thanks for Staying",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Checked-Out Alert Title"
//            )
//        case .snaEligible:
//            return .init(
//                "notification_sna_eligible_title",
//                defaultValue: "Suite Night Award Available",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for SNA eligible notification"
//            )
//        case .snaNotEligible:
//            return .init(
//                "notification_sna_not_eligible_title",
//                defaultValue: "Suite Night Award Not Available",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for SNA not eligible notification"
//            )
//        case .snaUpgradePending:
//            return .init(
//                "notification_sna_upgrade_pending_title",
//                defaultValue: "Suite Upgrade Pending",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for SNA upgrade pending notification"
//            )
//        case .snaUpgradeApproved:
//            return .init(
//                "notification_sna_upgrade_approved_title",
//                defaultValue: "Suite Upgrade Approved!",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for SNA upgrade approved notification"
//            )
//        case .snaUpgradeDenied:
//            return .init(
//                "notification_sna_upgrade_denied_title",
//                defaultValue: "Suite Upgrade Unavailable",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for SNA upgrade denied notification"
//            )
//        case .mobileKeyPreArrival:
//            return .init(
//                "notification_mobile_key_pre_arrival_title",
//                defaultValue: "A Mobile Key Hotel",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Pre Arrival Mobile Key alert title"
//            )
//        case .mobileKeyRequested:
//            return .init(
//                "notification_mobile_key_requested_title",
//                defaultValue: "Mobile Key Requested",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Requested Title"
//            )
//        case .mobileKeyRequestedMobileCheckIn:
//            return .init(
//                "notification_mobile_key_requested_title",
//                defaultValue: "We are preparing your Mobile Key",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Requested Title"
//            )
//        case .mobileKeyRequestedPhysicalCheckIn:
//            return .init(
//                "notification_mobile_key_physical_checkin_title",
//                defaultValue: "Visit The Front Desk for Mobile Key",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Physical Check In Request Mobile Key alert title"
//            )
//        case .mobileKeyPhysicalCheckInRequired:
//            return .init(
//                "notification_mobile_key_physical_checkin_required_title",
//                defaultValue: "Physical Check-In Required",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Physical Check In Required Title"
//            )
//        case .mobileKeyReady:
//            return .init(
//                "notification_mobile_key_ready_title",
//                defaultValue: "Mobile Key Ready",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Ready Title"
//            )
//        case .mobileKeyReadyWithKeySharing:
//            return .init(
//                "notification_mobile_key_ready_sharing_title",
//                defaultValue: "Share Your Mobile Key",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for mobile key ready with sharing"
//            )
//        case .mobileKeyReadyWithoutKeySharing:
//            return .init(
//                "notification_mobile_key_ready_title",
//                defaultValue: "You're All Set",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key ready alert title"
//            )
//        }
//    }

//    var description: LocalizedStringResource {
//        switch self {
//        case .lateCheckOutRequested(let checkoutTime):
//            return .init(
//                "notification_late_checkout_requested_description",
//                defaultValue: "We received your request for late checkout at \(checkoutTime.formatted(.hourMinute)). Check back here for updates or contact the front desk to confirm the new time.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Late Check Out Requested Body"
//            )
//        case .lateCheckOutGranted(let checkoutTime, let checkoutDate):
//            return .init(
//                "notification_late_checkout_granted_description",
//                defaultValue: "You're all set for late checkout at \(checkoutTime.formatted(.hourMinute)) on \(checkoutDate.formatted(.monthDay)).",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Late Check Out Granted Body"
//            )
//        case .lateCheckOutNotRequested:
//            return .init(
//                "notification_late_checkout_not_requested_description",
//                defaultValue: "If you requested a late check-out, you can confirm via Chat, phone or at the front desk.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Body for Elite Late Checkout Not Requested"
//            )
//        case .checkedOutSuccess:
//            return .init(
//                "notification_checked_out_success_description",
//                defaultValue: "Points and nights earned with this stay will be posted within 2 weeks.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Checked-Out Alert Description"
//            )
//        case .snaEligible:
//            return .init(
//                "notification_sna_eligible_description",
//                defaultValue: "You can request a suite upgrade for this stay.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Description for SNA eligible notification"
//            )
//        case .snaNotEligible:
//            return .init(
//                "notification_sna_not_eligible_description",
//                defaultValue: "Suite upgrades are not available for this reservation.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Description for SNA not eligible notification"
//            )
//        case .snaUpgradePending:
//            return .init(
//                "notification_sna_upgrade_pending_description",
//                defaultValue: "We're checking availability for your suite upgrade.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Description for SNA upgrade pending notification"
//            )
//        case .snaUpgradeApproved:
//            return .init(
//                "notification_sna_upgrade_approved_description",
//                defaultValue: "Great news! Your suite upgrade has been confirmed.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Description for SNA upgrade approved notification"
//            )
//        case .snaUpgradeDenied:
//            return .init(
//                "notification_sna_upgrade_denied_description",
//                defaultValue: "Unfortunately, no suites are available for your dates.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Description for SNA upgrade denied notification"
//            )
//        case .mobileKeyPreArrival:
//            return .init(
//                "notification_mobile_key_pre_arrival_description",
//                defaultValue: "Use your phone to unlock your room and other areas around the hotel.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Pre Arrival Mobile Key alert description"
//            )
//        case .mobileKeyRequested:
//            return .init(
//                "notification_mobile_key_requested_base_description",
//                defaultValue: "Your Mobile Key has been requested.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Requested Base Description"
//            )
//        case .mobileKeyRequestedMobileCheckIn:
//            return .init(
//                "notification_mobile_key_requested_description",
//                defaultValue: "You'll receive a notification when it's ready.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Requested Description"
//            )
//        case .mobileKeyRequestedPhysicalCheckIn:
//            return .init(
//                "notification_mobile_key_physical_checkin_description",
//                defaultValue: "For your security, we'll need to check your ID to enable Mobile Key.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Physical Check In Request Mobile Key alert description"
//            )
//        case .mobileKeyPhysicalCheckInRequired:
//            return .init(
//                "notification_mobile_key_physical_checkin_required_description",
//                defaultValue: "Please visit the front desk to complete check-in.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Physical Check In Required Description"
//            )
//        case .mobileKeyReady:
//            return .init(
//                "notification_mobile_key_ready_base_description",
//                defaultValue: "Your Mobile Key is ready to use.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key Ready Base Description"
//            )
//        case .mobileKeyReadyWithKeySharing:
//            return .init(
//                "notification_mobile_key_ready_sharing_description",
//                defaultValue: "Invite up to 3 guests to access your room.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key ready description"
//            )
//        case .mobileKeyReadyWithoutKeySharing:
//            return .init(
//                "notification_mobile_key_ready_description",
//                defaultValue: "Unlock your room and other areas around the hotel with your key.",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Trip Notifications - Mobile Key ready description"
//            )
//        }
//    }

//    var ctaTitle: LocalizedStringResource? {
//        switch self {
//        case .mobileKeyPreArrival, .mobileKeyRequestedMobileCheckIn:
//            return .init(
//                "notification_cta_learn_more",
//                defaultValue: "Learn More",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "CTA button for learning more"
//            )
//        case .mobileKeyReadyWithKeySharing:
//            return .init(
//                "notification_cta_start_sharing",
//                defaultValue: "Start Sharing",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "CTA button for sharing mobile key"
//            )
//        case .snaEligible:
//            return .init(
//                "notification_cta_request_upgrade",
//                defaultValue: "Request Upgrade",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "CTA button for requesting SNA upgrade"
//            )
//        case .snaUpgradePending:
//            return .init(
//                "notification_cta_modify_request",
//                defaultValue: "Modify Request",
//                table: "Notifications",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "CTA button for modifying SNA request"
//            )
//        default:
//            return nil
//        }
//    }
//
//    var isActionable: Bool {
//        ctaTitle != nil
//    }

    var title: LocalizedStringResource {
        .init("", defaultValue: "")
    }

    var description: LocalizedStringResource {
        .init("", defaultValue: "")
    }

    var ctaTitle: LocalizedStringResource? {
        nil
    }

    var isActionable: Bool {
        false
    }

    // MARK: - Categorization
    
    var isSNA: Bool {
        switch self {
        case .snaEligible, .snaNotEligible, .snaUpgradePending,
             .snaUpgradeApproved, .snaUpgradeDenied:
            return true
        default:
            return false
        }
    }
    
    var isMobileKey: Bool {
        switch self {
        case .mobileKeyPreArrival, .mobileKeyRequestedMobileCheckIn,
             .mobileKeyRequestedPhysicalCheckIn, .mobileKeyReadyWithKeySharing,
             .mobileKeyReadyWithoutKeySharing:
            return true
        default:
            return false
        }
    }
    
    var isLateCheckout: Bool {
        switch self {
        case .lateCheckOutRequested(_), .lateCheckOutGranted(_, _), .lateCheckOutNotRequested(_):
            return true
        default:
            return false
        }
    }
}

// MARK: - Codable Conformance

extension NotificationEvent: Codable {
    enum CodingKeys: String, CodingKey {
        case type
        case checkoutTime
        case checkoutDate
        case standardCheckoutTime
    }
    
    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        let type = try container.decode(String.self, forKey: .type)
        
        switch type {
        case "lateCheckOutRequested":
            let checkoutTime = try container.decode(LocalTime.self, forKey: .checkoutTime)
            self = .lateCheckOutRequested(checkoutTime: checkoutTime)
        case "lateCheckOutGranted":
            let checkoutTime = try container.decode(LocalTime.self, forKey: .checkoutTime)
            let checkoutDate = try container.decode(LocalDate.self, forKey: .checkoutDate)
            self = .lateCheckOutGranted(checkoutTime: checkoutTime, checkoutDate: checkoutDate)
        case "lateCheckOutNotRequested":
            let standardCheckoutTime = try container.decode(LocalTime.self, forKey: .standardCheckoutTime)
            self = .lateCheckOutNotRequested(standardCheckoutTime: standardCheckoutTime)
        case "checkedOutSuccess":
            self = .checkedOutSuccess
        case "snaEligible":
            self = .snaEligible
        case "snaNotEligible":
            self = .snaNotEligible
        case "snaUpgradePending":
            self = .snaUpgradePending
        case "snaUpgradeApproved":
            self = .snaUpgradeApproved
        case "snaUpgradeDenied":
            self = .snaUpgradeDenied
        case "mobileKeyPreArrival":
            self = .mobileKeyPreArrival
        case "mobileKeyRequested":
            self = .mobileKeyRequested
        case "mobileKeyRequestedMobileCheckIn":
            self = .mobileKeyRequestedMobileCheckIn
        case "mobileKeyRequestedPhysicalCheckIn":
            self = .mobileKeyRequestedPhysicalCheckIn
        case "mobileKeyPhysicalCheckInRequired":
            self = .mobileKeyPhysicalCheckInRequired
        case "mobileKeyReady":
            self = .mobileKeyReady
        case "mobileKeyReadyWithKeySharing":
            self = .mobileKeyReadyWithKeySharing
        case "mobileKeyReadyWithoutKeySharing":
            self = .mobileKeyReadyWithoutKeySharing
        default:
            throw DecodingError.dataCorruptedError(forKey: .type, in: container, debugDescription: "Unknown notification type: \(type)")
        }
    }
    
    func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        
        switch self {
        case .lateCheckOutRequested(let checkoutTime):
            try container.encode("lateCheckOutRequested", forKey: .type)
            try container.encode(checkoutTime, forKey: .checkoutTime)
        case .lateCheckOutGranted(let checkoutTime, let checkoutDate):
            try container.encode("lateCheckOutGranted", forKey: .type)
            try container.encode(checkoutTime, forKey: .checkoutTime)
            try container.encode(checkoutDate, forKey: .checkoutDate)
        case .lateCheckOutNotRequested(let standardCheckoutTime):
            try container.encode("lateCheckOutNotRequested", forKey: .type)
            try container.encode(standardCheckoutTime, forKey: .standardCheckoutTime)
        case .checkedOutSuccess:
            try container.encode("checkedOutSuccess", forKey: .type)
        case .snaEligible:
            try container.encode("snaEligible", forKey: .type)
        case .snaNotEligible:
            try container.encode("snaNotEligible", forKey: .type)
        case .snaUpgradePending:
            try container.encode("snaUpgradePending", forKey: .type)
        case .snaUpgradeApproved:
            try container.encode("snaUpgradeApproved", forKey: .type)
        case .snaUpgradeDenied:
            try container.encode("snaUpgradeDenied", forKey: .type)
        case .mobileKeyPreArrival:
            try container.encode("mobileKeyPreArrival", forKey: .type)
        case .mobileKeyRequested:
            try container.encode("mobileKeyRequested", forKey: .type)
        case .mobileKeyRequestedMobileCheckIn:
            try container.encode("mobileKeyRequestedMobileCheckIn", forKey: .type)
        case .mobileKeyRequestedPhysicalCheckIn:
            try container.encode("mobileKeyRequestedPhysicalCheckIn", forKey: .type)
        case .mobileKeyPhysicalCheckInRequired:
            try container.encode("mobileKeyPhysicalCheckInRequired", forKey: .type)
        case .mobileKeyReady:
            try container.encode("mobileKeyReady", forKey: .type)
        case .mobileKeyReadyWithKeySharing:
            try container.encode("mobileKeyReadyWithKeySharing", forKey: .type)
        case .mobileKeyReadyWithoutKeySharing:
            try container.encode("mobileKeyReadyWithoutKeySharing", forKey: .type)
        }
    }
}
