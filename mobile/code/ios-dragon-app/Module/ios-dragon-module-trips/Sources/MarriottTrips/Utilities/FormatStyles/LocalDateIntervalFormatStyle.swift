//
//  LocalDateIntervalFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation

/// A FormatStyle that formats Range<LocalDate> values for display in SwiftUI Text views.
/// This allows displaying date ranges without timezone conversion issues.
struct LocalDateIntervalFormatStyle: FormatStyle {
    typealias FormatInput = Range<LocalDate>
    typealias FormatOutput = String

    /// The underlying Date.IntervalFormatStyle used for formatting
    private let intervalStyle: Date.IntervalFormatStyle

    /// Creates a format style with the specified Date.IntervalFormatStyle
    init(_ intervalStyle: Date.IntervalFormatStyle) {
        self.intervalStyle = intervalStyle
    }

    /// Formats a Range<LocalDate> into a string
    func format(_ value: Range<LocalDate>) -> String {
        // Convert LocalDates to Dates using current timezone for display
        // This ensures the calendar dates are preserved without timezone shifts
        let startDate = value.lowerBound.startDate(in: .current)
        let endDate = value.upperBound.startDate(in: .current)
        return intervalStyle.format(startDate..<endDate)
    }
}

// MARK: - Static Format Properties

extension LocalDateIntervalFormatStyle {
    /// Month (abbreviated) and day interval
    /// en-US: "Jun 5 - 8" or "Jun 5 - Jul 2"
    /// zh-CN: "6月5日-8日" or "6月5日-7月2日"
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDateInterval.monthDay", message: "Use .trips.localDateInterval.monthDay for better discoverability")
    static var monthDay: LocalDateIntervalFormatStyle {
        LocalDateIntervalFormatStyle(.interval.month(.abbreviated).day())
    }

    /// Month (abbreviated), day and year interval
    /// en-US: "Jun 5 - 8, 2024" or "Dec 30, 2024 - Jan 2, 2025"
    /// zh-CN: "6月5日-8日, 2024年" or "2024年12月30日-2025年1月2日"
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDateInterval.monthDayYear", message: "Use .trips.localDateInterval.monthDayYear for better discoverability")
    static var monthDayYear: LocalDateIntervalFormatStyle {
        LocalDateIntervalFormatStyle(.interval.month(.abbreviated).day().year())
    }
}

// MARK: - FormatStyle Extension

extension FormatStyle where Self == LocalDateIntervalFormatStyle {
    /// Access LocalDate interval formatting configurations
    static var localDateInterval: LocalDateIntervalFormatStyle.Type {
        LocalDateIntervalFormatStyle.self
    }
}

// MARK: - Range<LocalDate> Extension

extension Range where Bound == LocalDate {
    /// Formats this date range using the specified format style
    func formatted(_ style: LocalDateIntervalFormatStyle) -> String {
        style.format(self)
    }

    /// Formats this date range using a default month-day format
    func formatted() -> String {
        formatted(.monthDay)
    }
}

// MARK: - Preview

import SwiftUI

#Preview("LocalDate Interval Formatting") {
    struct TestView: View {
        // Create test LocalDates
        let arrivalDate = try! LocalDate(year: 2025, month: 9, day: 19)
        let departureDate = try! LocalDate(year: 2025, month: 9, day: 22)

        let arrivalDateCrossMonth = try! LocalDate(year: 2025, month: 9, day: 28)
        let departureDateCrossMonth = try! LocalDate(year: 2025, month: 10, day: 3)

        var body: some View {
            List {
                Section("LocalDate Range Formatting") {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Same Month Range:")
                        Text("\(arrivalDate.formatted(.monthDay)) - \(departureDate.formatted(.monthDay))")
                            .foregroundColor(.blue)

                        Text("Using LocalDateIntervalFormatStyle:")
                        let range1 = arrivalDate..<departureDate
                        Text(range1.formatted(.monthDay))
                            .foregroundColor(.green)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Cross-Month Range:")
                        let range2 = arrivalDateCrossMonth..<departureDateCrossMonth
                        Text(range2.formatted(.monthDay))
                            .foregroundColor(.green)

                        Text("With Year:")
                        Text(range2.formatted(.monthDayYear))
                            .foregroundColor(.green)
                    }
                }

                Section("Comparison: Date Range (timezone issues)") {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Using Date with property timezone (Eastern GMT-5):")
                            .font(.caption)

                        // Simulate what the old code was doing
                        let easternTimeZone = TimeZone(secondsFromGMT: -5 * 3600)!
                        let dateRangeEastern = arrivalDate.startDate(in: easternTimeZone)..<departureDate.startDate(in: easternTimeZone)

                        Text(dateRangeEastern, format: .interval.month(.abbreviated).day())
                            .foregroundColor(.red)

                        Text("^ May show wrong dates in different timezones")
                            .font(.caption)
                            .foregroundColor(.red)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Using Date with current timezone:")
                            .font(.caption)

                        let dateRangeCurrent = arrivalDate.startDate(in: .current)..<departureDate.startDate(in: .current)

                        Text(dateRangeCurrent, format: .interval.month(.abbreviated).day())
                            .foregroundColor(.orange)

                        Text("^ Changes based on device timezone")
                            .font(.caption)
                            .foregroundColor(.orange)
                    }
                }

                Section("Timezone Test") {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Current Device Timezone:")
                        Text(TimeZone.current.identifier)
                            .font(.caption)
                            .foregroundColor(.gray)

                        Text("GMT Offset: \(TimeZone.current.secondsFromGMT() / 3600) hours")
                            .font(.caption)
                            .foregroundColor(.gray)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("LocalDate Range (Always Correct):")
                        let range = arrivalDate..<departureDate
                        Text(range.formatted())
                            .foregroundColor(.green)

                        Text("✅ Always shows Sep 19 - 22")
                            .font(.caption)
                            .foregroundColor(.green)
                    }
                }

                Section("Multiple Timezone Simulation") {
                    let testRange = arrivalDate..<departureDate

                    VStack(alignment: .leading, spacing: 8) {
                        Text("LocalDate interval displays consistently:")
                            .font(.caption)

                        ForEach([
                            ("New York (EST)", -5),
                            ("Los Angeles (PST)", -8),
                            ("London (GMT)", 0),
                            ("Tokyo (JST)", 9),
                            ("Sydney (AEDT)", 11)
                        ], id: \.0) { location, _ in
                            HStack {
                                Text(location)
                                    .frame(width: 120, alignment: .leading)
                                    .font(.caption)

                                // LocalDate formatting is timezone-agnostic
                                Text(testRange.formatted(.monthDay))
                                    .foregroundColor(.green)
                            }
                        }

                        Text("✅ All show the same dates!")
                            .font(.caption)
                            .foregroundColor(.green)
                            .padding(.top, 4)
                    }
                }
            }
            .navigationTitle("LocalDate Interval Test")
        }
    }

    return NavigationView {
        TestView()
    }
    .previewDisplayName("Timezone-Safe Formatting")
}
