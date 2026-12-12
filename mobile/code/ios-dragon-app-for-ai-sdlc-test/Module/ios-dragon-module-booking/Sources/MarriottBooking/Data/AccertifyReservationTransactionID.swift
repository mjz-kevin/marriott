//
//  AccertifyReservationTransactionID.swift
//  MarriottBooking
//

import Common
import Foundation

/// Accertify Transaction ID for reservation-related payment tracking.
///
/// Matches Android `getAccertifyTransactionIDForReservation` and iOS-global
/// `MRTMaglevPaymentsAgent.maglevTransactionIDWithPropertyID`.
///
/// Format: `{timestamp}_{propertyID}_{yyyyMMdd}-{revisionIndex}`
/// Example: `2025-08-19T15:06:31Z_LAXBW_20250819-00`
enum AccertifyReservationTransactionID {
    static func make(
        accertifyTransactionId: String? = nil,
        propertyId: String,
        startDate: Date,
        orderRevisionNumber: Int = 0,
        now: Date = Date()
    ) -> String {
        if let existing = accertifyTransactionId?.nilIfEmpty() {
            return existing
        }

        let timestamp = bookingTimestamp(now)
        let stayStartDate = stayStartDateString(from: startDate)
        let revisionIndex = String(format: "%02d", orderRevisionNumber)
        return "\(timestamp)_\(propertyId.uppercased())_\(stayStartDate)-\(revisionIndex)"
    }

    private static let stayStartDateFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.calendar = Calendar.current
        formatter.timeZone = TimeZone.current
        formatter.dateFormat = "yyyyMMdd"
        return formatter
    }()

    private static func stayStartDateString(from date: Date) -> String {
        stayStartDateFormatter.string(from: date)
    }

    /// Matches ios-global `mrt_ISO8601DateTimeFormatter` (UTC, no fractional seconds).
    private static func bookingTimestamp(_ date: Date) -> String {
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime]
        formatter.timeZone = TimeZone(secondsFromGMT: 0)
        return formatter.string(from: date)
    }
}
