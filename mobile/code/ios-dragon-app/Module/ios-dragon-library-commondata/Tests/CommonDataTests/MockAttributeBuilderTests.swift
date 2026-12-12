//
//  MockAttributeBuilderTests.swift
//  CommonDataTests
//
//  Created by Paul Kim on 6/9/25.
//

import Testing
import Foundation
@testable import CommonData

@Suite("MockAttributeBuilder Tests")
struct MockAttributeBuilderTests {
    
    // MARK: - Test Data
    
    // Attribute data
    private let attributeId = "PARKING_VALET"
    private let attributeName = "Valet Parking"
    private let attributeCategory = "PARKING"
    private let attributeDescription = "Premium valet parking service available 24/7"
    
    // Fee data
    private let feeAmount = 45.0
    private let feeCurrencyCode = "USD"
    private let feeValue = "4500"
    private let feeValueDecimalPoint = 2
    private let feeDescription = "$45 per night"
    
    // Group data
    private let groupId = "PARKING_OPTIONS"
    private let groupName = "Parking Services"
    
    // Type data
    private let typeCode = "VALET"
    private let typeDescription = "Valet Service"
    
    // MARK: - Test
    
    @Test("Successfully builds complete attribute with all features")
    func testSuccessfulBuilding() throws {
        // Build a complete attribute with all features
        let attribute = try MockProperty.Attribute.Builder()
            .attribute(attributeId)
            .name(attributeName)
            .category(attributeCategory)
            .description(attributeDescription)
            .fee(
                amount: feeAmount,
                currencyCode: feeCurrencyCode,
                value: feeValue,
                valueDecimalPoint: feeValueDecimalPoint,
                description: feeDescription
            )
            .group(id: groupId, name: groupName)
            .type(code: typeCode, description: typeDescription)
            .build()
        
        // Validate all properties
        
        // Basic info
        #expect(attribute.attribute == attributeId)
        #expect(attribute.name == attributeName)
        #expect(attribute.category == attributeCategory)
        #expect(attribute.description == attributeDescription)
        
        // Fee
        let fee = try #require(attribute.fee)
        #expect(fee.fee == feeAmount)
        #expect(fee.currencyCode == feeCurrencyCode)
        #expect(fee.value == feeValue)
        #expect(fee.valueDecimalPoint == feeValueDecimalPoint)
        #expect(fee.description == feeDescription)
        #expect(fee.totalCost == Decimal(feeAmount))
        #expect(fee.totalCostDescription == Decimal(feeAmount).formatted(.number.precision(.fractionLength(2))))
        
        // Group
        #expect(attribute.groupId == groupId)
        #expect(attribute.groupName == groupName)
        
        // Type
        #expect(attribute.typeCode == typeCode)
        #expect(attribute.typeDescription == typeDescription)
    }
}