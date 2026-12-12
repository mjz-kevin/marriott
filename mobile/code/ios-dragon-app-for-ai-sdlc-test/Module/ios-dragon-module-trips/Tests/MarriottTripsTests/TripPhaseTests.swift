//
//  TripPhaseTests.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 9/15/25.
//

import Testing
import Foundation
import Common
import CommonData
import CommonUI
@testable import MarriottTrips

@Suite("Trip Phase Tests")
struct TripPhaseTests {

    @Test("Future phase")
    func testFuturePhase() {
        // Test 7 days before arrival
        let trip7Days = TripBuilder(daysFromToday: 7, lengthOfStay: 2).build()
        #expect(trip7Days.phase == .future)

        // Test 30 days before arrival
        let trip30Days = TripBuilder(daysFromToday: 30, lengthOfStay: 3).build()
        #expect(trip30Days.phase == .future)

        // Test exactly 4 days before arrival (should still be future)
        let trip4Days = TripBuilder(daysFromToday: 4, lengthOfStay: 2).build()
        #expect(trip4Days.phase == .future)
    }

    @Test("Prearrival phase")
    func testPreArrivalPhase() {
        // Test exactly 3 days before arrival
        let trip3Days = TripBuilder(daysFromToday: 3, lengthOfStay: 2).build()
        #expect(trip3Days.phase == .preArrival)

        // Test 2 days before arrival
        let trip2Days = TripBuilder(daysFromToday: 2, lengthOfStay: 2).build()
        #expect(trip2Days.phase == .preArrival)

        // Test 1 day before arrival
        let trip1Day = TripBuilder(daysFromToday: 1, lengthOfStay: 2).build()
        #expect(trip1Day.phase == .preArrival)
    }

    @Test("Check in eligible phase")
    func testCheckInEligiblePhase() {
        // Test 1 day before arrival with eligible status
        var trip1Day = TripBuilder(daysFromToday: 1, lengthOfStay: 2).build()
        trip1Day.stay.checkInStatus = .eligible
        #expect(trip1Day.phase == .checkInEligible)

        // Test 2 days before arrival with eligible status
        var trip2Days = TripBuilder(daysFromToday: 2, lengthOfStay: 2).build()
        trip2Days.stay.checkInStatus = .eligible
        #expect(trip2Days.phase == .checkInEligible)

        // Test 5 days before arrival with eligible status (unlikely but possible)
        var trip5Days = TripBuilder(daysFromToday: 5, lengthOfStay: 2).build()
        trip5Days.stay.checkInStatus = .eligible
        #expect(trip5Days.phase == .checkInEligible)
    }

    @Test("Check in modifiable phase")
    func testCheckInModifiablePhase() {
        // Test 1 day before arrival with mobile check-in
        var trip1Day = TripBuilder(daysFromToday: 1, lengthOfStay: 2).build()
        trip1Day.stay.checkInStatus = .checkedInMobile
        #expect(trip1Day.phase == .checkInModifiable)

        // Test 2 days before arrival with mobile check-in
        var trip2Days = TripBuilder(daysFromToday: 2, lengthOfStay: 2).build()
        trip2Days.stay.checkInStatus = .checkedInMobile
        #expect(trip2Days.phase == .checkInModifiable)
    }
    
    @Test("Day of arrival phase")
    func testDayOfArrivalPhase() {
        // Test with no check-in status
        let tripNoStatus = TripBuilder(daysFromToday: 0, lengthOfStay: 2).build()
        #expect(tripNoStatus.phase == .dayOfArrival)

        // Test with check-in eligible status
        var tripEligible = TripBuilder(daysFromToday: 0, lengthOfStay: 2).build()
        tripEligible.stay.checkInStatus = .eligible
        #expect(tripEligible.phase == .dayOfArrival)

        // Test with mobile check-in status
        var tripMobile = TripBuilder(daysFromToday: 0, lengthOfStay: 2).build()
        tripMobile.stay.checkInStatus = .checkedInMobile
        #expect(tripMobile.phase == .dayOfArrival)

        // Test with checked in house status
        var tripInHouse = TripBuilder(daysFromToday: 0, lengthOfStay: 2).build()
        tripInHouse.stay.checkInStatus = .checkedInHouse
        #expect(tripInHouse.phase == .dayOfArrival)
    }

    @Test("In stay phase")
    func testInStayPhase() {
        // Test day 2 of stay (1 day past arrival)
        let tripDay2 = TripBuilder(daysFromToday: -1, lengthOfStay: 3).build()
        #expect(tripDay2.phase == .inStay)

        // Test mid-stay (arrival was 3 days ago, departure in 2 days)
        let tripMidStay = TripBuilder(daysFromToday: -3, lengthOfStay: 5).build()
        #expect(tripMidStay.phase == .inStay)

        // Test day before departure (arrival was 2 days ago, departure tomorrow)
        let tripBeforeDeparture = TripBuilder(daysFromToday: -2, lengthOfStay: 3).build()
        #expect(tripBeforeDeparture.phase == .inStay)

        // Test with checked in house status during stay
        var tripCheckedIn = TripBuilder(daysFromToday: -2, lengthOfStay: 3).build()
        tripCheckedIn.stay.checkInStatus = .checkedInHouse
        #expect(tripCheckedIn.phase == .inStay)
    }

    @Test("Mid-stay with Reserved status - specific case from API")
    func testMidStayWithReservedStatus() {
        // Test case: reservation with "Reserved" status during mid-stay
        // Example: 3-night stay (9/15-9/18), today is 9/16 (day 2)
        // This was returning .unknown but should return .inStay
        let tripReservedMidStay = TripBuilder(daysFromToday: -1, lengthOfStay: 3).build()
        #expect(tripReservedMidStay.phase == .inStay)

        // Another mid-stay case: on day 3 of a 4-night stay
        let tripReservedDay3 = TripBuilder(daysFromToday: -2, lengthOfStay: 3).build()
        #expect(tripReservedDay3.phase == .inStay)
    }
    
    @Test("Check out eligible phase")
    func testCheckOutEligiblePhase() {
        // Test on departure day with checkout eligible
        var tripDepartureDay = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDay.stay.checkInStatus = .checkedInHouse
        tripDepartureDay.stay.checkOutStatus = .eligible
        #expect(tripDepartureDay.phase == .checkOutEligible)

        // Test departure day with checkout eligible (late checkout)
        var tripPastDeparture = TripBuilder(daysFromToday: -3, lengthOfStay: 3).build()
        tripPastDeparture.stay.checkInStatus = .checkedInHouse
        tripPastDeparture.stay.checkOutStatus = .eligible
        #expect(tripPastDeparture.phase == .checkOutEligible)

        // Test during stay with checkout eligible (early checkout)
        var tripDuringStay = TripBuilder(daysFromToday: -1, lengthOfStay: 2).build()
        tripDuringStay.stay.checkInStatus = .checkedInHouse
        tripDuringStay.stay.checkOutStatus = .eligible
        #expect(tripDuringStay.phase == .checkOutEligible)

        // Test departure day with NO checkout status - should still be checkout eligible
        var tripDepartureDayNoStatus = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDayNoStatus.stay.checkInStatus = .checkedInHouse
        #expect(tripDepartureDayNoStatus.phase == .checkOutEligible)

        // Test departure day with check-in eligible (not checked in yet) - should be checkout eligible
        var tripDepartureDayNotCheckedIn = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDayNotCheckedIn.stay.checkInStatus = .eligible
        #expect(tripDepartureDayNotCheckedIn.phase == .checkOutEligible)

        // Test departure day with mobile check-in - should be checkout eligible
        var tripDepartureDayMobileCheckin = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDayMobileCheckin.stay.checkInStatus = .checkedInMobile
        #expect(tripDepartureDayMobileCheckin.phase == .checkOutEligible)

        // Test departure day with already checked out - should remain checked out (not checkout eligible)
        var tripDepartureDayCheckedOut = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDayCheckedOut.stay.checkInStatus = .checkedInHouse
        tripDepartureDayCheckedOut.stay.checkOutStatus = .checkedOut
        #expect(tripDepartureDayCheckedOut.phase == .checkedOut)
    }

    @Test("Departure day with Reserved status - specific case from API")
    func testDepartureDayWithReservedStatus() {
        // Test case: reservation with "Reserved" status on departure day
        // This was returning .unknown but should return .checkOutEligible
        let tripReservedOnDeparture = TripBuilder(daysFromToday: -1, lengthOfStay: 1).build()
        #expect(tripReservedOnDeparture.phase == .checkOutEligible)
    }
    
    @Test("Check out phase")
    func testCheckedOutPhase() {
        // Test on departure day with checked out status
        var tripDepartureDay = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripDepartureDay.stay.checkInStatus = .checkedInHouse
        tripDepartureDay.stay.checkOutStatus = .checkedOut
        #expect(tripDepartureDay.phase == .checkedOut)

        // Test departure day with checked out status
        var tripPastDeparture = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripPastDeparture.stay.checkInStatus = .checkedInHouse
        tripPastDeparture.stay.checkOutStatus = .checkedOut
        #expect(tripPastDeparture.phase == .checkedOut)

        // Test early checkout (during stay)
        var tripEarlyCheckout = TripBuilder(daysFromToday: -1, lengthOfStay: 3).build()
        tripEarlyCheckout.stay.checkInStatus = .checkedInHouse
        tripEarlyCheckout.stay.checkOutStatus = .checkedOut
        #expect(tripEarlyCheckout.phase == .checkedOut)
    }
    
    @Test("Unknown phase")
    func testUnknownPhase() {
        // Test with house check-in but no arrival yet (invalid state)
        var tripInvalidCheckin = TripBuilder(daysFromToday: 2, lengthOfStay: 2).build()
        tripInvalidCheckin.stay.checkInStatus = .checkedInHouse
        #expect(tripInvalidCheckin.phase == .unknown)
    }

    @Test("Past phase")
    func testPastPhase() {
        // Test trip with departure date in the past
        let tripPastDeparture = TripBuilder(daysFromToday: -5, lengthOfStay: 3).build()
        #expect(tripPastDeparture.phase == .past)

        // Test trip with departure today but fulfilled order status
        var tripFulfilled = TripBuilder(daysFromToday: -2, lengthOfStay: 2).build()
        tripFulfilled.orderStatus = .fulfilled
        #expect(tripFulfilled.phase == .past)

        // Test trip with departure yesterday and checked out
        var tripCheckedOutPast = TripBuilder(daysFromToday: -3, lengthOfStay: 2).build()
        tripCheckedOutPast.stay.checkInStatus = .checkedInHouse
        tripCheckedOutPast.stay.checkOutStatus = .checkedOut
        #expect(tripCheckedOutPast.phase == .past)

        // Test trip with departure way in the past
        let tripOldPast = TripBuilder(daysFromToday: -30, lengthOfStay: 3).build()
        #expect(tripOldPast.phase == .past)
    }

    @Test("Cancelled phase")
    func testCancelledPhase() {
        // Test trip with cancelled order status
        var tripCancelledStatus = TripBuilder(daysFromToday: 10, lengthOfStay: 3).build()
        tripCancelledStatus.orderStatus = .cancelled
        #expect(tripCancelledStatus.phase == .cancelled)

        // Test trip with cancellation number but active status
        var tripWithCancellationNumber = TripBuilder(daysFromToday: 10, lengthOfStay: 3).build()
        tripWithCancellationNumber.reservation.cancellationNumber = "12345678"
        #expect(tripWithCancellationNumber.phase == .cancelled)

        // Test trip with both cancelled status and cancellation number
        var tripBothCancelled = TripBuilder(daysFromToday: 10, lengthOfStay: 3).build()
        tripBothCancelled.orderStatus = .cancelled
        tripBothCancelled.reservation.cancellationNumber = "87654321"
        #expect(tripBothCancelled.phase == .cancelled)

        // Test cancelled trip that would have been in past
        var tripCancelledPast = TripBuilder(daysFromToday: -10, lengthOfStay: 3).build()
        tripCancelledPast.orderStatus = .cancelled
        #expect(tripCancelledPast.phase == .cancelled)

        // Test cancelled trip that would have been today
        var tripCancelledToday = TripBuilder(daysFromToday: 0, lengthOfStay: 2).build()
        tripCancelledToday.orderStatus = .cancelled
        #expect(tripCancelledToday.phase == .cancelled)
    }

}
