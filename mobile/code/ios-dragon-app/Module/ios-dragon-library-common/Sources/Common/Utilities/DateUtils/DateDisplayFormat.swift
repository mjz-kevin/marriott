//
//  DateDisplayFormat.swift
//  Common
//
//  Created by czhan767 on 2026/9/9.
//

import Foundation

// MARK: - UI display (`Date.FormatStyle` presets)

/// Implementation detail behind ``MarriottDate/formatted(_:)`` — not part of the public API.
enum DateDisplayFormat {}

extension DateDisplayFormat {

    static var monthDayNumeric: Date.FormatStyle { .dateTime.month().day() }

    static var monthDayAbbreviated: Date.FormatStyle { .dateTime.month(.abbreviated).day() }

    static var yearMonth: Date.FormatStyle { .dateTime.year().month() }

    static var yearMonthDayAbbreviated: Date.FormatStyle {
        .dateTime.year().month(.abbreviated).day()
    }

    static var monthWideYear: Date.FormatStyle { .dateTime.month(.wide).year() }

    static var longDate: Date.FormatStyle {
        Date.FormatStyle(date: .long, time: .omitted)
    }

    static var shortDate: Date.FormatStyle {
        Date.FormatStyle(date: .abbreviated, time: .omitted)
    }

    static var stayIntervalMonthDay: Date.IntervalFormatStyle {
        .interval.month(.abbreviated).day()
    }

    /// Locale-sensitive UI presets from ``LocalDate`` components (timezone-independent calendar day).
    static func formatLocaleCalendarDay(
        _ profile: MarriottDateFormatProfile,
        day: LocalDate,
        locale: Locale = Locale(identifier: DateFormatter.chinaLocale)
    ) -> String {
        switch profile {
        case .monthDayNumeric:
            return formatLocalDate(day, mode: .template("Md"), locale: locale)
        case .yearMonth:
            return formatLocalDate(day, mode: .template("yM"), locale: locale)
        case .yearMonthDayAbbreviated:
            return formatLocalDate(day, mode: .template("yMMMd"), locale: locale)
        case .monthWideYear:
            return formatLocalDate(day, mode: .template("MMMM y"), locale: locale)
        case .longDate:
            return formatLocalDate(day, mode: .dateStyle(.long), locale: locale)
        case .shortDate:
            return formatLocalDate(day, mode: .dateStyle(.short), locale: locale)
        default:
            return ""
        }
    }
}

// MARK: - LocalDate fixed patterns

extension DateDisplayFormat {

    /// Fixed `M月d日` — timezone-independent calendar day display.
    static var chineseMonthDay: ChineseMonthDay { ChineseMonthDay() }

    /// Fixed `M月d日，EEEE`.
    static var chineseMonthDayWeekday: ChineseMonthDayWeekday { ChineseMonthDayWeekday() }

    /// Fixed `yyyy年M月d日`.
    static var chineseYearMonthDay: ChineseYearMonthDay { ChineseYearMonthDay() }

    struct ChineseMonthDay: FormatStyle {
        var locale: Locale = Locale(identifier: DateFormatter.chinaLocale)

        func format(_ value: LocalDate) -> String {
            formatLocalDate(value, mode: .fixedPattern("M月d日"), locale: locale)
        }

        func locale(_ locale: Locale) -> Self {
            var copy = self
            copy.locale = locale
            return copy
        }
    }

    struct ChineseMonthDayWeekday: FormatStyle {
        var locale: Locale = Locale(identifier: DateFormatter.chinaLocale)

        func format(_ value: LocalDate) -> String {
            formatLocalDate(value, mode: .fixedPattern("M月d日，EEEE"), locale: locale)
        }

        func locale(_ locale: Locale) -> Self {
            var copy = self
            copy.locale = locale
            return copy
        }
    }

    struct ChineseYearMonthDay: FormatStyle {
        var locale: Locale = Locale(identifier: DateFormatter.chinaLocale)

        func format(_ value: LocalDate) -> String {
            formatLocalDate(value, mode: .fixedPattern("yyyy年M月d日"), locale: locale)
        }

        func locale(_ locale: Locale) -> Self {
            var copy = self
            copy.locale = locale
            return copy
        }
    }
}

// MARK: - LocalDate display helper

private enum LocalDateFormatMode {
    case fixedPattern(String)
    case template(String)
    case dateStyle(DateFormatter.Style)
}

private func gmtAnchorDate(for localDate: LocalDate) -> Date {
    var components = DateComponents()
    components.year = localDate.year
    components.month = localDate.month
    components.day = localDate.day
    components.timeZone = .gmt
    return Calendar.shared.gregorianGMT.date(from: components)!
}

private func formatLocalDate(
    _ localDate: LocalDate,
    mode: LocalDateFormatMode,
    locale: Locale
) -> String {
    let formatter = DateFormatter()
    formatter.timeZone = .gmt
    formatter.locale = locale
    switch mode {
    case .fixedPattern(let pattern):
        formatter.dateFormat = pattern
    case .template(let template):
        formatter.setLocalizedDateFormatFromTemplate(template)
    case .dateStyle(let style):
        formatter.dateStyle = style
        formatter.timeStyle = .none
    }
    return formatter.string(from: gmtAnchorDate(for: localDate))
}
