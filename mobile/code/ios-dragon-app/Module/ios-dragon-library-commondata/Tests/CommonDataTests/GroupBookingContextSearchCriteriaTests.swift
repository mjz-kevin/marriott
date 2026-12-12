//
//  GroupBookingContextSearchCriteriaTests.swift
//  CommonDataTests
//

import Foundation
import Testing
@testable import CommonData

struct GroupBookingContextSearchCriteriaTests {
    private let calendar = Calendar.current

    @Test
    func applyInitialDates_clearsFlexibleDatesFromPreviousSearch() {
        let context = GroupBookingContext(
            eventId: "EVENT1", bookingCodes: ["CODE"],
            availableStartDate: nil, availableEndDate: nil, bookingEndDate: nil
        )
        var criteria = NewSearchCriteria.default
        criteria.dates.isFlexible = true

        context.applyInitialDates(to: &criteria)

        #expect(!criteria.dates.isFlexible)
    }

    private func decemberDates(year: Int? = nil) -> NewSearchCriteria.Dates {
        let calendar = Calendar.current
        let year = year ?? calendar.component(.year, from: Date())
        let start = calendar.date(from: DateComponents(year: year, month: 12, day: 24))!
        let end = calendar.date(from: DateComponents(year: year, month: 12, day: 29))!
        return NewSearchCriteria.Dates(
            checkIn: start,
            checkOut: end,
            avaliableStart: start,
            avaliableEnd: end
        )
    }

    @Test
    func validateStayDates_rejectsHotelEndCheckInWithDefaultOneNight() {
        let calendar = Calendar.current
        let dates = decemberDates()
        let checkIn = dates.avaliableEnd!
        let checkOut = calendar.date(byAdding: .day, value: 1, to: checkIn)!

        #expect(dates.validateStayDates(checkInDate: checkIn, checkOutDate: checkOut)
            == "要以此团体房价预订酒店，请选择12月24日 - 12月29日之间的日期")
    }

    @Test(arguments: [1, 2, 5])
    func validateStayDates_rejectsCheckOutAfterHotelEnd(daysAfterEnd: Int) {
        let dates = decemberDates()
        let checkOut = Calendar.current.date(byAdding: .day, value: daysAfterEnd, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: checkOut) != nil)
    }

    @Test
    func validateStayDates_allowsCheckOutOnHotelEnd() {
        let dates = decemberDates()
        let checkIn = Calendar.current.date(byAdding: .day, value: -1, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: checkIn, checkOutDate: dates.avaliableEnd!, currentDate: dates.checkIn) == nil)
        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: dates.checkOut, currentDate: dates.checkIn) == nil)
    }

    @Test
    func validateStayDates_comparesCalendarDaysNotTimes() {
        let dates = decemberDates()
        let checkOut = Calendar.current.date(byAdding: .hour, value: 23, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: checkOut, currentDate: dates.checkIn) == nil)
    }

    @Test
    func validateStayDates_includesBothYearsForNonCurrentYear() {
        let calendar = Calendar.current
        let year = calendar.component(.year, from: Date()) + 1
        let dates = decemberDates(year: year)
        let checkOut = calendar.date(byAdding: .day, value: 1, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: checkOut)
            == "要以此团体房价预订酒店，请选择\(year)年12月24日 - \(year)年12月29日之间的日期")
    }

    @Test
    func validateStayDates_includesBothYearsForCrossYearWindow() {
        let calendar = Calendar.current
        let year = calendar.component(.year, from: Date())
        var dates = decemberDates()
        dates.avaliableEnd = calendar.date(from: DateComponents(year: year + 1, month: 1, day: 2))!
        let checkOut = calendar.date(byAdding: .day, value: 1, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: checkOut)
            == "要以此团体房价预订酒店，请选择\(year)年12月24日 - \(year + 1)年1月2日之间的日期")
    }

    @Test
    func validateStayDates_withoutHotelWindowKeepsRegularSearchUnrestricted() {
        var dates = decemberDates()
        dates.avaliableStart = nil
        dates.avaliableEnd = nil
        let checkOut = Calendar.current.date(byAdding: .day, value: 1, to: dates.checkOut)!

        #expect(dates.validateStayDates(checkInDate: dates.checkOut, checkOutDate: checkOut) == nil)
    }

    @Test
    func validateStayDates_withOnlyHotelEndStillRejectsNextDay() {
        var dates = decemberDates()
        dates.avaliableStart = nil
        let checkOut = Calendar.current.date(byAdding: .day, value: 1, to: dates.avaliableEnd!)!

        #expect(dates.validateStayDates(checkInDate: dates.checkIn, checkOutDate: checkOut) != nil)
    }

    private func day(offset: Int, from reference: Date = Date()) -> Date {
        let start = calendar.startOfDay(for: reference)
        return calendar.date(byAdding: .day, value: offset, to: start) ?? start
    }

    @Test
    func applyInitialDates_beforeEventStart_usesHotelStartAndEnd() {
        let availableStart = day(offset: 10)
        let availableEnd = day(offset: 20)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: availableStart,
            availableEndDate: availableEnd,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.dates.checkIn == availableStart)
        #expect(criteria.dates.checkOut == availableEnd)
        #expect(criteria.dates.avaliableStart == availableStart)
        #expect(criteria.dates.avaliableEnd == availableEnd)
        #expect(!criteria.dates.isGroupBookingCalendarSelectionLocked)
    }

    @Test
    func applyInitialDates_withinAvailabilityWindow_usesTodayAndHotelEnd() {
        let today = calendar.startOfDay(for: Date())
        let availableStart = day(offset: -5)
        let availableEnd = day(offset: 10)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: availableStart,
            availableEndDate: availableEnd,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.dates.checkIn == today)
        #expect(criteria.dates.checkOut == availableEnd)
        #expect(!criteria.dates.isGroupBookingCalendarSelectionLocked)
    }

    @Test
    func applyInitialDates_onHotelEndDate_usesTodayAndNextDayCheckout() {
        let today = calendar.startOfDay(for: Date())
        let availableStart = day(offset: -5)
        let availableEnd = today
        let expectedCheckout = day(offset: 1)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: availableStart,
            availableEndDate: availableEnd,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.dates.checkIn == today)
        #expect(criteria.dates.checkOut == expectedCheckout)
        #expect(criteria.dates.isGroupBookingCalendarSelectionLocked)
        #expect(criteria.dates.groupBookingCalendarSelectionBlockedMessage == Self.outOfSelectableRangeMessage)
        #expect(
            criteria.dates.validateStayDates(
                checkInDate: criteria.dates.checkIn,
                checkOutDate: criteria.dates.checkOut
            ) == criteria.dates.groupBookingUnavailableDatesMessage()
        )
    }

    @Test
    func applyInitialDates_afterAvailabilityWindow_usesHotelEndAndNextDayCheckout() {
        let availableStart = day(offset: -10)
        let availableEnd = day(offset: -3)
        let expectedCheckout = day(offset: -2)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: availableStart,
            availableEndDate: availableEnd,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.dates.checkIn == availableEnd)
        #expect(criteria.dates.checkOut == expectedCheckout)
        #expect(criteria.dates.isGroupBookingCalendarSelectionLocked)
        #expect(criteria.dates.groupBookingCalendarSelectionBlockedMessage != nil)
    }

    @Test
    func applyInitialDates_sameDayWindow_usesNextDayCheckout() {
        let windowDay = day(offset: 10)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: windowDay,
            availableEndDate: windowDay,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)
        let expectedCheckout = day(offset: 11)

        #expect(criteria.dates.checkIn == windowDay)
        #expect(criteria.dates.checkOut == expectedCheckout)
        #expect(!criteria.dates.isGroupBookingCalendarSelectionLocked)
    }

    @Test
    func applyInitialDates_withoutWindowEnd_doesNotLockCalendar() {
        let availableStart = day(offset: -5)

        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: availableStart,
            availableEndDate: nil,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.dates.avaliableEnd == nil)
        #expect(!criteria.dates.isGroupBookingCalendarSelectionLocked)
    }

    @Test
    func applyInitialDates_defaults_singleRoomOneAdult() {
        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            availableStartDate: nil,
            availableEndDate: nil,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        context.applyInitialDates(to: &criteria)

        #expect(criteria.roomsAndGuests.roomsCount == 1)
        #expect(criteria.roomsAndGuests.adultsCount == 1)
    }

    @Test
    func applyInitialDates_setsCurrencyFromContext() {
        let context = GroupBookingContext(
            eventId: "EVENT1",
            bookingCodes: ["CODE"],
            currencyCode: "USD",
            availableStartDate: nil,
            availableEndDate: nil,
            bookingEndDate: nil
        )

        var criteria = NewSearchCriteria.default
        #expect(criteria.currency == "CNY")

        context.applyInitialDates(to: &criteria)
        #expect(criteria.currency == "USD")
    }

    @Test
    func validateStayDates_rejectsCheckInBeforeWindowStart() {
        let windowStart = calendar.startOfDay(for: Date())
        let windowEnd = day(offset: 5)
        let tooEarly = day(offset: -1)

        let dates = NewSearchCriteria.Dates(
            checkIn: tooEarly,
            checkOut: windowStart,
            avaliableStart: windowStart,
            avaliableEnd: windowEnd
        )

        let message = dates.validateStayDates(
            checkInDate: tooEarly,
            checkOutDate: windowStart
        )
        #expect(message == dates.groupBookingUnavailableDatesMessage())
    }

    @Test
    func validateStayDates_rejectsCheckOutAfterWindowEndPlusOneDay() {
        let windowStart = day(offset: -5)
        let windowEnd = day(offset: 5)
        let checkIn = day(offset: 1)
        let checkOut = day(offset: 7)

        let dates = NewSearchCriteria.Dates(
            checkIn: checkIn,
            checkOut: checkOut,
            avaliableStart: windowStart,
            avaliableEnd: windowEnd
        )

        let message = dates.validateStayDates(checkInDate: checkIn, checkOutDate: checkOut)
        #expect(message == dates.groupBookingUnavailableDatesMessage())
    }

    @Test
    func validateStayDates_rejectsCheckOutOnDayAfterWindowEndWhenTodayIsHotelEnd() {
        let windowStart = day(offset: -5)
        let windowEnd = calendar.startOfDay(for: Date())
        let checkIn = windowEnd
        let checkOut = day(offset: 1)

        let dates = NewSearchCriteria.Dates(
            checkIn: checkIn,
            checkOut: checkOut,
            avaliableStart: windowStart,
            avaliableEnd: windowEnd
        )

        #expect(dates.validateStayDates(checkInDate: checkIn, checkOutDate: checkOut)
            == dates.groupBookingUnavailableDatesMessage())
    }

    private static let outOfSelectableRangeMessage =
        "所选日期不在活动可订范围内，请重新选择。"
}
