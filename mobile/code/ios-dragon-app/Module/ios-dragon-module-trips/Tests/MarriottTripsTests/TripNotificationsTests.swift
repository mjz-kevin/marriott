//
//  TripNotificationsTests.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 10/3/2025.
//

import Testing
import Foundation
@testable import MarriottTrips
import CommonUI

@Suite("Trip Notifications")
struct TripNotificationsTests {

    // MARK: - Late Checkout Notification Tests

    @Test("Late checkout not requested shows standard checkout time")
    func testLateCheckoutNotRequested() throws {
        // Given: stay.checkOut.lateCheckOutRequestStatus is .none
        // Expect: .notRequested notification because no late checkout has been requested yet
        let trip = TripBuilder.preArrival
        trip.stay.checkOut.lateCheckOutRequestStatus = .none

        #expect(trip.lateCheckoutNotification == .notRequested(
            standardCheckoutTime: try LocalTime(hour: 11, minute: 0)
        ))
    }

    @Test("Late checkout requested shows requested time")
    func testLateCheckoutRequested() throws {
        // Given: stay.checkOut.lateCheckOutRequestStatus is .requested
        // Given: stay.checkOut.estimatedDepartureTime is 2:00 PM
        // Expect: .requested notification because late checkout was requested but not confirmed
        let trip = TripBuilder.preArrival
        trip.stay.checkOut.lateCheckOutRequestStatus = .requested
        trip.stay.checkOut.estimatedDepartureTime = try LocalTime(hour: 14, minute: 0)

        #expect(trip.lateCheckoutNotification == .requested(
            checkoutTime: try LocalTime(hour: 14, minute: 0)
        ))
    }

    @Test("Late checkout confirmed shows granted time and date")
    func testLateCheckoutConfirmed() throws {
        // Given: stay.checkOut.lateCheckOutRequestStatus is .confirmed
        // Given: stay.checkOut.estimatedDepartureTime is 2:00 PM
        // Expect: .granted notification because late checkout request was confirmed by hotel
        let trip = TripBuilder.preArrival
        trip.stay.checkOut.lateCheckOutRequestStatus = .confirmed
        trip.stay.checkOut.estimatedDepartureTime = try LocalTime(hour: 14, minute: 0)

        #expect(trip.lateCheckoutNotification == .granted(
            checkoutTime: try LocalTime(hour: 14, minute: 0),
            checkoutDate: trip.departureDate
        ))
    }

    // MARK: - Mobile Key Notification Tests

    @Test("Mobile key pre-arrival shows within 1 day window")
    func testMobileKeyPreArrival() throws {
        // Given: stay.mobileKeyService.isEligible is true
        // Given: stay.mobileKeyService.keyStatus is .none
        // Given: property.hasMobileKey is true
        // Given: Arrival is tomorrow (1 day away)
        // Expect: .preArrival notification because trip is within 1 day of arrival and property supports mobile key
        let trip = TripBuilder.preArrival
        let tomorrow = LocalDate.today(in: .current).adding(days: 1)
        trip.arrivalDate = tomorrow
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .none

        #expect(trip.mobileKeyNotification == .preArrival)
    }

    @Test("Mobile key pre-arrival does not show outside window")
    func testMobileKeyPreArrivalOutsideWindow() throws {
        // Given: stay.mobileKeyService.isEligible is true
        // Given: Arrival is 5 days away
        // Expect: No notification because trip is more than 1 day before arrival
        let trip = TripBuilder.preArrival
        let fiveDaysFromNow = LocalDate.today(in: .current).adding(days: 5)
        trip.arrivalDate = fiveDaysFromNow
        trip.stay.mobileKeyService.isEligible = true
        trip.stay.mobileKeyService.keyStatus = .none

        #expect(trip.mobileKeyNotification == nil)
    }

    @Test("Mobile key requested mobile check-in")
    func testMobileKeyRequestedMobileCheckIn() throws {
        // Given: stay.mobileKeyService.keyStatus is .requested
        // Expect: .requestedMobileCheckIn notification because mobile key was requested and is being prepared
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.keyStatus = .requested

        #expect(trip.mobileKeyNotification == .requestedMobileCheckIn)
    }

    @Test("Mobile key physical check-in required")
    func testMobileKeyPhysicalCheckInRequired() throws {
        // Given: stay.mobileKeyService.keyStatus is .physicalCheckInRequired
        // Expect: .requestedPhysicalCheckIn notification because hotel requires ID verification at front desk
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.keyStatus = .physicalCheckInRequired

        #expect(trip.mobileKeyNotification == .requestedPhysicalCheckIn)
    }

    @Test("Mobile key ready with sharing available")
    func testMobileKeyReadyWithSharing() throws {
        // Given: stay.mobileKeyService.keyStatus is .ready
        // Given: stay.mobileKeyService.issuedKey.canShare is true
        // Expect: .readyWithSharing notification because key is ready and property supports key sharing
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.keyStatus = .ready
        trip.stay.mobileKeyService.issuedKey = MobileKey(
            isShareEligible: true,
            maxSharedKeys: 3,
            remainingSharedKeys: 3
        )

        #expect(trip.mobileKeyNotification == .readyWithSharing)
    }

    @Test("Mobile key ready without sharing")
    func testMobileKeyReadyWithoutSharing() throws {
        // Given: stay.mobileKeyService.keyStatus is .ready
        // Given: stay.mobileKeyService.issuedKey.canShare is false
        // Expect: .readyWithoutSharing notification because key is ready but sharing is not available
        let trip = TripBuilder.preArrival
        trip.stay.mobileKeyService.keyStatus = .ready
        trip.stay.mobileKeyService.issuedKey = MobileKey(
            isShareEligible: false,
            maxSharedKeys: 0,
            remainingSharedKeys: 0
        )

        #expect(trip.mobileKeyNotification == .readyWithoutSharing)
    }

    // MARK: - Suite Upgrade Notification Tests

    @Test("Suite upgrade eligible when property supports and no request exists")
    func testSuiteUpgradeEligible() throws {
        // Given: awards.isEligible is true
        // Given: No SNA request exists in awards.requests
        // Expect: .eligible notification because trip is eligible for awards and no request has been made
        let trip = TripBuilder.preArrival
        trip.awards.isEligible = true
        trip.awards.requests = []

        #expect(trip.suiteUpgradeNotification == .eligible)
    }

    @Test("Suite upgrade not eligible when property does not support")
    func testSuiteUpgradeNotEligible() throws {
        // Given: awards.isEligible is false
        // Given: No SNA request exists
        // Expect: .notEligible notification because trip is not eligible for suite upgrades
        let trip = TripBuilder.preArrival
        trip.awards.isEligible = false
        trip.awards.requests = []

        #expect(trip.suiteUpgradeNotification == .notEligible)
    }

    @Test("Suite upgrade pending when request is being processed")
    func testSuiteUpgradePending() throws {
        // Given: SNA request exists with status.code is .pending
        // Expect: .pending notification because upgrade request is being processed by hotel
        let trip = TripBuilder.preArrival
        let snaRequest = AwardRequest(
            type: Lookup(code: "SUITE_NIGHT_AWARD"),
            status: Lookup(code: .pending),
            requestDate: Date(),
            options: []
        )
        trip.awards.requests = [snaRequest]

        #expect(trip.suiteUpgradeNotification == .pending)
    }

    @Test("Suite upgrade approved when request is guaranteed")
    func testSuiteUpgradeApproved() throws {
        // Given: SNA request exists with status.code is .guaranteed
        // Expect: .approved notification because suite upgrade was confirmed by hotel
        let trip = TripBuilder.preArrival
        let snaRequest = AwardRequest(
            type: Lookup(code: "SUITE_NIGHT_AWARD"),
            status: Lookup(code: .guaranteed),
            requestDate: Date(),
            options: []
        )
        trip.awards.requests = [snaRequest]

        #expect(trip.suiteUpgradeNotification == .approved)
    }

    @Test("Suite upgrade denied when no suites available")
    func testSuiteUpgradeDenied() throws {
        // Given: SNA request exists with status.code is .denied
        // Expect: .denied notification because no suites were available for requested dates
        let trip = TripBuilder.preArrival
        let snaRequest = AwardRequest(
            type: Lookup(code: "SUITE_NIGHT_AWARD"),
            status: Lookup(code: .denied),
            requestDate: Date(),
            options: []
        )
        trip.awards.requests = [snaRequest]

        #expect(trip.suiteUpgradeNotification == .denied)
    }

    // MARK: - Checkout Completion Notification Tests

    @Test("Checkout completion success when checked out")
    func testCheckoutCompletionSuccess() throws {
        // Given: stay.checkOutStatus is .checkedOut
        // Expect: .success notification because guest has completed checkout
        let trip = TripBuilder.preArrival
        trip.stay.checkOutStatus = .checkedOut

        #expect(trip.checkoutCompletionNotification == .success)
    }

    @Test("No checkout notification when not checked out")
    func testCheckoutCompletionNotCheckedOut() throws {
        // Given: stay.checkOutStatus is .eligible (not .checkedOut)
        // Expect: No notification because checkout has not been completed yet
        let trip = TripBuilder.preArrival
        trip.stay.checkOutStatus = .eligible

        #expect(trip.checkoutCompletionNotification == nil)
    }

    // MARK: - Multiple Notifications Combined Test

    @Test("Multiple notifications when multiple conditions are met")
    func testMultipleNotificationsCombined() throws {
        // Given: Multiple conditions are true simultaneously
        // Expect: Each computed property returns its respective notification
        let trip = TripBuilder.preArrival

        // Set up late checkout requested
        trip.stay.checkOut.lateCheckOutRequestStatus = .requested
        trip.stay.checkOut.estimatedDepartureTime = try LocalTime(hour: 14, minute: 0)

        // Set up mobile key ready
        trip.stay.mobileKeyService.keyStatus = .ready
        trip.stay.mobileKeyService.issuedKey = MobileKey(
            isShareEligible: true,
            maxSharedKeys: 3,
            remainingSharedKeys: 3
        )

        // Set up suite upgrade pending
        let snaRequest = AwardRequest(
            type: Lookup(code: "SUITE_NIGHT_AWARD"),
            status: Lookup(code: .pending),
            requestDate: Date(),
            options: []
        )
        trip.awards.requests = [snaRequest]

        // Verify each notification is present
        #expect(trip.lateCheckoutNotification == .requested(checkoutTime: try LocalTime(hour: 14, minute: 0)))
        #expect(trip.mobileKeyNotification == .readyWithSharing)
        #expect(trip.suiteUpgradeNotification == .pending)
    }
}
