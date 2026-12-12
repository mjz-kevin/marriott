//
//  PropertySendable.swift
//  CommonData
//
//  Thread-safe property data structure for cross-actor communication
//

import Foundation
import CoreLocation

/// Thread-safe property data structure
public struct PropertySendable: Sendable, Identifiable, Equatable, Hashable {
    // MARK: - Primary Key
    public let id: String
    
    // MARK: - Basic Info
    public let name: String
    public let brand: String
    public let category: Int
    public let city: String
    public let countryCode: String
    public let region: String?
    
    // MARK: - Location
    public let latitude: CLLocationDegrees
    public let longitude: CLLocationDegrees
    public let timeZone: String?
    
    // MARK: - Capacity & Dates
    public let maxInRooms: Int?
    public let openDate: String?
    public let participateRewards: Bool

    // MARK: - Contact
    public let phone: [String]
    
    // MARK: - Images
    public let imageURL: String?
    public let primaryImageURL: String?
    public let imageColor: String?
    public let imageFP: ImageFocalPoint?
    public let imageSize: ImageSize?
    
    // MARK: - Localization
    public let locales: [String]
    public let localNames: [String: String]
    
    // MARK: - Description
    public let descriptions: [Description]
    
    // MARK: - Description
    public let reviewCount: Double?
    public let starRating: Double?
    
    // MARK: - Basic Information
    public let isResort: Bool
    public let hasUniquePropertyLogo: Bool
    
    public init(id: String, name: String, brand: String, category: Int, city: String, countryCode: String, region: String?, latitude: CLLocationDegrees, longitude: CLLocationDegrees, timeZone: String?, maxInRooms: Int?, openDate: String?, participateRewards: Bool = false, phone: [String], imageURL: String?, primaryImageURL: String?, imageColor: String?, imageFP: ImageFocalPoint?, imageSize: ImageSize?, locales: [String], localNames: [String: String], descriptions: [Description], reviewCount: Double? = nil, starRating: Double? = nil, isResort: Bool = false, hasUniquePropertyLogo: Bool = false) {
        self.id = id
        self.name = name
        self.brand = brand
        self.category = category
        self.city = city
        self.countryCode = countryCode
        self.region = region
        self.latitude = latitude
        self.longitude = longitude
        self.timeZone = timeZone
        self.maxInRooms = maxInRooms
        self.openDate = openDate
        self.participateRewards = participateRewards
        self.phone = phone
        self.imageURL = imageURL
        self.primaryImageURL = primaryImageURL
        self.imageColor = imageColor
        self.imageFP = imageFP
        self.imageSize = imageSize
        self.locales = locales
        self.localNames = localNames
        self.descriptions = descriptions
        self.reviewCount = reviewCount
        self.starRating = starRating
        self.isResort = isResort
        self.hasUniquePropertyLogo = hasUniquePropertyLogo
    }
    
    // MARK: - Computed Properties
    public var coordinate: CLLocationCoordinate2D {
        .init(latitude: latitude, longitude: longitude)
    }
    
    // MARK: - Helper Methods
    /// Calculate distance from coordinate in meters
    public func distance(from coordinate: CLLocationCoordinate2D) -> Double {
        return self.coordinate.distance(to: coordinate)
    }
    
    /// Get localized name for current locale
    public func localizedName(for locale: String = "zh") -> String {
        return localNames["name_\(locale)"] ?? name
    }
    
    /// Get localized city for current locale
    public func localizedCity(for locale: String = "zh") -> String {
        return localNames["city_\(locale)"] ?? city
    }
    
    /// Convert to PropertyData for GraphQL interface compatibility
    public func toPropertyData() -> PropertyData {
        let contact = PropertyData.Contact(
            address: "", // Simplified
            city: city,
            stateProvince: region ?? "",
            countryCode: countryCode,
            country: countryCode,
            postalCode: "",
            phones: phone
        )
        
        return PropertyData(
            id: id,
            name: name,
            contact: contact,
            brandCode: brand,
            brandName: brand,
            reviewCount: reviewCount,
            starRating: starRating,
            gmtOffset: timeZone ?? "",
            currency: nil,
            openingDate: openDate,
            participateRewards: participateRewards,
            newProperty: false,
            latitude: latitude,
            longitude: longitude,
            maxNumberInRooms: maxInRooms,
            mobileKeyEnabled: false, // Would need separate query
            bookable: true, // Default assumption
            hasSpa: false, // Would need attributes
            hasGolf: false, // Would need attributes  
            hasFitness: false, // Would need attributes
            isResort: isResort,
            hasUniquePropertyLogo: hasUniquePropertyLogo,
            imagesByCategory: [:], // Would need separate image processing
            matchingSearchFacets: [],
            descriptions: descriptions,
            acceptedPaymentMethods: nil
        )
    }
}
