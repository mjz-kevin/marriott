//
//  LoyaltyAnalytics+QRV.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/17.
//

import Common

extension LoyaltyAnalytics {
    enum VerifiedSpecialRate: AnalyticsEvent {
        case screenViewed
        case manageCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .manageCTA: .action("ManageVerifiedRateClick")
            }
        }

        var pageName: String {
            "Verified Special Rates"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .manageCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Verified Special Rates:loc=Body:linkDescription=Manage Verified Rate"]
            }
        }
    }
}
