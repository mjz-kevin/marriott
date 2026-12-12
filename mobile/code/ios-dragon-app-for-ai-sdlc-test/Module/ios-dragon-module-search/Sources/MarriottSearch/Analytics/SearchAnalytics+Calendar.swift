//
//  SearchAnalytics+Calendar.swift
//  MarriottSearch
//
//  Created by Ethan on 03/26/25.
//

import Common

// MARK: - Selection Modals
extension SearchAnalytics {
    enum Calendar: AnalyticsEvent {
        case screenViewed
        case cancelCTA
        case applyDatesCTA(flexibleDates: Bool)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed:
                    .state
            case .cancelCTA:
                    .action("CancelClick")
            case .applyDatesCTA:
                    .action("ApplyDatesButtonClick")
            }
        }
        
        var pageName: String {
            "Booking Path|Search Calendar"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .cancelCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Calendar:linkDescription=Cancel"]
            case .applyDatesCTA(let flexibleDates):
                [.AAnalyticsFlexibleDates: flexibleDates.description.capitalized,
                 .AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Calendar:linkDescription=Apply"]
            }
        }
    }
}
