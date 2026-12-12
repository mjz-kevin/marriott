//
//  OfferDateValidationTests.swift
//  CommonDataTests
//

import Common
import CommonData
import Foundation
import Testing

@Suite struct OfferDateValidationTests {

    private let stayStart = "2026-08-19"
    private let stayEnd = "2026-09-02"

    @Test
    func dateValidationPassesForCalendarPickerDatesWithinStayWindow() {
        let offer = makeOffer(minimumStay: 2)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day("2026-08-22")
        ) == nil)
    }

    @Test
    func dateValidationPassesWhenCheckInIsOnStayStartDate() {
        let offer = makeOffer(minimumStay: 2)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day("2026-08-21")
        ) == nil)
    }

    @Test
    func dateValidationPassesWhenCheckOutIsOnStayEndDate() {
        let offer = makeOffer(minimumStay: 2)

        #expect(offer.dateValidation(
            checkInDate: day("2026-08-31"),
            checkOutDate: day(stayEnd)
        ) == nil)
    }

    @Test
    func dateValidationPassesWhenCheckInOnStartAndCheckOutOnEnd() {
        let offer = makeOffer(minimumStay: 2)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day(stayEnd)
        ) == nil)
    }

    @Test
    func dateValidationPassesWithExactMinimumStayFromStayStart() {
        let calendar = Calendar.current
        let offer = makeOffer(minimumStay: 3)
        let checkOut = calendar.date(byAdding: .day, value: 3, to: day(stayStart))!

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: checkOut
        ) == nil)
    }

    @Test
    func dateValidationPassesWithExactMinimumStayEndingOnStayEnd() {
        let calendar = Calendar.current
        let offer = makeOffer(minimumStay: 3)
        let checkIn = calendar.date(byAdding: .day, value: -3, to: day(stayEnd))!

        #expect(offer.dateValidation(
            checkInDate: checkIn,
            checkOutDate: day(stayEnd)
        ) == nil)
    }

    @Test
    func dateValidationFailsWhenCheckInIsBeforeStayStart() {
        let offer = makeOffer(minimumStay: 1)

        #expect(offer.dateValidation(
            checkInDate: day("2026-08-18"),
            checkOutDate: day("2026-08-20")
        ) != nil)
    }

    @Test
    func dateValidationFailsWhenCheckOutIsAfterStayEnd() {
        let offer = makeOffer(minimumStay: 1)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day("2026-09-03")
        ) != nil)
    }

    @Test
    func dateValidationFailsWhenCheckOutIsOneDayAfterStayEndEvenIfStayFitsWindow() {
        // Last-night stay ending Sep 2 would checkout Sep 3; validation treats Sep 3 as out of range.
        let offer = makeOffer(minimumStay: 1)

        #expect(offer.dateValidation(
            checkInDate: day(stayEnd),
            checkOutDate: day("2026-09-03")
        ) != nil)
    }

    @Test
    func dateValidationFailsWhenStayIsShorterThanMinimumStay() {
        let offer = makeOffer(minimumStay: 3)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day("2026-08-21")
        ) != nil)
    }

    @Test
    func dateValidationFailsWhenCheckInAndCheckOutAreSameDay() {
        let offer = makeOffer(minimumStay: 1)

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day(stayStart)
        ) != nil)
    }

    @Test
    func dateValidationFailsWhenCheckOutOnStayEndButMinimumStayNotMet() {
        let offer = makeOffer(minimumStay: 2)

        #expect(offer.dateValidation(
            checkInDate: day("2026-09-01"),
            checkOutDate: day(stayEnd)
        ) != nil)
    }

    @Test
    func dateValidationNormalizesMixedTimeOfDayOnSameCalendarDay() {
        let calendar = Calendar.current
        let noonStayStart = calendar.date(
            bySettingHour: 12,
            minute: 0,
            second: 0,
            of: day(stayStart)
        )!
        let offer = makeOffer(
            stayStartDate: noonStayStart,
            stayEndDate: day(stayEnd),
            minimumStay: 1
        )

        #expect(offer.dateValidation(
            checkInDate: day(stayStart),
            checkOutDate: day("2026-08-20")
        ) == nil)
    }

    private func day(_ string: String) -> Date {
        Calendar.current.startOfDay(for: string.calendarDate!)
    }

    private func makeOffer(minimumStay: Int) -> Offer {
        makeOffer(
            stayStartDate: day(stayStart),
            stayEndDate: day(stayEnd),
            minimumStay: minimumStay
        )
    }

    private func makeOffer(
        stayStartDate: Date,
        stayEndDate: Date,
        minimumStay: Int
    ) -> Offer {
        Offer(
            id: "off-test",
            title: "Test Offer",
            offerCategory: nil,
            bookingStartDate: stayStartDate,
            bookingEndDate: stayEndDate,
            numProperties: 1,
            imageUrl: nil,
            imageCaption: nil,
            url: nil,
            offerType: nil,
            parentOfferType: nil,
            descriptionTeaser: nil,
            termsAndConditions: nil,
            additionalTerms: nil,
            needToKnow: nil,
            description: nil,
            minimumStay: minimumStay,
            stayStartDate: stayStartDate,
            stayEndDate: stayEndDate,
            clusterCode: "TEST",
            participatinProperties: nil
        )
    }
}
