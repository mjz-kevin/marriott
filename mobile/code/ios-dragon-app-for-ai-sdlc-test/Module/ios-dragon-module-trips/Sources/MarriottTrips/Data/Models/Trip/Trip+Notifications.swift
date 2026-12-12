//
//  Trip+Notifications.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/3/2025.
//

import Foundation
import CommonUI

extension Trip {

    var currentNotifications: [any TripNotification] {
        let notifications: [(any TripNotification)?] = [
            checkoutCompletionNotification,
            mobileKeyNotification,
            lateCheckoutNotification,
            suiteUpgradeNotification
        ]
        return notifications.compactMap { $0 }
    }

    /// Notifications visible in trip UI. Filters out model states that should not be shown.
    var displayableNotifications: [any TripNotification] {
        currentNotifications.filter { notification in
            if let suiteUpgrade = notification as? SuiteUpgradeNotification,
               suiteUpgrade == .notEligible {
                return false
            }
            return true
        }
    }

    // MARK: - Late Checkout Notification

    var lateCheckoutNotification: LateCheckoutRequestNotification? {
        guard isLateCheckoutEligible else { return nil }

        let lateCheckOutStatus = stay.checkOut.lateCheckOutRequestStatus

        // Determine phase: checkOutEligible if on departure day and not checked in, otherwise checkInModifiable
        let isCheckOutEligiblePhase = (stay.checkOutStatus == .eligible || isCheckOutEligibleByDate) && !isInStayOrCheckedIn
        let phase: LateCheckoutRequestNotification.Phase = isCheckOutEligiblePhase ? .checkOutEligible : .checkInModifiable

        switch lateCheckOutStatus {
        case .none:
            let standardTime = property.checkOutTime ?? (try? LocalTime(hour: 12, minute: 0))
            return standardTime.map { .notRequested(standardCheckoutTime: $0, phase: phase) }

        case .requested(let lateCheckoutTime):
            return .requested(checkoutTime: lateCheckoutTime, phase: phase)

        case .confirmed(let lateCheckoutTime):
            return .granted(checkoutTime: lateCheckoutTime, checkoutDate: departureDate, phase: phase)
        }
    }

    /// Determine if user is in-stay or checked in based on status OR date
    private var isInStayOrCheckedIn: Bool {
        stay.checkInStatus == .checkedInMobile ||
        stay.checkInStatus == .checkedInHouse ||
        isInStayByDate
    }

    /// Check if late checkout notification should be shown based on phase
    /// This only checks if user is in a valid phase to see late checkout info
    private var isLateCheckoutEligible: Bool {
        // Must be checked in or checkout eligible (based on status OR date)
        isInStayOrCheckedIn ||
        stay.checkOutStatus == .eligible ||
        isCheckOutEligibleByDate
    }

    // MARK: - Late Checkout Eligibility

    /// Brand codes that don't offer late checkout
    private static let brandsNotOfferingLateCheckout: Set<String> = ["BG", "ER", "MV", "SN"]

    /// Check if property is eligible for late checkout
    var isPropertyEligibleForLateCheckout: Bool {
        let isNotResort = !(property.data?.isResort ?? false)
        let participatesInRewards = property.data?.participateRewards ?? false
        let brandCode = property.brand.code ?? ""
        let doesBrandOfferLateCheckout = !Self.brandsNotOfferingLateCheckout.contains(brandCode)

        return isNotResort && participatesInRewards && doesBrandOfferLateCheckout
    }

    /// Check if reservation is eligible for late checkout
    var isReservationEligibleForLateCheckout: Bool {
        !reservation.isOnlineTravelAgent && !reservation.isVistanaOwnerWeek
    }

    /// Check if trip is eligible for late checkout based on trip-level data only
    var isTripEligibleForLateCheckout: Bool {
        isPropertyEligibleForLateCheckout && isReservationEligibleForLateCheckout
    }

    /// Full eligibility check for late checkout including user loyalty and exclusion list
    /// - Parameters:
    ///   - userIsEligible: Whether user's loyalty level qualifies for late checkout (Gold+)
    ///   - excludedPropertyIds: List of property IDs excluded from late checkout
    /// - Returns: true if eligible for late checkout benefit
    func isEligibleForLateCheckout(
        userIsEligible: Bool,
        excludedPropertyIds: [String]?
    ) -> Bool {
        // Check user eligibility
        guard userIsEligible else { return false }

        // Check if property is in exclusion list
        if let excludedList = excludedPropertyIds,
           let propertyId = property.id,
           excludedList.contains(propertyId) {
            return false
        }

        return isTripEligibleForLateCheckout
    }

    /// Check if user is in-stay based on date
    /// This is used as fallback when stay status data is unavailable
    private var isInStayByDate: Bool {
        let propertyTimeZone = TimeZone.current
        let today = LocalDate.today(in: propertyTimeZone)
        return today >= arrivalDate && today < departureDate
    }

    /// Check if user is checkout eligible based on date (departure day)
    /// This is used as fallback when stay status data is unavailable
    private var isCheckOutEligibleByDate: Bool {
        let propertyTimeZone = TimeZone.current
        let today = LocalDate.today(in: propertyTimeZone)
        return today == departureDate
    }

    // MARK: - Mobile Key Notification

    var mobileKeyNotification: MobileKeyNotification? {
        // 1. Mobile key must be supported
        guard stay.mobileKeyService.isEligible && !property.isExcludedForMobileKey else { return nil }

        // 2. Don't show after checkout
        if stay.checkOutStatus == .checkedOut {
            return nil
        }

        let keyStatus = stay.mobileKeyService.keyStatus
        let checkInStatus = stay.checkInStatus

        switch keyStatus {
        case .none, .eligible:
            // Already confirmed isEligible in guard above
            let propertyTimeZone =  TimeZone.current
            let today = LocalDate.today(in: propertyTimeZone)
            let daysUntilArrival = today.days(until: arrivalDate)

            // Pre-arrival or check-in eligible
            // Don't show if physically checked in at desk
            let isPreArrival = daysUntilArrival <= 1 && daysUntilArrival >= 0
            let isCheckInEligible = checkInStatus == .eligible
            let isNotPhysicallyCheckedIn = checkInStatus != .checkedInHouse

            if (isPreArrival || isCheckInEligible) && isNotPhysicallyCheckedIn {
                return .preArrival
            }
            return nil

        case .requested:
            return .requestedMobileCheckIn

        case .physicalCheckInRequired:
            return .requestedPhysicalCheckIn

        case .ready:
            // Don't show when checkout eligible or later
            guard stay.checkOutStatus != .eligible else { return nil }

            if let issuedKey = stay.mobileKeyService.issuedKey,
               issuedKey.canShare {
                return .readyWithSharing
            }
            return .readyWithoutSharing

        case .revokeRequested, .revoked:
            return nil
        }
    }

    // MARK: - Suite Upgrade Notification

    var suiteUpgradeNotification: SuiteUpgradeNotification? {
        guard !reservation.isPlatformManaged else { return nil }

        guard let status = awards.request?.status else {
            return showAwardUpgradeEntry ? .eligible : .notEligible
        }

        switch status {
        case .requested, .pending:
            return .pending
        case .guaranteed:
            return .approved
        case .denied:
            return .denied
        case .unknown, .cancelled, .removed:
            return showAwardUpgradeEntry ? .eligible : .notEligible
        }
    }

    // MARK: - Checkout Completion Notification

    var checkoutCompletionNotification: CheckoutCompletionNotification? {
        guard stay.checkOutStatus == .checkedOut else { return nil }

        // Distinguish between OTA and direct booking
        if reservation.isOnlineTravelAgent {
            return .successOTA
        } else {
            return .success
        }
    }
}

// MARK: - Property Extensions

extension Property {
    /// Check if property is excluded from mobile key (aligned with Android onityExclusionList)
    var isExcludedForMobileKey: Bool {
        // TODO: Implement property exclusion list check when Mobile Key is ready
        return true
    }
}
