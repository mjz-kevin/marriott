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
    
    /// We can probably look for better rule sets.
    func format(for territory: PhoneNumberMetadata.Territory) -> PhoneNumberMetadata.NumberFormat? {
        if territory.id.uppercased() == "US" {
            return territory.availableFormats?.numberFormat.last(where: formatCheck(format:)) ?? territory.availableFormats?.numberFormat.last
        } else {
            return territory.availableFormats?.numberFormat.first(where: formatCheck(format:)) ?? territory.availableFormats?.numberFormat.last
        }
    }
    
    func formatCheck(format: PhoneNumberMetadata.NumberFormat) -> Bool {
        guard let leading = format.leadingDigits?.stringValue else { return false }
        return hasMatch("^(\(leading)")
    }
}

// MARK: - Type -
/// PhoneNumberFormatter loads a JSON file with the rules of formatting, it should be used and then thrown away when no longer needed.
/// It's primary job is to return a PhoneNumber struct.
public struct PhoneNumberFormatter: Sendable {
    private let territories: [String: PhoneNumberMetadata.Territory]
    private let codes: [String: String]
    
    public init() throws {
        guard let jsonDataURL = Bundle.module.url(forResource: "phoneNumberMetaData", withExtension: "json") else { throw URLError(.fileDoesNotExist) }
        let jsonData = try Data(contentsOf: jsonDataURL)
        
        let formatter = try JSONDecoder().decode(PhoneNumberMetadata.self, from: jsonData)
        
        var jsonTerritoies: [String: PhoneNumberMetadata.Territory] = [:]
        var jsonCodes: [String: String] = [:]
        
        formatter.phoneNumberMetadata.territories.territory.forEach {
            jsonTerritoies[$0.id] = $0
            jsonCodes[$0.countryCode] = $0.id
        }
        
        self.territories = jsonTerritoies
        self.codes = jsonCodes
    }
    
    public func format(_ telephoneString: String) -> PhoneNumber? {
        let normalized = telephoneString.replacing("\\D", with: "")
        
        for index in (1...3).reversed() {
            guard let country = codes[String(normalized.prefix(index))] else { continue }
            return format(number: normalized, country: country)
        }
        
        return nil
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



