//
//  Property.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation
import Common
import CommonData
import CommonUI

struct Property {
    
    // MARK: - Core Properties
    var id: String?
    /// IANA timezone from order hotel fragment (e.g. `Asia/Shanghai`). Not from `gmtOffset`.
    var timeZoneName: String?
//    var name: String?
//    var brand: Brand = Brand()
//    var timeZone: TimeZone?

    // MARK: - Full property data from CommonData
    var data: PropertyData?

    var name: String? {
        data?.name
    }
    
    var brand: Brand {
        Brand(
            id: data?.brandCode,
            code: data?.brandCode,
            name: data?.brandName
        )
    }
    
    var timeZone: TimeZone? {
        data?.timezone
    }

    var currency: String? { data?.currency }
    
    var checkInTime: LocalTime? {
        guard let timeString = data?.additionalInformation.policyInformation?.checkInTime else { return nil }
        return try? LocalTime(timeString, strategy: TripsUXLGraph.Time.UXLParseStrategy())
    }
    var checkOutTime: LocalTime? {
        guard let timeString = data?.additionalInformation.policyInformation?.checkOutTime else { return nil }
        return try? LocalTime(timeString, strategy: TripsUXLGraph.Time.UXLParseStrategy())
    }
    
    var primaryImage: MarriottImageSource? {
        guard let firstImage = data?.imagesFrom(category: .preferred).first else { return nil }
        return MarriottImageSource(
            defaultUrl: firstImage.classicImageUrl,
            classicHorizontal: firstImage.urls[.classic],
            featureHorizontal: firstImage.urls[.feature],
            panoramicHorizontal: firstImage.urls[.pano],
            square: firstImage.urls[.square],
            wideHorizontal: firstImage.urls[.wide]
        )
    }

    var address: Address {
        var address = Address()
        address.line1 = data?.contact?.address
        address.city = data?.contact?.city
        if let stateProvince = data?.contact?.stateProvince {
            address.stateProvince = Lookup<String>(code: stateProvince, description: stateProvince)
        }
        address.postalCode = data?.contact?.postalCode
        if let country = data?.contact?.country {
            address.country = Lookup<String>(code: country, description: country)
        }
        return address
    }
    
    var phoneNumber: String? { data?.contact?.phones.first }
    var phoneNumbers: [String] { data?.contact?.phones ?? [] }
    var phoneCountryCode: String? {
        guard let code = data?.contact?.countryCode, !code.isEmpty else { return nil }
        return code
    }
    
    var hasSpa: Bool { data?.hasSpa ?? false }
    
    var hasGolf: Bool { data?.hasGolf ?? false }
    
    var hasFitness: Bool { data?.hasFitness ?? false }
    
    var hasAttractions: Bool {
        guard let count = data?.additionalInformation.attractionInformation.count else { return false }
        return count > 0
    }
    var isSmokeFree: Bool = true
//    var hasMobileChat: Bool = false

    var messages: [Message] {
        guard let data else { return [] }
        return data.additionalInformation.messages.map { item in
            Message(
                title: item.title,
                text: item.text,
                url: item.url,
                urlTitle: nil,
                categoryTypes: item.categoryTypes.map {
                    Lookup(code: $0.code, description: $0.description)
                },
                effectiveDate: nil,
                expirationDate: nil,
                image: item.image,
                suggestedSortOrder: nil
            )
        }
    }

    var restaurants: [Restaurant] = []

//    /// Spa facility information
//    var spa: SpaInfo?
//
//    /// Golf course information
//    var golf: GolfInfo?
//
//    /// Fitness facility information
//    var fitness: FitnessInfo?
    
    /// Nearby attractions
//    var nearbyAttractions: [AttractionInfo] = []

    /// Transportation information (parking, valet, etc.)
    var transportation: [Transportation] {
        data?.additionalInformation.transportationInformation.map { item in
            Transportation(
                attribute: item.attribute,
                name: item.name,
                description: item.description
            )
        } ?? []
    }

    /// Pet policy information
    var petPolicy: PetPolicy {
        guard let policyInfo = data?.additionalInformation.policyInformation else {
            return PetPolicy()
        }

        let firstPetPolicy = policyInfo.petPolicies.first

        return PetPolicy(
            isAllowed: policyInfo.petsAllowed,
            description: policyInfo.petsPolicyDescription,
            numberAllowed: firstPetPolicy?.numberAllowed,
            nonRefundableFee: firstPetPolicy?.nonRefundableFee,
            nonRefundableFeeType: nil,
            refundableFee: firstPetPolicy?.refundableFee,
            refundableFeeType: nil,
            additionalPetFee: firstPetPolicy?.additionalPetFee,
            additionalPetFeeType: nil,
            weightRestricted: nil,
            maxWeight: firstPetPolicy?.maxWeight
        )
    }

    var latitude: Double? {
        data?.latitude
    }
    
    var longitude: Double? {
        data?.longitude
    }
    
    var mapLocationInfo: MapLocationInfo? {
        guard let latitude, let longitude else { return nil }
        return MapLocationInfo(
            name: name ?? "",
            latitude: latitude,
            longitude: longitude,
            fullAddress: formattedAddress
        )
    }
}

// MARK: - Nested Types
extension Property {
    
    struct Brand {
        var id: String?
        var code: String?
        var name: String?
    }

//    struct PhoneNumber {
//        var display: String?
//        var international: String?
//        var national: String?
//        var number: String?
//        var original: String?
//    }

}

extension Property {
    
    struct Message: Equatable {
        var title: String?
        /// Message text content
        var text: String?
        /// Web location for message information
        var url: String?
        /// Title to display for web location
        var urlTitle: String?
        /// Message categories (e.g. alert, promotion)
        var categoryTypes: [Lookup<String>] = []
        /// When the message becomes active
        var effectiveDate: LocalDate?
        /// When the message expires
        var expirationDate: LocalDate?
        /// Associated image URL
        var image: String?
        /// Suggested display order
        var suggestedSortOrder: Int?
    }
    
    struct Restaurant: Equatable, Identifiable {
        /// Full PropertyRestaurant data from CommonData
        var data: PropertyRestaurant
        
        /// Restaurant identifier
        var id: String { data.id }
        /// Restaurant name
        var name: String { data.name }
        /// Restaurant description
        var description: String? { data.description }
        
        var images: [MarriottImageSource] { data.images.map { MarriottImageSource(defaultUrl: $0.url) } }
        /// Primary restaurant image
        var primaryImage: MarriottImageSource? { images.first  }
        /// Distance from property in meters
        var distance: Double? { data.distance }
        /// Whether restaurant is on property
        var onProperty: Bool { data.onProperty }

        var sortOrder: Int? { nil }
    }
    
    /// Spa facility information
    struct SpaInfo: Equatable {
        var name: String?
        var image: MarriottImageSource?
    }
    
    /// Golf course information
    struct GolfInfo: Equatable {
        var name: String?
        var image: MarriottImageSource?
    }
    
    /// Fitness facility information
    struct FitnessInfo: Equatable {
        var name: String?
//        var image: MarriottImageSource?
    }
    
    /// Nearby attraction information
    struct AttractionInfo: Equatable {
        var name: String
        var image: MarriottImageSource?
    }

    /// Transportation information (parking, fees, etc.)
    struct Transportation: Equatable {
        /// HAC code (e.g., "HAC.97" for valet parking)
        var attribute: String?
        /// Pre-formatted description (e.g., "Valet parking, fee: 95.00 USD daily")
        var name: String?
        /// Additional description if available
        var description: String?
    }

    /// Pet policy information for the property
    struct PetPolicy: Equatable {
        /// Whether pets are allowed at the property
        var isAllowed: Bool = false
        /// Description of the pet policy (e.g., "2 pets per room with USD 150 per room per stay fee and signed pet agreement.")
        var description: String?
        /// Number of pets allowed
        var numberAllowed: Int?
        /// Non-refundable fee for pets
        var nonRefundableFee: Double?
        /// Type of non-refundable fee (e.g., "Per Stay", "Per Night")
        var nonRefundableFeeType: String?
        /// Refundable fee for pets
        var refundableFee: Double?
        /// Type of refundable fee
        var refundableFeeType: String?
        /// Additional fee per pet
        var additionalPetFee: Double?
        /// Type of additional pet fee
        var additionalPetFeeType: String?
        /// Whether there are weight restrictions
        var weightRestricted: Bool?
        /// Maximum weight allowed for pets
        var maxWeight: Int?
    }
}

// MARK: - Hashable Conformance

extension Property: Identifiable, Hashable {
    static func == (lhs: Property, rhs: Property) -> Bool {
        lhs.id == rhs.id
    }

    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}


extension TimeZone {
    
    enum TimeZoneParseError: Error {
        case invalidFormat
    }
    
}
