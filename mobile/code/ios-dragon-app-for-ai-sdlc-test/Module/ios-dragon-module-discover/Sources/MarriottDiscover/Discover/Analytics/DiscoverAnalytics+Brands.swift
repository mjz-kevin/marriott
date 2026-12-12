//
//  DiscoverAnalytics+Brands.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/4/7.
//

import Common
import CommonData

extension DiscoverAnalytics {
    
    enum Brands: AnalyticsEvent {
        case screenViewed
        case moreAboutBrand(brandCode: String)
        case exploreTheBrand(brandCode: String)
        case seachNearByBrandTier(brandTier: BrandTier)
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .moreAboutBrand: .action("Learn More")
            case .exploreTheBrand: .action("Search Nearby")
            case .seachNearByBrandTier: .action("Search Nearby")
            case .merchandising: .state
            }
        }
        
        var pageName: String {
            "Discover Tab|Brand Sub-tab"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed: nil
            case let .moreAboutBrand(brandCode):
                [.AAnalyticsLinkClicks: "1",
                 .AAnalyticsUri: "Discover Tab|Brand|Get to Know More|\(brandCode.trackingValue)"]
            case let .exploreTheBrand(brandCode):
                [.AAnalyticsLinkClicks: "1",
                 .AAnalyticsUri: "Discover Tab|Brand|Search Nearby|\(brandCode.trackingValue)"]
            case let .seachNearByBrandTier(brandTier):
                [.AAnalyticsLinkClicks: "1",
                 .AAnalyticsUri: "Discover Tab|Brand|Search Nearby|\(brandTier.trackingValue)"]
            case let .merchandising(lane, tracking, position, type):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            }
        }
    }
}

private extension String {
    
    var trackingValue: Self {
        self == "RZ" ? "RZR" : self
    }
}
