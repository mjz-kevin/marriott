//
//  MarriottDate.swift
//  Common
//
//  Unified date entry point — semantic value type + parse/format profiles.
//  Confluence: https://marriottcloud.atlassian.net/wiki/x/zYLa_Q
//

import Foundation

// MARK: - Value

/// A date value with explicit semantics (calendar day, absolute instant, or wall-clock in a fixed time zone).
///
/// - Parse: `init(wire:as:)`
/// - Format: `formatted(_:)` + `MarriottDateFormatProfile` (UI presets or `.custom(DateFormat)` wire)
/// - Persistence: store `String` (e.g. `try formatted(.custom(.medium(.hyphen)))`; wire uses `.gmt8` when `timeZone` is omitted); do not persist this type on `@Model`
public enum MarriottDate: Sendable, Hashable {

    /// Calendar date only — no time of day (stay dates, `yyyy-MM-dd`, `openingDate`, etc.).
    case calendarDay(year: Int, month: Int, day: Int)

    /// Absolute instant (ISO with offset, `Date`, etc.).
    case instant(Date)

    /// Wall-clock date/time in a fixed zone (timezone-naive wire + protocol time zone).
    case zonedLocalDateTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        timeZone: TimeZone
    )

    public enum Kind: Sendable, Hashable {
        case calendarDay
        case instant
        case zonedLocalDateTime
    }
}

// MARK: - Parse Profile

/// wire → `MarriottDate`
public enum MarriottDateParseProfile: Sendable, Hashable {

    /// Strict API / persistence calendar-day wire (`DateFormat.medium(.hyphen)` only).
    ///
    /// - Example: `"2025-03-15"` → ``MarriottDate/calendarDay`` (2025-03-15).
    /// - Other separators (`2025/03/15`, `yyyyMMdd`, …) → ``MarriottDateError/unparseable`` (use ``auto`` or a matching profile).
    case yyyyMMdd

    /// Absolute instant from ISO-style wire (parsed via ``DateParser``).
    ///
    /// - Examples: `"2018-12-03T14:31:27+0000"`, `"2025-03-15T10:00:00+08:00"`, `"2025-03-15T02:00:00Z"` → ``MarriottDate/instant``.
    /// - Wire should include a time zone (`Z` or `±offset`) for unambiguous instants; unparseable strings → ``MarriottDateError/unparseable``.
    case isoInstant

    /// Deeplink compact calendar day (`DateFormat/compactDate` — `MMddyyyy`, 8 digits).
    ///
    /// - Example: `"03152025"` → ``MarriottDate/calendarDay`` (2025-03-15).
    /// - Not `yyyyMMdd` order (`20250315` fails here; use ``auto`` or ``DateFormat/medium`` with ``Delimiter/empty``).
    case compactMMDDYYYY

    /// Wire without offset, interpreted in the given `timeZone` (same shape rules as ``auto``, but zone is required).
    ///
    /// - Date only (``DateFormat/medium`` shapes): e.g. `"2025-03-15"`, `"2025/12/04"` → ``MarriottDate/calendarDay``.
    /// - Naive date-time: e.g. `"2025-03-15 14:30:00"`, `"2025-03-15 14:30"`, `"2025-03-15T14:30:00"` (no `Z`/offset)
    ///   with `.naiveDateTime(timeZone: .gmt8)` → ``MarriottDate/zonedLocalDateTime`` (wall clock in that zone).
    /// - ISO with `Z` / offset: e.g. `"2018-12-03T14:31:27+0000"` → instant is converted to wall clock in `timeZone` → ``MarriottDate/zonedLocalDateTime``.
    /// - Unsupported shapes → ``MarriottDateError/unparseable`` (no detector fallback).
    case naiveDateTime(timeZone: TimeZone)

    /// Mixed CMS-style wires with **fixed** shapes only (no natural-language / `NSDataDetector` fallback).
    ///
    /// Supported inputs (anything else → ``MarriottDateError/unparseable``):
    ///
    /// 1. **Calendar day** — ``DateFormat/medium`` with fixed-width `yyyy`, `MM`, `dd` and the same
    ///    ``DateFormat/Delimiter`` between fields → ``MarriottDate/calendarDay``:
    ///    - `yyyy-MM-dd`, `yyyy/MM/dd`, `yyyy.MM.dd`, `yyyy_MM_dd`, `yyyy|MM|dd`, `yyyy MM dd`, `yyyy:MM:dd`
    ///    - `yyyyMMdd` (``Delimiter/empty``; **not** deeplink `MMddyyyy` — use ``compactMMDDYYYY``)
    /// 2. **ISO instant** — wire contains `Z` or a trailing `±offset` → ``MarriottDate/instant``
    ///    (e.g. `2018-12-03T14:31:27+0000`).
    /// 3. **Naive date-time** — contains `T` or ` ` with time after the date → needs
    ///    `timeZoneIfNaive` (e.g. `.auto(timeZoneIfNaive: .gmt8)`); without it →
    ///    ``MarriottDateError/missingTimeZoneForNaiveDateTime``. With a zone → ``MarriottDate/zonedLocalDateTime``.
    ///
    /// Not supported here: `March 15, 2025`, `MMddyyyy` deeplink (`03152025`), or other loose detector shapes.
    /// Prefer a narrow profile (``.yyyyMMdd``, ``.isoInstant``, ``.compactMMDDYYYY``, ``.naiveDateTime``) when the wire format is known.
    case auto(timeZoneIfNaive: TimeZone? = nil)
}

// MARK: - Format Profile

/// Display or wire presets for ``MarriottDate/formatted(_:timeZone:)``.
///
/// Locale-sensitive UI presets always use `zh_CN` (`DateFormatter.chinaLocale`); there is no `locale`
/// parameter on `formatted`. When `timeZone` is `nil`, UI presets and ``custom(_:)`` wire default to
/// `.gmt8` for ``MarriottDate/calendarDay`` and ``MarriottDate/instant`` (e.g. resolve the calendar day
/// or format an instant). For ``MarriottDate/zonedLocalDateTime``, datetime wire uses the value’s stored
/// `timeZone` and does **not** reinterpret the wall clock from the `timeZone` argument.
///
/// ```swift
/// Text(verbatim: try checkIn.formatted(.chineseMonthDay))
/// let api = try stay.formatted(.custom(.medium(.hyphen)))
/// let slash = try instant.formatted(.custom(.medium(.slash)))
/// ```
public enum MarriottDateFormatProfile: Sendable, Hashable {

    /// Fixed Chinese month/day — e.g. `3月15日` (`M月d日`, calendar components, not zone-dependent).
    /// Search / Booking search bar check-in and check-out.
    case chineseMonthDay

    /// Fixed Chinese month/day + weekday — e.g. `3月15日，星期六` (`M月d日，EEEE`).
    /// Review reservation stay row.
    case chineseMonthDayWeekday

    /// Fixed Chinese year/month/day — e.g. `2025年3月15日` (`yyyy年M月d日`).
    /// Gift card expiration, certificate dates, etc.
    case chineseYearMonthDay

    /// Numeric month/day — e.g. `3/15` (`zh_CN` `Md` template on calendar components; not device locale).
    /// Compact Search hub stay dates.
    case monthDayNumeric

    /// Year and month — e.g. `2025/3` (`zh_CN` `yM` template).
    /// Hotel “opening soon” style labels.
    case yearMonth

    /// Abbreviated month/day/year — e.g. `2025年3月15日` (`zh_CN` `yMMMd` template).
    /// Calendar offers, cross-year lists.
    case yearMonthDayAbbreviated

    /// Wide month + year — e.g. `2025年3月` (`zh_CN` `MMMM y` template).
    /// Monthly reward summaries.
    case monthWideYear

    /// Long date — e.g. `2025年3月15日` (`zh_CN` long date style; date only).
    /// Points / award expiration, etc.
    case longDate

    /// Short date — e.g. `2025/3/15` (`zh_CN` short date style).
    /// Compact UI; **not** wire ``DateFormat/shortDate`` (`dd/MM/yy`).
    case shortDate

    /// API / analytics: ``DateFormat`` pattern (see ``DateFormat/rawValue``).
    /// Uses the same `timeZone` as ``MarriottDate/formatted(_:timeZone:)`` (default `.gmt8`).
    /// e.g. ``.custom(.medium(.hyphen))`` → `yyyy-MM-dd`; ``.custom(.medium(.slash))`` → `yyyy/MM/dd`; ``.custom(DateFormat.custom("yyyy.M.d"))`` for ad-hoc patterns.
    case custom(DateFormat)
}

// MARK: - Errors

public enum MarriottDateError: Error, Equatable {
    case unparseable(String)
    case missingTimeZoneForNaiveDateTime(String)
    case unsupportedOperation(String)
}

// MARK: - Initializers

public extension MarriottDate {

    /// Parses a wire string (call once at mapping boundaries).
    ///
    /// See each ``MarriottDateParseProfile`` case for supported wire examples.
    init(wire: String, as profile: MarriottDateParseProfile) throws {
        let trimmed = wire.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            throw MarriottDateError.unparseable(wire)
        }

        switch profile {
        case .yyyyMMdd:
            do {
                let day = try MarriottDateWire.parseCalendarDay(trimmed)
                self = try Self.makeValidatedCalendarDay(year: day.year, month: day.month, day: day.day)
            } catch {
                throw MarriottDateError.unparseable(wire)
            }

        case .compactMMDDYYYY:
            guard let date = DateFormatter.date(string: trimmed, format: .compactDate) else {
                throw MarriottDateError.unparseable(wire)
            }
            let day = LocalDate(from: date, timeZone: .gmt)
            self = try Self.makeValidatedCalendarDay(year: day.year, month: day.month, day: day.day)

        case .isoInstant:
            guard let date = DateParser.parse(trimmed) else {
                throw MarriottDateError.unparseable(wire)
            }
            self = .instant(date)

        case .naiveDateTime(let timeZone):
            do {
                let result = try MarriottDateWire.smartParse(trimmed, timeZoneIfNaive: timeZone)
                switch result {
                case .calendarDay(let day):
                    self = try Self.makeValidatedCalendarDay(year: day.year, month: day.month, day: day.day)
                case .instant(let date):
                    self = Self.zonedLocalDateTime(from: date, in: timeZone)
                }
            } catch let error as MarriottDateWire.SmartParseError {
                throw error.asMarriottDateError()
            }

        case .auto(let timeZoneIfNaive):
            do {
                let result = try MarriottDateWire.smartParse(trimmed, timeZoneIfNaive: timeZoneIfNaive)
                switch result {
                case .calendarDay(let day):
                    self = try Self.makeValidatedCalendarDay(year: day.year, month: day.month, day: day.day)
                case .instant(let date):
                    if let zone = timeZoneIfNaive {
                        self = Self.zonedLocalDateTime(from: date, in: zone)
                    } else {
                        self = .instant(date)
                    }
                }
            } catch let error as MarriottDateWire.SmartParseError {
                throw error.asMarriottDateError()
            }
        }
    }

    /// Builds a calendar day from year, month, and day.
    init(year: Int, month: Int, day: Int) throws {
        self = try Self.makeValidatedCalendarDay(year: year, month: month, day: day)
    }

    init(instant: Date) {
        self = .instant(instant)
    }

    /// Wall-clock date/time in `timeZone` (validates calendar components).
    init(
        zoned year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        timeZone: TimeZone
    ) throws {
        _ = try LocalDate(year: year, month: month, day: day)
        self = .zonedLocalDateTime(
            year: year,
            month: month,
            day: day,
            hour: hour,
            minute: minute,
            second: second,
            timeZone: timeZone
        )
    }
}

// MARK: - Components

public extension MarriottDate {

    var kind: Kind {
        switch self {
        case .calendarDay: return .calendarDay
        case .instant: return .instant
        case .zonedLocalDateTime: return .zonedLocalDateTime
        }
    }

    /// Year; `nil` for `.instant` — use ``calendarDayComponents(calendarDayTimeZone:)`` for instants.
    var year: Int? {
        switch self {
        case .calendarDay(let year, _, _): return year
        case .instant: return nil
        case .zonedLocalDateTime(let year, _, _, _, _, _, _): return year
        }
    }

    /// Month; `nil` for `.instant`.
    var month: Int? {
        switch self {
        case .calendarDay(_, let month, _): return month
        case .instant: return nil
        case .zonedLocalDateTime(_, let month, _, _, _, _, _): return month
        }
    }

    /// Day; `nil` for `.instant`.
    var day: Int? {
        switch self {
        case .calendarDay(_, _, let day): return day
        case .instant: return nil
        case .zonedLocalDateTime(_, _, let day, _, _, _, _): return day
        }
    }

    var hour: Int? {
        switch self {
        case .calendarDay, .instant: return nil
        case .zonedLocalDateTime(_, _, _, let hour, _, _, _): return hour
        }
    }

    var minute: Int? {
        switch self {
        case .calendarDay, .instant: return nil
        case .zonedLocalDateTime(_, _, _, _, let minute, _, _): return minute
        }
    }

    var second: Int? {
        switch self {
        case .calendarDay, .instant: return nil
        case .zonedLocalDateTime(_, _, _, _, _, let second, _): return second
        }
    }

    var timeZone: TimeZone? {
        switch self {
        case .calendarDay, .instant: return nil
        case .zonedLocalDateTime(_, _, _, _, _, _, let timeZone): return timeZone
        }
    }

    /// Calendar year/month/day. For `.instant`, resolved in `calendarDayTimeZone` (default `.gmt8`).
    func calendarDayComponents(calendarDayTimeZone: TimeZone = .gmt8) -> (year: Int, month: Int, day: Int)? {
        switch self {
        case .calendarDay(let year, let month, let day):
            return (year, month, day)
        case .instant(let date):
            let day = LocalDate(from: date, timeZone: calendarDayTimeZone)
            return (day.year, day.month, day.day)
        case .zonedLocalDateTime(let year, let month, let day, _, _, _, _):
            return (year, month, day)
        }
    }

    /// Calendar fields for display/math. For `.instant`, components are taken in `calendarDayTimeZone` (default `.gmt8`).
    func dateComponents(calendarDayTimeZone: TimeZone = .gmt8) -> DateComponents {
        switch self {
        case .calendarDay(let year, let month, let day):
            return DateComponents(year: year, month: month, day: day)
        case .instant(let date):
            var calendar = Calendar.shared.gregorian
            calendar.timeZone = calendarDayTimeZone
            return calendar.dateComponents([.year, .month, .day, .hour, .minute, .second], from: date)
        case .zonedLocalDateTime(let year, let month, let day, let hour, let minute, let second, _):
            return DateComponents(
                year: year,
                month: month,
                day: day,
                hour: hour,
                minute: minute,
                second: second
            )
        }
    }
}

// MARK: - Format

public extension MarriottDate {

    /// UI copy or wire string (`zh_CN` for locale-sensitive presets; see ``MarriottDateFormatProfile``).
    ///
    /// - UI presets and wire (``.custom``): `throws` ``MarriottDateError/unsupportedOperation`` when the value
    ///   cannot be formatted (e.g. wall-clock resolution fails).
    /// - `timeZone`: when `nil`, defaults to `.gmt8`. Applies to ``calendarDay`` / ``instant`` (UI calendar-day
    ///   resolution and instant wire). For ``zonedLocalDateTime``, calendar-day wire uses stored components;
    ///   datetime wire formats with the value’s stored zone—the `timeZone` argument is ignored (no wall-clock
    ///   reinterpretation).
    func formatted(
        _ profile: MarriottDateFormatProfile,
        timeZone: TimeZone? = nil
    ) throws -> String {
        switch profile {
        case .custom(let wireFormat):
            let wireTimeZone = timeZone ?? .gmt8
            return try formatWire(wireFormat, timeZone: wireTimeZone)

        case .chineseMonthDay, .chineseMonthDayWeekday, .chineseYearMonthDay:
            let uiTimeZone = timeZone ?? .gmt8
            return try formatLocalDateUI(
                profile,
                calendarDayTimeZone: uiTimeZone
            )

        case .monthDayNumeric, .yearMonth, .yearMonthDayAbbreviated, .monthWideYear, .longDate, .shortDate:
            let uiTimeZone = timeZone ?? .gmt8
            return try formatDateUI(
                profile,
                calendarDayTimeZone: uiTimeZone
            )
        }
    }
}

// MARK: - Conversion & Math

public extension MarriottDate {

    func asInstant() -> Date? {
        switch self {
        case .calendarDay(let year, let month, let day):
            return try? LocalDate(year: year, month: month, day: day).startDate(in: .gmt)
        case .instant(let date):
            return date
        case .zonedLocalDateTime(let year, let month, let day, let hour, let minute, let second, let timeZone):
            return wallClockDate(
                year: year,
                month: month,
                day: day,
                hour: hour,
                minute: minute,
                second: second,
                timeZone: timeZone
            )
        }
    }

    /// Adds calendar days; returns `nil` for `.instant`.
    func adding(days: Int) -> MarriottDate? {
        guard let components = calendarDayComponents() else { return nil }
        guard let day = try? LocalDate(year: components.year, month: components.month, day: components.day) else {
            return nil
        }
        let shifted = day.adding(days: days)
        switch self {
        case .calendarDay:
            return .calendarDay(year: shifted.year, month: shifted.month, day: shifted.day)
        case .zonedLocalDateTime(_, _, _, let hour, let minute, let second, let timeZone):
            return .zonedLocalDateTime(
                year: shifted.year,
                month: shifted.month,
                day: shifted.day,
                hour: hour,
                minute: minute,
                second: second,
                timeZone: timeZone
            )
        case .instant:
            return nil
        }
    }

    func days(since other: MarriottDate) -> Int? {
        guard
            let lhs = calendarDayComponents(),
            let rhs = other.calendarDayComponents(),
            let left = try? LocalDate(year: lhs.year, month: lhs.month, day: lhs.day),
            let right = try? LocalDate(year: rhs.year, month: rhs.month, day: rhs.day)
        else { return nil }
        return left.days(since: right)
    }

}

// MARK: - Private

private extension MarriottDate {

    static func makeValidatedCalendarDay(year: Int, month: Int, day: Int) throws -> MarriottDate {
        _ = try LocalDate(year: year, month: month, day: day)
        return .calendarDay(year: year, month: month, day: day)
    }

    func localDate(calendarDayTimeZone: TimeZone = .gmt8) -> LocalDate? {
        guard let c = calendarDayComponents(calendarDayTimeZone: calendarDayTimeZone) else { return nil }
        return try? LocalDate(year: c.year, month: c.month, day: c.day)
    }

    static func zonedLocalDateTime(from date: Date, in timeZone: TimeZone) -> MarriottDate {
        var calendar = Calendar.shared.gregorian
        calendar.timeZone = timeZone
        let components = calendar.dateComponents(
            [.year, .month, .day, .hour, .minute, .second],
            from: date
        )
        let day = LocalDate(from: date, timeZone: timeZone)
        return .zonedLocalDateTime(
            year: day.year,
            month: day.month,
            day: day.day,
            hour: components.hour ?? 0,
            minute: components.minute ?? 0,
            second: components.second ?? 0,
            timeZone: timeZone
        )
    }

    func wallClockDate(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        timeZone: TimeZone
    ) -> Date? {
        var calendar = Calendar.shared.gregorian
        calendar.timeZone = timeZone
        var components = DateComponents()
        components.year = year
        components.month = month
        components.day = day
        components.hour = hour
        components.minute = minute
        components.second = second
        components.timeZone = timeZone
        return calendar.date(from: components)
    }

    func formatLocalDateUI(
        _ profile: MarriottDateFormatProfile,
        calendarDayTimeZone: TimeZone
    ) throws -> String {
        guard let day = localDate(calendarDayTimeZone: calendarDayTimeZone) else {
            throw MarriottDateError.unsupportedOperation(
                "Cannot resolve calendar day for UI profile \(profile) (kind: \(kind))"
            )
        }
        switch profile {
        case .chineseMonthDay:
            return DateDisplayFormat.chineseMonthDay.format(day)
        case .chineseMonthDayWeekday:
            return DateDisplayFormat.chineseMonthDayWeekday.format(day)
        case .chineseYearMonthDay:
            return DateDisplayFormat.chineseYearMonthDay.format(day)
        default:
            throw MarriottDateError.unsupportedOperation("Profile \(profile) is not a LocalDate UI preset")
        }
    }

    func formatDateUI(
        _ profile: MarriottDateFormatProfile,
        calendarDayTimeZone: TimeZone
    ) throws -> String {
        guard let day = localDate(calendarDayTimeZone: calendarDayTimeZone) else {
            throw MarriottDateError.unsupportedOperation(
                "Cannot resolve calendar day for UI profile \(profile) (kind: \(kind))"
            )
        }
        switch profile {
        case .monthDayNumeric, .yearMonth, .yearMonthDayAbbreviated, .monthWideYear, .longDate, .shortDate:
            return DateDisplayFormat.formatLocaleCalendarDay(profile, day: day)
        default:
            throw MarriottDateError.unsupportedOperation("Profile \(profile) is not a locale calendar-day UI preset")
        }
    }

    func formatWire(
        _ wireFormat: DateFormat,
        timeZone: TimeZone,
        locale: String = DateFormatter.chinaLocale
    ) throws -> String {
        switch self {
        case .calendarDay(let year, let month, let day):
            guard let localDay = try? LocalDate(year: year, month: month, day: day) else {
                throw MarriottDateError.unsupportedOperation("Invalid calendar day \(year)-\(month)-\(day)")
            }
            if wireFormat == .iso8601MediumDateLongTime {
                guard let date = asInstant() else {
                    throw MarriottDateError.unsupportedOperation(
                        "Cannot format calendar day as instant wire \(wireFormat) (kind: \(kind))"
                    )
                }
                return MarriottDateWire.display(date, wireFormat: wireFormat, timeZone: timeZone, locale: locale)
            }
            return MarriottDateWire.display(localDay, wireFormat: wireFormat, locale: locale)

        case .instant(let date):
            if MarriottDateWire.isCalendarDayWireFormat(wireFormat) {
                let day = LocalDate(from: date, timeZone: timeZone)
                return MarriottDateWire.display(day, wireFormat: wireFormat, locale: locale)
            }
            return MarriottDateWire.display(date, wireFormat: wireFormat, timeZone: timeZone, locale: locale)

        case .zonedLocalDateTime(let year, let month, let day, let hour, let minute, let second, let zone):
            guard let localDay = try? LocalDate(year: year, month: month, day: day) else {
                throw MarriottDateError.unsupportedOperation("Invalid zoned calendar day \(year)-\(month)-\(day)")
            }
            if MarriottDateWire.isCalendarDayWireFormat(wireFormat) {
                return MarriottDateWire.display(localDay, wireFormat: wireFormat, locale: locale)
            }
            guard let wallClock = wallClockDate(
                year: year,
                month: month,
                day: day,
                hour: hour,
                minute: minute,
                second: second,
                timeZone: zone
            ) else {
                throw MarriottDateError.unsupportedOperation(
                    "Cannot resolve wall-clock for wire format \(wireFormat) (kind: \(kind))"
                )
            }
            return MarriottDateWire.display(wallClock, wireFormat: wireFormat, timeZone: zone, locale: locale)
        }
    }
}

// MARK: - Wire / parse engine (module-internal)

fileprivate enum MarriottDateWire {

    /// `yyyy-MM-dd` wire (same pattern as deprecated `DateFormat.mediumDate`; MarriottDate uses only this).
    static let calendarDayWireFormat: DateFormat = .medium(.hyphen)

    static func isCalendarDayWireFormat(_ format: DateFormat) -> Bool {
        format == calendarDayWireFormat
    }

    enum SmartParseResult: Sendable {
        case instant(Date)
        case calendarDay(LocalDate)
    }

    enum SmartParseError: Error, Equatable {
        case missingTimeZoneForNaiveDateTime(String)
        case unparseable(String)

        func asMarriottDateError() -> MarriottDateError {
            switch self {
            case .missingTimeZoneForNaiveDateTime(let string):
                return .missingTimeZoneForNaiveDateTime(string)
            case .unparseable(let string):
                return .unparseable(string)
            }
        }
    }

    static func parseCalendarDay(
        _ string: String,
        format: DateFormat = calendarDayWireFormat
    ) throws -> LocalDate {
        let trimmed = string.trimmingCharacters(in: .whitespacesAndNewlines)

        if case .medium(let delimiter) = format,
           let components = mediumCalendarDayComponents(from: trimmed, delimiter: delimiter) {
            return try LocalDate(
                year: components.year,
                month: components.month,
                day: components.day
            )
        }

        guard let date = DateFormatter.date(
            string: trimmed,
            format: format,
            timeZone: .gmt,
            locale: DateFormatter.chinaLocale
        ) else {
            throw LocalDate.ParseError.invalidFormat(trimmed)
        }
        return LocalDate(from: date, timeZone: .gmt)
    }

    static func smartParse(
        _ string: String,
        timeZoneIfNaive: TimeZone? = nil
    ) throws -> SmartParseResult {
        let trimmed = string.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            throw SmartParseError.unparseable(string)
        }

        if let mediumFormat = mediumCalendarDayFormat(matching: trimmed) {
            do {
                return .calendarDay(try parseCalendarDay(trimmed, format: mediumFormat))
            } catch {
                throw SmartParseError.unparseable(trimmed)
            }
        }

        if hasExplicitTimeZone(trimmed), let date = DateParser.parse(trimmed) {
            return .instant(date)
        }

        if isNaiveDateTime(trimmed) {
            guard let timeZoneIfNaive else {
                throw SmartParseError.missingTimeZoneForNaiveDateTime(trimmed)
            }
            if let date = parseNaiveDateTime(trimmed, timeZone: timeZoneIfNaive) {
                return .instant(date)
            }
            throw SmartParseError.unparseable(trimmed)
        }

        throw SmartParseError.unparseable(trimmed)
    }

    /// `timeZone` is supplied by ``MarriottDate/formatted(_:timeZone:)`` (default `.gmt8`); `.utc` here is only the parameter default for direct callers.
    static func display(
        _ date: Date,
        wireFormat: DateFormat = .iso8601MediumDateLongTime,
        timeZone: TimeZone = .utc,
        locale: String = DateFormatter.chinaLocale
    ) -> String {
        DateFormatter.string(date: date, format: wireFormat, timeZone: timeZone, locale: locale)
    }

    static func display(
        _ localDate: LocalDate,
        wireFormat: DateFormat = calendarDayWireFormat,
        locale: String = DateFormatter.chinaLocale
    ) -> String {
        let reference = localDate.startDate(in: .gmt)
        return DateFormatter.string(
            date: reference,
            format: wireFormat,
            timeZone: .gmt,
            locale: locale
        )
    }

    /// Delimiters supported by ``DateFormat/medium`` calendar-day wire (`yyyy` + sep + `MM` + sep + `dd`).
    private static let mediumCalendarDayDelimiters: [DateFormat.Delimiter] = [
        .hyphen, .slash, .dot, .underscore, .verticalBar, .space, .colon, .empty,
    ]

    /// Returns `.medium(delimiter)` when `string` is a fixed-width calendar-day wire for that delimiter.
    static func mediumCalendarDayFormat(matching string: String) -> DateFormat? {
        for delimiter in mediumCalendarDayDelimiters where matchesMediumCalendarDay(string, delimiter: delimiter) {
            return .medium(delimiter)
        }
        return nil
    }

    private static func matchesMediumCalendarDay(_ string: String, delimiter: DateFormat.Delimiter) -> Bool {
        switch delimiter {
        case .empty:
            return string.range(of: #"^\d{8}$"#, options: .regularExpression) != nil
        case .space:
            return string.range(of: #"^\d{4} \d{2} \d{2}$"#, options: .regularExpression) != nil
        default:
            let sep = NSRegularExpression.escapedPattern(for: delimiter.symbol)
            let pattern = "^\\d{4}\(sep)\\d{2}\(sep)\\d{2}$"
            return string.range(of: pattern, options: .regularExpression) != nil
        }
    }

    private static func mediumCalendarDayComponents(
        from string: String,
        delimiter: DateFormat.Delimiter
    ) -> (year: Int, month: Int, day: Int)? {
        guard matchesMediumCalendarDay(string, delimiter: delimiter) else { return nil }

        switch delimiter {
        case .empty:
            guard string.count == 8,
                  let year = Int(string.prefix(4)),
                  let month = Int(string.dropFirst(4).prefix(2)),
                  let day = Int(string.suffix(2)) else {
                return nil
            }
            return (year, month, day)

        case .space:
            let parts = string.split(separator: " ")
            guard parts.count == 3,
                  let year = Int(parts[0]),
                  let month = Int(parts[1]),
                  let day = Int(parts[2]) else {
                return nil
            }
            return (year, month, day)

        default:
            let symbol = delimiter.symbol
            guard symbol.count == 1, let separator = symbol.first else { return nil }
            let parts = string.split(separator: separator)
            guard parts.count == 3,
                  let year = Int(parts[0]),
                  let month = Int(parts[1]),
                  let day = Int(parts[2]) else {
                return nil
            }
            return (year, month, day)
        }
    }

    private static func hasExplicitTimeZone(_ string: String) -> Bool {
        if string.hasSuffix("Z") { return true }
        return string.range(of: #"[+-]\d{2}(:?\d{2})?$"#, options: .regularExpression) != nil
    }

    private static func isNaiveDateTime(_ string: String) -> Bool {
        string.contains("T") || (string.contains(" ") && string.count > 10)
    }

    private static func parseNaiveDateTime(_ string: String, timeZone: TimeZone) -> Date? {
        let candidates: [DateFormat] = [
            .mediumDateMediumTime,
            .mediumDateShortTime,
            .mediumDateLongTime,
            .iso8601MediumDateMediumTime,
        ]
        for format in candidates {
            if let date = DateFormatter.date(
                string: string,
                format: format,
                timeZone: timeZone,
                locale: DateFormatter.chinaLocale
            ) {
                return date
            }
        }
        return nil
    }
}
