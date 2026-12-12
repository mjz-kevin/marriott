//
//  SearchAnalytics.swift
//  MarriottSearch
//
//  Created by Alan Downs on 11/20/25.
//

import Common

extension SearchAnalytics {
    
    enum RoomGuest: AnalyticsEvent {
        case screenViewed

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            }
        }

        var pageName: String {
            "Booking Path|Search Options|Room and Guest Selection"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed: nil
            }
        }
    }
}
