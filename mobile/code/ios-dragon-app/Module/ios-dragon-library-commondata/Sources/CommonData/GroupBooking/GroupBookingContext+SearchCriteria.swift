//
//  GroupBookingContext+SearchCriteria.swift
//  CommonData
//

import Foundation

extension GroupBookingContext {
    /// Seeds check-in/out and copies the stay window into `Dates.avaliableStart/End`.
    public func applyInitialDates(to searchCriteria: inout NewSearchCriteria) {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())
        let windowStart = availableStartDate.map { calendar.startOfDay(for: $0) }
        let windowEnd = availableEndDate.map { calendar.startOfDay(for: $0) }
        
        let nextDay: (Date) -> Date = { date in
            calendar.date(byAdding: .day, value: 1, to: date) ?? date
        }

        let checkIn: Date
        var checkOut: Date

        if let windowStart, let windowEnd {
            checkIn = {
                if today > windowEnd { return windowEnd }
                if today > windowStart { return today }
                return windowStart
            }()
            checkOut = {
                if today >= windowEnd {
                    return nextDay(windowEnd)
                }
                return windowStart == windowEnd ? nextDay(windowEnd) : windowEnd
            }()
        } else if let windowStart {
            checkIn = today < windowStart ? windowStart : today
            checkOut = nextDay(checkIn)
        } else {
            checkIn = today
            checkOut = nextDay(today)
        }

        if checkOut <= checkIn {
            checkOut = nextDay(checkIn)
        }

        searchCriteria.dates.checkIn = checkIn
        searchCriteria.dates.checkOut = checkOut
        searchCriteria.dates = searchCriteria.dates.applyingGroupBookingRestrictions(self, calendar: calendar)
        searchCriteria.roomsAndGuests = NewSearchCriteria.RoomsAndGuests(
            roomsCount: 1,
            adultsCount: 1
        )
        if let currencyCode, !currencyCode.isEmpty {
            searchCriteria.currency = currencyCode
        }
    }

    /// Default RLM dates for legacy `SearchCriteria` (Booking module).
    public func makeInitialLegacySearchCriteria() -> SearchCriteria {
        var newCriteria = NewSearchCriteria.default
        applyInitialDates(to: &newCriteria)
        return newCriteria.asLegacySearchCriteria
    }
}

extension NewSearchCriteria.Dates {
    public func applyingGroupBookingRestrictions(
        _ context: GroupBookingContext,
        calendar: Calendar = .current
    ) -> Self {
        var dates = self
        dates.isFlexible = false
        dates.avaliableStart = context.availableStartDate.map { calendar.startOfDay(for: $0) }
        dates.avaliableEnd = context.availableEndDate.map { calendar.startOfDay(for: $0) }
        return dates
    }

    public func earliestGroupBookingSelectableDate(
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> Date {
        let today = calendar.startOfDay(for: currentDate)
        return max(today, avaliableStart.map { calendar.startOfDay(for: $0) } ?? today)
    }

    public func hasGroupBookingSelectableDates(
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> Bool {
        guard let avaliableEnd else { return true }
        return earliestGroupBookingSelectableDate(currentDate: currentDate, calendar: calendar)
            <= calendar.startOfDay(for: avaliableEnd)
    }

    public func isGroupBookingDateSelectable(
        _ date: Date,
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> Bool {
        let day = calendar.startOfDay(for: date)
        return day >= earliestGroupBookingSelectableDate(currentDate: currentDate, calendar: calendar)
            && (avaliableEnd.map { day <= calendar.startOfDay(for: $0) } ?? true)
    }

    public func shouldReportUnavailableGroupBookingCheckOut(
        checkInDate: Date,
        attemptedCheckOutDate: Date,
        calendar: Calendar = .current
    ) -> Bool {
        guard let avaliableEnd else { return false }
        let endDate = calendar.startOfDay(for: avaliableEnd)
        return calendar.startOfDay(for: checkInDate) == endDate
            && calendar.startOfDay(for: attemptedCheckOutDate) > endDate
    }

    public func groupBookingUnavailableDatesMessage(
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> String {
        guard let avaliableStart, let avaliableEnd else {
            return String(localized: .groupBookingDateValidationOutOfWindow)
        }

        let currentYear = calendar.component(.year, from: currentDate)
        let includeYear = calendar.component(.year, from: avaliableStart) != currentYear
            || calendar.component(.year, from: avaliableEnd) != currentYear
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "zh_CN")
        formatter.calendar = calendar
        formatter.timeZone = calendar.timeZone
        formatter.dateFormat = includeYear ? "yyyy年M月d日" : "M月d日"

        let startText = formatter.string(from: avaliableStart)
        let endText = formatter.string(from: avaliableEnd)
        return String(localized: .groupBookingDateValidationRange(startText, endText))
    }

    public func validateGroupBookingStayDates(
        checkInDate: Date,
        checkOutDate: Date,
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> String? {
        let arrival = calendar.startOfDay(for: checkInDate)
        let departure = calendar.startOfDay(for: checkOutDate)
        guard departure > arrival,
              isGroupBookingDateSelectable(arrival, currentDate: currentDate, calendar: calendar),
              isGroupBookingDateSelectable(departure, currentDate: currentDate, calendar: calendar) else {
            return groupBookingUnavailableDatesMessage(currentDate: currentDate, calendar: calendar)
        }
        return nil
    }

    /// Calendar editing is disabled after the end date.
    public var isGroupBookingCalendarSelectionLocked: Bool {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())
        guard let windowEnd = avaliableEnd.map({ calendar.startOfDay(for: $0) }) else { return false }
        return today >= windowEnd
    }

    public var groupBookingCalendarSelectionBlockedMessage: String? {
        isGroupBookingCalendarSelectionLocked ? String(localized: .groupBookingDateValidationOutOfWindow) : nil
    }

    /// Validates selected stay dates against `avaliableStart` / `avaliableEnd` when set.
    public func validateStayDates(
        checkInDate: Date,
        checkOutDate: Date,
        currentDate: Date = Date(),
        calendar: Calendar = .current
    ) -> String? {
        guard avaliableStart != nil || avaliableEnd != nil else { return nil }
        return validateGroupBookingStayDates(
            checkInDate: checkInDate,
            checkOutDate: checkOutDate,
            currentDate: currentDate,
            calendar: calendar
        )
    }
}
