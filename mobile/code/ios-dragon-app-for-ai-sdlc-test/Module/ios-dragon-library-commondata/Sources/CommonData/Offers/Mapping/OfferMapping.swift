//
//  OfferMapping.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//
import Foundation

extension UXLCommonGraph.IOSChinaOfferByIdQuery.Data.OfferById {
 
    func mapToOffer() -> Offer? {
        
        guard let offer = self.asOffer else { return nil }
        
        let id = offer.id
        let title = offer.title
        let category = offer.offerCategory
        let bookingStartDate = offer.bookingStartDate?.parsedDate ?? Date()
        let bookingEndDate = offer.bookingEndDate?.parsedDate ?? Date()
        let numProperties = offer.numProperties ?? 0
        
        var imageUrl: String? = nil
        var imageCaption: String? = nil
        if (offer.photos != nil) {
            imageUrl = offer.photos?.images.first?.url.nilIfEmpty()
            imageCaption = offer.photos?.captions?.first??.caption.nilIfEmpty()
        }
        else if (offer.media != nil) {
            imageUrl = offer.media?.primaryImage?.imageUrls?.classicHorizontal?.nilIfEmpty()
            imageCaption = offer.media?.primaryImage?.caption?.nilIfEmpty()
        }
        
        if imageUrl != nil {
            if let imageUri = URL(string: imageUrl!) {
                let scheme = imageUri.scheme ?? "https"
                let host = imageUri.host() ?? "cache.marriott.com"
                var path = imageUri.path()
                if (!path.starts(with: "/")) {
                    path = "/\(path)"
                }
                imageUrl = "\(scheme)://\(host)\(path)"
            }
            else {
                // Invalid URL string, set to nil
                imageUrl = nil
                imageCaption = nil
            }
        }
        
        let url = offer.url
        let offerType = offer.offerType
        let parentOfferType = offer.parentOfferType
        let descriptionTeaser = offer.descriptionTeaser
        let termsAndConditions = offer.termsAndConditions
        let additionalTerms = offer.additionalTerms
        let needToKnow = offer.needToKnow
        let description = offer.description
        let minimumStay = offer.minimumStay ?? 0
        let stayStartDate = offer.stayStartDate?.parsedDate ?? Date()
        let stayEndDate = offer.stayEndDate?.parsedDate ?? Date()
        let clusterCode = offer.clusterCode
        
        var participatingProperties: [OfferProperty] = []
        if let participatingPropertiesData = offer.participatingProperties?.properties {
            for participatingProperty in participatingPropertiesData {
                let propertyId = participatingProperty.id
                let propertyBrand = participatingProperty.basicInformation?.brand
                participatingProperties.append(OfferProperty(id: propertyId, brand: propertyBrand?.id))
            }
        }
        
        return Offer(id: id, title: title, offerCategory: category, bookingStartDate: bookingStartDate, bookingEndDate: bookingEndDate, numProperties: numProperties, imageUrl: imageUrl, imageCaption: imageCaption, url: url, offerType: offerType, parentOfferType: parentOfferType, descriptionTeaser: descriptionTeaser, termsAndConditions: termsAndConditions, additionalTerms: additionalTerms, needToKnow: needToKnow, description: description, minimumStay: minimumStay, stayStartDate: stayStartDate, stayEndDate: stayEndDate, clusterCode: clusterCode, participatinProperties: participatingProperties)
    }
}
