//
//  TripsFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation

/// Unified namespace for all format styles used in the Trips module.
/// This provides a single, discoverable location for all date/time formatting needs.
enum TripsFormatStyle {

    // MARK: - LocalDate Formats

    /// Format styles for LocalDate values and intervals
    enum LocalDate {
        /// "MMM d" (e.g., "Jun 5")
        static var monthDay: LocalDateFormatStyle {
            LocalDateFormatStyle(for: .dateFormat.date.monthDay)
        }

        /// "MMM d, yyyy" (e.g., "Jun 5, 2024")
        static var monthDayYear: LocalDateFormatStyle {
            LocalDateFormatStyle(for: .dateFormat.date.monthDayYear)
        }

        /// "MMM dd, yyyy" (e.g., "Jun 05, 2024")
        static var monthDayYearPadded: LocalDateFormatStyle {
            LocalDateFormatStyle(for: .dateFormat.date.monthDayYearPadded)
        }

        /// "EEE MMM d" (e.g., "Mon Jun 5")
        static var weekdayMonthDay: LocalDateFormatStyle {
            LocalDateFormatStyle(for: .dateFormat.date.weekdayMonthDay)
        }

        // MARK: - LocalDate Interval Formats

        /// Format styles for Range<LocalDate> values
        enum Interval {
            /// Month (abbreviated) and day interval
            /// en-US: "Jun 5 - 8" or "Jun 5 - Jul 2"
            /// zh-CN: "6月5日-8日" or "6月5日-7月2日"
            static var monthDay: LocalDateIntervalFormatStyle {
                LocalDateIntervalFormatStyle(.interval.month(.abbreviated).day())
            }

            /// Month (abbreviated), day and year interval
            /// en-US: "Jun 5 - 8, 2024" or "Dec 30, 2024 - Jan 2, 2025"
            /// zh-CN: "6月5日-8日, 2024年" or "2024年12月30日-2025年1月2日"
            static var monthDayYear: LocalDateIntervalFormatStyle {
                LocalDateIntervalFormatStyle(.interval.month(.abbreviated).day().year())
            }
        }

        static var interval: Interval.Type { Interval.self }
    }

    // MARK: - LocalTime Formats

    /// Format styles for LocalTime values
    enum LocalTime {
        /// Locale-adaptive hour and minute format
        /// en-US: "3:00 PM" or "15:00"
        /// zh-CN: "下午3:00" or "15:00"
        static var hourMinute: LocalTimeFormatStyle {
            LocalTimeFormatStyle(for: .dateFormat.time.hourMinute)
        }
    }

    // MARK: - Date Formats

    /// Format styles for Foundation.Date values and all related formats
    enum Date {
        /// Abbreviated month and day
        /// en-US: "Jun 5"
        /// zh-CN: "6月5日"
        static var monthDay: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day()
        }

        /// Abbreviated month, day, and year
        /// en-US: "Jun 5, 2024"
        /// zh-CN: "2024年6月5日"
        static var monthDayYear: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day().year()
        }

        /// Abbreviated month, zero-padded day, and year
        /// en-US: "Jun 05, 2024"
        /// zh-CN: "2024年6月05日"
        static var monthDayYearPadded: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day(.twoDigits).year()
        }

        /// Abbreviated weekday, month, and day
        /// en-US: "Thu, Dec 12"
        /// zh-CN: "12月12日 周四"
        static var weekdayMonthDay: Foundation.Date.FormatStyle {
            .dateTime.weekday(.abbreviated).month(.abbreviated).day()
        }

        // MARK: - Time Formats

        /// Format styles for time portions of Foundation.Date values
        enum Time {
            /// Locale-adaptive hour and minute format
            /// en-US: "3:00 PM" or "15:00"
            /// zh-CN: "下午3:00" or "15:00"
            static var hourMinute: Foundation.Date.FormatStyle {
                .dateTime.hour(.defaultDigits(amPM: .abbreviated)).minute()
            }
        }

        // MARK: - DateTime Formats

        /// Format styles for combined date and time
        enum DateTime {
            /// "MMM d, h:mm a" (e.g., "Jun 5, 3:00 PM")
            static var monthDayTime: Foundation.Date.FormatStyle {
                .dateTime.month(.abbreviated).day().hour(.defaultDigits(amPM: .abbreviated)).minute()
            }
        }

        // MARK: - Interval Formats

        /// Format styles for Foundation.Date intervals
        enum Interval {
            /// Month (abbreviated) and day interval
            /// en-US: "Jun 5 - 8" or "Jun 5 - Jul 2"
            /// zh-CN: "6月5日-8日" or "6月5日-7月2日"
            static var monthDay: Foundation.Date.IntervalFormatStyle {
                .interval.month(.abbreviated).day()
            }

            /// Month (abbreviated), day and year interval
            /// en-US: "Jun 5 - 8, 2024" or "Dec 30, 2024 - Jan 2, 2025"
            /// zh-CN: "6月5日-8日, 2024年" or "2024年12月30日-2025年1月2日"
            static var monthDayYear: Foundation.Date.IntervalFormatStyle {
                .interval.month(.abbreviated).day().year()
            }
        }

        // MARK: - Relative Formats

        /// Format styles for relative dates
        enum Relative {
            /// Relative date format with named style
            /// en-US: "yesterday", "tomorrow", "now"
            /// zh-CN: "昨天", "明天", "现在"
            static var named: Foundation.Date.RelativeFormatStyle {
                .relative(presentation: .named)
            }

            /// Relative date format with numeric style
            /// en-US: "2 days ago", "in 3 hours"
            /// zh-CN: "2天前", "3小时后"
            static var numeric: Foundation.Date.RelativeFormatStyle {
                .relative(presentation: .numeric)
            }
        }

        static var time: Time.Type { Time.self }
        static var dateTime: DateTime.Type { DateTime.self }
        static var interval: Interval.Type { Interval.self }
        static var relative: Relative.Type { Relative.self }
    }

    // MARK: - MonetaryAmount Formats

    /// Format styles for MonetaryAmount values
//    enum MonetaryAmount {
//        /// Standard format with minor units (e.g., "$1,234.56")
//        static var standard: MonetaryAmountFormatStyle {
//            .monetaryAmount.presentation(.narrow)
//        }
//
//        /// Major units only, no fractional part (e.g., "$1,234")
//        static var majorUnits: MonetaryAmountFormatStyle {
//            .monetaryAmount.precision(.fractionLength(0))
//        }
//
//        /// Abbreviated for large amounts (e.g., "$1.2K", "$1.2M")
//        static var abbreviated: MonetaryAmountFormatStyle {
//            .monetaryAmount.notation(.compactName)
//        }
//
//        /// With ISO currency code (e.g., "USD 1,234.56")
//        static var isoCode: MonetaryAmountFormatStyle {
//            .monetaryAmount.presentation(.isoCode)
//        }
//
//        /// No thousands separator (e.g., "$1234.56")
//        static var ungrouped: MonetaryAmountFormatStyle {
//            .monetaryAmount.grouping(.never)
//        }
//
//        /// Major units with no separator (e.g., "$1234")
//        static var ungroupedMajor: MonetaryAmountFormatStyle {
//            .monetaryAmount.grouping(.never).rounded(increment: 100)
//        }
//
//        /// Rounded to specific minor unit increment
//        /// - Parameter minorUnits: The increment in minor units (e.g., 100 for dollars, 500 for $5)
//        static func rounded(to minorUnits: Int) -> MonetaryAmountFormatStyle {
//            MonetaryAmountFormatStyle().rounded(increment: minorUnits)
//        }
//    }

    // MARK: - Type Accessors

    static var localDate: LocalDate.Type { LocalDate.self }
    static var localTime: LocalTime.Type { LocalTime.self }
    static var date: Date.Type { Date.self }
//    static var monetaryAmount: MonetaryAmount.Type { MonetaryAmount.self }
}

extension FormatStyle where Self == LocalDateFormatStyle {
     static var trips: TripsFormatStyle.Type { TripsFormatStyle.self }
 }

 extension FormatStyle where Self == LocalTimeFormatStyle {
     static var trips: TripsFormatStyle.Type { TripsFormatStyle.self }
 }

// MARK: - FormatStyle Extensions

// Provide access to trips format styles for each specific FormatStyle type
extension FormatStyle where Self == LocalDateFormatStyle {
    static var localDate: TripsFormatStyle.LocalDate.Type { TripsFormatStyle.LocalDate.self }
}

extension FormatStyle where Self == LocalTimeFormatStyle {
    static var localTime: TripsFormatStyle.LocalTime.Type { TripsFormatStyle.LocalTime.self }
}

extension FormatStyle where Self == Date.FormatStyle {
    static var date: TripsFormatStyle.Date.Type { TripsFormatStyle.Date.self }
}



// MARK: - SwiftUI Preview

import SwiftUI

#Preview("TripsFormatStyle Showcase") {
    struct TestView: View {
        let testLocalDate = try! LocalDate(year: 2025, month: 9, day: 19)
        let testLocalTime = try! LocalTime(hour: 15, minute: 30)
        let testDate = Foundation.Date()
        let testDateRange = Foundation.Date()..<Foundation.Date().addingTimeInterval(86400 * 3)
        let testLocalDateRange = try! LocalDate(year: 2025, month: 9, day: 19)..<LocalDate(year: 2025, month: 9, day: 22)

        let testAmount = MonetaryAmount(minorUnits: 123456, decimalPlaces: 2, currencyCode: "USD")
        let largeAmount = MonetaryAmount(minorUnits: 123456789, decimalPlaces: 2, currencyCode: "USD")

        var body: some View {
            List {
                Section("LocalDate Formats") {
                    Text(testLocalDate, format: .localDate.monthDay)
                    Text(testLocalDate, format: .localDate.monthDayYear)
                    Text(testLocalDate, format: .localDate.weekdayMonthDay)
                }

                Section("LocalTime Formats") {
                    Text(testLocalTime, format: .localTime.hourMinute)
                }

                Section("LocalDate Intervals") {
                    Text(testLocalDateRange, format: .localDate.interval.monthDay)
                    Text(testLocalDateRange, format: .localDate.interval.monthDayYear)
                }

                Section("Date Formats") {
                    Text(testDate, format: .date.monthDay)
                    Text(testDate, format: .date.weekdayMonthDay)
                }

                Section("Time Formats") {
                    Text(testDate, format: .date.time.hourMinute)
                }

                Section("DateTime Formats") {
                    Text(testDate, format: .date.dateTime.monthDayTime)
                }

                Section("Date Intervals") {
                    Text(testDateRange, format: .date.interval.monthDay)
                }

                Section("Relative Formats") {
                    Text(testDate.addingTimeInterval(-86400), format: .date.relative.named)
                    Text(testDate.addingTimeInterval(-86400 * 2), format: .date.relative.numeric)
                }

//                Section("MonetaryAmount Formats") {
//                    Text(testAmount, format: .monetaryAmount.standard)
//                    Text(testAmount, format: .monetaryAmount.majorUnits)
//                    Text(largeAmount, format: .monetaryAmount.abbreviated)
//                    Text(testAmount, format: .monetaryAmount.isoCode)
//                    Text(testAmount, format: .monetaryAmount.ungrouped)
//                    Text(testAmount, format: .monetaryAmount.ungroupedMajor)
//                    Text(testAmount, format: .monetaryAmount.rounded(to: 500))
//                }
            }
            .navigationTitle("Format Styles")
        }
    }

    return NavigationView {
        TestView()
            .previewLocale(Locale.current.identifier, showControl: true)
    }
}
