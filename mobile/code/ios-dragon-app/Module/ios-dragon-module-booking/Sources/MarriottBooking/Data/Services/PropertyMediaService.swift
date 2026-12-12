//
//  PropertyMediaService.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/15.
//

import Foundation
import UXL

final class PropertyMediaService: Sendable {
    private let uxl: GraphQLProvider
    
    public init(uxl: GraphQLProvider) {
        self.uxl = uxl
    }
    
    func getMedia(by propertyId: String) async throws -> PropertyMedia? {
        try Task.checkCancellation()
        let query = BookingUXLGraph.IOSChinaPropertyMediaQuery(
            marshaCode: .init(propertyId)
        )
        let response = try await uxl.fetch(
            query: query,
            cachePolicy: .cacheFirst
        )
        
        return response.data?.property?.media?.toPropertyMedia()
    }
    
    func getTransportation(by propertyId: String) async throws -> [PropertyTransportation]? {
        try Task.checkCancellation()
        let query = BookingUXLGraph.IOSChinaPropertyTransportationQuery(
            marshaCode: .init(propertyId)
        )
        let response = try await uxl.fetch(
            query: query,
            cachePolicy: .cacheFirst
        )

        if let transportations = response.data?.property?.transportation {
            return transportations.compactMap { transportation in
                // Drop the object if id, name or code is missing or not defined
                if let transportation,
                   let id = transportation.id,
                   let name = transportation.name,
                   let typeCode = transportation.type?.code,
                   let code = PropertyTransportation.Code(rawValue: typeCode) {
                    return PropertyTransportation(
                        id: id,
                        name: name,
                        code: code,
                        attribute: transportation.attribute
                    )
                }
                return nil
            }
        }
        return nil
    }
}

extension BookingUXLGraph.IOSChinaPropertyMediaQuery: BasicAuthOnlyOperation { }
extension BookingUXLGraph.IOSChinaPropertyTransportationQuery: BasicAuthOnlyOperation { }
