//
//  SafeDecoderTests.swift
//  MBoxes
//
//  Created by Ethan on 2025/8/29.
//

import Foundation
import Testing
import MBoxes

@Suite("SafeDecoderTests")
class SafeDecoderTests {
    
    let decoder = JSONDecoder.testDecoder

    @Test
    func testURL() throws {
        struct TestClass: Codable {
            let url: URL?
            let string: String?
            let myUrl: URL
        }
        try decode(json: ["url": "I'm not a URL", "myUrl": " marriottcn://deepLink/listing "], type: TestClass.self) { obj in
            #expect(obj.url == nil)
            #expect(obj.string == nil)
            #expect(obj.myUrl.absoluteString == "marriottcn://deepLink/listing")
        }
        
        try decode(json: ["url": "marriottcn://deepLink/listing?name=\("中国")", "myUrl": " marriottcn://deepLink/listing "], type: TestClass.self) { obj in
            #expect(obj.url == nil)
            #expect(obj.string == nil)
            #expect(obj.myUrl.absoluteString == "marriottcn://deepLink/listing")
        }

        try decode(json: ["url": " marriottcn://deepLink/listing ", "string": "some String", "myUrl": " marriottcn://deepLink/listing "], type: TestClass.self) { obj in
            #expect(obj.url?.absoluteString == "marriottcn://deepLink/listing")
            #expect(obj.string != nil)
            #expect(obj.myUrl.absoluteString == "marriottcn://deepLink/listing")
        }
    }
    
    @Test
    func testInt() throws {
        struct TestClass: Codable {
            let value: Int
            let optional: Int?
            let array: [Int]
            let optionalArray: [Int]?
        }
        try decode(json: ["value": 1, "optional": 1, "array": [1,2,3], "optionalArray": [1,2,3]], type: TestClass.self) { obj in
            #expect(obj.value == 1)
            #expect(obj.optional == 1)
            #expect(obj.array == [1,2,3])
            #expect(obj.optionalArray == [1,2,3])
        }
        try decode(json: ["value": "1", "array": ["1", 2, "3"]], type: TestClass.self) { obj in
            #expect(obj.value == 1)
            #expect(obj.optional == nil)
            #expect(obj.array == [1,2,3])
            #expect(obj.optionalArray == nil)
        }
    }
    
    @Test
    func testString() throws {
        struct TestClass: Codable {
            let value: String
            let optional: String?
        }
        try decode(json: ["value": "a"], type: TestClass.self) { obj in
            #expect(obj.value == "a")
            #expect(obj.optional == nil)
        }
    }
    
    @Test
    func testBool() throws {
        struct TestClass: Codable {
            let value: Bool
            let optional: Bool?
        }
        try decode(json: ["value": true, "optional": true], type: TestClass.self) { obj in
            #expect(obj.value == true)
            #expect(obj.optional == true)
        }
        try decode(json: ["value": false], type: TestClass.self) { obj in
            #expect(obj.value == false)
            #expect(obj.optional == nil)
        }
        try decode(json: ["value": "true"], type: TestClass.self) { obj in
            #expect(obj.value == true)
        }
        try decode(json: ["value": "True"], type: TestClass.self) { obj in
            #expect(obj.value == true)
        }
        try decode(json: ["value": "false"], type: TestClass.self) { obj in
            #expect(obj.value == false)
        }
        try decode(json: ["value": "False"], type: TestClass.self) { obj in
            #expect(obj.value == false)
        }
    }
    
    @Test
    func testEnum() throws {
        enum TestEnum: String, Codable {
            case one
            case two
        }
        struct TestClass: Codable {
            let value: TestEnum
            let optional: TestEnum?
        }
        try decode(json: ["value": "two", "optional": "two"], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.two)
            #expect(obj.optional == TestEnum.two)
        }
        try decode(json: ["value": "two"], type: TestClass.self) { obj in
            #expect(obj.optional == nil)
        }
        try decode(json: ["value": "two", "optional": "x"], type: TestClass.self) { obj in
            #expect(obj.optional == nil)
        }
        try decode(json: ["value": "two", "optional": ""], type: TestClass.self) { obj in
            #expect(obj.optional == nil)
        }
    }
    
    @Test
    func testArrayEnum() throws {
        enum TestEnum: String, Codable {
            case one
            case two
        }
        struct TestClass1: Codable {
            let array: [TestEnum]
            let arrayOptional: [TestEnum]?
        }
        try decode(json: ["array": ["one", "two", "x"], "arrayOptional": ["one", "y", "two"]], type: TestClass1.self) { obj in
            #expect(obj.array == [TestEnum.one, TestEnum.two])
            #expect(obj.arrayOptional == [TestEnum.one, TestEnum.two])
        }
        struct TestClass2: Codable {
            let array: [TestEnum?]
            let arrayOptional: [TestEnum?]?
        }
        try decode(json: ["array": ["one", "two", "x"], "arrayOptional": ["one", "y", "two"]], type: TestClass2.self) { obj in
            #expect(obj.array == [TestEnum.one, TestEnum.two, nil])
            #expect(obj.arrayOptional == [TestEnum.one, nil, TestEnum.two])
        }
    }
    
    @Test
    func testIntEnum() throws {
        enum TestEnum: Int, Codable {
            case one = 1
            case two
        }
        struct TestClass: Codable {
            let value: TestEnum
            let optional: TestEnum?
            
            enum CodingKeys: String, FallbackCodingKey {
                case value, optional
                
                func fallbackValue() -> FallbackValue {
                    switch self {
                    case .value:
                        return (true, TestEnum.one)
                    default:
                        return (false, nil)
                    }
                }
            }
        }
        try decode(json: ["value": 2], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.two)
            #expect(obj.optional == nil)
        }
        try decode(json: ["value": 2, "optional": 2], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.two)
            #expect(obj.optional == TestEnum.two)
        }
        try decode(json: ["value": "2", "optional": "2"], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.two)
            #expect(obj.optional == TestEnum.two)
        }
        try decode(json: ["value": 2, "optional": "3"], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.two)
            #expect(obj.optional == nil)
        }
        try decode(json: ["value": "x"], type: TestClass.self) { obj in
            #expect(obj.value == TestEnum.one)
        }
    }
    
    @Test
    func testDate() throws {
        struct TestClass: Codable {
            let value: Date
            let optional: Date?
        }
        try decode(json: ["value": "2025-06-30T11:59:00-04:00", "optional": "2025-06-30T11:59:00-04:00"], type: TestClass.self) { obj in
            #expect(obj.optional != nil)
        }
        try decode(json: ["value": "2025-06-30T11:59:00-04:00", "optional": ""], type: TestClass.self) { obj in
            #expect(obj.optional == nil)
        }
    }
    
    @Test
    func testArrayOfArray() throws {
        struct TestClass: Codable {
            let array: [[Int]]
        }
        try decode(json: ["array": [[1,"2",3],["1",2,"3"]]], type: TestClass.self) { obj in
            #expect(obj.array == [[1,2,3],[1,2,3]])
        }
    }
    
    @Test
    func testFallbackCodingKey() throws {
        enum TestEnum: String, Codable {
            case one
            case two
        }
        struct TestClass: Codable {
            let value: Int
            let optional: Int?
            let array: [Int]
            let enumValue: TestEnum
            
            enum CodingKeys: String, FallbackCodingKey {

                case value, optional, array, enumValue

                func fallbackValue() -> FallbackValue {
                    switch self {
                    case .value: return (true, 42)
                    case .optional: return (true, nil)
                    case .array: return (true, [])
                    case .enumValue: return (true, TestEnum.one)
                    }
                }
            }
        }
        try decode(json: [:], type: TestClass.self) { obj in
            #expect(obj.value == 42)
            #expect(obj.optional == nil)
            #expect(obj.array == [])
            #expect(obj.enumValue == .one)
        }
        try decode(json: ["value":123, "optional": "1"], type: TestClass.self) { obj in
            #expect(obj.value == 123)
            #expect(obj.optional == 1)
            #expect(obj.array == [])
        }
        try decode(json: ["optional": "x", "enumValue": "x"], type: TestClass.self) { obj in
            #expect(obj.optional == nil)
            #expect(obj.enumValue == .one)
        }
    }
    
    @Test
    func testComplexStructure() throws {
        struct RootClass: Codable {
            let object: TestClass
            let array: [TestClass]
        }
        struct TestClass: Codable {
            let value: Int
        }
        let json = ["value": "1"]
        let validation = { (obj: TestClass) in
            #expect(obj.value == 1)
        }
        try decode(json: json, type: TestClass.self) { obj in
            validation(obj)
        }
        try decode(json: [json, json], type: [TestClass].self) { obj in
            obj.forEach({ validation($0) })
        }
        try decode(json: ["object": json, "array": [json, json]], type: RootClass.self) { obj in
            validation(obj.object)
            obj.array.forEach({ validation($0) })
        }
    }
    
    private func decode<T: Codable>(json: Any, type: T.Type, validation: (_ obj: T) -> Void) throws {
        let data = try JSONSerialization.data(withJSONObject: json, options: [])
        let obj = try decoder.decode(T.self, from: data)
        validation(obj)
    }
}

private extension JSONDecoder {
    
    static var testDecoder: JSONDecoder {
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        return decoder
    }
}
