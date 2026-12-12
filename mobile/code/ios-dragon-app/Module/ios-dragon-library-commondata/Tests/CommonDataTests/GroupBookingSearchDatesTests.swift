import Foundation
import Testing
@testable import CommonData

struct GroupBookingSearchDatesTests {
    private var calendar: Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = TimeZone(secondsFromGMT: 8 * 60 * 60)!
        return calendar
    }

    private func date(_ day: Int, month: Int = 12, year: Int = 2026, hour: Int = 0) -> Date {
        calendar.date(from: DateComponents(year: year, month: month, day: day, hour: hour))!
    }

    private func dates(start: Date?, end: Date?) -> NewSearchCriteria.Dates {
        NewSearchCriteria.Dates(
            checkIn: date(24), checkOut: date(29),
            avaliableStart: start, avaliableEnd: end
        )
    }

    private var standardDates: NewSearchCriteria.Dates {
        dates(start: date(24), end: date(29))
    }

    @Test func bothHotelBoundariesAreSelectable() {
        let dates = standardDates
        #expect(dates.hasGroupBookingSelectableDates(currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(23), currentDate: date(20), calendar: calendar))
        #expect(dates.isGroupBookingDateSelectable(date(24), currentDate: date(20), calendar: calendar))
        #expect(dates.isGroupBookingDateSelectable(date(29), currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(30), currentDate: date(20), calendar: calendar))
    }

    @Test func todayReplacesStartOnlyAsSelectionBoundary() {
        let dates = standardDates
        let today = date(26, hour: 14)
        #expect(dates.earliestGroupBookingSelectableDate(currentDate: today, calendar: calendar) == date(26))
        #expect(!dates.isGroupBookingDateSelectable(date(25), currentDate: today, calendar: calendar))
        #expect(dates.isGroupBookingDateSelectable(date(26), currentDate: today, calendar: calendar))
        #expect(dates.avaliableStart == date(24))
        #expect(dates.groupBookingUnavailableDatesMessage(currentDate: today, calendar: calendar)
            == "要以此团体房价预订酒店，请选择12月24日 - 12月29日之间的日期")
    }

    @Test(arguments: [24, 28])
    func hotelEndIsValidCheckOut(checkInDay: Int) {
        #expect(standardDates.validateGroupBookingStayDates(
            checkInDate: date(checkInDay), checkOutDate: date(29), currentDate: date(20), calendar: calendar
        ) == nil)
    }

    @Test(arguments: [30, 31])
    func hotelEndCheckInRejectsEveryFutureCheckOut(checkOutDay: Int) {
        let dates = standardDates
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(29), checkOutDate: date(checkOutDay), currentDate: date(20), calendar: calendar
        ) == "要以此团体房价预订酒店，请选择12月24日 - 12月29日之间的日期")
        #expect(dates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(29), attemptedCheckOutDate: date(checkOutDay), calendar: calendar
        ))
    }

    @Test func nextMonthCheckOutAlsoReportsError() {
        #expect(standardDates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(29), attemptedCheckOutDate: date(1, month: 1, year: 2027), calendar: calendar
        ))
    }

    @Test(arguments: [23, 28, 29])
    func earlierDaysDoNotReportCheckOutError(checkOutDay: Int) {
        #expect(!standardDates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(29), attemptedCheckOutDate: date(checkOutDay), calendar: calendar
        ))
    }

    @Test func earlierCheckInDoesNotReportHotelEndTapError() {
        let dates = standardDates
        #expect(!dates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(28), attemptedCheckOutDate: date(30), calendar: calendar
        ))
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(28), checkOutDate: date(30), currentDate: date(20), calendar: calendar
        ) != nil)
    }

    @Test(arguments: [24, 25])
    func zeroNightAndReversedStaysAreRejected(checkOutDay: Int) {
        #expect(standardDates.validateGroupBookingStayDates(
            checkInDate: date(25), checkOutDate: date(checkOutDay), currentDate: date(20), calendar: calendar
        ) != nil)
    }

    @Test func checkInBeforeTodayOrHotelStartIsRejected() {
        let dates = standardDates
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(23), checkOutDate: date(25), currentDate: date(20), calendar: calendar
        ) != nil)
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(25), checkOutDate: date(27), currentDate: date(26), calendar: calendar
        ) != nil)
    }

    @Test func expiredWindowHasNoSelectableDates() {
        let dates = standardDates
        #expect(!dates.hasGroupBookingSelectableDates(currentDate: date(30), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(29), currentDate: date(30), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(30), currentDate: date(30), calendar: calendar))
    }

    @Test func todayOnHotelEndIsSelectableButCannotStartAStay() {
        let dates = standardDates
        #expect(dates.hasGroupBookingSelectableDates(currentDate: date(29), calendar: calendar))
        #expect(dates.isGroupBookingDateSelectable(date(29), currentDate: date(29), calendar: calendar))
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(29), checkOutDate: date(30), currentDate: date(29), calendar: calendar
        ) != nil)
    }

    @Test func reversedHotelWindowHasNoSelectableDates() {
        let dates = dates(start: date(29), end: date(24))
        #expect(!dates.hasGroupBookingSelectableDates(currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(24), currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(29), currentDate: date(20), calendar: calendar))
    }

    @Test func sameDayHotelWindowCannotProduceAStay() {
        let dates = dates(start: date(24), end: date(24))
        #expect(dates.isGroupBookingDateSelectable(date(24), currentDate: date(20), calendar: calendar))
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(24), checkOutDate: date(25), currentDate: date(20), calendar: calendar
        ) != nil)
    }

    @Test func dateComparisonsIgnoreTimeOfDay() {
        let dates = dates(start: date(24, hour: 15), end: date(29, hour: 10))
        #expect(dates.isGroupBookingDateSelectable(date(24), currentDate: date(20), calendar: calendar))
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(24), checkOutDate: date(29, hour: 23), currentDate: date(20), calendar: calendar
        ) == nil)
        #expect(dates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(29, hour: 14), attemptedCheckOutDate: date(30), calendar: calendar
        ))
    }

    @Test func currentYearOmitsYearsAndLeadingZeros() {
        let dates = dates(start: date(2, month: 1), end: date(5, month: 1))
        #expect(dates.groupBookingUnavailableDatesMessage(currentDate: date(1, month: 1), calendar: calendar)
            == "要以此团体房价预订酒店，请选择1月2日 - 1月5日之间的日期")
    }

    @Test(arguments: [2025, 2026, 2027])
    func crossYearRangeAlwaysIncludesBothYears(currentYear: Int) {
        let dates = dates(start: date(29, year: 2025), end: date(29, month: 1))
        #expect(dates.groupBookingUnavailableDatesMessage(
            currentDate: date(20, month: 1, year: currentYear), calendar: calendar
        ) == "要以此团体房价预订酒店，请选择2025年12月29日 - 2026年1月29日之间的日期")
    }

    @Test(arguments: [2025, 2027])
    func sameNonCurrentYearIncludesBothYears(eventYear: Int) {
        let dates = dates(start: date(24, year: eventYear), end: date(29, year: eventYear))
        #expect(dates.groupBookingUnavailableDatesMessage(currentDate: date(20), calendar: calendar)
            == "要以此团体房价预订酒店，请选择\(eventYear)年12月24日 - \(eventYear)年12月29日之间的日期")
    }

    @Test func missingStartDateStillEnforcesTodayAndHotelEnd() {
        let dates = dates(start: nil, end: date(29))
        #expect(dates.isGroupBookingDateSelectable(date(20), currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(19), currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(30), currentDate: date(20), calendar: calendar))
        #expect(dates.groupBookingUnavailableDatesMessage(currentDate: date(20), calendar: calendar)
            == "所选日期不在活动可订范围内，请重新选择。")
    }

    @Test func missingEndDateDoesNotInventAnUpperBound() {
        let dates = dates(start: date(24), end: nil)
        #expect(dates.hasGroupBookingSelectableDates(currentDate: date(20), calendar: calendar))
        #expect(!dates.isGroupBookingDateSelectable(date(23), currentDate: date(20), calendar: calendar))
        #expect(dates.isGroupBookingDateSelectable(date(31), currentDate: date(20), calendar: calendar))
        #expect(!dates.shouldReportUnavailableGroupBookingCheckOut(
            checkInDate: date(29), attemptedCheckOutDate: date(30), calendar: calendar
        ))
        #expect(dates.groupBookingUnavailableDatesMessage(currentDate: date(20), calendar: calendar)
            == "所选日期不在活动可订范围内，请重新选择。")
    }

    @Test func applyingHotelRestrictionsPreservesSelectionAndOriginalCriteria() {
        var original = dates(start: date(1), end: date(31))
        original.checkIn = date(26)
        original.checkOut = date(28)
        original.isFlexible = true
        original.minimalStay = 2
        let context = GroupBookingContext(
            eventId: "EVENT1", bookingCodes: ["CODE"],
            availableStartDate: date(24, hour: 15), availableEndDate: date(29, hour: 10), bookingEndDate: nil
        )

        let restricted = original.applyingGroupBookingRestrictions(context, calendar: calendar)

        #expect(restricted.checkIn == original.checkIn)
        #expect(restricted.checkOut == original.checkOut)
        #expect(restricted.minimalStay == original.minimalStay)
        #expect(!restricted.isFlexible)
        #expect(restricted.avaliableStart == date(24))
        #expect(restricted.avaliableEnd == date(29))
        #expect(original.isFlexible)
        #expect(original.avaliableStart == date(1))
        #expect(original.avaliableEnd == date(31))
        #expect(restricted.validateGroupBookingStayDates(
            checkInDate: date(29), checkOutDate: date(30), currentDate: date(20), calendar: calendar
        ) != nil)
    }

    @Test func missingHotelDatesClearPreviousHotelRestrictions() {
        let context = GroupBookingContext(
            eventId: "EVENT2", bookingCodes: ["CODE2"],
            availableStartDate: nil, availableEndDate: nil, bookingEndDate: nil
        )

        let restricted = standardDates.applyingGroupBookingRestrictions(context, calendar: calendar)

        #expect(restricted.avaliableStart == nil)
        #expect(restricted.avaliableEnd == nil)
        #expect(restricted.isGroupBookingDateSelectable(date(30), currentDate: date(20), calendar: calendar))
    }

    @Test func changingSelectedDatesDoesNotChangeHotelBoundaries() {
        var dates = standardDates
        dates.checkIn = date(29)
        dates.checkOut = date(30)

        #expect(dates.avaliableStart == date(24))
        #expect(dates.avaliableEnd == date(29))
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: dates.checkIn, checkOutDate: dates.checkOut, currentDate: date(20), calendar: calendar
        ) == "要以此团体房价预订酒店，请选择12月24日 - 12月29日之间的日期")
    }

    @Test func missingBoundsKeepGroupValidationSeparateFromRegularSearch() {
        let dates = dates(start: nil, end: nil)

        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(19), checkOutDate: date(20), currentDate: date(20), calendar: calendar
        ) == "所选日期不在活动可订范围内，请重新选择。")
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(20), checkOutDate: date(20), currentDate: date(20), calendar: calendar
        ) != nil)
        #expect(dates.validateGroupBookingStayDates(
            checkInDate: date(20), checkOutDate: date(21), currentDate: date(20), calendar: calendar
        ) == nil)
        #expect(dates.validateStayDates(
            checkInDate: date(19), checkOutDate: date(20), currentDate: date(20), calendar: calendar
        ) == nil)
    }
}
