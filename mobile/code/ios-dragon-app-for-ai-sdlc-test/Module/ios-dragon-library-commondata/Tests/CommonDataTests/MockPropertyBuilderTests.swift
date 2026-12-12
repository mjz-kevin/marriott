//
//  MockPropertyBuilderTests.swift
//  CommonDataTests
//
//  Created by Paul Kim on 6/8/25.
//

import Testing
@testable import CommonData

typealias ImageData = MockProperty.Builder.ImageData

// MARK: - Test Data

// Base property data
private let basePropertyId = "TESTID"
private let basePropertyName = "Test Hotel"
private let baseBrandCode = "TH"
private let baseBrandName = "Test Hotels"
private let baseAddress = "123 Test Street"
private let baseCity = "Test City"
private let baseState = "TS"
private let baseCountry = "Test Country"
private let baseCountryCode = "TC"
private let basePostalCode = "12345"
private let basePhones = ["+1 234 567 8900"]
private let baseCurrency = "USD"
private let baseTimezone = "-05:00"
private let baseOpeningDate = "1999-12-31"

// Base builder with all required fields
private var basePropertyBuilder: MockProperty.Builder {
    MockProperty.Builder()
        .property(id: basePropertyId, name: basePropertyName)
        .brand(code: baseBrandCode, name: baseBrandName)
        .contact(
            address: baseAddress,
            city: baseCity,
            state: baseState,
            country: baseCountry,
            countryCode: baseCountryCode,
            postalCode: basePostalCode,
            phones: basePhones
        )
        .currency(baseCurrency)
        .timezone(gmtOffset: baseTimezone)
        .openingDate(baseOpeningDate)
}

@Suite("MockPropertyBuilder Tests")
struct MockPropertyBuilderTests {
    
    // Sample image data sets
    private var exteriorImage: ImageData {
        ImageData(
            name: "hotel-exterior",
            title: "Hotel Exterior",
            caption: "Beautiful exterior view",
            urls: [
                .classic: "https://example.com/exterior-classic.jpg",
                .feature: "https://example.com/exterior-feature.jpg",
                .pano: "https://example.com/exterior-pano.jpg",
                .square: "https://example.com/exterior-square.jpg",
                .wide: "https://example.com/exterior-wide.jpg"
            ]
        )
    }
    
    private var lobbyImage: ImageData {
        ImageData(
            name: "lobby",
            title: "Hotel Lobby",
            caption: "Spacious lobby",
            urls: [
                .classic: "https://example.com/lobby-classic.jpg",
                .feature: "https://example.com/lobby-feature.jpg",
                .pano: "https://example.com/lobby-pano.jpg",
                .square: "https://example.com/lobby-square.jpg",
                .wide: "https://example.com/lobby-wide.jpg"
            ]
        )
    }
    
    private var roomImage: ImageData {
        ImageData(
            name: "room",
            title: "Guest Room",
            caption: "Comfortable room",
            urls: [
                .classic: "https://example.com/room-classic.jpg",
                .feature: "https://example.com/room-feature.jpg",
                .pano: "https://example.com/room-pano.jpg",
                .square: "https://example.com/room-square.jpg",
                .wide: "https://example.com/room-wide.jpg"
            ]
        )
    }
    
    private var multipleImages: [ImageData] {
        [
            ImageData(name: "img1", title: "Image 1", caption: "Caption 1", urls: [
                .classic: "https://example.com/1-classic.jpg",
                .feature: "https://example.com/1-feature.jpg",
                .pano: "https://example.com/1-pano.jpg",
                .square: "https://example.com/1-square.jpg",
                .wide: "https://example.com/1-wide.jpg"
            ]),
            ImageData(name: "img2", title: "Image 2", caption: "Caption 2", urls: [
                .classic: "https://example.com/2-classic.jpg",
                .feature: "https://example.com/2-feature.jpg",
                .pano: "https://example.com/2-pano.jpg",
                .square: "https://example.com/2-square.jpg",
                .wide: "https://example.com/2-wide.jpg"
            ]),
            ImageData(name: "img3", title: "Image 3", caption: "Caption 3", urls: [
                .classic: "https://example.com/3-classic.jpg",
                .feature: "https://example.com/3-feature.jpg",
                .pano: "https://example.com/3-pano.jpg",
                .square: "https://example.com/3-square.jpg",
                .wide: "https://example.com/3-wide.jpg"
            ])
        ]
    }
    
    // MARK: - Successful Building Tests
    
    @Test("Successfully builds property with all required fields")
    func successfulPropertyBuilding() throws {
        // Given
        let searchFacets = ["restaurant", "pool"]
        
        let property = try basePropertyBuilder
            .mobileKey(true)
            .bookable(true)
            .spa(true)
            .golf(true)
            .fitness(true)
            .searchFacets(searchFacets)
            .openingDate("1999-12-31")
            .build()
        
        // Then
        #expect(property.id == basePropertyId)
        #expect(property.name == basePropertyName)
        #expect(property.brandCode == baseBrandCode)
        #expect(property.brandName == baseBrandName)
        
        let contact = try #require(property.contact)
        #expect(contact.address == baseAddress)
        #expect(contact.city == baseCity)
        #expect(contact.stateProvince == baseState)
        #expect(contact.country == baseCountry)
        #expect(contact.countryCode == baseCountryCode)
        #expect(contact.postalCode == basePostalCode)
        #expect(contact.phones == basePhones)
        
        #expect(property.currency == baseCurrency)
        #expect(property.gmtOffset == baseTimezone)
        #expect(property.mobileKeyEnabled == true)
        #expect(property.bookable == true)
        #expect(property.hasSpa == true)
        #expect(property.hasGolf == true)
        #expect(property.hasFitness == true)
        #expect(property.matchingSearchFacets == searchFacets)
    }
    
    @Test("Successfully builds property with images")
    func buildingWithImages() throws {
        // Given
        let property = try basePropertyBuilder
            .preferredImages {
                exteriorImage
            }
            .hotelViewImages {
                lobbyImage
            }
            .guestRoomImages {
                roomImage
            }
            .build()
        
        // Then
        let preferredGroup = property.imagesFrom(category: .preferred)
        let hotelViewGroup = property.imagesFrom(category: .hotelView)
        let guestRoomsGroup = property.imagesFrom(category: .guestRooms)
        
        #expect(preferredGroup.count == 1)
        #expect(preferredGroup.first?.name == exteriorImage.name)
        #expect(preferredGroup.first?.title == exteriorImage.title)
        #expect(preferredGroup.first?.imageUrl(for: .classic) == exteriorImage.urls[.classic])
        #expect(preferredGroup.first?.imageUrl(for: .wide) == exteriorImage.urls[.wide])
        
        #expect(hotelViewGroup.count == 1)
        #expect(guestRoomsGroup.count == 1)
    }
    
    // MARK: - Property Features Tests
    
    @Test("Property features can be set individually")
    func propertyFeaturesTest() throws {
        // Test all features enabled
        let allFeatures = try basePropertyBuilder
            .spa(true)
            .golf(true)
            .fitness(true)
            .build()
        
        #expect(allFeatures.hasSpa == true)
        #expect(allFeatures.hasGolf == true)
        #expect(allFeatures.hasFitness == true)
        
        // Test selective features
        let someFeatures = try basePropertyBuilder
            .spa(true)
            .golf(false)
            .fitness(true)
            .build()
        
        #expect(someFeatures.hasSpa == true)
        #expect(someFeatures.hasGolf == false)
        #expect(someFeatures.hasFitness == true)
    }
    
    // MARK: - Error Tests
    
    @Suite("Builder Errors")
    struct BuilderErrorTests {
        
        @Test("Missing required fields throw correct errors",
              arguments: [
                  (field: "property", error: MockProperty.Builder.BuilderError.missingIdOrName),
                  (field: "brand", error: .missingBrandCodeOrName),
                  (field: "timezone", error: .missingTimezone),
                  (field: "currency", error: .missingCurrency),
                  (field: "contact", error: .missingContact)
              ])
        func missingFieldsThrowErrors(field: String, error: MockProperty.Builder.BuilderError) throws {
            var builder = basePropertyBuilder
            
            // Remove the specific field based on the test case
            switch field {
            case "property":
                // Skip calling .property() to test missing id and name
                builder = MockProperty.Builder()
                    .brand(code: "TH", name: "Test Hotels")
                    .contact(address: "123 Test Street", city: "Test City", state: "TS", 
                            country: "Test Country", countryCode: "TC", postalCode: "12345", 
                            phones: ["+1 234 567 8900"])
                    .currency("USD")
                    .timezone(gmtOffset: "-05:00")
                    .mobileKey(true)
                    .bookable(true)
                    .spa(true)
                
            case "brand":
                builder = MockProperty.Builder()
                    .property(id: "TEST", name: "Test Hotel")
                    .contact(address: "123 Test Street", city: "Test City", state: "TS", 
                            country: "Test Country", countryCode: "TC", postalCode: "12345", 
                            phones: ["+1 234 567 8900"])
                    .currency("USD")
                    .timezone(gmtOffset: "-05:00")
                    .mobileKey(true)
                    .bookable(true)
                    .spa(true)
                
            case "timezone":
                builder = MockProperty.Builder()
                    .property(id: "TEST", name: "Test Hotel")
                    .brand(code: "TH", name: "Test Hotels")
                    .contact(address: "123 Test Street", city: "Test City", state: "TS", 
                            country: "Test Country", countryCode: "TC", postalCode: "12345", 
                            phones: ["+1 234 567 8900"])
                    .currency("USD")
                    .mobileKey(true)
                    .bookable(true)
                    .spa(true)
                
            case "currency":
                builder = MockProperty.Builder()
                    .property(id: "TEST", name: "Test Hotel")
                    .brand(code: "TH", name: "Test Hotels")
                    .contact(address: "123 Test Street", city: "Test City", state: "TS", 
                            country: "Test Country", countryCode: "TC", postalCode: "12345", 
                            phones: ["+1 234 567 8900"])
                    .timezone(gmtOffset: "-05:00")
                    .mobileKey(true)
                    .bookable(true)
                    .spa(true)
                
            case "contact":
                builder = MockProperty.Builder()
                    .property(id: "TEST", name: "Test Hotel")
                    .brand(code: "TH", name: "Test Hotels")
                    .currency("USD")
                    .timezone(gmtOffset: "-05:00")
                    .mobileKey(true)
                    .bookable(true)
                    .spa(true)
                
            default:
                Issue.record("Unknown field: \(field)")
            }
            
            #expect(throws: error) {
                try builder.build()
            }
        }
        
    }
    
    // MARK: - Default Values Tests
    
    @Test("Default values are applied correctly")
    func defaultValuesTest() throws {
        let property = try basePropertyBuilder
            // Not setting any property features - all default to false
            // Not setting mobileKey or bookable - should default to false
            .build()
        
        #expect(property.mobileKeyEnabled == false)
        #expect(property.bookable == false)
        #expect(property.hasSpa == false)
        #expect(property.hasGolf == false)
        #expect(property.hasFitness == false)
    }
    
    // MARK: - Multiple Images Tests
    
    @Test("Can add multiple images to same category")
    func multipleImagesOfSameCategory() throws {
        // Given
        let property = try basePropertyBuilder
            .preferredImages {
                multipleImages[0]
                multipleImages[1]
                multipleImages[2]
            }
            .build()
        
        // Then
        let preferredImages = property.imagesFrom(category: .preferred)
        #expect(preferredImages.count == 3)
        #expect(preferredImages[0].name == multipleImages[0].name)
        #expect(preferredImages[1].name == multipleImages[1].name)
        #expect(preferredImages[2].name == multipleImages[2].name)
    }
    
    // MARK: - Image URL Dictionary Tests
    
    @Test("Image URLs are stored and retrieved correctly")
    func imageURLDictionary() throws {
        let testImage = exteriorImage
        
        let property = try basePropertyBuilder
            .preferredImages {
                testImage
            }
            .build()
        
        let preferredImage = try #require(property.imagesFrom(category: .preferred).first)
        
        // Test all aspect ratios against source data
        #expect(preferredImage.imageUrl(for: .classic) == testImage.urls[.classic])
        #expect(preferredImage.imageUrl(for: .feature) == testImage.urls[.feature])
        #expect(preferredImage.imageUrl(for: .pano) == testImage.urls[.pano])
        #expect(preferredImage.imageUrl(for: .square) == testImage.urls[.square])
        #expect(preferredImage.imageUrl(for: .wide) == testImage.urls[.wide])
    }
    
}
