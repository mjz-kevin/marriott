//
//  UXLOfferService.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//

import Foundation
import UXL

public final class UXLOfferService: OfferService {
    
    @ObservationIgnored
    fileprivate let uxl: FetcherAsync
    
    public init(uxl: FetcherAsync) {
        self.uxl = uxl
    }
        
    public func propertyOffers(propertyCode: String) async throws -> [OffersSearchOffer] {
                
        let inputQueries = [UXLCommonGraph.IdValues(id: "properties", values: [propertyCode])]
        
        let offerType: GraphQLNullable<[GraphQLEnum<UXLCommonGraph.OfferType>?]> =  .some([GraphQLEnum(UXLCommonGraph.OfferType.stayBasedAll)])
        
        let input = UXLCommonGraph.OffersSearchInput(queries: inputQueries, offertype: offerType)
        
        let query = UXLCommonGraph.IOSChinaOffersSearchQuery(input: input, isMediaFromDac: true) // photo is deprecated, use media instead
        
        let response = try await uxl.fetch(query: query).data?.offersSearch.mapToOffersSearch() ?? []
        
        return response
    }
    
    public func offerById(offerId: String, limit: Int, isMediaFromDac: Bool) async throws -> Offer? {
        
        let query = UXLCommonGraph.IOSChinaOfferByIdQuery(offerId: offerId, limit: .some(Int32(limit)), isMediaFromDac: isMediaFromDac, facets: .some(.init()), offset: 0)
        let response = try await uxl.fetch(query: query).data?.offerById?.mapToOffer() ?? nil
        
        return response
    }
}
            

extension UXLCommonGraph.IOSChinaOffersSearchQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaOfferByIdQuery: BasicAuthOnlyOperation {}
