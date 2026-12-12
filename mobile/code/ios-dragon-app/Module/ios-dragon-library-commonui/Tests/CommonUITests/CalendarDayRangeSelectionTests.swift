import Foundation
import Testing
@testable import CommonUI

struct CalendarDayRangeSelectionTests {
    private func day(_ day: Int) throws -> Calendar.Day {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = TimeZone(secondsFromGMT: 8 * 60 * 60)!
        let date = try #require(calendar.date(from: DateComponents(year: 2026, month: 12, day: day)))
        return try Calendar.Day(containing: date, calendar: calendar)
    }

    @Test func unavailableDayCannotStartSelection() throws {
        let selection = Calendar.DayRangeSelection.none
        #expect(selection.selecting(try day(23), isSelectable: false) == .none)
    }

    @Test func unavailableCheckOutPreservesHotelEndCheckIn() throws {
        let selection = Calendar.DayRangeSelection.partial(.start, try day(29))
        #expect(selection.selecting(try day(30), isSelectable: false) == selection)
        #expect(selection.selecting(try day(31), isSelectable: false) == selection)
    }

    @Test func unavailableDayCannotReplaceCompletedSelection() throws {
        let selection = Calendar.DayRangeSelection.complete(try day(24)...day(29))
        #expect(selection.selecting(try day(30), isSelectable: false) == selection)
    }

    @Test func hotelEndCanCompleteValidStay() throws {
        let startDay = try day(28)
        let endDay = try day(29)
        let selection = Calendar.DayRangeSelection.partial(.start, startDay)
        #expect(selection.selecting(endDay, isSelectable: true) == .complete(startDay...endDay))
    }

    @Test func earlierAvailableDayRestartsSelection() throws {
        let startDay = try day(24)
        let selection = Calendar.DayRangeSelection.partial(.start, try day(29))
        #expect(selection.selecting(startDay, isSelectable: true) == .partial(.start, startDay))
    }

    @Test func regularCalendarCanStillSelectBeyondGroupWindow() throws {
        let startDay = try day(29)
        let endDay = try day(30)
        let selection = Calendar.DayRangeSelection.partial(.start, startDay)
        #expect(selection.selecting(endDay, isSelectable: true) == .complete(startDay...endDay))
    }
}
