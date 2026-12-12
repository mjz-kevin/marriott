//
//  OfferService.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//

public protocol OfferService: Sendable {
    @concurrent func propertyOffers(propertyCode: String) async throws -> [OffersSearchOffer]
    @concurrent func offerById(offerId: String, limit: Int, isMediaFromDac: Bool) async throws -> Offer?
}
