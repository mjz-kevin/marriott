//
//  SearchAnalytics+HotelDetail.swift
//  MarriottShop
//
//  Created by Ethan Du on 11/20/25.
//

import Common

extension SearchAnalytics {
    enum HotelDetails: AnalyticsEvent {
        case screenViewed
        case addToWishlistCTA
        case offerCTA
        
        var pageName: String {
            "Hotel Details"
        }

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .addToWishlistCTA: .action(nil)
            case .offerCTA: .action("OfferClick")
            }
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .addToWishlistCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "CreateWishlist:loc=Save To Modal:linkDescription=Create New Wishlist"]
            case .offerCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(self.pageName):loc=body:linkDescription=Offer"]
            }
        }
    }
}
