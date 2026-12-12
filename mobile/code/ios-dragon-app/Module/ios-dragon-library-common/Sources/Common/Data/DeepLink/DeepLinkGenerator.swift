//
//  File.swift
//  Common
//
//  Created by Sebastian Dombrowski on 9/23/25.
//

import Foundation

public struct DeepLinkConfiguration {
    var title: String? = nil
    var contentDescription: String? = nil
    var contentImageUrl: String? = nil
    var contentExpiration: Date? = nil
    var linkType: LinkType? = nil
    var propertyId: String? = nil
    var params: [ParamsKey: String]? = nil
    
    public init(title: String? = nil, contentDescription: String? = nil, contentImageUrl: String? = nil, contentExpiration: Date? = nil, linkType: LinkType? = nil, propertyCode: String? = nil, params: [ParamsKey : String]? = nil) {
        self.title = title
        self.contentDescription = contentDescription
        self.contentImageUrl = contentImageUrl
        self.contentExpiration = contentExpiration
        self.linkType = linkType
        self.propertyId = propertyCode
        self.params = params
    }
    
    public enum LinkType: String, Codable {
        case sharing = "sharing"
    }
    
    public enum ParamsKey: Codable, Hashable {
        case dining
        case function
        case custom(key: String)
        
        var key: String {
            switch self {
            case .dining: return "di"
            case .function: return "fid"
            case .custom(let key): return key
            }
        }
    }
}

public protocol DeepLinkGenerator {
    func generateDeepLink(for configuration: DeepLinkConfiguration) -> URL?
}

class SimpleDeepLinkGenerator: DeepLinkGenerator {
    private let baseUrl: String = "https://app.mariott.com/"
    
    func generateDeepLink(for configuration: DeepLinkConfiguration) -> URL? {
        let url = URL(string: baseUrl)
        var queryItems: [URLQueryItem] = []
        
        if let propertyId = configuration.propertyId {
            queryItems.append(URLQueryItem(name: "property_id", value: propertyId))
            if let diningId = configuration.params?[.dining] {
                queryItems.append(URLQueryItem(name: "dining_id", value: diningId))
            }
        }
        return url?.appending(queryItems: queryItems)
    }
    
    
}
