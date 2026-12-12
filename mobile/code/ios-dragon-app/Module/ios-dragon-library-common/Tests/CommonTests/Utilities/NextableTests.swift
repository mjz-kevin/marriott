//
//  NextableTests.swift
//  Common
//
//  Created by Ethan on 2025/11/6.
//

import Testing
import Common
import Foundation

@Suite("OptionalUtilsTests")
struct NextableTests {

    private struct User: Nextable {
        var name: String?
        var email: String?
    }

    @Test func testAlsoAny() {
        let user = User().also {
            $0.name = "devxoul"
            $0.email = "devxoul@gmail.com"
        }
        #expect(user.name == "devxoul")
        #expect(user.email == "devxoul@gmail.com")
    }

    @Test func testAlsoArray() {
        #expect([1, 2, 3].also { $0.append(4) } == [1,2,3,4])
    }

    @Test func testAlsoDictionary() {
        let dict = ["Korea": "Seoul", "Japan": "Tokyo"].also { $0["China"] = "Beijing" }
        #expect(dict == ["Korea": "Seoul", "Japan": "Tokyo", "China": "Beijing"])
    }

    @Test func testAlsoSet() {
        let set = Set(["A", "B", "C"]).also { $0.insert("D") }
        #expect(set == ["A", "B", "C", "D"])
    }

    @Test func testRunArray() {
        let array = ["B", "C", "A"]
            .also { $0.append("D") }
            .run { $0.sorted() }
        #expect(array == ["A", "B", "C", "D"])
    }
}
