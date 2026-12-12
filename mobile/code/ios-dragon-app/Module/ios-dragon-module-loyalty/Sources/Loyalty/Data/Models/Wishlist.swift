//
//  Wishlist.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/12/25.
//

import Foundation
import CommonData
import CommonUI
import CoreLocation
import Common

struct Wishlist: Hashable, Identifiable {
    var id: String
    var name: String?
    var startDate: String?
    var endDate: String?
    var numberOfRooms: Int?
    var numberOfGuests: Int?
    
    var properties: [PropertyData] = []
    
    func isPropertyIn(with id: String) -> Bool {
        properties.compactMap { $0.id }.contains(id)
    }
    
    func isTheSameList(with wishlist: Wishlist) -> Bool {
        let sameId: Bool = id == wishlist.id
        let samePropertiesCount: Bool = properties.count == wishlist.properties.count
        let sameProperties: Bool = Set(properties.compactMap { $0.id }) == Set(wishlist.properties.compactMap { $0.id })
        return sameId && samePropertiesCount && sameProperties
    }
}

extension PropertyData: @retroactive Identifiable {
    var coordinate: CLLocationCoordinate2D? {
        guard let latitude, let longitude else { return nil }
        return .init(latitude: latitude, longitude: longitude)
    }
    
    var primaryImageUrl: String? {
        primaryImageUrls?.first
    }
    
    var primaryImageUrls: [String]? {
        let images = imagesFrom(category: .preferred).compactMap(\.preferredWishlistImageUrlPath)
        let fallbackImages = images.isEmpty ? allImages().compactMap(\.preferredWishlistImageUrlPath) : images
        guard !fallbackImages.isEmpty else { return nil }
        return fallbackImages.count > 2 ? Array(fallbackImages.prefix(3)) : Array(fallbackImages.prefix(fallbackImages.count))
    }

    var displayedStarRatingReview: String? {
        String(format: "%.1f", starRating ?? 0.0)
    }
    
    var contactAddress: String {
        let city: String = contact?.city ?? ""
        let country: String = contact?.country ?? ""
        if !city.isBlank() && !country.isBlank() {
            return "\(city), \(country)"
        } else if !city.isBlank() {
            return city
        } else if !country.isBlank() {
            return country
        }
        return ""
    }
    
    func shareLinkContent(with deepLinkGenerator: DeepLinkGenerator) -> String {
        var cityRegion: String = contact?.city ?? ""
        if let state: String = contact?.stateProvince {
            cityRegion.append(", \(state)")
        }
        if let country: String = contact?.country {
            cityRegion.append(", \(country)")
        }
        
        if cityRegion.isEmpty {
            cityRegion = WishlistScreen.WishlistLocalizable.recentlyViewedShareText.localizedString
        } else {
            cityRegion = String(format: WishlistScreen.WishlistLocalizable.recentlyViewedShareHeaderText.localizedString, cityRegion)
        }
        
        var message: String = "\(cityRegion)\n \(name)"
        
        let deepLinkConfiguration = DeepLinkConfiguration(
            title: name,
            contentDescription: message,
            contentImageUrl: allImages().first?.classicImageUrl,
            propertyCode: id
        )
        let propertyLink = deepLinkGenerator.generateDeepLink(for: deepLinkConfiguration)
        if let link = propertyLink?.absoluteString {
            message += "\n\n\(link)"
        }
        return message
    }
}

extension Wishlist: GuestWishlist {
    var propertyIds: [String] {
        properties.map(\.self.id)
    }
}


extension Wishlist: Samplable {
    static var sample: Wishlist {
        Wishlist(id: UUID().uuidString,
                 name: "Test WishList",
                 startDate: "2025-05-12",
                 endDate: "2025-05-14",
                 numberOfRooms: 1,
                 numberOfGuests: 1,
                 properties: .samples
        )
    }
    
    static var emptyPropertySample: Wishlist {
        Wishlist(id: UUID().uuidString,
                 name: "Empty WishList",
                 startDate: "2025-05-12",
                 endDate: "2025-05-14",
                 numberOfRooms: 1,
                 numberOfGuests: 1,
                 properties: []
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property {
    var toWishListProperty: PropertyData {
        let edges = asHotel?.media?.primaryImage?.edges?.compactMap { $0 }
        let primaryNode = edges?.first(where: { $0.node?.isPrimary ?? false })?.node ?? edges?.compactMap(\.node).first
        let primaryImageUrl = primaryNode?.imageUrls?.classicHorizontal?.nilIfBlank()
        ?? primaryNode?.imageSrc?.nilIfBlank()
        
        let reviews: Double? = asHotel?.reviews?.numberOfReviews?.count
        let rating: Double? = asHotel?.reviews?.stars?.count
        let hasSpa = basicInformation?.hasSpa ?? false
        let hasGolf = basicInformation?.hasGolf ?? false
        let hasFitness = basicInformation?.hasFitness ?? false
        let hasUniquePropertyLogo = basicInformation?.hasUniquePropertyLogo ?? false
        let isResort = basicInformation?.resort ?? false
        
        let latitude = basicInformation?.latitude
        let longitude = basicInformation?.longitude
        
        return PropertyData(id: id,
                            name: basicInformation?.name ?? "",
                            contact: nil,
                            brandCode: basicInformation?.brand.code ?? basicInformation?.brand.id ?? "",
                            brandName: "",
                            reviewCount: reviews,
                            starRating: rating,
                            gmtOffset: "",
                            currency: nil,
                            openingDate: "",
                            newProperty: false,
                            latitude: latitude,
                            longitude: longitude,
                            maxNumberInRooms: 0,
                            mobileKeyEnabled: false,
                            bookable: false,
                            hasSpa: hasSpa,
                            hasGolf: hasGolf,
                            hasFitness: hasFitness,
                            isResort: isResort,
                            hasUniquePropertyLogo: hasUniquePropertyLogo,
                            imagesByCategory: primaryImageUrl.map { [.preferred: [.preferredImage(with: $0)]] } ?? [:],
                            matchingSearchFacets: [],
                            descriptions: [],
                            acceptedPaymentMethods: nil
        )
    }
}

extension PropertyData: Samplable {
    public static var sample: PropertyData {
        .init(id: "NYCLX",
              name: "New York City Marquis",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 7942,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 40.758855,
              longitude: -73.985869,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: true,
              hasFitness: true,
              isResort: true,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCLX/nyclx-entrance-7634-hor-clsc.jpg")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
    }
    
    static var orlando: PropertyData {
        .init(id: "MCOJW",
              name: "Orlando World Center",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 7942,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 40.758855,
              longitude: -73.985869,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: true,
              hasFitness: true,
              isResort: true,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-mcowc-orlando-world-center19666-85260:Classic-Hor")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
    }
    
    static var mcogv: PropertyData {
        .init(id: "MCOGV",
              name: "JW Marriott Orlando",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 7942,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 40.758855,
              longitude: -73.985869,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: true,
              hasFitness: true,
              isResort: true,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mv-mcogv-exterior-37577:Classic-Hor")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
    }
    
    static var nycmq: PropertyData {
        .init(id: "NYCMQ",
              name: "New York Marriott Marquis",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 0,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 40.758855,
              longitude: -73.985869,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: false,
              hasFitness: true,
              isResort: false,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Hor")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
    }
    
    public static var samples: [PropertyData] {
        [
            .sample,
            .orlando,
            .mcogv
        ]
    }
    
    static var mostLovedPropertyIds: [String] {
        return [
            "NYCMQ",
            "MCOWC",
            "LASCO",
            "HNLMC",
            "MCOGV",
            "MRKFL",
            "HNMMC",
            "FLLSB",
            "NYCLX",
            "MCOJW"
        ]
    }
    
    static var mostLovedProperties: [PropertyData] {
        return [
            .nycmq,
            .mcowc,
            .hnlmc
        ]
    }
    
    static var mcowc: PropertyData {
        .init(id: "MCOWC",
              name: "Orlando World Center Marriott",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 7942,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 40.758855,
              longitude: -73.985869,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: true,
              hasFitness: true,
              isResort: true,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-mcowc-orlando-world-center19666-85260:Classic-Hor")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
    }
    
    static var hnlmc: PropertyData {
        .init(id: "HNLMC",
              name: "Waikiki Beach Marriott Resort & Spa",
              contact: nil,
              brandCode: "MC",
              brandName: "",
              reviewCount: 5363,
              starRating: 4.5,
              gmtOffset: "",
              currency: "",
              openingDate: "",
              newProperty: false,
              latitude: 21.27349,
              longitude: -157.82251,
              maxNumberInRooms: 5,
              mobileKeyEnabled: false,
              bookable: true,
              hasSpa: true,
              hasGolf: true,
              hasFitness: true,
              isResort: true,
              hasUniquePropertyLogo: false,
              imagesByCategory: [.preferred: [.preferredImage(with: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-hnlmc-surf-queens-break-20031-46722:Classic-Hor")]],
              matchingSearchFacets: [""],
              descriptions: [],
              acceptedPaymentMethods: nil
        )
        
    }
}

public extension PropertyImage {
    
    static func preferredImage(with urlPath: String) -> PropertyImage {
        .init(name: "",
              title: "",
              marketingCaption: "",
              alternateText: "",
              urls: [.classic : urlPath])
    }

}

private extension PropertyImage {
    var preferredWishlistImageUrlPath: String? {
        [
            imageUrl(for: .classic),
            imageUrl(for: .feature),
            imageUrl(for: .wide),
            imageUrl(for: .square),
            imageUrl(for: .pano)
        ]
            .compactMap { $0?.urlPath }
            .first
    }
}
