//
//  PropertyImageSortingTests.swift
//  CommonDataTests
//
//  Created to test PropertyImage sorting with category priority
//

import XCTest
@testable import CommonData

final class PropertyImageSortingTests: XCTestCase {
    
    func testAllImagesRespectsCategoryPriority() {
        // Create test images with different categories and indices
        let preferredImages = [
            PropertyImage(
                name: "preferred1",
                title: "Preferred 1",
                marketingCaption: "",
                alternateText: "",
                urls: [:],
                index: 2
            ),
            PropertyImage(
                name: "preferred2",
                title: "Preferred 2",
                marketingCaption: "",
                alternateText: "",
                urls: [:],
                index: 1
            )
        ]
        
        let hotelViewImages = [
            PropertyImage(
                name: "hotel1",
                title: "Hotel 1",
                marketingCaption: "",
                alternateText: "",
                urls: [:],
                index: 0
            )
        ]
        
        let diningImages = [
            PropertyImage(
                name: "dining1",
                title: "Dining 1",
                marketingCaption: "",
                alternateText: "",
                urls: [:],
                index: 0
            )
        ]
        
        // Create PropertyData with mixed categories
        let propertyData = PropertyData(
            id: "test",
            name: "Test Property",
            contact: nil,
            brandCode: "MC",
            brandName: "Test Brand",
            gmtOffset: "0",
            currency: "USD",
            openingDate: nil,
            newProperty: false,
            latitude: 0,
            longitude: 0,
            maxNumberInRooms: nil,
            mobileKeyEnabled: false,
            bookable: true,
            hasSpa: false,
            hasGolf: false,
            hasFitness: false,
            imagesByCategory: [
                .dining: diningImages,
                .preferred: preferredImages,
                .hotelView: hotelViewImages,
            ],
            matchingSearchFacets: [],
            descriptions: []
        )
        
        // Get all images and verify sorting
        let sortedImages = propertyData.allImages()
        
        XCTAssertEqual(sortedImages.count, 4)
        
        // Check that preferred images come first (sorted by index within category)
        XCTAssertEqual(sortedImages[0].name, "preferred2") // preferred with index 1
        XCTAssertEqual(sortedImages[1].name, "preferred1") // preferred with index 2
        
        // Then hotel view images
        XCTAssertEqual(sortedImages[2].name, "hotel1")
        
        // Finally dining images
        XCTAssertEqual(sortedImages[3].name, "dining1")
    }
    
    func testCategoryPriorityOrder() {
        // Test that category priorities are correctly ordered
        XCTAssertLessThan(PropertyImageCategory.preferred.sortPriority, PropertyImageCategory.hotelView.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.hotelView.sortPriority, PropertyImageCategory.guestRooms.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.guestRooms.sortPriority, PropertyImageCategory.suites.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.suites.sortPriority, PropertyImageCategory.features.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.features.sortPriority, PropertyImageCategory.dining.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.dining.sortPriority, PropertyImageCategory.recreationAndFitness.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.recreationAndFitness.sortPriority, PropertyImageCategory.spa.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.spa.sortPriority, PropertyImageCategory.activities.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.activities.sortPriority, PropertyImageCategory.eventsAndMeetings.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.eventsAndMeetings.sortPriority, PropertyImageCategory.services.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.services.sortPriority, PropertyImageCategory.nearbyAttractions.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.nearbyAttractions.sortPriority, PropertyImageCategory.guestRoomFloorPlan.sortPriority)
        XCTAssertLessThan(PropertyImageCategory.guestRoomFloorPlan.sortPriority, PropertyImageCategory.weddings.sortPriority)
    }
}
