//
//  TripBuilderTests.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import Testing
import Foundation
@testable import MarriottTrips
@testable import Common

@Suite("TripBuilder")
struct TripBuilderTests {

    @Test("Future phase via forPhase")
    func testForPhaseFuture() {
        let trip = TripBuilder().forPhase(.future).build()
        #expect(trip.phase == .future)
    }

    @Test("Future phase via static property")
    func testStaticFuture() {
        let trip = TripBuilder.future
        #expect(trip.phase == .future)
    }

    @Test("PreArrival phase via forPhase")
    func testForPhasePreArrival() {
        let trip = TripBuilder().forPhase(.preArrival).build()
        #expect(trip.phase == .preArrival)
    }

    @Test("PreArrival phase via static property")
    func testStaticPreArrival() {
        let trip = TripBuilder.preArrival
        #expect(trip.phase == .preArrival)
    }

    @Test("CheckInEligible phase via forPhase")
    func testForPhaseCheckInEligible() {
        let trip = TripBuilder().forPhase(.checkInEligible).build()
        #expect(trip.phase == .checkInEligible)
    }

    @Test("CheckInEligible phase via static property")
    func testStaticCheckInEligible() {
        let trip = TripBuilder.checkInEligible
        #expect(trip.phase == .checkInEligible)
    }

    @Test("CheckInModifiable phase via forPhase")
    func testForPhaseCheckInModifiable() {
        let trip = TripBuilder().forPhase(.checkInModifiable).build()
        #expect(trip.phase == .checkInModifiable)
    }

    @Test("CheckInModifiable phase via static property")
    func testStaticCheckInModifiable() {
        let trip = TripBuilder.checkInModifiable
        #expect(trip.phase == .checkInModifiable)
    }

    @Test("DayOfArrival phase via forPhase")
    func testForPhaseDayOfArrival() {
        let trip = TripBuilder().forPhase(.dayOfArrival).build()
        #expect(trip.phase == .dayOfArrival)
    }

    @Test("DayOfArrival phase via static property")
    func testStaticDayOfArrival() {
        let trip = TripBuilder.dayOfArrival
        #expect(trip.phase == .dayOfArrival)
    }

    @Test("InStay phase via forPhase")
    func testForPhaseInStay() {
        let trip = TripBuilder().forPhase(.inStay).build()
        #expect(trip.phase == .inStay)
    }

    @Test("InStay phase via static property")
    func testStaticInStay() {
        let trip = TripBuilder.inStay
        #expect(trip.phase == .inStay)
    }

    @Test("CheckOutEligible phase via forPhase")
    func testForPhaseCheckOutEligible() {
        let trip = TripBuilder().forPhase(.checkOutEligible).build()
        #expect(trip.phase == .checkOutEligible)
    }

    @Test("CheckOutEligible phase via static property")
    func testStaticCheckOutEligible() {
        let trip = TripBuilder.checkOutEligible
        #expect(trip.phase == .checkOutEligible)
    }

    @Test("CheckedOut phase via forPhase")
    func testForPhaseCheckedOut() {
        let trip = TripBuilder().forPhase(.checkedOut).build()
        #expect(trip.phase == .checkedOut)
    }

    @Test("CheckedOut phase via static property")
    func testStaticCheckedOut() {
        let trip = TripBuilder.checkedOut
        #expect(trip.phase == .checkedOut)
    }

    @Test("Past phase via forPhase")
    func testForPhasePast() {
        let trip = TripBuilder().forPhase(.past).build()
        #expect(trip.phase == .past)
    }

    @Test("Past phase via static property")
    func testStaticPast() {
        let trip = TripBuilder.past
        #expect(trip.phase == .past)
    }

    @Test("Cancelled phase via forPhase")
    func testForPhaseCancelled() {
        let trip = TripBuilder().forPhase(.cancelled).build()
        #expect(trip.phase == .cancelled)
    }

    @Test("Cancelled phase via static property")
    func testStaticCancelled() {
        let trip = TripBuilder.cancelled
        #expect(trip.phase == .cancelled)
    }

    @Test("Unknown phase via forPhase")
    func testForPhaseUnknown() {
        let trip = TripBuilder().forPhase(.unknown).build()
        #expect(trip.phase == .unknown)
    }

    @Test("Unknown phase via static property")
    func testStaticUnknown() {
        let trip = TripBuilder.unknown
        #expect(trip.phase == .unknown)
    }
}