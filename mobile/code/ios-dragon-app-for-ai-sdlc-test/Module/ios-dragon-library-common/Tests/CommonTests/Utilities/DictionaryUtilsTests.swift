//
//  DictionaryUtilsTests.swift
//  Common
//
//  Created by Ethan on 2025/8/28.
//

import Testing
import Common

@Suite("DictionaryUtilsTests")
class DictionaryUtilsTests {

    @Test
    func testAdd() {
        var dict: [String: String] = ["key1": "value1", "key2": "value2", "key3": "value3"]
        let dict2: [String: String] = ["key2": "value222", "key4": "value4"]
        let result = dict + dict2
        #expect(dict.count == 3)
        #expect(result["key2"] == "value222")
        #expect(result.count == 4)
        #expect(dict["key3"] == "value3")

        dict += dict2
        #expect(result.count == 4)
        #expect(dict["key4"] == "value4")
    }
}
