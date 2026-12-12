//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import SwiftUI
import UXL
import Common

public typealias ImageCategoryName = String
public typealias PropertyId = String

/// Property data representation - uxl data is remapped to this
@Observable
public final class PropertyData: Hashable, @unchecked Sendable {
    public let id: String
    public private(set) var name: String
    public private(set) var contact: Contact?
    public private(set) var brandCode: String
    public private(set) var brandName: String
    public private(set) var reviewCount: Double?
    public private(set) var starRating: Double?
    public private(set) var gmtOffset: String?
    public private(set) var currency: String?
    public private(set) var openingDate: String?
    public private(set) var participateRewards: Bool
    public private(set) var newProperty: Bool
    public private(set) var maxNumberInRooms: Int?
    public private(set) var latitude: Double?
    public private(set) var longitude: Double?
    public private(set) var mobileKeyEnabled: Bool
    public private(set) var bookable: Bool
    public private(set) var hasSpa: Bool
    public private(set) var hasGolf: Bool
    public private(set) var hasFitness: Bool
    public private(set) var isResort: Bool
    public private(set) var hasUniquePropertyLogo: Bool
    public private(set) var isMaxHotel: Bool
    public private(set) var imagesByCategory: [PropertyImageCategory: [PropertyImage]]
    public private(set) var matchingSearchFacets: [String]
    public private(set) var attributes: [Attribute]
    public private(set) var additionalInformation: AdditionalInformation
    public private(set) var descriptions: [Description]
    public private(set) var acceptedPaymentMethods: PropertyAcceptedPaymentMethods?
//    public private(set) var restaurants: [PropertyRestaurant] = []
    
    public enum AdditionalInformationCategory: Sendable {
        case all
        case facilities
        case fitness
        case policies
        case messages
        case spa
        case swimming
        case transportation
        case airport
        case attraction
    }
    
    public init(id: String, name: String, contact: Contact?, brandCode: String, brandName: String, reviewCount: Double? = nil, starRating: Double? = nil, gmtOffset: String, currency: String?, openingDate: String?,
                participateRewards: Bool = false, newProperty: Bool, latitude: Double?, longitude: Double?, maxNumberInRooms: Int?, mobileKeyEnabled: Bool, bookable: Bool, hasSpa: Bool, hasGolf: Bool, hasFitness: Bool, isResort: Bool = false, hasUniquePropertyLogo: Bool = false, isMaxHotel: Bool = false, imagesByCategory: [PropertyImageCategory: [PropertyImage]] = [:], matchingSearchFacets: [String], descriptions: [Description], acceptedPaymentMethods: PropertyAcceptedPaymentMethods?) {
        self.id = id
        self.name = name
        self.contact = contact
        self.brandCode = brandCode
        self.brandName = brandName
        self.reviewCount = reviewCount
        self.starRating = starRating
        self.gmtOffset = gmtOffset
        self.currency = currency
        self.openingDate = openingDate
        self.participateRewards = participateRewards
        self.newProperty = newProperty
        self.maxNumberInRooms = maxNumberInRooms
        self.latitude = latitude
        self.longitude = longitude
        self.mobileKeyEnabled = mobileKeyEnabled
        self.bookable = bookable
        self.hasSpa = hasSpa
        self.hasGolf = hasGolf
        self.hasFitness = hasFitness
        self.isResort = isResort
        self.hasUniquePropertyLogo = hasUniquePropertyLogo
        self.isMaxHotel = isMaxHotel
        // Presort images within categories
        self.imagesByCategory = imagesByCategory.mapValues { $0.sorted { ($0.index ?? .max) < ($1.index ?? .max) }}
        self.matchingSearchFacets = matchingSearchFacets
        self.attributes = []
        self.additionalInformation = .init()
        self.descriptions = descriptions
        self.acceptedPaymentMethods = acceptedPaymentMethods
    }
    
    public static func == (lhs: PropertyData, rhs: PropertyData) -> Bool {
        return lhs.id == rhs.id &&
        lhs.name == rhs.name &&
        lhs.brandCode == rhs.brandCode &&
        lhs.brandName == rhs.brandName &&
        lhs.reviewCount == rhs.reviewCount &&
        lhs.starRating == rhs.starRating &&
        lhs.gmtOffset == rhs.gmtOffset &&
        lhs.currency == rhs.currency &&
        lhs.openingDate == rhs.openingDate &&
        lhs.participateRewards == rhs.participateRewards &&
        lhs.newProperty == rhs.newProperty &&
        lhs.maxNumberInRooms == rhs.maxNumberInRooms &&
        lhs.latitude == rhs.latitude &&
        lhs.longitude == rhs.longitude &&
        lhs.mobileKeyEnabled == rhs.mobileKeyEnabled &&
        lhs.bookable == rhs.bookable &&
        lhs.hasSpa == rhs.hasSpa &&
        lhs.hasGolf == rhs.hasGolf &&
        lhs.hasFitness == rhs.hasFitness &&
        lhs.isResort == rhs.isResort &&
        lhs.hasUniquePropertyLogo == rhs.hasUniquePropertyLogo &&
        lhs.isMaxHotel == rhs.isMaxHotel &&
        lhs.imagesByCategory == rhs.imagesByCategory &&
        lhs.matchingSearchFacets == rhs.matchingSearchFacets &&
        lhs.descriptions == rhs.descriptions &&
        lhs.acceptedPaymentMethods == rhs.acceptedPaymentMethods
    }
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
        hasher.combine(name)
        hasher.combine(brandCode)
        hasher.combine(brandName)
        hasher.combine(reviewCount)
        hasher.combine(starRating)
        hasher.combine(gmtOffset)
        hasher.combine(currency)
        hasher.combine(openingDate)
        hasher.combine(participateRewards)
        hasher.combine(newProperty)
        hasher.combine(maxNumberInRooms)
        hasher.combine(latitude)
        hasher.combine(longitude)
        hasher.combine(mobileKeyEnabled)
        hasher.combine(bookable)
        hasher.combine(hasSpa)
        hasher.combine(hasGolf)
        hasher.combine(hasFitness)
        hasher.combine(isResort)
        hasher.combine(hasUniquePropertyLogo)
        hasher.combine(isMaxHotel)
        hasher.combine(imagesByCategory)
        hasher.combine(matchingSearchFacets)
        hasher.combine(descriptions)
        hasher.combine(acceptedPaymentMethods)
    }
    
    public func allImages() -> [PropertyImage] {
        imagesByCategory
            .keys
            .sorted(using: KeyPathComparator(\.sortPriority))
            .flatMap { imagesFrom(category: $0) }
    }
    
    /// Retrieve the property images for the specified category
    /// - Parameter category: Image categorization/types
    /// - Returns: Property images for the specified category
    public func imagesFrom(category: PropertyImageCategory) -> [PropertyImage] {
        imagesByCategory[category]?.sorted { ($0.index ?? .max) < ($1.index ?? .max) } ?? []
    }
    
    /// Updates self with new property data to maintain expected observable functionality
    /// - Parameter propertyData: new property data to reconcile with
//    func update(from propertyData: PropertyData) {
//        self.name = propertyData.name
//        self.contact = propertyData.contact
//        self.brandCode = propertyData.brandCode
//        self.brandName = propertyData.brandName
//        self.reviewCount = propertyData.reviewCount
//        self.starRating = propertyData.starRating
//        self.gmtOffset = propertyData.gmtOffset
//        self.currency = propertyData.currency
//        self.openingDate = propertyData.openingDate
//        self.newProperty = propertyData.newProperty
//        self.maxNumberInRooms = propertyData.maxNumberInRooms
//        self.latitude = propertyData.latitude
//        self.longitude = propertyData.longitude
//        self.mobileKeyEnabled = propertyData.mobileKeyEnabled
//        self.bookable = propertyData.bookable
//        self.hasSpa = propertyData.hasSpa
//        self.hasGolf = propertyData.hasGolf
//        self.hasFitness = propertyData.hasFitness
//        self.isResort = propertyData.isResort
//        self.hasUniquePropertyLogo = propertyData.hasUniquePropertyLogo
//        self.imagesByCategory = propertyData.imagesByCategory
//        self.matchingSearchFacets = propertyData.matchingSearchFacets
//        self.descriptions = propertyData.descriptions
//    }
    
    func update(from propertyInfo: UXLCommonGraph.IOSChinaPropertyInformationFragment) throws {
        guard propertyInfo.id == id else { throw PropertyStoreError.mismatchedProperty(id: id) }
        self.name =? propertyInfo.basicInformation?.name
        self.contact =? propertyInfo.contactInformation?.toContact
        self.brandCode =? propertyInfo.basicInformation?.brand.id
        self.brandName =? propertyInfo.basicInformation?.brand.name
        self.reviewCount =? propertyInfo.reviews?.numberOfReviews?.count
        self.starRating =? propertyInfo.reviews?.numberOfReviews?.ratingSummary?.compactMap(\.?.rating).first
        self.gmtOffset =? propertyInfo.basicInformation?.gmtOffset
        self.currency =? propertyInfo.basicInformation?.currency
        self.openingDate =? propertyInfo.basicInformation?.openingDate
        self.participateRewards =? propertyInfo.basicInformation?.participateRewards
        self.newProperty =? propertyInfo.basicInformation?.newProperty
        self.maxNumberInRooms =? propertyInfo.basicInformation?.maxNumberInRooms
        self.latitude =? propertyInfo.basicInformation?.latitude
        self.longitude =? propertyInfo.basicInformation?.longitude
//        self.mobileKeyEnable =? false
        self.bookable =? propertyInfo.basicInformation?.bookable
        self.hasSpa =? propertyInfo.basicInformation?.hasSpa
        self.hasFitness =? propertyInfo.basicInformation?.hasFitness
        self.isResort =? propertyInfo.basicInformation?.resort
        self.hasUniquePropertyLogo =? propertyInfo.basicInformation?.hasUniquePropertyLogo
        self.imagesByCategory =? propertyInfo.asHotel?.media?.toImagesByCategory
        self.matchingSearchFacets =? propertyInfo.matchingSearchFacets?.compactMap(\.?.dimension?.code)
        self.descriptions =? propertyInfo.basicInformation?.descriptions?.compactMap(\.?.toDescription)
        self.acceptedPaymentMethods =? propertyInfo.acceptedPaymentMethods?.toAcceptedPaymentMethods
    }

    /// Updates self with the provided attribute data
    /// - Parameter attributeData: new attribute data to assign (sourced from a separate query)
    func setAttributes(from attributeData: [Attribute]) {
        self.attributes = attributeData
    }
    
    public func setProductRating(starRating: Double, reviewCount: Double) {
        self.starRating = starRating
        self.reviewCount = reviewCount
    }

//    /// Updates self with the provided restaurant data
//    /// - Parameter restaurantData: new restaurant data to assign (sourced from a separate query)
//    func setRestaurants(from restaurantData: [PropertyRestaurant]) {
//        self.restaurants = restaurantData
//    }
}

/// Image category names as defined in uxl response
public enum PropertyImageCategory: String, Hashable, CaseIterable, Sendable, Identifiable {
    public var id: Self { self }
    
    case preferred = "preferred"
    case hotelView = "hotel-view"
    case suites = "suites"
    case guestRooms = "guest-rooms"
    case features = "features"
    case dining = "dining"
    case recreationAndFitness = "recreation-and-fitness"
    case activities = "activities"
    case spa = "spa"
    case nearbyAttractions = "nearby-attractions"
    case eventsAndMeetings = "events-and-meetings"
    case services = "services"
    case guestRoomFloorPlan = "guest-room-floor-plan"
    case weddings = "weddings"
    
    /// Priority order for sorting images by category
    /// Lower values have higher priority
    public var sortPriority: Int {
        switch self {
        case .preferred: return 0
        case .hotelView: return 1
        case .guestRooms: return 2
        case .suites: return 3
        case .features: return 4
        case .dining: return 5
        case .recreationAndFitness: return 6
        case .spa: return 7
        case .activities: return 8
        case .eventsAndMeetings: return 9
        case .services: return 10
        case .nearbyAttractions: return 11
        case .guestRoomFloorPlan: return 12
        case .weddings: return 13
        }
    }
}

/// Aspect ratio types for property images
/// 2025-11-19 comment: PhotoTour is depreated and current Property Media only return classic
public enum PropertyImageAspectRatio: String, CaseIterable, Hashable, Sendable {
    case classic = "classic"
    case feature = "feature"
    case pano = "pano"
    case square = "square"
    case wide = "wide"
}

/// Representation of images based on a specific category
public struct PropertyImageGroup: Hashable, Sendable {
    public let category: String
    public let images: [PropertyImage]
    
    public init(category: String, images: [PropertyImage]) {
        self.category = category
        self.images = images
    }
}

/// Representation of an image, containing descriptive metaddata and different aspect/sizing urls
public struct PropertyImage: Hashable, Sendable {
    public let name: String
    public let title: String
    public let marketingCaption: String
    public let alternateText: String
    public let urls: [PropertyImageAspectRatio: String]
    public let index: Int?
    
    public init(name: String, title: String, marketingCaption: String, alternateText: String, urls: [PropertyImageAspectRatio: String], index: Int? = nil) {
        self.name = name
        self.title = title
        self.marketingCaption = marketingCaption
        self.alternateText = alternateText
        self.urls = urls
        self.index = index
    }
    
    // Get URL for a specific aspect ratio
    public func imageUrl(for aspectRatio: PropertyImageAspectRatio) -> String? {
        urls[aspectRatio]
    }
    
    public var classicImageUrl: String { imageUrl(for: .classic) ?? "" }
    public var featureImageUrl: String { imageUrl(for: .feature) ?? "" }
    public var panoImageUrl: String { imageUrl(for: .pano) ?? "" }
    public var squareImageUrl: String { imageUrl(for: .square) ?? "" }
    public var wideImageUrl: String { imageUrl(for: .wide) ?? "" }
    
}

public extension PropertyData {
    struct Contact: Sendable, Equatable {
        public let address: String
        public let city: String
        public let stateProvince: String
        public let countryCode: String
        public let country: String
        public let postalCode: String
        public let phones: [String]
        
        public init(address: String, city: String, stateProvince: String, countryCode: String, country: String, postalCode: String, phones: [String]) {
            self.address = address
            self.city = city
            self.stateProvince = stateProvince
            self.countryCode = countryCode
            self.country = country
            self.postalCode = postalCode
            self.phones = phones
        }
    }
}

// MARK: - Full Address Computed Property
public extension PropertyData {
    var fullAddress: String? {
        guard let contact = contact else { return nil }
        
        var components: [String] = []
        if !contact.address.isEmpty { components.append(contact.address) }
        if !contact.city.isEmpty { components.append(contact.city) }
        if !contact.stateProvince.isEmpty { components.append(contact.stateProvince) }
        if !contact.postalCode.isEmpty { components.append(contact.postalCode) }
        
        return components.isEmpty ? nil : components.joined(separator: ", ")
    }
}

// Accepted Payment Methods
public struct PropertyAcceptedPaymentMethods: Sendable, Hashable {
    public let creditCards: [CreditCard]
    
    public init(creditCards: [CreditCard]) {
        self.creditCards = creditCards
    }
}

public struct CreditCard: Sendable, Hashable {
    public let code: String
    public let description: String?
    
    public init(code: String, description: String?) {
        self.code = code
        self.description = description
    }
}
