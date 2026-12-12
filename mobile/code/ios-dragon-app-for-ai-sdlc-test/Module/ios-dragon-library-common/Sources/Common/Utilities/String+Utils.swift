//
//  String+Utils.swift
//  Common
//
//  Created by Sebastian Dombrowski on 8/15/25.
//

import Foundation
import CryptoKit

let CNPhoneNumberLength: Int = 11
let CNPhoneNumberPrefix: String = "86"

extension String {
    public func nilIfEmpty() -> String? {
        isEmpty ? nil : self
    }
    
    public func nilIfBlank() -> String? {
        trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? nil : self
    }
    
    public func isBlank() -> Bool {
        trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }
    
    public func toUrl() -> URL? {
        return URL(string: self)
    }
    
    /// Validates if the string is a valid email address.
    /// - Parameter strict: If true, uses strict RFC-compliant validation. If false, uses a more lenient pattern.
    /// - Returns: True if the string is a valid email address.
    public func isValidEmail(strict: Bool = false) -> Bool {
        let strictPattern = #"^(?:[A-Za-z0-9!#$%\&'*+/=?\^_`{|}~-]+(?:\.[A-Za-z0-9!#$%\&'*+/=?\^_`{|}~-]+)*|"(?:[\x01-\x08\x0b\x0c\x0e-\x1f\x21\x23-\x5b\x5d-\x7f]|\\[\x01-\x09\x0b\x0c\x0e-\x7f])*")@(?:(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\.)+[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?|\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[A-Za-z0-9-]*[A-Za-z0-9]:(?:[\x01-\x08\x0b\x0c\x0e-\x1f\x21-\x5a\x53-\x7f]|\\[\x01-\x09\x0b\x0c\x0e-\x7f])+)\])$"#

        let laxPattern = #"^.+@([A-Za-z0-9-]+\.)+[A-Za-z]{2}[A-Za-z]*$"#

        let pattern = strict ? strictPattern : laxPattern

        guard let regex = try? NSRegularExpression(pattern: pattern, options: []) else {
            return false
        }

        let range = NSRange(location: 0, length: self.utf16.count)
        return regex.numberOfMatches(in: self, options: .anchored, range: range) > 0
    }
    
    public var isValidEnrolledName: Bool {
        let pattern = "^[\\u4e00-\\u9fa5a-zA-Z]+$"
        guard let regex = try? NSRegularExpression(pattern: pattern, options: []) else {
            return false
        }

        let range = NSRange(location: 0, length: self.utf16.count)
        return regex.firstMatch(in: self, options: [], range: range) != nil
    }
    
    /// Masks an email address, showing only the first N characters of the local part.
    /// - Parameter visibleCharacters: Number of characters to show from the local part before masking.
    /// - Returns: A masked email string (e.g., "jm•••@marriott.com") or a default masked string if invalid.
    public func maskedEmail(showingFirst visibleCharacters: Int = 2) -> String {
        let secureSymbols = "•••"
        let defaultSecureEmail = "\(secureSymbols)@\(secureSymbols).\(secureSymbols)"

        guard self.isValidEmail(strict: false) else {
            return defaultSecureEmail
        }

        let components = self.components(separatedBy: "@")
        guard components.count == 2,
              let localPart = components.first,
              let domain = components.last else {
            return defaultSecureEmail
        }

        guard localPart.count >= visibleCharacters else {
            return defaultSecureEmail
        }

        let visiblePrefix = String(localPart.prefix(visibleCharacters))
        return "\(visiblePrefix)\(secureSymbols)@\(domain)"
    }
    
    public var isValidEmail: Bool {
        isValidEmail()
    }
    
    public var maskedEmail: String {
        guard isValidEmail && !isBlank() else { return self }
        return maskedEmail()
    }
    
    public var formattedCNPhoneWithoutPrefix: String {
        var phoneString: String = self
        if hasPrefix(CNPhoneNumberPrefix) {
            phoneString.removeFirst(CNPhoneNumberPrefix.count)
        }
        return phoneString.filter({ $0.isNumber })
    }
    
    public var formattedStringForCNPhone: String {
        let characterSet: CharacterSet = .init(charactersIn: self)
        let validNumCharacterSet: CharacterSet = .init(charactersIn: "0123456789+")

        // If the username is >= 11, i.e the length of CN phone # and numeric, assume its a CN phone and format it by
        // removing "+" and adding chinaDailingPrefix "86" or else return as is
        if count >= CNPhoneNumberLength && validNumCharacterSet.isSuperset(of: characterSet) {
            let validNumber: String = replacingOccurrences(of: "+", with: "")
            return validNumber.count == CNPhoneNumberLength ? "\(CNPhoneNumberPrefix)\(validNumber)" : validNumber
        }
        return self
    }
    
    public var formattedLoginUserName: String {
        isValidEmail ? self : formattedStringForCNPhone
    }
    
    public var isValidCNPhoneNumber: Bool {
        formattedCNPhoneWithoutPrefix.count == 11
    }
    
    public var messageWithoutHTMLTags: String {
        stripHTMLTags(using: "<.*?>")
    }
    
    public func stripHTMLTags(using regexPattern: String) -> String {
        do {
            let regex: NSRegularExpression = try .init(pattern: regexPattern, options: .caseInsensitive)
            let range: NSRange = .init(location: 0, length: utf16.count)
            return regex.stringByReplacingMatches(in: self, options: [], range: range, withTemplate: "")
        } catch {
            return self
        }
    }
    
    public var maskedMemberId: String {
        guard count > 4 else { return self }
        let lastFour: Substring = suffix(4)
        let mask: String = .init(repeating: "*", count: count - 4)
        return mask + lastFour
    }
    
    public var containsChineseCharacters: Bool {
        range(of: "\\p{Han}", options: .regularExpression) != nil
	}
    public func maskingMiddle(prefix: Int = 4, suffix: Int = 4) -> String {
        guard prefix + suffix < count else { return self }
        let length = count - prefix - suffix
        return String(
            self.prefix(prefix) + Substring(repeating: Character("*"), count: length) + self.suffix(suffix)
        )
    }
    
    public func spaced(every n: Int) -> String {
        self
            .enumerated()
            .map { index, character in
                let digit = String(character)
                /// After every nth digit, add a space
                return index % n == 0 && index != 0 ? " " + digit : digit
            }
            .joined()
    }
}

extension Optional where Wrapped == String {
    public func toUrl() -> URL? {
        if let str = self {
            return URL(string: str)
        } else {
            return nil
        }
    }
}

public extension String {
    
    var md5: String {
        guard let data = self.data(using: .utf8) else { return "" }
        let digest = Insecure.MD5.hash(data: data)
        return digest.map { String(format: "%02hhx", $0) }.joined()
    }
}

public extension String {
    var isBase64Encoded: Bool {
        let pattern = "^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)?$"
        guard let regex = try? Regex(pattern) else { return false }
        return wholeMatch(of: regex) != nil
    }
    
    var base64DecodedNoWrap: Self {
        let options = Data.Base64DecodingOptions.ignoreUnknownCharacters
        guard let data = Data(base64Encoded: self, options: options) else { return self }
        return String(data: data, encoding: .utf8) ?? self
    }
}

extension String {
    /// Percent encodes a `String`
    /// - Parameter value: the `String` to be encoded
    /// - Returns: The percent encoded `String`, empty if encoding failed
    public func urlEncode() -> String? {
        let unreserved = "-._~"
        let allowed = NSMutableCharacterSet.alphanumeric()
        allowed.addCharacters(in: unreserved)
        return self.addingPercentEncoding(withAllowedCharacters: allowed as CharacterSet)
    }
    
    /// Percent decodes a `String`
    /// - Parameter value: the `String` to be decoded
    /// - Returns: The percent decoded `String`, empty if decoding failed
    public init?(urlDecoding encoded: String) {
        if let result = encoded.removingPercentEncoding {
            self = result
        } else {
            return nil
        }
    }
}
