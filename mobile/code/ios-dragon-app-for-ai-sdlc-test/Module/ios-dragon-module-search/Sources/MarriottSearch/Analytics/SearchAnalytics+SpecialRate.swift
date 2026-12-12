//
//  SearchAnalytics+SpecialRate.swift
//  MarriottSearch
//
//  Created by Ethan on 03/26/25.
//

import Common

extension SearchAnalytics {
    
    enum SpecialRate: AnalyticsEvent {
        case screenViewed
        case cancelCTA
        case saveForFutureCTA
        case applyCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .cancelCTA: .action("CancelClick")
            case .saveForFutureCTA: .action("SaveRatesCheckbox")
            case .applyCTA: .action("RatesButtonClick")
            }
        }

        var pageName: String {
            "Booking Path|Search Options|Rate Selection"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .cancelCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=RateSelection:linkDescription=Cancel"]
            case .saveForFutureCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=RateSelection:linkDescription=Save For Future Searches"]
            case .applyCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=RateSelection:linkDescription=Apply"]
            }
        }
    }
}
