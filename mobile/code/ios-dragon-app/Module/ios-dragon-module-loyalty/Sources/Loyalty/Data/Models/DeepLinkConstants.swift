//
//  DeepLinkConstants.swift
//  Loyalty
//
//  Created by iwang632 on 2025/11/10.
//

import Foundation


struct DeepLinkConstants {
    static let scheme: String = "marriottcn"
    static let host: String = "mobile"
    static let https: String = "https"
}

struct LoyaltyDeepLinkGenerator {
    static func isWebLink(_ string: String) -> Bool {
        guard let url: URL = .init(string: string) else { return false }
        return url.scheme?.lowercased() == DeepLinkConstants.https
    }
    
    static func generateBookStay(from propertyId: String) -> URL? {
        var components: URLComponents = .init()
        components.scheme = DeepLinkConstants.scheme
        components.host = DeepLinkConstants.host
        components.queryItems = [
            .init(name: "fid", value: "HI"),
            .init(name: "m", value: propertyId)
        ]
        if let url: URL = components.url {
            return url
        }
        return nil
    }
}



