//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import Foundation
import Common

// MARK: - Single Property Mapping
extension UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery.Data {
  
    var toPropertiesData: [PropertyData] {
        propertiesByIds?.compactMap(\.?.fragments.iOSChinaPropertyInformationFragment.toPropertyData) ?? []
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment {
    
    var toPropertyData: PropertyData? {
        guard let basicInformation,
              let brandName = basicInformation.brand.name,
              let gmtOffset = basicInformation.gmtOffset else { return nil }
        
        return PropertyData(
            id: id,
            name: basicInformation.name,
            contact: contactInformation?.toContact,
            brandCode: basicInformation.brand.id,
            brandName: brandName,
            reviewCount: reviews?.numberOfReviews?.count,
            starRating: reviews?.numberOfReviews?.ratingSummary?.compacted().first?.rating,
            gmtOffset: gmtOffset,
            currency: basicInformation.currency,
            openingDate: basicInformation.openingDate,
            participateRewards: basicInformation.participateRewards ?? false,
            newProperty: basicInformation.newProperty ?? false,
            latitude: basicInformation.latitude,
            longitude: basicInformation.longitude,
            maxNumberInRooms: basicInformation.maxNumberInRooms,
            mobileKeyEnabled: false, // TODO: previous implementation grabs mobileKeyEnabled from first item in contactlessFeatures, but contactlessFeatures is an array of properties. instead this should be from hasMobileKey in amenitiesInfo or should be part of different model
            bookable: basicInformation.bookable ?? false,
            hasSpa: basicInformation.hasSpa ?? false,
            hasGolf: basicInformation.hasGolf ?? false,
            hasFitness: basicInformation.hasFitness ?? false,
            isResort: basicInformation.resort ?? false,
            hasUniquePropertyLogo: basicInformation.hasUniquePropertyLogo ?? false,
            isMaxHotel: basicInformation.isMax ?? false,
            imagesByCategory: asHotel?.media?.toImagesByCategory ?? [:],
            matchingSearchFacets: matchingSearchFacets?.compactMap(\.?.dimension?.code) ?? [],
            descriptions: basicInformation.descriptions?.compactMap(\.?.toDescription) ?? [],
            acceptedPaymentMethods: acceptedPaymentMethods?.toAcceptedPaymentMethods,
        )
    }
    
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment.AsHotel.Media {
    var toImagesByCategory: [PropertyImageCategory: [PropertyImage]] {
        Dictionary(uniqueKeysWithValues: PropertyImageCategory.allCases.compactMap {
            toCategoryImages(category: $0)
        })
    }
    
    func toCategoryImages(category: PropertyImageCategory) -> (PropertyImageCategory, [PropertyImage])? {
        guard let images = propertyImagesBy(category: category), !images.isEmpty else { return nil }
        return (category, images)
    }
    
    func propertyImagesBy(category: PropertyImageCategory) -> [PropertyImage]? {
        switch category {
        case .preferred: return primaryImage?.fragments.iOSChinaCommonDataProductImageFragment.toPropertyImages
        case .hotelView: return photoGallery?.hotelView?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .guestRooms: return photoGallery?.guestRooms?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .suites: return photoGallery?.suites?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .features: return photoGallery?.features?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .dining: return photoGallery?.dining?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .recreationAndFitness: return photoGallery?.recreationAndFitness?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .spa: return photoGallery?.spa?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .activities: return photoGallery?.activities?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .eventsAndMeetings: return photoGallery?.eventsAndMeetings?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .services: return photoGallery?.services?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .nearbyAttractions: return photoGallery?.nearbyAttractions?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .guestRoomFloorPlan: return photoGallery?.guestRoomFloorPlan?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        case .weddings: return photoGallery?.weddings?.fragments.iOSChinaCommonDataProductImageFragment
                .toPropertyImages
        }
    }
}

extension UXLCommonGraph.IOSChinaCommonDataProductImageFragment.Edge.Node {
    var toPropertyImage: PropertyImage? {
        guard let imageUrl = imageUrls?.classicHorizontal else { return nil }
        return PropertyImage(
            name: title ?? "",
            title: caption ?? "",
            marketingCaption: marketingCaption ?? "",
            alternateText: alternateDescription ?? "",
            urls: [PropertyImageAspectRatio.classic: imageUrl]
        )
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment.ContactInformation {
    
    var toContact: PropertyData.Contact? {
        guard let line1 = address?.line1,
              let city = address?.city,
              let countryCode = address?.country?.code,
              let country = address?.country?.description else {
            return nil
        }
        return .init(
            address: line1,
            city: city,
            stateProvince: address?.stateProvince?.description ?? "",
            countryCode: countryCode,
            country: country,
            postalCode: address?.postalCode ?? "",
            phones: contactNumbers?.compactMap {
                $0?.type?.code == "phone" ? $0?.phoneNumber?.original : nil
            } ?? []
        )
    }
    
}

extension UXLCommonGraph.IOSChinaCommonDataProductImageFragment {
    var toPropertyImages: [PropertyImage]? {
        edges?.compactMap(\.?.node?.toPropertyImage)
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment.BasicInformation.Description {
    var toDescription: Description? {
        if let type, let text {
            return Description(code: type.code, text: text)
        }
        return nil
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment.AcceptedPaymentMethods.Creditcard {
    var toCreditCard: CreditCard? {
        CreditCard(code: code, description: description)
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment.AcceptedPaymentMethods {
    var toAcceptedPaymentMethods: PropertyAcceptedPaymentMethods {
        if let creditcards {
            return PropertyAcceptedPaymentMethods(creditCards: creditcards.compactMap({$0?.toCreditCard}))
        }
        return PropertyAcceptedPaymentMethods(creditCards: [])
    }
}
