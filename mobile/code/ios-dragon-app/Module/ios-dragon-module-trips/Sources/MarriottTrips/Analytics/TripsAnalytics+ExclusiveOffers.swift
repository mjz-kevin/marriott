//
//  TripsAnalytics+ExclusiveOffers.swift
//  MarriottTrips
//
//  Created by Ethan on 2026/4/27.
//

import Common
import CommonData

extension TripsAnalytics {
    
    enum ExclusiveOffers: AnalyticsEvent {
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType)
        
        var type: AnalyticsEventType {
            switch self {
            case .merchandising: .state
            }
        }
        
        var pageName: String {
            TripsDetailPage.screenViewed.pageName
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case let .merchandising(lane, tracking, position, type):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            }
        }
    }
}
