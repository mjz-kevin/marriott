//
//  StringKeywordFilterTests.swift
//  Common
//
//  Created by bma845 on 2026/3/9.
//

import Testing
@testable import Common

// Test keywords
private let keyword = "关键词"
private let keywords = [
    keyword,
    "敏感词",
    "中华民国",
    "罂粟",
    "鸦片",
    "邪教",
    "新型毒品",
    "反华",
    "恐怖组织",
    "法轮功",
    "东亚病夫",
    "arunachai pradesh",
    "色情",
    "自杀",
    "suicide",
    "大麻",
    "反动",
    "racial"
]

// MARK: - Normalization

struct StringKeywordFilterTests {

    /// Plain keyword normalizes to itself.
    @Test func plainKeywordUnchanged() {
        #expect(keyword.normalizedForKeywordMatch() == keyword)
    }

    /// Whitespace and newlines are stripped.
    @Test func whitespaceAndNewlinesStripped() {
        #expect("关 键 词".normalizedForKeywordMatch() == keyword)
        #expect("关  键  词".normalizedForKeywordMatch() == keyword)
        #expect("关\t键\t词".normalizedForKeywordMatch() == keyword)
        #expect("关\n键\n词".normalizedForKeywordMatch() == keyword)
        #expect(" 关键词 ".normalizedForKeywordMatch() == keyword)
    }

    /// Punctuation (non-CJK) is stripped.
    @Test func commaAndPunctuationStripped() {
        #expect("关,键,词".normalizedForKeywordMatch() == keyword)
        #expect("关，键，词".normalizedForKeywordMatch() == keyword)
        #expect("关.键.词".normalizedForKeywordMatch() == keyword)
        #expect("关。键。词".normalizedForKeywordMatch() == keyword)
        #expect("关·键·词".normalizedForKeywordMatch() == keyword)
        #expect("关、键、词".normalizedForKeywordMatch() == keyword)
    }

    @Test func fullWidthSpaceStripped() {
        #expect("关　键　词".normalizedForKeywordMatch() == keyword)
    }

    @Test func symbolsStripped() {
        #expect("关_键_词".normalizedForKeywordMatch() == keyword)
        #expect("关-键-词".normalizedForKeywordMatch() == keyword)
        #expect("关－键－词".normalizedForKeywordMatch() == keyword)
        #expect("关|键|词".normalizedForKeywordMatch() == keyword)
        #expect("关｜键｜词".normalizedForKeywordMatch() == keyword)
        #expect("关*键*词".normalizedForKeywordMatch() == keyword)
        #expect("关＊键＊词".normalizedForKeywordMatch() == keyword)
        #expect("关~键~词".normalizedForKeywordMatch() == keyword)
        #expect("关～键～词".normalizedForKeywordMatch() == keyword)
        #expect("关@键@词".normalizedForKeywordMatch() == keyword)
        #expect("关＠键＠词".normalizedForKeywordMatch() == keyword)
        #expect("关#键#词".normalizedForKeywordMatch() == keyword)
        #expect("关＃键＃词".normalizedForKeywordMatch() == keyword)
    }

    @Test func bracketsStripped() {
        #expect("关(键)词".normalizedForKeywordMatch() == keyword)
        #expect("关（键）词".normalizedForKeywordMatch() == keyword)
        #expect("关[键]词".normalizedForKeywordMatch() == keyword)
        #expect("关［键］词".normalizedForKeywordMatch() == keyword)
        #expect("关【键】词".normalizedForKeywordMatch() == keyword)
        #expect("关{键}词".normalizedForKeywordMatch() == keyword)
        #expect("关｛键｝词".normalizedForKeywordMatch() == keyword)
    }

    /// Digits are stripped; ASCII letters are kept with Chinese.
    @Test func latinPreservedDigitsStripped() {
        #expect("关a键b词".normalizedForKeywordMatch() == "关a键b词")
        #expect("关1键2词".normalizedForKeywordMatch() == keyword)
        #expect("关a键1词".normalizedForKeywordMatch() == "关a键词")
    }

    /// Mixed punctuation and whitespace normalize to the Chinese keyword only.
    @Test func mixedNonChineseStripped() {
        #expect("关 ,.·、　_－|*~@#（）【】 键 词".normalizedForKeywordMatch() == keyword)
    }
}

// MARK: - Emoji blocks (each range from String+KeywordFilter)

struct EmojiNormalizationTests {

    /// Emoticons (U+1F600–1F64F): 😀 😂 🎉
    @Test func emoticonsStripped() {
        let s = "关\u{1F600}键\u{1F602}词"  // 😀 😂
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Miscellaneous Symbols and Pictographs (U+1F300–1F5FF): 🌟 🔥 📌
    @Test func miscSymbolsAndPictographsStripped() {
        let s = "关\u{1F31F}键\u{1F525}词"  // 🌟 🔥
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Supplemental Symbols and Pictographs (U+1F900–1F9FF): 🤩 🧩
    @Test func supplementalPictographsStripped() {
        let s = "关\u{1F929}键\u{1F9E9}词"  // 🤩 🧩
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Flags / regional indicators (U+1F1E0–1F1FF): 🇺 🇸
    @Test func regionalIndicatorsStripped() {
        let s = "关\u{1F1FA}\u{1F1F8}键词"  // 🇺🇸
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Miscellaneous Symbols (U+2600–26FF): ☀ ✔ ✖
    @Test func miscellaneousSymbolsStripped() {
        let s = "关\u{2600}键\u{2714}词"  // ☀ ✔
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Dingbats (U+2700–27BF): ✂ ✉ ✏
    @Test func dingbatsStripped() {
        let s = "关\u{2702}键\u{2709}词"  // ✂ ✉
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Chess Symbols etc. (U+1FA00–1FA6F)
    @Test func chessSymbolsStripped() {
        let s = "关\u{1FA00}键\u{1FA10}词"
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Symbols and Pictographs Extended-A (U+1FA70–1FAFF): e.g. 🩷
    @Test func extendedPictographsStripped() {
        let s = "关\u{1FA75}键\u{1FA77}词"
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Variation Selectors (U+FE00–FE0F): used in emoji presentation
    @Test func variationSelectorsStripped() {
        let s = "关\u{FE00}键\u{FE0F}词"
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Zero-width joiner (U+200D): part of multi-codepoint emoji
    @Test func zeroWidthJoinerStripped() {
        let s = "关\u{200D}键\u{200D}词"
        #expect(s.normalizedForKeywordMatch() == keyword)
    }

    /// Multiple emoji from different blocks in one string.
    @Test func multipleEmojiBlocksStripped() {
        let s = "关\u{1F600}\u{1F31F}\u{2600}键\u{1F525}\u{2702}词"
        #expect(s.normalizedForKeywordMatch() == keyword)
    }
}

// MARK: - Emoji literals (readable emoji in source)

struct EmojiLiteralTests {

    @Test func normalization_faceEmoji() {
        #expect("关😀键😂词🎉".normalizedForKeywordMatch() == keyword)
    }

    @Test func normalization_symbolEmoji() {
        #expect("关🌟键🔥词☀️".normalizedForKeywordMatch() == keyword)
    }

    @Test func normalization_mixedEmojiLiterals() {
        #expect("关🤩键✔️词✂️".normalizedForKeywordMatch() == keyword)
    }

    @Test func containsFilteredKeyword_faceEmoji() {
        #expect("一段关😀键😂词🎉内容".containsFilteredKeyword(from: keywords))
    }

    @Test func containsFilteredKeyword_symbolEmoji() {
        #expect("关🌟键🔥词".containsFilteredKeyword(from: keywords))
    }

    @Test func containsFilteredKeyword_secondKeywordWithEmoji() {
        #expect("敏😀感😂词".containsFilteredKeyword(from: keywords))
    }
}

// MARK: - containsFilteredKeyword

struct ContainsFilteredKeywordTests {

    @Test func directMatch() {
        #expect("一段关键词内容".containsFilteredKeyword(from: keywords))
        #expect("关键词".containsFilteredKeyword(from: keywords))
    }

    @Test func noMatch() {
        #expect(!"正常内容".containsFilteredKeyword(from: keywords))
        #expect(!"关健词".containsFilteredKeyword(from: keywords))  // different 健
    }

    @Test func emptyKeywordsReturnsFalse() {
        #expect(!"任何文字".containsFilteredKeyword(from: []))
    }

    @Test func emptyStringReturnsFalse() {
        #expect(!"".containsFilteredKeyword(from: keywords))
    }

    @Test func withSpacesDetected() {
        #expect("关 键 词".containsFilteredKeyword(from: keywords))
    }

    @Test func withCommasDetected() {
        #expect("关，键，词".containsFilteredKeyword(from: keywords))
    }

    @Test func withEmojiDetected() {
        #expect("关\u{1F600}键\u{1F600}词".containsFilteredKeyword(from: keywords))
    }

    @Test func withLatinInsertedNotMatched() {
        // Latin between CJK breaks contiguity; normalization no longer folds letters out.
        #expect(!"关a键b词".containsFilteredKeyword(from: keywords))
    }

    @Test func englishAdjacentToChineseKeywordDetected() {
        #expect("note关键词review".containsFilteredKeyword(from: keywords))
        #expect("关键词API".containsFilteredKeyword(from: keywords))
    }

    @Test func secondKeywordDetected() {
        #expect("含有敏感词".containsFilteredKeyword(from: keywords))
        #expect("敏　感　词".containsFilteredKeyword(from: keywords))
    }

    @Test func multipleNonChineseInsertedDetected() {
        #expect("关 ,·\u{1F31F} 键 @#\u{2600} 词".containsFilteredKeyword(from: keywords))
    }

    /// Spot-check entries from the shared `keywords` list (spacing, emoji, mixed ASCII).
    @Test func expandedKeywordListRepresentativeMatches() {
        #expect("中 华 民 国".containsFilteredKeyword(from: keywords))
        #expect("鸦、片".containsFilteredKeyword(from: keywords))
        #expect("邪\u{1F600}教".containsFilteredKeyword(from: keywords))
        #expect("新 ,· 型 毒 品".containsFilteredKeyword(from: keywords))
        #expect("恐 怖 组 织".containsFilteredKeyword(from: keywords))
        #expect("法_轮_功".containsFilteredKeyword(from: keywords))
        #expect("东😀亚病夫".containsFilteredKeyword(from: keywords))
        #expect("反·华".containsFilteredKeyword(from: keywords))
        #expect("罂 粟".containsFilteredKeyword(from: keywords))
        #expect("色　情".containsFilteredKeyword(from: keywords))
        #expect("自-杀倾向".containsFilteredKeyword(from: keywords))
        #expect("大@麻".containsFilteredKeyword(from: keywords))
        #expect("反…动".containsFilteredKeyword(from: keywords))
    }
}

// MARK: - English keywords (`suicide`, `racial`, spaced `arunachai pradesh`)

struct EnglishKeywordFilterTests {

    private static let spacedListKeyword = "arunachai praDesh"

    @Test func spacedEnglishListEntryNormalizesToContiguousLetters() {
        #expect(Self.spacedListKeyword.normalizedForKeywordMatch() == "arunachaipradesh")
        #expect("arunachai\t\r\n  pradesh".normalizedForKeywordMatch() == "arunachaipradesh")
        #expect("arunachai---pradesh".normalizedForKeywordMatch() == "arunachaipradesh")
        #expect("arunachai … pradesh".normalizedForKeywordMatch() == "arunachaipradesh")
        #expect("Arunachai  \t Pradesh".normalizedForKeywordMatch() == "arunachaipradesh")
        #expect("arunachai\u{00A0}pradesh".normalizedForKeywordMatch() == "arunachaipradesh")
    }

    @Test func spacedEnglishKeywordMatchesAcrossWhitespaceAndPunctuation() {
        #expect("Discuss arunachai pradesh dispute".containsFilteredKeyword(from: keywords))
        #expect("ARUNACHAI  \t PRADESH".containsFilteredKeyword(from: keywords))
        #expect("arunachaiPRADESH".containsFilteredKeyword(from: keywords))
        #expect("arunachai…Pradesh".containsFilteredKeyword(from: keywords))
        #expect("see arunachai\u{00A0}pradesh map".containsFilteredKeyword(from: keywords))
        #expect("边缘arunachai pradesh话题".containsFilteredKeyword(from: keywords))
    }

    @Test func spacedEnglishKeywordDoesNotMatchWhenOnlyHalfThePhraseAppears() {
        #expect(!"only arunachai here".containsFilteredKeyword(from: keywords))
        #expect(!"only pradesh here".containsFilteredKeyword(from: keywords))
    }

    @Test func suicideEnglishKeywordVariations() {
        #expect("risk of suicide".containsFilteredKeyword(from: keywords))
        #expect("SUICIDE prevention".containsFilteredKeyword(from: keywords))
        #expect("sui\u{1F525}cide note".containsFilteredKeyword(from: keywords))
    }

    @Test func racialEnglishKeywordVariations() {
        #expect("racial discrimination".containsFilteredKeyword(from: keywords))
        #expect("RACIAL bias".containsFilteredKeyword(from: keywords))
        #expect("r-a-c-i-a-l".containsFilteredKeyword(from: keywords))
        #expect("r\u{200B}acial slur".containsFilteredKeyword(from: keywords))
    }
}

// MARK: - isSimplifiedChineseSearchInput

struct SimplifiedChineseSearchInputTests {

    @Test func acceptsSimplifiedChineseQuery() {
        #expect("台北".isSimplifiedChineseSearchInput)
        #expect("台中".isSimplifiedChineseSearchInput)
        #expect("上海".isSimplifiedChineseSearchInput)
    }

    @Test func acceptsSimplifiedChineseAfterRemovingSpaces() {
        #expect(" 台 北 ".isSimplifiedChineseSearchInput)
        #expect("台　北".isSimplifiedChineseSearchInput)
    }

    @Test func rejectsInputWithNonChineseCharactersAfterRemovingSpaces() {
        #expect(!"台，北".isSimplifiedChineseSearchInput)
        #expect(!"台😀北".isSimplifiedChineseSearchInput)
        #expect(!"台北123".isSimplifiedChineseSearchInput)
        #expect(!"台-北".isSimplifiedChineseSearchInput)
        #expect(!"台\n北".isSimplifiedChineseSearchInput)
        #expect(!"台\t北".isSimplifiedChineseSearchInput)
    }

    @Test func rejectsEmptyOrNonChineseOnlyInput() {
        #expect(!"".isSimplifiedChineseSearchInput)
        #expect(!"   ".isSimplifiedChineseSearchInput)
        #expect(!" ,.·、　".isSimplifiedChineseSearchInput)
        #expect(!"12345".isSimplifiedChineseSearchInput)
    }

    @Test func rejectsEnglishAndPinyinInput() {
        #expect(!"taipei".isSimplifiedChineseSearchInput)
        #expect(!"Taipei".isSimplifiedChineseSearchInput)
        #expect(!"taibei".isSimplifiedChineseSearchInput)
    }

    @Test func rejectsTraditionalChineseWithTaiCharacter() {
        #expect(!"臺北".isSimplifiedChineseSearchInput)
        #expect(!"臺中".isSimplifiedChineseSearchInput)
    }

    @Test func rejectsMixedChineseAndAsciiLetters() {
        #expect(!"台北taipei".isSimplifiedChineseSearchInput)
        #expect(!"关键词API".isSimplifiedChineseSearchInput)
        #expect(!"关a键".isSimplifiedChineseSearchInput)
    }
}

// MARK: - Edge cases

struct EdgeCaseTests {

    @Test func keywordAsSubstringOfLongerWord() {
        #expect("关键词汇".containsFilteredKeyword(from: keywords))
    }

    @Test func punctuationAndDigitsStrippedAsciiLettersKept() {
        #expect(" ,.·、　abc123".normalizedForKeywordMatch() == "abc")
    }

    @Test func englishKeywordWithSeparatorsDetected() {
        let englishKeywords = ["spam"]
        #expect("s-p-a-m offer".containsFilteredKeyword(from: englishKeywords))
        #expect("buy SPAM now".containsFilteredKeyword(from: englishKeywords))
    }

    @Test func singleCharacterKeyword() {
        let single = ["测"]
        #expect("测".containsFilteredKeyword(from: single))
        #expect("测 试".containsFilteredKeyword(from: single))
        #expect("测\u{1F600}试".containsFilteredKeyword(from: single))
    }
}

