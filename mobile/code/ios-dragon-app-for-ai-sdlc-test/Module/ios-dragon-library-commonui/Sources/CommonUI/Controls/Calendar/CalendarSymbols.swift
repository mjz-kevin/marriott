//
//  CalendarSymbols.swift
//  CommonUI
//
//  Created by Paul Kim on 3/6/25.
//

import Foundation

extension Calendar {
    
    /// An index representing a day of the week. This is 1-based, typically with 1 meaning Sunday
    /// in Gregorian calendars, but can vary based on the calendar's `firstWeekday` setting.
    /// For example, in the Gregorian calendar, this value ranges from 1 to 7.
    public typealias DayOfWeekIndex = Int
    
    /// An index representing a week position within a month. Can be 0-based or 1-based
    /// depending on the calendar's configuration and the position of the first day of the month.
    /// For example, in the Gregorian calendar, this value could range from 0 to 5.
    public typealias WeekOfMonthIndex = Int
    
    /// An index representing a day position within a month. This is usually 1-based.
    /// For example, in the Gregorian calendar, this value could range from 1 to 31.
    public typealias DayOfMonthIndex = Int
    
    /// Errors that can occur when working with calendar symbols.
    public enum CalendarSymbolError: Error {
        /// The provided day of week index is invalid for this calendar
        case invalidDayOfWeekIndex
        /// The provided week of month index is invalid for this calendar
        case invalidWeekOfMonthIndex
        /// The provided day of month index is invalid for this calendar
        case invalidDayOfMonthIndex
        /// The provided month index is invalid for this calendar
        case invalidMonthIndex
    }
    
    /// Defines the style to use when formatting calendar symbols.
    enum SymbolStyle {
        /// The full name of the symbol (e.g., "January", "Monday").
        case full
        /// A shortened version of the symbol (e.g., "Jan", "Mon").
        case short
        /// A very abbreviated version of the symbol (e.g., "J", "M").
        case veryShort
    }
    
    /// Defines the usage context for calendar symbols.
    enum SymbolUsage {
        /// Symbols to be used standalone, such as in calendar headers.
        case standalone
        /// Symbols to be used in context, such as within a sentence or phrase.
        case contextual
    }
    
    /// Returns localized day of week symbols for this calendar.
    ///
    /// - Parameters:
    ///   - locale: The locale to use for localization. Defaults to the user's current locale.
    ///   - usage: Whether the symbols should be standalone or contextual. Defaults to standalone.
    ///   - style: The style of the symbols (full, short, or very short). Defaults to `.full`.
    /// - Returns: An array of localized day of week symbols.
    func daysOfWeekSymbols(
        locale: Locale = .current,
        usage: SymbolUsage = .standalone,
        style: SymbolStyle = .full
    ) -> [String] {
        let formatter = DateFormatter()
        formatter.calendar = self
        formatter.locale = locale

        switch (usage, style) {
        case (.standalone, .full):
            return formatter.standaloneWeekdaySymbols
        case (.standalone, .short):
            return formatter.shortStandaloneWeekdaySymbols
        case (.standalone, .veryShort):
            return formatter.veryShortStandaloneWeekdaySymbols
        case (.contextual, .full):
            return formatter.weekdaySymbols
        case (.contextual, .short):
            return formatter.shortWeekdaySymbols
        case (.contextual, .veryShort):
            return formatter.veryShortWeekdaySymbols
        }
    }
    
    /// Returns localized month symbols for this calendar.
    ///
    /// - Parameters:
    ///   - locale: The locale to use for localization. Defaults to the user's current locale.
    ///   - usage: Whether the symbols should be standalone or contextual. Defaults to standalone.
    ///   - style: The style of the symbols (full, short, or very short). Defaults to `.full`.
    /// - Returns: An array of localized month symbols.
    func monthSymbols(
        locale: Locale = .current,
        usage: SymbolUsage = .standalone,
        style: SymbolStyle = .full
    ) -> [String] {
        let formatter = DateFormatter()
        formatter.calendar = self
        formatter.locale = locale
        
        switch (usage, style) {
        case (.standalone, .full):
            return formatter.standaloneMonthSymbols
        case (.standalone, .short):
            return formatter.shortStandaloneMonthSymbols
        case (.standalone, .veryShort):
            return formatter.veryShortStandaloneMonthSymbols
        case (.contextual, .full):
            return formatter.monthSymbols
        case (.contextual, .short):
            return formatter.shortMonthSymbols
        case (.contextual, .veryShort):
            return formatter.veryShortMonthSymbols
        }
    }
    
    /// Returns a localized symbol for the specified day of the week.
    ///
    /// - Parameters:
    ///   - index: The day of week index.
    ///   - locale: The locale to use for localization. Defaults to the user's current locale.
    ///   - usage: Whether the symbol should be standalone or contextual. Defaults to standalone.
    ///   - style: The style of the symbol (full, short, or very short). Defaults to `.full`.
    /// - Returns: A localized day of week symbol.
    /// - Throws: `CalendarSymbolError.invalidDayOfWeekIndex` if the index is out of range.
    func dayOfWeekSymbol(
        for index: DayOfWeekIndex,
        locale: Locale = .current,
        usage: SymbolUsage = .standalone,
        style: SymbolStyle = .full
    ) throws -> String {
        let symbols = daysOfWeekSymbols(locale: locale, usage: usage, style: style)
        guard index >= 1 && index <= symbols.count else {
            throw CalendarSymbolError.invalidDayOfWeekIndex
        }
        return symbols[index - 1]
    }
    
    /// Returns a localized symbol for the specified month.
    ///
    /// - Parameters:
    ///   - index: The month index (1-based, with 1 meaning January in Gregorian calendars).
    ///   - locale: The locale to use for localization. Defaults to the user's current locale.
    ///   - usage: Whether the symbol should be standalone or contextual. Defaults to standalone.
    ///   - style: The style of the symbol (full, short, or very short). Defaults to `.full`.
    /// - Returns: A localized month symbol.
    /// - Throws: `CalendarSymbolError.invalidMonthIndex` if the index is out of range.
    func monthSymbol(
        for index: Int,
        locale: Locale = .current,
        usage: SymbolUsage = .standalone,
        style: SymbolStyle = .full
    ) throws -> String {
        let symbols = monthSymbols(locale: locale, usage: usage, style: style)
        guard index >= 1 && index <= symbols.count else {
            throw CalendarSymbolError.invalidMonthIndex
        }
        return symbols[index - 1]
    }

//    var allWeekdays: [Int] {
//        guard let rangeOfWeekdays = maximumRange(of: .weekday) else {
//            return []
//        }
//        return Array(rangeOfWeekdays)
//    }
   
//    var maximumRangeOfWeekdays: Range<Int> {
//        guard let rangeOfWeekdays = maximumRange(of: .weekday) else {
//            return 0..<0
//        }
//        return rangeOfWeekdays
//    }
    
}
