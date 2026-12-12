//
//  ArrayUtilsTests.swift
//  Common
//
//  Created by Ethan on 2025/6/4.
//

import Testing
import Foundation

@Suite("ArrayUtilsTests")
struct ArrayUtilsTests {
    
    @Test
    func testDetectNone() {
        let array = [0,1,2,3,4,5,6,7,8]
        #expect(array[safe: 0] == 0)
        #expect(array[safe: 1] == 1)
        #expect(array[safe: -1] == nil)
        #expect(array[safe: 8] == 8)
        #expect(array[safe: 9] == nil)
        let emptyArray = [Int]()
        #expect(emptyArray[safe: 0] == nil)
        #expect(emptyArray[safe: -1] == nil)
    }
}
