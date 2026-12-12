//
//  PropertySwiftData.swift
//  CommonData
//
//  SwiftData property model for local caching and fast property lookups
//

import SwiftData
import Foundation
import CoreLocation
import Common

@Model
public final class PropertySwiftData: Identifiable {
    // MARK: - Primary Key
    @Attribute(.unique) public var id: String
    
    // MARK: - Basic Info
    public var name: String
    public var brand: String
    public var category: Int
    public var city: String
    public var countryCode: String
    public var region: String?
    
    // MARK: - Location (Indexed for geo searches)
    public var latitude: CLLocationDegrees
    public var longitude: CLLocationDegrees
    public var timeZone: String?
    
    // MARK: - Capacity & Dates
    public var maxInRooms: Int?
    public var openDate: String? // Keep as string to match JSON format
    public var participateRewards: Bool

    // MARK: - Contact
    public var phone: [String] = []
    
    // MARK: - Images
    public var imageURL: String?
    public var primaryImageURL: String?
    public var imageColor: String?
    public var imageFP: ImageFocalPoint?
    public var imageSize: ImageSize?
    
    // MARK: - Localization
    public var locales: [String] = []
    public var localNames: [String: String] = [:] // city_zh, name_zh, etc.
    
    // MARK: - Flags (for feature detection)
    public var flags: Int64?
    
    // MARK: - Cache Metadata
    public var lastUpdated: Date
    public var cacheVersion: Int = 1
    
    // MARK: - Description
    public var descriptions: [Description] = []
    
    // MARK: - Description
    public var reviewCount: Double?
    public var starRating: Double?
    
    // MARK: - Basic Information
    public var isResort: Bool = false
    public var hasUniquePropertyLogo: Bool = false
    
    public init(id: String, name: String, brand: String, category: Int, city: String, countryCode: String, latitude: CLLocationDegrees, longitude: CLLocationDegrees, reviewCount: Double? = nil, starRating: Double? = nil, isResort: Bool = false, hasUniquePropertyLogo: Bool = false, participateRewards: Bool = false) {
        self.id = id
        self.name = name
        self.brand = brand
        self.category = category
        self.city = city
        self.countryCode = countryCode
        self.latitude = latitude
        self.longitude = longitude
        self.lastUpdated = Date()
        self.reviewCount = reviewCount
        self.starRating = starRating
        self.isResort = isResort
        self.hasUniquePropertyLogo = hasUniquePropertyLogo
        self.participateRewards = participateRewards
    }
}

// MARK: - Supporting Value Types
public struct ImageFocalPoint: Codable, Sendable, Equatable, Hashable {
    public let x: Int
    public let y: Int
    
    public init(x: Int, y: Int) {
        self.x = x
        self.y = y
    }
}

public struct ImageSize: Codable, Sendable, Equatable, Hashable {
    public let width: Int
    public let height: Int
    
    public init(width: Int, height: Int) {
        self.width = width
        self.height = height
    }
    
    enum CodingKeys: String, CodingKey {
        case width = "w"
        case height = "h"
    }
}

// MARK: - Conversion Extensions
public extension PropertySwiftData {
    var coordinate: CLLocationCoordinate2D { 
        .init(latitude: latitude, longitude: longitude) 
    }
    
    var sendableCopy: PropertySendable {
        .init(id: id,
              name: name,
              brand: brand,
              category: category,
              city: city,
              countryCode: countryCode,
              region: region,
              latitude: latitude,
              longitude: longitude,
              timeZone: timeZone,
              maxInRooms: maxInRooms,
              openDate: openDate,
              participateRewards: participateRewards,
              phone: phone,
              imageURL: imageURL,
              primaryImageURL: primaryImageURL,
              imageColor: imageColor,
              imageFP: imageFP,
              imageSize: imageSize,
              locales: locales,
              localNames: localNames,
              descriptions: descriptions,
              reviewCount: reviewCount,
              starRating: starRating,
              isResort: isResort,
              hasUniquePropertyLogo: hasUniquePropertyLogo
        )
    }
    
    /// Convert to PropertyData for GraphQL interface compatibility
    func toPropertyData() -> PropertyData {
        let contact = PropertyData.Contact(
            address: "", // SwiftData doesn't store detailed address
            city: city,
            stateProvince: region ?? "",
            countryCode: countryCode,
            country: countryCode, // Simplified
            postalCode: "",
            phones: phone
        )
        
        let propertyData = PropertyData(
            id: id,
            name: name,
            contact: contact,
            brandCode: brand,
            brandName: brand, // Simplified - could be enhanced with brand mapping
            reviewCount: reviewCount,
            starRating: starRating,
            gmtOffset: timeZone ?? "",
            currency: nil, // Not stored in SwiftData model
            openingDate: openDate,
            participateRewards: participateRewards,
            newProperty: false,
            latitude: latitude,
            longitude: longitude,
            maxNumberInRooms: 4,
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
        
        return propertyData
    }
    
    /// Calculate distance from coordinate in meters
    func distance(from coordinate: CLLocationCoordinate2D) -> Double {
        return self.coordinate.distance(to: coordinate)
    }
    
    /// Get localized name for current locale
    func localizedName(for locale: String = "zh") -> String {
        return localNames["name_\(locale)"] ?? name
    }
    
    /// Get localized city for current locale
    func localizedCity(for locale: String = "zh") -> String {
        return localNames["city_\(locale)"] ?? city
    }
}

// MARK: - JSON Parsing Extension
public extension PropertySwiftData {
    
    /// Create PropertySwiftData from JSON dictionary
    static func from(id: String, json: [String: Any]) -> PropertySwiftData? {
        guard let name = json["name"] as? String,
              let brand = json["brand"] as? String,
              let category = json["cat"] as? Int,
              let city = json["city"] as? String,
              let countryCode = json["countryCode"] as? String,
              let latitude = json["lat"] as? Double,
              let longitude = json["long"] as? Double else {
            return nil
        }
        
        let property = PropertySwiftData(
            id: id,
            name: name,
            brand: brand,
            category: category,
            city: city,
            countryCode: countryCode,
            latitude: latitude,
            longitude: longitude
        )
        
        // Optional fields
        property.region = json["region"] as? String
        property.maxInRooms = json["maxInRooms"] as? Int
        property.openDate = json["openDate"] as? String
        property.timeZone = json["timeZone"] as? String
        property.imageURL = json["imageURL"] as? String
        property.primaryImageURL = json["primaryImageURL"] as? String
        property.imageColor = json["imageColor"] as? String
        property.flags = json["flags"] as? Int64
        
        // Arrays
        if let phone = json["phone"] as? [String] {
            property.phone = phone
        }
        if let locales = json["locales"] as? [String] {
            property.locales = locales
        }
        if let localNames = json["localNames"] as? [String: String] {
            property.localNames = localNames
        }
        
        // Image metadata
        if let imageFPDict = json["imageFP"] as? [String: Int],
           let x = imageFPDict["x"],
           let y = imageFPDict["y"] {
            property.imageFP = ImageFocalPoint(x: x, y: y)
        }
        
        if let imageSizeDict = json["imageSize"] as? [String: Int],
           let w = imageSizeDict["w"],
           let h = imageSizeDict["h"] {
            property.imageSize = ImageSize(width: w, height: h)
        }
        
        if let descriptionDict = json["descriptions"] as? [[String: String]] {
            property.descriptions = descriptionDict.compactMap { descriptionObj in
                if let code = descriptionObj["code"], let text = descriptionObj["text"] {
                    return Description(code: code, text: text)
                }
                return nil
            }
        }
        
        return property
    }
    
    /// Update from PropertyData (after GraphQL fetch)
    func update(from propertyData: PropertyData) {
        self.name = propertyData.name
        self.lastUpdated = Date()
        // Could add more sophisticated mapping here
    }
}
