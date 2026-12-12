//
//  MockProperty.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/9.
//

import CommonData
import Foundation
import Common

extension PropertyData {
    static let mockProperty: PropertyData = {
        // set up image
        let imageUrl = AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mg-lasmb-mandalay-bay-nighttime-41596:Feature-Hor"
        let image = PropertyImage(name: "test", title: "test", marketingCaption: "test", alternateText: "test", urls: [.classic: imageUrl, .feature: imageUrl, .pano: imageUrl, .square: imageUrl, .wide: imageUrl], index: nil)
        let imageGroup = PropertyImageGroup(category: PropertyImageCategory.preferred.rawValue, images: [image])

        var structuredImages = [String: PropertyImageGroup]()
        structuredImages[PropertyImageCategory.preferred.rawValue] = imageGroup

        let property = PropertyData(
            id: "LAXBW",
            name: "青岛富力艾美酒店",
            contact: Contact(
                address: "Sea",
                city: "Qingdao",
                stateProvince: "Shandong",
                countryCode: "86",
                country: "China",
                postalCode: "10000",
                phones: ["13800138000"]
            ),
            brandCode: "eb",
            brandName: "Edison",
            gmtOffset: "-8:00",
            currency: "CNY",
            openingDate: "2025-01-01",
            newProperty: false,
            latitude: 0,
            longitude: 0,
            maxNumberInRooms: 2,
            mobileKeyEnabled: true,
            bookable: true,
            hasSpa: true,
            hasGolf: true,
            hasFitness: true,
            imagesByCategory: [.preferred: [image]],
            matchingSearchFacets: [],
            descriptions: [],
            acceptedPaymentMethods: PropertyAcceptedPaymentMethods(creditCards: [CreditCard(code: "M", description: "万事达卡")])
        )

        return property
    }()
}
