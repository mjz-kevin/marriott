//
//  Offer.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//

import Foundation

public struct Offer: Hashable, Sendable {
    public let id: String
    public let title: String
    public let offerCategory: String?
    public let bookingStartDate: Date
    public let bookingEndDate: Date
    public let numProperties: Int
    public let imageUrl: String?
    public let imageCaption: String?
    public let url: String?
    public let offerType: String?
    public let parentOfferType: String?
    public let descriptionTeaser: String?
    public let termsAndConditions: String?
    public let additionalTerms: String?
    public let needToKnow: [String]?
    public let description: String?
    public let minimumStay: Int
    public let stayStartDate: Date
    public let stayEndDate: Date
    public let clusterCode: String?
    public let participatinProperties: [OfferProperty]?
    
    public init(id: String, title: String, offerCategory: String?, bookingStartDate: Date, bookingEndDate: Date, numProperties: Int, imageUrl: String?, imageCaption: String?, url: String?, offerType: String?, parentOfferType: String?, descriptionTeaser: String?, termsAndConditions: String?, additionalTerms: String?, needToKnow: [String]?, description: String?, minimumStay: Int, stayStartDate: Date, stayEndDate: Date, clusterCode: String?, participatinProperties: [OfferProperty]?) {
        self.id = id
        self.title = title
        self.offerCategory = offerCategory
        self.bookingStartDate = bookingStartDate
        self.bookingEndDate = bookingEndDate
        self.numProperties = numProperties
        self.imageUrl = imageUrl
        self.imageCaption = imageCaption
        self.url = url
        self.offerType = offerType
        self.parentOfferType = parentOfferType
        self.descriptionTeaser = descriptionTeaser
        self.termsAndConditions = termsAndConditions
        self.additionalTerms = additionalTerms
        self.needToKnow = needToKnow
        self.description = description
        self.minimumStay = minimumStay
        self.stayStartDate = stayStartDate
        self.stayEndDate = stayEndDate
        self.clusterCode = clusterCode
        self.participatinProperties = participatinProperties
    }
}

public struct OfferProperty: Hashable, Sendable {
    public let id: String
    public let brand: String?
    
    public init(id: String, brand: String?) {
        self.id = id
        self.brand = brand
    }
}
