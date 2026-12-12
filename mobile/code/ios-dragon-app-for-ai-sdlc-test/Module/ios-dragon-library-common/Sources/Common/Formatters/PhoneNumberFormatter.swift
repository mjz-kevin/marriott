/*
 *    PhoneNumberFormatter.swift
 *
 *    Created by Diney Bomfim on 12/12/22.
 *
 * Swift code that automatically loads the global phone format list, parses it and formats a given input.
 * For everyone that believes Phone Number Formatting should be open source, global standard and easy to use.
 * This is based on Google Project https://github.com/google/libphonenumber. Updated constantly by Google engineers.
 */

import Foundation

// MARK: - Definitions -

private enum StringDigits: Codable {
    case string(String)
    case array([String])
    
    var stringValue: String? {
        switch self {
        case .string(let value):
            return value
        default:
            return nil
        }
    }
    
    var arrayValue: [String] {
        switch self {
        case .array(let value):
            return value
        default:
            return []
        }
    }
    
    init(from decoder: Decoder) throws {
        if let value = try? decoder.singleValueContainer().decode(String.self) {
            self = .string(value)
            return
        } else if let value = try? decoder.singleValueContainer().decode([String].self) {
            self = .array(value)
            return
        }
        
        self = .string("")
    }
    
    func encode(to encoder: Encoder) throws {
        var container = encoder.singleValueContainer()
        
        switch self {
        case .string(let value):
            try container.encode(value)
        case .array(let value):
            try container.encode(value)
        }
    }
}

private struct PhoneNumberMetadata : Codable {
    
    struct PhoneLengths : Codable {
        let national: String?
        let localOnly: String?
    }
    
    struct PhonePattern : Codable {
        let exampleNumber: String
        let nationalNumberPattern: String
        let possibleLengths: PhoneLengths
    }
    
    struct GeneralDescription : Codable {
        let nationalNumberPattern: String
    }
    
    struct NumberFormat : Codable {
        let pattern: String
        let format: String
        let nationalPrefixFormattingRule: String?
        let leadingDigits: StringDigits?
    }
    
    struct AvailableFormats : Codable {
        let numberFormat: [NumberFormat]
    }
    
    struct Territory : Codable {
        let id: String
        let countryCode: String
        let leadingDigits: String?
        let nationalPrefix: String?
        let internationalPrefix: String?
        let availableFormats: AvailableFormats?
        let generalDesc: GeneralDescription?
        let fixedLine: PhonePattern?
        let mobile: PhonePattern?
    }
    
    struct Territories : Codable {
        let territory: [Territory]
    }
    
    struct Metadata : Codable {
        let territories: Territories
    }
    
    let phoneNumberMetadata: Metadata
}

private extension String {
    
    func hasMatch(_ pattern: String?) -> Bool {
        guard let validPattern = pattern else { return false }
        return range(of: validPattern, options: .regularExpression) != nil
    }
    
    func removingPrefix(_ prefix: String?) -> String {
        guard let validPrefix = prefix else { return self }
        return hasPrefix(validPrefix) ? replacingOccurrences(of: "^\(validPrefix)", with: "", options: .regularExpression) : self
    }
    
    func replacing(_ pattern: String, with format: String) -> String {
        replacingOccurrences(of: pattern, with: format, options: .regularExpression)
    }
    
    func formatting(with territory: PhoneNumberMetadata.Territory) -> String {
        var result = self
        
        if let format = format(for: territory) {
            result = replacing(format.pattern, with: format.format)
        }
        
        return result
    }
    
    /// Picks the first metadata format whose most-specific leading digits and complete pattern match,
    /// matching libphonenumber / Android `PhoneNumberUtils.formatNumber`.
    func format(for territory: PhoneNumberMetadata.Territory) -> PhoneNumberMetadata.NumberFormat? {
        territory.availableFormats?.numberFormat.first { format in
            matchesLeadingDigits(format) && hasMatch("^\(format.pattern)$")
        }
    }
    
    func matchesLeadingDigits(_ format: PhoneNumberMetadata.NumberFormat) -> Bool {
        let patterns: [String]
        switch format.leadingDigits {
        case .string(let value):
            patterns = value.isEmpty ? [] : [value]
        case .array(let values):
            patterns = values
        case nil:
            return true
        }
        guard let mostSpecific = patterns.last, !mostSpecific.isEmpty else {
            return true
        }
        return hasMatch("^(\(mostSpecific))")
    }
}

// MARK: - Type -
/// PhoneNumberFormatter loads a JSON file with the rules of formatting, it should be used and then thrown away when no longer needed.
/// It's primary job is to return a PhoneNumber struct.
public struct PhoneNumberFormatter: Sendable {
    private let territories: [String: PhoneNumberMetadata.Territory]
    private let territoriesByCallingCode: [String: [PhoneNumberMetadata.Territory]]
    
    public init() throws {
        guard let jsonDataURL = Bundle.module.url(forResource: "phoneNumberMetaData", withExtension: "json") else { throw URLError(.fileDoesNotExist) }
        let jsonData = try Data(contentsOf: jsonDataURL)
        
        let formatter = try JSONDecoder().decode(PhoneNumberMetadata.self, from: jsonData)
        
        var jsonTerritoies: [String: PhoneNumberMetadata.Territory] = [:]
        var jsonByCallingCode: [String: [PhoneNumberMetadata.Territory]] = [:]
        
        formatter.phoneNumberMetadata.territories.territory.forEach {
            jsonTerritoies[$0.id] = $0
            jsonByCallingCode[$0.countryCode, default: []].append($0)
        }
        
        self.territories = jsonTerritoies
        self.territoriesByCallingCode = jsonByCallingCode
    }
    
    public func format(_ telephoneString: String) -> PhoneNumber? {
        let normalized = telephoneString.replacing("\\D", with: "")
        
        for index in (1...3).reversed() {
            let callingCode = String(normalized.prefix(index))
            guard let candidates = territoriesByCallingCode[callingCode], !candidates.isEmpty else { continue }
            return format(normalized, candidates: candidates, callingCode: callingCode)
        }
        
        return nil
    }
    
    /// Shared calling codes (NANP `1`, `44`, …) map to many territories. Prefer a leading-digits
    /// match, then a main region with no leading digits, then the first region that actually groups.
    private func format(
        _ normalized: String,
        candidates: [PhoneNumberMetadata.Territory],
        callingCode: String
    ) -> PhoneNumber {
        let national = String(normalized.dropFirst(callingCode.count))
        let specific = candidates
            .filter { territory in
                guard let leading = territory.leadingDigits, !leading.isEmpty else { return false }
                return national.hasMatch("^(\(leading))")
            }
            .sorted { ($0.leadingDigits?.count ?? 0) > ($1.leadingDigits?.count ?? 0) }
        let specificIDs = Set(specific.map(\.id))
        let general = candidates.filter { $0.leadingDigits?.isEmpty ?? true }
        let generalIDs = Set(general.map(\.id))
        let rest = candidates.filter { !specificIDs.contains($0.id) && !generalIDs.contains($0.id) }
        let ordered = specific + general + rest
        
        for territory in ordered {
            let phone = format(number: normalized, country: territory.id)
            if !phone.formatted.isEmpty, phone.formatted != phone.digits {
                return phone
            }
        }
        return format(number: normalized, country: ordered.first?.id ?? "")
    }
    
    public func format(number: String, country: String) -> PhoneNumber {
        let id = country.uppercased()
        guard let territory = territories[id] else {
            return PhoneNumber(countryCode: "",
                               internationalCode: "",
                               digits: number,
                               example: "",
                               mask: "",
                               formatted: "")
        }
        
        let normalized = number.replacing("\\D", with: "")
        let unprefixed = normalized.removingPrefix(territory.countryCode)
        let digitsOnly = unprefixed.removingPrefix(territory.internationalPrefix).removingPrefix(territory.nationalPrefix)
        let mobileExample = territory.mobile?.exampleNumber ?? ""
        let maskFallback = mobileExample.formatting(with: territory)
        let formatted = digitsOnly.formatting(with: territory)
        
        return PhoneNumber(countryCode: territory.id,
                           internationalCode: territory.countryCode,
                           digits: digitsOnly,
                           example: mobileExample,
                           mask: (formatted != digitsOnly ? formatted : maskFallback).replacing("\\d", with: "X"),
                           formatted: formatted)
    }
    
    /// Formats a phone number for on-screen display, matching Android `PhoneNumberUtils.formatNumber`.
    /// Falls back to the original string when the number cannot be parsed.
    public func formatForDisplay(_ number: String?, countryCode: String? = nil) -> String {
        guard let raw = number?.trimmingCharacters(in: .whitespacesAndNewlines), !raw.isEmpty else {
            return number ?? ""
        }
        let (core, suffix) = Self.splitExtension(raw)
        let looksInternational = core.contains("+") || core.hasPrefix("00")
        let country = countryCode?.trimmingCharacters(in: .whitespacesAndNewlines)
        
        let phone: PhoneNumber?
        if looksInternational {
            phone = format(core)
        } else if let country, !country.isEmpty {
            let formatted = format(number: core, country: country)
            phone = formatted.formatted.isEmpty ? nil : formatted
        } else {
            phone = nil
        }
        
        guard let phone, !phone.formatted.isEmpty, !phone.internationalCode.isEmpty else {
            return raw
        }
        return phone.formattedWithCountry + suffix
    }
    
    private static func splitExtension(_ number: String) -> (String, String) {
        guard let range = number.range(of: "; ext=", options: .caseInsensitive) else {
            return (number, "")
        }
        let core = String(number[..<range.lowerBound]).trimmingCharacters(in: .whitespaces)
        let ext = number[range.upperBound...].trimmingCharacters(in: .whitespaces)
        if ext.isEmpty || ext.compare("NA", options: .caseInsensitive) == .orderedSame {
            return (core, "")
        }
        return (core, ",\(ext)")
    }
}

extension PhoneNumberFormatter {
    private static let cachedFormatter: PhoneNumberFormatter? = try? PhoneNumberFormatter()
    
    /// Cached convenience for UI display. Prefer this over allocating a new formatter per render.
    public static func formatForDisplay(_ number: String?, countryCode: String? = nil) -> String {
        cachedFormatter?.formatForDisplay(number, countryCode: countryCode) ?? number ?? ""
    }
    
    /// Digits used to open the dialer. Strips `; ext=` so extension digits are not appended to the main number.
    /// Keeps ASCII `0-9` only and at most one leading `+`.
    public static func numberForDialing(_ number: String?) -> String? {
        guard let raw = number?.trimmingCharacters(in: .whitespacesAndNewlines), !raw.isEmpty else {
            return nil
        }
        let (core, _) = splitExtension(raw)
        let digits = core.filter { $0.isASCII && $0.isNumber }
        guard !digits.isEmpty else { return nil }
        let hasLeadingPlus = core.first { $0 == "+" || ($0.isASCII && $0.isNumber) } == "+"
        return hasLeadingPlus ? "+" + digits : String(digits)
    }
    
    /// `tel://` URL for the system dialer.
    public static func telURL(_ number: String?) -> URL? {
        guard let dialing = numberForDialing(number) else { return nil }
        return URL(string: "tel://\(dialing)")
    }
    
    /// Markdown `tel://` link whose visible text is the formatted number, e.g. `[+86 135 1234 5678](tel://%2B8613512345678)`.
    public static func markdown(_ number: String?, countryCode: String? = nil) -> String {
        let display = formatForDisplay(number, countryCode: countryCode)
        guard let dialing = numberForDialing(number) else { return display }
        let encodedDialing = dialing.replacingOccurrences(of: "+", with: "%2B")
        return "[\(escapeMarkdownLinkText(display))](tel://\(encodedDialing))"
    }
    
    /// Formatted number with a `tel://` link and no baked-in font or color, so SwiftUI modifiers can style it.
    public static func attributedForDisplay(_ number: String?, countryCode: String? = nil) -> AttributedString {
        let display = formatForDisplay(number, countryCode: countryCode)
        let options = AttributedString.MarkdownParsingOptions(interpretedSyntax: .inlineOnlyPreservingWhitespace)
        var result = AttributedString(display)
        if let parsed = try? AttributedString(markdown: markdown(number, countryCode: countryCode), options: options) {
            result = AttributedString(String(parsed.characters))
            for run in parsed.runs {
                if let link = run.link {
                    result[run.range].link = link
                }
            }
        }
        if result.runs.allSatisfy({ $0.link == nil }), let url = telURL(number) {
            result.link = url
        }
        return result
    }
    
    private static func escapeMarkdownLinkText(_ text: String) -> String {
        text
            .replacingOccurrences(of: "\\", with: "\\\\")
            .replacingOccurrences(of: "[", with: "\\[")
            .replacingOccurrences(of: "]", with: "\\]")
    }
}


public struct PhoneNumber: Sendable, CustomStringConvertible {
    public let countryCode: String
    public let internationalCode: String
    public let digits: String
    public let example: String
    public let mask: String
    public let formatted: String
    
    public var formattedWithCountry: String { "+\(internationalCode) \(formatted)" }
    public var formattedByMask: String {
        var formatted = ""
        var index = digits.startIndex
        let end = digits.endIndex
        
        for character in mask where index < end {
            if character == "X" {
                formatted.append(digits[index])
                index = digits.index(after: index)
            } else {
                formatted.append(character)
            }
        }
        
        if index < end {
            formatted.append(contentsOf: digits.suffix(from: index))
        }
        
        return formatted
    }
    
    public var description: String {
        formattedWithCountry
    }
    
    /// Swift equivalent to `- (NSString *)formatForDisplay:(NSString *)telephoneString`
    public func formatForDisplay() -> String {
        var formattableString = formattedWithCountry
        let telephoneString = formattedWithCountry
        var nonFormattableString = ""

        // Check for a semicolon
        if let semicolonRange = telephoneString.range(of: ";") {
            formattableString = String(telephoneString[..<semicolonRange.lowerBound])
            nonFormattableString = String(telephoneString[semicolonRange.lowerBound...])
        }

        // Your "format" logic
        
        formattableString += nonFormattableString

        // Insert the RTL markers, just like the Obj-C code
        // \u{202A} (LEFT-TO-RIGHT EMBEDDING) and \u{202C} (POP DIRECTIONAL FORMATTING)
        return "\u{202A}\(formattableString)\u{202C}"
    }

    /// Swift equivalent to `- (NSString *)mrt_secureFormatForDisplay:(NSString *)telephoneString`
    public func secureFormatForDisplay() -> String {
        // 1. First get the formatted display
        let displayPhoneNumber = formatForDisplay()
        
        // 2. We only want to keep the last 4 digits un-obscured
        let digitMax = 4
        var digitsSeen = 0

        // We'll convert the string into an array of characters for easy manipulation
        var chars = Array(displayPhoneNumber)

        // 3. Traverse from the end to find where the last 4 digits begin
        //    Once we've found 4 digits, we'll note that as the boundary index
        var boundaryIndex = chars.count  // everything before this index will be obscured
        for i in stride(from: chars.count - 1, through: 0, by: -1) {
            if chars[i].isNumber {
                digitsSeen += 1
                if digitsSeen == digitMax {
                    boundaryIndex = i
                    break
                }
            }
        }

        // 4. Replace all digits *before* boundaryIndex with the bullet "•"
        for i in 0..<boundaryIndex {
            if chars[i].isNumber {
                chars[i] = "•"
            }
        }

        // 5. Return the resulting obscured string
        return String(chars)
    }
}



