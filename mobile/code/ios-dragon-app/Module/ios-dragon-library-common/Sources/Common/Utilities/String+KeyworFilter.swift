//
//  String+KeywordFilter.swift
//  Common
//
//  Created by bma845 on 2026/3/9.
//

import Foundation

///
/// This `String` extension detects sensitive keywords by reducing the input to
/// Chinese (CJK) and ASCII English letters before matching. Spaces, emoji,
/// punctuation, digits, and other characters are removed, so bypass
/// attempts are handled without maintaining a list of bypass symbols.
///
public extension String {

    // MARK: - Allowed character sets

    /// CJK ideograph ranges used for Chinese normalization.
    /// Built once at load time.
    private static let chineseCharacterSet: CharacterSet = {
        var set = CharacterSet()
        func insertRange(_ lower: UInt32, _ upper: UInt32) {
            guard let lo = Unicode.Scalar(lower), let hi = Unicode.Scalar(upper) else { return }
            set.insert(charactersIn: lo...hi)
        }
        insertRange(0x3400, 0x4DBF)   // CJK Unified Ideographs Extension A
        insertRange(0x4E00, 0x9FFF)   // CJK Unified Ideographs
        insertRange(0xF900, 0xFAFF)   // CJK Compatibility Ideographs
        return set
    }()

    /// ASCII English letters (A–Z, a–z).
    private static let asciiEnglishLetterCharacterSet = CharacterSet(
        charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
    )

    /// Regular and full-width spaces removed for simplified Chinese search validation.
    private static let removableSearchSpaceCharacterSet: CharacterSet = {
        var set = CharacterSet()
        set.insert(charactersIn: "\u{0020}") // half-width space
        set.insert(charactersIn: "\u{3000}") // full-width space
        return set
    }()

    /// Chinese plus ASCII English letters allowed for keyword matching.
    private static let keywordMatchAllowedCharacterSet: CharacterSet = {
        var set = chineseCharacterSet
        set.formUnion(asciiEnglishLetterCharacterSet)
        return set
    }()

    /// Returns the string with only Chinese (CJK) and ASCII English letters kept.
    /// Use for keyword matching only; not for display.
    /// Strips spaces, emoji, punctuation, numbers, and any other disallowed characters.
    func normalizedForKeywordMatch() -> String {
        let filtered = unicodeScalars.filter { Self.keywordMatchAllowedCharacterSet.contains($0) }
            
        return String(filtered).lowercased()
    }

    /// Returns `true` if this string (after normalization) contains any of the given forbidden keywords.
    /// Keywords are normalized the same way as the receiver. Bypass attempts such as
    /// "关 键 词" or "关😀键😀词" still match; inserting English letters between Chinese characters
    /// (e.g. "关a键b词") breaks contiguity and no longer matches "关键词", vice versa.
    ///
    /// - Parameter keywords: Forbidden keywords (Chinese, English, or mixed).
    /// - Returns: `true` if the normalized string contains any normalized keyword.
    func containsFilteredKeyword(from keywords: [String]) -> Bool {
        let normalizedKeywords = keywords.map { $0.normalizedForKeywordMatch() }
            .filter { !$0.isEmpty }
        guard !normalizedKeywords.isEmpty else { return false }
        let normalizedText = normalizedForKeywordMatch()
        for keyword in normalizedKeywords {
            if normalizedText.contains(keyword) {
                return true
            }
        }
        return false
    }

    /// Returns `true` when the input should be treated as Simplified Chinese search text.
    /// Regular and full-width spaces are removed first; every remaining character must be a
    /// simplified Chinese ideograph. Newlines, tabs, English, pinyin, punctuation, emoji,
    /// digits, and Traditional Chinese inputs (e.g. 臺北) return `false`.
    var isSimplifiedChineseSearchInput: Bool {
        let content = String(unicodeScalars.filter { !Self.removableSearchSpaceCharacterSet.contains($0) })
        guard !content.isEmpty else { return false }
        guard !content.contains("臺") else { return false }
        return content.unicodeScalars.allSatisfy { Self.chineseCharacterSet.contains($0) }
    }
}
