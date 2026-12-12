//
//  MockRestaurantBuilderTests.swift
//  CommonDataTests
//
//  Created by Paul Kim on 6/9/25.
//

import Testing
@testable import CommonData

@Suite("MockRestaurantBuilder Tests")
struct MockRestaurantBuilderTests {
    
    // MARK: - Test Data
    
    // Restaurant data
    private let restaurantId = "REST-001"
    private let restaurantName = "The Grand Dining Room"
    private let productId = "GRAND_DINING"
    private let description = "Award-winning fine dining restaurant featuring contemporary French cuisine"
    
    // Details
    private let sittingServed = "Breakfast, Lunch, and Dinner"
    private let distance = 0.5
    private let attire = "Business Casual"
    private let cuisine = "Contemporary French"
    private let restaurantUrl = "https://hotel.com/restaurants/grand-dining"
    private let reservationUrl = "https://opentable.com/grand-dining"
    
    // Operating hours
    private let weekdayOpenTime = "7:00"
    private let weekdayCloseTime = "23:00"
    private let weekendBrunchOpen = "8:00"
    private let weekendBrunchClose = "14:00"
    private let weekendDinnerOpen = "17:00"
    private let weekendDinnerClose = "24:00"
    
    // Contact data
    private let contactAddress = "123 Grand Hotel Drive"
    private let contactCity = "San Francisco"
    private let contactState = "CA"
    private let contactCountry = "United States"
    private let contactCountryCode = "US"
    private let contactPostalCode = "94105"
    private let contactPhone = "+1 415 555 0100"
    private let contactEmail = "dining@grandhotel.com"
    
    // Image data
    private let primaryImageTitle = "Elegant Dining Room"
    private let primaryImageAltDescription = "Main dining room with crystal chandeliers"
    private let primaryImageCaption = "Experience fine dining in our award-winning restaurant"
    private let primaryImageMarketingCaption = "Michelin-starred dining experience"
    private let primaryImageUrl = "https://cdn.hotel.com/images/dining-room-main.jpg"
    
    private let secondaryImageTitle = "Signature Dish"
    private let secondaryImageAltDescription = "Chef's signature foie gras"
    private let secondaryImageCaption = "Our chef's award-winning creation"
    private let secondaryImageUrl = "https://cdn.hotel.com/images/signature-dish.jpg"
    
    // MARK: - Test
    
    @Test("Successfully builds complete restaurant with all features")
    func testSuccessfulBuilding() throws {
        // Build a complete restaurant with all features
        let restaurant = try MockProperty.Restaurant.Builder()
            .restaurant(id: restaurantId, name: restaurantName, productId: productId)
            .description(description)
            // Meal services
            .servesAllMeals()
            // Details
            .sittingServed(sittingServed)
            .distance(distance)
            .attire(attire)
            .cuisine(cuisine)
            .featured(true)
            .reservationRequired(true)
            .url(restaurantUrl)
            .reservationUrl(reservationUrl)
            .onProperty(true)
            // Contact information
            .contact(
                address: contactAddress,
                city: contactCity,
                stateProvince: contactState,
                country: contactCountry,
                countryCode: contactCountryCode,
                postalCode: contactPostalCode,
                phones: [contactPhone],
                emails: [contactEmail]
            )
            // Operating hours with different schedules for weekdays and weekends
            .operatingHours {
                // Weekdays - continuous hours
                (MockProperty.Restaurant.DayOfWeek.monday, MockProperty.Restaurant.hours((weekdayOpenTime, weekdayCloseTime)))
                (MockProperty.Restaurant.DayOfWeek.tuesday, MockProperty.Restaurant.hours((weekdayOpenTime, weekdayCloseTime)))
                (MockProperty.Restaurant.DayOfWeek.wednesday, MockProperty.Restaurant.hours((weekdayOpenTime, weekdayCloseTime)))
                (MockProperty.Restaurant.DayOfWeek.thursday, MockProperty.Restaurant.hours((weekdayOpenTime, weekdayCloseTime)))
                (MockProperty.Restaurant.DayOfWeek.friday, MockProperty.Restaurant.hours((weekdayOpenTime, weekdayCloseTime)))
                // Weekends - split hours for brunch and dinner
                (MockProperty.Restaurant.DayOfWeek.saturday, MockProperty.Restaurant.hours(
                    (weekendBrunchOpen, weekendBrunchClose),
                    (weekendDinnerOpen, weekendDinnerClose)
                ))
                (MockProperty.Restaurant.DayOfWeek.sunday, MockProperty.Restaurant.hours(
                    (weekendBrunchOpen, weekendBrunchClose),
                    (weekendDinnerOpen, weekendDinnerClose)
                ))
            }
            // Images
            .images {
                PropertyRestaurant.RestaurantImage(
                    title: primaryImageTitle,
                    alternateDescription: primaryImageAltDescription,
                    caption: primaryImageCaption,
                    marketingCaption: primaryImageMarketingCaption,
                    isPrimary: true,
                    url: primaryImageUrl
                )
                PropertyRestaurant.RestaurantImage(
                    title: secondaryImageTitle,
                    alternateDescription: secondaryImageAltDescription,
                    caption: secondaryImageCaption,
                    marketingCaption: nil,
                    isPrimary: false,
                    url: secondaryImageUrl
                )
            }
            .build()
        
        // Validate all properties
        
        // Basic info
        #expect(restaurant.id == restaurantId)
        #expect(restaurant.name == restaurantName)
        #expect(restaurant.productId == productId)
        #expect(restaurant.description == description)
        
        // Meal services
        #expect(restaurant.servesBreakfast == true)
        #expect(restaurant.servesLunch == true)
        #expect(restaurant.servesDinner == true)
        
        // Details
        #expect(restaurant.sittingServedSummary == sittingServed)
        #expect(restaurant.distance == distance)
        #expect(restaurant.attireDescription == attire)
        #expect(restaurant.cuisineDescription == cuisine)
        #expect(restaurant.featured == true)
        #expect(restaurant.reservationRequired == true)
        #expect(restaurant.url == restaurantUrl)
        #expect(restaurant.reservationUrl == reservationUrl)
        #expect(restaurant.onProperty == true)
        
        // Contact information
        let contact = try #require(restaurant.contactInformation)
        #expect(contact.address == contactAddress)
        #expect(contact.city == contactCity)
        #expect(contact.stateProvince == contactState)
        #expect(contact.country == contactCountry)
        #expect(contact.countryCode == contactCountryCode)
        #expect(contact.postalCode == contactPostalCode)
        #expect(contact.phones == [contactPhone])
        #expect(contact.emails == [contactEmail])
        
        // Operating hours - weekdays
        #expect(restaurant.operatingHours.monday.count == 1)
        #expect(restaurant.operatingHours.monday[0].open == weekdayOpenTime)
        #expect(restaurant.operatingHours.monday[0].close == weekdayCloseTime)
        
        #expect(restaurant.operatingHours.friday.count == 1)
        #expect(restaurant.operatingHours.friday[0].open == weekdayOpenTime)
        #expect(restaurant.operatingHours.friday[0].close == weekdayCloseTime)
        
        // Operating hours - weekends (split hours)
        #expect(restaurant.operatingHours.saturday.count == 2)
        #expect(restaurant.operatingHours.saturday[0].open == weekendBrunchOpen)
        #expect(restaurant.operatingHours.saturday[0].close == weekendBrunchClose)
        #expect(restaurant.operatingHours.saturday[1].open == weekendDinnerOpen)
        #expect(restaurant.operatingHours.saturday[1].close == weekendDinnerClose)
        
        #expect(restaurant.operatingHours.sunday.count == 2)
        #expect(restaurant.operatingHours.sunday[0].open == weekendBrunchOpen)
        #expect(restaurant.operatingHours.sunday[0].close == weekendBrunchClose)
        #expect(restaurant.operatingHours.sunday[1].open == weekendDinnerOpen)
        #expect(restaurant.operatingHours.sunday[1].close == weekendDinnerClose)
        
        // Images
        #expect(restaurant.images.count == 2)
        
        // Primary image
        let primaryImage = restaurant.images[0]
        #expect(primaryImage.title == primaryImageTitle)
        #expect(primaryImage.alternateDescription == primaryImageAltDescription)
        #expect(primaryImage.caption == primaryImageCaption)
        #expect(primaryImage.marketingCaption == primaryImageMarketingCaption)
        #expect(primaryImage.isPrimary == true)
        #expect(primaryImage.url == primaryImageUrl)
        
        // Secondary image
        let secondaryImage = restaurant.images[1]
        #expect(secondaryImage.title == secondaryImageTitle)
        #expect(secondaryImage.alternateDescription == secondaryImageAltDescription)
        #expect(secondaryImage.caption == secondaryImageCaption)
        #expect(secondaryImage.marketingCaption == nil)
        #expect(secondaryImage.isPrimary == false)
        #expect(secondaryImage.url == secondaryImageUrl)
    }
}