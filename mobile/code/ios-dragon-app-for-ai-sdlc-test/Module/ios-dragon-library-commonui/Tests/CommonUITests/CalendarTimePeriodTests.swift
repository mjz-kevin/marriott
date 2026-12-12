//
//  CalendarTimePeriodTests.swift
//  CommonUI
//
//  Created by Paul Kim on 3/25/25.
//

import Testing
import SwiftUI
@testable import CommonUI

// Create a fixed calendar for testing.
let testCalendar: Calendar = {
    var cal = Calendar(identifier: .gregorian)
    cal.locale = Locale(identifier: "en_US_POSIX")
    cal.timeZone = TimeZone(secondsFromGMT: 0)!
    return cal
}()

// MARK: - Day Tests

@Suite
struct DayTests {
    
    @Test func testDay() throws {
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-01T12:00:00Z"))
        let day = try Calendar.Day(containing: refDate, calendar: testCalendar)
        
        let expectedStart = testCalendar.startOfDay(for: refDate)
        let expectedEnd = try #require(testCalendar.date(byAdding: .day, value: 1, to: expectedStart))
        
        #expect(day.dateRange.lowerBound == expectedStart)
        #expect(day.dateRange.upperBound == expectedEnd)
        #expect(day.startDate == expectedStart)
        #expect(day.endDate == expectedEnd)
        
        let comps = testCalendar.dateComponents([.year, .month, .day, .weekday], from: expectedStart)
        let expectedYear = comps.year!
        let expectedMonth = comps.month!
        let expectedDay = comps.day!
        let expectedWeekday = comps.weekday!
        
        let actualYear = testCalendar.component(.year, from: day.startDate)
        let actualMonth = testCalendar.component(.month, from: day.startDate)
        let actualDay = testCalendar.component(.day, from: day.startDate)
        let actualWeekday = testCalendar.component(.weekday, from: day.startDate)
        
        #expect(actualYear == expectedYear)
        #expect(actualMonth == expectedMonth)
        #expect(actualDay == expectedDay)
        #expect(actualWeekday == expectedWeekday)
        
        #expect(day.yearComponent == expectedYear)
        #expect(day.monthComponent == expectedMonth)
        #expect(day.dayComponent == expectedDay)
        #expect(day.dayOfWeekComponent == expectedWeekday)
        
        let dayOfWeekSymbol = try day.dayOfWeekSymbol(locale: testCalendar.locale ?? .current)
        let monthSymbol = try day.monthSymbol(locale: testCalendar.locale ?? .current)
        #expect(dayOfWeekSymbol == "Wednesday")
        #expect(monthSymbol == "January")
        
        let formatted = day.formattedDate(locale: testCalendar.locale ?? .current)
        #expect(formatted == "Wednesday, January 1, 2025")
    }
    
    @Test func testCurrentDay() throws {
        // Use the calendar's factory method.
        let currentDay = try testCalendar.currentDay()
        // Compute the expected start-of-day for the current moment.
        let expectedStart = testCalendar.startOfDay(for: Date())
        // Compare using year, month, and day components.
        let compExpected = testCalendar.dateComponents([.year, .month, .day], from: expectedStart)
        let compCurrent = testCalendar.dateComponents([.year, .month, .day], from: currentDay.startDate)
        #expect(compExpected == compCurrent)
    }
    
    
    @Test func testDaysIntersectingRangeOfDates() throws {
        // Create a date range that spans several days.
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withFullDate]
        let start = try #require(formatter.date(from: "2025-01-01"))
        let end = try #require(formatter.date(from: "2025-01-05"))
        let range = start..<end
        
        let days = try testCalendar.days(intersecting: range)
        
        // The range [Jan 01, Jan 5) should cover days for Jan 01, 02, 03, and 04 (4 days)
        #expect(days.count == 4)
        
        for day in days {
            #expect(day.dateRange.overlaps(range))
        }
    }
    
    @Test func testDaysIntersectingClosedRangeOfDates() throws {
        // Create a date range that spans several days.
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withFullDate]
        let start = try #require(formatter.date(from: "2025-01-01"))
        let end = try #require(formatter.date(from: "2025-01-05"))
        let range = start...end
        
        let days = try testCalendar.days(intersecting: range)
        
        // The range [Jan 01, Jan 5) should cover days for Jan 01, 02, 03, 04, and 05 (5 days)
        #expect(days.count == 5)
        
        for day in days {
            #expect(day.dateRange.overlaps(range))
        }
    }
        
    @Test
    func testDayContainsDate() throws {
        // Create a Day from a known date.
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-01T12:00:00Z"))
        let day = try Calendar.Day(containing: refDate, calendar: testCalendar)
        
        let midDate = day.startDate.addingTimeInterval(3600)
        #expect(day.contains(midDate), "Day should contain a date that is within its range.")
        
        // A date before the start should not be contained.
        let before = day.startDate.addingTimeInterval(-1)
        #expect(!day.contains(before), "Day should not contain a date before its start.")
        
        // A date at the exact end (equal to endDate) should not be contained (half‑open).
        #expect(!day.contains(day.endDate), "Day should not contain its end date (since range is half‑open).")
    }
    
    @Test
    func testDayNextAndPrevious() throws {
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-01T12:00:00Z"))
        let day = try Calendar.Day(containing: refDate, calendar: testCalendar)
        
        let nextDay = try day.next()
        let prevDay = try day.previous()
        
        let oneDaySeconds: TimeInterval = 86400
        #expect(nextDay.startDate.timeIntervalSince(day.startDate) == oneDaySeconds, "Next day should start exactly one day later.")
        #expect(day.startDate.timeIntervalSince(prevDay.startDate) == oneDaySeconds, "Previous day should start exactly one day earlier.")
    }
    
    @Test
    func testClosedRangeOfDaysDateRange() throws {
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-01T12:00:00Z"))
        let day1 = try Calendar.Day(containing: refDate, calendar: testCalendar)
        let day2 = try day1.next()
        let day3 = try day2.next()
        let day4 = try day3.next()
        
        let days = day1...day3
        
        let computedDateRange = days.dateRange
        #expect(computedDateRange.lowerBound == day1.startDate)
        #expect(computedDateRange.upperBound == day3.endDate)
        
        #expect(day1.isContained(in: days), "Day1 should be contained in the closed range of days.")
        #expect(day2.isContained(in: days), "Day2 should be contained in the closed range of days.")
        #expect(day3.isContained(in: days), "Day3 should be contained in the closed range of days.")
        #expect(!day4.isContained(in: days), "Day4 should not be contained in the closed range of days.")
    }
}

// MARK: - Month Tests

@Suite
struct MonthTests {
    
    @Test
    func testMonthInitialization() throws {
        // Use a fixed reference date.
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-01T12:00:00Z"))
        let month = try testCalendar.month(containing: refDate)
        
        // Compute the expected start date of the month.
        var startComps = testCalendar.dateComponents([.year, .month], from: refDate)
        startComps.day = 1
        startComps.hour = 0
        let expectedStart = try #require(testCalendar.date(from: startComps))
        let expectedEnd = try #require(testCalendar.date(byAdding: .month, value: 1, to: expectedStart))

        #expect(month.dateRange.lowerBound == expectedStart)
        #expect(month.dateRange.upperBound == expectedEnd)
        #expect(month.startDate == expectedStart)
        #expect(month.endDate == expectedEnd)
        
        // Verify that the month’s dateComponents match the expected year and month.
        let comps = testCalendar.dateComponents([.year, .month], from: expectedStart)
        #expect(month.dateComponents.year == comps.year)
        #expect(month.dateComponents.month == comps.month)
    }
    
    @Test
    func testMonthSymbolsAndFormatted() throws {
        // Use a mid-month reference date.
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-15T12:00:00Z"))
        let month = try testCalendar.month(containing: refDate)
        
        let symbol = try month.monthSymbol(locale: testCalendar.locale ?? .current,
                                           usage: .standalone,
                                           style: .full)
        #expect(symbol == "January")
    }
    
    @Test
    func testMonthContainsDay() throws {
        // Use a reference date mid-month.
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-15T12:00:00Z"))
        let month = try testCalendar.month(containing: refDate)
        let day = try testCalendar.day(containing: refDate)
        
        // Verify that the month contains the day.
        #expect(month.contains(day))
        #expect(day.isContained(in: month))
    }
    
    @Test
    func testMonthDayMethods() throws {
        // Test the month methods for obtaining a specific day.
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-15T12:00:00Z"))
        let month = try testCalendar.month(containing: refDate)
        
        // Test day(dayOfMonth:).
        let day10 = try month.day(dayOfMonth: 10)
        let dayComp = testCalendar.component(.day, from: day10.startDate)
        #expect(dayComp == 10)
        
        #expect(throws: Calendar.Month.MonthError.invalidDayOfMonthIndex) {
            // First display row and first dayOfWeek is Dec 29, 2024 which falls outside the month
            try month.day(weekOfMonth: 0, dayOfWeek: 1)
        }
        
        let validDay = try month.day(weekOfMonth: 1, dayOfWeek: 2)
        #expect(month.contains(validDay))
            
        let dayOfWeek = testCalendar.component(.weekday, from: validDay.startDate)
        #expect(dayOfWeek == 2)
    }
    
    @Test
    func testMonthDayMethodsIgnoreFirstWeekdayForDisplayedGrid() throws {
        var calendar = testCalendar
        calendar.firstWeekday = 2
        
        let refDate = try #require(ISO8601DateFormatter().date(from: "2026-09-01T12:00:00Z"))
        let month = try calendar.month(containing: refDate)
        
        let sundayInThirdDisplayRow = try month.day(weekOfMonth: 2, dayOfWeek: 1)
        #expect(sundayInThirdDisplayRow.dayComponent == 13)
        
        let mondayInThirdDisplayRow = try month.day(weekOfMonth: 2, dayOfWeek: 2)
        #expect(mondayInThirdDisplayRow.dayComponent == 14)
    }
    
    @Test
    func testMonthsIntersectingRangeOfDates() throws {
        // Create a half‑open date range that spans several months.
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withFullDate]
        let start = try #require(formatter.date(from: "2025-01-15"))
        let end = try #require(formatter.date(from: "2025-04-15"))
        let range = start..<end
        
        let months = try testCalendar.months(intersecting: range)

        #expect(months.count == 4)
        
        for month in months {
            #expect(month.dateRange.overlaps(range))
        }
    }
    
    @Test
    func testClosedRangeOfMonthsDateRange() throws {
        let refDate = try #require(ISO8601DateFormatter().date(from: "2025-01-15T12:00:00Z"))
        let month1 = try testCalendar.month(containing: refDate)
        
        let nextMonthDate = try #require(testCalendar.date(byAdding: .month, value: 1, to: month1.startDate))
        let month2 = try testCalendar.month(containing: nextMonthDate)
        
        let months = month1...month2
        
        #expect(months.dateRange.lowerBound == month1.startDate)
        #expect(months.dateRange.upperBound == month2.endDate)
    }
    
    @Test
    func testCurrentMonth() throws {
        let currentMonth = try testCalendar.currentMonth()
        let compsCurrent = testCalendar.dateComponents([.year, .month], from: currentMonth.startDate)
        let compsExpected = testCalendar.dateComponents([.year, .month], from: testCalendar.startOfDay(for: .now))
        #expect(compsCurrent == compsExpected)
    }
}


@Suite
struct TimePeriodHelpersTest {
    
    
}
