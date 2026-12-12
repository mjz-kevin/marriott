//
//  PropertySectionFormatter.swift
//  MarriottSearch
//

import Common
import Foundation

enum PropertySectionFormatter {
    private static let calendarDayTimeZone: TimeZone = .gmt8

    static func sectionTitle(start: Date, end: Date) -> String {
        let startLocal = LocalDate(from: start, timeZone: calendarDayTimeZone)
        let endLocal = LocalDate(from: end, timeZone: calendarDayTimeZone)
        let currentYear = LocalDate(from: Date(), timeZone: calendarDayTimeZone).year
        let includeYear = startLocal.year != currentYear || endLocal.year != currentYear

        let startText = formatDateComponent(startLocal, includeYear: includeYear)
        let endText = formatDateComponent(endLocal, includeYear: includeYear)
        return String(localized: .groupBookingAvailableDatesSection(startText, endText))
    }

    private static func formatDateComponent(_ day: LocalDate, includeYear: Bool) -> String {
        let marriottDate: MarriottDate = .calendarDay(year: day.year, month: day.month, day: day.day)
        let profile: MarriottDateFormatProfile = includeYear ? .chineseYearMonthDay : .chineseMonthDay
        return (try? marriottDate.formatted(profile, timeZone: calendarDayTimeZone)) ?? ""
    }
}

extension GroupsReslinkEvent {
    var isBookable: Bool {
        guard isActive else { return false }
        guard let endDate else { return true }

        let calendar = Calendar(identifier: .gregorian)
        let today = calendar.startOfDay(for: Date())
        let eventEnd = calendar.startOfDay(for: endDate)
        return today < eventEnd
    }
}
