//
//  OffersSearchMapping.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//

import Foundation

extension UXLCommonGraph.IOSChinaOffersSearchQuery.Data.OffersSearch {
 
    func mapToOffersSearch() -> [OffersSearchOffer] {
        guard let status = status,
              status.count == 1,
              status.first != nil,
              (status.first??.asResponseStatus?.code == "SUCCESS") == true else { return [] }
        
        var offers: [OffersSearchOffer] = []
        
        for edge in self.edges {
            guard let node = edge?.node else { continue }
            
            let id = node.id
            let title = node.title
            
            let category = node.offerCategory
            let bookingStartDate = node.bookingStartDate?.parsedDate ?? Date()
            let bookingEndDate = node.bookingEndDate?.parsedDate ?? Date()
            let numProperties = node.numProperties ?? 0
            
            var imageUrl = node.media?.primaryImage?.imageUrls?.classicHorizontal?.nilIfEmpty()
            
            if let imagePath = imageUrl, URL(string: imagePath) == nil {
                // when API return a path intead of a valid url
                imageUrl = "https://cache.marriott.com" + imagePath
            }
            
            offers.append(OffersSearchOffer(id: id, title: title, offerCategory: category, bookingStartDate: bookingStartDate, bookingEndDate: bookingEndDate, numProperties: numProperties, imageUrl: imageUrl))
        }
        
        return offers
    }
}
