//
//  DragonAnalytics+LaunchAds.swift
//  DragonApp
//
//  Created by Ethan on 2026/4/24.
//

import Common
import CommonData

extension DragonAnalytics {
    
    enum LaunchAds: AnalyticsEvent {
        case screenViewed
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType)
        case skipCTA(action: String = "Skip CTA")
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .merchandising: .state
            case let .skipCTA(action): .action(action)
            }
        }
        
        var pageName: String {
            "LaunchAds"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed: nil
            case let .merchandising(lane, tracking, position, type):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            case let .skipCTA(action):
                [.AAnalyticsLinkClicks: 1, .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=\(action)"]
            }
        }
    }
}
