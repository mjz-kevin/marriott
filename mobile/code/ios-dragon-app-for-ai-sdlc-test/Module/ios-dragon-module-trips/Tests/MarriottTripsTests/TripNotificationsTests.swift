//
//  TripNotificationsTests.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 10/3/2025.
//

import Testing
import Foundation
import CommonData
@testable import MarriottTrips
import CommonUI

@Suite("Trip Notifications")
struct TripNotificationsTests {

    /// Late checkout notifications require an eligible stay phase (checked in or checkout eligible).
    private static func tripEligibleForLateCheckoutNotification() -> Trip {
        let trip = TripBuilder.preArrival
        trip.stay.checkInStatus = .checkedInMobile
        return trip
    }

    // MARK: - Late Checkout Notification Tests

    @Test("Late checkout not requested shows standard checkout time")
    func testLateCheckoutNotRequested() throws {
        let trip = Self.tripEligibleForLateCheckoutNotification()
        trip.stay.checkOut.lateCheckOutRequestStatus = .none

        #expect(trip.lateCheckoutNotification == .notRequested(
            standardCheckoutTime: try LocalTime(hour: 12, minute: 0),
            phase: .checkInModifiable
        ))
    }

    @Test("Late checkout requested shows requested time")
    func testLateCheckoutRequested() throws {
        let trip = Self.tripEligibleForLateCheckoutNotification()
        let checkoutTime = try LocalTime(hour: 14, minute: 0)
        trip.stay.checkOut.lateCheckOutRequestStatus = .requested(lateCheckoutTime: checkoutTime)

        #expect(trip.lateCheckoutNotification == .requested(
            checkoutTime: checkoutTime,
            phase: .checkInModifiable
        ))
    }

    @Test("Late checkout confirmed shows granted time and date")
    func testLateCheckoutConfirmed() throws {
        let trip = Self.tripEligibleForLateCheckoutNotification()
        let checkoutTime = try LocalTime(hour: 14, minute: 0)
        trip.stay.checkOut.lateCheckOutRequestStatus = .confirmed(lateCheckoutTime: checkoutTime)

        #expect(trip.lateCheckoutNotification == .granted(
            checkoutTime: checkoutTime,
            checkoutDate: trip.departureDate,
            phase: .checkInModifiable
        ))
    }

    // MARK: - Mobile Key Notification Tests
    //
    // Production still treats all properties as excluded from mobile key (`isExcludedForMobileKey == true`)
    // until the exclusion list is implemented. Notifications are therefore nil regardless of key status.

    @Test("Mobile key notification hidden while property exclusion stub is enabled")
    func testMobileKeyHiddenWhenPropertyExcluded() throws {
        let trip = TripBuilder(daysFromToday: 1, lengthOfStay: 2).build()
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .none

        #expect(trip.mobileKeyNotification == nil)
    }

    @Test("Mobile key pre-arrival does not show outside window")
    func testMobileKeyPreArrivalOutsideWindow() throws {
        let trip = TripBuilder(daysFromToday: 30, lengthOfStay: 2).build()
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .none
        trip.stay.checkInStatus = .none

        #expect(trip.mobileKeyNotification == nil)
    }

    @Test("Mobile key requested state still hidden when property excluded")
    func testMobileKeyRequestedHiddenWhenPropertyExcluded() throws {
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .requested

        #expect(trip.mobileKeyNotification == nil)
    }

    @Test("Mobile key ready state still hidden when property excluded")
    func testMobileKeyReadyHiddenWhenPropertyExcluded() throws {
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .ready
        trip.stay.mobileKeyService.issuedKey = MobileKey(
            isShareEligible: true,
            maxSharedKeys: 3,
            remainingSharedKeys: 3
        )

        #expect(trip.mobileKeyNotification == nil)
    }

    // MARK: - Suite Upgrade Notification Tests

    @Test("Suite upgrade eligible when property supports and no request exists")
    func testSuiteUpgradeEligible() throws {
        let trip = TripBuilder.preArrival
        trip.numberOfRooms = 1
        trip.awards.isEligible = true
        trip.awards.request = nil
        trip.awards.options = [
            AwardOption(id: "test-room", images: [])
        ]

        #expect(trip.suiteUpgradeNotification == .eligible)
    }

    @Test("Suite upgrade not eligible when property does not support")
    func testSuiteUpgradeNotEligible() throws {
        let trip = TripBuilder.preArrival
        trip.awards.isEligible = false
        trip.awards.request = nil

        #expect(trip.suiteUpgradeNotification == .notEligible)
    }

    @Test("Suite upgrade pending when request is being processed")
    func testSuiteUpgradePending() throws {
        let trip = TripBuilder.preArrival
        trip.awards.request = AwardRequest(
            type: "SUITE_NIGHT_AWARD",
            status: .pending,
            requestDate: Date(),
            options: []
        )

        #expect(trip.suiteUpgradeNotification == .pending)
    }

    @Test("Suite upgrade approved when request is guaranteed")
    func testSuiteUpgradeApproved() throws {
        let trip = TripBuilder.preArrival
        trip.awards.request = AwardRequest(
            type: "SUITE_NIGHT_AWARD",
            status: .guaranteed,
            requestDate: Date(),
            options: []
        )

        #expect(trip.suiteUpgradeNotification == .approved)
    }

    @Test("Suite upgrade denied when no suites available")
    func testSuiteUpgradeDenied() throws {
        let trip = TripBuilder.preArrival
        trip.awards.request = AwardRequest(
            type: "SUITE_NIGHT_AWARD",
            status: .denied,
            requestDate: Date(),
            options: []
        )

        #expect(trip.suiteUpgradeNotification == .denied)
    }

    // MARK: - Checkout Completion Notification Tests

    @Test("Checkout completion success when checked out")
    func testCheckoutCompletionSuccess() throws {
        let trip = TripBuilder.preArrival
        trip.stay.checkOutStatus = .checkedOut

        #expect(trip.checkoutCompletionNotification == .success)
    }

    @Test("No checkout notification when not checked out")
    func testCheckoutCompletionNotCheckedOut() throws {
        let trip = TripBuilder.preArrival
        trip.stay.checkOutStatus = .eligible

        #expect(trip.checkoutCompletionNotification == nil)
    }

    // MARK: - Multiple Notifications Combined Test

    @Test("Multiple notifications when multiple conditions are met")
    func testMultipleNotificationsCombined() throws {
        let trip = Self.tripEligibleForLateCheckoutNotification()
        let checkoutTime = try LocalTime(hour: 14, minute: 0)
        trip.stay.checkOut.lateCheckOutRequestStatus = .requested(lateCheckoutTime: checkoutTime)

        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .ready
        trip.stay.mobileKeyService.issuedKey = MobileKey(
            isShareEligible: true,
            maxSharedKeys: 3,
            remainingSharedKeys: 3
        )

        trip.awards.request = AwardRequest(
            type: "SUITE_NIGHT_AWARD",
            status: .pending,
            requestDate: Date(),
            options: []
        )

        #expect(trip.lateCheckoutNotification == .requested(checkoutTime: checkoutTime, phase: .checkInModifiable))
        #expect(trip.mobileKeyNotification == nil)
        #expect(trip.suiteUpgradeNotification == .pending)
    }
}
