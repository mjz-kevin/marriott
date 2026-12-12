//
//  OptionalUtilsTests.swift
//  Common
//
//  Created by Ethan on 2025/8/15.
//

import Testing
import Common

@Suite("OptionalUtilsTests")
struct OptionalUtilsTests {
    
    @Test func testSafeLet() {
        let aInt: Int? = 3
        let bInt: Int? = 5
        let cInt: Int? = 10
        let dInt: Int? = 20
        let aDouble: Double? = 2.3
        let aString: String? = "abc"
        let defaultString = "default"
        let threshold1 = 0
        let threshold2 = 200
        #expect(safeLet(aInt, aDouble) { Double($0) + $1 } == 5.3)
        #expect(safeLet(aInt, aDouble, aString) {
            ($0 > threshold1 && Int($1) > threshold1) ? $2 : defaultString
        } == "abc")
        #expect(safeLet(aInt, aDouble, aString) {
            ($0 > threshold1 && Int($1) > threshold1) ? $2 : defaultString
        } == "abc")
        #expect(safeLet(aString, aInt, bInt, cInt, dInt) {
            ($1 * $2 * $3 * $4 > threshold2) ? $0 : defaultString
        } == "abc")
    }
}
