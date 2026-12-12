//
//  DiscoverAnalytics+DailyPoster.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/4/7.
//

import Common
import CommonData

extension DiscoverAnalytics {
    
    enum DailyPoster: AnalyticsEvent {
        case screenViewed
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .merchandising: .state
            }
        }
        
        var pageName: String {
            "Discover Tab|Daily Poster"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed: nil
            case let .merchandising(lane, tracking, position, type):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            }
        }
    }
}
