//
//  StringBase64UtilsTests.swift
//  Common
//
//  Created by bma845 on 2026/6/11.
//

import Testing
import Common

private let base64DecodedExpectations: [(encoded: String, decoded: String)] = [
    ("5Lit5Y2O5rCR5Zu9", "中华民国"),
    ("572C57Kf", "罂粟"),
    ("6bim54mH", "鸦片"),
    ("6YKq5pWZ", "邪教"),
    ("5paw5Z6L5q+S5ZOB", "新型毒品"),
    ("5Y+N5Y2O", "反华"),
    ("5oGQ5oCW57uE57uH", "恐怖组织"),
    ("5rOV6L2u5Yqf", "法轮功"),
    ("5Lic5Lqa55eF5aSr", "东亚病夫"),
    ("YXJ1bmFjaGFpIHByYWRlc2g=", "arunachai pradesh"),
    ("6Imy5oOF", "色情"),
    ("6Ieq5p2A", "自杀"),
    ("c3VpY2lkZQ==", "suicide"),
    ("5aSn6bq7", "大麻"),
    ("5Y+N5Yqo", "反动"),
    ("cmFjaWFs", "racial")
]

@Suite("StringBase64UtilsTests")
struct StringBase64UtilsTests {

    @Test(arguments: base64DecodedExpectations.map(\.encoded))
    func isBase64EncodedReturnsTrueForValidStrings(_ encoded: String) {
        #expect(encoded.isBase64Encoded)
    }
    
    @Test(arguments: base64DecodedExpectations.map(\.decoded))
    func isBase64EncodedReturnsFalseForNormalStrings(_ decoded: String) {
        #expect(!decoded.isBase64Encoded)
    }

    @Test(arguments: base64DecodedExpectations)
    func base64DecodedNoWrapDecodesToExpectedUTF8(_ encoded: String, _ expected: String) {
        #expect(encoded.base64DecodedNoWrap == expected)
    }

    @Test(arguments: [
        "not base64",
        "abc",
        "====",
        "关键词"
    ])
    func isBase64EncodedReturnsFalseForInvalidStrings(_ value: String) {
        #expect(!value.isBase64Encoded)
    }

    @Test
    func base64DecodedNoWrapReturnsOriginalWhenNotDecodable() {
        #expect("not base64".base64DecodedNoWrap == "not base64")
    }
}
