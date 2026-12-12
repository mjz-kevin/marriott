//
//  LocalDate.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/1/25.
//

import Common
import Foundation

typealias LocalDate = Common.LocalDate

extension LocalDate {

    /// Trips `FormatStyle` formatting (see `LocalDateFormatStyle`).
    func formatted(_ formatStyle: LocalDateFormatStyle) -> String {
        formatStyle.format(self)
    }

    /// Encodes using a `Date` format style at GMT midnight for the calendar components.
    func encode<F: FormatStyle>(using formatStyle: F) -> String where F.FormatInput == Date, F.FormatOutput == String {
        let date = startDate(in: .gmt)
        return formatStyle.format(date)
    }
}
