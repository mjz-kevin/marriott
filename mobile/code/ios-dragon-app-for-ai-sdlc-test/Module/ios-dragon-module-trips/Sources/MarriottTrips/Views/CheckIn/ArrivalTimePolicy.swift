//
//  ArrivalTimePolicy.swift
//  MarriottTrips
//

import Foundation

struct ArrivalTimePolicy {
    static let minuteInterval = 15
    static let fallbackCheckInTime = try! LocalTime(hour: 16, minute: 0)

    let arrivalDate: LocalDate
    let timeZone: TimeZone
    let propertyCheckInTime: LocalTime
    let now: Date

    init(
        arrivalDate: LocalDate,
        timeZone: TimeZone,
        propertyCheckInTime: LocalTime? = nil,
        now: Date
    ) {
        self.arrivalDate = arrivalDate
        self.timeZone = timeZone
        self.propertyCheckInTime = propertyCheckInTime ?? Self.fallbackCheckInTime
        self.now = now
    }

    private var calendar: Calendar {
        Calendar.gregorian(in: timeZone)
    }

    private var arrivalDayStart: Date {
        arrivalDate.startDate(in: timeZone)
    }

    var minimumDate: Date {
        let absoluteMinimum = date(onArrivalDayAtHour: 8)
        let noticeBoundary = date(for: propertyCheckInTime)

        let rawMinimum: Date
        if now < absoluteMinimum {
            rawMinimum = absoluteMinimum
        } else if now <= noticeBoundary {
            rawMinimum = calendar.date(byAdding: .hour, value: 1, to: now) ?? now
        } else {
            rawMinimum = calendar.date(byAdding: .minute, value: 30, to: now) ?? now
        }

        return min(roundUpToInterval(rawMinimum), maximumDate)
    }

    var maximumDate: Date {
        let nextDay = calendar.date(byAdding: .day, value: 1, to: arrivalDayStart) ?? arrivalDayStart
        return calendar.date(bySettingHour: 4, minute: 0, second: 0, of: nextDay) ?? nextDay
    }

    var range: ClosedRange<Date> {
        minimumDate...maximumDate
    }

    func defaultDate(
        estimatedArrivalTime: LocalTime?,
        propertyCheckInTime: LocalTime?
    ) -> Date {
        let candidate = date(
            for: estimatedArrivalTime ?? propertyCheckInTime ?? self.propertyCheckInTime
        )
        return clamp(candidate)
    }

    func date(for localTime: LocalTime) -> Date {
        let dayOffset = localTime.hour <= 4 ? 1 : 0
        let date = calendar.date(byAdding: .day, value: dayOffset, to: arrivalDayStart) ?? arrivalDayStart
        return calendar.date(
            bySettingHour: localTime.hour,
            minute: localTime.minute,
            second: localTime.second,
            of: date
        ) ?? date
    }

    func clamp(_ date: Date) -> Date {
        min(max(date, minimumDate), maximumDate)
    }

    /// Clamps to the valid range and clears sub-minute components for picker display and API submission.
    func normalizedSelection(from date: Date) -> Date {
        let clamped = clamp(date)
        return startOfMinute(for: clamped)
    }

    func localTime(from date: Date) -> LocalTime {
        LocalTime(from: normalizedSelection(from: date), timeZone: timeZone)
    }

    private func date(onArrivalDayAtHour hour: Int) -> Date {
        calendar.date(
            bySettingHour: hour,
            minute: 0,
            second: 0,
            of: arrivalDayStart
        ) ?? arrivalDayStart
    }

    private func roundUpToInterval(_ date: Date) -> Date {
        let components = calendar.dateComponents([.minute, .second, .nanosecond], from: date)
        let minute = components.minute ?? 0
        let hasSubminuteValue = (components.second ?? 0) > 0 || (components.nanosecond ?? 0) > 0
        let remainder = minute % Self.minuteInterval

        guard remainder != 0 || hasSubminuteValue else {
            return date
        }

        let minutesToAdd = remainder == 0
            ? Self.minuteInterval
            : Self.minuteInterval - remainder
        let rounded = calendar.date(byAdding: .minute, value: minutesToAdd, to: date) ?? date
        return startOfMinute(for: rounded)
    }

    private func startOfMinute(for date: Date) -> Date {
        let components = calendar.dateComponents(
            [.era, .year, .month, .day, .hour, .minute],
            from: date
        )
        return calendar.date(from: components) ?? date
    }
}
