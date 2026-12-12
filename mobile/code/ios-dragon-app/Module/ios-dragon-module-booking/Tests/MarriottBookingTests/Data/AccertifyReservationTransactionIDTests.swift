//
//  AccertifyReservationTransactionIDTests.swift
//  MarriottBooking
//

import Foundation
import Testing
@testable import MarriottBooking

@Suite("Accertify reservation transaction ID tests")
struct AccertifyReservationTransactionIDTests {
    private let propertyId = "laxbw"
    private let startDate = Calendar.current.date(from: DateComponents(year: 2025, month: 8, day: 19))!
    private let now = Date(timeIntervalSince1970: 1_755_612_391) // 2025-08-19T15:06:31Z

    @Test func reusesExistingAccertifyTransactionId() {
        let existing = "2025-08-19T15:06:31Z_LAXBW_20250819-00"
        let result = AccertifyReservationTransactionID.make(
            accertifyTransactionId: existing,
            propertyId: propertyId,
            startDate: startDate,
            orderRevisionNumber: 1,
            now: now
        )

        #expect(result == existing)
    }

    @Test func generatesReservationFormatForNewBooking() {
        let result = AccertifyReservationTransactionID.make(
            propertyId: propertyId,
            startDate: startDate,
            orderRevisionNumber: 0,
            now: now
        )

        #expect(result == "2025-08-19T15:06:31Z_LAXBW_20250819-00")
    }

    @Test func usesOrderRevisionNumberSuffixForModify() {
        let result = AccertifyReservationTransactionID.make(
            propertyId: propertyId,
            startDate: startDate,
            orderRevisionNumber: 2,
            now: now
        )

        #expect(result == "2025-08-19T15:06:31Z_LAXBW_20250819-02")
    }
}
