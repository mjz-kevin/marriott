
//  ExploringBrand.swift
//  MarriottBooking
//
//  Created by Tao on 2025/8/1.
//

import Foundation

public struct ExploringBrand: Codable, Sendable {
    let imageURL: String
    let headlineText: String
    let destinationURL: String
    let brandCode: String
    
    public init(imageURL: String, headlineText: String, destinationURL: String, brandCode: String) {
        self.imageURL = imageURL
        self.headlineText = headlineText
        self.destinationURL = destinationURL
        self.brandCode = brandCode
    }
}

extension Array where Element == ExploringBrand {
    struct DecodingHelper: Decodable {
        let brands: [ExploringBrand]
        
        enum CodingKeys: CodingKey {
            case lineupItems
        }
        
        enum InnerCodingKeys: CodingKey{
            case sources
            case sourceContent
        }
        
        init(from decoder: any Decoder) throws {
            var array = try decoder.container(keyedBy: CodingKeys.self)
                .nestedUnkeyedContainer(forKey: .lineupItems)
            var container = try array
                .nestedContainer(keyedBy: InnerCodingKeys.self)
                .nestedUnkeyedContainer(forKey: .sourceContent)

            var brands: [ExploringBrand] = []
            while !container.isAtEnd {
                brands.append(
                    try container.decode(ExploringBrand.self)
                )
            }
            self.brands = brands
        }
    }
}
