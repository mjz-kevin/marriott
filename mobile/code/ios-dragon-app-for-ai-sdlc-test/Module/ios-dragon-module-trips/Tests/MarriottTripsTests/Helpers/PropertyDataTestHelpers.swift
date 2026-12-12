//
//  PropertyDataTestHelpers.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 9/30/25.
//

import Foundation
@testable import CommonData

extension MockProperty.Builder {

    private static func testMinimalBuilder() -> MockProperty.Builder {
        MockProperty.Builder()
            .property(id: "TEST", name: "Test Hotel")
            .brand(code: "MC", name: "Marriott")
            .timezone(gmtOffset: "-08:00")
            .currency("USD")
            .openingDate("2020-01-01")
            .newProperty(false)
            .maxNumberInRooms(4)
            .mobileKey(false)
            .bookable(true)
    }

    private static func testContactInfo(
        address: String = "123 Main St",
        city: String = "Los Angeles",
        state: String = "CA",
        country: String = "USA",
        countryCode: String = "US",
        postalCode: String = "90210",
        phones: [String] = ["+1234567890"]
    ) -> PropertyData.Contact {
        PropertyData.Contact(
            address: address,
            city: city,
            stateProvince: state,
            countryCode: countryCode,
            country: country,
            postalCode: postalCode,
            phones: phones
        )
    }

    static func testMinimal() -> PropertyData {
        try! testMinimalBuilder()
            .spa(false)
            .golf(false)
            .fitness(false)
            .build()
    }

    static func testWithPhone() -> PropertyData {
        try! testMinimalBuilder()
            .contact(
                address: "123 Main St",
                city: "Los Angeles",
                state: "CA",
                country: "USA",
                countryCode: "US",
                postalCode: "90210",
                phones: ["+1234567890"]
            )
            .spa(false)
            .golf(false)
            .fitness(false)
            .build()
    }

    static func testWithPhoneAndAddress() -> PropertyData {
        testWithPhone()
    }

    static func testWithSpa() -> PropertyData {
        try! testMinimalBuilder()
            .contact(
                address: "123 Main St",
                city: "Los Angeles",
                state: "CA",
                country: "USA",
                countryCode: "US",
                postalCode: "90210",
                phones: ["+1234567890"]
            )
            .spa(true)
            .golf(false)
            .fitness(false)
            .build()
    }

    static func testWithSpaAndGolf() -> PropertyData {
        try! testMinimalBuilder()
            .contact(
                address: "123 Main St",
                city: "Los Angeles",
                state: "CA",
                country: "USA",
                countryCode: "US",
                postalCode: "90210",
                phones: ["+1234567890"]
            )
            .spa(true)
            .golf(true)
            .fitness(false)
            .build()
    }

    static func testWithSpaGolfFitness() -> PropertyData {
        try! testMinimalBuilder()
            .contact(
                address: "123 Main St",
                city: "Los Angeles",
                state: "CA",
                country: "USA",
                countryCode: "US",
                postalCode: "90210",
                phones: ["+1234567890"]
            )
            .spa(true)
            .golf(true)
            .fitness(true)
            .build()
    }

    static func testWithAllAmenities() -> PropertyData {
        let propertyData = testWithSpaGolfFitness()
        addAttractions(to: propertyData)
        return propertyData
    }

    static func testFull() -> PropertyData {
        testWithAllAmenities()
    }

    private static func addAttractions(to propertyData: PropertyData) {
        let attractions = [
            AttractionInformationItem(
                id: "attraction-1",
                name: "Local Museum",
                category: "Culture",
                url: "https://example.com/museum",
                phone: "+1234567890"
            ),
            AttractionInformationItem(
                id: "attraction-2",
                name: "Theme Park",
                category: "Entertainment",
                url: "https://example.com/park",
                phone: "+1234567891"
            )
        ]
        propertyData.additionalInformation.updateAttractionInformation(attractions)
    }
}
